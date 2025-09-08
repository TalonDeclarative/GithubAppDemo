package com.github.client.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.client.domain.model.Repository
import com.github.client.domain.model.User
import com.github.client.domain.usecase.GetUserProfileUseCase
import com.github.client.domain.usecase.GetUserRepositoriesUseCase
import com.github.client.ui.AuthViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 个人资料视图模型
 * 管理用户个人资料数据的加载和状态
 */
class ProfileViewModel(
    /**
     * 获取用户个人资料的用例
     */
    private val getUserProfileUseCase: GetUserProfileUseCase,
    /**
     * 获取用户仓库列表的用例
     */
    private val getUserRepositoriesUseCase: GetUserRepositoriesUseCase,
    /**
     * 认证视图模型
     */
    private val authViewModel: AuthViewModel
) : ViewModel() {

    /**
     * 个人资料UI状态的可变StateFlow，内部使用
     */
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    
    /**
     * 个人资料UI状态的公开StateFlow，供Compose UI观察
     */
    val uiState: StateFlow<ProfileUiState> = _uiState

    /**
     * 当前加载的仓库页数
     */
    private var currentPage = 1

    /**
     * 加载用户个人资料
     * 成功后会继续加载用户的仓库列表
     */
    fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            try {
                val user = getUserProfileUseCase().collectLatest { user ->
                    loadUserRepositories(user)
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(e.localizedMessage ?: "Unknown error occurred")
            }
        }
    }

    /**
     * 加载用户的仓库列表
     * @param user 用户信息对象
     * @param page 要加载的页码，默认为1
     */
    private fun loadUserRepositories(user: User, page: Int = 1) {
        viewModelScope.launch {
            getUserRepositoriesUseCase(page)
                .catch { e ->
                    _uiState.value = ProfileUiState.Error(e.localizedMessage ?: "Unknown error occurred")
                }
                .collectLatest { repositories ->
                    val currentRepos = if (page == 1) emptyList() else
                        (_uiState.value as? ProfileUiState.Success)?.repositories ?: emptyList()

                    val newList = currentRepos + repositories

                    _uiState.value = ProfileUiState.Success(
                        user = user,
                        repositories = newList,
                        hasMoreRepos = repositories.isNotEmpty()
                    )
                }
        }
    }

    /**
     * 加载更多仓库列表
     * 如果当前有更多仓库可用，则增加页码并加载下一页
     */
    fun loadMoreRepositories() {
        val currentState = _uiState.value
        if (currentState is ProfileUiState.Success && currentState.hasMoreRepos) {
            currentPage++
            loadUserRepositories(currentState.user, currentPage)
        }
    }

    /**
     * 执行用户登出操作
     * 成功后更新uiState为LoggedOut状态
     */
    fun logout() {
        viewModelScope.launch {
            try {
                authViewModel.logout()
                _uiState.value = ProfileUiState.LoggedOut
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(e.localizedMessage ?: "Error logging out")
            }
        }
    }
}

/**
 * 个人资料界面的状态密封类
 * 定义了个人资料界面可能的所有状态
 */
sealed class ProfileUiState {
    /**
     * 加载状态，表示正在加载个人资料或仓库列表
     */
    data object Loading : ProfileUiState()
    
    /**
     * 成功状态，表示个人资料和仓库列表加载成功
     * @property user 用户信息
     * @property repositories 仓库列表
     * @property hasMoreRepos 是否有更多仓库可供加载
     */
    data class Success(
        val user: User,
        val repositories: List<Repository>,
        val hasMoreRepos: Boolean
    ) : ProfileUiState()
    
    /**
     * 登出状态，表示用户已登出
     */
    data object LoggedOut : ProfileUiState()
    
    /**
     * 错误状态，表示在加载过程中出现错误
     * @property message 错误信息
     */
    data class Error(val message: String) : ProfileUiState()
}