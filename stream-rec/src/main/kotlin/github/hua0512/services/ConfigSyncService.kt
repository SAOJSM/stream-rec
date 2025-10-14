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

package github.hua0512.services

import github.hua0512.repo.StreamerRepository
import github.hua0512.utils.IniConfigManager
import github.hua0512.utils.logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 配置同步服務，負責同步 INI 配置檔案和資料庫中的主播資料
 * @author hua0512
 * @date : 2025/1/14 12:30
 */
class ConfigSyncService(
    private val streamerRepository: StreamerRepository,
    private val iniConfigManager: IniConfigManager = IniConfigManager()
) {

    companion object {
        private val logger = logger<ConfigSyncService>()
    }

    /**
     * 同步配置檔案和資料庫
     * 優先順序：INI 配置檔案 > 資料庫
     */
    suspend fun syncConfigurations() = withContext(Dispatchers.IO) {
        try {
            if (iniConfigManager.configExists()) {
                // 如果 INI 配置檔案存在，從檔案載入並同步到資料庫
                syncFromIniToDatabase()
            } else {
                // 如果 INI 配置檔案不存在，從資料庫匯出到檔案
                syncFromDatabaseToIni()
            }
        } catch (e: Exception) {
            logger.error("配置同步失敗", e)
        }
    }

    /**
     * 從 INI 配置檔案同步到資料庫
     */
    private suspend fun syncFromIniToDatabase() {
        logger.info("從 INI 配置檔案同步主播資料到資料庫")
        
        val configStreamers = iniConfigManager.loadStreamers()
        logger.info("從配置檔案載入了 ${configStreamers.size} 個主播")

        val existingStreamers = streamerRepository.getStreamers()
        val existingUrls = existingStreamers.map { it.url }.toSet()

        var addedCount = 0
        var updatedCount = 0

        configStreamers.forEach { config ->
            val streamer = iniConfigManager.toStreamer(config)
            
            val existingStreamer = existingStreamers.find { it.url == streamer.url }
            if (existingStreamer != null) {
                // 更新現有主播
                val updatedStreamer = existingStreamer.copy(
                    name = streamer.name,
                    platform = streamer.platform,
                    state = streamer.state
                )
                if (streamerRepository.update(updatedStreamer)) {
                    updatedCount++
                    logger.debug("更新主播: ${streamer.name}")
                }
            } else {
                // 新增主播
                streamerRepository.save(streamer)
                addedCount++
                logger.debug("新增主播: ${streamer.name}")
            }
        }

        logger.info("配置同步完成 - 新增: $addedCount, 更新: $updatedCount")
    }

    /**
     * 從資料庫同步到 INI 配置檔案
     */
    private suspend fun syncFromDatabaseToIni() {
        logger.info("從資料庫匯出主播資料到 INI 配置檔案")
        
        val streamers = streamerRepository.getStreamers()
        val configStreamers = streamers.map { iniConfigManager.fromStreamer(it) }
        
        iniConfigManager.saveStreamers(configStreamers)
        logger.info("匯出了 ${configStreamers.size} 個主播到配置檔案")
    }

    /**
     * 手動觸發從資料庫到 INI 的同步
     */
    suspend fun exportDatabaseToIni() {
        syncFromDatabaseToIni()
    }

    /**
     * 手動觸發從 INI 到資料庫的同步
     */
    suspend fun importIniToDatabase() {
        syncFromIniToDatabase()
    }

    /**
     * 新增主播時同時更新配置檔案
     */
    suspend fun addStreamerWithSync(streamer: github.hua0512.data.stream.Streamer) {
        // 先儲存到資料庫
        val savedStreamer = streamerRepository.save(streamer)
        
        // 然後更新配置檔案
        val config = iniConfigManager.fromStreamer(savedStreamer)
        iniConfigManager.addStreamer(config)
        
        logger.info("新增主播並同步配置: ${streamer.name}")
    }

    /**
     * 更新主播時同時更新配置檔案
     */
    suspend fun updateStreamerWithSync(streamer: github.hua0512.data.stream.Streamer) {
        // 先更新資料庫
        if (streamerRepository.update(streamer)) {
            // 然後更新配置檔案
            val config = iniConfigManager.fromStreamer(streamer)
            iniConfigManager.updateStreamer(config)
            
            logger.info("更新主播並同步配置: ${streamer.name}")
        }
    }

    /**
     * 刪除主播時同時更新配置檔案
     */
    suspend fun deleteStreamerWithSync(streamer: github.hua0512.data.stream.Streamer) {
        // 先從資料庫刪除
        if (streamerRepository.delete(streamer)) {
            // 然後從配置檔案刪除
            val streamerId = "streamer_${streamer.id}"
            iniConfigManager.removeStreamer(streamerId)
            
            logger.info("刪除主播並同步配置: ${streamer.name}")
        }
    }
}
