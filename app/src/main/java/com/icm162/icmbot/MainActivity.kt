package com.icm162.icmbot

import android.content.ClipboardManager
import android.content.Intent
import android.content.ContentValues
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.zIndex
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

// ---------------- 默认配置 ----------------

private const val DEFAULT_URL = ""
private const val DEFAULT_DEVICE = "icm-phone"
// token 不写进代码，首次启动时在设置里粘贴服务器给的即可

// 服务器证书指纹不写进代码：首次在设置里填一次，缓存在本地 SP 里

// ---------------- 配色 ----------------

private val BgBase = Color(0xFF0E1319)
private val BarBase = Color(0xFF141A21)
private val UserBubbleDefault = Color(0xFF1F3F63)
private val BotBubbleDefault = Color(0xFF1C242E)
private val AccentDefault = Color(0xFF7FB2E5)
private val ToolIconDefault = Color(0xFFF0B27A)
private val appToolIcon = mutableStateOf(ToolIconDefault)
private val ToolIconColor: Color get() = appToolIcon.value
private val appUserBubble = mutableStateOf(UserBubbleDefault)
private val appBotBubble = mutableStateOf(BotBubbleDefault)
private val appThinkBg = mutableStateOf(AccentDefault)
private val UserBubble: Color get() = appUserBubble.value
private val BotBubble: Color get() = appBotBubble.value
private val ThinkBg: Color get() = appThinkBg.value
private val ThinkBorder: Color get() = mixColor(ThinkBg, Color.White, 0.14f)
private val ThinkText: Color get() = mixColor(ThinkBg, Color.White, 0.72f)
private val TextColor = Color(0xFFE3EAF2)
private val FaintText = Color(0xFF8C9AAB)
// 图标/强调色：appAccent 是选中的目标值，appAccentAnim 是屏幕上正在显示的值
private val appAccent = mutableStateOf(AccentDefault)
private val appAccentAnim = mutableStateOf(AccentDefault)
private val Accent: Color get() = appAccentAnim.value
// 主题色：只影响聊天背景和顶栏背景
private val appTheme = mutableStateOf(AccentDefault)
private val appThemeAnim = mutableStateOf(AccentDefault)
private val ThemeColor: Color get() = appThemeAnim.value

private fun mixColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)

private val BgColor: Color get() = mixColor(BgBase, ThemeColor, 0.22f)
private val BarColor: Color get() = mixColor(BarBase, ThemeColor, 0.42f)

private val GoldStops = listOf(
    Color(0xFFFFE9A3),
    Color(0xFFFFC542),
    Color(0xFFB8860B),
    Color(0xFFFFC542),
    Color(0xFFFFE9A3)
)

@Composable
private fun icmDark() = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF08192A),
    secondary = Color(0xFF5B8BC9),
    background = BgColor,
    surface = BarColor,
    surfaceVariant = Color(0xFF1B2430),
    onSurface = TextColor,
    onSurfaceVariant = FaintText,
    outline = Color(0xFF2C3642)
)

// ---------------- 证书固定 ----------------

private fun sha256Colon(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString(":") { "%02X".format(it) }

// 指纹比较时忽略大小写、冒号和空格
private fun normFp(s: String): String =
    s.replace(":", "").replace(" ", "").trim().uppercase()

private object PinnedTrust : X509TrustManager {
    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
        val want = normFp(getFp(APP_CTX))
        val got = chain.firstOrNull()?.let { sha256Colon(it.encoded) } ?: ""
        if (want.isEmpty()) {
            throw CertificateException("还没填服务器证书指纹，去设置里填一下")
        }
        if (got.isEmpty() || normFp(got) != want) {
            throw CertificateException("服务器证书指纹不匹配，服务器是 $got")
        }
    }

    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}

    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}

internal lateinit var APP_CTX: Context

private val HTTP: OkHttpClient by lazy {
    val ssl = SSLContext.getInstance("TLS")
    ssl.init(null, arrayOf<X509TrustManager>(PinnedTrust), SecureRandom())
    OkHttpClient.Builder()
        .sslSocketFactory(ssl.socketFactory, PinnedTrust)
        .hostnameVerifier { _, _ -> true }
        .addInterceptor { chain ->
            val origin = chain.request()
            val b = origin.newBuilder()
            if (origin.header("X-Device-Id") == null) {
                b.header("X-Device-Id", getDevice(APP_CTX))
            }
            if (origin.header("X-Token") == null) {
                b.header("X-Token", getToken(APP_CTX))
            }
            chain.proceed(b.build())
        }
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(240, TimeUnit.SECONDS)
        .build()
}

// 网络掉了一下别急着报错：隔 5 秒重试，最多 3 次
private const val NET_RETRY_MAX = 3
private const val NET_RETRY_GAP = 5000L

// 4xx 是请求本身的问题（Token 没过、接口不对），重试也没用
private fun netRetryable(e: Exception): Boolean =
    !(e.message ?: "").startsWith("HTTP 4")

// 轮询 /api/job 用：短的超时，挂住了这一轮就跳过，下一轮接着问
private val POLL_HTTP: OkHttpClient by lazy {
    HTTP.newBuilder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build()
}

// 图片专用客户端：表情包从服务器 /media 来、网图（xhs 等）来自外部 CDN。
// 服务器那台是自签证书，外部图又不能用钉扎，所以这里单独一套：都放行，只有访问
// 自己服务器时才带设备头。
internal val IMG_HTTP: OkHttpClient by lazy {
    val trust = object : X509TrustManager {
        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    }
    val ssl = SSLContext.getInstance("TLS")
    ssl.init(null, arrayOf<X509TrustManager>(trust), SecureRandom())
    OkHttpClient.Builder()
        .sslSocketFactory(ssl.socketFactory, trust)
        .hostnameVerifier { _, _ -> true }
        .addInterceptor { chain ->
            val origin = chain.request()
            val srv = runCatching { Uri.parse(getUrl(APP_CTX)).host }.getOrNull()
            if (origin.url.host == srv) {
                val b = origin.newBuilder()
                if (origin.header("X-Device-Id") == null) {
                    b.header("X-Device-Id", getDevice(APP_CTX))
                }
                if (origin.header("X-Token") == null) {
                    b.header("X-Token", getToken(APP_CTX))
                }
                chain.proceed(b.build())
            } else {
                chain.proceed(origin)
            }
        }
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
}

private fun buildImageLoader(ctx: Context): ImageLoader =
    ImageLoader.Builder(ctx)
        .okHttpClient { IMG_HTTP }
        .components {
            if (Build.VERSION.SDK_INT >= 28) {
                add(ImageDecoderDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .crossfade(true)
        .build()

// ---------------- 本地存储 ----------------

private fun sp(ctx: Context) = ctx.getSharedPreferences("icmbot", Context.MODE_PRIVATE)

private fun getUrl(ctx: Context): String = sp(ctx).getString("url", DEFAULT_URL) ?: DEFAULT_URL
private fun getDevice(ctx: Context): String = sp(ctx).getString("device", DEFAULT_DEVICE) ?: DEFAULT_DEVICE
private fun getToken(ctx: Context): String = sp(ctx).getString("token", "") ?: ""
private fun getFp(ctx: Context): String = sp(ctx).getString("fp", "") ?: ""

// 系统里装了哪些字体族就列哪些（API 29+ 能读到真实字体列表）
private val famCache = java.util.concurrent.ConcurrentHashMap<String, FontFamily>()

private val bundledFontIds = mapOf(
    "Ubuntu Mono derivative Powerline" to R.font.ubuntu_mono_powerline,
    "Consolas" to R.font.consolas
)

private fun famOfName(name: String): FontFamily? {
    if (name.isEmpty()) return null
    return famCache.getOrPut(name) {
        val id = bundledFontIds[name]
        if (id != null) {
            val tf = runCatching {
                androidx.core.content.res.ResourcesCompat.getFont(APP_CTX, id)
            }.getOrNull()
            if (tf != null) return@getOrPut FontFamily(tf)
        }
        FontFamily(Typeface.create(name, Typeface.NORMAL))
    }
}

private fun systemFontFamilies(): List<String> {
    val set = LinkedHashSet<String>()
    set.add("")
    // 随包自带的字体排最前面
    set.addAll(bundledFontIds.keys)
    // 从系统字体配置里扒 family/alias 名字
    for (f in listOf(
        "/system/etc/fonts.xml", "/product/etc/fonts.xml", "/system/etc/system_fonts.xml"
    )) {
        runCatching {
            val file = File(f)
            if (file.exists()) {
                val txt = file.readText()
                Regex("<(?:family|alias)[^>]*name=\"([^\"]+)\"").findAll(txt).forEach { m ->
                    val n = m.groupValues[1]
                    if (n.isNotBlank()) set.add(n)
                }
            }
        }
    }
    for (n in listOf(
        "sans-serif", "sans-serif-condensed", "sans-serif-light", "sans-serif-medium",
        "serif", "monospace", "cursive", "casual"
    )) set.add(n)
    return set.toList()
}

private val appBotName = mutableStateOf("")
private val appBotSub = mutableStateOf("")
private val appAvatarPath = mutableStateOf("")

val MODELS = listOf(
    "deepseek" to "DeepSeek",
    "qwen" to "Qwen",
    "grok" to "Grok",
    "gpt" to "GPT",
    "claude" to "Claude",
    "gemini" to "Gemini"
)
private const val DEF_MODEL = "deepseek"
private val appModel = mutableStateOf(DEF_MODEL)
// 系统分享面板送进来的图片，已同步复制成本地路径，等 App() 消费进输入框
private val sharedPendingImgs = mutableListOf<String>()
// sharedPendingImgs 是普通列表，每次 add 后 +1，驱动 App() 里的 LaunchedEffect 重新取
private val shareTick = mutableStateOf(0)

private fun modelLabel(id: String): String =
    MODELS.firstOrNull { it.first == id }?.second ?: id

// 默认名字就是模型名，副标题是网关里绑的人格
private fun defaultSubOf(model: String): String = when (model) {
    "qwen" -> "大小姐"
    "grok" -> "Grok娘"
    "gpt" -> "白龙"
    "claude" -> "圣女"
    "gemini" -> "哈基米"
    "deepseek" -> "病娇鱼"
    else -> if (model.startsWith("p_")) "" else "病娇鱼"
}

private fun defaultProviderOf(model: String): String = when (model) {
    "deepseek" -> "deepseek/deepseek-flash"
    "qwen" -> "qwen/qwen3.8-flash"
    "grok" -> "grok/grok-4.5"
    "gpt" -> "gpt-astra/gpt-6.3-astra"
    "claude" -> "claude-L/claude-opus-5-5"
    "gemini" -> "gemini/gemini-3.8-flash"
    else -> ""
}

private fun botName(): String = appBotName.value.ifBlank { modelLabel(appModel.value) }
private fun botSub(): String = appBotSub.value.ifBlank { defaultSubOf(appModel.value) }

private fun getModel(ctx: Context): String = sp(ctx).getString("model", DEF_MODEL) ?: DEF_MODEL

private fun setModel(ctx: Context, v: String) {
    appModel.value = v
    sp(ctx).edit().putString("model", v).apply()
    loadProfileForModel(ctx, v)
}

// 本地人格列表：存逗号分隔的 id，首次默认沿用老的六个
private fun allPersonaIds(ctx: Context): List<String> {
    val raw = sp(ctx).getString("persona_ids", null) ?: return MODELS.map { it.first }
    val ids = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    return if (ids.isEmpty()) MODELS.map { it.first } else ids
}

private fun savePersonaIds(ctx: Context, ids: List<String>) {
    sp(ctx).edit().putString("persona_ids", ids.joinToString(",")).apply()
}

private fun addPersonaId(ctx: Context, id: String) {
    val cur = allPersonaIds(ctx)
    if (id !in cur) savePersonaIds(ctx, cur + id)
}

private fun removePersonaId(ctx: Context, id: String) {
    val cur = allPersonaIds(ctx).filter { it != id }
    if (cur.isNotEmpty()) savePersonaIds(ctx, cur)
}

private fun botNameOf(ctx: Context, id: String): String =
    getBotName(ctx, id).ifBlank { modelLabel(id) }

// 每个模型一套自己的名字、副标题、头像；deepseek 沿用旧 key
private fun pKey(base: String, model: String): String =
    if (model == DEF_MODEL) base else base + "_" + model

private fun loadProfileForModel(ctx: Context, model: String) {
    appBotName.value = getBotName(ctx, model)
    appBotSub.value = getBotSub(ctx, model)
    appAvatarPath.value = getBotAvatar(ctx, model)
    applyThemeColor(themeOf(ctx, model))
    appToolIcon.value = Color(toolIconOf(ctx, model))
}

// 只保存主题色，图标色/气泡/思考框都由主题色按固定公式派生
private fun applyThemeColor(theme: Int) {
    appTheme.value = Color(theme)
    appAccent.value = Color(deriveAccentColor(theme))
    appUserBubble.value = Color(deriveUserBubble(theme))
    appBotBubble.value = Color(deriveBotBubble(theme))
    appThinkBg.value = Color(deriveThinkBg(theme))
}

// 每个模型一套图标色和主题色，默认值
private fun defaultAccentOf(model: String): Int = when (model) {
    "qwen" -> 0xFFA98BEA.toInt()
    "grok" -> 0xFFB79745.toInt()
    "gpt" -> 0xFFFFFFFF.toInt()
    "claude" -> 0xFFD97757.toInt()
    "gemini" -> 0xFFB36BFF.toInt()
    else -> 0xFF7FB2E5.toInt()
}

// 主题色当背景用，只压亮度（白字才站得住），饱和度原样保留，白/灰/黑都能选
private fun darkenTheme(c: Int): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(c or 0xFF000000.toInt(), hsv)
    hsv[2] = hsv[2].coerceIn(0.28f, 0.55f)
    return android.graphics.Color.HSVToColor(hsv)
}

private fun hsvColor(h: Float, s: Float, v: Float): Int {
    val hh = ((h % 360f) + 360f) % 360f
    return android.graphics.Color.HSVToColor(
        floatArrayOf(hh, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))
    ) or 0xFF000000.toInt()
}

// WCAG 相对亮度 / 对比度
private fun relativeLuminance(c: Int): Double {
    fun lin(v: Int): Double {
        val s = v / 255.0
        return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * lin((c shr 16) and 0xFF) + 0.7152 * lin((c shr 8) and 0xFF) + 0.0722 * lin(c and 0xFF)
}

private fun contrast(a: Int, b: Int): Double {
    val la = relativeLuminance(a)
    val lb = relativeLuminance(b)
    val hi = maxOf(la, lb)
    val lo = minOf(la, lb)
    return (hi + 0.05) / (lo + 0.05)
}

private fun mixColorInt(a: Int, b: Int, t: Float): Int {
    val m = mixColor(Color(a), Color(b), t)
    return android.graphics.Color.argb(
        (m.alpha * 255f).roundToInt().coerceIn(0, 255),
        (m.red * 255f).roundToInt().coerceIn(0, 255),
        (m.green * 255f).roundToInt().coerceIn(0, 255),
        (m.blue * 255f).roundToInt().coerceIn(0, 255)
    )
}

// 图标色：色相/饱和度不动，明度从 0.45 往上找第一个与顶栏对比度够的；明度到 1 仍不够就逐步降饱和度
private fun deriveIconColor(theme: Int): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(theme or 0xFF000000.toInt(), hsv)
    val bar = mixColorInt(0xFF141A21.toInt(), theme or 0xFF000000.toInt(), 0.42f)
    for (i in 0..27) {
        val v = (0.45f + 0.02f * i).coerceIn(0f, 1f)
        val c = hsvColor(hsv[0], hsv[1], v)
        if (contrast(c, bar) >= 4.5) return c
    }
    for (j in 1..20) {
        val s = (hsv[1] * (1f - 0.05f * j)).coerceIn(0f, 1f)
        val c = hsvColor(hsv[0], s, 1f)
        if (contrast(c, bar) >= 4.5) return c
    }
    return 0xFFFFFFFF.toInt()
}

// 强调色：色相/饱和度不动，明度从 0.30 往上找第一个与顶栏对比度够的，取满足对比度的最深值；明度到 1 仍不够就逐步降饱和度
private fun deriveAccentColor(theme: Int): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(theme or 0xFF000000.toInt(), hsv)
    val bar = mixColorInt(0xFF141A21.toInt(), theme or 0xFF000000.toInt(), 0.42f)
    for (i in 0..35) {
        val v = (0.30f + 0.02f * i).coerceIn(0f, 1f)
        val c = hsvColor(hsv[0], hsv[1], v)
        if (contrast(c, bar) >= 4.5) return c
    }
    for (j in 1..20) {
        val s = (hsv[1] * (1f - 0.05f * j)).coerceIn(0f, 1f)
        val c = hsvColor(hsv[0], s, 1f)
        if (contrast(c, bar) >= 4.5) return c
    }
    return 0xFFFFFFFF.toInt()
}

// 气泡/思考框：按比例压低饱和度，再从起始明度往下找对比度够的
private fun deriveDarkColor(theme: Int, satScale: Float, startV: Float, minV: Float, textOf: (Int) -> Int): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(theme or 0xFF000000.toInt(), hsv)
    val s = hsv[1] * satScale
    var v = startV
    while (true) {
        val c = hsvColor(hsv[0], s, v)
        if (contrast(textOf(c), c) >= 4.5 || v <= minV) return c
        v = (v - 0.02f).coerceAtLeast(minV)
    }
}

private fun deriveUserBubble(theme: Int): Int =
    deriveDarkColor(theme, 0.8f, 0.35f, 0.08f) { 0xFFE3EAF2.toInt() }

private fun deriveBotBubble(theme: Int): Int =
    deriveDarkColor(theme, 0.6f, 0.26f, 0.12f) { 0xFFE3EAF2.toInt() }

private fun deriveThinkBg(theme: Int): Int =
    deriveDarkColor(theme, 0.4f, 0.15f, 0.08f) { bg -> mixColorInt(bg, 0xFFFFFFFF.toInt(), 0.72f) }

private fun iconOf(ctx: Context, model: String = appModel.value): Int =
    deriveIconColor(themeOf(ctx, model))

private fun toolIconOf(ctx: Context, model: String = appModel.value): Int =
    sp(ctx).getInt(pKey("toolIcon", model), 0xFFF0B27A.toInt())

private fun setToolIcon(ctx: Context, c: Int, model: String = appModel.value) {
    val v = c or 0xFF000000.toInt()
    sp(ctx).edit().putInt(pKey("toolIcon", model), v).apply()
    if (model == appModel.value) appToolIcon.value = Color(v)
}

private fun themeOf(ctx: Context, model: String = appModel.value): Int =
    sp(ctx).getInt(pKey("theme", model), darkenTheme(defaultAccentOf(model)))

private fun setTheme(ctx: Context, c: Int, model: String = appModel.value) {
    val v = darkenTheme(c)
    sp(ctx).edit().putInt(pKey("theme", model), v).apply()
    if (model == appModel.value) applyThemeColor(v)
}

private fun userBubbleOf(ctx: Context, model: String = appModel.value): Int =
    deriveUserBubble(themeOf(ctx, model))

private fun thinkBgOf(ctx: Context, model: String = appModel.value): Int =
    deriveThinkBg(themeOf(ctx, model))

private fun botBubbleOf(ctx: Context, model: String = appModel.value): Int =
    deriveBotBubble(themeOf(ctx, model))

private fun getBotName(ctx: Context, model: String = appModel.value): String =
    sp(ctx).getString(pKey("botName", model), "") ?: ""

private fun getBotSub(ctx: Context, model: String = appModel.value): String =
    sp(ctx).getString(pKey("botSub", model), "") ?: ""

private fun getBotAvatar(ctx: Context, model: String = appModel.value): String =
    sp(ctx).getString(pKey("botAvatar", model), "") ?: ""

private fun setBotName(ctx: Context, v: String, model: String = appModel.value) {
    if (model == appModel.value) appBotName.value = v
    sp(ctx).edit().putString(pKey("botName", model), v).apply()
}

private fun setBotSub(ctx: Context, v: String, model: String = appModel.value) {
    if (model == appModel.value) appBotSub.value = v
    sp(ctx).edit().putString(pKey("botSub", model), v).apply()
}

private fun setBotAvatar(ctx: Context, v: String, model: String = appModel.value) {
    if (model == appModel.value) appAvatarPath.value = v
    sp(ctx).edit().putString(pKey("botAvatar", model), v).apply()
}

// 每个人格各自选中的 provider_id 和显示用的模型名
private fun getProviderId(ctx: Context, model: String = appModel.value): String {
    val raw = sp(ctx).getString(pKey("provider", model), "") ?: ""
    if (raw.isNotEmpty()) return raw
    val def = defaultProviderOf(model)
    if (def.isNotEmpty()) return def
    return defaultProviderOf(DEF_MODEL)
}

private fun getProviderLabel(ctx: Context, model: String = appModel.value): String {
    val raw = sp(ctx).getString(pKey("providerLabel", model), "") ?: ""
    if (raw.isNotEmpty()) return raw
    return defaultProviderOf(model)
}

private fun setPersonaProvider(ctx: Context, model: String, providerId: String, label: String) {
    sp(ctx).edit()
        .putString(pKey("provider", model), providerId)
        .putString(pKey("providerLabel", model), label)
        .apply()
}

private fun clearPersonaLocal(ctx: Context, model: String) {
    val avatar = getBotAvatar(ctx, model)
    val e = sp(ctx).edit()
    for (k in listOf(
        "accent", "theme", "bubbleUser", "bubbleBot", "thinkBg", "toolIcon",
        "botName", "botSub", "botAvatar", "provider", "providerLabel"
    )) {
        e.remove(pKey(k, model))
    }
    e.remove("draft_" + model)
    e.remove("bal_" + model)
    e.apply()
    if (avatar.isNotEmpty()) {
        val p = if (avatar.startsWith("file://")) Uri.parse(avatar).path ?: avatar else avatar
        runCatching { File(p).delete() }
    }
}

@Composable
private fun BotAvatar(size: Int, modifier: Modifier = Modifier) {
    val path = appAvatarPath.value
    val f = if (path.isNotEmpty()) File(path) else null
    val m = modifier.size(size.dp).clip(CircleShape)
    if (f != null && f.exists()) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(f).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = m
        )
    } else {
        // 没设头像就是主题色纯色圆（用传进来的 modifier，不然点不动）
        Box(m.background(ThemeColor))
    }
}

// 切模型时记住各自聊到哪了（内存里，进程活着就还在）
private val chatScrollMem = mutableMapOf<String, Pair<Long, Int>>()
private val appFontName = mutableStateOf("")
private val appLatinName = mutableStateOf("")

val LocalChatFont = compositionLocalOf<FontFamily?> { null }
val LocalLatinFam = compositionLocalOf<FontFamily?> { null }

private fun getFontName(ctx: Context): String = sp(ctx).getString("fontName", "") ?: ""
private fun setFontName(ctx: Context, v: String) {
    sp(ctx).edit().putString("fontName", v).apply()
}

private fun getLatinName(ctx: Context): String = sp(ctx).getString("latinName", "") ?: ""
private fun setLatinName(ctx: Context, v: String) {
    sp(ctx).edit().putString("latinName", v).apply()
}

private fun getFontSize(ctx: Context): Float = sp(ctx).getFloat("fontSize", 15f)
private fun setFontSize(ctx: Context, v: Float) {
    sp(ctx).edit().putFloat("fontSize", v).apply()
}

private fun setCfg(ctx: Context, url: String, device: String, token: String, fp: String) {
    sp(ctx).edit()
        .putString("url", url)
        .putString("device", device)
        .putString("token", token)
        .putString("fp", fp.trim())
        .apply()
}

data class Msg(
    val role: String,
    val text: String,
    val imageUrl: String? = null,
    val starred: Boolean = false,
    val id: Long = 0,
    val ts: Long = 0,
    val audioUrl: String? = null,
    val failed: String? = null,
    val videoUrl: String? = null,
    val quoteImgs: String? = null,
    val quoteVideo: String? = null,
    val cancelled: Boolean = false,
    val thinking: String? = null,
    val hasThinking: Boolean = false,
    val choice: String? = null
)

private fun parseImages(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    val t = raw.trim()
    if (!t.startsWith("[")) return listOf(raw)
    return try {
        val a = JSONArray(t)
        (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() }
    } catch (_: Exception) {
        listOf(raw)
    }
}

private fun encodeImages(list: List<String>): String? = when {
    list.isEmpty() -> null
    list.size == 1 -> list[0]
    else -> JSONArray(list).toString()
}

private const val DB_NAME = "chat.db"
private const val PAGE_SIZE = 40
private const val JUMP_WIN = 160

// 默认模型沿用老的 chat.db，其他模型各用一份独立库，聊天记录天然隔离
private fun dbNameOf(model: String): String =
    if (model == DEF_MODEL) DB_NAME else "chat_$model.db"

internal class ChatDb(ctx: Context, val model: String = DEF_MODEL) {
    private val helper = object : SQLiteOpenHelper(ctx.applicationContext, dbNameOf(model), null, 8) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE msg(" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "role TEXT NOT NULL," +
                    "text TEXT NOT NULL DEFAULT ''," +
                    "image_url TEXT," +
                    "starred INTEGER NOT NULL DEFAULT 0," +
                    "ts INTEGER NOT NULL DEFAULT 0," +
                    "audio_url TEXT," +
                    "video_url TEXT," +
                    "failed TEXT," +
                    "quote_img TEXT," +
                    "quote_video TEXT," +
                    "cancelled INTEGER NOT NULL DEFAULT 0," +
                    "has_thinking INTEGER NOT NULL DEFAULT 0," +
                    "choice TEXT)"
            )
            db.execSQL("CREATE INDEX idx_msg_ts ON msg(id)")
            db.execSQL("CREATE TABLE IF NOT EXISTS think(msg_id INTEGER PRIMARY KEY, text TEXT NOT NULL, ts INTEGER NOT NULL)")
        }

        override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
            if (old < 2) db.execSQL("ALTER TABLE msg ADD COLUMN audio_url TEXT")
            if (old < 3) db.execSQL("ALTER TABLE msg ADD COLUMN failed TEXT")
            if (old < 4) db.execSQL("ALTER TABLE msg ADD COLUMN video_url TEXT")
            if (old < 5) {
                // 引用带过来的图片/视频，发请求时一起给网关
                db.execSQL("ALTER TABLE msg ADD COLUMN quote_img TEXT")
                db.execSQL("ALTER TABLE msg ADD COLUMN quote_video TEXT")
            }
            if (old < 6) db.execSQL("ALTER TABLE msg ADD COLUMN cancelled INTEGER NOT NULL DEFAULT 0")
            if (old < 7) {
                db.execSQL("ALTER TABLE msg ADD COLUMN has_thinking INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS think(msg_id INTEGER PRIMARY KEY, text TEXT NOT NULL, ts INTEGER NOT NULL)")
            }
            if (old < 8) db.execSQL("ALTER TABLE msg ADD COLUMN choice TEXT")
        }
    }

    private val w: SQLiteDatabase get() = helper.writableDatabase

    private fun read(c: Cursor): List<Msg> {
        val out = ArrayList<Msg>()
        c.use {
            // 按列名取，免得哪个 SELECT 少一列就错位
            val iId = it.getColumnIndex("id")
            val iRole = it.getColumnIndex("role")
            val iText = it.getColumnIndex("text")
            val iImg = it.getColumnIndex("image_url")
            val iStar = it.getColumnIndex("starred")
            val iTs = it.getColumnIndex("ts")
            val iAudio = it.getColumnIndex("audio_url")
            val iFail = it.getColumnIndex("failed")
            val iVideo = it.getColumnIndex("video_url")
            val iQImg = it.getColumnIndex("quote_img")
            val iQVid = it.getColumnIndex("quote_video")
            val iCancel = it.getColumnIndex("cancelled")
            val iHasThink = it.getColumnIndex("has_thinking")
            val iChoice = it.getColumnIndex("choice")
            fun str(i: Int): String? = if (i >= 0 && !it.isNull(i)) it.getString(i) else null
            while (it.moveToNext()) {
                out.add(
                    Msg(
                        role = str(iRole) ?: "bot",
                        text = str(iText) ?: "",
                        imageUrl = str(iImg),
                        starred = iStar >= 0 && it.getInt(iStar) == 1,
                        id = if (iId >= 0) it.getLong(iId) else 0,
                        ts = if (iTs >= 0) it.getLong(iTs) else 0,
                        audioUrl = str(iAudio),
                        failed = str(iFail),
                        videoUrl = str(iVideo),
                        quoteImgs = str(iQImg),
                        quoteVideo = str(iQVid),
                        cancelled = iCancel >= 0 && it.getInt(iCancel) == 1,
                        hasThinking = iHasThink >= 0 && it.getInt(iHasThink) == 1,
                        choice = str(iChoice)
                    )
                )
            }
        }
        return out.map { it.copy(thinking = thinkingOf(it.id)) }
    }

    fun thinkingOf(id: Long): String? {
        w.rawQuery("SELECT text FROM think WHERE msg_id = ?", arrayOf(id.toString())).use {
            return if (it.moveToFirst()) it.getString(0) else null
        }
    }

    fun insert(
        role: String,
        text: String,
        imageUrl: String? = null,
        starred: Boolean = false,
        audioUrl: String? = null,
        videoUrl: String? = null,
        quoteImgs: String? = null,
        quoteVideo: String? = null,
        cancelled: Boolean = false,
        thinking: String? = null,
        choice: String? = null
    ): Msg {
        val ts = System.currentTimeMillis()
        val th = thinking?.takeIf { it.isNotBlank() }
        val v = ContentValues().apply {
            put("role", role)
            put("text", text)
            put("image_url", imageUrl)
            put("starred", if (starred) 1 else 0)
            put("ts", ts)
            put("audio_url", audioUrl)
            put("video_url", videoUrl)
            put("quote_img", quoteImgs)
            put("quote_video", quoteVideo)
            put("cancelled", if (cancelled) 1 else 0)
            put("has_thinking", if (th != null) 1 else 0)
            put("choice", choice)
        }
        val id = w.insert("msg", null, v)
        if (th != null) {
            w.execSQL(
                "INSERT OR REPLACE INTO think(msg_id, text, ts) VALUES (?,?,?)",
                arrayOf(id, th, ts)
            )
        }
        return Msg(
            role = role,
            text = text,
            imageUrl = imageUrl,
            starred = starred,
            id = id,
            ts = ts,
            audioUrl = audioUrl,
            videoUrl = videoUrl,
            quoteImgs = quoteImgs,
            quoteVideo = quoteVideo,
            cancelled = cancelled,
            thinking = th,
            hasThinking = th != null,
            choice = choice
        )
    }

    fun thinkBytes(beforeTs: Long? = null): Long {
        val sql = if (beforeTs == null) {
            "SELECT COALESCE(SUM(LENGTH(CAST(text AS BLOB))), 0) FROM think"
        } else {
            "SELECT COALESCE(SUM(LENGTH(CAST(text AS BLOB))), 0) FROM think WHERE ts < ?"
        }
        val args = if (beforeTs == null) null else arrayOf(beforeTs.toString())
        w.rawQuery(sql, args).use {
            return if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else 0L
        }
    }

    fun clearThinking(beforeTs: Long?) {
        if (beforeTs == null) {
            w.delete("think", null, null)
        } else {
            w.delete("think", "ts < ?", arrayOf(beforeTs.toString()))
        }
    }

    fun setStar(id: Long, starred: Boolean) {
        w.update(
            "msg",
            ContentValues().apply { put("starred", if (starred) 1 else 0) },
            "id=?",
            arrayOf(id.toString())
        )
    }

    fun setChoice(id: Long, choice: String?) {
        w.update(
            "msg",
            ContentValues().apply { put("choice", choice) },
            "id=?",
            arrayOf(id.toString())
        )
    }

    // 发送失败的原因挂在用户那条消息上；重发时清掉
    fun setFailed(id: Long, err: String?) {
        w.update(
            "msg",
            ContentValues().apply { put("failed", err) },
            "id=?",
            arrayOf(id.toString())
        )
    }

    // 导出用：整库按时间顺序拿出来
    fun all(): List<Msg> {
        val c = w.query("msg", null, null, null, null, null, "id ASC")
        return read(c)
    }

    // 取 id < beforeId 的最近 limit 条，按时间正序返回
    fun pageBefore(beforeId: Long, limit: Int): List<Msg> {
        val c = w.query(
            "msg", null, "id < ?", arrayOf(beforeId.toString()),
            null, null, "id DESC", limit.toString()
        )
        return read(c).reversed()
    }

    fun pageAfter(afterId: Long, limit: Int): List<Msg> {
        val c = w.query(
            "msg", null, "id > ?", arrayOf(afterId.toString()),
            null, null, "id ASC", limit.toString()
        )
        return read(c)
    }

    // 以 id 为中心取一窗：前 before 条 + 自己及其后 after 条
    fun window(id: Long, before: Int, after: Int): List<Msg> {
        val pre = pageBefore(id, before)
        val c = w.query(
            "msg", null, "id >= ?", arrayOf(id.toString()),
            null, null, "id ASC", after.toString()
        )
        return pre + read(c)
    }

    // 以 id 为锚点取一窗（前后都有），保证点搜索结果后后面还有内容
    fun around(id: Long, limit: Int): List<Msg> {
        val before = pageBefore(id, limit / 3)
        val after = w.query(
            "msg", null, "id >= ?", arrayOf(id.toString()),
            null, null, "id ASC", (limit - before.size).toString()
        ).let { read(it) }
        return before + after
    }

    // 全历史图片按消息顺序铺平（看图时左右滑的范围）
    fun allImages(): List<String> {
        val out = ArrayList<String>()
        w.rawQuery(
            "SELECT image_url FROM msg WHERE image_url IS NOT NULL AND image_url != '' ORDER BY id ASC",
            null
        ).use {
            while (it.moveToNext()) out.addAll(parseImages(it.getString(0)))
        }
        return out
    }

    fun hasOlder(id: Long): Boolean = pageBefore(id, 1).isNotEmpty()
    fun hasNewer(id: Long): Boolean = pageAfter(id, 1).isNotEmpty()

    fun count(): Int {
        w.rawQuery("SELECT COUNT(*) FROM msg", null).use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun starCount(): Int {
        w.rawQuery("SELECT COUNT(*) FROM msg WHERE starred = 1", null).use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun firstTs(): Long {
        w.rawQuery("SELECT MIN(ts) FROM msg WHERE ts > 0", null).use {
            return if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else 0L
        }
    }

    fun search(q: String, limit: Int): List<Msg> {
        val esc = q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        val c = w.rawQuery(
            "SELECT id, role, text, image_url, starred, ts, audio_url FROM msg " +
                "WHERE text LIKE ? ESCAPE '\\' ORDER BY id DESC LIMIT ?",
            arrayOf("%$esc%", limit.toString())
        )
        return read(c)
    }

    fun starredList(limit: Int): List<Msg> {
        val c = w.rawQuery(
            "SELECT id, role, text, image_url, starred, ts, audio_url FROM msg " +
                "WHERE starred = 1 ORDER BY id DESC LIMIT ?",
            arrayOf(limit.toString())
        )
        return read(c)
    }

    fun dropAll() {
        w.delete("msg", null, null)
    }

    fun clearAll() {
        w.delete("msg", null, null)
        w.delete("think", null, null)
        runCatching { w.delete("sqlite_sequence", "name = ?", arrayOf("msg")) }
    }
}

// 旧的 SharedPreferences 记录一次性搬进 SQLite
private fun migratePrefs(ctx: Context, db: ChatDb) {
    if (db.model != DEF_MODEL) return
    if (getModel(ctx) != DEF_MODEL) return
    val raw = sp(ctx).getString("msgs", null) ?: return
    if (raw.isNotEmpty()) {
        try {
            val a = JSONArray(raw)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                db.insert(
                    o.optString("role").ifEmpty { "bot" },
                    o.optString("text"),
                    if (o.has("imageUrl")) o.optString("imageUrl") else null,
                    o.optBoolean("starred", false)
                )
            }
        } catch (_: Exception) {
        }
    }
    sp(ctx).edit().remove("msgs").apply()
}

