# Server Token 登入紀錄

Sit 定版（2026-12-30）：新版 server-token 登入 code 留著、先不往下加，留這份紀錄方便後面更改。

## Sit 的流程

```
使用者 → 登入 Sit 自架 server
自架 server → 拿帳密登 Matrix server，換回 token
自架 server → token（session）給 app，app 存起來用
之後自架 server 判定使用者不在群組 → block/刪掉那個 token → app 立刻失效
```

Server 是 Sit 自架，不在本 repo 範圍。App 端要做的只有：在通訊層加一個 function，先去自架 server 把 token 打好拿回來，再用那個 token/session 登入。

## 舊版對照（Element Classic）

- Sit 當年起點：Element Classic **v1.4.11**（2022-04-07 hotfix merge；2022-05-06 clone）。
  2026-12-30 研讀 Sit 提供的 Drive 包：逐檔比對上游 5,916 檔，5,915 檔完全相同，
  唯一差異是 `gradle-wrapper.properties` 的 `all→bin`（Android Studio 自動改動），
  無自訂改動、無寫死位址——改過的那份不在這包裡（報告在 fork 外 your_files）。
- 官方上游本來就有兩個門：
  - `LoginWizard.loginWithToken`：token 登入（SSO/deep link 流程用）。
  - `loginWithCustomData`：帶自訂 key-value 資料（JsonDict）登入。
- Sit 當年形狀：在通訊層多加一個 function，先去自架 server 拿 token，
  再餵給 `loginWithToken` 這個門。`Credentials` 形狀為
  `user_id/access_token/refresh_token/home_server/device_id`。

## 新版對照（Element X）

官方 Element X **沒有**現成的 `loginWithToken`，登入門只有：

- `login(username, password)`：帳密登入
- `loginWithOAuth(callbackUrl)`：OAuth 登入（取代舊 SSO token 那條）
- `loginWithQrCode(...)`：QR code 登入
- `setElementClassicSession(...)`：匯入 Classic 舊 session（形狀最接近舊 customData）

我們補回舊版那個門，位置如下：

| 層 | 檔案 | 做什麼 |
|---|---|---|
| fork 介面 | `libraries/matrix/api/.../auth/MatrixAuthenticationService.kt` | 新增 `loginWithServerToken(session)` + `ServerTokenSession` 資料形狀（userId/deviceId/accessToken/refreshToken/homeserverUrl） |
| fork 實作 | `libraries/matrix/impl/.../auth/RustMatrixAuthenticationService.kt` | 組 `SessionData`（LoginType.CUSTOM）走官方現成 `finalizeClientCreation()`，不動 Rust SDK |
| fork 入口 | `features/login/impl/` 的 `ServerTokenLoginEntry` / `ServerTokenLoginScreen` | 觸發入口與畫面包裝 |
| shadow 介面 | `shadow-api` 的 `ServerTokenProvider` | 向自架 server 拿 token 的 function 形狀 |
| shadow 實作 | `shadow-impl` 的 `HttpServerTokenProvider` | HttpURLConnection POST 帳密換 session，位址設定注入不寫死 |
| shadow UI | `shadow-ui` commonMain login 畫面 | JetBrains CMP 表單，Android 先行 |

狀態：已接線、GitHub Actions 編譯綠（APK Build debug/release/nightly、quality、shadow CI）。

## 現況與 TODO（後面要改看這裡）

- **接口格式是假設形狀，待 Sit 給正式格式**：目前假設 POST 帳密（username/password），
  JSON 回 `userId/deviceId/accessToken/refreshToken/homeserverUrl`。
  正式格式到手後改：`shadow-impl/HttpServerTokenProvider`（解析）、
  `shadow-api` 的 session 形狀（欄位若不同）、fork `ServerTokenSession`（同步欄位）。
- **導航入口未接**：`ServerTokenLoginScreen` 已備，login 流程裡從哪裡進入等 Sit 確認入口位置。
  改：fork `features/login/impl/` 導航接線。
- **真機未測**：只驗證編譯；token 失效（server block 後 app 行為）、E2EE device 驗證/歷史可讀性未驗。
- **先不往下加**（Sit 2026-12-30 定版）：code 留著不動，等 Sit 給接口格式/入口位置再續。

## Classic v1.4.11 登入方式與資料格式（2026-12-30 研讀摘要）

完整報告：`classic-login-methods-data-formats-2026-12-30.md`（Sit 本地 your_files）。
Classic 四種進門方式拿到同一包 `Credentials`
（user_id/access_token/refresh_token/home_server/device_id/well_known），
經 `SessionCreator.createSession()` 存 Realm（SessionParams）：

