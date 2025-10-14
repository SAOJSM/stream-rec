# Stream-rec 使用說明

## 目錄
- [安裝與部署](#安裝與部署)
- [基本配置](#基本配置)
- [主播管理](#主播管理)
- [Cookie 管理](#cookie-管理)
- [代理設定](#代理設定)
- [故障排除](#故障排除)

## 安裝與部署

### 使用 Docker Compose（推薦）

1. **下載配置檔案**
   ```bash
   wget https://raw.githubusercontent.com/stream-rec/stream-rec/main/docker-compose.yml
   wget https://raw.githubusercontent.com/stream-rec/stream-rec/main/env.example
   ```

2. **設定環境變數**
   ```bash
   cp env.example .env
   # 編輯 .env 檔案，設定您的偏好
   nano .env
   ```

3. **啟動服務**
   ```bash
   docker-compose up -d
   ```

4. **訪問介面**
   - 前端：http://localhost:15275
   - 後端 API：http://localhost:12555

### 環境變數說明

| 變數名稱 | 說明 | 預設值 |
|---------|------|--------|
| `STREAM_REC_ADMIN_PASSWORD` | 管理員初始密碼 | `admin123` |
| `STREAM_REC_USER_PASSWORD` | 一般使用者初始密碼 | `user123` |
| `TZ` | 時區設定 | `Asia/Shanghai` |
| `LOG_LEVEL` | 日誌級別 | `INFO` |
| `HTTP_PROXY` | HTTP 代理 | 無 |
| `HTTPS_PROXY` | HTTPS 代理 | 無 |
| `SOCKS_PROXY` | SOCKS 代理 | 無 |

## 基本配置

### 首次登入

1. 開啟瀏覽器訪問前端介面
2. 使用環境變數中設定的帳號密碼登入：
   - 管理員：`admin` / `STREAM_REC_ADMIN_PASSWORD`
   - 一般使用者：`user` / `STREAM_REC_USER_PASSWORD`

### 修改密碼

首次登入後建議立即修改密碼：
1. 點擊右上角使用者選單
2. 選擇「修改密碼」
3. 輸入當前密碼和新密碼
4. 確認修改

## 主播管理

### 新增主播

1. **透過網頁介面**
   - 進入「主播管理」頁面
   - 點擊「新增主播」
   - 填入主播資訊：
     - 名稱：自訂主播名稱
     - URL：直播間網址
     - 平台：自動偵測或手動選擇

2. **透過 INI 配置檔案**
   - 編輯 `config/streamers.ini` 檔案
   - 添加主播配置：
     ```ini
     streamer_1.name=主播名稱
     streamer_1.url=https://live.douyin.com/123456
     streamer_1.platform=DOUYIN
     streamer_1.enabled=true
     ```
   - 重啟應用程式自動同步

### 主播配置同步

系統支援雙向同步：
- **INI → 資料庫**：啟動時如果存在 INI 檔案，會同步到資料庫
- **資料庫 → INI**：如果不存在 INI 檔案，會從資料庫匯出

### 支援的平台格式

| 平台 | URL 格式 | 範例 |
|------|----------|------|
| 抖音 | `https://live.douyin.com/{id}` | `https://live.douyin.com/123456` |
| 斗魚 | `https://www.douyu.com/{room}` | `https://www.douyu.com/123456` |
| 虎牙 | `https://www.huya.com/{room}` | `https://www.huya.com/123456` |
| Twitch | `https://www.twitch.tv/{channel}` | `https://www.twitch.tv/username` |
| 微博 | `https://weibo.com/u/{uid}` | `https://weibo.com/u/123456` |

## Cookie 管理

### Cookie 檔案位置

Cookie 檔案儲存在 `config/cookies/` 目錄下：
- JSON 格式：`{platform}_cookies.json`
- TXT 格式：`{platform}_cookies.txt`

### 設定 Cookie

1. **透過檔案**
   ```bash
   # 抖音 Cookie（JSON 格式）
   echo '{"platform":"DOUYIN","cookies":"your_cookies_here","lastUpdated":1640995200}' > config/cookies/douyin_cookies.json
   
   # 或使用 TXT 格式
   echo "your_cookies_here" > config/cookies/douyin_cookies.txt
   ```

2. **透過環境變數**
   ```bash
   # 在 .env 檔案中設定
   DOUYIN_COOKIES=your_douyin_cookies_here
   HUYA_COOKIES=your_huya_cookies_here
   ```

### Cookie 優先順序

系統會按以下順序尋找 Cookie：
1. JSON 格式檔案
2. TXT 格式檔案  
3. 環境變數
4. 全域配置

### 取得 Cookie

1. **瀏覽器開發者工具**
   - 開啟直播網站
   - 按 F12 開啟開發者工具
   - 切換到 Network 標籤
   - 重新整理頁面
   - 找到請求標頭中的 Cookie

2. **瀏覽器擴充功能**
   - 使用 Cookie 匯出擴充功能
   - 匯出對應網站的 Cookie

## 代理設定

### 支援的代理類型

- **HTTP 代理**：`http://proxy.example.com:8080`
- **HTTPS 代理**：`https://proxy.example.com:8080`
- **SOCKS 代理**：`socks://proxy.example.com:1080`

### 設定方式

1. **環境變數**
   ```bash
   export HTTP_PROXY=http://proxy.example.com:8080
   export HTTPS_PROXY=https://proxy.example.com:8080
   export SOCKS_PROXY=socks://proxy.example.com:1080
   ```

2. **Docker Compose**
   ```yaml
   environment:
     - HTTP_PROXY=http://proxy.example.com:8080
     - HTTPS_PROXY=https://proxy.example.com:8080
   ```

3. **系統屬性**
   ```bash
   -Dhttp.proxyHost=proxy.example.com -Dhttp.proxyPort=8080
   -Dhttps.proxyHost=proxy.example.com -Dhttps.proxyPort=8080
   ```

## 故障排除

### 常見問題

1. **無法錄製直播**
   - 檢查直播間 URL 是否正確
   - 確認直播狀態是否為「直播中」
   - 檢查 Cookie 是否有效
   - 查看日誌檔案了解詳細錯誤

2. **Cookie 失效**
   - 重新取得 Cookie
   - 檢查 Cookie 格式是否正確
   - 確認檔案權限

3. **代理連線問題**
   - 測試代理伺服器連線
   - 檢查代理 URL 格式
   - 確認防火牆設定

### 日誌查看

```bash
# Docker Compose 日誌
docker-compose logs -f

# 特定服務日誌
docker-compose logs -f backend
docker-compose logs -f frontend

# 日誌檔案位置
./logs/run.log
```

### 除錯模式

設定日誌級別為 DEBUG：
```bash
# 在 .env 檔案中
LOG_LEVEL=DEBUG
```

### 重置設定

1. **重置使用者密碼**
   ```bash
   # 進入容器
   docker-compose exec backend bash
   # 查看日誌中的新密碼
   ```

2. **清除所有資料**
   ```bash
   docker-compose down -v
   rm -rf data/ config/ logs/
   docker-compose up -d
   ```

## 進階配置

### 自訂下載路徑

```yaml
volumes:
  - "/your/custom/path:/opt/records"
```

### 效能調整

```yaml
environment:
  - MAX_CONCURRENT_DOWNLOADS=5  # 最大同時下載數
  - DOWNLOAD_TIMEOUT=600        # 下載超時時間（秒）
```

### 雲端上傳

1. 設定 Rclone 配置
2. 啟用自動上傳功能
3. 配置上傳後處理動作

更多詳細資訊請參考 [官方文件](https://stream-rec.github.io/docs/)。