private fun dbSizeBytes(ctx: Context, model: String = DEF_MODEL): Long {
    val f = ctx.getDatabasePath(dbNameOf(model))
    return if (f.exists()) f.length() else 0L
}

// 每个模型各存一份输入框草稿
private fun getDraft(ctx: Context, model: String): String =
    sp(ctx).getString("draft_" + model, "") ?: ""

private fun setDraft(ctx: Context, model: String, text: String) {
    sp(ctx).edit().putString("draft_" + model, text).apply()
}

// 每个模型上一次查到的余额，存本地，下次进页面直接显示
private fun getBal(ctx: Context, model: String): String =
    sp(ctx).getString("bal_" + model, "") ?: ""

private fun setBal(ctx: Context, model: String, text: String) {
    sp(ctx).edit().putString("bal_" + model, text).apply()
}

// 把 /api/balance 的返回拼成一句人话
private fun balToText(j: JSONObject): String {
    if (!j.optBoolean("ok")) return j.optString("error", "没有余额接口")
    val txt = j.optString("text", "")
    if (txt.isNotEmpty()) return txt
    val cur = j.optString("currency", "")
    val sym = if (cur == "CNY") "¥" else if (cur == "USD") "$" else "$cur "
    val rem = j.optString("remaining", "")
    val used = j.optString("used", "")
    return if (used.isNotEmpty() && used != "null") "剩 $sym$rem · 已用 $sym$used" else "$sym$rem"
}

// 把某个模型的全部聊天记录导出成 json，落到应用私有下载目录，返回文件路径
private fun exportChatJson(ctx: Context, model: String): String {
    val arr = JSONArray()
    for (m in ChatDb(ctx, model).all()) {
        val o = JSONObject()
        o.put("id", m.id)
        o.put("role", m.role)
        o.put("text", m.text)
        if (!m.imageUrl.isNullOrBlank()) o.put("images", JSONArray(parseImages(m.imageUrl)))
        if (!m.audioUrl.isNullOrBlank()) o.put("audio", m.audioUrl)
        if (!m.videoUrl.isNullOrBlank()) o.put("video", m.videoUrl)
        if (m.starred) o.put("starred", true)
        if (!m.failed.isNullOrBlank()) o.put("failed", m.failed)
        o.put("ts", m.ts)
        arr.put(o)
    }
    val root = JSONObject()
    root.put("model", model)
    root.put("exportedAt", System.currentTimeMillis())
    root.put("count", arr.length())
    root.put("messages", arr)
    val base = ctx.getExternalFilesDir(null) ?: ctx.filesDir
    val dir = File(base, "export").apply { mkdirs() }
    val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
        .format(java.util.Date())
    val f = File(dir, "chat_${model}_$stamp.json")
    f.writeText(root.toString(2))
    return f.absolutePath
}

private fun fmtBytes(n: Long): String = when {
    n < 1024 -> "$n B"
    n < 1024 * 1024 -> String.format("%.1f KB", n / 1024.0)
    else -> String.format("%.2f MB", n / (1024.0 * 1024.0))
}

// ---------------- 网络 ----------------

data class Part(val type: String, val text: String, val url: String)

data class Progress(val stage: String = "", val elapsed: Int = 0, val idle: Int = 0, val thinking: String = "")

data class PendingJob(
    val key: Int,
    val progress: Progress,
    val model: String = "deepseek",
    val msgId: Long = 0,
    val jobId: String? = null,
    val cancelling: Boolean = false
)

private fun imageToBase64(path: String): String? {
    return try {
    val real = if (path.startsWith("file://")) Uri.parse(path).path ?: path else path
    val bmp = BitmapFactory.decodeFile(real) ?: return null
    val maxSide = 1600
    val scale = minOf(1f, maxSide.toFloat() / maxOf(bmp.width, bmp.height))
    val small = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * scale).toInt().coerceAtLeast(1),
            (bmp.height * scale).toInt().coerceAtLeast(1),
            true
        )
    } else bmp
    val bos = ByteArrayOutputStream()
    small.compress(Bitmap.CompressFormat.JPEG, 85, bos)
    Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

private fun savePicked(ctx: Context, uri: Uri): String? {
    return try {
    val dir = File(ctx.filesDir, "picked").apply { mkdirs() }
    val f = File(dir, "img_${System.currentTimeMillis()}_${(0..9999).random()}.jpg")
    ctx.contentResolver.openInputStream(uri)?.use { inp ->
        f.outputStream().use { out -> inp.copyTo(out) }
    } ?: return null
    "file://" + f.absolutePath
    } catch (e: Exception) {
        Log.e("icmbot-share", "savePicked failed for $uri", e)
        null
    }
}

private const val SAVED_PREFS = "icmbot_saved_images"

private fun sha256Hex(b: ByteArray): String =
    java.security.MessageDigest.getInstance("SHA-256")
        .digest(b).joinToString("") { "%02x".format(it) }

private fun fetchImageBytes(src: String): ByteArray {
    if (src.startsWith("http")) {
        // 可能是外部 CDN 的图，走不钉扎的图片客户端
        val res = IMG_HTTP.newCall(Request.Builder().url(src).build()).execute()
        res.use {
            if (!it.isSuccessful) throw RuntimeException("HTTP ${it.code}")
            return it.body?.bytes() ?: throw RuntimeException("空响应")
        }
    }
    val real = if (src.startsWith("file://")) Uri.parse(src).path ?: src else src
    return File(real).readBytes()
}

private fun isSavedHash(ctx: Context, h: String): Boolean =
    ctx.getSharedPreferences(SAVED_PREFS, Context.MODE_PRIVATE).getBoolean(h, false)

private fun markSavedHash(ctx: Context, h: String) {
    ctx.getSharedPreferences(SAVED_PREFS, Context.MODE_PRIVATE)
        .edit().putBoolean(h, true).apply()
}

private data class SaveOutcome(val ok: Boolean, val dup: Boolean, val msg: String?)

// force=false 时，内容哈希已经存过就返回 dup，让界面二次确认
private fun saveImageToGallery(
    ctx: Context,
    src: String,
    force: Boolean = false
): SaveOutcome {
    return try {
        val bytes = fetchImageBytes(src)
        if (bytes.isEmpty()) return SaveOutcome(false, false, "空响应")
        val h = sha256Hex(bytes)
        if (!force && isSavedHash(ctx, h)) return SaveOutcome(false, true, h)
        // GIF 原样落盘，重新编码就只剩第一帧
        val isGif = bytes.size > 6 &&
            bytes[0].toInt() == 'G'.code && bytes[1].toInt() == 'I'.code &&
            bytes[2].toInt() == 'F'.code
        val bmp: Bitmap? = if (isGif) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (!isGif && bmp == null) return SaveOutcome(false, false, "图片解码失败")
        val ext = if (isGif) "gif" else "png"
        val mime = if (isGif) "image/gif" else "image/png"
        val name = "icmbot_${h.take(8)}_${System.currentTimeMillis()}.$ext"
        val write: (java.io.OutputStream) -> Boolean = { out ->
            if (isGif) {
                out.write(bytes)
                out.flush()
                true
            } else {
                bmp!!.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
        if (Build.VERSION.SDK_INT >= 29) {
            val cv = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, mime)
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/icmbot")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = ctx.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv
            ) ?: return SaveOutcome(false, false, "无法写入相册")
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    if (!write(out)) return SaveOutcome(false, false, "写文件失败")
                } ?: return SaveOutcome(false, false, "打不开输出流")
                val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                ctx.contentResolver.update(uri, done, null, null)
            } catch (e: Exception) {
                runCatching { ctx.contentResolver.delete(uri, null, null) }
                return SaveOutcome(false, false, e.message ?: e.javaClass.simpleName)
            }
        } else {
            if (ContextCompat.checkSelfPermission(
                    ctx, Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) return SaveOutcome(false, false, "没有存储权限")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "icmbot"
            )
            if (!dir.exists() && !dir.mkdirs()) return SaveOutcome(false, false, "建目录失败")
            val f = File(dir, name)
            FileOutputStream(f).use { out ->
                if (!write(out)) return SaveOutcome(false, false, "写文件失败")
            }
            MediaScannerConnection.scanFile(ctx, arrayOf(f.absolutePath), arrayOf(mime), null)
        }
        markSavedHash(ctx, h)
        SaveOutcome(true, false, null)
    } catch (e: Exception) {
        SaveOutcome(false, false, e.message ?: e.javaClass.simpleName)
    }
}

private suspend fun apiChatStart(
    base: String,
    device: String,
    token: String,
    text: String,
    images: List<String> = emptyList(),
    model: String = "deepseek",
    provider: String = "",
    quoteImgs: List<String> = emptyList(),
    quoteVideo: String? = null,
    choiceId: Long = 0
): String = withContext(Dispatchers.IO) {
    val jb = JSONObject().put("text", text).put("mode", "async").put("model", model)
        .put("provider", provider)
    if (choiceId > 0) jb.put("choice_id", choiceId)
    if (images.isNotEmpty()) {
        val arr = JSONArray()
        images.forEach { arr.put(JSONObject().put("data", it)) }
        jb.put("images", arr)
    }
    // 引用的是带图/视频的消息时，把那几条媒体地址也报给网关，它翻回本地文件喂给模型看
    if (quoteImgs.isNotEmpty() || !quoteVideo.isNullOrBlank()) {
        val qo = JSONObject()
        if (quoteImgs.isNotEmpty()) qo.put("images", JSONArray(quoteImgs))
        if (!quoteVideo.isNullOrBlank()) qo.put("video", quoteVideo)
        jb.put("quote", qo)
    }
    val body = jb.toString()
        .toRequestBody("application/json".toMediaType())
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/chat")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post(body)
        .build()
    HTTP.newCall(req).execute().use { resp ->
        val s = resp.body?.string() ?: ""
        if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code} $s")
        val json = JSONObject(s)
        if (!json.optBoolean("ok", false)) {
            throw RuntimeException(json.optString("error", "failed"))
        }
        val id = json.optString("job_id")
        if (id.isEmpty()) throw RuntimeException("没有 job_id（网关版本太旧？）")
        id
    }
}

private data class AnswerRes(
    val ok: Boolean,
    val expired: Boolean,
    val error: String = ""
)

private suspend fun apiAnswer(
    base: String,
    device: String,
    token: String,
    choiceId: Long,
    text: String,
    source: String
): AnswerRes = withContext(Dispatchers.IO) {
    val jb = JSONObject()
        .put("choice_id", choiceId)
        .put("text", text)
        .put("source", source)
    val body = jb.toString().toRequestBody("application/json".toMediaType())
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/answer")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post(body)
        .build()
    HTTP.newCall(req).execute().use { resp ->
        val s = resp.body?.string() ?: ""
        if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code} $s")
        val j = JSONObject(s)
        val err = j.optString("error", "")
        AnswerRes(
            ok = j.optBoolean("ok", false),
            expired = j.optBoolean("expired", false) || err == "expired",
            error = err
        )
    }
}

// ---------------- 前台 SSE 通知 ----------------

private val SSE_HTTP: OkHttpClient by lazy {
    HTTP.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(0, TimeUnit.MILLISECONDS)
        .build()
}

private data class SseEvent(
    val id: Long,
    val text: String,
    val kind: String,
    val images: List<String> = emptyList(),
    val choiceId: Long = 0,
    val options: List<String> = emptyList(),
    val llm: Boolean = false,
    val choiceOf: Long = 0
)

private fun sseImageUrl(base: String, raw: String): String {
    val u = raw.trim()
    if (u.startsWith("http://") || u.startsWith("https://") || u.startsWith("file://")) return u
    return base.trimEnd('/') + if (u.startsWith("/")) u else "/$u"
}

private fun sseLastIdKey(base: String): String =
    "sse_last_event_id_" + base.trimEnd('/').hashCode()

private fun getSseLastId(ctx: Context, base: String): Long =
    sp(ctx).getLong(sseLastIdKey(base), 0L)

private fun setSseLastId(ctx: Context, base: String, id: Long) {
    sp(ctx).edit().putLong(sseLastIdKey(base), id).apply()
}

// 前台 SSE 长连接：阻塞读流直到断开或被取消（取消时 call.cancel() 打断读）
private suspend fun sseStream(
    base: String,
    device: String,
    token: String,
    lastId: Long,
    onConnected: () -> Unit,
    onEvent: suspend (SseEvent) -> Unit
) {
    val reqB = Request.Builder()
        .url(base.trimEnd('/') + "/api/events")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .header("Accept", "text/event-stream")
        .get()
    if (lastId > 0) reqB.header("Last-Event-ID", lastId.toString())
    val call = SSE_HTTP.newCall(reqB.build())
    val job = coroutineContext[Job]
    val handle = job?.invokeOnCompletion { call.cancel() }
    try {
        withContext(Dispatchers.IO) {
            call.execute().use { resp ->
                if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code}")
                onConnected()
                val src = resp.body?.source() ?: throw RuntimeException("empty body")
                val dataLines = ArrayList<String>()
                var evId = 0L
                while (true) {
                    val line = src.readUtf8Line() ?: break
                    if (line.isEmpty()) {
                        if (dataLines.isEmpty()) continue
                        val payload = dataLines.joinToString("\n")
                        dataLines.clear()
                        val fallback = evId
                        evId = 0L
                        val o = runCatching { JSONObject(payload) }.getOrNull() ?: continue
                        val id = o.optLong("id", fallback).let { if (it > 0) it else fallback }
                        val text = o.optString("text", "")
                        val kind = o.optString("kind", "")
                        val imgArr = o.optJSONArray("images")
                        val images = ArrayList<String>(imgArr?.length() ?: 0)
                        if (imgArr != null) {
                            for (i in 0 until imgArr.length()) {
                                val u = imgArr.optString(i, "")
                                if (u.isNotBlank()) images.add(u)
                            }
                        }
                        val choiceId = o.optLong("choice_id", 0L)
                        val llm = o.optBoolean("llm", false)
                        val choiceOf = o.optLong("choice_of", 0L)
                        val optArr = o.optJSONArray("options")
                        val options = ArrayList<String>(optArr?.length() ?: 0)
                        if (optArr != null) {
                            for (i in 0 until optArr.length()) {
                                val s = optArr.optString(i, "")
                                if (s.isNotEmpty()) options.add(s)
                            }
                        }
                        if (text.isNotEmpty() || images.isNotEmpty() || kind == "choice") {
                            onEvent(
                                SseEvent(
                                    id, text, kind, images,
                                    choiceId, options, llm, choiceOf
                                )
                            )
                        }
                        continue
                    }
                    if (line.startsWith(":")) continue
                    val colon = line.indexOf(':')
                    val field = if (colon >= 0) line.substring(0, colon) else line
                    var value = if (colon >= 0) line.substring(colon + 1) else ""
                    if (value.startsWith(" ")) value = value.substring(1)
                    when (field) {
                        "data" -> dataLines.add(value)
                        "id" -> value.trim().toLongOrNull()?.let { evId = it }
                    }
                }
            }
        }
    } finally {
        handle?.dispose()
    }
}

private suspend fun apiJob(
    base: String,
    device: String,
    token: String,
    jobId: String
): JSONObject = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/job/" + jobId)
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    POLL_HTTP.newCall(req).execute().use { resp ->
        val s = resp.body?.string() ?: ""
        if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code} $s")
        JSONObject(s)
    }
}

private suspend fun apiJobCancel(
    base: String,
    device: String,
    token: String,
    jobId: String
): JSONObject = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/job/" + jobId + "/cancel")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post("{}".toRequestBody("application/json".toMediaType()))
        .build()
    HTTP.newCall(req).execute().use { resp ->
        val s = resp.body?.string() ?: ""
        if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code} $s")
        val json = JSONObject(s)
        if (!json.optBoolean("ok", false)) throw RuntimeException(json.optString("error", "failed"))
        json
    }
}

// 服务器状态检查：连接/读取都等 20 秒，沿用同一个钉扎证书客户端
private val CHECK_HTTP: OkHttpClient by lazy {
    HTTP.newBuilder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
}

private class GatewayAuthException : Exception("网关拒绝访问")

private fun checkErrorText(e: Throwable): String {
    val raw = e.message ?: ""
    if (e is GatewayAuthException) return "网关拒绝访问"
    if (raw.contains("HTTP 401") || raw.contains("HTTP 403")) return "网关拒绝访问"
    if (e is java.net.SocketTimeoutException ||
        raw.contains("timeout", true) || raw.contains("timed out", true)
    ) return "连接超时"
    return "连接失败：" + raw.ifEmpty { e.javaClass.simpleName }
}

private data class CheckItem(val id: String, val title: String, val kind: String)

private suspend fun apiChecks(
    base: String,
    device: String,
    token: String
): List<CheckItem> = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/checks")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    CHECK_HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (r.code == 401 || r.code == 403) throw GatewayAuthException()
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        val json = JSONObject(s)
        if (!json.optBoolean("ok", false)) throw RuntimeException(json.optString("error", "failed"))
        val arr = json.optJSONArray("checks") ?: JSONArray()
        val out = ArrayList<CheckItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id")
            if (id.isEmpty()) continue
            out.add(CheckItem(id, o.optString("title").ifEmpty { id }, o.optString("kind", "shell")))
        }
        out
    }
}

private suspend fun apiCheckRun(
    base: String,
    device: String,
    token: String,
    id: String
): JSONObject = withContext(Dispatchers.IO) {
    val body = JSONObject().put("id", id).toString()
        .toRequestBody("application/json".toMediaType())
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/checks/run")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post(body)
        .build()
    CHECK_HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (r.code == 401 || r.code == 403) throw GatewayAuthException()
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private fun parseParts(j: JSONObject): List<Part> {
    val arr = j.optJSONArray("parts") ?: JSONArray()
    val out = ArrayList<Part>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        when (o.optString("type")) {
            "text" -> out.add(Part("text", o.optString("text"), ""))
            "image" -> out.add(Part("image", "", o.optString("url")))
            "audio" -> out.add(Part("audio", "", o.optString("url")))
            "video" -> out.add(Part("video", "", o.optString("url")))
        }
    }
    return out
}

private suspend fun apiPersonaGet(
    base: String,
    device: String,
    token: String,
    model: String,
    personaId: String = ""
): JSONObject = withContext(Dispatchers.IO) {
    val q = if (personaId.isEmpty()) "" else "&persona_id=" + java.net.URLEncoder.encode(personaId, "UTF-8")
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/persona?model=" + model + q)
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private suspend fun apiPersonaSet(
    base: String,
    device: String,
    token: String,
    model: String,
    prompt: String,
    personaId: String = ""
): JSONObject = withContext(Dispatchers.IO) {
    val body = JSONObject().put("model", model).put("system_prompt", prompt)
        .also { if (personaId.isNotEmpty()) it.put("persona_id", personaId) }
        .toString()
        .toRequestBody("application/json".toMediaType())
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/persona")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post(body)
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private suspend fun apiPersonasList(
    base: String,
    device: String,
    token: String,
    model: String
): JSONObject = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/personas?model=" + java.net.URLEncoder.encode(model, "UTF-8"))
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private suspend fun apiPersonaSelect(
    base: String,
    device: String,
    token: String,
    model: String,
    personaId: String
): JSONObject = withContext(Dispatchers.IO) {
    val body = JSONObject().put("model", model).put("persona_id", personaId)
        .toString()
        .toRequestBody("application/json".toMediaType())
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/persona/select")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post(body)
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private suspend fun apiBalance(
    base: String,
    device: String,
    token: String,
    model: String,
    provider: String
): JSONObject = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(
            base.trimEnd('/') + "/api/balance?model=" +
                java.net.URLEncoder.encode(model, "UTF-8") +
                "&provider=" + java.net.URLEncoder.encode(provider, "UTF-8")
        )
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private data class ModelOption(
    val providerId: String,
    val model: String,
    val enabled: Boolean,
    val label: String
)

private suspend fun apiModels(
    base: String,
    device: String,
    token: String
): JSONObject = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/models")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

private fun parseModelOptions(j: JSONObject): List<ModelOption> {
    val arr = j.optJSONArray("models") ?: return emptyList()
    val out = ArrayList<ModelOption>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val pid = o.optString("provider_id").trim()
        if (pid.isEmpty()) continue
        val m = o.optString("model").trim()
        val label = o.optString("label").trim().ifEmpty { m.ifEmpty { pid } }
        out.add(ModelOption(pid, m, o.optBoolean("enable", true), label))
    }
    return out
}

private fun modelOptionMatches(opt: ModelOption, providerId: String): Boolean =
    opt.providerId == providerId ||
        (opt.model.isNotEmpty() && opt.providerId + "/" + opt.model == providerId)

private fun modelGroupOf(providerId: String): String {
    val pid = providerId.trim()
    val head = pid.substringBefore('/').trim()
    return when {
        head.isNotEmpty() -> head
        pid.isNotEmpty() -> pid
        else -> "其他"
    }
}

private suspend fun apiPersonaDelete(
    base: String,
    device: String,
    token: String,
    personaId: String
): JSONObject = withContext(Dispatchers.IO) {
    val body = JSONObject().put("persona_id", personaId).toString()
        .toRequestBody("application/json".toMediaType())
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/persona/delete")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .post(body)
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

// 圈＋菜单项：网关 /api/menu 下发，app 只认 action 里的内置动作，其他都是发一句话
data class MenuItem(
    val id: String,
    val title: String,
    val icon: String = "",
    val iconUrl: String = "",
    val send: String = "",
    val action: String = "",
    val ops: List<String> = emptyList()
)

// App 自己支持的能力；菜单项要求的 ops 不全在这张表里就置灰
private val APP_MENU_OPS = setOf("send_text", "pick_image", "clipboard_xhs", "kc_logs", "local_script")

private fun menuSupported(m: MenuItem): Boolean {
    if (m.ops.any { it !in APP_MENU_OPS }) return false
    if (m.action.isNotEmpty() && m.action !in APP_MENU_OPS &&
        !m.action.startsWith("local_script:")
    ) return false
    return true
}

// 纯本地执行功能（不走网关/接口交互）
private fun isLocalMenu(m: MenuItem): Boolean =
    m.action.startsWith("local_script:")

private fun parseMenu(j: JSONObject, base: String): List<MenuItem> {
    val arr = j.optJSONArray("menu") ?: return emptyList()
    val out = ArrayList<MenuItem>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val id = o.optString("id").trim()
        if (id.isEmpty()) continue
        val u = o.optString("icon_url").trim()
        val opsArr = o.optJSONArray("ops")
        val ops = ArrayList<String>()
        if (opsArr != null) for (k in 0 until opsArr.length()) {
            val v = opsArr.optString(k).trim()
            if (v.isNotEmpty()) ops.add(v)
        }
        out.add(
            MenuItem(
                id = id,
                title = o.optString("title").ifEmpty { id },
                icon = o.optString("icon"),
                iconUrl = if (u.startsWith("/")) base.trimEnd('/') + u else u,
                send = o.optString("send"),
                action = o.optString("action"),
                ops = ops
            )
        )
    }
    return out
}

private suspend fun apiMenu(
    base: String,
    device: String,
    token: String
): List<MenuItem> = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/menu")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        parseMenu(JSONObject(s), base)
    }
}

private data class LocalScriptItem(val id: String, val code: String)

private suspend fun apiScripts(
    base: String,
    device: String,
    token: String
): List<LocalScriptItem> = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/scripts")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        val j = JSONObject(s)
        if (!j.optBoolean("ok", true)) {
            throw RuntimeException(j.optString("error").ifEmpty { "请求失败" })
        }
        val arr = j.optJSONArray("scripts") ?: JSONArray()
        val out = ArrayList<LocalScriptItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            if (id.isEmpty() || id.startsWith(".") || id.contains('/') || id.contains('\\')) continue
            out.add(LocalScriptItem(id, o.optString("code")))
        }
        out
    }
}

private data class KcLogItem(
    val name: String,
    val title: String,
    val time: String,
    val status: String,
    val rc: Int? = null
)

private suspend fun apiKcLogs(
    base: String,
    device: String,
    token: String
): List<KcLogItem> = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/kc_logs")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        val j = JSONObject(s)
        if (!j.optBoolean("ok", true)) {
            throw RuntimeException(j.optString("error").ifEmpty { "请求失败" })
        }
        val arr = j.optJSONArray("items") ?: JSONArray()
        val out = ArrayList<KcLogItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            if (name.isEmpty()) continue
            out.add(
                KcLogItem(
                    name = name,
                    title = o.optString("title").trim().ifEmpty { name },
                    time = o.optString("time").trim(),
                    status = o.optString("status").trim(),
                    rc = if (o.has("rc") && !o.isNull("rc")) o.optInt("rc") else null
                )
            )
        }
        out.sortedByDescending { it.time }
    }
}

private suspend fun apiKcCheck(
    base: String,
    device: String,
    token: String,
    log: String
): String = withContext(Dispatchers.IO) {
    val enc = java.net.URLEncoder.encode(log, "UTF-8").replace("+", "%20")
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/kc_check?log=" + enc + "&explain=1")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        val j = JSONObject(s)
        if (!j.optBoolean("ok", true)) {
            throw RuntimeException(
                j.optString("error").ifEmpty { j.optString("text").ifEmpty { "请求失败" } }
            )
        }
        j.optString("text")
    }
}

private fun defaultMenu(): List<MenuItem> = listOf(
    MenuItem("pick", "发图", "builtin:pick", action = "pick_image", ops = listOf("pick_image")),
    MenuItem("xhs", "小红书", "builtin:xhs", action = "clipboard_xhs", ops = listOf("clipboard_xhs"))
)

private fun saveMenuCache(ctx: Context, list: List<MenuItem>) {
    val arr = JSONArray()
    list.forEach { m ->
        arr.put(
            JSONObject()
                .put("id", m.id).put("title", m.title).put("icon", m.icon)
                .put("icon_url", m.iconUrl).put("send", m.send).put("action", m.action)
                .put("ops", JSONArray(m.ops))
        )
    }
    sp(ctx).edit().putString("menu_cache", arr.toString()).apply()
}

private fun loadMenuCache(ctx: Context): List<MenuItem> {
    val s = sp(ctx).getString("menu_cache", "") ?: ""
    if (s.isEmpty()) return emptyList()
    return runCatching { parseMenu(JSONObject().put("menu", JSONArray(s)), "") }.getOrDefault(emptyList())
}

private fun getMenuOrder(ctx: Context): List<String> =
    (sp(ctx).getString("menu_order", "") ?: "").split(",").filter { it.isNotBlank() }

private fun saveMenuOrder(ctx: Context, ids: List<String>) {
    sp(ctx).edit().putString("menu_order", ids.joinToString(",")).apply()
}

// 按本地记下的顺序排；没排过的放后面，网关新加的排最后
private fun orderMenu(list: List<MenuItem>, order: List<String>): List<MenuItem> {
    if (order.isEmpty()) return list
    val idx = order.withIndex().associate { it.value to it.index }
    return list.sortedBy { idx[it.id] ?: (order.size + 1) }
}

private suspend fun apiHealth(base: String): String = withContext(Dispatchers.IO) {
    val req = Request.Builder().url(base.trimEnd('/') + "/api/health").get().build()
    HTTP.newCall(req).execute().use { r ->
        "HTTP ${r.code} ${r.body?.string() ?: ""}"
    }
}

private suspend fun fetchLatestApk(
    base: String,
    device: String,
    token: String
): JSONObject = withContext(Dispatchers.IO) {
    val req = Request.Builder()
        .url(base.trimEnd('/') + "/api/apk/latest")
        .header("X-Device-Id", device)
        .header("X-Token", token)
        .get()
        .build()
    HTTP.newCall(req).execute().use { r ->
        val s = r.body?.string() ?: ""
        if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code} $s")
        JSONObject(s)
    }
}

