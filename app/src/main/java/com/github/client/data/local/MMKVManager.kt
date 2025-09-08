package com.github.client.data.local

import android.content.Context
import com.tencent.mmkv.MMKV

/**
 * MMKV管理器类，用于集中管理MMKV的初始化和使用
 */
object MMKVManager {
    // MMKV实例
    private lateinit var mmkv: MMKV

    /**
     * 初始化MMKV
     */
    fun initialize(context: Context) {
        MMKV.initialize(context)
        mmkv = MMKV.defaultMMKV()
    }

    /**
     * 获取默认的MMKV实例
     */
    fun getMMKV(): MMKV {
        if (!::mmkv.isInitialized) {
            throw IllegalStateException("MMKVManager not initialized")
        }
        return mmkv
    }

    /**
     * 获取指定ID的MMKV实例
     */
    fun getMMKV(id: String): MMKV {
        return MMKV.mmkvWithID(id)
    }

    // 以下是常用的工具方法

    fun putString(key: String, value: String?) {
        getMMKV().encode(key, value)
    }

    fun getString(key: String, defaultValue: String? = null): String? {
        return getMMKV().decodeString(key, defaultValue)
    }

    fun putInt(key: String, value: Int) {
        getMMKV().encode(key, value)
    }

    fun getInt(key: String, defaultValue: Int = 0): Int {
        return getMMKV().decodeInt(key, defaultValue)
    }

    fun putBoolean(key: String, value: Boolean) {
        getMMKV().encode(key, value)
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return getMMKV().decodeBool(key, defaultValue)
    }

    fun putLong(key: String, value: Long) {
        getMMKV().encode(key, value)
    }

    fun getLong(key: String, defaultValue: Long = 0L): Long {
        return getMMKV().decodeLong(key, defaultValue)
    }

    fun putFloat(key: String, value: Float) {
        getMMKV().encode(key, value)
    }

    fun getFloat(key: String, defaultValue: Float = 0f): Float {
        return getMMKV().decodeFloat(key, defaultValue)
    }

    fun putDouble(key: String, value: Double) {
        getMMKV().encode(key, value)
    }

    fun getDouble(key: String, defaultValue: Double = 0.0): Double {
        return getMMKV().decodeDouble(key, defaultValue)
    }

    fun remove(key: String) {
        getMMKV().removeValueForKey(key)
    }

    fun clearAll() {
        getMMKV().clearAll()
    }
}