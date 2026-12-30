package com.icm162.icmbot

import android.content.Context
import com.quickjs.JSFunction
import com.quickjs.JavaCallback
import com.quickjs.QuickJS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class LocalScriptResult(
    val text: String,
    val images: List<String>,
    val videos: List<String> = emptyList()
)

object LocalScriptEngine {
    // 外部站点和图片 CDN 用不钉扎的客户端，跟图片加载共用一套连接配置
    private val SCRIPT_HTTP by lazy {
        IMG_HTTP.newBuilder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    private const val MAX_VIDEO_BYTES = 300L * 1024 * 1024
    private const val MIN_VIDEO_BYTES = 1024L

    private val VIDEO_HTTP by lazy {
        IMG_HTTP.newBuilder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    suspend fun run(ctx: Context, scriptFile: File, input: String): LocalScriptResult =
        withContext(Dispatchers.IO) {
            execute(ctx.applicationContext, scriptFile, input)
        }

    private fun execute(ctx: Context, scriptFile: File, input: String): LocalScriptResult {
        if (!scriptFile.isFile) {
            return LocalScriptResult("脚本不存在，请先刷新功能菜单", emptyList())
        }
        val code = try {
            scriptFile.readText(Charsets.UTF_8)
        } catch (e: Throwable) {
            return LocalScriptResult(
                "读取脚本失败：" + (e.message ?: e.javaClass.simpleName),
                emptyList()
            )
        }
        var quickJS: QuickJS? = null
        var jsContext: com.quickjs.JSContext? = null
        return try {
            val runtime = QuickJS.createRuntime()
            quickJS = runtime
            val js = runtime.createContext()
            jsContext = js

            val httpGet = JavaCallback { _, args ->
                val url = if (args.length() > 0) args.getString(0) else null
                val headersJson = if (args.length() > 1) args.getString(1) else null
                httpGetJson(url, headersJson)
            }
            js.set("httpGet", JSFunction(js, httpGet))

            val downloadImage = JavaCallback { _, args ->
                val url = if (args.length() > 0) args.getString(0) else null
                val referer = if (args.length() > 1) args.getString(1) else null
                downloadImageFile(ctx, url, referer)
            }
            js.set("downloadImage", JSFunction(js, downloadImage))

            val downloadVideo = JavaCallback { _, args ->
                val url = if (args.length() > 0) args.getString(0) else null
                val referer = if (args.length() > 1) args.getString(1) else null
                downloadVideoFile(ctx, url, referer)
            }
            js.set("downloadVideo", JSFunction(js, downloadVideo))

            val source = code + "\n;run(" + JSONObject.quote(input) + ");"
            val raw = js.executeScript(source, "local_script.js")
            if (raw !is String) {
                LocalScriptResult("脚本返回的不是 JSON 字符串", emptyList())
            } else {
                parseResult(raw)
            }
        } catch (e: Throwable) {
            LocalScriptResult(
                "脚本运行失败：" + (e.message ?: e.javaClass.simpleName),
                emptyList()
            )
        } finally {
            runCatching { jsContext?.close() }
            runCatching { quickJS?.close() }
        }
    }

    private fun parseResult(raw: String): LocalScriptResult {
        val text = raw.trim()
        if (text.isEmpty()) {
            return LocalScriptResult("脚本没有返回内容", emptyList())
        }
        return try {
            val obj = JSONObject(text)
            val outText = if (obj.has("text") && !obj.isNull("text")) obj.optString("text") else ""
            val images = ArrayList<String>()
            val arr = obj.optJSONArray("images")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val p = arr.optString(i, "").trim()
                    if (p.isNotEmpty()) images.add(p)
                }
            }
            val videos = ArrayList<String>()
            val varr = obj.optJSONArray("videos")
            if (varr != null) {
                for (i in 0 until varr.length()) {
                    val p = varr.optString(i, "").trim()
                    if (p.isNotEmpty()) videos.add(p)
                }
            }
            LocalScriptResult(outText, images, videos)
        } catch (_: Throwable) {
            LocalScriptResult("脚本返回的 JSON 无法解析：" + text.take(200), emptyList())
        }
    }

