package com.second.hand.util

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// 创建全局 DataStore 实例
private val Context.dataStore by preferencesDataStore("local_store")

object LocalStore {
    private lateinit var appContext: Context
    fun init(application: Application) {
        appContext = application.applicationContext
    }

    private fun <T> put(key: Preferences.Key<T>, value: T) {
        CoroutineScope(Dispatchers.IO).launch {
            appContext.dataStore.edit { prefs ->
                prefs[key] = value
            }
        }
    }

    fun putString(key: String, value: String) =
        put(stringPreferencesKey(key), value)

    fun putInt(key: String, value: Int) =
        put(intPreferencesKey(key), value)

    fun putBoolean(key: String, value: Boolean) =
        put(booleanPreferencesKey(key), value)

    /** 异步读取（Flow） **/
    fun getString(key: String, default: String = ""): Flow<String> =
        appContext.dataStore.data.catch { emit(emptyPreferences()) }
            .map { it[stringPreferencesKey(key)] ?: default }

    fun getInt(key: String, default: Int = 0): Flow<Int> =
        appContext.dataStore.data.catch { emit(emptyPreferences()) }
            .map { it[intPreferencesKey(key)] ?: default }

    fun getBoolean(key: String, default: Boolean = false): Flow<Boolean> =
        appContext.dataStore.data.catch { emit(emptyPreferences()) }
            .map { it[booleanPreferencesKey(key)] ?: default }

    /** 同步读取（阻塞当前线程） **/
    fun getStringSync(key: String, default: String = ""): String = runBlocking {
        appContext.dataStore.data.first()[stringPreferencesKey(key)] ?: default
    }

    fun getIntSync(key: String, default: Int = 0): Int = runBlocking {
        appContext.dataStore.data.first()[intPreferencesKey(key)] ?: default
    }

    fun getBooleanSync(key: String, default: Boolean = false): Boolean = runBlocking {
        appContext.dataStore.data.first()[booleanPreferencesKey(key)] ?: default
    }
}

/**
 * 笨本地缓存的KEY
 */
object Count {
    /**
     * 登录令牌
     */
    const val TOKEN = "TOKEN"

    /**
     * 是否查看隐私政策
     */
    const val IS_PRIVACY_POLICY = "IsPrivacyPolicy"

    /**
     * 是否登陆
     */
    const val IS_LOGIN = "IS_LOGIN"
}

