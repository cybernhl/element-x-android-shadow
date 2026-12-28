# element-x-android-shadow

Sit 自有部分 only。官方 Element X code 在 fork repo `cybernhl/element-x-android`，本 repo 不複製官方 code，只寫我們定義的介面與實作，由 fork 以 git submodule（路徑 `shadow/`）掛載。

## 雙 repo 分工

| Repo | 內容 | 原則 |
|---|---|---|
| `cybernhl/element-x-android` | 官方 fork 全部 | 盡量不改，只放最小接線，保持能跟上游 merge |
| `cybernhl/element-x-android-shadow`（本 repo） | 我們自己的 code | 自有介面、server token 登入、之後抽出的 CMP UI 都寫這裡 |

## 三層

```
UI 層          fork 的 features/*（現成 Compose UI，之後逐畫面抽 CMP + Navigation 3）
Library 介面層  fork 的 libraries/matrix/api + 本 repo shadow-api
通訊層          fork 的 libraries/matrix/impl（Rust SDK Kotlin AAR）+ 本 repo shadow-impl
```

## Server token 登入流程

```
使用者登入 Sit 自架 server
  -> Sit server 拿帳密登 Matrix server，換回 token/session
  -> app 向 Sit server 拿 session（shadow-api 的 ServerTokenProvider）
  -> app 存起 session 登入（fork 的 MatrixAuthenticationService.loginWithServerToken）
  -> Sit server 判定使用者不在群組時 block/刪 token，app 立刻失效
```

Server 由 Sit 自架，本 repo 只定義 client 端向 server 拿 session 的介面與實作形狀。Server 位址與接口格式以設定注入（`ServerTokenConfig`），不寫死；目前 impl 假設的 JSON 欄位見 `shadow-impl`，待 Sit 給正式接口格式後對齊。

## 模組

- `shadow-api`：自有介面（`ServerTokenProvider`、`ServerTokenSession`、`ServerTokenConfig`），純 Kotlin，無 Android 依賴，之後可進 CMP commonMain。
- `shadow-impl`：實作（`HttpServerTokenProvider`，HttpURLConnection POST 帳密換 session）。

## 掛載方式：include 模組（不用 composite build）

fork 的 `settings.gradle.kts` 直接 `include(":shadow:shadow-api")` 與 `include(":shadow:shadow-impl")`，projectDir 指向 submodule 內目錄。理由：與官方模組同一套 Gradle 設定與 version catalog、type-safe project accessors 直接可用、Actions 一次編譯全部；composite build 會多一層 dependency substitution 與 catalog 對齊成本。本 repo 自己的 `settings.gradle.kts` 只供獨立開啟/檢查形狀用，fork 掛載時不讀它。

編譯只走 GitHub Actions（fork 的 build workflow），本地不跑 Gradle。