| 方式 | 入口 | 送出 | endpoint |
|---|---|---|---|
| 帳密 | `LoginWizard.login(login, password, initialDeviceName, deviceId?)` | type=m.login.password、identifier(m.id.user 或 m.id.thirdparty email)、password、initial_device_display_name、device_id | POST /_matrix/client/r0/login |
| SSO token | `loginWithToken(loginToken)` | type=m.login.token、token（就兩欄） | 同上 |
| 自訂 | `loginCustom(data: JsonDict)`，JsonDict=Map<String,Any> | 整包 key-value 原樣送，至少含 "type" | 同上 |
| 註冊 | `RegistrationWizard.createAccount(userName, password, initialDeviceDisplayName)` + 互動 auth（captcha/terms/3pid/dummy） | username/password/initial_device_display_name/auth | POST /_matrix/client/r0/register |

另有 `createSessionFromSso(config, credentials)` 外部給完整 Credentials 直接建 session；Classic 無 QR 登入。

新版對照：帳密→`login()`；SSO token 與 loginCustom 官方已無（改 OAuth `loginWithOAuth`、QR `loginWithQrCode`）；
外部 session 匯入→`setElementClassicSession`。新版存 `SessionData`（核心五欄同 Credentials，
多 loginType/loginTimestamp/passphrase/store 路徑等）。
我們加的 `loginWithServerToken` = 舊 `loginWithToken`（外面拿 token）+ `createSessionFromSso`（完整 session 直接存）的合體，
loginType=CUSTOM，走 `finalizeClientCreation()`。

## 來回資料梳理與「變異合體」假設（2026-12-30）

完整版：`classic-login-roundtrip-hybrid-2026-12-30.md`（Sit 本地報告）。

- 帳密 login()：一來一回，POST `/r0/login` `m.login.password` → Credentials。
- SSO token loginWithToken()：外面先拿 loginToken，再 POST `/r0/login`
  `m.login.token`（兩欄、無 device_id）→ Credentials。
- 註冊 createAccount()：POST `/r0/register` 多來回，401 回 flows/completed/session，
  逐關送 `{auth:{type,session,...}}`（帳密不重送）→ Credentials。
- 三者共用同一包 Credentials 與 SessionCreator；分岔只在第一包證明方式與來回次數。
- 合體假設（推測）：app 帳密表單送自架 server → server 代打 HS
  （沒帳號先 createAccount 形狀註冊、關卡 server 端處理；有帳號 login() 形狀登入）
  → 回整包 session 或 loginToken 給 app 存起 → 踢人刪 access_token。
- 對現行 loginWithServerToken 的影響：分流/關卡在 server 端則 app 不用改；
  若接口是 loginToken 接法，shadow-api 回傳與 fork impl 要改走 token 登入；
  若關卡要 app 參與，shadow-api 要變註冊式狀態機（401 flows 形狀）。

## Sit 確認的當年架構形狀（2026-12-30 確認，取代上面的合體推測）

Sit 2026-12-30 本人確認，當年形狀如下。這節是定版形狀，
上一節「變異合體假設」是推測，已被這節取代，保留只作對照。

```
app（當時拆成 library，小修改）
  │  仍用帳號密碼登入
  ▼
serverA（公司自架）
  │  一邊驗證 app 來的帳密
  │  一邊代登 / 提前代登 serverB，存放 token
  ▼
serverB（Matrix 原廠 homeserver，當時自架/備援）
     收到 serverA 的登入請求 → 給 login() 的回應
     對 serverB 來說，serverA 看起來就是 app
```

- **app**：當時拆成 library，只做小修改。使用者面仍是帳號密碼登入，
  但登入對象是 serverA，不是直接對 Matrix homeserver。
- **serverA**（公司自架）：走原來的 createAccount + login 方式。
  一邊驗證 app 送來的帳密（員工身分/群組資格在這裡判定），
  一邊代登（或提前代登）serverB，把拿到的 token 存放起來再給 app。
  員工離職或停權時，serverA 通知 serverB 使該 token 無效，app 立刻失效。
- **serverB**：Matrix 原廠 homeserver（當時自架，作備援之類）。
  收到 serverA 的登入請求就回 login() 的回應（Credentials）；
  對 serverB 來說 serverA 看起來是 app，它不需要知道真正的 app 在後面。

為什麼不用官方 SSO token 門：`loginWithToken` 的 loginToken 是 homeserver
在身分提供者（Google/Facebook/SAML 等 IdP）驗證後自己發的，
自架 server 不能自己 mint；而且 SSO 只解決身分，不解決群組資格與踢人。
所以當年才自己接 serverA 這層。

### 對照現行新版

| 當年 | 現行新版 |
|---|---|
| app（拆 library、小修改） | Element X fork + shadow，`loginWithServerToken` 已接線 |
| serverA（公司自架，驗帳密+代登+存 token+踢人） | Sit 自架 server，接口格式待正式版 |
| serverB（Matrix homeserver） | homeserver，不變 |
| serverA 回 app 的 session | 接口回傳對上 `ServerTokenSession` 五欄：userId/deviceId/accessToken/refreshToken/homeserverUrl |

現行 app 端形狀與當年一致：app 帳密送 serverA、拿回整包 session 存起，
分流與踢人都在 serverA 端。待定只有 serverA 接口正式格式與 app 入口位置。
