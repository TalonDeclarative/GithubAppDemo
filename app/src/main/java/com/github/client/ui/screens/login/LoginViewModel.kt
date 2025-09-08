package com.github.client.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.client.BuildConfig
import com.github.client.domain.usecase.CheckAuthStatusUseCase
import com.github.client.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 登录视图模型
 * 管理GitHub登录流程和状态
 */
class LoginViewModel(
    /**
     * 检查认证状态的用例
     */
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase,
    /**
     * 登出用例
     */
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    /**
     * 登录UI状态的可变StateFlow，内部使用
     */
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Loading)
    
    /**
     * 登录UI状态的公开StateFlow，供Compose UI观察
     */
    val uiState: StateFlow<LoginUiState> = _uiState

    /**
     * 初始化时检查用户的认证状态
     */
    init {
        checkAuthStatus()
    }

    /**
     * 检查用户的GitHub认证状态
     * 更新uiState为对应的认证状态
     */
    fun checkAuthStatus() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading

            checkAuthStatusUseCase()
                .catch {
                    _uiState.value = LoginUiState.NotAuthenticated
                }
                .collectLatest { isAuthenticated ->
                    _uiState.value = if (isAuthenticated) {
                        LoginUiState.Authenticated
                    } else {
                        LoginUiState.NotAuthenticated
                    }
                }
        }
    }

    /**
     * 执行用户登出操作
     * 成功后更新uiState为NotAuthenticated，失败则显示错误信息
     */
    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
                .catch { e ->
                    _uiState.value = LoginUiState.Error(e.localizedMessage ?: "Error logging out")
                }
                .collectLatest { success ->
                    if (success) {
                        _uiState.value = LoginUiState.NotAuthenticated
                    } else {
                        _uiState.value = LoginUiState.Error("Failed to logout")
                    }
                }
        }
    }

    /**
     * 获取GitHub OAuth认证URL
     * @return GitHub OAuth授权页面的URL字符串
     */
    fun getAuthUrl(): String {
        val scopes = "repo,user"
        return "https://github.com/login/oauth/authorize" +
                "?client_id=${BuildConfig.GITHUB_CLIENT_ID}" +
                "&scope=$scopes" +
                "&redirect_uri=${BuildConfig.GITHUB_CALLBACK_URL}"
    }
}

/**
 * 登录界面的状态密封类
 * 定义了登录界面可能的所有状态
 */
sealed class LoginUiState {
    /**
     * 加载状态，表示正在检查或处理认证
     */
    data object Loading : LoginUiState()
    
    /**
     * 已认证状态，表示用户已成功登录
     */
    data object Authenticated : LoginUiState()
    
    /**
     * 未认证状态，表示用户未登录或已登出
     */
    data object NotAuthenticated : LoginUiState()
    
    /**
     * 错误状态，表示在认证过程中出现错误
     * @property message 错误信息
     */
    data class Error(val message: String) : LoginUiState()
}