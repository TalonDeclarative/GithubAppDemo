package com.github.client.ui

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.github.client.BuildConfig
import com.github.client.data.local.MMKVManager
import com.github.client.ui.navigation.AppNavigation
import com.github.client.ui.theme.GitHubClientTheme
import com.github.client.ui.theme.ThemeViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.Locale

/**
 * 应用程序的主Activity
 * 负责初始化应用环境、设置UI、处理网络状态变化和OAuth回调
 */
class MainActivity : ComponentActivity() {

    /**
     * 主视图模型，处理应用程序的核心业务逻辑
     */
    private val viewModel: MainViewModel by viewModel()
    
    /**
     * 主题视图模型，管理应用的暗/亮模式设置
     */
    private val themeViewModel: ThemeViewModel by viewModel()
    
    /**
     * 语言视图模型，管理应用的语言设置
     */
    private val languageViewModel: LanguageViewModel by viewModel()

    /**
     * 连接管理器，用于监控网络连接状态
     */
    private lateinit var connectivityManager: ConnectivityManager
    
    /**
     * 网络回调，监听网络连接变化事件
     */
    private lateinit var networkCallback: ConnectivityManager.NetworkCallback
    
    // MMKV配置
    private val LANGUAGE_KEY = "language"
    private val MMKV_ID = "language_preferences"

    /**
     * 重写attachBaseContext方法以应用语言设置
     * @param base 基础上下文
     */
    override fun attachBaseContext(base: Context) {
        val updatedContext = updateBaseContextLocale(base)
        super.attachBaseContext(updatedContext)
    }
    
    /**
     * 更新基础上下文的区域设置
     * @param context 要更新的上下文
     * @return 更新区域设置后的上下文
     */
    private fun updateBaseContextLocale(context: Context): Context {
        // 直接从MMKV读取语言设置，而不是通过ViewModel
        val languageCode = MMKVManager.getMMKV(MMKV_ID).getString(LANGUAGE_KEY, "system") ?: "system"
        val locale = if (languageCode == "system") {
            // 跟随系统语言
            Locale.getDefault()
        } else {
            Locale(languageCode)
        }
        
        val resources: Resources = context.resources
        val configuration: Configuration = resources.configuration
        configuration.setLocale(locale)
        
        return context.createConfigurationContext(configuration)
    }
    
    /**
     * 当语言设置更改时重建Activity以应用新的语言设置
     */
    fun recreateActivity() {
        recreate()
    }
    
    /**
     * Activity创建时调用的方法
     * 设置网络回调、处理意图并初始化UI内容
     * @param savedInstanceState 保存的实例状态
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
//        // 在onCreate中初始化ViewModel
//        themeViewModel = viewModel<ThemeViewModel>()
//        languageViewModel = viewModel<LanguageViewModel>()

        setupNetworkCallback()
        handleIntent(intent)

        setContent {
            val darkTheme = themeViewModel.isDarkTheme
            GitHubClientTheme(darkTheme = darkTheme) {
                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                viewModel.networkAvailable.observe(this) { isAvailable ->
            if (!isAvailable) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Network unavailable. Some features may not work."
                    )
                }
            }
        }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(snackbarHostState = snackbarHostState)
                }
            }
        }
    }

    /**
     * 当接收到新的Intent时调用
     * @param intent 新收到的Intent
     */
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    /**
     * 处理接收到的Intent，特别是OAuth回调
     * @param intent 要处理的Intent
     */
    private fun handleIntent(intent: Intent?) {
        val callbackUrl = BuildConfig.GITHUB_CALLBACK_URL
        // 解析callbackUrl以获取scheme和host
        val parsedCallbackUri = android.net.Uri.parse(callbackUrl)
        val expectedScheme = parsedCallbackUri.scheme
        val expectedHost = parsedCallbackUri.host
        Log.d("MainActivity", "Expected scheme: $expectedScheme, Expected host: $expectedHost")
        Log.d("MainActivity", "handleIntent: $intent")

        intent?.data?.let { uri ->
            // 使用解析出的scheme和host进行对比
            if (uri.scheme == expectedScheme && uri.host == expectedHost) {
                val code = uri.getQueryParameter("code")
                if (code != null) {
                    Log.d("MainActivity", "OAuth code received: $code")
                    viewModel.handleOAuthCode(code)
                } else {
                    val error = uri.getQueryParameter("error")
                    Log.e("MainActivity", "OAuth error: $error")
                }
            }
        }
    }

    /**
     * 设置网络连接状态监听
     */
    private fun setupNetworkCallback() {
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            /**
             * 当网络连接可用时调用
             * @param network 可用的网络
             */
            override fun onAvailable(network: Network) {
                viewModel.setNetworkAvailability(true)
            }

            /**
             * 当网络连接丢失时调用
             * @param network 丢失的网络
             */
            override fun onLost(network: Network) {
                viewModel.setNetworkAvailability(false)
            }
        }

        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
    }

    /**
     * Activity销毁时调用
     * 注销网络回调以防止内存泄漏
     */
    override fun onDestroy() {
        super.onDestroy()
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}