// ---------------- UI ----------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        APP_CTX = applicationContext
        handleSharedImages(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        appFontName.value = getFontName(applicationContext)
        appLatinName.value = getLatinName(applicationContext)
        appModel.value = getModel(applicationContext)
        loadProfileForModel(applicationContext, appModel.value)
        setContent {
            CompositionLocalProvider(
                LocalChatFont provides famOfName(appFontName.value),
                LocalLatinFam provides famOfName(appLatinName.value)
            ) {
                ThemeColorAnimator()
                MaterialTheme(colorScheme = icmDark()) {
                    Surface(Modifier.fillMaxSize(), color = BgColor) {
                        App()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedImages(intent)
    }

    // 分享进来的 Uri 读权限随 Intent 走，必须在这里同步复制成本地文件，不能拖到异步之后
    private fun handleSharedImages(raw: Intent?) {
        try {
            val intent = raw ?: return
            val action = intent.action ?: return
            if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return
            val uris = mutableListOf<Uri>()
            if (action == Intent.ACTION_SEND) {
                @Suppress("DEPRECATION")
                runCatching { intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM) }.getOrNull()?.let { uris.add(it) }
            }
            // 有些分享方把 Uri 当字符串塞进 EXTRA_STREAM
            intent.getStringExtra(Intent.EXTRA_STREAM)?.takeIf { it.isNotBlank() }?.let {
                try {
                    uris.add(Uri.parse(it))
                } catch (e: Exception) {
                    Log.e("icmbot-share", "坏掉的 Uri 字符串: $it", e)
                }
            }
            if (action == Intent.ACTION_SEND_MULTIPLE) {
                @Suppress("DEPRECATION")
                val list = runCatching { intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM) }.getOrNull()
                if (list != null) {
                    uris.addAll(list)
                } else {
                    @Suppress("DEPRECATION")
                    runCatching { intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM) }.getOrNull()?.let { uris.add(it) }
                }
            }
            intent.clipData?.let { cd ->
                for (i in 0 until cd.itemCount) cd.getItemAt(i).uri?.let { uris.add(it) }
            }
            val uniqueUris = uris.distinct()
            Log.d("icmbot-share", "action=$action uris=${uniqueUris.size}")
            // 消费掉，避免 Activity 重建时把同一张图再导入一遍
            intent.clipData = null
            intent.removeExtra(Intent.EXTRA_STREAM)
            if (uniqueUris.isEmpty()) {
                Toast.makeText(applicationContext, "分享里没有图片", Toast.LENGTH_SHORT).show()
                return
            }
            val paths = uniqueUris.take(9).mapNotNull { savePicked(applicationContext, it) }
            if (paths.isEmpty()) {
                Toast.makeText(applicationContext, "分享的图片读取失败", Toast.LENGTH_SHORT).show()
                return
            }
            sharedPendingImgs.addAll(paths)
            shareTick.value = shareTick.value + 1
            Toast.makeText(applicationContext, "已接收 ${paths.size} 张分享图片", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("icmbot-share", "handleSharedImages failed", e)
            Toast.makeText(applicationContext, "分享的图片读取失败", Toast.LENGTH_SHORT).show()
        }
    }
}

// 换模型、改颜色时目标色一变就立刻开始 1s 渐变，屏幕上用的始终是 anim 值
@Composable
private fun ThemeColorAnimator() {
    val iconState = animateColorAsState(appAccent.value, tween(1000), label = "iconColor")
    val themeState = animateColorAsState(appTheme.value, tween(1000), label = "themeColor")
    // 必须在组合期读一次：只在 SideEffect 里读订阅不上，动画跑完也不会重组，会一直慢一拍
    val iconNow = iconState.value
    val themeNow = themeState.value
    SideEffect {
        appAccentAnim.value = iconNow
        appThemeAnim.value = themeNow
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun App() {
    val ctx = LocalContext.current
    val imageLoader = remember { buildImageLoader(ctx) }
    var url by remember { mutableStateOf(getUrl(ctx)) }
    var device by remember { mutableStateOf(getDevice(ctx)) }
    var token by remember { mutableStateOf(getToken(ctx)) }
    var fp by remember { mutableStateOf(getFp(ctx)) }
    val model = appModel.value
    val db = remember(model) { ChatDb(ctx, model) }
    val firstPage = remember(model) {
        migratePrefs(ctx, db)
        db.pageBefore(Long.MAX_VALUE, PAGE_SIZE)
    }
    var msgs by remember { mutableStateOf(firstPage) }
    var hasMore by remember { mutableStateOf(firstPage.size >= PAGE_SIZE) }
    var hasNewer by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var initialScrollDone by remember { mutableStateOf(false) }
    var flashId by remember { mutableStateOf<Long?>(null) }
    var input by remember { mutableStateOf(getDraft(ctx, model)) }
    var quote by remember { mutableStateOf<String?>(null) }
    var quoteImgs by remember { mutableStateOf<List<String>>(emptyList()) }
    var quoteVideo by remember { mutableStateOf<String?>(null) }
    val pending = remember { mutableStateListOf<PendingJob>() }
    val jobHandles = remember { mutableMapOf<Int, Job>() }
    val cancelFinishers = remember { mutableMapOf<Int, suspend () -> Unit>() }
    var nextJobKey by remember { mutableStateOf(1) }
    var showSettings by remember { mutableStateOf(token.isEmpty() || getFp(ctx).isEmpty()) }
    var showSearch by remember { mutableStateOf(false) }
    var showStars by remember { mutableStateOf(false) }
    var showStatus by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showModels by remember { mutableStateOf(false) }
    var showChatRoom by remember { mutableStateOf(false) }
    val chatRoomMsgs = remember { mutableStateListOf<ChatRoomMsg>() }
    var bottomTick by remember { mutableStateOf(0) }
    // 只有用户自己呆在底部时才跟着新消息滚；划上去之后就不许再拽人
    var stickBottom by remember { mutableStateOf(true) }
    // 划上去之后来了几条新消息，下箭头右上角的小气泡用
    var unreadCount by remember { mutableStateOf(0) }
    // 每个模型上次停在哪：第一条可见消息的 id + 偏移
    var shownModel by remember { mutableStateOf(model) }
    var restoreTick by remember { mutableStateOf(0) }
    var pendingRestore by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var selectingId by remember { mutableStateOf<Long?>(null) }
    var clearSelTick by remember { mutableStateOf(0) }
    var thinkRev by remember { mutableStateOf(0) }
    var fontSize by remember { mutableStateOf(getFontSize(ctx)) }
    val pendingImgs = remember { mutableStateListOf<String>() }
    // 系统分享进来的图片消费进输入框，最多 9 张，不自动发送
    val shareTickNow = shareTick.value
    LaunchedEffect(shareTickNow) {
        if (sharedPendingImgs.isNotEmpty()) {
            pendingImgs.addAll(sharedPendingImgs.take((9 - pendingImgs.size).coerceAtLeast(0)))
            sharedPendingImgs.clear()
        }
    }
    // 圈＋菜单：只在本地没缓存时补一份兜底的，之后要更新得手动点刷新
    val menuList = remember { mutableStateListOf<MenuItem>() }
    LaunchedEffect(Unit) {
        if (menuList.isEmpty()) {
            val cached = loadMenuCache(ctx)
            if (cached.isNotEmpty()) {
                menuList.addAll(orderMenu(cached, getMenuOrder(ctx)))
            } else {
                menuList.addAll(defaultMenu())
            }
        }
    }
    var viewer by remember { mutableStateOf<List<String>?>(null) }
    var viewerIdx by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(9)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val paths = withContext(Dispatchers.IO) {
                    uris.mapNotNull { savePicked(ctx, it) }
                }
                pendingImgs.addAll(paths.take(9 - pendingImgs.size))
            }
        }
    }
    val listState = rememberLazyListState()
    // 不在底部时冒一个下箭头出来
    val atBottom by remember {
        derivedStateOf { !listState.canScrollForward }
    }
    // 滚动是用户在拖/惯性才算“人到底了”；只是列表自己变高不算
    LaunchedEffect(Unit) {
        snapshotFlow { listState.isScrollInProgress to listState.canScrollForward }
            .collect { (moving, canFwd) ->
                if (moving) stickBottom = !canFwd
                else if (!canFwd) stickBottom = true
            }
    }
    LaunchedEffect(atBottom) {
        if (atBottom) unreadCount = 0
    }
    // 前台时连网关 SSE 收 CI 通知；退后台立即断开，靠 QQ 通知兜底
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, url, device, token, db, model) {
        if (url.isBlank() || device.isBlank() || token.isBlank()) {
            onDispose { }
        } else {
            var connJob: Job? = null
            val start: () -> Unit = {
                if (connJob == null || connJob?.isActive != true) {
                    connJob = scope.launch {
                        var lastId = getSseLastId(ctx, url)
                        var backoff = 3000L
                        while (isActive) {
                            try {
                                sseStream(
                                    base = url,
                                    device = device,
                                    token = token,
                                    lastId = lastId,
                                    onConnected = { backoff = 3000L },
                                    onEvent = { ev ->
                                        if (!(ev.id > 0 && ev.id <= lastId)) {
                                            if (ev.kind == "message" && ev.choiceOf > 0) {
                                                // 老版本用的文本降级消息，新版跳过但照样推进 lastId
                                                if (ev.id > 0) {
                                                    lastId = ev.id
                                                    withContext(Dispatchers.IO) { setSseLastId(ctx, url, ev.id) }
                                                }
                                            } else {
                                                val isMsg = ev.kind == "message"
                                                val isChoice = ev.kind == "choice"
                                                val text = if (isMsg) ev.text.trim() else ev.text
                                                val imgs = if (isMsg) ev.images.map { sseImageUrl(url, it) } else emptyList()
                                                val choiceJson = if (isChoice) {
                                                    JSONObject()
                                                        .put("id", ev.choiceId)
                                                        .put("options", JSONArray(ev.options))
                                                        .put("llm", ev.llm)
                                                        .put("state", "pending")
                                                        .put("chosen", "")
                                                        .toString()
                                                } else null
                                                val m = if (text.isNotEmpty() || imgs.isNotEmpty() || isChoice) runCatching {
                                                    withContext(Dispatchers.IO) {
                                                        db.insert("bot", text, encodeImages(imgs), choice = choiceJson)
                                                    }
                                                }.getOrNull() else null
                                                if (m != null) {
                                                    if (ev.id > 0) {
                                                        lastId = ev.id
                                                        withContext(Dispatchers.IO) { setSseLastId(ctx, url, ev.id) }
                                                    }
                                                    withContext(Dispatchers.Main) {
                                                        if (appModel.value == model) {
                                                            val wasBottom = atBottom
                                                            msgs = msgs + m
                                                            if (!wasBottom) unreadCount += 1
                                                            bottomTick++
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                // 断线/异常，下面退避重连
                            }
                            if (!isActive) break
                            delay(backoff)
                            backoff = (backoff * 2).coerceAtMost(30_000L)
                        }
                    }
                }
            }
            val stop: () -> Unit = {
                connJob?.cancel()
                connJob = null
            }
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> start()
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> stop()
                    else -> {}
                }
            }
            lifecycle.addObserver(observer)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
            onDispose {
                lifecycle.removeObserver(observer)
                stop()
            }
        }
    }
    val focus = LocalFocusManager.current
    val kb = LocalSoftwareKeyboardController.current
    val inputFocus = remember { FocusRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    val imeNow by rememberUpdatedState(imeBottom)

    BackHandler(enabled = showSettings && token.isNotEmpty()) { showSettings = false }
    BackHandler(enabled = showSearch) { showSearch = false }
    BackHandler(enabled = showStars) { showStars = false }
    BackHandler(enabled = showStatus) { showStatus = false }
    BackHandler(enabled = showProfile) { showProfile = false }
    BackHandler(enabled = showModels) { showModels = false }
    BackHandler(enabled = showChatRoom) { showChatRoom = false }

    // 切模型：换到该模型自己的库，把消息列表整个换掉
    LaunchedEffect(model) {
        // 先把上一个模型停的位置记下来（记消息 id，翻过旧页也对得上）
        if (shownModel != model) {
            val idx0 = listState.firstVisibleItemIndex
            val mid = msgs.getOrNull(idx0)?.id
            if (mid != null) chatScrollMem[shownModel] = mid to listState.firstVisibleItemScrollOffset
            else chatScrollMem.remove(shownModel)
        }
        val page = withContext(Dispatchers.IO) {
            migratePrefs(ctx, db)
            db.pageBefore(Long.MAX_VALUE, PAGE_SIZE)
        }
        msgs = page
        stickBottom = true
        unreadCount = 0
        hasMore = page.size >= PAGE_SIZE
        hasNewer = false
        loadingMore = false
        selectingId = null
        flashId = null
        quote = null
        quoteImgs = emptyList()
        quoteVideo = null
        input = getDraft(ctx, model)
        shownModel = model
        // 切回来就回到上次停的消息，找不到那条（换了窗口）才回底部
        val mem = chatScrollMem[model]
        val memo = mem?.second ?: 0
        val at = if (mem == null) -1 else page.indexOfFirst { it.id == mem.first }
        if (at >= 0) {
            pendingRestore = at to memo
            restoreTick++
        } else {
            bottomTick++
        }
    }

    // 还原滚到上次那条消息的位置
    LaunchedEffect(restoreTick) {
        val pr = pendingRestore ?: return@LaunchedEffect
        pendingRestore = null
        withFrameNanos { }
        listState.scrollToItem(pr.first.coerceIn(0, (msgs.size - 1).coerceAtLeast(0)), pr.second)
        stickBottom = false
        initialScrollDone = true
    }

    val jumpTo: (Msg) -> Unit = { m ->
        scope.launch {
            // 以目标消息为中心载入一瓦片，滑到上下边界再续页
            val win = withContext(Dispatchers.IO) {
                db.window(m.id, JUMP_WIN / 2, JUMP_WIN / 2)
            }
            if (win.isNotEmpty()) {
                val oldest = win.first().id
                val newest = win.last().id
                val more = withContext(Dispatchers.IO) { db.hasOlder(oldest) }
                val newer = withContext(Dispatchers.IO) { db.hasNewer(newest) }
                msgs = win
                hasMore = more
                hasNewer = newer
                loadingMore = false
                delay(80)
                val idx = win.indexOfFirst { it.id == m.id }
                if (idx >= 0) listState.scrollToItem(idx)
                stickBottom = false
                flashId = m.id
            }
        }
    }

    LaunchedEffect(flashId) {
        val id = flashId ?: return@LaunchedEffect
        delay(5000)
        if (flashId == id) flashId = null
    }

    // 只有当人本来就在底部时才跟着新消息滚；划上去以后一切都不许把人拽下来
    LaunchedEffect(bottomTick, pending.size, imeBottom) {
        // 正在选中文字时（比如键盘收起引起 imeBottom 变化）不要抢着滚到底，不然气泡被回收，选择就没了
        if (stickBottom && selectingId == null && msgs.isNotEmpty()) {
            listState.animateToRealBottom()
        }
        initialScrollDone = true
    }

    // 设置里清了思考数据：把当前内存里每条消息的思考文本重新查一遍
    LaunchedEffect(thinkRev) {
        if (thinkRev == 0) return@LaunchedEffect
        val refreshed = withContext(Dispatchers.IO) {
            msgs.map { it.copy(thinking = db.thinkingOf(it.id)) }
        }
        msgs = refreshed
    }

    // 滑到顶续旧页，滑到底续新页
    LaunchedEffect(hasMore, hasNewer) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.canScrollForward }
            .collect { (i, canFwd) ->
                if (!initialScrollDone || loadingMore) return@collect
                if (hasMore && i <= 1) {
                    loadingMore = true
                    scope.launch {
                        val oldest = msgs.firstOrNull()?.id ?: Long.MAX_VALUE
                        val page = withContext(Dispatchers.IO) {
                            db.pageBefore(oldest, PAGE_SIZE)
                        }
                        if (page.isEmpty()) {
                            hasMore = false
                        } else {
                            msgs = page + msgs
                            if (page.size < PAGE_SIZE) hasMore = false
                        }
                        loadingMore = false
                    }
                } else if (hasNewer && !canFwd) {
                    loadingMore = true
                    scope.launch {
                        val newest = msgs.lastOrNull()?.id ?: 0L
                        val page = withContext(Dispatchers.IO) {
                            db.pageAfter(newest, PAGE_SIZE)
                        }
                        if (page.isEmpty()) {
                            hasNewer = false
                        } else {
                            msgs = msgs + page
                            if (page.size < PAGE_SIZE) hasNewer = false
                        }
                        loadingMore = false
                    }
                }
            }
    }

    val viewing = viewer
    if (viewing != null) {
        ImageViewer(viewing, viewerIdx, imageLoader) { viewer = null }
        return
    }

    if (showSettings) {
        SettingsPanel(
            font0 = fontSize,
            onFont = { v ->
                fontSize = v
                setFontSize(ctx, v)
            },
            fontFam0 = appFontName.value,
            onFontFam = { v ->
                appFontName.value = v
                setFontName(ctx, v)
            },
            latin0 = appLatinName.value,
            onLatin = { v ->
                appLatinName.value = v
                setLatinName(ctx, v)
            },
            url0 = url,
            dev0 = device,
            tok0 = token,
            fp0 = fp,
            onSave = { u, d, t, f ->
                url = u
                device = d
                token = t
                fp = f
                setCfg(ctx, u, d, t, f)
                showSettings = false
            },
            onStore = { u, d, t, f ->
                url = u
                device = d
                token = t
                fp = f
                setCfg(ctx, u, d, t, f)
            },
            onBack = { showSettings = false },
            onThinkCleared = { thinkRev++ }
        )
        return
    }

    if (showSearch) {
        SearchPanel(
            db = db,
            onPick = { m ->
                showSearch = false
                jumpTo(m)
            },
            onBack = { showSearch = false }
        )
        return
    }

    if (showModels) {
        ModelsPanel(
            url = url,
            device = device,
            token = token,
            onPick = {
                setModel(ctx, it)
                showModels = false
            },
            onBack = { showModels = false }
        )
        return
    }

    if (showProfile) {
        ProfilePanel(
            db = db,
            url = url,
            device = device,
            token = token,
            onBack = { showProfile = false },
            onModels = { showModels = true }
        )
        return
    }

    if (showStars) {
        StarsPanel(
            db = db,
            onPick = { m ->
                showStars = false
                jumpTo(m)
            },
            onBack = { showStars = false }
        )
        return
    }

    if (showChatRoom) {
        ChatRoomPanel(
            messages = chatRoomMsgs,
            onBack = { showChatRoom = false }
        )
        return
    }

    if (showStatus) {
        ServerStatusPanel(
            url = url,
            device = device,
            token = token,
            onBack = { showStatus = false }
        )
        return
    }

    fun updateChoiceState(
        dbNow: ChatDb,
        sendModel: String,
        msgId: Long,
        raw: String?,
        state: String,
        chosen: String
    ) {
        val next = choiceStateJson(raw, state, chosen) ?: return
        if (appModel.value == sendModel) {
            msgs = msgs.map { if (it.id == msgId) it.copy(choice = next) else it }
        }
        scope.launch(Dispatchers.IO) { dbNow.setChoice(msgId, next) }
    }

    // 起一个发送任务：成功就把回复插进来，失败就挂在那条用户消息上，气泡旁边出感叹号
    fun startSend(
        dbNow: ChatDb,
        sendModel: String,
        userMsg: Msg,
        choiceId: Long = 0,
        onStarted: (() -> Unit)? = null
    ) {
        val t = userMsg.text
        val imgs = parseImages(userMsg.imageUrl)
        val qImgs = parseImages(userMsg.quoteImgs)
        val qVid = userMsg.quoteVideo
        val sendProvider = getProviderId(ctx, sendModel)
        val key = nextJobKey++
        pending.add(PendingJob(key, Progress("已投递", 0, 0), sendModel, userMsg.id))
        val pushMsg: (Msg) -> Unit = { m ->
            if (appModel.value == sendModel) {
                val wasBottom = atBottom
                msgs = msgs + m
                if (!wasBottom) unreadCount += 1
                bottomTick++
            }
        }
        val markFailed: (String) -> Unit = { err ->
            if (appModel.value == sendModel) {
                msgs = msgs.map { if (it.id == userMsg.id) it.copy(failed = err) else it }
            }
            scope.launch(Dispatchers.IO) { dbNow.setFailed(userMsg.id, err) }
        }
        val pushCancelled: suspend () -> Unit = {
            val cm = withContext(Dispatchers.IO) {
                dbNow.insert("bot", "已中断", cancelled = true)
            }
            pushMsg(cm)
        }
        cancelFinishers[key] = pushCancelled
        val handle = scope.launch {
            try {
                val b64s = if (imgs.isEmpty()) emptyList() else withContext(Dispatchers.IO) {
                    imgs.mapNotNull { imageToBase64(it) }
                }
                // 被引用消息里的图：服务器上的直接报地址，本机存的转成 base64 带上
                val qB64s = if (qImgs.isEmpty()) emptyList() else withContext(Dispatchers.IO) {
                    qImgs.mapNotNull { u ->
                        if (u.startsWith("http://") || u.startsWith("https://")) u
                        else imageToBase64(u)
                    }
                }
                val setStage: (String) -> Unit = { st ->
                    val i = pending.indexOfFirst { it.key == key }
                    if (i >= 0) {
                        val pg = pending[i].progress
                        pending[i] = pending[i].copy(progress = pg.copy(stage = st))
                    }
                }
                // 发请求 / 轮询的公共重试：掉线就显示“正在重试 x/3”，连上就接着走
                suspend fun <T> netRetry(block: suspend () -> T): T {
                    var n = 0
                    while (true) {
                        try {
                            return block()
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            if (!netRetryable(e) || n >= NET_RETRY_MAX) throw e
                            n++
                            setStage("正在重试 $n/$NET_RETRY_MAX")
                            delay(NET_RETRY_GAP)
                        }
                    }
                }
                val setJobId: (String) -> Unit = { id ->
                    val i = pending.indexOfFirst { it.key == key }
                    if (i >= 0) pending[i] = pending[i].copy(jobId = id)
                }
                var jobId = netRetry { apiChatStart(url, device, token, t, b64s, sendModel, sendProvider, quoteImgs = qB64s, quoteVideo = qVid, choiceId = choiceId) }
                setJobId(jobId)
                onStarted?.invoke()
                var resubmit = 0
                var waitMs = 1000L
                while (true) {
                    delay(waitMs)
                    waitMs = 1000L
                    // 插件重启会把任务清掉，遇到 404 就自动重投一次
                    // 网络抽风（超时/断一下）：重试 3 次，每次隔 5 秒；连上了就继续正常显示
                    var retryN = 0
                    var j: JSONObject? = null
                    while (j == null) {
                        try {
                            j = apiJob(url, device, token, jobId)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            val raw = e.message ?: ""
                            if (raw.contains("HTTP 404") && resubmit < 2) {
                                resubmit++
                                jobId = netRetry { apiChatStart(url, device, token, t, b64s, sendModel, sendProvider, quoteImgs = qB64s, quoteVideo = qVid, choiceId = choiceId) }
                                setJobId(jobId)
                            } else if (!netRetryable(e) || retryN >= NET_RETRY_MAX) {
                                throw e
                            } else {
                                retryN++
                                setStage("正在重试 $retryN/$NET_RETRY_MAX")
                                delay(NET_RETRY_GAP)
                                waitMs = 0L
                            }
                        }
                    }
                    val jj = j ?: continue
                    val st = jj.optString("state")
                    if (st == "done") {
                        val parts = parseParts(jj)
                        val texts = parts.filter { it.type == "text" }
                            .joinToString("\n") { it.text }.trim()
                        val rImgs = parts.filter { it.type == "image" }.map { it.url }
                        val audios = parts.filter { it.type == "audio" }.map { it.url }
                        val videos = parts.filter { it.type == "video" }.map { it.url }
                        val thinking = jj.optString("thinking")
                        var thinkLeft = thinking.ifBlank { null }
                        val takeThink: () -> String? = {
                            val t = thinkLeft
                            thinkLeft = null
                            t
                        }
                        if (texts.isNotEmpty()) {
                            pushMsg(dbNow.insert("bot", texts, thinking = takeThink()))
                        }
                        if (rImgs.isNotEmpty()) {
                            pushMsg(dbNow.insert("bot", "", encodeImages(rImgs), thinking = takeThink()))
                        }
                        for (au in audios) {
                            pushMsg(dbNow.insert("bot", "", null, audioUrl = au, thinking = takeThink()))
                        }
                        for (vd in videos) {
                            pushMsg(dbNow.insert("bot", "", null, videoUrl = vd, thinking = takeThink()))
                        }
                        break
                    }
                    if (st == "error") {
                        val err = jj.optString("error")
                        if (err == "cancelled") {
                            pushCancelled()
                            break
                        }
                        throw RuntimeException(
                            when (err) {
                                "timeout" -> "等太久了，模型那边没回"
                                else -> err.ifEmpty { "出错了" }
                            }
                        )
                    }
                    val np = Progress(
                        stage = j.optString("stage").ifEmpty { "处理中" },
                        elapsed = jj.optDouble("elapsed", 0.0).toInt(),
                        idle = jj.optDouble("idle", 0.0).toInt(),
                        thinking = jj.optString("thinking")
                    )
                    val idx = pending.indexOfFirst { it.key == key }
                    if (idx >= 0) pending[idx] = pending[idx].copy(progress = np)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val raw = e.message ?: e.javaClass.simpleName
                markFailed(
                    if (raw.contains("401")) "没通过验证：去设置里把 Token 重新贴一下（服务器给的那串）"
                    else if (netRetryable(e)) "重试 $NET_RETRY_MAX 次都没连上：" + raw
                    else "出错了：" + raw
                )
            } finally {
                pending.removeAll { it.key == key }
                jobHandles.remove(key)
                cancelFinishers.remove(key)
            }
        }
        jobHandles[key] = handle
        if (pending.none { it.key == key }) {
            jobHandles.remove(key)
            cancelFinishers.remove(key)
        }
    }

    // 长按思考气泡点“中断”：通知网关取消，成功后停掉这一轮轮询，留一条灰色“已中断”
    val cancelJob: (Int) -> Unit = { key ->
        val item = pending.firstOrNull { it.key == key }
        val jid = item?.jobId
        if (item != null && jid != null && !item.cancelling) {
            val idx0 = pending.indexOf(item)
            if (idx0 >= 0) pending[idx0] = item.copy(cancelling = true)
            val onCancelled = cancelFinishers[key]
            scope.launch {
                var ok = false
                var n = 0
                while (true) {
                    try {
                        apiJobCancel(url, device, token, jid)
                        ok = true
                        break
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (!netRetryable(e) || n >= NET_RETRY_MAX) break
                        n++
                        val i = pending.indexOfFirst { it.key == key }
                        if (i >= 0) pending[i] = pending[i].copy(
                            progress = pending[i].progress.copy(stage = "正在中断 $n/$NET_RETRY_MAX")
                        )
                        delay(NET_RETRY_GAP)
                    }
                }
                if (ok) {
                    val still = pending.any { it.key == key }
                    jobHandles.remove(key)?.cancel()
                    pending.removeAll { it.key == key }
                    cancelFinishers.remove(key)
                    if (still && onCancelled != null) {
                        runCatching { onCancelled() }
                    }
                } else {
                    val i = pending.indexOfFirst { it.key == key }
                    if (i >= 0) pending[i] = pending[i].copy(cancelling = false)
                    Toast.makeText(ctx, "中断失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(BgColor)
            .safeDrawingPadding()
            .pointerInput(selectingId) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var moved = false
                    var eaten = down.isConsumed
                    var up = false
                    var dur = 0L
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                        if (ch.isConsumed) eaten = true
                        if ((ch.position - down.position).getDistance() > viewConfiguration.touchSlop) moved = true
                        if (!ch.pressed) {
                            up = true
                            dur = ch.uptimeMillis - down.uptimeMillis
                            break
                        }
                    }
                    val isTap = up && !moved && !eaten && dur <= viewConfiguration.longPressTimeoutMillis
                    if (isTap) {
                        if (selectingId != null) {
                            clearSelTick++
                        } else if (imeNow > 0) {
                            focus.clearFocus()
                            kb?.hide()
                        }
                    }
                }
            }
    ) {
        // 顶栏
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 18.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BotAvatar(
                34,
                Modifier.clickable { showProfile = true }
            )
            Spacer(Modifier.width(10.dp))
            Column(
                Modifier
                    .weight(1f)
                    .clickable { showProfile = true }
            ) {
                Text(botName(), color = TextColor, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(botSub(), color = FaintText, fontSize = 11.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                TopBarSlot({ showChatRoom = true }) { PlusIcon(Accent) }
                TopBarAction("★", Accent, 24) { showStars = true }
                TopBarSlot({ showSearch = true }) { SearchIcon(Accent) }
                TopBarSlot({ showStatus = true }) { LinkGlyph(Accent) }
                TopBarSlot({ showSettings = true }) { GearIcon(Accent) }
            }
        }

        // 消息区
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (msgs.isEmpty()) {
                Text(
                    "唔……这里空空的。\n点右上角「设置」检查一下，然后跟本鱼说话吧。",
                    color = FaintText,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(msgs, key = { _, m -> m.id }) { i, m ->
                        Bubble(
                            m = m,
                            imageLoader = imageLoader,
                            fontSize = fontSize,
                            flash = m.id == flashId,
                            clearTrigger = clearSelTick,
                            retrying = pending.any { it.msgId == m.id && it.model == model },
                            onSelecting = { a ->
                                if (a) selectingId = m.id
                                else if (selectingId == m.id) selectingId = null
                            },
                            onRetry = {
                                if (pending.none { it.msgId == m.id && it.model == model }) {
                                    val dbNow = db
                                    val sendModel = model
                                    val fresh = m.copy(failed = null)
                                    msgs = msgs.map { if (it.id == m.id) fresh else it }
                                    scope.launch(Dispatchers.IO) { dbNow.setFailed(m.id, null) }
                                    bottomTick++
                                    startSend(dbNow, sendModel, fresh)
                                }
                            },
                            onToggleStar = {
                                // 菜单本身 focusable=false，不动焦点，键盘就不收
                                val copy = msgs.toMutableList()
                                val nm = copy[i].copy(starred = !copy[i].starred)
                                copy[i] = nm
                                msgs = copy
                                scope.launch(Dispatchers.IO) { db.setStar(nm.id, nm.starred) }
                            },
                            onQuote = {
                                val src = m.text
                                    .ifEmpty { if (m.audioUrl != null) "[语音]" else if (m.videoUrl != null) "[视频]" else "[图片]" }
                                    .replace("\n", " ")
                                quote = src.take(200)
                                quoteImgs = parseImages(m.imageUrl)
                                quoteVideo = m.videoUrl
                                scope.launch {
                                    delay(80)
                                    runCatching { inputFocus.requestFocus() }
                                }
                            },
                            onOpenImage = { list, idx ->
                                focus.clearFocus()
                                kb?.hide()
                                val target = list.getOrNull(idx)
                                scope.launch {
                                    val all = withContext(Dispatchers.IO) { db.allImages() }
                                    val full = if (target != null && target in all) all else list
                                    val at = if (target != null) full.indexOf(target) else -1
                                    viewerIdx = (if (at >= 0) at else idx)
                                        .coerceIn(0, (full.size - 1).coerceAtLeast(0))
                                    viewer = full
                                }
                            },
                            onChoose = { optionText ->
                                val raw = m.choice
                                val co = raw?.let { runCatching { JSONObject(it) }.getOrNull() }
                                val cid = co?.optLong("id", 0L) ?: 0L
                                val isLlm = co?.optBoolean("llm", false) ?: false
                                val st = co?.optString("state", "pending") ?: "pending"
                                if (raw != null && cid > 0 && st == "pending") {
                                    val dbNow = db
                                    val sendModel = model
                                    if (isLlm) {
                                        val userMsg = dbNow.insert("user", optionText)
                                        val wasBottom = atBottom
                                        msgs = msgs + userMsg
                                        if (!wasBottom) unreadCount += 1
                                        bottomTick++
                                        startSend(dbNow, sendModel, userMsg, cid) {
                                            updateChoiceState(dbNow, sendModel, m.id, raw, "answered", optionText)
                                        }
                                    } else {
                                        scope.launch {
                                            val res = try {
                                                apiAnswer(url, device, token, cid, optionText, "option")
                                            } catch (e: kotlinx.coroutines.CancellationException) {
                                                throw e
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    ctx,
                                                    "发送失败：" + (e.message ?: e.javaClass.simpleName),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                return@launch
                                            }
                                            if (res.ok) {
                                                val userMsg = withContext(Dispatchers.IO) {
                                                    dbNow.insert("user", optionText)
                                                }
                                                updateChoiceState(dbNow, sendModel, m.id, raw, "answered", optionText)
                                                if (appModel.value == sendModel) {
                                                    val wasBottom = atBottom
                                                    msgs = msgs + userMsg
                                                    if (!wasBottom) unreadCount += 1
                                                    bottomTick++
                                                }
                                            } else if (res.expired) {
                                                updateChoiceState(dbNow, sendModel, m.id, raw, "expired", "")
                                                Toast.makeText(ctx, "选择已超时", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(
                                                    ctx,
                                                    "发送失败：" + res.error.ifBlank { "未知错误" },
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    }
                    itemsIndexed(pending.filter { it.model == model }, key = { _, it -> "p${it.key}" }) { _, job ->
                        TypingBubble(job.progress, job.jobId, job.cancelling, fontSize) { cancelJob(job.key) }
                    }
                }
            }
            if (msgs.isNotEmpty() && !atBottom && selectingId == null) {
                val working = pending.any { it.model == model }
                Box(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 12.dp)) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3A5C82))
                            .border(1.dp, Accent.copy(alpha = 0.5f), CircleShape)
                            .clickable {
                                scope.launch { listState.animateToRealBottom() }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("↓", color = Color(0xFFF2F7FF), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    if (working) {
                        // 模型还在跑：不放箭头，放一个小转圈
                        val sp = rememberInfiniteTransition(label = "jumpSpin")
                        val ang by sp.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
                            label = "jumpAngle"
                        )
                        Canvas(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-3).dp)
                                .size(12.dp)
                                .graphicsLayer { rotationZ = ang }
                        ) {
                            drawArc(
                                color = Color(0xFFF2F7FF),
                                startAngle = -90f,
                                sweepAngle = 250f,
                                useCenter = false,
                                style = Stroke(width = size.width * 0.15f, cap = StrokeCap.Round)
                            )
                        }
                    } else if (unreadCount > 0) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .height(15.dp)
                                .defaultMinSize(minWidth = 15.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0596B))
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (unreadCount > 99) "99+" else "$unreadCount",
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    fontSize = 9.sp,
                                    lineHeight = 9.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                    }
                }
            }
        }

        // 引用条
        val q = quote
        if (q != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(BarColor)
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "引用：" + q,
                    color = FaintText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { quote = null; quoteImgs = emptyList(); quoteVideo = null },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(30.dp)
                ) {
                    Text("✕", color = FaintText, fontSize = 14.sp)
                }
            }
        }

        // 输入区
        var toolOpen by remember { mutableStateOf(false) }
        val clipboard = LocalClipboardManager.current
        var kcPickOpen by remember { mutableStateOf(false) }
        var kcBusy by remember { mutableStateOf(false) }
        var scriptBusy by remember { mutableStateOf(false) }
        var kcItems by remember { mutableStateOf<List<KcLogItem>?>(null) }
        var kcPickError by remember { mutableStateOf("") }
        var kcTempSeq by remember { mutableStateOf(0L) }
        fun loadKcLogs() {
            kcBusy = true
            kcPickError = ""
            scope.launch {
                runCatching { apiKcLogs(url, device, token) }
                    .onSuccess { kcItems = it }
                    .onFailure { kcPickError = it.message ?: "请求失败" }
                kcBusy = false
            }
        }
        fun submitMsg(rawInput: String, localImgs: List<String>, clearInput: Boolean) {
            val raw = rawInput.trim()
            if (raw.isEmpty() && localImgs.isEmpty()) return
            if (raw.isNotEmpty() && !raw.startsWith("/") && localImgs.isEmpty() && quote == null) {
                val pendingAns = msgs.asSequence().mapNotNull { bm ->
                    if (bm.role != "bot") return@mapNotNull null
                    val c = bm.choice
                    if (c.isNullOrBlank()) return@mapNotNull null
                    val o = runCatching { JSONObject(c) }.getOrNull() ?: return@mapNotNull null
                    if (o.optBoolean("llm", false)) return@mapNotNull null
                    if (o.optString("state", "pending") != "pending") return@mapNotNull null
                    val cid = o.optLong("id", 0L)
                    if (cid <= 0) return@mapNotNull null
                    bm to cid
                }.minByOrNull { it.second }
                if (pendingAns != null) {
                    val (targetMsg, cid) = pendingAns
                    if (clearInput) {
                        input = ""
                        setDraft(ctx, model, "")
                        pendingImgs.clear()
                    }
                    val dbNow = db
                    val sendModel = model
                    val targetChoice = targetMsg.choice
                    scope.launch {
                        val res = try {
                            apiAnswer(url, device, token, cid, raw, "text")
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            if (clearInput) {
                                input = raw
                                setDraft(ctx, sendModel, raw)
                            }
                            Toast.makeText(
                                ctx,
                                "发送失败：" + (e.message ?: e.javaClass.simpleName),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@launch
                        }
                        if (res.ok) {
                            val userMsg = withContext(Dispatchers.IO) { dbNow.insert("user", raw) }
                            updateChoiceState(dbNow, sendModel, targetMsg.id, targetChoice, "answered", raw)
                            if (appModel.value == sendModel) {
                                val wasBottom = atBottom
                                msgs = msgs + userMsg
                                if (!wasBottom) unreadCount += 1
                                bottomTick++
                            }
                        } else if (res.expired) {
                            updateChoiceState(dbNow, sendModel, targetMsg.id, targetChoice, "expired", "")
                            Toast.makeText(ctx, "选择已超时", Toast.LENGTH_SHORT).show()
                            submitMsg(raw, localImgs, false)
                        } else {
                            if (clearInput) {
                                input = raw
                                setDraft(ctx, sendModel, raw)
                            }
                            Toast.makeText(
                                ctx,
                                "发送失败：" + res.error.ifBlank { "未知错误" },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    return
                }
            }
            val pendingLlmAns = if (raw.isNotEmpty() && !raw.startsWith("/") && localImgs.isEmpty() && quote == null) {
                msgs.asSequence().mapNotNull { bm ->
                    if (bm.role != "bot") return@mapNotNull null
                    val c = bm.choice
                    if (c.isNullOrBlank()) return@mapNotNull null
                    val o = runCatching { JSONObject(c) }.getOrNull() ?: return@mapNotNull null
                    if (!o.optBoolean("llm", false)) return@mapNotNull null
                    if (o.optString("state", "pending") != "pending") return@mapNotNull null
                    val cid = o.optLong("id", 0L)
                    if (cid <= 0) return@mapNotNull null
                    bm to cid
                }.minByOrNull { it.second }
            } else null
            val t = if (raw.isNotEmpty()) quote?.let { q ->
                val quoted = q.trim().split("\n").joinToString("\n") { "> $it" }
                "$quoted\n\n$raw"
            } ?: raw else ""
            if (clearInput) {
                input = ""
                setDraft(ctx, model, "")
                pendingImgs.clear()
            }
            val usedQuote = raw.isNotEmpty() && quote != null
            val qImgs = encodeImages(quoteImgs)
            val qVid = quoteVideo
            quote = null
            quoteImgs = emptyList()
            quoteVideo = null
            val sendModel = model
            val dbNow = db
            if (hasNewer) {
                // 之前跳到旧消息看过，发新消息时把窗口挪回最新
                msgs = dbNow.pageBefore(Long.MAX_VALUE, PAGE_SIZE)
                hasMore = msgs.size >= PAGE_SIZE
                hasNewer = false
            }
            val userMsg = dbNow.insert(
                "user", t, encodeImages(localImgs),
                quoteImgs = if (usedQuote) qImgs else null,
                quoteVideo = if (usedQuote) qVid else null
            )
            val wasBottom = atBottom
            msgs = msgs + userMsg
            if (!wasBottom) unreadCount += 1
            bottomTick++
            startSend(dbNow, sendModel, userMsg, pendingLlmAns?.second ?: 0L)
            pendingLlmAns?.let { (targetMsg, _) ->
                updateChoiceState(dbNow, sendModel, targetMsg.id, targetMsg.choice, "answered", raw)
            }
        }
        Column(Modifier.fillMaxWidth().background(BarColor)) {
            if (pendingImgs.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 10.dp, end = 10.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pendingImgs.forEachIndexed { i, u ->
                        ImageThumb(u, imageLoader) { pendingImgs.removeAt(i) }
                    }
                }
            }
            if (toolOpen) {
                var toolEdit by remember { mutableStateOf(false) }
                val toolScroll = rememberScrollState()
                // 一个菜单项连同间距的实际步长，拖动越过它就算换位
                val stepPx = with(LocalDensity.current) { 34.dp.toPx() }
                val dragId = remember { mutableStateOf<String?>(null) }
                val dragX = remember { mutableFloatStateOf(0f) }
                fun swapMenu(i: Int, j: Int) {
                    val a = menuList[i]
                    menuList[i] = menuList[j]
                    menuList[j] = a
                    saveMenuOrder(ctx, menuList.map { it.id })
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 8.dp, top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier
                            .weight(1f)
                            .horizontalScroll(toolScroll, enabled = !toolEdit),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        menuList.forEach { m ->
                            val idx = menuList.indexOfFirst { it.id == m.id }
                            key(m.id) {
                                // 被挤开的项：先按旧位置的差值偏移，再滑回新位置
                                val shift = remember { Animatable(0f) }
                                var shownIdx by remember { mutableStateOf(idx) }
                                LaunchedEffect(idx) {
                                    if (shownIdx != idx) {
                                        val delta = (shownIdx - idx) * stepPx
                                        shownIdx = idx
                                        if (dragId.value == m.id) {
                                            shift.snapTo(0f)
                                        } else {
                                            shift.snapTo(delta)
                                            shift.animateTo(
                                                0f,
                                                tween(170, easing = FastOutSlowInEasing)
                                            )
                                        }
                                    }
                                }
                                val isDragging = toolEdit && dragId.value == m.id
                                val dragMod = if (toolEdit) Modifier.pointerInput(m.id, toolEdit) {
                                    detectDragGestures(
                                        onDragStart = {
                                            dragId.value = m.id
                                            dragX.floatValue = 0f
                                        },
                                        onDragCancel = {
                                            dragId.value = null
                                            dragX.floatValue = 0f
                                        },
                                        onDragEnd = {
                                            dragId.value = null
                                            dragX.floatValue = 0f
                                        },
                                        onDrag = { ch, drag ->
                                            ch.consume()
                                            dragX.floatValue += drag.x
                                            val i = menuList.indexOfFirst { it.id == m.id }
                                            if (i >= 0) {
                                                if (dragX.floatValue > stepPx && i < menuList.lastIndex) {
                                                    swapMenu(i, i + 1)
                                                    dragX.floatValue -= stepPx
                                                } else if (dragX.floatValue < -stepPx && i > 0) {
                                                    swapMenu(i, i - 1)
                                                    dragX.floatValue += stepPx
                                                }
                                            }
                                        }
                                    )
                                } else Modifier
                                Box(
                                    Modifier
                                        .zIndex(if (isDragging) 1f else 0f)
                                        .graphicsLayer {
                                            translationX =
                                                if (isDragging) dragX.floatValue else shift.value
                                            val sc = if (isDragging) 1.15f else 1f
                                            scaleX = sc
                                            scaleY = sc
                                        }
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (toolEdit) Color(0xFF223044)
                                            else if (!menuSupported(m)) Color(0xFF202429)
                                            else Color(0xFF1B2430)
                                        )
                                        .then(
                                            if (toolEdit)
                                                Modifier.border(
                                                    1.dp,
                                                    Accent.copy(alpha = 0.55f),
                                                    RoundedCornerShape(10.dp)
                                                )
                                            else Modifier
                                        )
                                        .then(dragMod)
                                        .clickable(enabled = !toolEdit) {
                                            if (!menuSupported(m)) {
                                                Toast.makeText(ctx, "请升级最新App", Toast.LENGTH_SHORT).show()
                                            } else when {
                                                m.action == "kc_logs" || m.id == "kc" -> {
                                                    toolOpen = false
                                                    kcPickOpen = true
                                                    loadKcLogs()
                                                }
                                                m.action == "pick_image" -> {
                                                    toolOpen = false
                                                    pickLauncher.launch(
                                                        PickVisualMediaRequest(
                                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                                        )
                                                    )
                                                }
                                                m.action == "clipboard_xhs" -> {
                                                    val cm = ctx.getSystemService(ClipboardManager::class.java)
                                                    val txt = cm?.primaryClip?.getItemAt(0)
                                                        ?.coerceToText(ctx)?.toString().orEmpty()
                                                    val link = xhsLinkOf(txt)
                                                    if (link == null) {
                                                        Toast.makeText(ctx, "解析小红书链接失败", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        toolOpen = false
                                                        submitMsg("/xhs $link", emptyList(), false)
                                                    }
                                                }
                                                m.action.startsWith("local_script:") -> {
                                                    val scriptId = m.action.removePrefix("local_script:")
                                                    if (scriptId.isEmpty() || scriptId.contains('/') ||
                                                        scriptId.contains('\\') || scriptId.startsWith(".")
                                                    ) {
                                                        Toast.makeText(
                                                            ctx, "脚本还没同步，请先刷新功能菜单", Toast.LENGTH_SHORT
                                                        ).show()
                                                    } else {
                                                        val scriptFile = File(ctx.filesDir, "local_scripts/$scriptId.js")
                                                        if (!scriptFile.isFile) {
                                                            Toast.makeText(
                                                                ctx, "脚本还没同步，请先刷新功能菜单", Toast.LENGTH_SHORT
                                                            ).show()
                                                        } else if (!scriptBusy) {
                                                            scriptBusy = true
                                                            toolOpen = false
                                                            val cm = ctx.getSystemService(ClipboardManager::class.java)
                                                            val clipText = cm?.primaryClip?.getItemAt(0)
                                                                ?.coerceToText(ctx)?.toString().orEmpty()
                                                            val sendModel = model
                                                            val dbNow = db
                                                            scope.launch {
                                                                try {
                                                                    val result = runCatching {
                                                                        LocalScriptEngine.run(ctx, scriptFile, clipText)
                                                                    }.getOrElse { e ->
                                                                        LocalScriptResult(
                                                                            "脚本运行失败：" + (e.message ?: e.javaClass.simpleName),
                                                                            emptyList()
                                                                        )
                                                                    }
                                                                    val added = withContext(Dispatchers.IO) {
                                                                        val list = ArrayList<Msg>()
                                                                        if (result.text.isNotBlank()) {
                                                                            list.add(dbNow.insert("bot", result.text))
                                                                        }
                                                                        if (result.images.isNotEmpty()) {
                                                                            list.add(
                                                                                dbNow.insert(
                                                                                    "bot", "",
                                                                                    encodeImages(result.images)
                                                                                )
                                                                            )
                                                                        }
                                                                        for (v in result.videos) {
                                                                            if (v.isNotBlank()) {
                                                                                list.add(
                                                                                    dbNow.insert(
                                                                                        "bot", "",
                                                                                        null,
                                                                                        videoUrl = v
                                                                                    )
                                                                                )
                                                                            }
                                                                        }
                                                                        list
                                                                    }
                                                                    if (added.isNotEmpty() && appModel.value == sendModel) {
                                                                        val wasBottom = atBottom
                                                                        msgs = msgs + added
                                                                        if (!wasBottom) unreadCount += added.size
                                                                        bottomTick++
                                                                    }
                                                                } finally {
                                                                    scriptBusy = false
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                m.send.isNotEmpty() -> {
                                                    toolOpen = false
                                                    submitMsg(m.send, emptyList(), false)
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) { ToolIcon(m, imageLoader, when {
                                    !menuSupported(m) -> Color(0xFF5A6572)
                                    isLocalMenu(m) -> ToolIconColor
                                    else -> Accent
                                }) }
                            }
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (toolEdit) Color(0xFF9FBEE0) else Color(0xFFDCE6F2)
                            )
                            .clickable {
                                if (toolEdit) saveMenuOrder(ctx, menuList.map { it.id })
                                toolEdit = !toolEdit
                            },
                        contentAlignment = Alignment.Center
                    ) { DragIcon(Color(0xFF2A4563)) }
                    Spacer(Modifier.width(4.dp))
                    var menuBusy by remember { mutableStateOf(false) }
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (menuBusy) Color(0xFF9FBEE0) else Color(0xFFDCE6F2)
                            )
                            .clickable(enabled = !menuBusy) {
                                menuBusy = true
                                scope.launch {
                                    val menuTask = async { runCatching { apiMenu(url, device, token) } }
                                    val scriptsTask = async { runCatching { apiScripts(url, device, token) } }
                                    val menuRes = menuTask.await()
                                    val scriptsRes = scriptsTask.await()
                                    var menuFailed = false
                                    var scriptFailed = false
                                    val fetched = menuRes.getOrNull()
                                    if (!fetched.isNullOrEmpty()) {
                                        // 已有的更新字段、位置不动；网关新加的排到最右
                                        val byId = fetched.associateBy { it.id }
                                        val out = ArrayList<MenuItem>()
                                        menuList.forEach { c -> byId[c.id]?.let { out.add(it) } }
                                        val have = menuList.map { it.id }.toSet()
                                        fetched.forEach { if (it.id !in have) out.add(it) }
                                        menuList.clear()
                                        menuList.addAll(out)
                                        saveMenuCache(ctx, out)
                                        saveMenuOrder(ctx, out.map { it.id })
                                    } else {
                                        menuFailed = true
                                    }
                                    val scripts = scriptsRes.getOrNull()
                                    if (scripts != null) {
                                        withContext(Dispatchers.IO) {
                                            val dir = File(ctx.filesDir, "local_scripts")
                                            if (dir.mkdirs() || dir.isDirectory) {
                                                scripts.forEach { s ->
                                                    val ok = runCatching {
                                                        File(dir, s.id + ".js")
                                                            .writeText(s.code, Charsets.UTF_8)
                                                    }.isSuccess
                                                    if (!ok) scriptFailed = true
                                                }
                                            } else {
                                                scriptFailed = true
                                            }
                                        }
                                    } else {
                                        scriptFailed = true
                                    }
                                    if (menuFailed && scriptFailed) {
                                        Toast.makeText(
                                            ctx, "更新菜单和脚本失败", Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (menuFailed) {
                                        Toast.makeText(ctx, "更新菜单失败", Toast.LENGTH_SHORT).show()
                                    } else if (scriptFailed) {
                                        Toast.makeText(ctx, "同步脚本失败", Toast.LENGTH_SHORT).show()
                                    }
                                    menuBusy = false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { BalRefreshIcon(Color(0xFF2A4563), 0f) }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        toolOpen = !toolOpen
                        if (!toolOpen) saveMenuOrder(ctx, menuList.map { it.id })
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (toolOpen) Color(0xFF223044) else Color.Transparent)
                ) {
                    PlusIcon(Accent)
                }
                Spacer(Modifier.width(4.dp))
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Color(0xFF1B2430))
                    .border(1.dp, Color(0xFF2C3642), RoundedCornerShape(19.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (input.isEmpty()) {
                    Text(
                        "说点什么…",
                        color = FaintText,
                        fontSize = fontSize.sp,
                        fontFamily = LocalChatFont.current
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        setDraft(ctx, model, it)
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(inputFocus),
                    textStyle = TextStyle(
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.4f).sp,
                        fontFamily = LocalChatFont.current,
                        color = TextColor
                    ),
                    visualTransformation = LatinTrans(LocalLatinFam.current),
                    cursorBrush = SolidColor(Accent),
                    maxLines = 8
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { submitMsg(input, pendingImgs.toList(), true) },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp).widthIn(min = 64.dp)
            ) {
                Text("发送", fontSize = fontSize.sp, maxLines = 1, softWrap = false)
            }
            }
        }
        if (kcPickOpen) {
            AlertDialog(
                onDismissRequest = { kcPickOpen = false },
                containerColor = Color(0xFF16202B),
                title = { Text("选择 kc 日志", color = TextColor, fontSize = 16.sp) },
                text = {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (kcBusy) {
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Accent,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("加载中…", color = FaintText, fontSize = 13.sp)
                            }
                        }
                        if (kcPickError.isNotEmpty()) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B2836))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    "加载失败：" + kcPickError,
                                    color = Color(0xFFFF9A94),
                                    fontSize = 13.sp
                                )
                            }
                        }
                        val items = kcItems.orEmpty().take(10)
                        if (!kcBusy && kcPickError.isEmpty() && items.isEmpty()) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B2836))
                                    .padding(horizontal = 12.dp, vertical = 16.dp)
                            ) {
                                Text("没有 kc 日志", color = FaintText, fontSize = 13.sp)
                            }
                        }
                        items.forEach { item ->
                            val isFailed = item.status == "failed" || (item.rc != null && item.rc != 0)
                            val isDone = !isFailed && (item.status == "done" || item.status == "0" || item.status == "rc=0")
                            val isRunning = item.status == "running"
                            val statusLabel = when {
                                isFailed -> "失败"
                                isDone -> "完成"
                                isRunning -> "运行中"
                                else -> item.status
                            }
                            val statusColor = when {
                                isFailed -> Color(0xFFFF8A80)
                                isDone -> Color(0xFF7BD88F)
                                isRunning -> Color(0xFF8FB8E0)
                                else -> FaintText
                            }
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B2836))
                                    .clickable {
                                        kcPickOpen = false
                                        val itemTitle = item.title
                                        val logName = item.name
                                        val dbNow = db
                                        val sendModel = model
                                        kcTempSeq += 1
                                        val tempId = -kcTempSeq
                                        if (hasNewer) {
                                            msgs = dbNow.pageBefore(Long.MAX_VALUE, PAGE_SIZE)
                                            hasMore = msgs.size >= PAGE_SIZE
                                            hasNewer = false
                                        }
                                        val wasBottom = atBottom
                                        msgs = msgs + Msg(
                                            role = "bot",
                                            text = "kc 检查中…",
                                            id = tempId,
                                            ts = System.currentTimeMillis()
                                        )
                                        if (!wasBottom) unreadCount += 1
                                        bottomTick++
                                        scope.launch {
                                            val result = runCatching {
                                                apiKcCheck(url, device, token, logName)
                                            }
                                            val finalText = result.fold(
                                                onSuccess = { t ->
                                                    "【kc 检查】$itemTitle" +
                                                        if (t.isNotEmpty()) "\n$t" else ""
                                                },
                                                onFailure = { e ->
                                                    "kc 检查失败：" + (e.message ?: "请求失败")
                                                }
                                            )
                                            val saved = withContext(Dispatchers.IO) {
                                                runCatching { dbNow.insert("bot", finalText) }.getOrNull()
                                            }
                                            if (appModel.value == sendModel) {
                                                val finalMsg = saved ?: Msg(
                                                    role = "bot",
                                                    text = finalText,
                                                    id = tempId,
                                                    ts = System.currentTimeMillis()
                                                )
                                                msgs = msgs.map {
                                                    if (it.id == tempId) finalMsg else it
                                                }
                                                bottomTick++
                                            }
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    item.title,
                                    color = TextColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        item.time,
                                        color = FaintText,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (statusLabel.isNotEmpty()) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(statusColor.copy(alpha = 0.16f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                statusLabel,
                                                color = statusColor,
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                Text(
                                    item.name,
                                    color = FaintText,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { loadKcLogs() }, enabled = !kcBusy) {
                        Text("刷新", color = Accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { kcPickOpen = false }) {
                        Text("取消", color = FaintText)
                    }
                }
            )
        }
    }
}

// 通用气泡描边：按气泡自己的圆角形状（含小圆角）画，颜色/宽度/呼吸节奏可配，
// fade 是画的时候才读的透明度（动画淡出用），不触发重组
@Composable
fun SearchIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.1f
        drawCircle(
            color = color,
            radius = w * 0.27f,
            center = Offset(w * 0.42f, h * 0.42f),
            style = Stroke(width = sw)
        )
        drawLine(
            color = color,
            start = Offset(w * 0.62f, h * 0.62f),
            end = Offset(w * 0.86f, h * 0.86f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun GearIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val sw = w * 0.095f
        val rOut = w * 0.30f
        for (i in 0 until 8) {
            val a = Math.toRadians((i * 45).toDouble())
            val dx = kotlin.math.cos(a).toFloat()
            val dy = kotlin.math.sin(a).toFloat()
            drawLine(
                color = color,
                start = Offset(c.x + dx * rOut, c.y + dy * rOut),
                end = Offset(c.x + dx * (rOut + w * 0.14f), c.y + dy * (rOut + w * 0.14f)),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        }
        drawCircle(color, radius = w * 0.30f, center = c, style = Stroke(width = sw))
        drawCircle(color, radius = w * 0.13f, center = c, style = Stroke(width = sw))
    }
}

@Composable
fun LinkGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.1f
        val linkW = w * 0.50f
        val linkH = h * 0.38f
        val rad = CornerRadius(linkH / 2f, linkH / 2f)
        withTransform({ rotate(-45f, Offset(w / 2f, h / 2f)) }) {
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.06f, (h - linkH) / 2f),
                size = Size(linkW, linkH),
                cornerRadius = rad,
                style = Stroke(width = sw)
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.44f, (h - linkH) / 2f),
                size = Size(linkW, linkH),
                cornerRadius = rad,
                style = Stroke(width = sw)
            )
        }
    }
}

@Composable
private fun TopBarSlot(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .height(36.dp)
            .defaultMinSize(minWidth = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun TopBarAction(label: String, color: Color, size: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .height(36.dp)
            .defaultMinSize(minWidth = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontSize = size.sp)
    }
}

@Composable
private fun rememberBubbleOutline(
    shape: RoundedCornerShape,
    stops: List<Color>,
    width: Dp = 2.5.dp,
    minAlpha: Float = 0.5f,
    maxAlpha: Float = 1f,
    periodMs: Int = 1300,
    fade: () -> Float = { 1f }
): Modifier {
    val transition = rememberInfiniteTransition(label = "outline")
    val glow by transition.animateFloat(
        initialValue = minAlpha,
        targetValue = maxAlpha,
        animationSpec = infiniteRepeatable(
            tween(periodMs, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "outlineGlow"
    )
    return Modifier.drawBehind {
        val sw = width.toPx()
        val half = sw / 2f
        val inner = Size(size.width - sw, size.height - sw)
        if (inner.width > 0f && inner.height > 0f) {
            // 用气泡形状生成轮廓，按宽度内缩半个描边，避免被 clip 切掉
            val outline = shape.createOutline(inner, layoutDirection, this)
            val rr = (outline as? Outline.Rounded)?.roundRect
            if (rr != null) {
                val path = Path().apply { addRoundRect(rr) }
                val a = glow * fade()
                withTransform({ translate(half, half) }) {
                    drawPath(
                        path = path,
                        brush = Brush.sweepGradient(stops),
                        style = Stroke(width = sw),
                        alpha = a
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberStarBorder(shape: RoundedCornerShape): Modifier =
    rememberBubbleOutline(
        shape = shape,
        stops = GoldStops,
        width = 2.5.dp,
        minAlpha = 0.5f,
        maxAlpha = 1f,
        periodMs = 1300
    )

private val FlashStops = listOf(
    Color(0xFFFF8080),
    Color(0xFFFF2D2D),
    Color(0xFF8B0000),
    Color(0xFFFF2D2D),
    Color(0xFFFF8080)
)

@Composable
private fun rememberFlashBorder(shape: RoundedCornerShape, alpha: Animatable<Float, *>): Modifier =
    rememberBubbleOutline(
        shape = shape,
        stops = FlashStops,
        width = 3.dp,
        minAlpha = 0.35f,
        maxAlpha = 1f,
        periodMs = 650,
        fade = { alpha.value }
    )

@Composable
fun Bubble(
    m: Msg,
    imageLoader: ImageLoader,
    fontSize: Float = 15f,
    flash: Boolean = false,
    clearTrigger: Int = 0,
    retrying: Boolean = false,
    onSelecting: (Boolean) -> Unit = {},
    onRetry: () -> Unit = {},
    onToggleStar: () -> Unit,
    onQuote: () -> Unit,
    onOpenImage: (List<String>, Int) -> Unit = { _, _ -> },
    onChoose: (String) -> Unit = {}
) {
    var optionsOpen by remember(m.id) { mutableStateOf(false) }
    var pendingSelect by remember(m.id) { mutableStateOf(false) }
    var selecting by remember(m.id) { mutableStateOf(false) }
    var thinkOpen by remember(m.id) { mutableStateOf(false) }
    LaunchedEffect(selecting) { onSelecting(selecting) }
    LaunchedEffect(clearTrigger) {
        if (clearTrigger > 0 && selecting) selecting = false
    }
    // 只以 optionsOpen 为 key：待会儿要改 pendingSelect，若把它也放进 key，
    // 一改就会重组、effect 被取消，delay 后面的 selecting = true 永远跑不到
    // 只切状态，不动焦点：键盘开着就让它开着
    LaunchedEffect(optionsOpen) {
        if (!optionsOpen && pendingSelect) {
            delay(120)
            pendingSelect = false
            selecting = true
        }
    }
    val flashA = remember(m.id) { Animatable(0f) }
    LaunchedEffect(flash) {
        if (flash) {
            flashA.snapTo(1f)
        } else if (flashA.value > 0f) {
            flashA.animateTo(0f, tween(5000, easing = LinearEasing))
        }
    }
    val isUser = m.role == "user"
    val shape = if (isUser) {
        RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        // 发失败了：气泡左边挂个感叹号，点一下变圈圈重发
        if (isUser && (retrying || m.failed != null)) {
            Box(
                Modifier
                    .padding(top = 6.dp, end = 4.dp)
                    .size(22.dp)
                    .then(
                        if (retrying) Modifier
                        else Modifier.clip(CircleShape).clickable { onRetry() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (retrying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Accent,
                        strokeWidth = 2.dp
                    )
                } else {
                    Box(
                        Modifier.size(18.dp).clip(CircleShape).background(Color(0xFFE5534B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("!", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        // AI 的气泡左边挂个头像
        if (!isUser) {
            BotAvatar(30, Modifier.padding(top = 2.dp))
            Spacer(Modifier.width(6.dp))
        }
        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
        Column(
            Modifier
                .widthIn(max = 290.dp)
                .clip(shape)
                .background(if (isUser) UserBubble else BotBubble)
                .then(if (m.starred) rememberStarBorder(shape) else Modifier)
                .then(if (flash || flashA.value > 0f) rememberFlashBorder(shape, flashA) else Modifier)
                .pointerInput(m.id) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (awaitLongPressOrCancellation(down.id) != null) optionsOpen = true
                    }
                }
                .padding(horizontal = 13.dp, vertical = 9.dp)
        ) {
            if (m.hasThinking) {
                val tText = m.thinking
                if (!tText.isNullOrEmpty()) {
                    val tSize = (fontSize - 6f).coerceAtLeast(7f)
                    Text(
                        if (thinkOpen) "折叠思考" else "展开思考",
                        color = ThinkText,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(ThinkBg)
                            .border(1.dp, ThinkBorder, RoundedCornerShape(7.dp))
                            .clickable { thinkOpen = !thinkOpen }
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    if (thinkOpen) {
                        Box(
                            Modifier
                                .padding(top = 4.dp, bottom = 4.dp)
                                .fillMaxWidth()
                                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.75f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ThinkBg)
                                .border(1.dp, ThinkBorder, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                tText,
                                color = FaintText,
                                fontSize = tSize.sp,
                                lineHeight = (tSize * 1.35f).sp,
                                fontFamily = LocalChatFont.current,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        "思考已清理",
                        color = FaintText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            if (m.text.isNotEmpty()) {
                val textColor = if (m.cancelled) Color(0xFF7C8796) else TextColor
                if (selecting) {
                    SelectableText(m.text, textColor, fontSize) { selecting = false }
                } else {
                    MdText(m.text, textColor, fontSize)
                }
            }
            if (!isUser && !m.choice.isNullOrBlank()) {
                val choiceObj = remember(m.choice) {
                    runCatching { JSONObject(m.choice!!) }.getOrNull()
                }
                if (choiceObj != null) {
                    val optArr = choiceObj.optJSONArray("options")
                    val opts: List<String> = if (optArr == null) emptyList() else (0 until optArr.length())
                        .map { optArr.optString(it, "") }
                        .filter { it.isNotEmpty() }
                    val cId = choiceObj.optLong("id", 0L)
                    val cState = choiceObj.optString("state", "pending")
                    val chosen = choiceObj.optString("chosen", "")
                    val isLlmChoice = choiceObj.optBoolean("llm", false)
                    val pendingChoice = cState == "pending"
                    Column(
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (cId > 0) {
                            Text(
                                fmtClock(cId),
                                color = FaintText,
                                fontSize = 10.sp,
                                lineHeight = 12.sp
                            )
                        }
                        opts.forEach { opt ->
                            val isChosen = cState == "answered" && chosen == opt
                            val btnShape = RoundedCornerShape(9.dp)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(btnShape)
                                    .background(if (isChosen) Accent.copy(alpha = 0.18f) else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (isChosen) Accent
                                        else if (pendingChoice) Accent.copy(alpha = 0.55f)
                                        else FaintText.copy(alpha = 0.45f),
                                        btnShape
                                    )
                                    .then(
                                        if (pendingChoice) Modifier.clickable { onChoose(opt) }
                                        else Modifier
                                    )
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    opt,
                                    color = if (isChosen) TextColor
                                    else if (pendingChoice) Accent
                                    else FaintText,
                                    fontSize = (fontSize - 2f).sp,
                                    lineHeight = ((fontSize - 2f) * 1.3f).sp,
                                    fontFamily = LocalChatFont.current,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isChosen) {
                                    Text(
                                        "✓",
                                        color = Accent,
                                        fontSize = (fontSize - 1f).sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                            }
                        }
                        if (cState == "answered" && isLlmChoice && chosen.isNotEmpty() && chosen !in opts) {
                            Text(
                                "已回复：$chosen",
                                color = FaintText,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                        if (cState == "expired") {
                            Text(
                                "选择已超时",
                                color = FaintText,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
            val au = m.audioUrl
            if (!au.isNullOrBlank()) VoiceBar(au)
            val vd = m.videoUrl
            if (!vd.isNullOrBlank()) VideoBar(vd)
            val imgs = parseImages(m.imageUrl)
            if (imgs.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    imgs.forEachIndexed { idx, u ->
                        NetImage(u, imageLoader, onClick = { onOpenImage(imgs, idx) }, onLongPress = { optionsOpen = true })
                    }
                }
            }
            val failMsg = m.failed
            if (isUser && !failMsg.isNullOrBlank() && !retrying) {
                Text(
                    failMsg,
                    color = Color(0xFFFF9A94),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            DropdownMenu(
                expanded = optionsOpen,
                onDismissRequest = { optionsOpen = false },
                properties = PopupProperties(focusable = false),
                shape = RoundedCornerShape(14.dp),
                containerColor = Color(0xFF1B2430),
                tonalElevation = 0.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, Color(0xFF2E3A48))
            ) {
                BackHandler(enabled = optionsOpen) { optionsOpen = false }
                DropdownMenuItem(
                    text = { Text("引用", color = TextColor, fontSize = 14.sp) },
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.height(44.dp),
                    onClick = {
                        optionsOpen = false
                        onQuote()
                    }
                )
                DropdownMenuItem(
                    text = { Text("选中", color = TextColor, fontSize = 14.sp) },
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.height(44.dp),
                    onClick = {
                        optionsOpen = false
                        pendingSelect = true
                    }
                )
            }
        }
        if (m.ts > 0) {
            Text(
                fmtFullTime(m.ts),
                color = FaintText,
                fontSize = 8.sp,
                lineHeight = 11.sp,
                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
            )
        }
        }
        MsgMenu(m.starred, onToggleStar, onQuote)
    }
}


@Composable
fun MsgMenu(starred: Boolean, onToggle: () -> Unit, onQuote: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { open = true },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(30.dp)
        ) {
            Text("⋯", color = FaintText, fontSize = 15.sp)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            properties = PopupProperties(focusable = false),
            shape = RoundedCornerShape(14.dp),
            containerColor = Color(0xFF1B2430),
            tonalElevation = 0.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, Color(0xFF2E3A48))
        ) {
            BackHandler(enabled = open) { open = false }
            DropdownMenuItem(
                text = { Text(if (starred) "取消标注" else "标注重点", color = TextColor, fontSize = 14.sp) },
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier.height(44.dp),
                onClick = {
                    open = false
                    onToggle()
                }
            )
            DropdownMenuItem(
                text = { Text("引用消息", color = TextColor, fontSize = 14.sp) },
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier.height(44.dp),
                onClick = {
                    open = false
                    onQuote()
                }
            )
        }
    }
}

@Composable
fun TypingBubble(
    p: Progress?,
    jobId: String? = null,
    cancelling: Boolean = false,
    fontSize: Float = 15f,
    onCancel: () -> Unit = {}
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        BotAvatar(30, Modifier.padding(top = 2.dp))
        Spacer(Modifier.width(6.dp))
        Column(
            Modifier
                .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                .background(BotBubble)
                .pointerInput(jobId, cancelling) {
                    if (jobId == null || cancelling) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (awaitLongPressOrCancellation(down.id) != null) menuOpen = true
                    }
                }
                .padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            val thinking = p?.thinking.orEmpty()
            if (thinking.isNotEmpty()) {
                var expanded by remember(jobId) { mutableStateOf(false) }
                val tSize = (fontSize - 6f).coerceAtLeast(7f)
                val tLine = tSize * 1.35f
                val scroll = rememberScrollState()
                val collapsedH = with(LocalDensity.current) { (tLine * 6f).sp.toDp() }
                val maxH = LocalConfiguration.current.screenHeightDp.dp * 0.75f
                LaunchedEffect(thinking, expanded, scroll.maxValue) {
                    if (!expanded) scroll.scrollTo(scroll.maxValue)
                }
                Box(
                    Modifier
                        .padding(bottom = 6.dp)
                        .widthIn(max = 260.dp)
                        .heightIn(max = maxH)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ThinkBg)
                        .border(1.dp, ThinkBorder, RoundedCornerShape(8.dp))
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        thinking,
                        color = FaintText,
                        fontSize = tSize.sp,
                        lineHeight = tLine.sp,
                        fontFamily = LocalChatFont.current,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (expanded) Modifier else Modifier.heightIn(max = collapsedH))
                            .verticalScroll(scroll, enabled = expanded)
                    )
                }
            }
            Text("…", color = FaintText)
            if (cancelling) {
                Text("正在中断…", color = FaintText, fontSize = 11.sp)
            } else if (p != null && p.stage.isNotEmpty()) {
                val stuck = p.idle >= 45
                Text(
                    buildString {
                        append(p.stage)
                        append(" · ")
                        append(p.elapsed)
                        append("s")
                        if (stuck) {
                            append(" · 已经 ")
                            append(p.idle)
                            append("s 没动静了")
                        }
                    },
                    color = if (stuck) Color(0xFFD8A24A) else FaintText,
                    fontSize = 11.sp
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                properties = PopupProperties(focusable = false),
                shape = RoundedCornerShape(14.dp),
                containerColor = Color(0xFF1B2430),
                tonalElevation = 0.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, Color(0xFF2E3A48))
            ) {
                BackHandler(enabled = menuOpen) { menuOpen = false }
                DropdownMenuItem(
                    text = { Text("中断", color = Color(0xFFE5534B), fontSize = 14.sp) },
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.height(44.dp),
                    onClick = {
                        menuOpen = false
                        onCancel()
                    }
                )
            }
        }
    }
}

// 滚到列表真正的底：最后一条很高时，光对齐它的开头不够，再补一段把它尾巴也露出来
private suspend fun LazyListState.animateToRealBottom() {
    val n = layoutInfo.totalItemsCount
    if (n == 0) return
    animateScrollToItem(n - 1)
    val info = layoutInfo
    val last = info.visibleItemsInfo.lastOrNull { it.index == n - 1 } ?: return
    val hidden = last.offset + last.size - info.viewportEndOffset
    if (hidden > 0) animateScrollBy(hidden.toFloat())
}

// ---------- App 自更新：自己挑来源，不再满世界探版本号 ----------
private const val UPDATE_REPO = "icm162/icm-bot"
// github 的 latest/download 路径，直接指向最新 release 的 apk
private val UPDATE_LATEST = "https://github.com/$UPDATE_REPO/releases/latest/download/icmbot.apk"
private val UPDATE_SOURCES = listOf(
    "官方站 github.com" to UPDATE_LATEST,
    "镜像 gh-proxy.com" to "https://gh-proxy.com/$UPDATE_LATEST",
    "镜像 ghfast.top" to "https://ghfast.top/$UPDATE_LATEST",
    "镜像 ghproxy.net" to "https://ghproxy.net/$UPDATE_LATEST"
)

// 下载 apk 走这个：10MB 的包走镜像可能要几十秒，不能设总超时
private val DOWNLOAD_HTTP: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(0, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
}

// 走自家网关（自签证书 + 钉扎）下载服务器分发的 apk
private val GW_DOWNLOAD_HTTP: OkHttpClient by lazy {
    HTTP.newBuilder()
        .callTimeout(0, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
}

// 从 apk 里读 versionCode / versionName，用来判断是不是比当前新
private fun apkInfo(ctx: Context, f: File): Pair<Int, String> = runCatching {
    val ai = ctx.packageManager.getPackageArchiveInfo(f.absolutePath, 0)
        ?: return@runCatching 0 to ""
    val code = if (Build.VERSION.SDK_INT >= 28) ai.longVersionCode.toInt()
    else @Suppress("DEPRECATION") ai.versionCode
    code to (ai.versionName ?: "")
}.getOrDefault(0 to "")

private suspend fun downloadApk(
    url: String,
    dest: File,
    client: OkHttpClient = DOWNLOAD_HTTP,
    onProgress: suspend (Float) -> Unit
) = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url).get().build()
        client.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code}")
            val body = r.body ?: throw RuntimeException("空响应")
            val total = body.contentLength()
            dest.parentFile?.mkdirs()
            var lastPct = -1
            body.byteStream().use { ins ->
                FileOutputStream(dest).use { out ->
                    val buf = ByteArray(64 * 1024)
                    var got = 0L
                    val t0 = System.nanoTime()
                    while (true) {
                        val n = ins.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        got += n
                        // 太慢就放弃这个镜像，换下一个
                        val sec = (System.nanoTime() - t0) / 1_000_000_000.0
                        if (total > 0 && sec > 6 && got / sec < 40 * 1024) {
                            throw RuntimeException("镜像太慢，换一个")
                        }
                        if (total > 0) {
                            val pct = ((got * 100) / total).toInt()
                            if (pct != lastPct) {
                                lastPct = pct
                                withContext(Dispatchers.Main) { onProgress(pct / 100f) }
                            }
                        }
                    }
                }
            }
        }
    }

private fun installApk(ctx: Context, file: File) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ctx.packageManager.canRequestPackageInstalls()) {
        Toast.makeText(ctx, "请允许本应用安装未知来源应用，然后再点一次检查更新", Toast.LENGTH_LONG).show()
        runCatching {
            ctx.startActivity(
                Intent(
                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + ctx.packageName)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        return
    }
    val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", file)
    val i = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    ctx.startActivity(i)
}

// 小红书 CDN 视频需要带 Referer 和 iOS Safari UA，网关和播放器共用
private const val XHS_REFERER = "https://www.xiaohongshu.com/"
private const val XHS_UA = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"

private fun isXhsCdnUrl(url: String): Boolean =
    (url.startsWith("http://") || url.startsWith("https://")) && url.contains("xhscdn.com")

// 小红书视频播放缓存：进程级单例，播完/关闭播放器都不清，循环播放直接复用
private const val VIDEO_CACHE_MAX_BYTES = 512L * 1024 * 1024
private val videoCacheLock = Any()

@Volatile
private var videoSimpleCache: SimpleCache? = null

private fun videoCache(ctx: Context): SimpleCache {
    videoSimpleCache?.let { return it }
    synchronized(videoCacheLock) {
        videoSimpleCache?.let { return it }
        val appCtx = ctx.applicationContext
        val cache = SimpleCache(
            File(appCtx.cacheDir, "video_cache"),
            LeastRecentlyUsedCacheEvictor(VIDEO_CACHE_MAX_BYTES),
            StandaloneDatabaseProvider(appCtx)
        )
        videoSimpleCache = cache
        return cache
    }
}

// 从剪贴板文本里挑一个小红书链接
private fun xhsLinkOf(text: String): String? {
    if (text.isBlank()) return null
    val re = Regex("""https?://[A-Za-z0-9\-._~:/?#@!$&'()*+,;=%]+""")
    for (m in re.findAll(text)) {
        val u = m.value.trimEnd('.', ',', ';', '!', '?', ')')
        val host = u.substringAfter("://").substringBefore('/').lowercase()
        if (host.contains("xhslink") || host.contains("xiaohongshu") || host.contains("xhscdn")) return u
    }
    return null
}

@Composable
fun PlusIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val sw = w * 0.09f
        drawCircle(
            color = color,
            radius = w * 0.43f,
            center = Offset(w / 2f, w / 2f),
            style = Stroke(width = sw)
        )
        drawLine(
            color, Offset(w * 0.5f, w * 0.29f), Offset(w * 0.5f, w * 0.71f),
            strokeWidth = sw, cap = StrokeCap.Round
        )
        drawLine(
            color, Offset(w * 0.29f, w * 0.5f), Offset(w * 0.71f, w * 0.5f),
            strokeWidth = sw, cap = StrokeCap.Round
        )
    }
}

// 框跟发图图标的相框一样大（16 x 12.8dp 的横矩形），字母挤在框里垂直居中
@Composable
fun XhsIcon(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(16.dp, 12.8.dp)
            .border(1.5.dp, color, RoundedCornerShape(2.6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "xhs",
            color = color,
            style = TextStyle(
                fontSize = 6.5.sp,
                lineHeight = 6.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun DragIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.11f
        for (i in 0 until 3) {
            val y = h * (0.24f + 0.26f * i)
            drawLine(
                color,
                Offset(w * 0.08f, y),
                Offset(w * 0.92f, y),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
            val kx = w * (if (i == 1) 0.66f else 0.34f)
            drawCircle(color, radius = sw * 1.05f, center = Offset(kx, y))
        }
    }
}

// 菜单按钮：内置图标 / 网关下发的图 / 退回标题首字
@Composable
fun ToolIcon(m: MenuItem, imageLoader: ImageLoader, color: Color) {
    when {
        m.icon == "builtin:pick" -> PicIcon(color, Modifier.size(17.dp))
        m.icon == "builtin:xhs" -> XhsIcon(color, Modifier.size(15.dp, 12.dp))
        m.icon.startsWith("text:") -> Box(
            Modifier.size(17.dp).border(1.4.dp, color, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                m.icon.removePrefix("text:"),
                color = color,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 8.sp,
                    lineHeight = 8.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
        m.iconUrl.isNotEmpty() -> {
            val c = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(c).data(m.iconUrl).crossfade(true).build(),
                imageLoader = imageLoader,
                contentDescription = m.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(18.dp)
            )
        }
        else -> Box(
            Modifier.size(17.dp).border(1.4.dp, color, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                m.title.take(1),
                color = color,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 10.sp,
                    lineHeight = 10.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
    }
}

@Composable
fun PicIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.085f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.1f, h * 0.18f),
            size = Size(w * 0.8f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.13f),
            style = Stroke(width = sw)
        )
        drawCircle(color, radius = w * 0.075f, center = Offset(w * 0.34f, h * 0.39f))
        val p = Path().apply {
            moveTo(w * 0.19f, h * 0.72f)
            lineTo(w * 0.40f, h * 0.50f)
            lineTo(w * 0.55f, h * 0.64f)
            lineTo(w * 0.66f, h * 0.56f)
            lineTo(w * 0.81f, h * 0.72f)
        }
        drawPath(
            p, color,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun FloppyIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.14f)
        )
        drawRect(Color(0xFF0D131B), topLeft = Offset(w * 0.3f, 0f), size = Size(w * 0.36f, h * 0.3f))
        drawRect(color, topLeft = Offset(w * 0.58f, h * 0.06f), size = Size(w * 0.08f, h * 0.18f))
        drawRect(Color(0xFF0D131B), topLeft = Offset(w * 0.16f, h * 0.44f), size = Size(w * 0.68f, h * 0.56f))
        drawRect(color, topLeft = Offset(w * 0.24f, h * 0.58f), size = Size(w * 0.52f, h * 0.06f))
        drawRect(color, topLeft = Offset(w * 0.24f, h * 0.74f), size = Size(w * 0.52f, h * 0.06f))
    }
}

private fun fitZoomBase(boxW: Float, boxH: Float, aspect: Float?): Pair<Float, Float> {
    if (!boxW.isFinite() || !boxH.isFinite() || boxW <= 0f || boxH <= 0f) return 0f to 0f
    if (aspect == null || !aspect.isFinite() || aspect <= 0f) return boxW to boxH
    val r = if (boxW / boxH > aspect) (boxH * aspect) to boxH else boxW to (boxW / aspect)
    return if (r.first.isFinite() && r.second.isFinite()) r else 0f to 0f
}

private fun zoomPanLimit(base: Float, box: Float, scale: Float): Float {
    val v = (base * scale - box) / 2f
    return if (v.isFinite()) v.coerceAtLeast(0f) else 0f
}

@Composable
private fun ZoomableBox(
    modifier: Modifier = Modifier,
    aspect: Float? = null,
    resetKey: Any? = null,
    onTapWhenIdle: (() -> Unit)? = null,
    onDebug: ((scale: Float, tx: Float, ty: Float) -> Unit)? = null,
    canvasTransform: Boolean = false,
    content: @Composable (Modifier) -> Unit
) {
    val scope = rememberCoroutineScope()
    val aspectNow = rememberUpdatedState(aspect)
    val onTapNow = rememberUpdatedState(onTapWhenIdle)
    var scale by remember { mutableFloatStateOf(1f) }
    var tx by remember { mutableFloatStateOf(0f) }
    var ty by remember { mutableFloatStateOf(0f) }
    var boxW by remember { mutableFloatStateOf(0f) }
    var boxH by remember { mutableFloatStateOf(0f) }
    var customActive by remember { mutableStateOf(false) }
    var animJob by remember { mutableStateOf<Job?>(null) }
    var tapJob by remember { mutableStateOf<Job?>(null) }

    fun updateZoom(zoomChange: Float, panChange: Offset, centroid: Offset?) {
        if (!zoomChange.isFinite() || !panChange.x.isFinite() || !panChange.y.isFinite()) return
        val cen = if (centroid != null && centroid.isSpecified) centroid else null
        val s0 = scale
        val raw = (s0 * zoomChange).coerceIn(1f, 5f)
        val s1 = if (raw <= 1.001f) 1f else raw
        val applied = if (s0 > 0f) s1 / s0 else 1f
        val base = fitZoomBase(boxW, boxH, aspectNow.value)
        val mx = zoomPanLimit(base.first, boxW, s1)
        val my = zoomPanLimit(base.second, boxH, s1)
        val nx: Float
        val ny: Float
        if (cen != null && boxW > 0f && boxH > 0f) {
            val cx = cen.x - boxW / 2f
            val cy = cen.y - boxH / 2f
            nx = cx - applied * (cx - tx) + panChange.x
            ny = cy - applied * (cy - ty) + panChange.y
        } else {
            nx = tx * applied + panChange.x
            ny = ty * applied + panChange.y
        }
        if (!s1.isFinite() || !nx.isFinite() || !ny.isFinite()) return
        scale = s1
        tx = nx.coerceIn(-mx, mx)
        ty = ny.coerceIn(-my, my)
    }

    fun animateToScale(target: Float) {
        if (!target.isFinite()) return
        animJob?.cancel()
        animJob = scope.launch {
            Animatable(scale).animateTo(target, tween(200)) {
                if (!value.isFinite()) return@animateTo
                scale = value
                val base = fitZoomBase(boxW, boxH, aspectNow.value)
                val mx = zoomPanLimit(base.first, boxW, value)
                val my = zoomPanLimit(base.second, boxH, value)
                tx = if (tx.isFinite()) tx.coerceIn(-mx, mx) else 0f
                ty = if (ty.isFinite()) ty.coerceIn(-my, my) else 0f
            }
            scale = target
            val base = fitZoomBase(boxW, boxH, aspectNow.value)
            val mx = zoomPanLimit(base.first, boxW, target)
            val my = zoomPanLimit(base.second, boxH, target)
            tx = if (tx.isFinite()) tx.coerceIn(-mx, mx) else 0f
            ty = if (ty.isFinite()) ty.coerceIn(-my, my) else 0f
        }
    }

    // TODO 临时诊断，修好后删
    val dbgS = scale
    val dbgX = tx
    val dbgY = ty
    val onDebugNow = rememberUpdatedState(onDebug)
    SideEffect {
        onDebugNow.value?.invoke(dbgS, dbgX, dbgY)
    }

    LaunchedEffect(resetKey) {
        animJob?.cancel()
        tapJob?.cancel()
        scale = 1f
        tx = 0f
        ty = 0f
    }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        if (!customActive) updateZoom(zoomChange, panChange, null)
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged {
                boxW = it.width.toFloat()
                boxH = it.height.toFloat()
            }
            .transformable(
                state = transformState,
                enabled = scale > 1.001f
            )
            .pointerInput(resetKey) {
                var lastTapTime = 0L
                var lastTapPos = Offset.Zero
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startPos = down.position
                    val startTime = System.currentTimeMillis()
                    val startZoomed = scale > 1.001f
                    animJob?.cancel()
                    tapJob?.cancel()
                    tapJob = null
                    var moved = false
                    var multiTouch = false
                    var pastSlop = false
                    var zoomAcc = 1f
                    var panAcc = Offset.Zero
                    if (!startZoomed) customActive = true
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val changes = event.changes
                            var pressed = 0
                            for (c in changes) {
                                if (c.pressed) pressed++
                                if (!moved &&
                                    (c.position - startPos).getDistance() > viewConfiguration.touchSlop
                                ) {
                                    moved = true
                                }
                            }
                            if (pressed > 1) multiTouch = true
                            if (!startZoomed) {
                                val canceled = changes.any { it.isConsumed }
                                if (!canceled && (pressed > 1 || pastSlop)) {
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    if (!pastSlop) {
                                        zoomAcc *= zoomChange
                                        panAcc += panChange
                                        val cs = event.calculateCentroidSize(useCurrent = false)
                                        if (abs(1f - zoomAcc) * cs > viewConfiguration.touchSlop ||
                                            panAcc.getDistance() > viewConfiguration.touchSlop
                                        ) {
                                            pastSlop = true
                                        }
                                    }
                                    if (pastSlop) {
                                        updateZoom(
                                            zoomChange,
                                            panChange,
                                            event.calculateCentroid(useCurrent = false)
                                        )
                                        for (c in changes) c.consume()
                                    }
                                }
                            }
                            if (pressed == 0) break
                        }
                    } finally {
                        if (!startZoomed) customActive = false
                    }
                    if (!moved && !multiTouch) {
                        val now = System.currentTimeMillis()
                        val doubleMs = viewConfiguration.doubleTapTimeoutMillis
                        val tapSlop = viewConfiguration.touchSlop * 4f
                        val isDouble = now - lastTapTime <= doubleMs &&
                            (startPos - lastTapPos).getDistance() <= tapSlop
                        if (isDouble) {
                            lastTapTime = 0L
                            animateToScale(if (scale > 1.001f) 1f else 2f)
                        } else if (now - startTime <= viewConfiguration.longPressTimeoutMillis) {
                            lastTapTime = now
                            lastTapPos = startPos
                            if (onTapNow.value != null) {
                                tapJob = scope.launch {
                                    delay(doubleMs)
                                    if (scale <= 1.001f) onTapNow.value?.invoke()
                                }
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content(
            if (canvasTransform) {
                Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        if (scale != 1f || tx != 0f || ty != 0f) {
                            val c = drawContext.canvas
                            c.save()
                            c.translate(tx, ty)
                            c.translate(size.width / 2f, size.height / 2f)
                            c.scale(scale, scale)
                            c.translate(-size.width / 2f, -size.height / 2f)
                            this@drawWithContent.drawContent()
                            c.restore()
                        } else {
                            this@drawWithContent.drawContent()
                        }
                    }
            } else {
                Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = tx,
                        translationY = ty
                    )
            }
        )
    }
}

@Composable
fun ImageViewer(
    images: List<String>,
    index0: Int,
    imageLoader: ImageLoader,
    onClose: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tip by remember { mutableStateOf("") }
    var tipSeq by remember { mutableStateOf(0) }
    val tipAlpha = remember { Animatable(0f) }
    // 连续点保存就往后排队，一张一张存
    val outbox = remember { Channel<Triple<String, Boolean, Int>>(Channel.UNLIMITED) }
    // 正在查重 / 排队中 / 正在存的图（同一张不重复入队）
    val busySrcs = remember { mutableStateListOf<String>() }
    var dupSrc by remember { mutableStateOf<String?>(null) }
    var dupDismiss by remember { mutableStateOf(0) }
    val dupAlpha = remember { Animatable(0f) }
    LaunchedEffect(dupSrc) {
        if (dupSrc != null) dupAlpha.snapTo(1f)
    }
    LaunchedEffect(dupSrc, dupDismiss) {
        if (dupSrc == null) return@LaunchedEffect
        if (dupDismiss == 0) delay(2000) else delay(0)
        dupAlpha.animateTo(0f, tween(if (dupDismiss == 0) 1000 else 300))
        dupSrc = null
        dupDismiss = 0
    }
    val pager = rememberPagerState(
        initialPage = index0.coerceIn(0, (images.size - 1).coerceAtLeast(0)),
        pageCount = { images.size }
    )
    val cur = pager.currentPage
    val showTip: (String) -> Unit = { s ->
        tip = s
        tipSeq++
    }
    val clearTip: () -> Unit = {
        if (tip.isNotEmpty()) {
            tip = ""
            tipSeq++
        }
    }
    // 新标签亮着停一会儿再渐淡
    LaunchedEffect(tipSeq) {
        if (tip.isEmpty()) return@LaunchedEffect
        val seq = tipSeq
        tipAlpha.snapTo(1f)
        delay(2400)
        tipAlpha.animateTo(0f, tween(500))
        if (seq == tipSeq) tip = ""
    }
    // 翻到下一张：上一张的「已保存」立刻消失
    LaunchedEffect(cur) {
        clearTip()
        tipAlpha.snapTo(0f)
    }
    val runSave: (String, Boolean) -> Unit = { src, force ->
        // 同一张还在查重/排队/存着就忽略，免得连点两下第二下变成"已保存过"
        if (src.isNotEmpty() && !busySrcs.contains(src)) {
            busySrcs.add(src)
            clearTip()          // 点下去就把上一张的结果抹掉
            scope.launch {
                // force=false 时先按内容 hash 查重，存过的要先二次确认，确认了才入队
                if (!force) {
                    val dup = withContext(Dispatchers.IO) {
                        runCatching { isSavedHash(ctx, sha256Hex(fetchImageBytes(src))) }
                            .getOrDefault(false)
                    }
                    if (dup) {
                        busySrcs.remove(src)
                        dupSrc = src
                        return@launch
                    }
                }
                outbox.trySend(Triple(src, force, pager.currentPage))
            }
        }
    }
    // 消费队列：一次存一张，存完再取下一张
    LaunchedEffect(Unit) {
        for ((src, force, page) in outbox) {
            val r = withContext(Dispatchers.IO) {
                saveImageToGallery(ctx, src, force)
            }
            busySrcs.remove(src)
            if (r.dup) {
                // 查重之后到真正存之间又存过一遍，兜底再弹一次
                dupSrc = src
            } else if (pager.currentPage == page) {
                // 滑到别的图了就别说上一张的保存结果
                showTip(if (r.ok) "已保存到相册" else "保存失败：${r.msg}")
            }
        }
    }
    val doSave: () -> Unit = {
        val src = images.getOrNull(pager.currentPage) ?: ""
        runSave(src, false)
    }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            doSave()
        } else {
            showTip("没给存储权限")
        }
    }
    BackHandler { onClose() }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                var imgAspect by remember(page) { mutableStateOf<Float?>(null) }
                // TODO 临时诊断，修好后删
                var dbgScale by remember(page) { mutableFloatStateOf(1f) }
                var dbgTx by remember(page) { mutableFloatStateOf(0f) }
                var dbgTy by remember(page) { mutableFloatStateOf(0f) }
                var coilState by remember(page) { mutableStateOf("loading") }
                Box(Modifier.fillMaxSize()) {
                    ZoomableBox(
                        modifier = Modifier.fillMaxSize(),
                        aspect = imgAspect,
                        resetKey = cur,
                        onTapWhenIdle = onClose,
                        onDebug = { s, x, y ->
                            dbgScale = s
                            dbgTx = x
                            dbgTy = y
                        },
                        canvasTransform = true
                    ) { layerMod ->
                        val u = images.getOrNull(page)
                        if (u != null) {
                            val req = remember(page, u) {
                                ImageRequest.Builder(ctx).data(u)
                                    .crossfade(true)
                                    .allowHardware(false)
                                    .size(2048, 2048)
                                    .build()
                            }
                            AsyncImage(
                                model = req,
                                imageLoader = imageLoader,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                onLoading = { coilState = "loading" },
                                onSuccess = { st ->
                                    coilState = "ok"
                                    val sz = st.painter.intrinsicSize
                                    val iw = sz.width
                                    val ih = sz.height
                                    if (iw.isFinite() && ih.isFinite() && iw > 0f && ih > 0f) {
                                        imgAspect = iw / ih
                                    }
                                },
                                onError = { e ->
                                    val msg = e.result.throwable.message ?: ""
                                    coilState = "err:" + msg.take(40)
                                    showTip("图片加载失败：" + msg)
                                },
                                modifier = layerMod
                            )
                        }
                    }
                    // TODO 临时诊断，修好后删
                    Text(
                        String.format(
                            java.util.Locale.US, "s=%.3f t=%.1f,%.1f coil=%s",
                            dbgScale, dbgTx, dbgTy, coilState
                        ),
                        color = Color.Gray,
                        fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.TopStart).padding(4.dp)
                    )
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // 保存结果单独放一行小标签，浮在按钮上方，渐淡
            Box(Modifier.height(18.dp), contentAlignment = Alignment.Center) {
                if (tip.isNotEmpty()) {
                    Text(
                        tip,
                        color = Color(0xFF8FA3B8).copy(alpha = tipAlpha.value),
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF1B2430))
                        .clickable {
                            if (Build.VERSION.SDK_INT < 29 &&
                                ContextCompat.checkSelfPermission(
                                    ctx,
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else {
                                doSave()
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FloppyIcon(Accent)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (busySrcs.contains(images.getOrNull(cur) ?: "")) "保存中…" else "保存",
                        color = TextColor,
                        fontSize = 14.sp
                    )
                }
                if (images.size > 1) {
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "${cur + 1}/${images.size}",
                        color = Color(0xFF8FA3B8),
                        fontSize = 13.sp
                    )
                }
            }
            }
        }
    }
    if (dupSrc != null) {
        Box(
            Modifier
                .fillMaxSize()
                .alpha(dupAlpha.value)
                .background(Color.Black.copy(alpha = 0.5f))
                .pointerInput(Unit) { detectTapGestures { dupDismiss = 1 } },
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16202B))
                    .padding(horizontal = 26.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("这张已经保存过了", color = TextColor, fontSize = 15.sp)
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(Accent)
                        .clickable {
                            val d = dupSrc
                            dupDismiss = 1
                            if (d != null) runSave(d, true)
                        }
                        .padding(horizontal = 24.dp, vertical = 9.dp)
                ) {
                    Text("再存一次", color = Color(0xFF0D131B), fontSize = 14.sp)
                }
            }
        }
    }
}

// 图片宽高比缓存，滑走再滑回来不用重新量
private val imgRatioCache = java.util.concurrent.ConcurrentHashMap<String, Float>()

@Composable
fun NetImage(
    url: String,
    imageLoader: ImageLoader,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null
) {
    val ctx = LocalContext.current
    var ratio by remember(url) { mutableStateOf(imgRatioCache[url]) }
    val maxW = 230.dp
    val maxH = 170.dp
    val w = if (ratio != null) (maxH * ratio!!).coerceAtMost(maxW) else maxW
    val h = if (ratio != null) w / ratio!! else maxH
    var boxMod = Modifier
        .padding(top = 4.dp)
        .size(w, h)
        .clip(RoundedCornerShape(12.dp))
    // 长按只弹气泡菜单，不再当成点开大图
    if (onClick != null || onLongPress != null) boxMod = boxMod.pointerInput(url) {
        detectTapGestures(
            onTap = { onClick?.invoke() },
            onLongPress = { onLongPress?.invoke() }
        )
    }
    Box(boxMod.background(Color(0xFF101820)), contentAlignment = Alignment.Center) {
        AsyncImage(
            model = ImageRequest.Builder(ctx).data(url).crossfade(true).build(),
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onSuccess = { st ->
                val sz = st.painter.intrinsicSize
                val iw = sz.width
                val ih = sz.height
                if (iw.isFinite() && ih.isFinite() && iw > 0f && ih > 0f) {
                    val r = iw / ih
                    imgRatioCache[url] = r
                    ratio = r
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun fmtSec(ms: Int): String {
    val t = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(t / 60, t % 60)
}

// 语音下载到缓存（走 pinned OkHttp，不然自签证书过不去）
private fun ensureVoiceFile(ctx: Context, url: String): File {
    val dir = File(ctx.cacheDir, "voice")
    if (!dir.exists()) dir.mkdirs()
    val f = File(dir, "v_" + Integer.toHexString(url.hashCode()) + ".wav")
    if (f.exists() && f.length() > 0) return f
    val res = HTTP.newCall(Request.Builder().url(url).build()).execute()
    res.use {
        if (!it.isSuccessful) throw RuntimeException("HTTP ${it.code}")
        val b = it.body?.bytes()
        if (b == null || b.isEmpty()) throw RuntimeException("空响应")
        f.writeBytes(b)
    }
    return f
}

private fun sysBarTopPx(wi: android.view.WindowInsets): Int =
    if (Build.VERSION.SDK_INT >= 30) {
        wi.getInsets(android.view.WindowInsets.Type.statusBars()).top
    } else {
        @Suppress("DEPRECATION") wi.systemWindowInsetTop
    }

private fun sysBarBottomPx(wi: android.view.WindowInsets): Int =
    if (Build.VERSION.SDK_INT >= 30) {
        wi.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom
    } else {
        @Suppress("DEPRECATION") wi.systemWindowInsetBottom
    }

private fun findAct(c: Context?): Activity? = when (c) {
    null -> null
    is Activity -> c
    is ContextWrapper -> findAct(c.baseContext)
    else -> null
}

// 存视频到相册，成功返回 null，失败返回原因
private fun saveVideoToGallery(
    ctx: Context,
    url: String,
    onProgress: (Int) -> Unit = {}
): String? {
    val tmp = File(ctx.cacheDir, "icmbot_vid_${System.currentTimeMillis()}.mp4")
    return try {
        if (url.startsWith("file://")) {
            val srcPath = Uri.parse(url).path ?: url.removePrefix("file://")
            val src = File(srcPath)
            if (!src.isFile) throw RuntimeException("视频文件不存在")
            src.inputStream().use { input ->
                tmp.outputStream().use { out -> input.copyTo(out) }
            }
            onProgress(100)
        } else {
            val rb = Request.Builder().url(url).get()
            if (isXhsCdnUrl(url)) {
                rb.header("Referer", XHS_REFERER).header("User-Agent", XHS_UA)
            }
            val req = rb.build()
            DOWNLOAD_HTTP.newCall(req).execute().use { r ->
                if (!r.isSuccessful) throw RuntimeException("HTTP ${r.code}")
                val body = r.body ?: throw RuntimeException("空响应")
                val total = body.contentLength()
                var done = 0L
                val buf = ByteArray(1 shl 16)
                body.byteStream().use { input ->
                    tmp.outputStream().use { out ->
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            done += n
                            if (total > 0) onProgress(((done * 100) / total).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }
        }
        val name = "icmbot_${System.currentTimeMillis()}.mp4"
        if (Build.VERSION.SDK_INT >= 29) {
            val cv = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, name)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/icmbot")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = ctx.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv)
                ?: return "无法写入相册"
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { out -> tmp.inputStream().copyTo(out) }
                    ?: return "打不开输出流"
                val done = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
                ctx.contentResolver.update(uri, done, null, null)
            } catch (e: Exception) {
                runCatching { ctx.contentResolver.delete(uri, null, null) }
                return e.message ?: e.javaClass.simpleName
            }
        } else {
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED
            ) return "没有存储权限"
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "icmbot")
            if (!dir.exists() && !dir.mkdirs()) return "建目录失败"
            val f = File(dir, name)
            tmp.copyTo(f, overwrite = true)
            MediaScannerConnection.scanFile(ctx, arrayOf(f.absolutePath), arrayOf("video/mp4"), null)
        }
        null
    } catch (e: Exception) {
        e.message ?: e.javaClass.simpleName
    } finally {
        runCatching { tmp.delete() }
    }
}

// 视频第一帧当封面，取一次缓在 cacheDir 里；顺手把视频真实宽高比带出来
private val vidRatioCache = HashMap<String, Float>()

private fun videoFrameThumb(ctx: Context, url: String): Pair<Bitmap?, Float?> {
    val key = Integer.toHexString(url.hashCode())
    val cache = File(ctx.cacheDir, "vid_thumb_$key.jpg")
    val ratioFile = File(ctx.cacheDir, "vid_thumb_$key.ratio")
    var ratio: Float? = vidRatioCache[url]
        ?: runCatching { ratioFile.readText().trim().toFloat() }.getOrNull()
    ratio?.let { vidRatioCache[url] = it }
    if (cache.exists() && cache.length() > 0) {
        val bmp = runCatching { BitmapFactory.decodeFile(cache.absolutePath) }.getOrNull()
        if (bmp != null && ratio != null) return bmp to ratio
    }
    val bmp = runCatching {
        val r = MediaMetadataRetriever()
        try {
            if (url.startsWith("file://")) {
                val localPath = Uri.parse(url).path ?: url.removePrefix("file://")
                r.setDataSource(localPath)
            } else if (isXhsCdnUrl(url)) {
                r.setDataSource(url, mapOf("Referer" to XHS_REFERER, "User-Agent" to XHS_UA))
            } else {
                r.setDataSource(url, emptyMap<String, String>())
            }
            val vw = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toFloatOrNull()
            val vh = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toFloatOrNull()
            val rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            if (vw != null && vh != null && vw > 0f && vh > 0f) {
                ratio = if (rot == 90 || rot == 270) vh / vw else vw / vh
            }
            if (Build.VERSION.SDK_INT >= 27) {
                r.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 480, 270)
            } else {
                r.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }
        } finally {
            runCatching { r.release() }
        }
    }.getOrNull()
    ratio?.let {
        vidRatioCache[url] = it
        runCatching { ratioFile.writeText(it.toString()) }
    }
    if (bmp == null) return null to ratio
    runCatching {
        FileOutputStream(cache).use { bmp.compress(Bitmap.CompressFormat.JPEG, 82, it) }
    }
    return bmp to ratio
}

@Composable
private fun RoundIcon(onClick: () -> Unit, content: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0x99141C26))
            .border(1.dp, Color(0x2EFFFFFF), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content(Color.White) }
}

@Composable
private fun CloseGlyph(tint: Color) {
    Canvas(Modifier.size(18.dp)) {
        val lw = size.width * 0.12f
        drawLine(
            tint,
            Offset(size.width * 0.22f, size.height * 0.22f),
            Offset(size.width * 0.78f, size.height * 0.78f),
            lw,
            StrokeCap.Round
        )
        drawLine(
            tint,
            Offset(size.width * 0.78f, size.height * 0.22f),
            Offset(size.width * 0.22f, size.height * 0.78f),
            lw,
            StrokeCap.Round
        )
    }
}

@Composable
private fun DownloadGlyph(tint: Color) {
    Canvas(Modifier.size(18.dp)) {
        val lw = size.width * 0.11f
        drawLine(
            tint,
            Offset(size.width * 0.5f, size.height * 0.12f),
            Offset(size.width * 0.5f, size.height * 0.60f),
            lw,
            StrokeCap.Round
        )
        val p = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.42f)
            lineTo(size.width * 0.5f, size.height * 0.66f)
            lineTo(size.width * 0.72f, size.height * 0.42f)
        }
        drawPath(p, tint, style = Stroke(lw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            tint,
            Offset(size.width * 0.18f, size.height * 0.86f),
            Offset(size.width * 0.82f, size.height * 0.86f),
            lw,
            StrokeCap.Round
        )
    }
}

// 点一下要转到的方向：现在竖着就画横的，现在横着就画竖的
@Composable
private fun DeviceGlyph(tint: Color, landscape: Boolean) {
    Canvas(Modifier.size(18.dp)) {
        val w = if (landscape) size.width * 0.88f else size.width * 0.58f
        val h = if (landscape) size.height * 0.58f else size.height * 0.88f
        drawRoundRect(
            color = tint,
            topLeft = Offset((size.width - w) / 2, (size.height - h) / 2),
            size = Size(w, h),
            cornerRadius = CornerRadius(size.width * 0.12f),
            style = Stroke(size.width * 0.11f)
        )
    }
}

@Composable
fun VideoBar(url: String) {
    val ctx = LocalContext.current
    var open by remember(url) { mutableStateOf(false) }
    var thumb by remember(url) { mutableStateOf<Bitmap?>(null) }
    var ratio by remember(url) { mutableStateOf<Float?>(vidRatioCache[url]) }
    LaunchedEffect(url) {
        if (thumb == null || ratio == null) {
            val (b, r) = withContext(Dispatchers.IO) { videoFrameThumb(ctx, url) }
            if (b != null) thumb = b
            if (r != null) ratio = r
        }
    }
    // 跟着视频真实比例走，只卡最大高度（和图片一样 170dp），宽度用气泡的 290dp 兜底
    val r0 = ratio
    val vidW: Dp
    val vidH: Dp
    if (r0 != null && r0 > 0f) {
        vidW = (170.dp * r0).coerceAtMost(290.dp)
        vidH = vidW / r0
    } else {
        vidW = 230.dp
        vidH = 170.dp
    }
    Box(
        Modifier
            .padding(top = 4.dp)
            .width(vidW)
            .height(vidH)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF16202B))
            .clickable { open = true },
        contentAlignment = Alignment.Center
    ) {
        val t = thumb
        if (t != null) {
            Image(
                bitmap = t.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color(0x11000000), Color(0x55000000)))
                    )
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("▶", color = Accent, fontSize = 24.sp)
                Text("视频", color = FaintText, fontSize = 11.sp)
            }
        }
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0x77000000)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(13.dp)) {
                val p = Path().apply {
                    moveTo(size.width * 0.16f, 0f)
                    lineTo(size.width * 0.96f, size.height * 0.5f)
                    lineTo(size.width * 0.16f, size.height)
                    close()
                }
                drawPath(p, Color.White)
            }
        }
    }
    if (open) {
        val act = remember { findAct(ctx) }
        val origOri = remember { act?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        var land by remember { mutableStateOf(false) }
        var saving by remember { mutableStateOf(false) }
        var progress by remember { mutableStateOf(-1) }
        var tip by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()
        val startSave: () -> Unit = {
            if (!saving) {
                saving = true
                progress = 0
                tip = ""
                scope.launch {
                    val err = withContext(Dispatchers.IO) {
                        saveVideoToGallery(ctx, url) { p -> progress = p }
                    }
                    saving = false
                    progress = -1
                    tip = if (err == null) "已保存到相册" else "保存失败：$err"
                }
            }
        }
        val permLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted -> if (granted) startSave() }
        // ExoPlayer 顶替 VideoView：边下边播、能拖进度条、缓冲自己转圈
        val player = remember(url) {
            ExoPlayer.Builder(ctx).build().apply {
                repeatMode = Player.REPEAT_MODE_ONE
                playWhenReady = true
            }
        }
        DisposableEffect(url) {
            onDispose {
                runCatching { player.release() }
                act?.requestedOrientation =
                    if (origOri == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    else origOri
            }
        }
        LaunchedEffect(url) {
            if (isXhsCdnUrl(url)) {
                val httpFactory = DefaultHttpDataSource.Factory()
                    .setDefaultRequestProperties(mapOf("Referer" to XHS_REFERER, "User-Agent" to XHS_UA))
                    .setAllowCrossProtocolRedirects(true)
                // 远端视频外包一层缓存，循环播放和重开都不再重新拉流
                val cacheFactory = CacheDataSource.Factory()
                    .setCache(videoCache(ctx))
                    .setUpstreamDataSourceFactory(httpFactory)
                    .setCacheKeyFactory { spec -> spec.uri.toString() }
                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                val source = DefaultMediaSourceFactory(cacheFactory)
                    .createMediaSource(MediaItem.fromUri(url))
                player.setMediaSource(source)
            } else {
                player.setMediaItem(MediaItem.fromUri(url))
            }
            player.prepare()
        }
        Dialog(
            onDismissRequest = { open = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val actWi = act?.window?.decorView?.rootWindowInsets
            val topPad = if (actWi == null) 32.dp else with(LocalDensity.current) {
                sysBarTopPx(actWi).toDp()
            }.coerceIn(0.dp, 60.dp)
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                ZoomableBox(
                    modifier = Modifier.fillMaxSize(),
                    aspect = ratio,
                    resetKey = url
                ) { layerMod ->
                    AndroidView(
                        factory = { c ->
                            PlayerView(c).apply {
                                useController = true
                                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                this.player = player
                            }
                        },
                        modifier = layerMod
                    )
                }
                Row(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = (topPad - 50.dp).coerceAtLeast(0.dp), end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoundIcon(onClick = {
                        if (saving) {
                            tip = "正在保存…"
                        } else if (Build.VERSION.SDK_INT < 29 &&
                            ContextCompat.checkSelfPermission(
                                ctx,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            permLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        } else {
                            startSave()
                        }
                    }) { tint ->
                        if (saving && progress >= 0) {
                            CircularProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier.size(22.dp),
                                color = Accent,
                                strokeWidth = 2.dp,
                                trackColor = Color(0x33FFFFFF)
                            )
                        } else if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Accent,
                                strokeWidth = 2.dp
                            )
                        } else {
                            DownloadGlyph(tint)
                        }
                    }
                    RoundIcon(onClick = {
                        if (land) {
                            act?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        } else {
                            act?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        }
                        land = !land
                    }) { tint -> DeviceGlyph(tint, landscape = !land) }
                    RoundIcon(onClick = { open = false }) { tint -> CloseGlyph(tint) }
                }
                if (tip.isNotEmpty()) {
                    Text(
                        tip,
                        color = Color(0xFFB9C6D4),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 14.dp, top = (topPad - 38.dp).coerceAtLeast(10.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceBar(url: String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var player by remember(url) { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember(url) { mutableStateOf(false) }
    var loading by remember(url) { mutableStateOf(false) }
    var dur by remember(url) { mutableStateOf(0) }
    var pos by remember(url) { mutableStateOf(0) }
    var err by remember(url) { mutableStateOf(false) }

    DisposableEffect(url) {
        onDispose {
            runCatching { player?.release() }
            player = null
        }
    }
    LaunchedEffect(playing) {
        while (playing) {
            runCatching { player?.currentPosition ?: 0 }.getOrNull()?.let { pos = it }
            delay(200)
        }
    }
    val toggle: () -> Unit = {
        val p = player
        if (p != null) {
            if (playing) {
                runCatching { p.pause() }
                playing = false
            } else if (runCatching { p.start() }.isSuccess) {
                playing = true
            }
        } else if (!loading) {
            loading = true
            err = false
            scope.launch {
                try {
                    val mp = withContext(Dispatchers.IO) {
                        val f = ensureVoiceFile(ctx, url)
                        val m = MediaPlayer()
                        m.setDataSource(f.absolutePath)
                        m.prepare()
                        m
                    }
                    mp.setOnCompletionListener {
                        playing = false
                        pos = 0
                        runCatching { mp.seekTo(0) }
                    }
                    dur = runCatching { mp.duration }.getOrDefault(0)
                    player = mp
                    pos = 0
                    mp.start()
                    playing = true
                } catch (_: Exception) {
                    err = true
                } finally {
                    loading = false
                }
            }
        }
    }
    Column(
        Modifier
            .padding(top = 4.dp)
            .widthIn(min = 180.dp, max = 230.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF16202B))
            .clickable { toggle() }
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(Accent),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(12.dp)) {
                    val w = size.width
                    val h = size.height
                    if (playing) {
                        drawRect(
                            Color(0xFF0D131B),
                            topLeft = Offset(w * 0.16f, h * 0.1f),
                            size = Size(w * 0.24f, h * 0.8f)
                        )
                        drawRect(
                            Color(0xFF0D131B),
                            topLeft = Offset(w * 0.6f, h * 0.1f),
                            size = Size(w * 0.24f, h * 0.8f)
                        )
                    } else {
                        val tri = Path().apply {
                            moveTo(w * 0.2f, h * 0.06f)
                            lineTo(w * 0.92f, h * 0.5f)
                            lineTo(w * 0.2f, h * 0.94f)
                            close()
                        }
                        drawPath(tri, Color(0xFF0D131B))
                    }
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF2C3A4A))
                ) {
                    val frac = if (dur > 0) (pos.toFloat() / dur).coerceIn(0f, 1f) else 0f
                    if (frac > 0f) {
                        Box(
                            Modifier.fillMaxWidth(frac).fillMaxHeight().background(Accent)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        err -> "放不了"
                        loading -> "下载中…"
                        dur > 0 -> "${fmtSec(pos)} / ${fmtSec(dur)}"
                        else -> "语音"
                    },
                    color = FaintText,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun ImageThumb(url: String, imageLoader: ImageLoader, onRemove: () -> Unit) {
    val ctx = LocalContext.current
    Box(Modifier.size(58.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF101820))) {
        AsyncImage(
            model = ImageRequest.Builder(ctx).data(url).crossfade(true).build(),
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(0xCC000000))
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Text("✕", color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
private fun EyeToggleIcon(hidden: Boolean, onToggle: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            val sw = w * 0.09f
            val p = Path()
            if (hidden) {
                p.moveTo(w * 0.12f, h * 0.36f)
                p.quadraticBezierTo(w * 0.5f, h * 0.74f, w * 0.88f, h * 0.36f)
                drawPath(
                    p,
                    Accent,
                    style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawLine(
                    Accent,
                    Offset(w * 0.16f, h * 0.80f),
                    Offset(w * 0.84f, h * 0.20f),
                    sw * 1.1f,
                    StrokeCap.Round
                )
            } else {
                p.moveTo(w * 0.06f, h * 0.5f)
                p.quadraticBezierTo(w * 0.5f, h * 0.10f, w * 0.94f, h * 0.5f)
                p.quadraticBezierTo(w * 0.5f, h * 0.90f, w * 0.06f, h * 0.5f)
                p.close()
                drawPath(
                    p,
                    Accent,
                    style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawCircle(Accent, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f))
            }
        }
    }
}

@Composable
fun SettingsPanel(
    url0: String,
    dev0: String,
    tok0: String,
    fp0: String,
    onSave: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
    onStore: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    font0: Float = 15f,
    onFont: (Float) -> Unit = {},
    fontFam0: String = "",
    onFontFam: (String) -> Unit = {},
    latin0: String = "",
    onLatin: (String) -> Unit = {},
    onThinkCleared: () -> Unit = {}
) {
    var url by remember { mutableStateOf(url0) }
    var dev by remember { mutableStateOf(dev0) }
    var tok by remember { mutableStateOf(tok0) }
    var fpv by remember { mutableStateOf(fp0) }
    var tokHidden by remember { mutableStateOf(true) }
    var fpHidden by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("") }
    var picker by remember { mutableStateOf(0) }
    var exportOpen by remember { mutableStateOf(false) }
    var exportMsg by remember { mutableStateOf("") }
    val fonts = remember { systemFontFamilies() }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val panelCoordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val exportHeaderRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val exportContentRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val thinkHeaderRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val thinkContentRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val updHeaderRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val updContentRef = remember { arrayOfNulls<LayoutCoordinates>(1) }

    suspend fun revealExpanded(
        headerRef: Array<LayoutCoordinates?>,
        contentRef: Array<LayoutCoordinates?>
    ) {
        var attempts = 0
        while ((headerRef[0] == null || contentRef[0] == null) && attempts < 12) {
            withFrameNanos { }
            attempts++
        }
        val p = panelCoordsRef[0] ?: return
        val h = headerRef[0] ?: return
        val c = contentRef[0] ?: return
        val panelTop = p.positionInRoot().y
        val vh = p.size.height.toFloat()
        val margin = with(density) { 12.dp.toPx() }
        val headerTop = h.positionInRoot().y - panelTop
        val contentBottom = c.positionInRoot().y - panelTop + c.size.height
        val total = contentBottom - headerTop
        val delta = if (total <= vh - margin * 2f) {
            maxOf(0f, contentBottom - (vh - margin))
        } else {
            headerTop - margin
        }
        if (delta != 0f) {
            val target = (scroll.value + delta).toInt().coerceIn(0, scroll.maxValue)
            scroll.animateScrollTo(target)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BgColor)
            .safeDrawingPadding()
            .onGloballyPositioned { panelCoordsRef[0] = it }
    ) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(20.dp)
    ) {
        Text(
            "设置",
            color = TextColor,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(4.dp))
        Text("服务器地址、设备号、Token、证书指纹在这里改。", color = FaintText, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            textStyle = TextStyle(fontFamily = LocalChatFont.current),
            visualTransformation = LatinTrans(LocalLatinFam.current),
            label = { Text("服务器地址") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = dev,
            onValueChange = { dev = it },
            textStyle = TextStyle(fontFamily = LocalChatFont.current),
            visualTransformation = LatinTrans(LocalLatinFam.current),
            label = { Text("设备号") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = tok,
            onValueChange = { tok = it },
            textStyle = TextStyle(fontFamily = LocalChatFont.current),
            visualTransformation = if (tokHidden) FixedMaskTrans()
            else LatinTrans(LocalLatinFam.current),
            singleLine = true,
            label = { Text("Token") },
            trailingIcon = {
                EyeToggleIcon(hidden = tokHidden, onToggle = { tokHidden = !tokHidden })
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = fpv,
            onValueChange = { fpv = it },
            textStyle = TextStyle(fontFamily = LocalChatFont.current),
            visualTransformation = if (fpHidden) FixedMaskTrans()
            else LatinTrans(LocalLatinFam.current),
            singleLine = true,
            label = { Text("证书指纹（SHA-256）") },
            trailingIcon = {
                EyeToggleIcon(hidden = fpHidden, onToggle = { fpHidden = !fpHidden })
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(18.dp))

        Text("聊天字体大小：${font0.toInt()}", color = FaintText, fontSize = 13.sp)
        Slider(
            value = font0,
            onValueChange = onFont,
            valueRange = 6f..24f,
            steps = 17,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .clickable { picker = 1 }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("中文字体", color = FaintText, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            Text(
                fontFam0.ifEmpty { "系统默认" } + "  ›",
                color = Accent,
                fontSize = 14.sp,
                fontFamily = famOfName(fontFam0),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .clickable { picker = 2 }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("英文字体", color = FaintText, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            Text(
                (latin0.ifEmpty { "跟随中文" }) + "  ›",
                color = Accent,
                fontSize = 14.sp,
                fontFamily = famOfName(latin0),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(12.dp))

        val personaIds = allPersonaIds(ctx)
        val dbInfo = remember(personaIds.joinToString(",")) {
            val n = personaIds.sumOf { ChatDb(ctx, it).count() }
            val sz = personaIds.sumOf { dbSizeBytes(ctx, it) }
            "$n 条，占用 ${fmtBytes(sz)}"
        }
        Text("聊天记录：$dbInfo", color = FaintText, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .onGloballyPositioned { exportHeaderRef[0] = it }
                .clickable {
                    val willOpen = !exportOpen
                    exportOpen = willOpen
                    if (willOpen) {
                        exportContentRef[0] = null
                        scope.launch { revealExpanded(exportHeaderRef, exportContentRef) }
                    }
                }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("导出聊天记录", color = TextColor, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(if (exportOpen) "收起 ﹀" else "选人格 ﹀", color = Accent, fontSize = 13.sp)
        }
        if (exportOpen) {
            Spacer(Modifier.height(6.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { exportContentRef[0] = it }
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF111A24))
            ) {
                personaIds.forEach { mid ->
                    val label = botNameOf(ctx, mid)
                    val n = remember(mid, exportOpen) { ChatDb(ctx, mid).count() }
                    val sz = remember(mid, exportOpen) { dbSizeBytes(ctx, mid) }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                exportMsg = "导出 $label 中…"
                                scope.launch {
                                    exportMsg = try {
                                        "已导出 $label：" + withContext(Dispatchers.IO) {
                                            exportChatJson(ctx, mid)
                                        }
                                    } catch (e: Exception) {
                                        "导出失败：" + (e.message ?: e.javaClass.simpleName)
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = TextColor, fontSize = 14.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("$n 条", color = FaintText, fontSize = 12.sp)
                        Spacer(Modifier.weight(1f))
                        Text(fmtBytes(sz), color = Accent, fontSize = 13.sp)
                    }
                }
            }
            Text(
                "点人格名导出成 json",
                color = FaintText,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }
        if (exportMsg.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(exportMsg, color = FaintText, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))

        var thinkOpen by remember { mutableStateOf(false) }
        var thinkBytesText by remember { mutableStateOf("读取中…") }
        var thinkSizes by remember { mutableStateOf<Map<Long, Long>>(emptyMap()) }
        var thinkReload by remember { mutableStateOf(0) }
        val thinkRanges = remember {
            listOf("所有" to 0L, "一天前" to 1L, "三天前" to 3L, "七天前" to 7L)
        }
        LaunchedEffect(thinkReload) {
            thinkBytesText = withContext(Dispatchers.IO) {
                fmtBytes(ChatDb(ctx, appModel.value).thinkBytes())
            }
        }
        LaunchedEffect(thinkOpen, thinkReload) {
            if (!thinkOpen) {
                thinkSizes = emptyMap()
                return@LaunchedEffect
            }
            thinkSizes = withContext(Dispatchers.IO) {
                val now = System.currentTimeMillis()
                val db = ChatDb(ctx, appModel.value)
                thinkRanges.associate { (_, days) ->
                    val cutoff = if (days <= 0L) null
                        else now - days * 24L * 60L * 60L * 1000L
                    days to db.thinkBytes(cutoff)
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("思考数据", color = TextColor, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(thinkBytesText, color = Accent, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .onGloballyPositioned { thinkHeaderRef[0] = it }
                .clickable {
                    val willOpen = !thinkOpen
                    thinkOpen = willOpen
                    if (willOpen) {
                        thinkContentRef[0] = null
                        scope.launch { revealExpanded(thinkHeaderRef, thinkContentRef) }
                    }
                }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("清理思考", color = TextColor, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(if (thinkOpen) "收起 ﹀" else "选范围 ﹀", color = Accent, fontSize = 13.sp)
        }
        if (thinkOpen) {
            Spacer(Modifier.height(6.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { thinkContentRef[0] = it }
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF111A24))
            ) {
                thinkRanges.forEach { (label, days) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    val cutoff = if (days <= 0L) null
                                        else System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L
                                    withContext(Dispatchers.IO) {
                                        ChatDb(ctx, appModel.value).clearThinking(cutoff)
                                    }
                                    thinkReload++
                                    onThinkCleared()
                                    Toast.makeText(ctx, "已清理思考数据", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = TextColor, fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        val sz = thinkSizes[days]
                        Text(
                            if (sz == null) "…" else fmtBytes(sz),
                            color = Accent,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Text(
                "只删除思考内容，聊天记录保留",
                color = FaintText,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
        }
        Spacer(Modifier.height(12.dp))

        var chkBusy by remember { mutableStateOf(false) }
        var chkStatus by remember { mutableStateOf("未查询") }
        var chkDialog by remember { mutableStateOf(0) }
        var chkNewTag by remember { mutableStateOf("") }
        var chkNewNotes by remember { mutableStateOf("") }
        var updBusy by remember { mutableStateOf(false) }
        var updOpen by remember { mutableStateOf(false) }
        var updText by remember { mutableStateOf("") }
        var updProgress by remember { mutableStateOf(0f) }
        var updDownloading by remember { mutableStateOf(false) }
        var updCustom by remember { mutableStateOf("") }
        // 下载/安装期间不让屏幕熄掉
        val updView = LocalView.current
        DisposableEffect(updBusy) {
            updView.keepScreenOn = updBusy
            onDispose { updView.keepScreenOn = false }
        }
        val startUpdate: (String, Boolean) -> Unit = { src, viaGateway ->
            if (!updBusy) {
                updBusy = true
                updDownloading = true
                updProgress = 0f
                updText = "下载中…"
                scope.launch {
                    try {
                        val f = File(ctx.cacheDir, "update/icmbot-latest.apk")
                        runCatching { if (f.exists()) f.delete() }
                        if (viaGateway) {
                            downloadApk(
                                url.trimEnd('/') + "/api/apk/download",
                                f,
                                GW_DOWNLOAD_HTTP
                            ) { p -> updProgress = p }
                        } else {
                            downloadApk(src, f) { p -> updProgress = p }
                        }
                        updDownloading = false
                        val (code, name) = apkInfo(ctx, f)
                        if (code in 1..BuildConfig.VERSION_CODE) {
                            updText = "已经是最新（v$name），不重复装"
                        } else {
                            updText = "下好了 v$name，正在装…"
                            installApk(ctx, f)
                        }
                    } catch (e: Exception) {
                        updDownloading = false
                        updText = "下载失败：" + (e.message ?: e.javaClass.simpleName)
                    }
                    updBusy = false
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "当前 v" + BuildConfig.VERSION_CODE,
                color = TextColor,
                fontSize = 14.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(chkStatus, color = FaintText, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            TextButton(
                enabled = !chkBusy,
                onClick = {
                    chkBusy = true
                    chkStatus = "查询中…"
                    scope.launch {
                        try {
                            val json = fetchLatestApk(url, dev, tok)
                            if (!json.optBoolean("ok", false)) {
                                chkStatus = "查询失败"
                            } else {
                                val code = json.optInt("code", 0)
                                val rawTag = json.optString("tag", "")
                                val tag = if (rawTag.isBlank()) "v$code"
                                else if (rawTag.startsWith("v") || rawTag.startsWith("V")) rawTag
                                else "v$rawTag"
                                if (code > BuildConfig.VERSION_CODE) {
                                    chkNewTag = tag
                                    chkNewNotes = json.optString("notes", "")
                                    chkStatus = "发现新版本 $tag"
                                    chkDialog = 1
                                } else {
                                    chkStatus = "已是最新"
                                    chkDialog = 2
                                }
                            }
                        } catch (e: Exception) {
                            chkStatus = "查询失败"
                        }
                        chkBusy = false
                    }
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                if (chkBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Accent,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("刷新", color = Accent, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111A24))
                .onGloballyPositioned { updHeaderRef[0] = it }
                .clickable(enabled = !updBusy) {
                    if (!updBusy) {
                        val willOpen = !updOpen
                        updOpen = willOpen
                        if (willOpen) {
                            updContentRef[0] = null
                            scope.launch { revealExpanded(updHeaderRef, updContentRef) }
                        }
                    }
                }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("从其他来源下载", color = TextColor, fontSize = 14.sp)
            if (updText.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    updText,
                    color = FaintText,
                    fontSize = 12.sp,
                    maxLines = 2
                )
            }
            Spacer(Modifier.weight(1f))
            if (updBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Accent,
                    strokeWidth = 2.dp
                )
            } else {
                Text(if (updOpen) "收起 ﹀" else "展开 ﹀", color = Accent, fontSize = 13.sp)
            }
        }
        if (updOpen && !updBusy) {
            Spacer(Modifier.height(6.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { updContentRef[0] = it }
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF111A24))
            ) {
                UPDATE_SOURCES.forEach { (label, link) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { startUpdate(link, false) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = TextColor, fontSize = 14.sp)
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = url.isNotBlank()) { startUpdate("", true) }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "自家服务器分发",
                        color = if (url.isNotBlank()) TextColor else FaintText,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (url.isNotBlank()) "走上面填的网关" else "先填网关地址",
                        color = FaintText,
                        fontSize = 11.sp
                    )
                }
                OutlinedTextField(
                    value = updCustom,
                    onValueChange = { updCustom = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    singleLine = true,
                    label = { Text("自定义 apk 地址", fontSize = 11.sp) }
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = updCustom.isNotBlank()) {
                            var u = updCustom.trim()
                            if (!u.startsWith("http")) u = "https://$u"
                            startUpdate(u, false)
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "从自定义地址下载",
                        color = if (updCustom.isNotBlank()) Accent else FaintText,
                        fontSize = 14.sp
                    )
                }
            }
        }
        if (updDownloading) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { updProgress },
                modifier = Modifier.fillMaxWidth(),
                color = Accent
            )
        }
        if (chkDialog == 1) {
            AlertDialog(
                onDismissRequest = { chkDialog = 0 },
                containerColor = Color(0xFF16202B),
                title = { Text("发现新版本 $chkNewTag", color = TextColor, fontSize = 16.sp) },
                text = {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (chkNewNotes.isBlank()) {
                            Text("无更新说明", color = FaintText, fontSize = 13.sp)
                        } else {
                            MdText(chkNewNotes, TextColor, 13f)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        chkDialog = 0
                        startUpdate(UPDATE_LATEST, false)
                    }) {
                        Text("更新到 $chkNewTag", color = Accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { chkDialog = 0 }) {
                        Text("取消", color = FaintText)
                    }
                }
            )
        }
        if (chkDialog == 2) {
            AlertDialog(
                onDismissRequest = { chkDialog = 0 },
                containerColor = Color(0xFF16202B),
                title = { Text("已是最新版本", color = TextColor, fontSize = 16.sp) },
                text = {
                    Text(
                        "当前版本 v" + BuildConfig.VERSION_CODE + " 已是最新",
                        color = TextColor,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { chkDialog = 0 }) {
                        Text("确定", color = Accent)
                    }
                }
            )
        }
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = { onSave(url.trim(), dev.trim(), tok.trim(), fpv.trim()) },
                shape = RoundedCornerShape(22.dp)
            ) { Text("保存") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = {
                    status = "测试中…"
                    onStore(url.trim(), dev.trim(), tok.trim(), fpv.trim())
                    scope.launch {
                        status = try {
                            apiHealth(url.trim())
                        } catch (e: Exception) {
                            "失败：" + (e.message ?: e.javaClass.simpleName)
                        }
                    }
                },
                shape = RoundedCornerShape(22.dp)
            ) { Text("测试连接") }
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onBack) { Text("返回") }
        }

        if (status.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(status, color = FaintText, fontSize = 13.sp)
        }
    }
    }

    if (picker != 0) {
        val zh = picker == 1
        val curSel = if (zh) fontFam0 else latin0
        Dialog(onDismissRequest = { picker = 0 }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16202B))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (zh) "中文字体" else "英文字体",
                        color = TextColor,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "✕",
                        color = FaintText,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { picker = 0 }
                            .padding(6.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF111A24))
                        .verticalScroll(rememberScrollState())
                ) {
                    fonts.forEach { name ->
                        val on = name == curSel
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(if (on) Color(0xFF20364B) else Color.Transparent)
                                .clickable {
                                    if (zh) onFontFam(name) else onLatin(name)
                                    picker = 0
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (on) Accent else Color(0xFF2B3A4A))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                (if (name.isEmpty()) (if (zh) "系统默认" else "跟随中文") else name) +
                                    (if (zh) "　鲸鱼 汉字 abc 123" else "  abc ABC 123"),
                                color = if (on) Accent else TextColor,
                                fontSize = 14.sp,
                                fontFamily = famOfName(name),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun fmtClock(ts: Long): String =
    if (ts <= 0) "" else java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        .format(java.util.Date(ts))

private fun choiceStateJson(raw: String?, state: String, chosen: String): String? {
    if (raw.isNullOrBlank()) return null
    val o = runCatching { JSONObject(raw) }.getOrNull() ?: return raw
    o.put("state", state)
    o.put("chosen", chosen)
    return o.toString()
}

private fun fmtFullTime(ts: Long): String =
    if (ts <= 0) "" else java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
        .format(java.util.Date(ts))

private fun fmtTime(ts: Long): String =
    if (ts <= 0) "" else java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
        .format(java.util.Date(ts))

@Composable
private fun ProfilePanel(
    db: ChatDb,
    url: String,
    device: String,
    token: String,
    onBack: () -> Unit,
    onModels: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val persona = appModel.value
    var total by remember { mutableStateOf(-1) }
    var stars by remember { mutableStateOf(-1) }
    var firstTs by remember { mutableStateOf(0L) }
    var editing by remember { mutableStateOf(0) }
    var editText by remember { mutableStateOf("") }
    var picking by remember { mutableStateOf(0) } // 1=主题色 2=功能图标
    var colorMenu by remember { mutableStateOf(false) }
    var personaOpen by remember { mutableStateOf(false) }
    var personaText by remember { mutableStateOf("") }
    var personaName by remember { mutableStateOf("") }
    var personaMsg by remember { mutableStateOf("") }
    var personaBusy by remember { mutableStateOf(false) }
    var personaList by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var personaCurId by remember { mutableStateOf("") }
    var personaCurName by remember { mutableStateOf("") }
    var personaMenuOpen by remember { mutableStateOf(false) }
    var balText by remember(persona) {
        mutableStateOf(getBal(ctx, persona).ifEmpty { "还没查过，点右边" })
    }
    var balBusy by remember { mutableStateOf(false) }
    var selectedProvider by remember(persona) { mutableStateOf(getProviderId(ctx, persona)) }
    var selectedLabel by remember(persona) { mutableStateOf(getProviderLabel(ctx, persona)) }
    var modelOpen by remember { mutableStateOf(false) }
    var modelList by remember { mutableStateOf(listOf<ModelOption>()) }
    var modelLoading by remember { mutableStateOf(false) }
    var modelError by remember { mutableStateOf("") }
    var modelReload by remember { mutableStateOf(0) }
    val balSpin = rememberInfiniteTransition()
    val balAngle by balSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "balAngle"
    )
    // 一进 profile 就把当前人格的提示词拉回来
    LaunchedEffect(persona) {
        try {
            val j = apiPersonaGet(url, device, token, persona)
            if (j.optBoolean("ok")) {
                personaText = j.optString("system_prompt")
            }
        } catch (_: Exception) {
        }
        personaName = botNameOf(ctx, persona)
    }
    LaunchedEffect(modelOpen, modelReload) {
        if (!modelOpen) return@LaunchedEffect
        modelLoading = true
        modelError = ""
        modelList = emptyList()
        try {
            val j = apiModels(url, device, token)
            if (!j.optBoolean("ok", false)) {
                modelError = j.optString("error", "加载失败")
            } else {
                val opts = parseModelOptions(j)
                modelList = opts
                if (opts.isEmpty()) {
                    modelError = "没有可用模型"
                } else {
                    val stored = sp(ctx).getString(pKey("provider", persona), "") ?: ""
                    val effective = stored.ifEmpty { defaultProviderOf(persona) }
                    val hit = if (effective.isNotEmpty()) {
                        opts.firstOrNull { modelOptionMatches(it, effective) }
                    } else null
                    val chosen = hit ?: opts.firstOrNull { it.enabled }
                    if (chosen != null) {
                        setPersonaProvider(ctx, persona, chosen.providerId, chosen.label)
                        selectedProvider = chosen.providerId
                        selectedLabel = chosen.label
                    }
                }
            }
        } catch (e: Exception) {
            modelError = "加载失败：" + (e.message ?: e.javaClass.simpleName)
        }
        modelLoading = false
    }
    val queryBal = {
        if (!balBusy) {
            balBusy = true
            val qm = persona
            val qp = selectedProvider.ifEmpty { getProviderId(ctx, persona) }
            scope.launch {
                val res = try {
                    balToText(apiBalance(url, device, token, qm, qp))
                } catch (e: Exception) {
                    "查询失败：" + (e.message ?: e.javaClass.simpleName)
                }
                balText = res
                if (!res.startsWith("查询失败")) {
                    withContext(Dispatchers.IO) { setBal(ctx, qm, res) }
                }
                balBusy = false
            }
        }
    }
    var cropSrc by remember { mutableStateOf<Uri?>(null) }
    val pickAvatar = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) cropSrc = uri
    }

    val cs = cropSrc
    if (cs != null) {
        AvatarCropPanel(
            src = cs,
            onCancel = { cropSrc = null },
            onDone = { bmp ->
                scope.launch {
                    val f = withContext(Dispatchers.IO) { saveAvatarBitmap(ctx, bmp) }
                    if (f != null) {
                        val old = appAvatarPath.value
                        setBotAvatar(ctx, f)
                        if (old.isNotEmpty() && old != f) runCatching { File(old).delete() }
                    }
                    cropSrc = null
                }
            }
        )
        return
    }

    LaunchedEffect(db) {
        total = -1
        stars = -1
        withContext(Dispatchers.IO) {
            total = db.count()
            stars = db.starCount()
            firstTs = db.firstTs()
        }
    }

    Column(Modifier.fillMaxSize().background(BgColor).safeDrawingPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.width(10.dp))
            Text(
                botName() + " 的主页",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                TopBarSlot({ onModels() }) { ModelIcon(Accent) }
                TopBarSlot({ onBack() }) { BackIcon(Accent) }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BotAvatar(
                    84,
                    Modifier.clickable {
                        pickAvatar.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        botName(),
                        color = TextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        fontFamily = LocalChatFont.current,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                editText = botName()
                                editing = 1
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        botSub(),
                        color = FaintText,
                        fontSize = 13.sp,
                        fontFamily = LocalChatFont.current,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                editText = botSub()
                                editing = 2
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "版本 " + BuildConfig.VERSION_NAME,
                        color = FaintText,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.weight(1f))
                Column(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { modelOpen = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        (selectedLabel.ifEmpty { "选择模型" }) + " ▾",
                        color = Accent,
                        fontSize = 11.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(max = 150.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                "点名字和副标题可以改，点头像换一张",
                color = FaintText,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(18.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF111A24))
            ) {
                ProfileColorRow("颜色", "主题色与本地功能图标", ThemeColor) { colorMenu = true }
                PersonaRow(personaName) {
                    personaOpen = true
                    personaMsg = ""
                    personaText = ""
                    personaList = emptyList()
                    personaCurId = ""
                    personaCurName = ""
                    personaMenuOpen = false
                    personaBusy = true
                    scope.launch {
                        try {
                            val lj = apiPersonasList(url, device, token, persona)
                            if (lj.optBoolean("ok")) {
                                val arr = lj.optJSONArray("personas") ?: JSONArray()
                                val list = ArrayList<Pair<String, String>>()
                                for (i in 0 until arr.length()) {
                                    val o = arr.optJSONObject(i) ?: continue
                                    val pid = o.optString("persona_id")
                                    if (pid.isEmpty()) continue
                                    list.add(pid to o.optString("name").ifEmpty { pid })
                                }
                                personaList = list
                                val boundId = lj.optString("bound")
                                val cur = if (boundId.isNotEmpty()) {
                                    list.firstOrNull { it.first == boundId }
                                } else null
                                personaCurId = boundId.ifEmpty { cur?.first ?: list.firstOrNull()?.first ?: "" }
                                personaCurName = cur?.second ?: ""
                            } else {
                                personaMsg = lj.optString("error", "读取人格库失败")
                            }
                        } catch (e: Exception) {
                            personaMsg = "读取失败：" + (e.message ?: e.javaClass.simpleName)
                        }
                        if (personaMsg.isEmpty()) {
                            try {
                                val j = apiPersonaGet(url, device, token, persona)
                                if (j.optBoolean("ok")) {
                                    personaText = j.optString("system_prompt")
                                    val nm = j.optString("name")
                                    if (nm.isNotEmpty()) personaCurName = nm
                                    val pid = j.optString("persona_id")
                                    if (personaCurId.isEmpty() && pid.isNotEmpty()) personaCurId = pid
                                } else {
                                    personaMsg = j.optString("error", "读取失败")
                                }
                            } catch (e: Exception) {
                                personaMsg = "读取失败：" + (e.message ?: e.javaClass.simpleName)
                            }
                        }
                        personaBusy = false
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF111A24))
            ) {
                ProfileRow("消息", if (total < 0) "…" else "$total 条")
                ProfileRow("收藏", if (stars < 0) "…" else "$stars 条")
                ProfileRow(
                    "开始聊",
                    if (firstTs <= 0L) "…" else java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date(firstTs))
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("余额", color = FaintText, fontSize = 13.sp)
                    Spacer(Modifier.width(16.dp))
                    Text(
                        balText,
                        color = TextColor,
                        fontSize = 14.sp,
                        fontFamily = LocalChatFont.current,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !balBusy) { queryBal() },
                        contentAlignment = Alignment.Center
                    ) {
                        BalRefreshIcon(
                            color = if (balBusy) Accent else Accent.copy(alpha = 0.75f),
                            angle = if (balBusy) balAngle else 0f
                        )
                    }
                }
                ProfileRow("服务器", url)
                ProfileRow("设备号", device)
            }
        }
    }

    if (editing != 0) {
        val isName = editing == 1
        Dialog(onDismissRequest = { editing = 0 }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16202B))
                    .padding(16.dp)
            ) {
                Text(if (isName) "改名字" else "改副标题", color = TextColor, fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { editing = 0 }) {
                        Text("取消", color = FaintText)
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = {
                            val v = editText.trim()
                            if (isName) setBotName(ctx, v) else setBotSub(ctx, v)
                            editing = 0
                        },
                        shape = RoundedCornerShape(22.dp)
                    ) { Text("保存") }
                }
            }
        }
    }

    if (personaOpen) {
        val fs = getFontSize(ctx)
        Dialog(onDismissRequest = { if (!personaBusy) personaOpen = false }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16202B))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (personaCurName.isEmpty()) "人格设定" else "人格设定 · $personaCurName",
                        color = TextColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "✕",
                        color = FaintText,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !personaBusy) { personaOpen = false }
                            .padding(6.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !personaBusy && personaList.isNotEmpty()) {
                                personaMenuOpen = true
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "人格：" + personaCurName.ifEmpty { "未选择" } + " ▾",
                            color = Accent,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 260.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = personaMenuOpen,
                        onDismissRequest = { personaMenuOpen = false },
                        properties = PopupProperties(focusable = false),
                        shape = RoundedCornerShape(14.dp),
                        containerColor = Color(0xFF1B2430),
                        tonalElevation = 0.dp,
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, Color(0xFF2E3A48))
                    ) {
                        BackHandler(enabled = personaMenuOpen) { personaMenuOpen = false }
                        personaList.forEach { (pid, nm) ->
                            val on = pid == personaCurId
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        nm + if (on) "  ✓" else "",
                                        color = if (on) Accent else TextColor,
                                        fontSize = 14.sp,
                                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                modifier = Modifier.height(44.dp),
                                onClick = {
                                    personaMenuOpen = false
                                    if (pid != personaCurId) {
                                        personaBusy = true
                                        personaMsg = "切换中…"
                                        scope.launch {
                                            try {
                                                val sj = apiPersonaSelect(url, device, token, persona, pid)
                                                if (sj.optBoolean("ok")) {
                                                    personaCurId = pid
                                                    val j = apiPersonaGet(url, device, token, persona)
                                                    if (j.optBoolean("ok")) {
                                                        personaText = j.optString("system_prompt")
                                                        personaCurName = j.optString("name").ifEmpty { nm }
                                                        personaMsg = "已切到「$personaCurName」"
                                                    } else {
                                                        personaCurName = nm
                                                        personaMsg = j.optString("error", "读取失败")
                                                    }
                                                } else {
                                                    personaMsg = sj.optString("error", "切换失败")
                                                }
                                            } catch (e: Exception) {
                                                personaMsg = "切换失败：" + (e.message ?: e.javaClass.simpleName)
                                            }
                                            personaBusy = false
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                if (personaBusy && personaMsg.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = Accent,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("加载中…", color = FaintText, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = personaText,
                    onValueChange = { personaText = it },
                    enabled = !personaBusy,
                    textStyle = TextStyle(
                        fontFamily = LocalChatFont.current,
                        fontSize = fs.sp,
                        lineHeight = (fs * 1.5f).sp
                    ),
                    visualTransformation = LatinTrans(LocalLatinFam.current),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 360.dp, max = 440.dp)
                )
                if (personaMsg.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(personaMsg, color = FaintText, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = { personaOpen = false },
                        enabled = !personaBusy
                    ) { Text("取消", color = FaintText) }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        enabled = !personaBusy && personaText.isNotBlank(),
                        onClick = {
                            personaBusy = true
                            personaMsg = "保存中…"
                            scope.launch {
                                try {
                                    val j = apiPersonaSet(
                                        url, device, token, persona, personaText
                                    )
                                    if (j.optBoolean("ok")) {
                                        val nm = personaCurName.ifEmpty { botNameOf(ctx, persona) }
                                        val len = if (j.has("length")) j.optInt("length") else personaText.length
                                        personaMsg = "已保存到「$nm」（$len 字）"
                                        personaBusy = false
                                    } else {
                                        personaMsg = j.optString("error", "保存失败")
                                        personaBusy = false
                                    }
                                } catch (e: Exception) {
                                    personaMsg = "保存失败：" + (e.message ?: e.javaClass.simpleName)
                                    personaBusy = false
                                }
                            }
                        },
                        shape = RoundedCornerShape(22.dp)
                    ) { Text("保存") }
                }
            }
        }
    }

    if (modelOpen) {
        Dialog(onDismissRequest = { modelOpen = false }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16202B))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "选择模型",
                        color = TextColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "✕",
                        color = FaintText,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { modelOpen = false }
                            .padding(6.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (modelLoading) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Accent,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("加载中…", color = FaintText, fontSize = 13.sp)
                    }
                }
                if (modelError.isNotEmpty()) {
                    Text(
                        modelError,
                        color = Color(0xFFFF9A94),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { modelReload++ },
                        shape = RoundedCornerShape(22.dp)
                    ) { Text("重试") }
                }
                if (!modelLoading && modelError.isEmpty()) {
                    val curProvider = selectedProvider.ifEmpty { defaultProviderOf(persona) }
                    val groups = modelList
                        .groupBy { modelGroupOf(it.providerId) }
                        .toSortedMap(compareBy<String> { it.lowercase() }.thenBy { it })
                        .mapValues { (_, v) -> v.sortedWith(compareBy({ it.providerId }, { it.model })) }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        groups.forEach { (group, opts) ->
                            Text(
                                group,
                                color = FaintText.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                            )
                            opts.forEach { opt ->
                                val on = modelOptionMatches(opt, curProvider)
                                val baseMod = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            on -> Color(0xFF20364B)
                                            opt.enabled -> Color(0xFF111A24)
                                            else -> Color(0xFF141B23)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            on -> Accent
                                            opt.enabled -> Color(0xFF233240)
                                            else -> Color(0xFF1D2833)
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                val rowMod = if (opt.enabled) {
                                    baseMod.clickable {
                                        setPersonaProvider(ctx, persona, opt.providerId, opt.label)
                                        selectedProvider = opt.providerId
                                        selectedLabel = opt.label
                                        modelOpen = false
                                    }
                                } else baseMod
                                Row(
                                    rowMod.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            opt.label,
                                            color = when {
                                                !opt.enabled -> FaintText.copy(alpha = 0.6f)
                                                on -> Accent
                                                else -> TextColor
                                            },
                                            fontSize = 14.sp,
                                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = listOf(opt.providerId, opt.model)
                                            .filter { it.isNotEmpty() }
                                            .distinct()
                                            .joinToString(" / ")
                                        if (sub.isNotEmpty() && sub != opt.label) {
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                sub,
                                                color = FaintText.copy(alpha = if (opt.enabled) 1f else 0.6f),
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (!opt.enabled) {
                                        Text(
                                            "未启用",
                                            color = FaintText.copy(alpha = 0.7f),
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                    if (on) {
                                        Text(
                                            "✓",
                                            color = Accent,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (colorMenu) {
        Dialog(onDismissRequest = { colorMenu = false }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF16202B))
                    .padding(16.dp)
            ) {
                Text("改哪一项的颜色", color = TextColor, fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF111A24))
                ) {
                    ColorPickRow("主题颜色", "聊天和标题栏背景，图标色/气泡/思考框自动配色", ThemeColor) {
                        colorMenu = false
                        picking = 1
                    }
                    ColorPickRow("本地功能图标", "本地功能菜单的图标颜色（默认淡橙）", ToolIconColor) {
                        colorMenu = false
                        picking = 2
                    }
                }
            }
        }
    }

    if (picking != 0) {
        val isTheme = picking == 1
        val title = if (isTheme) "主题颜色" else "本地功能图标"
        val initial = if (isTheme) themeOf(ctx, appModel.value) else toolIconOf(ctx, appModel.value)
        ColorPickerDialog(
            title = title,
            hint = if (isTheme) "当背景用，会自动压暗" else "",
            initial = initial,
            clampForBg = isTheme,
            onDismiss = { picking = 0 },
            onReset = {
                if (picking == 1) setTheme(ctx, defaultAccentOf(appModel.value))
                else setToolIcon(ctx, 0xFFF0B27A.toInt())
                picking = 0
            },
            onPick = { c ->
                if (picking == 1) setTheme(ctx, c) else setToolIcon(ctx, c)
                picking = 0
            }
        )
    }
}

@Composable
private fun ColorPickRow(label: String, sub: String, swatch: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(swatch)
                .border(1.dp, Color(0x33FFFFFF), CircleShape)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = TextColor, fontSize = 14.sp)
            Spacer(Modifier.height(2.dp))
            Text(sub, color = FaintText, fontSize = 11.sp)
        }
        Text("选色 ›", color = FaintText, fontSize = 12.sp)
    }
}

@Composable
private fun PersonaRow(personaName: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("人格设定", color = TextColor, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text((if (personaName.isEmpty()) "未设置" else personaName) + "  ›", color = FaintText, fontSize = 12.sp)
    }
}

@Composable
private fun ProfileColorRow(
    label: String,
    sub: String,
    swatch: Color,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(swatch)
                .border(1.dp, Color(0x33FFFFFF), CircleShape)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = TextColor, fontSize = 14.sp)
            Spacer(Modifier.height(2.dp))
            Text(sub, color = FaintText, fontSize = 11.sp)
        }
        Text("调色盘", color = FaintText, fontSize = 12.sp)
    }
}

@Composable
private fun ColorPickerDialog(
    title: String,
    hint: String,
    initial: Int,
    clampForBg: Boolean,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onPick: (Int) -> Unit
) {
    val initHsv = remember(initial) {
        FloatArray(3).also {
            android.graphics.Color.colorToHSV(initial or 0xFF000000.toInt(), it)
        }
    }
    var hue by remember { mutableStateOf(initHsv[0]) }
    var sat by remember { mutableStateOf(initHsv[1]) }
    var bri by remember { mutableStateOf(initHsv[2]) }
    val raw = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, bri))
    val shown = if (clampForBg) darkenTheme(raw) else raw

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF16202B))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = TextColor, fontSize = 16.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    "✕",
                    color = FaintText,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(6.dp)
                )
            }
            if (hint.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(hint, color = FaintText, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))

            // 明度/饱和度方块
            var sqW by remember { mutableStateOf(0f) }
            var sqH by remember { mutableStateOf(0f) }
            fun pickSv(x: Float, y: Float) {
                if (sqW <= 0f || sqH <= 0f) return
                sat = (x / sqW).coerceIn(0f, 1f)
                bri = (1f - y / sqH).coerceIn(0f, 1f)
            }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val d = awaitFirstDown()
                            pickSv(d.position.x, d.position.y)
                            while (true) {
                                val e = awaitPointerEvent()
                                val ch = e.changes.firstOrNull() ?: break
                                if (!ch.pressed) break
                                pickSv(ch.position.x, ch.position.y)
                                ch.consume()
                            }
                        }
                    }
            ) {
                sqW = size.width
                sqH = size.height
                drawRect(
                    Brush.horizontalGradient(
                        listOf(
                            Color.White,
                            Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                        )
                    )
                )
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                val cx = sat * size.width
                val cy = (1f - bri) * size.height
                drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(cx, cy), style = Stroke(2.dp.toPx()))
                drawCircle(Color.Black.copy(alpha = 0.5f), radius = 9.5.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
            }

            Spacer(Modifier.height(12.dp))

            // 色相条
            var hueW by remember { mutableStateOf(0f) }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val d = awaitFirstDown()
                            hue = (d.position.x / hueW * 360f).coerceIn(0f, 359.9f)
                            while (true) {
                                val e = awaitPointerEvent()
                                val ch = e.changes.firstOrNull() ?: break
                                if (!ch.pressed) break
                                hue = (ch.position.x / hueW * 360f).coerceIn(0f, 359.9f)
                                ch.consume()
                            }
                        }
                    }
            ) {
                hueW = size.width
                drawRect(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFFFF0000), Color(0xFFFFFF00), Color(0xFF00FF00),
                            Color(0xFF00FFFF), Color(0xFF0000FF), Color(0xFFFF00FF),
                            Color(0xFFFF0000)
                        )
                    )
                )
                val hx = (hue / 360f).coerceIn(0f, 1f) * size.width
                drawCircle(ThemeColor.copy(alpha = 0f), radius = 1f, center = Offset.Zero)
                drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(hx, size.height / 2), style = Stroke(2.dp.toPx()))
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(shown))
                        .border(1.dp, Color(0x33FFFFFF), CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "#%06X".format(shown and 0xFFFFFF),
                    color = FaintText,
                    fontSize = 12.sp
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onReset) { Text("恢复默认", color = FaintText) }
                Button(
                    onClick = { onPick(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, bri))) },
                    shape = RoundedCornerShape(22.dp)
                ) { Text("确定") }
            }
        }
    }
}


