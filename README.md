<h4 align="right">
  <strong>繁體中文</strong> | <a href="https://github.com/SAOJSM/stream-rec/blob/main/docs/README_zh.md">简体中文</a> | <a href="https://github.com/SAOJSM/stream-rec/blob/main/README_EN.md">English</a>
</h4>

<div style="display: flex; align-items: center;">
  <h1 style="flex: 1;">Stream-rec 直播錄影工具</h1>
 <a href="https://www.buymeacoffee.com/hua0512"><img src="https://img.buymeacoffee.com/button-api/?text=請我喝咖啡&emoji=🍘&slug=devvie&button_colour=FFDD00&font_colour=000000&font_family=Cookie&outline_colour=000000&coffee_colour=ffffff" height="40px" /></a>
</div>

Stream-rec 是一個針對各種直播平台的自動錄影工具。

本專案使用 Kotlin、[Ktor](https://ktor.io/) 和 [ffmpeg](https://ffmpeg.org/) 開發。

# 功能特色

- 🎥 **自動錄影** - 支援可配置的畫質和格式
- 📝 **智慧命名** - 根據直播標題和開始時間自動命名檔案
- 💬 **彈幕錄製** - 自動錄製彈幕內容
- 💾 **持久化儲存** - 使用 SQLite 儲存直播和上傳資訊
- ☁️ **雲端上傳** - 整合 [Rclone](https://rclone.org/) 支援上傳至雲端儲存
- 🌐 **網頁介面** - 透過網頁介面進行配置
- 🐳 **Docker 支援** - 完整的 Docker 容器化支援
- 🔧 **FLV 修復** - 支援 FLV AVC 修復功能
- 🍪 **Cookie 管理** - 本地檔案儲存各平台 Cookie
- 📋 **配置同步** - 支援 INI 配置檔案，避免重建後遺失設定
- 🌐 **代理支援** - 支援 HTTP、HTTPS 和 SOCKS 代理

# 支援的直播平台

|   平台    | 錄影支援 | 彈幕支援 |                                網址格式                                |
|:---------:|:--------:|:--------:|:----------------------------------------------------------------------:|
|   抖音    |    ✅    |    ✅    |                    `https://live.douyin.com/{douyinId}`                    |
|   斗魚    |    ✅    |    ✅    |                       `https://www.douyu.com/{room}`                       |
|   虎牙    |    ✅    |    ✅    |                       `https://www.huya.com/{room}`                        |
|  PandaTV  |    ✅    |    ✅    |                 `https://www.pandalive.co.kr/play/{room}`                  |
|  Twitch   |    ✅    |    ✅    |                       `https://www.twitch.tv/{room}`                       |
|   微博    |    ✅    |    ❌    | `https://weibo.com/u/{uid}` 或 `https://weibo.com/l/wblive/p/show/{room}` |     
| AfreecaTv |    ❌    |    ❌    |                                                                            |
| Bilibili  |    ❌    |    ❌    |                                                                            |
| Niconico  |    ❌    |    ❌    |                                                                            |
|  Youtube  |    ❌    |    ❌    |                                                                            |

- 未來將支援更多平台（如果我有時間的話，歡迎提交 PR）

# 螢幕截圖

![登入頁面](https://github.com/stream-rec/stream-rec-frontend/blob/master/docs/en/login.png)
![儀表板](https://github.com/stream-rec/stream-rec-frontend/blob/master/docs/en/dashboard.png)
![主播管理](https://github.com/stream-rec/stream-rec-frontend/blob/master/docs/en/streamers.png)

# 快速開始

## 使用 Docker Compose（推薦）

1. 下載 `docker-compose.yml` 和 `env.example` 檔案
2. 複製 `env.example` 為 `.env` 並根據需要修改設定
3. 執行以下命令：

```bash
# 啟動服務
docker-compose up -d

# 查看日誌
docker-compose logs -f

# 停止服務
docker-compose down
```

4. 開啟瀏覽器訪問：
   - 前端介面：http://localhost:15275
   - 後端 API：http://localhost:12555

## 主要改進功能

### 🍪 Cookie 本地檔案管理
- Cookie 檔案儲存在 `config/cookies/` 目錄
- 支援 JSON 和 TXT 格式
- 可透過網頁介面或直接編輯檔案管理

### 📋 INI 配置檔案支援
- 主播配置儲存在 `config/streamers.ini`
- 避免容器重建後遺失主播清單
- 支援自動同步資料庫和配置檔案

### 🌐 增強的代理支援
- 支援 HTTP、HTTPS 和 SOCKS 代理
- 支援環境變數和系統屬性配置
- 自動解析多種代理 URL 格式

### 🔐 初始密碼設定
- 透過環境變數設定初始登入密碼
- 避免首次登入需要重設密碼的問題
- 支援管理員和一般使用者不同密碼

## 文件

請參考 [原始專案文件](https://stream-rec.github.io/docs/) 或查看本專案的 [USAGE_TW.md](USAGE_TW.md) 獲取更多資訊。

## 貢獻

歡迎貢獻！如果您有任何想法、建議或錯誤回報，請隨時開啟 issue 或提交 pull request。

## 授權條款

本專案採用 MIT 授權條款。詳細資訊請參閱 [LICENSE](LICENSE) 檔案。

## 致謝

- [Ktor](https://ktor.io/) - Kotlin 非同步網路框架
- [Kotlin](https://kotlinlang.org/) - 現代程式語言
- [FFmpeg](https://ffmpeg.org/) - 多媒體處理工具
- [SQLite](https://www.sqlite.org/index.html) - 輕量級資料庫
- [Rclone](https://rclone.org/) - 雲端儲存同步工具
- [Streamlink](https://streamlink.github.io/) - 直播串流擷取工具
- [ykdl](https://github.com/SeaHOH/ykdl) - 影片下載工具

## Star History

<a href="https://star-history.com/#SAOJSM/stream-rec&Date">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=SAOJSM/stream-rec&type=Date&theme=dark" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=SAOJSM/stream-rec&type=Date" />
   <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=SAOJSM/stream-rec&type=Date" />
 </picture>
</a>

## 原始專案

本專案基於 [hua0512/stream-rec](https://github.com/hua0512/stream-rec) 開發，感謝原作者的貢獻。