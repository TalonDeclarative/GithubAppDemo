package com.github.client.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AuthPreferences {

    companion object {
        private const val ACCESS_TOKEN = "access_token"
        private const val USER_NAME = "user_name"
        private const val MMKV_ID = "auth_preferences"
    }

    fun getAccessToken(): Flow<String?> {
        return flow {
            emit(MMKVManager.getMMKV(MMKV_ID).getString(ACCESS_TOKEN, null))
        }
    }

    fun getUserName(): Flow<String?> {
        return flow {
            emit(MMKVManager.getMMKV(MMKV_ID).getString(USER_NAME, null))
        }
    }

    suspend fun saveAuthInfo(accessToken: String, userName: String) {
        MMKVManager.getMMKV(MMKV_ID).apply {
            encode(ACCESS_TOKEN, accessToken)
            encode(USER_NAME, userName)
        }
    }

    suspend fun clearAuthInfo() {
        MMKVManager.getMMKV(MMKV_ID).apply {
            removeValueForKey(ACCESS_TOKEN)
            removeValueForKey(USER_NAME)
        }
    }
}
