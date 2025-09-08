package com.github.client.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.client.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * 应用程序的主视图模型
 * 管理网络连接状态并处理OAuth登录流程
 */
class MainViewModel(
    /**
     * 登录用例，用于处理OAuth认证流程
     */
    private val loginUseCase: LoginUseCase,
    /**
     * 应用程序实例，用于显示Toast消息
     */
    private val application: Application
) : ViewModel() {

    /**
     * 网络可用性的可变LiveData，内部使用
     */
    private val _networkAvailable = MutableLiveData<Boolean>(true)
    
    /**
     * 网络可用性的公开LiveData，供外部观察
     */
    val networkAvailable: LiveData<Boolean> = _networkAvailable

    /**
     * 设置网络连接可用性状态
     * @param isAvailable 网络是否可用
     */
    fun setNetworkAvailability(isAvailable: Boolean) {
        _networkAvailable.postValue(isAvailable)
    }

    /**
     * 处理从GitHub OAuth回调中获取的授权码
     * @param code GitHub OAuth授权码
     */
    fun handleOAuthCode(code: String) {
        viewModelScope.launch {
            loginUseCase(code).catch { e ->
                e.printStackTrace()
            }.collect { success ->
                Toast.makeText(
                    application,
                    if (success) "Login Success" else "Login Failed", Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
