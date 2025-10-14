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

import github.hua0512.data.stream.StreamingPlatform
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant

/**
 * Cookie 管理器，用於儲存和管理各平台的 Cookie
 * @author hua0512
 * @date : 2025/1/14 14:00
 */
class CookieManager(private val cookiesDir: String = "config/cookies") {

    private val cookiesDirectory = File(cookiesDir)
    private val json = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    init {
        // 確保 cookies 目錄存在
        cookiesDirectory.mkdirs()
    }

    /**
     * 儲存平台 Cookie
     */
    fun savePlatformCookies(platform: StreamingPlatform, cookies: String) {
        val cookieData = PlatformCookieData(
            platform = platform,
            cookies = cookies,
            lastUpdated = Instant.now().epochSecond
        )
        
        val fileName = "${platform.name.lowercase()}_cookies.json"
        val file = File(cookiesDirectory, fileName)
        
        try {
            file.writeText(json.encodeToString(cookieData))
            println("已儲存 ${platform.name} 平台的 Cookie 到: ${file.absolutePath}")
        } catch (e: Exception) {
            println("儲存 ${platform.name} Cookie 失敗: ${e.message}")
        }
    }

    /**
     * 載入平台 Cookie
     */
    fun loadPlatformCookies(platform: StreamingPlatform): String? {
        val fileName = "${platform.name.lowercase()}_cookies.json"
        val file = File(cookiesDirectory, fileName)
        
        if (!file.exists()) {
            return null
        }
        
        return try {
            val content = file.readText()
            val cookieData = json.decodeFromString<PlatformCookieData>(content)
            cookieData.cookies
        } catch (e: Exception) {
            println("載入 ${platform.name} Cookie 失敗: ${e.message}")
            null
        }
    }

    /**
     * 儲存原始 Cookie 字串（向後相容）
     */
    fun savePlatformCookiesRaw(platform: StreamingPlatform, cookies: String) {
        val fileName = "${platform.name.lowercase()}_cookies.txt"
        val file = File(cookiesDirectory, fileName)
        
        try {
            file.writeText(cookies)
            println("已儲存 ${platform.name} 平台的原始 Cookie 到: ${file.absolutePath}")
        } catch (e: Exception) {
            println("儲存 ${platform.name} 原始 Cookie 失敗: ${e.message}")
        }
    }

    /**
     * 載入原始 Cookie 字串（向後相容）
     */
    fun loadPlatformCookiesRaw(platform: StreamingPlatform): String? {
        val fileName = "${platform.name.lowercase()}_cookies.txt"
        val file = File(cookiesDirectory, fileName)
        
        if (!file.exists()) {
            return null
        }
        
        return try {
            file.readText().trim()
        } catch (e: Exception) {
            println("載入 ${platform.name} 原始 Cookie 失敗: ${e.message}")
            null
        }
    }

    /**
     * 獲取所有平台的 Cookie 檔案資訊
     */
    fun getAllCookieFiles(): List<CookieFileInfo> {
        val cookieFiles = mutableListOf<CookieFileInfo>()
        
        StreamingPlatform.values().forEach { platform ->
            if (platform == StreamingPlatform.UNKNOWN) return@forEach
            
            val jsonFileName = "${platform.name.lowercase()}_cookies.json"
            val txtFileName = "${platform.name.lowercase()}_cookies.txt"
            
            val jsonFile = File(cookiesDirectory, jsonFileName)
            val txtFile = File(cookiesDirectory, txtFileName)
            
            val fileInfo = CookieFileInfo(
                platform = platform,
                jsonFile = if (jsonFile.exists()) jsonFile.absolutePath else null,
                txtFile = if (txtFile.exists()) txtFile.absolutePath else null,
                lastModified = maxOf(
                    if (jsonFile.exists()) jsonFile.lastModified() else 0,
                    if (txtFile.exists()) txtFile.lastModified() else 0
                )
            )
            
            if (fileInfo.jsonFile != null || fileInfo.txtFile != null) {
                cookieFiles.add(fileInfo)
            }
        }
        
        return cookieFiles.sortedByDescending { it.lastModified }
    }

    /**
     * 刪除平台 Cookie 檔案
     */
    fun deletePlatformCookies(platform: StreamingPlatform): Boolean {
        val jsonFileName = "${platform.name.lowercase()}_cookies.json"
        val txtFileName = "${platform.name.lowercase()}_cookies.txt"
        
        val jsonFile = File(cookiesDirectory, jsonFileName)
        val txtFile = File(cookiesDirectory, txtFileName)
        
        var deleted = false
        
        if (jsonFile.exists()) {
            deleted = jsonFile.delete() || deleted
        }
        
        if (txtFile.exists()) {
            deleted = txtFile.delete() || deleted
        }
        
        return deleted
    }

    /**
     * 檢查平台是否有 Cookie 檔案
     */
    fun hasPlatformCookies(platform: StreamingPlatform): Boolean {
        val jsonFileName = "${platform.name.lowercase()}_cookies.json"
        val txtFileName = "${platform.name.lowercase()}_cookies.txt"
        
        val jsonFile = File(cookiesDirectory, jsonFileName)
        val txtFile = File(cookiesDirectory, txtFileName)
        
        return jsonFile.exists() || txtFile.exists()
    }

    /**
     * 獲取最佳的 Cookie（優先 JSON 格式，其次 TXT 格式）
     */
    fun getBestCookies(platform: StreamingPlatform): String? {
        return loadPlatformCookies(platform) ?: loadPlatformCookiesRaw(platform)
    }

    /**
     * 匯出所有 Cookie 到指定目錄
     */
    fun exportAllCookies(exportDir: String): Boolean {
        val exportDirectory = File(exportDir)
        if (!exportDirectory.exists()) {
            exportDirectory.mkdirs()
        }
        
        return try {
            cookiesDirectory.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith("_cookies.json") || file.name.endsWith("_cookies.txt"))) {
                    val targetFile = File(exportDirectory, file.name)
                    file.copyTo(targetFile, overwrite = true)
                }
            }
            true
        } catch (e: Exception) {
            println("匯出 Cookie 失敗: ${e.message}")
            false
        }
    }

    /**
     * 從指定目錄匯入 Cookie
     */
    fun importAllCookies(importDir: String): Boolean {
        val importDirectory = File(importDir)
        if (!importDirectory.exists()) {
            return false
        }
        
        return try {
            importDirectory.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith("_cookies.json") || file.name.endsWith("_cookies.txt"))) {
                    val targetFile = File(cookiesDirectory, file.name)
                    file.copyTo(targetFile, overwrite = true)
                }
            }
            true
        } catch (e: Exception) {
            println("匯入 Cookie 失敗: ${e.message}")
            false
        }
    }
}

/**
 * 平台 Cookie 資料類別
 */
@Serializable
data class PlatformCookieData(
    val platform: StreamingPlatform,
    val cookies: String,
    val lastUpdated: Long,
    val notes: String? = null
)

/**
 * Cookie 檔案資訊
 */
data class CookieFileInfo(
    val platform: StreamingPlatform,
    val jsonFile: String?,
    val txtFile: String?,
    val lastModified: Long
)
