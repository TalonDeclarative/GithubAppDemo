package com.github.client.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.client.data.local.MMKVManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.util.Locale

class LanguageViewModel(private val context: Context) : ViewModel() {
    
    // 语言设置的键
    private val LANGUAGE_KEY = "language"
    private val MMKV_ID = "language_preferences"
    
    // 支持的语言列表
    val supportedLanguages = listOf(
        Pair("system", "跟随系统"),
        Pair("en", "English"),
        Pair("zh", "中文")
    )
    
    // 语言设置的Flow，默认跟随系统
    val language: Flow<String> = flow {
        val lang = MMKVManager.getMMKV(MMKV_ID).getString(LANGUAGE_KEY, "system") ?: "system"
        emit(lang)
    }
    
    // 当前语言值，用于在组件中直接访问
    var currentLanguage by mutableStateOf("system")
        private set
    
    init {
        // 初始化时加载语言设置
        viewModelScope.launch {
            language.collect {
                currentLanguage = it
            }
        }
    }
    
    // 切换语言
    fun setLanguage(languageCode: String) {
        viewModelScope.launch {
            MMKVManager.getMMKV(MMKV_ID).putString(LANGUAGE_KEY, languageCode)
            currentLanguage = languageCode
        }
    }
    
    // 获取当前系统语言
    fun getSystemLanguage(): String {
        val locale = context.resources.configuration.locales[0]
        return locale.language
    }
    
    // 检查当前应用语言是否为中文
    fun isChineseLanguage(): Boolean {
        return currentLanguage == "zh" || (currentLanguage == "system" && getSystemLanguage() == "zh")
    }
}