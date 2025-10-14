/*
 * MIT License
 *
 * Stream-rec  https://github.com/SAOJSM/stream-rec
 *
 * Copyright (c) 2025 hua0512 (https://github.com/hua0512)
 * Copyright (c) 2025 SAOJSM (https://github.com/SAOJSM)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package github.hua0512.utils

import github.hua0512.data.stream.Streamer
import github.hua0512.data.stream.StreamingPlatform
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.*

/**
 * INI 配置檔案管理器，用於儲存和讀取主播配置
 * @author hua0512
 * @date : 2025/1/14 12:00
 */
class IniConfigManager(private val configPath: String = "config/streamers.ini") {

    private val configFile = File(configPath)
    private val properties = Properties()

    init {
        // 確保配置目錄存在
        configFile.parentFile?.mkdirs()
        loadConfig()
    }

    /**
     * 載入配置檔案
     */
    private fun loadConfig() {
        if (configFile.exists()) {
            try {
                FileInputStream(configFile).use { input ->
                    properties.load(input)
                }
            } catch (e: Exception) {
                println("載入配置檔案失敗: ${e.message}")
            }
        }
    }

    /**
     * 儲存配置檔案
     */
    private fun saveConfig() {
        try {
            FileOutputStream(configFile).use { output ->
                properties.store(output, "Stream-rec 主播配置檔案 - 自動生成，請勿手動修改格式")
            }
        } catch (e: Exception) {
            println("儲存配置檔案失敗: ${e.message}")
        }
    }

    /**
     * 從配置檔案載入主播清單
     */
    fun loadStreamers(): List<StreamerConfig> {
        val streamers = mutableListOf<StreamerConfig>()
        val streamerIds = mutableSetOf<String>()

        // 找出所有主播 ID
        properties.keys.forEach { key ->
            val keyStr = key.toString()
            if (keyStr.contains(".")) {
                val id = keyStr.substringBefore(".")
                streamerIds.add(id)
            }
        }

        // 為每個主播 ID 建立配置
        streamerIds.forEach { id ->
            val name = properties.getProperty("$id.name")
            val url = properties.getProperty("$id.url")
            val platformStr = properties.getProperty("$id.platform")
            val enabled = properties.getProperty("$id.enabled", "true").toBoolean()

            if (name != null && url != null && platformStr != null) {
                try {
                    val platform = StreamingPlatform.valueOf(platformStr.uppercase())
                    streamers.add(StreamerConfig(id, name, url, platform, enabled))
                } catch (e: IllegalArgumentException) {
                    println("未知的平台類型: $platformStr，跳過主播 $name")
                }
            }
        }

        return streamers
    }

    /**
     * 儲存主播清單到配置檔案
     */
    fun saveStreamers(streamers: List<StreamerConfig>) {
        // 清除現有的主播配置
        val keysToRemove = properties.keys.filter { key ->
            val keyStr = key.toString()
            keyStr.contains(".") && (keyStr.endsWith(".name") || keyStr.endsWith(".url") || 
                                   keyStr.endsWith(".platform") || keyStr.endsWith(".enabled"))
        }
        keysToRemove.forEach { properties.remove(it) }

        // 儲存新的主播配置
        streamers.forEach { streamer ->
            properties.setProperty("${streamer.id}.name", streamer.name)
            properties.setProperty("${streamer.id}.url", streamer.url)
            properties.setProperty("${streamer.id}.platform", streamer.platform.name)
            properties.setProperty("${streamer.id}.enabled", streamer.enabled.toString())
        }

        saveConfig()
    }

    /**
     * 新增單個主播配置
     */
    fun addStreamer(streamer: StreamerConfig) {
        properties.setProperty("${streamer.id}.name", streamer.name)
        properties.setProperty("${streamer.id}.url", streamer.url)
        properties.setProperty("${streamer.id}.platform", streamer.platform.name)
        properties.setProperty("${streamer.id}.enabled", streamer.enabled.toString())
        saveConfig()
    }

    /**
     * 移除主播配置
     */
    fun removeStreamer(streamerId: String) {
        properties.remove("$streamerId.name")
        properties.remove("$streamerId.url")
        properties.remove("$streamerId.platform")
        properties.remove("$streamerId.enabled")
        saveConfig()
    }

    /**
     * 更新主播配置
     */
    fun updateStreamer(streamer: StreamerConfig) {
        addStreamer(streamer) // 直接覆蓋即可
    }

    /**
     * 檢查配置檔案是否存在
     */
    fun configExists(): Boolean = configFile.exists()

    /**
     * 從資料庫主播物件轉換為配置物件
     */
    fun fromStreamer(streamer: Streamer): StreamerConfig {
        return StreamerConfig(
            id = "streamer_${streamer.id}",
            name = streamer.name,
            url = streamer.url,
            platform = streamer.platform,
            enabled = streamer.state != github.hua0512.data.stream.StreamerState.DISABLED
        )
    }

    /**
     * 從配置物件轉換為資料庫主播物件
     */
    fun toStreamer(config: StreamerConfig): Streamer {
        return Streamer(
            name = config.name,
            url = config.url,
            platform = config.platform,
            state = if (config.enabled) github.hua0512.data.stream.StreamerState.NOT_LIVE 
                   else github.hua0512.data.stream.StreamerState.DISABLED
        )
    }
}

/**
 * 主播配置資料類別
 */
data class StreamerConfig(
    val id: String,
    val name: String,
    val url: String,
    val platform: StreamingPlatform,
    val enabled: Boolean = true
)
