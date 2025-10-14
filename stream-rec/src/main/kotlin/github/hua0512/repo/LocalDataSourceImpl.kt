/*
 * MIT License
 *
 * Stream-rec  https://github.com/hua0512/stream-rec
 *
 * Copyright (c) 2024 hua0512 (https://github.com/hua0512)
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

package github.hua0512.repo

import at.favre.lib.crypto.bcrypt.BCrypt
import github.hua0512.dao.config.AppConfigDao
import github.hua0512.dao.user.UserDao
import github.hua0512.data.AppConfigId
import github.hua0512.data.config.AppConfig
import github.hua0512.data.user.UserEntity
import github.hua0512.repo.LocalDataSource.Companion.DEFAULT_PASSWORD
import github.hua0512.repo.LocalDataSource.Companion.DEFAULT_PASSWORD_COST
import github.hua0512.repo.LocalDataSource.Companion.DEFAULT_ROLE
import github.hua0512.repo.LocalDataSource.Companion.DEFAULT_USER
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/**
 * Local data source implementation
 * @author hua0512
 * @date : 2024/2/18 23:55
 */
class LocalDataSourceImpl(private val dao: AppConfigDao, private val userDao: UserDao) : LocalDataSource {

  override suspend fun streamAppConfig(): Flow<AppConfig> {
    return dao.streamLatest()?.map {
      AppConfig(it)
    } ?: emptyFlow()
  }


  override suspend fun getAppConfig(): AppConfig = github.hua0512.utils.withIOContext {
    dao.getById(AppConfigId(1))?.let { AppConfig(it) } ?: AppConfig().apply {
      github.hua0512.utils.mainLogger.info("首次運行應用程式，建立預設應用程式配置")
      
      // 支援多種環境變數來設定初始密碼
      val adminPassword = System.getenv("STREAM_REC_ADMIN_PASSWORD") 
        ?: System.getenv("LOGIN_SECRET") 
        ?: DEFAULT_PASSWORD
      val userPassword = System.getenv("STREAM_REC_USER_PASSWORD") 
        ?: adminPassword // 如果沒有設定使用者密碼，使用管理員密碼
      
      // 建立管理員使用者
      val adminHashedPassword = BCrypt.withDefaults().hashToString(DEFAULT_PASSWORD_COST, adminPassword.toCharArray())
      val adminUser = UserEntity(
        0, 
        DEFAULT_USER, 
        adminHashedPassword, 
        "ADMIN", 
        isActive = true, 
        isFirstUsePassword = true, 
        isBcrypt = true
      )
      userDao.insert(adminUser)
      github.hua0512.utils.mainLogger.info("預設管理員使用者已建立: $DEFAULT_USER, 密碼: $adminPassword")
      
      // 如果設定了不同的使用者密碼，建立一般使用者
      if (userPassword != adminPassword) {
        val userHashedPassword = BCrypt.withDefaults().hashToString(DEFAULT_PASSWORD_COST, userPassword.toCharArray())
        val normalUser = UserEntity(
          0, 
          "user", 
          userHashedPassword, 
          DEFAULT_ROLE, 
          isActive = true, 
          isFirstUsePassword = true, 
          isBcrypt = true
        )
        userDao.insert(normalUser)
        github.hua0512.utils.mainLogger.info("預設一般使用者已建立: user, 密碼: $userPassword")
      }
      
      saveAppConfig(this)
    }
  }

  override fun getPath() = LocalDataSource.getDefaultPath()

  override suspend fun saveAppConfig(appConfig: AppConfig) = dao.upsert(appConfig.toEntity())
}