    private fun httpGetJson(url: String?, headersJson: String?): String {
        val target = url?.trim().orEmpty()
        if (target.isEmpty()) {
            return JSONObject()
                .put("status", 0)
                .put("url", "")
                .put("body", "缺少 URL")
                .toString()
        }
        var status = 0
        var finalUrl = target
        var body = ""
        try {
            val builder = Request.Builder().url(target).get()
            val rawHeaders = headersJson?.trim().orEmpty()
            if (rawHeaders.isNotEmpty() && rawHeaders != "undefined" && rawHeaders != "null") {
                val headers = JSONObject(rawHeaders)
                val keys = headers.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    if (headers.isNull(k)) continue
                    builder.header(k, headers.optString(k))
                }
            }
            SCRIPT_HTTP.newCall(builder.build()).execute().use { r ->
                status = r.code
                finalUrl = r.request.url.toString()
                body = r.body?.string() ?: ""
            }
        } catch (e: Throwable) {
            status = 0
            finalUrl = target
            body = "请求失败：" + (e.message ?: e.javaClass.simpleName)
        }
        return JSONObject()
            .put("status", status)
            .put("url", finalUrl)
            .put("body", body)
            .toString()
    }

    private fun downloadImageFile(ctx: Context, url: String?, referer: String?): String {
        val target = url?.trim().orEmpty()
        if (target.isEmpty()) return ""
        var out = ""
        try {
            val builder = Request.Builder().url(target).get()
            if (!referer.isNullOrBlank()) builder.header("Referer", referer.trim())
            SCRIPT_HTTP.newCall(builder.build()).execute().use { r ->
                if (r.isSuccessful) {
                    val bytes = r.body?.bytes()
                    if (bytes != null && bytes.isNotEmpty()) {
                        val ext = sniffImageExt(bytes)
                        if (ext != null) {
                            val dir = File(ctx.filesDir, "local_script_imgs")
                            dir.mkdirs()
                            val f = File(dir, sha256Hex(target) + "." + ext)
                            f.outputStream().use { it.write(bytes) }
                            out = "file://" + f.absolutePath
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            out = ""
        }
        return out
    }

    private fun downloadVideoFile(ctx: Context, url: String?, referer: String?): String {
        val target = url?.trim().orEmpty()
        if (target.isEmpty()) return ""
        var part: File? = null
        return try {
            val builder = Request.Builder().url(target).get()
            if (!referer.isNullOrBlank()) builder.header("Referer", referer.trim())
            var result = ""
            VIDEO_HTTP.newCall(builder.build()).execute().use { r ->
                if (!r.isSuccessful) return ""
                val body = r.body ?: return ""
                val ct = r.header("Content-Type")?.lowercase().orEmpty()
                if (ct.contains("text/html") || ct.contains("application/json")) return ""
                val declared = body.contentLength()
                if (declared > MAX_VIDEO_BYTES) return ""
                val dir = File(ctx.filesDir, "local_script_imgs")
                dir.mkdirs()
                val name = sha256Hex(target) + ".mp4"
                val dest = File(dir, name)
                val tmp = File(dir, "$name.part")
                part = tmp
                var total = 0L
                body.byteStream().use { input ->
                    tmp.outputStream().use { out ->
                        val buf = ByteArray(1 shl 16)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            total += n
                            if (total > MAX_VIDEO_BYTES) {
                                throw RuntimeException("视频超过大小上限")
                            }
                            out.write(buf, 0, n)
                        }
                    }
                }
                if (total < MIN_VIDEO_BYTES) {
                    tmp.delete()
                    part = null
                    return ""
                }
                if (dest.exists()) dest.delete()
                if (!tmp.renameTo(dest)) {
                    tmp.delete()
                    part = null
                    return ""
                }
                part = null
                result = "file://" + dest.absolutePath
            }
            result
        } catch (_: Throwable) {
            runCatching { part?.delete() }
            ""
        }
    }

    private fun sniffImageExt(b: ByteArray): String? {
        if (b.size >= 3 &&
            b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte() && b[2] == 0xFF.toByte()
        ) return "jpg"
        if (b.size >= 8 &&
            b[0] == 0x89.toByte() && b[1] == 'P'.code.toByte() &&
            b[2] == 'N'.code.toByte() && b[3] == 'G'.code.toByte() &&
            b[4] == 0x0D.toByte() && b[5] == 0x0A.toByte() &&
            b[6] == 0x1A.toByte() && b[7] == 0x0A.toByte()
        ) return "png"
        if (b.size >= 4 &&
            b[0] == 'G'.code.toByte() && b[1] == 'I'.code.toByte() &&
            b[2] == 'F'.code.toByte() && b[3] == '8'.code.toByte()
        ) return "gif"
        if (b.size >= 12 &&
            b[0] == 'R'.code.toByte() && b[1] == 'I'.code.toByte() &&
            b[2] == 'F'.code.toByte() && b[3] == 'F'.code.toByte() &&
            b[8] == 'W'.code.toByte() && b[9] == 'E'.code.toByte() &&
            b[10] == 'B'.code.toByte() && b[11] == 'P'.code.toByte()
        ) return "webp"
        return null
    }

    private fun sha256Hex(s: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