// 模型列表用：每个模型自己的头像，没设就是该模型的图标色圆
@Composable
private fun ModelAvatar(model: String, size: Int, ring: Boolean = false) {
    val ctx = LocalContext.current
    val path = remember(model) { getBotAvatar(ctx, model) }
    val f = if (path.isNotEmpty()) File(path) else null
    val m = Modifier
        .size(size.dp)
        .clip(CircleShape)
        .then(if (ring) Modifier.border(2.dp, Accent, CircleShape) else Modifier)
    if (f != null && f.exists()) {
        AsyncImage(
            model = ImageRequest.Builder(ctx).data(f).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = m
        )
    } else {
        Box(m.background(Color(iconOf(ctx, model))))
    }
}

@Composable
private fun ModelsPanel(
    url: String,
    device: String,
    token: String,
    onPick: (String) -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ids = remember { mutableStateListOf<String>() }
    var loaded by remember { mutableStateOf(false) }
    var counts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var refresh by remember { mutableStateOf(0) }
    var deleteMode by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ids.clear()
        ids.addAll(allPersonaIds(ctx))
        loaded = true
    }
    LaunchedEffect(loaded, ids.size, refresh) {
        if (!loaded) return@LaunchedEffect
        val snapshot = ids.toList()
        counts = withContext(Dispatchers.IO) {
            snapshot.associateWith { ChatDb(ctx, it).count() }
        }
    }

    fun addPersona() {
        if (busy) return
        busy = true
        scope.launch {
            val cur = appModel.value
            val existing = ids.toList()
            var ts = System.currentTimeMillis()
            var newId = "p_$ts"
            while (newId in existing) {
                ts++
                newId = "p_$ts"
            }
            var n = 1
            var newName = "新人格"
            while (existing.any { botNameOf(ctx, it) == newName }) {
                n++
                newName = "新人格 $n"
            }
            var provId = ""
            var provLabel = ""
            try {
                val j = apiModels(url, device, token)
                if (j.optBoolean("ok", false)) {
                    val first = parseModelOptions(j).firstOrNull { it.enabled }
                    if (first != null) {
                        provId = first.providerId
                        provLabel = first.label
                    }
                }
            } catch (_: Exception) {
            }
            if (provId.isEmpty()) {
                provId = getProviderId(ctx, cur)
                provLabel = getProviderLabel(ctx, cur)
            }
            if (provId.isEmpty()) {
                provId = defaultProviderOf(DEF_MODEL)
                provLabel = provId
            }
            setBotName(ctx, newName, newId)
            setBotSub(ctx, "", newId)
            setBotAvatar(ctx, "", newId)
            setPersonaProvider(ctx, newId, provId, provLabel)
            addPersonaId(ctx, newId)
            ids.add(newId)
            refresh++
            var ok = true
            var err = ""
            try {
                val j = apiPersonaSet(
                    url, device, token, newId,
                    "你是一个友好的聊天助手，说话自然简洁。", newId
                )
                if (!j.optBoolean("ok", false)) {
                    ok = false
                    err = j.optString("error", "创建失败")
                }
            } catch (e: Exception) {
                ok = false
                err = e.message ?: e.javaClass.simpleName
            }
            if (ok) {
                setModel(ctx, newId)
            } else {
                Toast.makeText(
                    ctx,
                    "服务器创建人格失败：$err（已保存在本地）",
                    Toast.LENGTH_LONG
                ).show()
            }
            busy = false
        }
    }

    fun removePersona(id: String) {
        if (busy) return
        if (ids.size <= 1) {
            Toast.makeText(ctx, "至少保留一个人格", Toast.LENGTH_SHORT).show()
            return
        }
        busy = true
        scope.launch {
            var ok = true
            var err = ""
            try {
                val j = apiPersonaDelete(url, device, token, id)
                if (!j.optBoolean("ok", false)) {
                    ok = false
                    err = j.optString("error", "删除失败")
                }
            } catch (e: Exception) {
                ok = false
                err = e.message ?: e.javaClass.simpleName
            }
            if (!ok) {
                Toast.makeText(ctx, "删除失败：$err", Toast.LENGTH_LONG).show()
            } else {
                withContext(Dispatchers.IO) {
                    runCatching { ChatDb(ctx, id).clearAll() }
                }
                val wasCurrent = appModel.value == id
                clearPersonaLocal(ctx, id)
                removePersonaId(ctx, id)
                chatScrollMem.remove(id)
                ids.remove(id)
                pendingDelete = null
                if (wasCurrent) {
                    val next = allPersonaIds(ctx).firstOrNull() ?: DEF_MODEL
                    setModel(ctx, next)
                }
                refresh++
                Toast.makeText(ctx, "已删除", Toast.LENGTH_SHORT).show()
            }
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgColor).safeDrawingPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "切换人格",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                TopBarSlot({ deleteMode = !deleteMode }) {
                    TrashIcon(if (deleteMode) Color(0xFFE0596B) else Accent)
                }
                TopBarSlot({ onBack() }) { BackIcon(Accent) }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            ids.forEach { id ->
                val on = appModel.value == id
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (on) Color(0xFF20364B) else Color(0xFF111A24))
                        .border(
                            1.dp,
                            if (on) Accent else Color(0xFF233240),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { if (!busy) onPick(id) }
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModelAvatar(id, 38, on)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            botNameOf(ctx, id),
                            color = if (on) Accent else TextColor,
                            fontSize = 15.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        val label = getProviderLabel(ctx, id).ifEmpty { "未选择模型" }
                        Text(
                            label,
                            color = FaintText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val c = counts[id]
                    Text(
                        if (c == null) "…" else "$c 条",
                        color = FaintText,
                        fontSize = 12.sp
                    )
                    if (deleteMode) {
                        Spacer(Modifier.width(10.dp))
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0596B))
                                .clickable {
                                    if (ids.size <= 1) {
                                        Toast.makeText(ctx, "至少保留一个人格", Toast.LENGTH_SHORT).show()
                                    } else {
                                        pendingDelete = id
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "✕",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF111A24))
                    .border(1.dp, Color(0xFF233240), RoundedCornerShape(14.dp))
                    .clickable { addPersona() }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E3A8A)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "＋",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "添加人格",
                        color = TextColor,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (busy) "处理中…" else "新建一个人格",
                        color = FaintText,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "切过去就是另一间屋子，这边的记录不会被带过去",
                color = FaintText,
                fontSize = 11.sp
            )
        }
    }

    val delId = pendingDelete
    if (delId != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) pendingDelete = null },
            containerColor = Color(0xFF16202B),
            title = { Text("删除人格", color = TextColor, fontSize = 16.sp) },
            text = {
                Text(
                    "确定删除「${botNameOf(ctx, delId)}」？删除会清空服务器上下文和本地聊天记录/思考，无法恢复。",
                    color = TextColor,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = { removePersona(delId) }) {
                    Text(if (busy) "删除中…" else "删除", color = Color(0xFFE0596B))
                }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { pendingDelete = null }) {
                    Text("取消", color = FaintText)
                }
            }
        )
    }
}

