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
