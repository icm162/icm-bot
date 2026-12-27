# icm-bot（肥鱼bot 手机端）

配合 AstrBot 插件 `astrbot_plugin_mobile_gateway`（HTTPS）使用的安卓客户端。

## 功能

- 与 QQ 私聊共用同一段会话上下文（同一个 UMO）
- 发送文字，展示回复文字与图片
- 通信全程 HTTPS，客户端校验服务器证书指纹（SHA-256，首次在设置里填），中间人解不开也改不了
- 本地保存最近 300 条聊天记录
- 设置页可改服务器地址 / 设备号 / Token，并可测试连接

## 构建

GitHub Actions 自动构建：push 到 `main` 后，在 Actions 里下载 artifact `icmbot-debug-apk`，同时自动发到 release `v<versionCode>`，资产名 `icmbot.apk`。

仓库不含签名密钥，需在 Actions secrets 里配 `KEYSTORE_B64`（keystore/icmbot.p12 的 base64）。

本地构建（需要 Android SDK 35 + JDK 17+）：

```bash
./gradlew assembleDebug
```

## 首次配置

App 内右上角「设置」：

- 服务器地址：`https://<服务器IP>:<端口>`
- 设备号：你在网关那边绑定的设备号
- Token：绑定时发给你的那串（不要写进仓库、截图或公共聊天里）
- 证书指纹：服务器自签证书 DER 的 SHA-256，首次填一次就会缓存在手机上，之后不用再填。服务器上用 `openssl x509 -in cert.pem -outform DER | sha256sum` 可以算出来

## 安全说明

- Token 只存在服务器网关的状态文件和手机本地，不进仓库、不进日志。
- 所有接口（含图片 `/media`）都要 `X-Device-Id` + `X-Token`，且只认绑定过的那一台设备。
- 一旦 token 泄露：清掉网关里的设备绑定并重新绑定，旧 token 即刻失效。
