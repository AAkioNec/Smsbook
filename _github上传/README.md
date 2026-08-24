# 短信记账 App（HarmonyOS / Android）

一个基于 **华为 HarmonyOS 4.3（Android 12 兼容层）** 的本地短信记账应用。自动读取银行扣款/入账短信，提取金额、对方、时间，按日期归类统计，支持导出 CSV 到微信。

- 技术栈：**Kotlin + Jetpack Compose + Room + WorkManager**
- 数据**只保存在本机**，不联网上传；分享 APK 给别人**不包含你的任何账单**

---

## 功能

| 页面 | 功能 |
|------|------|
| 首页 | 手动「同步账单」按钮、本月收入/支出概览、待确认短信入口 |
| 账单 | 按日期段（本月/上月/本周/上周/自定义）+ 银行卡筛选，表格展示，点行看详情/改备注/删除 |
| 统计 | 总收入（绿）/总支出（红），饼图按备注分类，`待修改`单独灰色扇区 |
| 导出 | 选日期段 → 生成 CSV（Excel 可开）→ 自动跳微信「转发」 |
| 待确认 | 解析失败的银行短信，手动补录金额/收支/对方/备注，防止漏记 |
| 设置 | 权限状态、检查更新（GitHub Releases）、关于 |

### 去重与不漏读

- 每条短信用 `发件号 + 时间戳 + 正文` 算 SHA-256 **指纹**，数据库唯一索引兜底，**绝不重复记账**。
- 同步用**水位线**推进，每次往前多扫 3 天兜底；首次扫最近 365 天，**不漏读**。
- 收到新短信（广播）+ 每 6 小时定时任务 + 手动按钮，三条路走**同一条同步管线**。

### 账单字段

`金额（红=支出/绿=收入）· 收款方/付款方 · 时间（xx年xx月xx日 xx:xx）· 类型（收入/支出）· 方式（短信摘要）· 备注（分类）`

备注分类：支出 `饮食/购物/娱乐/游戏/出行/服务/存款/其他`，收入 `薪资/转账/其他`。空备注显示为灰色「待修改」，选过后为蓝色「已修改」。

---

## 目录结构（不同功能拆在不同文件）

```
app/src/main/java/com/example/smsbook/
├── SmsBookApp.kt            # Application 入口，装配依赖 + 定时任务
├── AppConfig.kt             # 版本号 / GitHub 仓库地址（上线前改这里）
├── data/
│   ├── entity/              # Room 实体：Transaction / UnparsedSms / SyncState
│   ├── db/                  # DAO + AppDatabase
│   └── repo/                # 仓库层
├── sms/                     # SmsReader(读短信) / SmsReceiver(收短信广播) / Fingerprint(去重)
├── parser/                  # 银行规则 / 金额提取 / 字段提取 / 收支判定 / 噪声过滤
├── sync/                    # SyncManager(同步管线) / SyncWorker(定时) / SyncResult
├── stats/                   # DateRange(日期区间) / StatsCalculator(汇总+饼图切片)
├── category/                # 备注分类固定选项
├── export/                  # CsvExporter(CSV) / ShareHelper(跳微信)
├── update/                  # UpdateManager(GitHub Releases 检查)
├── util/                    # 金额/日期格式化
└── ui/
    ├── MainActivity.kt      # 导航 + 底部栏 + 权限申请
    ├── screens/             # 6 个页面：Home/List/Stats/Export/Review/Settings
    ├── viewmodel/           # 每个页面一个 ViewModel
    ├── components/          # WheelPicker(滚轮) / PieChart(饼图) / RangeSelector
    └── theme/               # 主题色（支出红/收入绿/待修改灰）
```

---

## 构建打包 APK

### 环境要求

- JDK 17 或 21
- Android SDK（`local.properties` 里 `sdk.dir` 指向你的 SDK，本机为 `D:/Android`）
- Gradle 8.9（或直接用 `gradlew`）

### 命令行打包（调试版，最快验证）

```powershell
# 本机直接调用已解压的 Gradle：
& D:\gradle-8.9\bin\gradle.bat assembleDebug
```

产物：`app\build\outputs\apk\debug\app-debug.apk`（已用调试签名，可直接安装测试）。

### 打正式版（分享给朋友）

调试版也能装，但正式分享建议用 release + 你自己的签名。先生成一个 keystore：

```powershell
keytool -genkeypair -v -keystore release.keystore -alias smsbook -keyalg RSA -keysize 2048 -validity 10000
```

然后在 `app/build.gradle.kts` 的 `android` 里加：

```kotlin
signingConfigs {
    create("release") {
        storeFile = file("../release.keystore")
        storePassword = "你的密码"
        keyAlias = "smsbook"
        keyPassword = "你的密码"
    }
}
buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
    }
}
```

再 `& D:\gradle-8.9\bin\gradle.bat assembleRelease`，产物在 `app\build\outputs\apk\release\app-release.apk`。

> 提示：把 keystore 和密码放到本地、**不要提交进 Git**，避免泄露。

---

## GitHub Releases 更新（上线前要做的事）

程序已经预留了更新检查接口，走 GitHub Releases。你只需要：

1. 在 GitHub 新建一个**公开仓库**（私有仓库读不到最新版本）。
2. 把代码 push 上去。
3. 修改 [AppConfig.kt](app/src/main/java/com/example/smsbook/AppConfig.kt) 里的：
   ```kotlin
   const val GITHUB_REPO = "你的用户名/你的仓库名"
   ```
4. 以后每次发版：打 release APK → GitHub 仓库 `Releases` → `Draft a new release` → 填 `tag`（如 `v1.0.0`）→ 上传 APK。
5. 用户点「检查更新」会看到最新版本号并跳转下载页。

---

## 添加更多银行

银行识别规则在 [bank_rules.json](app/src/main/assets/bank_rules.json)，每加一家银行就加一个对象：

```json
{
  "bankCode": "ccb",
  "bankName": "建设银行",
  "senders": ["95533"],
  "bankMarkers": ["建设银行", "龙卡"],
  "outKeywords": ["支出", "消费", "付款", "扣款", "转出"],
  "inKeywords": ["收入", "入账", "存入", "转入", "到账"],
  "noiseKeywords": ["验证码", "尊敬的客户", "提醒"]
}
```

- `senders`：发短信的号码白名单（命中即判定为这家银行）
- `bankMarkers`：正文里出现的银行名关键词（号码白名单之外也能识别）
- `outKeywords`/`inKeywords`：判支出/收入的关键词，谁在正文里出现得靠前就判谁
- `noiseKeywords`：命中即丢弃（验证码、营销、账单提醒等）

---

## 隐私说明

- `allowBackup=false`：不允许系统云备份账单数据。
- 权限仅用于：读短信（READ_SMS）、收短信（RECEIVE_SMS）、联网检查更新（INTERNET）、安装更新（REQUEST_INSTALL_PACKAGES）。
- 不联网上传任何短信或账单，**数据 100% 留在手机本地**。