@Composable
private fun TrashIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.09f
        drawLine(color, Offset(w * 0.15f, h * 0.27f), Offset(w * 0.85f, h * 0.27f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.40f, h * 0.16f), Offset(w * 0.60f, h * 0.16f), sw, StrokeCap.Round)
        val p = Path()
        p.moveTo(w * 0.25f, h * 0.32f)
        p.lineTo(w * 0.30f, h * 0.86f)
        p.quadraticBezierTo(w * 0.30f, h * 0.92f, w * 0.36f, h * 0.92f)
        p.lineTo(w * 0.64f, h * 0.92f)
        p.quadraticBezierTo(w * 0.70f, h * 0.92f, w * 0.70f, h * 0.86f)
        p.lineTo(w * 0.75f, h * 0.32f)
        drawPath(p, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.42f, h * 0.43f), Offset(w * 0.42f, h * 0.77f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.58f, h * 0.43f), Offset(w * 0.58f, h * 0.77f), sw, StrokeCap.Round)
    }
}

@Composable
fun BackIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.10f
        val p = Path()
        p.moveTo(w * 0.34f, h * 0.34f)
        p.lineTo(w * 0.62f, h * 0.34f)
        p.quadraticBezierTo(w * 0.86f, h * 0.34f, w * 0.82f, h * 0.60f)
        p.quadraticBezierTo(w * 0.78f, h * 0.84f, w * 0.50f, h * 0.80f)
        drawPath(
            p,
            color,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color,
            Offset(w * 0.34f, h * 0.34f),
            Offset(w * 0.50f, h * 0.17f),
            sw,
            StrokeCap.Round
        )
        drawLine(
            color,
            Offset(w * 0.34f, h * 0.34f),
            Offset(w * 0.50f, h * 0.51f),
            sw,
            StrokeCap.Round
        )
    }
}

