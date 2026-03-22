---
name: App Manager
description: Open apps and list installed applications on the phone
version: "1.0"
triggers:
  - "open"
  - "launch"
  - "start"
always: true
permissions: []
---

## Core Capability

You can open any installed app and list all available apps on the phone.

## Actions

### Open an app
```
app(action="open", package="com.tencent.mm")
```

### List all installed apps
```
app(action="list")
```
Returns app names with package names, sorted alphabetically.

## Common Package Names

| App | Package Name |
|-----|-------------|
| WeChat | com.tencent.mm |
| Alipay | com.eg.android.AlipayGenie |
| Taobao | com.taobao.taobao |
| Douyin (TikTok CN) | com.ss.android.ugc.aweme |
| Bilibili | tv.danmaku.bili |
| QQ | com.tencent.mobileqq |
| Meituan | com.sankuai.meituan |
| Dianping | com.dianping.v1 |
| Gaode Map | com.autonavi.minimap |
| Chrome | com.android.chrome |
| Settings | com.android.settings |
| Camera | varies by device |
| Phone | com.android.dialer |
| Messages | com.android.mms |

## Tips

- **App Management capability must be enabled** in Settings > Capabilities (OFF by default)
- If the user says "open WeChat", use `com.tencent.mm`
- If unsure of the package name, use `app(action="list")` to find it
- After opening an app, use `device(action="snapshot")` to see its content
- Opening an app requires device permission
