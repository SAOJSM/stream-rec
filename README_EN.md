<h4 align="right">
  <a href="https://github.com/SAOJSM/stream-rec/blob/main/README.md">繁體中文</a> | <a href="https://github.com/SAOJSM/stream-rec/blob/main/docs/README_zh.md">简体中文</a> | <strong>English</strong>
</h4>

# Stream-rec

Stream-rec is an automatic stream recording tool for various streaming services.

It's powered by Kotlin, [Ktor](https://ktor.io/), and [ffmpeg](https://ffmpeg.org/).

# Features

- 🎥 **Automatic Recording** - Configurable quality and format support
- 📝 **Smart Naming** - Automatic file naming based on stream title and start time
- 💬 **Danmu Recording** - Automatic bullet comments recording
- 💾 **Persistent Storage** - Stream and upload information storage using SQLite
- ☁️ **Cloud Upload** - Integration with [Rclone](https://rclone.org/) for cloud storage upload
- 🌐 **Web Interface** - Configuration via web interface
- 🐳 **Docker Support** - Full Docker containerization support
- 🔧 **FLV Fix** - FLV AVC fix support
- 🍪 **Cookie Management** - Local file storage for platform cookies
- 📋 **Configuration Sync** - INI configuration file support to avoid losing settings after rebuild
- 🌐 **Proxy Support** - HTTP, HTTPS, and SOCKS proxy support

# Supported streaming services

|  Service  | Recording | Danmu |                                 Url format                                 |
|:---------:|:---------:|:-----:|:--------------------------------------------------------------------------:|
|  Douyin   |     ✅     |   ✅   |                    `https://live.douyin.com/{douyinId}`                    |
|   Douyu   |     ✅     |   ✅   |                       `https://www.douyu.com/{room}`                       |
|   Huya    |     ✅     |   ✅   |                       `https://www.huya.com/{room}`                        |
|  PandaTV  |     ✅     |   ✅   |                 `https://www.pandalive.co.kr/play/{room}`                  |
|  Twitch   |     ✅     |   ✅   |                       `https://www.twitch.tv/{room}`                       |
|   Weibo   |     ✅     |   ❌   | `https://weibo.com/u/{uid}` or  `https://weibo.com/l/wblive/p/show/{room}` |     
| AfreecaTv |     ❌     |   ❌   |                                                                            |
| Bilibili  |     ❌     |   ❌   |                                                                            |
| Niconico  |     ❌     |   ❌   |                                                                            |
|  Youtube  |     ❌     |   ❌   |                                                                            |

- More services will be supported in the future (if I have time, PRs are welcomed)

# Screenshots

![Login Page](https://github.com/stream-rec/stream-rec-frontend/blob/master/docs/en/login.png)
![Dashboard](https://github.com/stream-rec/stream-rec-frontend/blob/master/docs/en/dashboard.png)
![Streamer Management](https://github.com/stream-rec/stream-rec-frontend/blob/master/docs/en/streamers.png)

# Quick Start

## Using Docker Compose (Recommended)

1. Download `docker-compose.yml` and `env.example` files
2. Copy `env.example` to `.env` and modify settings as needed
3. Run the following commands:

```bash
# Start services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

4. Open browser and visit:
   - Frontend: http://localhost:15275
   - Backend API: http://localhost:12555

## Key Improvements

### 🍪 Local Cookie File Management
- Cookie files stored in `config/cookies/` directory
- Support for JSON and TXT formats
- Manageable via web interface or direct file editing

### 📋 INI Configuration File Support
- Streamer configurations stored in `config/streamers.ini`
- Avoid losing streamer list after container rebuild
- Support automatic sync between database and configuration files

### 🌐 Enhanced Proxy Support
- Support for HTTP, HTTPS, and SOCKS proxies
- Support for environment variables and system properties configuration
- Automatic parsing of various proxy URL formats

### 🔐 Initial Password Setup
- Set initial login password via environment variables
- Avoid the need to reset password on first login
- Support different passwords for admin and regular users

## Documentation

Please refer to the [original project documentation](https://stream-rec.github.io/docs/) or check [USAGE_TW.md](USAGE_TW.md) for more information.

## Contributing

Contributions are welcome! If you have any ideas, suggestions, or bug reports, please feel free to open an issue or a
pull request.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

## Credits

- [Ktor](https://ktor.io/) - Kotlin asynchronous web framework
- [Kotlin](https://kotlinlang.org/) - Modern programming language
- [FFmpeg](https://ffmpeg.org/) - Multimedia processing tool
- [SQLite](https://www.sqlite.org/index.html) - Lightweight database
- [Rclone](https://rclone.org/) - Cloud storage sync tool
- [Streamlink](https://streamlink.github.io/) - Live stream extraction tool
- [ykdl](https://github.com/SeaHOH/ykdl) - Video download tool

## Star History

<a href="https://star-history.com/#SAOJSM/stream-rec&Date">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=SAOJSM/stream-rec&type=Date&theme=dark" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=SAOJSM/stream-rec&type=Date" />
   <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=SAOJSM/stream-rec&type=Date" />
 </picture>
</a>

## Original Project

This project is based on [hua0512/stream-rec](https://github.com/hua0512/stream-rec). Thanks to the original author for their contribution.