@Composable
fun ModelIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.09f
        // 天线
        drawLine(
            color, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.30f),
            strokeWidth = sw, cap = StrokeCap.Round
        )
        drawCircle(color, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.13f))
        // 头
        drawRoundRect(
            color,
            topLeft = Offset(w * 0.12f, h * 0.30f),
            size = Size(w * 0.76f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = sw)
        )
        // 眼睛
        drawCircle(color, radius = w * 0.065f, center = Offset(w * 0.35f, h * 0.58f))
        drawCircle(color, radius = w * 0.065f, center = Offset(w * 0.65f, h * 0.58f))
        // 侧耳
        drawLine(
            color, Offset(w * 0.05f, h * 0.56f), Offset(w * 0.12f, h * 0.56f),
            strokeWidth = sw, cap = StrokeCap.Round
        )
        drawLine(
            color, Offset(w * 0.88f, h * 0.56f), Offset(w * 0.95f, h * 0.56f),
            strokeWidth = sw, cap = StrokeCap.Round
        )
    }
}

private fun loadAvatarBitmap(ctx: Context, uri: Uri): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
    while (maxDim / sample > 2048) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
}.getOrNull()

private fun saveAvatarBitmap(ctx: Context, bmp: Bitmap): String? = runCatching {
    val out = File(ctx.filesDir, "avatar_" + System.currentTimeMillis() + ".jpg")
    out.outputStream().use { os ->
        bmp.compress(Bitmap.CompressFormat.JPEG, 92, os)
    }
    out.takeIf { it.exists() && it.length() > 0 }?.absolutePath
}.getOrNull()

