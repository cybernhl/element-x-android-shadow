# HISTORY

開發思考沿革，做了什麼、為什麼，逐條記錄。

## 2026-12-28 雙 repo 定版與第一階段接線

- 背景：Sit 當年在 Element Classic（Java/Kotlin 世代）通訊層多加一個 function：使用者登入自架 server，server 拿帳密登 Matrix server 換 token，token 回 app 存起；server 可 block/刪 token 使 app 失效。現在基於 Element X（Compose UI + Rust 通訊層）重做同一形狀。
- 選型：穩定多人在用的 Compose 版 = 官方 Element X Android。逐層分析見 fork 外報告（46 feature / 51 libraries，token 登入只動 MatrixAuthenticationService 介面、RustMatrixAuthenticationService impl、features/login 入口三處）。
- Appyx 換 Navigation 3 評估：全換 40-68 人天，不全換；抽哪個畫面進 CMP UI library，哪個才換，首批 login + room list + timeline 約 5-10 人天。
- 雙 repo：fork 盡量不改官方、只放最小接線；自有 code 全在 shadow（本 repo），以 submodule 掛進 fork，settings include 模組（不用 composite build，理由見 README）。
- Branch 同步：fork 與上游同名 branch 先同步（main FF 到上游、develop 本來相同），上游已刪的舊 branch 保留、上游新增 branch 未鏡像。
- 第一階段：shadow-api/shadow-impl 骨架 + fork 三處接線，編譯走 GitHub Actions 驗證。Sit server 接口格式待 Sit 給，impl 目前是假設形狀（POST 帳密、JSON 回 session 欄位），位址設定注入不寫死。
