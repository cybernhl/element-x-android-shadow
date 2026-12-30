# HISTORY

開發思考沿革，做了什麼、為什麼，逐條記錄。

## 2026-12-28 雙 repo 定版與第一階段接線

- 背景：Sit 當年在 Element Classic（Java/Kotlin 世代）通訊層多加一個 function：使用者登入自架 server，server 拿帳密登 Matrix server 換 token，token 回 app 存起；server 可 block/刪 token 使 app 失效。現在基於 Element X（Compose UI + Rust 通訊層）重做同一形狀。
- 選型：穩定多人在用的 Compose 版 = 官方 Element X Android。逐層分析見 fork 外報告（46 feature / 51 libraries，token 登入只動 MatrixAuthenticationService 介面、RustMatrixAuthenticationService impl、features/login 入口三處）。
- Appyx 換 Navigation 3 評估：全換 40-68 人天，不全換；抽哪個畫面進 CMP UI library，哪個才換，首批 login + room list + timeline 約 5-10 人天。
- 雙 repo：fork 盡量不改官方、只放最小接線；自有 code 全在 shadow（本 repo），以 submodule 掛進 fork，settings include 模組（不用 composite build，理由見 README）。
- Branch 同步：fork 與上游同名 branch 先同步（main FF 到上游、develop 本來相同），上游已刪的舊 branch 保留、上游新增 branch 未鏡像。
- 第一階段：shadow-api/shadow-impl 骨架 + fork 三處接線，編譯走 GitHub Actions 驗證。Sit server 接口格式待 Sit 給，impl 目前是假設形狀（POST 帳密、JSON 回 session 欄位），位址設定注入不寫死。

## 2026-12-28 quality 修復 + login 畫面 CMP 搬移第一批

- Fork APK Build 全綠（run 52216132985）後修 quality：Ktlint import 排序、shadow 檔案補自有 license header、shadow-ui 不用被 Konsist 禁的 OutlinedTextField；Konsist license 測試排除 shadow submodule（比照 enterprise，自有 header 不冒 Element 著作權）。
- Login 畫面搬移：features/login 的 LoginPassword View/Presenter/State/Event 形狀搬到 shadow-ui commonMain（material3、字串由 caller 注入、AccountProvider 簡化為 serverName、AsyncData 簡化為 LoginAction）；fork 只留 Appyx Node 殼接 Android 資源/autofill/認證服務，舊 View/Presenter 刪除、測試改接新 API。
- Server token 畫面接線：fork 新增 ServerTokenLoginScreen，shadow-ui CMP 表單接 ServerTokenLoginEntry/loginWithServerToken；endpoint 設定注入，導航入口等 Sit 確認 server 接口格式後再接。
- 範圍：只 login 一個畫面，room list/timeline 與 Navigation 3 是後續批次。

## 2026-12-30 server-token 登入：code 留著、補紀錄

- Sit 提供當年 element-android Drive 包研讀：v1.4.11（2022）上游乾淨樹、無自訂改動；官方本有 `LoginWizard.loginWithToken`/`loginWithCustomData`，Sit 當年是在通訊層加 function 先去自架 server 拿 token 再餵這個門。
- 新版 Element X 官方無 loginWithToken（帳密/OAuth/QR/Classic session 匯入），我們補的 `loginWithServerToken` 即舊門對應位置，已接線編譯綠。
- Sit 定版：code 留著、先不往下加；對照與 TODO（接口正式格式待給、導航入口未接、真機未測、後面改哪幾個檔案）記錄在 docs/SERVER-TOKEN-LOGIN.md。

## 2026-12-30 Sit 確認當年架構形狀

- app（拆 library、小修改）帳密登入 serverA（公司自架：驗帳密、代登 serverB、存 token、離職/停權通知 serverB 使 token 無效）；serverB 為 Matrix homeserver，對它來說 serverA 看起來是 app。
- 形狀寫入 docs/SERVER-TOKEN-LOGIN.md，取代先前合體推測；對照現行 loginWithServerToken，待定 serverA 接口正式格式與入口位置。

## 2026-12-30 serverA library 介面形狀（先寫形狀、不寫 code）

- Sit 指出 app 端 loginWithServerToken 只是半邊，serverA 打 serverB 那半邊需要抽 library。定版：先把介面形狀寫進 docs/SERVER-TOKEN-LOGIN.md，不寫 code，語言未定（Kotlin/JVM 或其他待 Sit 定）。
- 形狀：三塊總圖（app library 已做 / serverA library 待抽 / serverB homeserver）；對外介面 ensureSession（沒帳號 createAccount、有帳號 login 代登、回五欄 session）、revokeSession（離職/停權使 token 無效）、session 狀態查詢，含範例 JSON 與錯誤形狀；對 serverB 打法（register 關卡 server 端補完、login 拿 Credentials、token 對照表、提前代登選項）；app↔serverA 接口與現行 shadow-api ServerTokenProvider 對上；未定事項列明（語言、token DB、提前代登時機、E2EE device 驗證等）。
