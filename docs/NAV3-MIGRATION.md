# Navigation 3 全數替換 Appyx — 遷移紀錄

定版（Sit, 2026-12-30）：Appyx 全數替換 Navigation 3，UI 逐批搬 shadow-ui
commonMain；每批 GitHub Actions 編譯 + quality 綠才進下一批；本地不跑 Gradle。
評估：fork 側 `element-x-appyx-to-navigation3-eval-2026-12-28.md`（全換
40–68 人天）。起點盤點（2026-12-31，fork develop 622f793413）：`*Node.kt`
152 檔、main 原始碼 import Appyx 339 檔。

## 批次

### 第一批：login + room list + timeline

- [x] 基礎設施：shadow-ui 加 `org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0`
  （配 CMP 1.13）+ kotlinx serialization plugin；NavKey 定義
  （`LoginPasswordKey` / `RoomListKey` / `TimelineKey(roomId)`，皆 @Serializable）。
- [x] login：`LoginNavHost`（commonMain NavDisplay）託管已搬入的
  LoginPassword Presenter/View；fork `LoginPasswordNode` 只剩 Appyx 殼注入
  （Android resources、autofill、authentication service），畫面內導航走 Nav3。
- [~] room list（fork `features/home`，105 檔）：shadow-ui 已有
  `RoomListView`（commonMain，plain model + labels + avatar/header slot，
  invite/knocked/room 三種 row）與 `RoomListNavHost`；fork 接線
  （HomeFlowNode 殼 + RoomsViewList 改用 shadow list）待 fork CI 恢復後驗證
  （見下）。home 其餘子畫面（spaces/search/filters/top bar/banners）仍在 fork，
  逐子畫面切。
- [ ] timeline（fork `features/messages`，345 檔 / 約 36.8k 行，timeline 子目錄
  199 檔）：同上，最後切；composer、reactions、threads 等子流程分段。

### 之後批次

其餘 feature 畫面逐批遷移（順序屆時依相依性定）：signedout/ftue、roomdetails、
preferences、securebackup/verifysession、createroom/startchat/invite、call、
poll、location 等；最後 appnav（Root/LoggedIn/Room FlowNode、IntentResolver
deep link）改多條 NavBackStack 組合，移除 Appyx 依賴與 @ContributesNode。

## 形狀約定

- 畫面進 commonMain 時 Node 殼丟掉，entry 內直接組 Presenter + View；
  NavTarget（Parcelable）改 @Serializable NavKey；navigateUp 改 backStack pop
  或 onBack callback；Plugin/Callback 回傳改 callback 直傳或 ResultEventBus。
- fork 殼只做注入：Android resources（labels）、autofill、BackHandler、
  Matrix service；不留畫面邏輯。
- NavKey serializer 註冊在 `shadowSavedStateConfiguration`（commonMain 無反射
  fallback，rememberNavBackStack 必須傳入）；新 key 落地時同步註冊。
- 資料庫不動：Rust SDK store；Room KMP 僅供 shadow 自有資料，Sit 未定版前不引入。
- serverA 接口格式未定、導航入口未接，不在本遷移範圍（loginWithServerToken
  code 留著）。