// 选完图先裁：双指缩放、单指拖动，圆形取景框里的内容就是头像
@Composable
private fun AvatarCropPanel(
    src: Uri,
    onCancel: () -> Unit,
    onDone: (Bitmap) -> Unit
) {
    val ctx = LocalContext.current
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(src) {
        bmp = withContext(Dispatchers.IO) { loadAvatarBitmap(ctx, src) }
    }
    val boxDp = 260
    val S = with(LocalDensity.current) { boxDp.dp.toPx() }
    var z by remember { mutableStateOf(1f) }
    var tx by remember { mutableStateOf(0f) }
    var ty by remember { mutableStateOf(0f) }

    fun clampAll(nz: Float, ntx: Float, nty: Float): Triple<Float, Float, Float> {
        val b = bmp ?: return Triple(nz, ntx, nty)
        val nzv = nz.coerceIn(1f, 8f)
        // 1 倍 = 整张图都在框里（fit），不是铺满裁掉
        val s0 = minOf(S / b.width, S / b.height)
        val k = s0 * nzv
        val mx = ((b.width * k - S) / 2f).coerceAtLeast(0f)
        val my = ((b.height * k - S) / 2f).coerceAtLeast(0f)
        return Triple(nzv, ntx.coerceIn(-mx, mx), nty.coerceIn(-my, my))
    }

    Column(Modifier.fillMaxSize().background(BgColor).safeDrawingPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "裁一下",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onCancel) { Text("取消", color = FaintText) }
            TextButton(
                onClick = {
                    val b = bmp ?: return@TextButton
                    val s0 = minOf(S / b.width, S / b.height)
                    val k = s0 * z
                    // 取景框换算回图片坐标；图比方框窄时缩成图里最大的正方形，不拉伸
                    val side = minOf((S / k).roundToInt(), b.width, b.height).coerceAtLeast(1)
                    val cx = b.width / 2f - tx / k
                    val cy = b.height / 2f - ty / k
                    val x0 = (cx - side / 2f).roundToInt().coerceIn(0, b.width - side)
                    val y0 = (cy - side / 2f).roundToInt().coerceIn(0, b.height - side)
                    val cropped = Bitmap.createBitmap(b, x0, y0, side, side)
                    onDone(Bitmap.createScaledBitmap(cropped, 512, 512, true))
                }
            ) { Text("用这张", color = Accent) }
        }

        Box(
            Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(boxDp.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF111A24))
                    .pointerInput(bmp) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val cur = clampAll(z * zoom, tx + pan.x, ty + pan.y)
                            z = cur.first
                            tx = cur.second
                            ty = cur.third
                        }
                    }
            ) {
                val b = bmp
                if (b != null) {
                    Image(
                        bitmap = b.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = z,
                                scaleY = z,
                                translationX = tx,
                                translationY = ty
                            )
                    )
                } else {
                    Text("载入中…", color = FaintText, fontSize = 13.sp)
                }
            }
            Box(
                Modifier
                    .size(boxDp.dp)
                    .border(2.dp, Accent, CircleShape)
            )
        }

        Text(
            "双指缩放，单指拖动，圆圈里的就是头像",
            color = FaintText,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BalRefreshIcon(color: Color, angle: Float) {
    Canvas(Modifier.size(18.dp).graphicsLayer { rotationZ = angle }) {
        val w = size.width
        val sw = w * 0.105f
        val r = w / 2f - sw * 0.9f
        val cx = w / 2f
        val cy = w / 2f
        val start = -50f
        val sweep = 265f
        drawArc(
            color = color,
            startAngle = start,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = sw, cap = StrokeCap.Round)
        )
        val a = Math.toRadians((start + sweep).toDouble())
        val ex = cx + r * cos(a).toFloat()
        val ey = cy + r * sin(a).toFloat()
        // 箭头两条小边，分别从端点往后偏 ±36°
        val bx = sin(a).toFloat()
        val by = -cos(a).toFloat()
        val l = w * 0.14f
        val cr = sw * 0.72f
        val h = Math.toRadians(34.0)
        for (sign in floatArrayOf(1f, -1f)) {
            val c = Math.cos(h * sign).toFloat()
            val sn = Math.sin(h * sign).toFloat()
            val dx = bx * c - by * sn
            val dy = bx * sn + by * c
            drawLine(
                color = color,
                start = Offset(ex, ey),
                end = Offset(ex + dx * l, ey + dy * l),
                strokeWidth = cr,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = FaintText, fontSize = 13.sp)
        Spacer(Modifier.width(16.dp))
        Text(
            value,
            color = TextColor,
            fontSize = 14.sp,
            fontFamily = LocalChatFont.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun SearchPanel(
    db: ChatDb,
    onPick: (Msg) -> Unit,
    onBack: () -> Unit
) {
    var q by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Msg>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }

    LaunchedEffect(q) {
        val term = q.trim()
        if (term.isEmpty()) {
            results = emptyList()
            searched = false
            return@LaunchedEffect
        }
        delay(220)
        results = withContext(Dispatchers.IO) { db.search(term, 100) }
        searched = true
    }

    Column(Modifier.fillMaxSize().background(BgColor).safeDrawingPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = q,
                onValueChange = { q = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("搜聊天记录…", color = FaintText, fontFamily = LocalChatFont.current)
                },
                textStyle = TextStyle(fontSize = 16.sp, fontFamily = LocalChatFont.current),
                visualTransformation = LatinTrans(LocalLatinFam.current),
                shape = RoundedCornerShape(22.dp),
                singleLine = true
            )
            TextButton(onClick = onBack) {
                Text("返回", color = Accent)
            }
        }

        if (q.isBlank()) {
            Text(
                "输个词，本鱼把整本聊天记录翻一遍。",
                color = FaintText,
                fontSize = 13.sp,
                modifier = Modifier.padding(18.dp)
            )
            return@Column
        }
        if (searched && results.isEmpty()) {
            Text(
                "没找到呢。",
                color = FaintText,
                fontSize = 13.sp,
                modifier = Modifier.padding(18.dp)
            )
            return@Column
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(results, key = { it.id }) { m ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (m.role == "user") UserBubble else BotBubble)
                        .clickable { onPick(m) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        (if (m.role == "user") "你" else botName()) +
                            (if (m.ts > 0) " · " + fmtTime(m.ts) else ""),
                        color = FaintText,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        m.text.ifEmpty { "[图片]" },
                        color = TextColor,
                        fontSize = 14.sp,
                        maxLines = 3
                    )
                }
            }
        }
    }
}

@Composable
private fun StarsPanel(
    db: ChatDb,
    onPick: (Msg) -> Unit,
    onBack: () -> Unit
) {
    var items by remember { mutableStateOf<List<Msg>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(tick) {
        items = withContext(Dispatchers.IO) { db.starredList(200) }
        loaded = true
    }

    Column(Modifier.fillMaxSize().background(BgColor).safeDrawingPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "收藏",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onBack) {
                Text("返回", color = Accent)
            }
        }

        if (loaded && items.isEmpty()) {
            Text(
                "还没标注过重点呢。",
                color = FaintText,
                fontSize = 13.sp,
                modifier = Modifier.padding(18.dp)
            )
            return@Column
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(items, key = { it.id }) { m ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (m.role == "user") UserBubble else BotBubble)
                        .clickable { onPick(m) }
                        .padding(start = 12.dp, end = 12.dp, top = 7.dp, bottom = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            (if (m.role == "user") "你" else botName()) +
                                (if (m.ts > 0) " · " + fmtTime(m.ts) else ""),
                            color = FaintText,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "取消",
                            color = Accent,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { db.setStar(m.id, false) }
                                        items = items.filterNot { it.id == m.id }
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    MdText(m.text.ifEmpty { "[图片]" }, TextColor, 14f)
                }
            }
        }
    }
}

private data class StatusRow(
    val id: String,
    val title: String,
    val kind: String,
    val state: String,
    val detail: String = ""
)

private fun truncCheckDetail(s: String, max: Int = 240): String {
    val t = s.trim()
    if (t.length <= max) return t
    return "…" + t.takeLast(max)
}

@Composable
private fun ServerStatusPanel(
    url: String,
    device: String,
    token: String,
    onBack: () -> Unit
) {
    var rows by remember { mutableStateOf<List<StatusRow>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf<Set<String>>(emptySet()) }
    val spin = rememberInfiniteTransition()
    val spinAngle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "checkSpin"
    )

    LaunchedEffect(tick) {
        busy = true
        error = null
        rows = emptyList()
        running = emptySet()
        try {
            // 每次刷新只重新拿列表，不自动执行检查
            val checks = apiChecks(url, device, token)
            rows = checks.map { c -> StatusRow(c.id, c.title, c.kind, "pending") }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            error = checkErrorText(e)
        } finally {
            busy = false
        }
    }

    var round by remember { mutableStateOf(false) }

    val runOne: (StatusRow) -> Unit = { r ->
        if (!round && r.id !in running) {
            running = running + r.id
            rows = rows.map { if (it.id == r.id) it.copy(state = "running", detail = "") else it }
            scope.launch {
                val row = runCheckOne(url, device, token, r)
                rows = rows.map { if (it.id == r.id) row else it }
                running = running - r.id
            }
        }
    }

    val runAll: () -> Unit = {
        if (!round && !busy) {
            round = true
            scope.launch {
                try {
                    val targets = rows
                    for (r in targets) {
                        running = running + r.id
                        rows = rows.map { if (it.id == r.id) it.copy(state = "running", detail = "") else it }
                        val row = runCheckOne(url, device, token, r)
                        rows = rows.map { if (it.id == r.id) row else it }
                        running = running - r.id
                    }
                } finally {
                    running = emptySet()
                    round = false
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(BgColor).safeDrawingPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "服务器状态",
                color = TextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = runAll,
                enabled = !busy && !round && rows.isNotEmpty()
            ) {
                Text("轮检", color = if (busy || round || rows.isEmpty()) FaintText else Accent)
            }
            TextButton(onClick = { if (!busy && !round) tick++ }, enabled = !busy && !round) {
                Text("刷新", color = if (busy || round) FaintText else Accent)
            }
            TextButton(onClick = onBack) {
                Text("返回", color = Accent)
            }
        }

        val err = error
        if (err != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5534B).copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✗", color = Color(0xFFE5534B), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Text(err, color = Color(0xFFE5534B), fontSize = 14.sp)
            }
            return@Column
        }

        if (rows.isEmpty()) {
            if (busy) {
                Row(
                    Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Accent,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("检查中…", color = FaintText, fontSize = 13.sp)
                }
            } else {
                Text(
                    "没有检查项。",
                    color = FaintText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }
            return@Column
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(rows, key = { it.id }) { r ->
                StatusRowView(
                    r,
                    checking = r.id in running,
                    canRefresh = !round && !busy,
                    angle = spinAngle,
                    onRefresh = { runOne(r) }
                )
            }
        }
    }
}

private suspend fun runCheckOne(
    url: String,
    device: String,
    token: String,
    r: StatusRow
): StatusRow = if (r.kind == "client") {
    try {
        apiChecks(url, device, token)
        StatusRow(r.id, r.title, r.kind, "ok")
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        StatusRow(r.id, r.title, r.kind, "fail", checkErrorText(e))
    }
} else {
    try {
        val j = apiCheckRun(url, device, token, r.id)
        val ok = j.optBoolean("success", false)
        val err = j.optString("error")
        val out = j.optString("output")
        if (ok) StatusRow(r.id, r.title, r.kind, "ok", truncCheckDetail(out))
        else StatusRow(
            r.id, r.title, r.kind, "fail",
            truncCheckDetail(err.ifBlank { out }).ifEmpty { "失败" }
        )
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        StatusRow(r.id, r.title, r.kind, "fail", checkErrorText(e))
    }
}

@Composable
private fun StatusRowView(
    r: StatusRow,
    checking: Boolean,
    canRefresh: Boolean,
    angle: Float,
    onRefresh: () -> Unit
) {
    val okColor = Color(0xFF3FB950)
    val failColor = Color(0xFFE5534B)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BotBubble)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    when (r.state) {
                        "ok" -> okColor.copy(alpha = 0.18f)
                        "fail" -> failColor.copy(alpha = 0.18f)
                        else -> Color(0xFF2A3644)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when (r.state) {
                "ok" -> Text("✓", color = okColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                "fail" -> Text("✗", color = failColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                "running" -> CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = Accent,
                    strokeWidth = 2.dp
                )
                else -> Canvas(Modifier.size(14.dp)) {
                    val rad = 1.5.dp.toPx()
                    val gap = 4.dp.toPx()
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(FaintText, rad, Offset(cx - gap, cy))
                    drawCircle(FaintText, rad, Offset(cx, cy))
                    drawCircle(FaintText, rad, Offset(cx + gap, cy))
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(r.title, color = TextColor, fontSize = 14.sp, lineHeight = 18.sp)
            val okDetail = r.state == "ok" && r.detail.isNotEmpty()
            val statusText = when (r.state) {
                "ok" -> if (okDetail) r.detail else "成功"
                "fail" -> "失败"
                "running" -> "检查中…"
                else -> "等待检查"
            }
            val statusColor = when (r.state) {
                "ok" -> if (okDetail) Accent else okColor
                "fail" -> failColor
                else -> FaintText
            }
            Text(
                statusText,
                color = statusColor,
                fontSize = if (okDetail) 13.sp else 11.sp,
                lineHeight = if (okDetail) 17.sp else 14.sp
            )
            if (r.detail.isNotEmpty() && r.state != "ok") {
                Spacer(Modifier.height(2.dp))
                Text(r.detail, color = FaintText, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(enabled = !checking && canRefresh) { onRefresh() },
            contentAlignment = Alignment.Center
        ) {
            BalRefreshIcon(
                color = when {
                    checking -> Accent
                    !canRefresh -> FaintText
                    else -> Accent.copy(alpha = 0.75f)
                },
                angle = if (checking) angle else 0f
            )
        }
    }
}

// 手指拖到气泡外面也能选：按最近的光标位置算
private fun nearestOffset(l: TextLayoutResult, pos: Offset): Int {
    val w = l.size.width.toFloat().coerceAtLeast(1f)
    val h = l.size.height.toFloat().coerceAtLeast(1f)
    val x = pos.x.coerceIn(0f, w)
    val y = pos.y.coerceIn(0f, h - 1f)
    val line = l.getLineForVerticalPosition(y)
    if (l.lineCount > 1) {
        if (pos.x < l.getLineLeft(line) - 4f && line > 0) {
            return l.getLineEnd(line - 1, visibleEnd = false)
        }
        if (pos.x > l.getLineRight(line) + 4f && line < l.lineCount - 1) {
            return l.getLineStart(line + 1)
        }
    }
    return l.getOffsetForPosition(Offset(x, y))
}

@Composable
private fun SelectableText(
    text: String,
    color: Color,
    fontSize: Float,
    onExit: () -> Unit
) {
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    var selStart by remember(text) { mutableStateOf(0) }
    var selEnd by remember(text) { mutableStateOf(text.length) }
    val clipboard = LocalClipboardManager.current
    val lo = minOf(selStart, selEnd).coerceIn(0, text.length)
    val hi = maxOf(selStart, selEnd).coerceIn(0, text.length)

    Box(Modifier.fillMaxWidth()) {
            Text(
                text = applyLatin(AnnotatedString(text), LocalLatinFam.current),
                color = color,
                fontSize = fontSize.sp,
                lineHeight = (fontSize * 1.45f).sp,
                fontFamily = LocalChatFont.current,
                onTextLayout = { layout = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(text) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val l = layout ?: return@awaitEachGesture
                            val off = l.getOffsetForPosition(down.position)
                            val curLo = minOf(selStart, selEnd)
                            val curHi = maxOf(selStart, selEnd)
                            val which = if (kotlin.math.abs(off - curLo) <= kotlin.math.abs(off - curHi)) 1 else 2
                            var moved = false
                            while (true) {
                                val ev = awaitPointerEvent()
                                val ch = ev.changes.firstOrNull { it.id == down.id }
                                if (ch == null) break
                                if (!ch.pressed) {
                                    ch.consume()
                                    break
                                }
                                val dx = ch.position.x - down.position.x
                                val dy = ch.position.y - down.position.y
                                if (!moved && dx * dx + dy * dy > viewConfiguration.touchSlop * viewConfiguration.touchSlop) {
                                    moved = true
                                }
                                if (moved) {
                                    val noff = nearestOffset(l, ch.position)
                                    if (which == 1) selStart = noff else selEnd = noff
                                    ch.consume()
                                }
                            }
                        }
                    }
                    .drawBehind {
                        val l = layout ?: return@drawBehind
                        if (hi > lo) {
                            drawPath(l.getPathForRange(lo, hi), Accent.copy(alpha = 0.32f))
                        }
                        val r1 = l.getCursorRect(lo)
                        val r2 = l.getCursorRect(hi)
                        drawLine(Accent, Offset(r1.left, r1.top), Offset(r1.left, r1.bottom), strokeWidth = 2.dp.toPx())
                        drawLine(Accent, Offset(r2.right, r2.top), Offset(r2.right, r2.bottom), strokeWidth = 2.dp.toPx())
                        drawCircle(Accent, radius = 6.dp.toPx(), center = Offset(r1.left, r1.bottom + 4.dp.toPx()))
                        drawCircle(Accent, radius = 6.dp.toPx(), center = Offset(r2.right, r2.bottom + 4.dp.toPx()))
                    }
            )
        val l = layout
        if (l != null && hi > lo) {
            val provider = remember(l, hi, lo) {
                object : PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: IntRect,
                        windowSize: IntSize,
                        layoutDirection: LayoutDirection,
                        popupContentSize: IntSize
                    ): IntOffset {
                        // 跟着选区末尾那一行走，浮在它上面
                        val r = l.getCursorRect(hi)
                        val x = anchorBounds.left + r.center.x.toInt() - popupContentSize.width / 2
                        val y = anchorBounds.top + r.top.toInt() - popupContentSize.height - 6
                        return IntOffset(
                            x.coerceIn(8, (windowSize.width - popupContentSize.width - 8).coerceAtLeast(8)),
                            y.coerceAtLeast(8)
                        )
                    }
                }
            }
            Popup(provider, properties = PopupProperties(focusable = false)) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF26333F))
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                ) {
                    SelBtn("复制") {
                        if (hi > lo) clipboard.setText(AnnotatedString(text.substring(lo, hi)))
                        onExit()
                    }
                    SelBtn("全选") {
                        selStart = 0
                        selEnd = text.length
                    }
                }
            }
        }
    }
}

@Composable
private fun SelBtn(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        color = Accent,
        fontSize = 13.sp,
        modifier = Modifier
            .padding(start = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

// ---------------- Markdown ----------------

private data class MdBlock(
    val kind: Int,
    val text: String = "",
    val lines: List<String> = emptyList(),
    val level: Int = 0,
    val marker: String = ""
)

private fun isTableSep(line: String): Boolean =
    Regex("^\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)*\\|?$").matches(line.trim())

private fun splitRow(line: String): List<String> {
    var t = line.trim()
    if (t.startsWith("|")) t = t.substring(1)
    if (t.endsWith("|")) t = t.dropLast(1)
    return t.split("|").map { it.trim() }
}

private fun parseMd(src: String): List<MdBlock> {
    val out = ArrayList<MdBlock>()
    val lines = src.replace("\r\n", "\n").replace('\r', '\n').split("\n")
    val para = StringBuilder()
    fun flushPara() {
        if (para.isNotEmpty()) {
            out.add(MdBlock(0, text = para.toString().trim('\n')))
            para.setLength(0)
        }
    }
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val t = line.trim()
        if (t.startsWith("```")) {
            flushPara()
            val lang = t.removePrefix("```").trim()
            val buf = StringBuilder()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                buf.append(lines[i]).append("\n")
                i++
            }
            i++
            out.add(MdBlock(1, text = buf.toString().trimEnd('\n'), marker = lang))
            continue
        }
        if (t.startsWith("$$")) {
            flushPara()
            val after = t.removePrefix("$$")
            val e0 = after.indexOf("$$")
            if (e0 >= 0) {
                out.add(MdBlock(7, text = after.substring(0, e0)))
                i++
            } else {
                val buf = StringBuilder()
                if (after.trim().isNotEmpty()) buf.append(after).append("\n")
                i++
                while (i < lines.size) {
                    val e = lines[i].indexOf("$$")
                    if (e >= 0) {
                        buf.append(lines[i].substring(0, e))
                        i++
                        break
                    }
                    buf.append(lines[i]).append("\n")
                    i++
                }
                out.add(MdBlock(7, text = buf.toString().trim('\n')))
            }
            continue
        }
        if (t.startsWith("|") && i + 1 < lines.size && isTableSep(lines[i + 1])) {
            flushPara()
            val rows = ArrayList<String>()
            rows.add(line)
            i += 2
            while (i < lines.size && lines[i].trim().startsWith("|")) {
                rows.add(lines[i])
                i++
            }
            out.add(MdBlock(2, lines = rows))
            continue
        }
        val hm = Regex("^(#{1,6})\\s+(.*)$").find(t)
        if (hm != null) {
            flushPara()
            out.add(MdBlock(3, text = hm.groupValues[2], level = hm.groupValues[1].length))
            i++
            continue
        }
        if (t.startsWith(">")) {
            flushPara()
            val buf = StringBuilder()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                buf.append(lines[i].trim().removePrefix(">").trim()).append("\n")
                i++
            }
            out.add(MdBlock(5, text = buf.toString().trim('\n')))
            continue
        }
        val lm = Regex("^(\\s*)([-*+]|\\d+\\.)\\s+(.*)$").find(line)
        if (lm != null) {
            flushPara()
            val mk = lm.groupValues[2]
            out.add(
                MdBlock(
                    4,
                    text = lm.groupValues[3],
                    marker = if (mk.endsWith(".")) mk else "•",
                    level = lm.groupValues[1].length / 2
                )
            )
            i++
            continue
        }
        if (Regex("^(-{3,}|\\*{3,}|_{3,})$").matches(t)) {
            flushPara()
            out.add(MdBlock(6))
            i++
            continue
        }
        if (t.isEmpty()) {
            flushPara()
            i++
            continue
        }
        if (para.isNotEmpty()) para.append("\n")
        para.append(line)
        i++
    }
    flushPara()
    return out
}

// 行内：**粗** ~~删~~ `码` *斜* [字](url)
private fun appendMd(b: AnnotatedString.Builder, src: String, size: Float = 14f, ff: FontFamily? = null) {
    var i = 0
    val n = src.length
    while (i < n) {
        if (src.startsWith("**", i) || src.startsWith("__", i)) {
            val mark = src.substring(i, i + 2)
            val end = src.indexOf(mark, i + 2)
            if (end > i + 1) {
                b.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                appendMd(b, src.substring(i + 2, end), size, ff)
                b.pop()
                i = end + 2
                continue
            }
        }
        if (src.startsWith("~~", i)) {
            val end = src.indexOf("~~", i + 2)
            if (end > i + 1) {
                b.pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                appendMd(b, src.substring(i + 2, end), size, ff)
                b.pop()
                i = end + 2
                continue
            }
        }
        val ch = src[i]
        if (ch == '$' && !src.startsWith("$$", i)) {
            val end = src.indexOf('$', i + 1)
            if (end > i + 1) {
                b.pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = Color(0xFFDCE8F5), fontFamily = ff))
                b.append(texToText(src.substring(i + 1, end), size))
                b.pop()
                i = end + 1
                continue
            }
        }
        if (ch == '`') {
            val end = src.indexOf('`', i + 1)
            if (end > i) {
                b.pushStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = Color(0xFF10161D),
                        color = Color(0xFFBFD4EA)
                    )
                )
                b.append(src.substring(i + 1, end))
                b.pop()
                i = end + 1
                continue
            }
        }
        if (ch == '*' && i + 1 < n && src[i + 1] != ' ' && src[i + 1] != '*') {
            val end = src.indexOf('*', i + 1)
            if (end > i + 1) {
                b.pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                appendMd(b, src.substring(i + 1, end), size, ff)
                b.pop()
                i = end + 1
                continue
            }
        }
        if (ch == '[') {
            val close = src.indexOf(']', i + 1)
            if (close > i && close + 1 < n && src[close + 1] == '(') {
                val rp = src.indexOf(')', close + 2)
                if (rp > close) {
                    val label = src.substring(i + 1, close)
                    val url = src.substring(close + 2, rp).trim()
                    if (url.startsWith("http://") || url.startsWith("https://")) {
                        b.withLink(linkOf(url)) { append(label) }
                    } else {
                        b.pushStyle(SpanStyle(color = Accent))
                        b.append(label)
                        b.pop()
                    }
                    i = rp + 1
                    continue
                }
            }
        }
        // 正文里裸着的网址也做成链接，点了用系统浏览器打开
        if (ch == 'h' && (src.startsWith("http://", i) || src.startsWith("https://", i))) {
            var j = i
            while (j < n) {
                val c = src[j]
                if (c.isWhitespace() || c == ')' || c == ']' || c == '>' || c == '"' || c == '<') break
                if (c in "，。；：！？、）】》」』“”‘’") break
                j++
            }
            val rawUrl = src.substring(i, j).trimEnd('.', ',', ';', ':', '!', '?')
            if (rawUrl.length > 9) {
                b.withLink(linkOf(rawUrl)) { append(rawUrl) }
                i += rawUrl.length
                continue
            }
        }
        b.append(ch)
        i++
    }
}

// 链接样式统一：主题色加下划线；点了交给系统，有默认浏览器就直接开，没有就弹选择框
private fun linkOf(url: String): LinkAnnotation.Url = LinkAnnotation.Url(
    url = url,
    styles = TextLinkStyles(
        style = SpanStyle(color = Accent, textDecoration = TextDecoration.Underline)
    )
)

private fun mdLine(src: String, size: Float = 14f, ff: FontFamily? = null): AnnotatedString = buildAnnotatedString { appendMd(this, src, size, ff) }

// 正文里的拉丁字母/数字段单独换成英文字体（代码样式里不动）
private fun applyLatin(a: AnnotatedString, latin: FontFamily?): AnnotatedString {
    if (latin == null || a.isEmpty()) return a
    fun isW(c: Char) = (c in 'a'..'z') || (c in 'A'..'Z') || (c in '0'..'9')
    val mono = a.spanStyles.filter { it.item.fontFamily == FontFamily.Monospace }
    return buildAnnotatedString {
        append(a)
        var i = 0
        val n = a.length
        while (i < n) {
            if (isW(a[i])) {
                var j = i
                while (j < n && isW(a[j])) j++
                if (mono.none { it.start <= i && it.end >= j }) {
                    addStyle(SpanStyle(fontFamily = latin), i, j)
                }
                i = j
            } else {
                i++
            }
        }
    }
}

// 掩码固定显示 8 个点，不随真实内容变长
private class FixedMaskTrans(private val dots: Int = 8) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val len = text.length
        if (len == 0) return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        val masked = AnnotatedString("•".repeat(dots))
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                (offset.coerceIn(0, len) * dots) / len
            override fun transformedToOriginal(offset: Int): Int =
                (offset.coerceIn(0, dots) * len) / dots
        }
        return TransformedText(masked, mapping)
    }
}

// 输入框里也让字母数字跟着英文字体走
private class LatinTrans(private val latin: FontFamily?) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (latin == null) return TransformedText(text, OffsetMapping.Identity)
        return TransformedText(applyLatin(text, latin), OffsetMapping.Identity)
    }
}

@Composable
private fun MdTable(lines: List<String>, color: Color, fontSize: Float) {
    val rows = remember(lines) { lines.map { splitRow(it) } }
    val cols = remember(rows) { rows.maxOfOrNull { it.size } ?: 0 }
    val hs = rememberScrollState()
    val cellW = 96.dp
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF161E27))
            .horizontalScroll(hs)
    ) {
        rows.forEachIndexed { ri, row ->
            Row(Modifier.width(cellW * cols.toFloat())) {
                for (ci in 0 until cols) {
                    val head = ri == 0
                    Text(
                        text = applyLatin(mdLine(row.getOrElse(ci) { "" }, fontSize, null), LocalLatinFam.current),
                        color = if (head) TextColor else color,
                        fontWeight = if (head) FontWeight.Bold else FontWeight.Normal,
                        fontSize = (fontSize - 1f).coerceAtLeast(6f).sp,
                        lineHeight = ((fontSize - 1f).coerceAtLeast(6f) * 1.35f).sp,
                        modifier = Modifier.width(cellW).padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }
            }
            Box(Modifier.width(cellW * cols.toFloat()).height(1.dp).background(Color(0xFF2E3A48)))
        }
    }
}

@Composable
private fun MdText(text: String, color: Color, fontSize: Float) {
    val blocks = remember(text) { parseMd(text) }
    val ff = LocalChatFont.current
    val lf = LocalLatinFam.current
    // 中文当底，字母数字由 applyLatin 用英文字体盖上去，英文字体优先
    val mf = ff
    fun ln(src: String, sz: Float): AnnotatedString = applyLatin(mdLine(src, sz, mf), lf)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        blocks.forEach { blk ->
            when (blk.kind) {
                1 -> {
                    val hs = rememberScrollState()
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF10161D))
                            .horizontalScroll(hs)
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = blk.text,
                            color = Color(0xFFCBD5E1),
                            fontSize = (fontSize - 1.5f).coerceAtLeast(6f).sp,
                            lineHeight = ((fontSize - 1.5f).coerceAtLeast(6f) * 1.4f).sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                2 -> MdTable(blk.lines, color, fontSize)
                3 -> {
                    val fs = fontSize + when (blk.level) {
                        1 -> 5f
                        2 -> 4f
                        3 -> 3f
                        else -> 2f
                    }
                    Text(
                        text = ln(blk.text, fs),
                        color = TextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = fs.sp,
                        lineHeight = (fs * 1.35f).sp,
                        fontFamily = ff
                    )
                }
                4 -> {
                    Row(Modifier.fillMaxWidth().padding(start = (blk.level * 12).dp)) {
                        Text(
                            text = blk.marker,
                            color = FaintText,
                            fontSize = fontSize.sp,
                            modifier = Modifier.width(18.dp)
                        )
                        Text(
                            text = ln(blk.text, fontSize),
                            color = color,
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.45f).sp,
                            fontFamily = ff,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                5 -> {
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Box(Modifier.width(3.dp).fillMaxHeight().background(Accent, RoundedCornerShape(2.dp)))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = ln(blk.text, fontSize),
                            color = FaintText,
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.45f).sp,
                            fontFamily = ff,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                7 -> BlockMath(blk.text, TextColor, fontSize + 2f)
                6 -> Box(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp).height(1.dp)
                        .background(Color(0xFF2E3A48))
                )
                else -> Text(
                    text = ln(blk.text, fontSize),
                    color = color,
                    fontSize = fontSize.sp,
                    lineHeight = (fontSize * 1.45f).sp,
                    fontFamily = ff
                )
            }
        }
    }
}

// ---------------- 公式（简易 LaTeX 子集） ----------------

private val TEX_SYM = mapOf(
    "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ", "epsilon" to "ε",
    "varepsilon" to "ε", "zeta" to "ζ", "eta" to "η", "theta" to "θ", "vartheta" to "ϑ",
    "iota" to "ι", "kappa" to "κ", "lambda" to "λ", "mu" to "μ", "nu" to "ν", "xi" to "ξ",
    "omicron" to "ο", "pi" to "π", "rho" to "ρ", "sigma" to "σ", "tau" to "τ",
    "upsilon" to "υ", "phi" to "φ", "varphi" to "φ", "chi" to "χ", "psi" to "ψ", "omega" to "ω",
    "Gamma" to "Γ", "Delta" to "Δ", "Theta" to "Θ", "Lambda" to "Λ", "Xi" to "Ξ", "Pi" to "Π",
    "Sigma" to "Σ", "Phi" to "Φ", "Psi" to "Ψ", "Omega" to "Ω",
    "times" to "×", "div" to "÷", "cdot" to "·", "pm" to "±", "mp" to "∓", "ast" to "∗",
    "le" to "≤", "leq" to "≤", "ge" to "≥", "geq" to "≥", "ne" to "≠", "neq" to "≠",
    "approx" to "≈", "equiv" to "≡", "sim" to "∼", "propto" to "∝", "infty" to "∞",
    "sum" to "∑", "prod" to "∏", "int" to "∫", "oint" to "∮", "partial" to "∂", "nabla" to "∇",
    "to" to "→", "rightarrow" to "→", "leftarrow" to "←", "Rightarrow" to "⇒", "Leftarrow" to "⇐",
    "leftrightarrow" to "↔", "implies" to "⟹", "iff" to "⟺",
    "in" to "∈", "notin" to "∉", "subset" to "⊂", "subseteq" to "⊆", "supset" to "⊃",
    "cup" to "∪", "cap" to "∩", "forall" to "∀", "exists" to "∃", "emptyset" to "∅", "varnothing" to "∅",
    "dots" to "…", "ldots" to "…", "cdots" to "⋯", "vdots" to "⋮", "ddots" to "⋱",
    "angle" to "∠", "perp" to "⊥", "parallel" to "∥", "circ" to "∘", "degree" to "°",
    "langle" to "⟨", "rangle" to "⟩", "lfloor" to "⌊", "rfloor" to "⌋", "lceil" to "⌈", "rceil" to "⌉",
    "mid" to "|", "vert" to "|", "lvert" to "|", "rvert" to "|", "Vert" to "‖", "lVert" to "‖", "rVert" to "‖",
    "colon" to ":", "cong" to "≅", "simeq" to "≃", "oplus" to "⊕", "ominus" to "⊖", "otimes" to "⊗",
    "star" to "⋆", "dagger" to "†", "ddagger" to "‡", "hbar" to "ℏ", "ell" to "ℓ", "Re" to "ℜ", "Im" to "ℑ",
    "aleph" to "ℵ", "triangle" to "△", "square" to "□", "blacksquare" to "■", "checkmark" to "✓",
    "bigcup" to "⋃", "bigcap" to "⋂", "bigoplus" to "⨁", "bigotimes" to "⨂",
    "therefore" to "∴", "because" to "∵", "qed" to "∎", "Box" to "□",
    "nless" to "≮", "ngtr" to "≯", "leqslant" to "⩽", "geqslant" to "⩾", "subsetneq" to "⊊",
    "supseteq" to "⊇", "nsubseteq" to "⊈", "nparallel" to "∦", "nmid" to "∤", "models" to "⊨"
)

private val TEX_BB = mapOf(
    'R' to 'ℝ', 'N' to 'ℕ', 'Z' to 'ℤ', 'Q' to 'ℚ', 'C' to 'ℂ', 'P' to 'ℙ', 'H' to 'ℍ'
)

private val TEX_SUP = mapOf(
    '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴', '5' to '⁵', '6' to '⁶',
    '7' to '⁷', '8' to '⁸', '9' to '⁹', '+' to '⁺', '-' to '⁻', '=' to '⁼', '(' to '⁽',
    ')' to '⁾', 'n' to 'ⁿ', 'i' to 'ⁱ', 'a' to 'ᵃ', 'b' to 'ᵇ', 'c' to 'ᶜ', 'd' to 'ᵈ',
    'e' to 'ᵉ', 'k' to 'ᵏ', 'm' to 'ᵐ', 'o' to 'ᵒ', 'p' to 'ᵖ', 't' to 'ᵗ', 'x' to 'ˣ', 'y' to 'ʸ'
)

private val TEX_SUB = mapOf(
    '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄', '5' to '₅', '6' to '₆',
    '7' to '₇', '8' to '₈', '9' to '₉', '+' to '₊', '-' to '₋', '=' to '₌', '(' to '₍', ')' to '₎',
    'a' to 'ₐ', 'e' to 'ₑ', 'h' to 'ₕ', 'i' to 'ᵢ', 'j' to 'ⱼ', 'k' to 'ₖ', 'l' to 'ₗ',
    'm' to 'ₘ', 'n' to 'ₙ', 'o' to 'ₒ', 'p' to 'ₚ', 'r' to 'ᵣ', 's' to 'ₛ', 't' to 'ₜ',
    'u' to 'ᵤ', 'v' to 'ᵥ', 'x' to 'ₓ'
)

// 能整体换成 Unicode 上下标就换，换不了返回 null（调用处退到基线偏移）
private fun supMapped(t: String): String? {
    if (t.isEmpty()) return null
    val sb = StringBuilder()
    for (c in t) sb.append(TEX_SUP[c] ?: return null)
    return sb.toString()
}

private fun subMapped(t: String): String? {
    if (t.isEmpty()) return null
    val sb = StringBuilder()
    for (c in t) sb.append(TEX_SUB[c] ?: return null)
    return sb.toString()
}

// 压掉多余空白并去掉首尾空格，保留 span 位置
private fun collapseSpaces(src: AnnotatedString): AnnotatedString {
    val raw = src.text
    val sb = StringBuilder()
    val map = IntArray(raw.length + 1)
    var prevSpace = true
    for (idx in raw.indices) {
        map[idx] = sb.length
        val ch = raw[idx]
        if (ch == ' ' || ch == '\t' || ch == '\n') {
            if (!prevSpace) {
                sb.append(' ')
                prevSpace = true
            }
        } else {
            sb.append(ch)
            prevSpace = false
        }
    }
    map[raw.length] = sb.length
    if (sb.isNotEmpty() && sb[sb.length - 1] == ' ') sb.setLength(sb.length - 1)
    val out = AnnotatedString.Builder()
    out.append(sb.toString())
    val n = sb.length
    for (span in src.spanStyles) {
        val st = map[span.start].coerceIn(0, n)
        val en = map[span.end].coerceIn(0, n)
        if (st < en) out.addStyle(span.item, st, en)
    }
    return out.toAnnotatedString()
}

private fun texReadGroup(s: String, start: Int): Pair<String, Int> {
    var depth = 1
    var i = start
    val sb = StringBuilder()
    while (i < s.length) {
        val c = s[i]
        if (c == '{') depth++
        if (c == '}') {
            depth--
            if (depth == 0) return sb.toString() to (i + 1)
        }
        sb.append(c)
        i++
    }
    return sb.toString() to i
}

private fun texArg(s: String, from: Int): Pair<String, Int> {
    var p = from
    while (p < s.length && s[p] == ' ') p++
    if (p >= s.length) return "" to p
    if (s[p] == '{') return texReadGroup(s, p + 1)
    if (s[p] == '\\') {
        var q = p + 1
        while (q < s.length && s[q].isLetter()) q++
        if (q == p + 1) q = p + 2
        return s.substring(p, q.coerceAtMost(s.length)) to q.coerceAtMost(s.length)
    }
    return s.substring(p, p + 1) to (p + 1)
}

// ---------------- 块级公式竖直排版（分式 / 根号） ----------------
private sealed class MNode {
    class Row(val items: List<MNode>) : MNode()
    class Leaf(val tex: String) : MNode()
    class Frac(val num: List<MNode>, val den: List<MNode>) : MNode()
    class Sqrt(val inner: List<MNode>) : MNode()
}

private class MParser(val s: String) {
    var i = 0

    fun parseList(untilBrace: Boolean): List<MNode> {
        val out = ArrayList<MNode>()
        val buf = StringBuilder()
        fun flush() {
            if (buf.isNotEmpty()) {
                out.add(MNode.Leaf(buf.toString()))
                buf.setLength(0)
            }
        }
        while (i < s.length) {
            val c = s[i]
            if (c == '}' && untilBrace) {
                i++
                break
            }
            if (c == '\\') {
                var j = i + 1
                if (j < s.length && s[j].isLetter()) {
                    while (j < s.length && s[j].isLetter()) j++
                    val name = s.substring(i + 1, j)
                    if (name == "frac" || name == "dfrac" || name == "tfrac") {
                        flush()
                        i = j
                        val num = parseArg()
                        val den = parseArg()
                        out.add(MNode.Frac(num, den))
                        continue
                    }
                    if (name == "sqrt") {
                        flush()
                        i = j
                        if (i < s.length && s[i] == '[') {
                            val e = s.indexOf(']', i)
                            if (e > 0) i = e + 1
                        }
                        out.add(MNode.Sqrt(parseArg()))
                        continue
                    }
                }
                buf.append(c)
                i++
                continue
            }
            if (c == '{') {
                // 普通花括号（上下标、\mathrm 之类）原样交给 texToText
                buf.append(c)
                i++
                var depth = 1
                while (i < s.length && depth > 0) {
                    val ch = s[i]
                    if (ch == '{') depth++ else if (ch == '}') depth--
                    buf.append(ch)
                    i++
                }
                continue
            }
            buf.append(c)
            i++
        }
        flush()
        return out
    }

    private fun parseArg(): List<MNode> {
        while (i < s.length && s[i] == ' ') i++
        if (i >= s.length) return emptyList()
        if (s[i] == '{') {
            i++
            return parseList(true)
        }
        val c = s[i]
        i++
        return listOf(MNode.Leaf(c.toString()))
    }
}

private class MBox(
    val w: Float,
    val asc: Float,
    val desc: Float,
    val paint: (DrawScope, Float, Float) -> Unit
)

private fun mathLeaf(tex: String, measurer: TextMeasurer, fs: Float, color: Color, ff: FontFamily?): MBox {
    val r = measurer.measure(
        text = texToText(tex, fs),
        style = TextStyle(color = color, fontSize = fs.sp, fontFamily = ff),
        maxLines = 1,
        softWrap = false
    )
    val base = r.firstBaseline
    return MBox(
        r.size.width.toFloat(),
        base,
        (r.size.height - base).coerceAtLeast(0f)
    ) { scope, x, y -> scope.drawText(r, topLeft = Offset(x, y - base)) }
}

private fun mathLayout(
    nodes: List<MNode>,
    measurer: TextMeasurer,
    fs: Float,
    color: Color,
    pxPerSp: Float,
    ff: FontFamily?
): MBox {
    if (nodes.isEmpty()) return MBox(0f, 0f, 0f) { _, _, _ -> }
    if (nodes.size == 1) return mathLayoutNode(nodes[0], measurer, fs, color, pxPerSp, ff)
    var x = 0f
    var asc = 0f
    var desc = 0f
    val parts = ArrayList<Pair<MBox, Float>>()
    nodes.forEach { n ->
        val b = mathLayoutNode(n, measurer, fs, color, pxPerSp, ff)
        parts.add(b to x)
        x += b.w
        asc = maxOf(asc, b.asc)
        desc = maxOf(desc, b.desc)
    }
    return MBox(x, asc, desc) { scope, ox, by ->
        parts.forEach { (b, at) -> b.paint(scope, ox + at, by) }
    }
}

private fun mathLayoutNode(
    n: MNode,
    measurer: TextMeasurer,
    fs: Float,
    color: Color,
    pxPerSp: Float,
    ff: FontFamily?
): MBox = when (n) {
    is MNode.Row -> mathLayout(n.items, measurer, fs, color, pxPerSp, ff)
    is MNode.Leaf -> mathLeaf(n.tex, measurer, fs, color, ff)
    is MNode.Frac -> {
        val nfs = fs * 0.88f
        val num = mathLayout(n.num, measurer, nfs, color, pxPerSp, ff)
        val den = mathLayout(n.den, measurer, nfs, color, pxPerSp, ff)
        val gap = fs * pxPerSp * 0.24f
        val pad = fs * pxPerSp * 0.28f
        val w = maxOf(num.w, den.w) + pad * 2f
        val asc = gap + num.asc + num.desc
        val desc = gap + den.asc + den.desc
        MBox(w, asc, desc) { scope, ox, by ->
            val thick = (fs * pxPerSp * 0.06f).coerceAtLeast(1.4f)
            scope.drawLine(color, Offset(ox + pad * 0.4f, by), Offset(ox + w - pad * 0.4f, by), thick)
            num.paint(scope, ox + (w - num.w) / 2f, by - gap - num.desc)
            den.paint(scope, ox + (w - den.w) / 2f, by + gap + den.asc)
        }
    }
    is MNode.Sqrt -> {
        val inner = mathLayout(n.inner, measurer, fs, color, pxPerSp, ff)
        val root = measurer.measure(
            text = "√",
            style = TextStyle(color = color, fontSize = (fs * 1.1f).sp),
            maxLines = 1,
            softWrap = false
        )
        val rw = root.size.width * 0.82f
        val over = fs * pxPerSp * 0.14f
        val lineTop = inner.asc + over
        val asc = maxOf(root.firstBaseline, lineTop + 1.5f)
        val desc = maxOf((root.size.height - root.firstBaseline).toFloat(), inner.desc)
        MBox(rw + inner.w + fs * pxPerSp * 0.1f, asc, desc) { scope, ox, by ->
            val base = root.firstBaseline
            scope.drawText(root, topLeft = Offset(ox, by - base))
            inner.paint(scope, ox + rw, by)
            scope.drawLine(
                color,
                Offset(ox + rw, by - lineTop),
                Offset(ox + rw + inner.w + fs * pxPerSp * 0.1f, by - lineTop),
                (fs * pxPerSp * 0.055f).coerceAtLeast(1.2f)
            )
        }
    }
}

@Composable
private fun BlockMath(tex: String, color: Color, fontSize: Float) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val pxPerSp = with(density) { 1.sp.toPx() }
    val ff = LocalLatinFam.current ?: LocalChatFont.current
    val box = remember(tex, fontSize, color, ff) {
        val nodes = MParser(tex).parseList(false)
        mathLayout(nodes, measurer, fontSize, color, pxPerSp, ff)
    }
    val vpad = fontSize * pxPerSp * 0.4f
    val hPx = box.asc + box.desc + vpad * 2f
    val wPx = (box.w + 2f).coerceAtLeast(1f)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.horizontalScroll(rememberScrollState())) {
            Canvas(Modifier.width(with(density) { wPx.toDp() }).height(with(density) { hPx.toDp() })) {
                box.paint(this, 1f, vpad + box.asc)
            }
        }
    }
}

private fun texToText(src: String, baseSize: Float = 14f): AnnotatedString {
    val s = src.replace("\r", " ").replace("\n", " ")
    val sb = AnnotatedString.Builder()
    var i = 0
    while (i < s.length) {
        val c = s[i]
        if (c == '\\') {
            var j = i + 1
            if (j >= s.length) { i++; continue }
            if (!s[j].isLetter()) {
                when (s[j]) {
                    ',', ';', ':', ' ', '\\' -> sb.append(" ")
                    '!', '(' , ')', '[', ']' -> Unit
                    else -> sb.append(s[j].toString())
                }
                i = j + 1
                continue
            }
            while (j < s.length && s[j].isLetter()) j++
            val name = s.substring(i + 1, j)
            when (name) {
                "frac", "dfrac", "tfrac" -> {
                    val (num, p1) = texArg(s, j)
                    val (den, p2) = texArg(s, p1)
                    sb.append("(")
                    sb.append(texToText(num))
                    sb.append(")/(")
                    sb.append(texToText(den))
                    sb.append(")")
                    i = p2
                    continue
                }
                "sqrt" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append("√")
                    sb.append("(")
                    sb.append(texToText(arg))
                    sb.append(")")
                    i = p1
                    continue
                }
                "vec", "overrightarrow" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    sb.append("\u20D7")
                    i = p1
                    continue
                }
                "hat", "widehat" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    sb.append("\u0302")
                    i = p1
                    continue
                }
                "bar", "overline" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    sb.append("\u0304")
                    i = p1
                    continue
                }
                "tilde", "widetilde" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    sb.append("\u0303")
                    i = p1
                    continue
                }
                "dot" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    sb.append("\u0307")
                    i = p1
                    continue
                }
                "ddot" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    sb.append("\u0308")
                    i = p1
                    continue
                }
                "underline" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(texToText(arg))
                    i = p1
                    continue
                }
                "binom", "dbinom", "tbinom" -> {
                    val (a1, p1) = texArg(s, j)
                    val (a2, p2) = texArg(s, p1)
                    sb.append("C(")
                    sb.append(texToText(a1))
                    sb.append(", ")
                    sb.append(texToText(a2))
                    sb.append(")")
                    i = p2
                    continue
                }
                "mathbb" -> {
                    val (arg, p1) = texArg(s, j)
                    // 𝔼 在 BMP 之外，Char 装不下，先按字符串换掉
                    val bb = arg.replace("E", "\uD835\uDD3C")
                    for (cc in bb) sb.append((TEX_BB[cc] ?: cc).toString())
                    i = p1
                    continue
                }
                "begin" -> {
                    val (envRaw, p1) = texArg(s, j)
                    val env = envRaw.trim()
                    val endIdx = s.indexOf("\\end", p1)
                    if (endIdx < 0) {
                        sb.append(texToText(s.substring(p1)))
                        i = s.length
                    } else {
                        val close = s.indexOf('}', endIdx)
                        sb.append(renderEnv(env, s.substring(p1, endIdx)))
                        i = if (close >= 0) close + 1 else s.length
                    }
                    continue
                }
                "end" -> {
                    val close = s.indexOf('}', j)
                    i = if (close >= 0) close + 1 else s.length
                    continue
                }
                "text", "textrm", "mathrm", "mathbf", "mathit", "operatorname" -> {
                    val (arg, p1) = texArg(s, j)
                    sb.append(arg)
                    i = p1
                    continue
                }
                "left", "right" -> {
                    i = j
                    if (i < s.length && s[i] == '.') i++
                    continue
                }
                "big", "Big", "bigg", "Bigg", "bigl", "bigr", "displaystyle", "textstyle" -> {
                    i = j
                    continue
                }
                "sin", "cos", "tan", "cot", "sec", "csc", "log", "ln", "lg", "exp",
                "arcsin", "arccos", "arctan", "arccot", "arcsec", "arccsc",
                "sinh", "cosh", "tanh", "coth", "sech", "csch",
                "arg", "deg", "dim", "ker", "hom", "Pr",
                "lim", "max", "min", "sup", "inf", "det", "gcd", "mod" -> {
                    sb.append(name)
                    sb.append(" ")
                    i = j
                    continue
                }
            }
            val sym = TEX_SYM[name]
            if (sym != null) sb.append(sym) else sb.append(name)
            i = j
            continue
        }
        if (c == '^' || c == '_') {
            val (arg, p1) = texArg(s, i + 1)
            val inner = texToText(arg, baseSize * 0.72f)
            val mapped = if (c == '^') supMapped(inner.text) else subMapped(inner.text)
            if (mapped != null) {
                sb.append(mapped)
            } else {
                sb.pushStyle(
                    SpanStyle(
                        baselineShift = if (c == '^') BaselineShift.Superscript else BaselineShift.Subscript,
                        fontSize = (baseSize * 0.72f).sp
                    )
                )
                sb.append(inner)
                sb.pop()
            }
            i = p1
            continue
        }
        if (c == '{' || c == '}') { i++; continue }
        sb.append(c.toString())
        i++
    }
    return collapseSpaces(sb.toAnnotatedString())
}

private fun renderEnv(env: String, content: String): String {
    val rows = content.split("\\\\")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { row -> row.split("&").map { texToText(it.trim()).text } }
    val body = rows.joinToString(" ; ") { it.joinToString(", ") }
    return when (env) {
        "pmatrix" -> "($body)"
        "bmatrix" -> "[$body]"
        "Bmatrix" -> "{$body}"
        "vmatrix" -> "|$body|"
        "Vmatrix" -> "‖$body‖"
        "cases" -> "{$body}"
        else -> body
    }
}

private data class ChatRoomMsg(
    val id: Long,
    val text: String = "",
    val imageUrl: String = ""
)

private const val CHAT_ROOM_MEMBERS_KEY = "chat_room_members"

private fun chatRoomMembers(ctx: Context): List<String> {
    val raw = sp(ctx).getString(CHAT_ROOM_MEMBERS_KEY, "") ?: ""
    return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
}

private fun saveChatRoomMembers(ctx: Context, ids: List<String>) {
    sp(ctx).edit().putString(CHAT_ROOM_MEMBERS_KEY, ids.distinct().joinToString(",")).apply()
}

@Composable
private fun HamburgerIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val sw = w * 0.09f
        drawLine(color, Offset(w * 0.15f, w * 0.28f), Offset(w * 0.85f, w * 0.28f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.15f, w * 0.50f), Offset(w * 0.85f, w * 0.50f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.15f, w * 0.72f), Offset(w * 0.85f, w * 0.72f), sw, StrokeCap.Round)
    }
}

@Composable
private fun ChatRoomPanel(
    messages: MutableList<ChatRoomMsg>,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val imageLoader = remember { buildImageLoader(ctx) }
    var sidebarOpen by remember { mutableStateOf(true) }
    val members = remember {
        mutableStateListOf<String>().also { it.addAll(chatRoomMembers(ctx)) }
    }
    val personaIds = remember { allPersonaIds(ctx) }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) { savePicked(ctx, uri) }
                if (path != null) messages.add(ChatRoomMsg(System.nanoTime(), imageUrl = path))
            }
        }
    }

    fun persist() = saveChatRoomMembers(ctx, members)

    BackHandler { onBack() }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(BgColor)
            .safeDrawingPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(start = 8.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopBarSlot({ sidebarOpen = !sidebarOpen }) { HamburgerIcon(Accent) }
            Spacer(Modifier.width(6.dp))
            Text("聊天室", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
        Row(Modifier.weight(1f).fillMaxWidth()) {
            if (sidebarOpen) {
                Column(
                    Modifier
                        .width(228.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF111A24))
                ) {
                    Text(
                        "本地人格",
                        color = FaintText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(personaIds, key = { it }) { id ->
                            val joined = id in members
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (joined) members.remove(id)
                                        else if (id !in members) members.add(id)
                                        persist()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ModelAvatar(id, 34)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        botNameOf(ctx, id),
                                        color = TextColor,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (joined) "已加入" else "未加入",
                                        color = if (joined) Accent else FaintText,
                                        fontSize = 11.sp
                                    )
                                }
                                if (joined) {
                                    TextButton(
                                        onClick = {
                                            members.remove(id)
                                            persist()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("踢出", color = Color(0xFFFF8A80), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF223044)))
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (messages.isEmpty()) {
                        Text(
                            "聊天室还没有消息，发条消息试试吧。",
                            color = FaintText,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            items(messages, key = { it.id }) { m ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Column(
                                        Modifier
                                            .widthIn(max = 260.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(UserBubble)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        if (m.imageUrl.isNotEmpty()) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(ctx)
                                                    .data(m.imageUrl)
                                                    .crossfade(true)
                                                    .build(),
                                                imageLoader = imageLoader,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(140.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color(0xFF101820))
                                            )
                                        }
                                        if (m.text.isNotEmpty()) {
                                            if (m.imageUrl.isNotEmpty()) Spacer(Modifier.height(6.dp))
                                            Text(
                                                m.text,
                                                color = TextColor,
                                                fontSize = 15.sp,
                                                fontFamily = LocalChatFont.current
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopBarSlot({
                        pickLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }) { PlusIcon(Accent) }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(Color(0xFF1B2430))
                            .border(1.dp, Color(0xFF2C3642), RoundedCornerShape(19.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (input.isEmpty()) {
                            Text(
                                "说点什么…",
                                color = FaintText,
                                fontSize = 15.sp,
                                fontFamily = LocalChatFont.current
                            )
                        }
                        BasicTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                fontFamily = LocalChatFont.current,
                                color = TextColor
                            ),
                            visualTransformation = LatinTrans(LocalLatinFam.current),
                            cursorBrush = SolidColor(Accent),
                            maxLines = 8
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val t = input.trim()
                            if (t.isNotEmpty()) {
                                messages.add(ChatRoomMsg(System.nanoTime(), text = t))
                                input = ""
                            }
                        },
                        enabled = input.isNotBlank(),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(38.dp).widthIn(min = 64.dp)
                    ) {
                        Text("发送", fontSize = 15.sp, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
