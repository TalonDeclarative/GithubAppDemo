package com.github.client.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.client.domain.model.Repository
import com.github.client.domain.usecase.CheckAuthStatusUseCase
import com.github.client.domain.usecase.GetTrendingRepositoriesUseCase
import com.github.client.domain.usecase.RepositoriesResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 首页视图模型
 * 管理趋势仓库列表的加载和状态
 */
class HomeViewModel(
    /**
     * 获取趋势仓库列表的用例
     */
    private val getTrendingRepositoriesUseCase: GetTrendingRepositoriesUseCase,
    /**
     * 检查认证状态的用例
     */
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase
) : ViewModel() {

    /**
     * 主页UI状态的可变StateFlow，内部使用
     */
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    
    /**
     * 主页UI状态的公开StateFlow，供Compose UI观察
     */
    val uiState: StateFlow<HomeUiState> = _uiState

    /**
     * 刷新状态的可变StateFlow，内部使用
     */
    private val _isRefreshing = MutableStateFlow(false)
    
    /**
     * 刷新状态的公开StateFlow，供Compose UI观察
     */
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    /**
     * 加载更多状态的可变StateFlow，内部使用
     */
    private val _isLoadingMore = MutableStateFlow(false)
    
    /**
     * 加载更多状态的公开StateFlow，供Compose UI观察
     */
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore

    /**
     * 登录状态的可变StateFlow，内部使用
     */
    private val _isLoggedIn = MutableStateFlow(false)
    
    /**
     * 登录状态的公开StateFlow，供Compose UI观察
     */
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    /**
     * 当前加载的页码
     */
    private var currentPage = 1
    
    /**
     * 仓库列表的可变列表，用于存储加载的数据
     */
    private val repositoriesList = mutableListOf<Repository>()
    
    /**
     * 是否有更多数据可供加载
     */
    private var hasMoreData = true

    /**
     * 初始化时加载趋势仓库列表并检查认证状态
     */
    init {
        loadTrendingRepositories(initialLoad = true)
        checkAuthStatus()
    }

    /**
     * 检查用户的认证状态
     */
    private fun checkAuthStatus() {
        viewModelScope.launch {
            checkAuthStatusUseCase().collectLatest { isAuthenticated ->
                _isLoggedIn.value = isAuthenticated
            }
        }
    }

    /**
     * 加载趋势仓库列表
     * @param initialLoad 是否为初始加载
     * @param refresh 是否为刷新操作
     */
    fun loadTrendingRepositories(initialLoad: Boolean = false, refresh: Boolean = false) {
        // 防止重复加载
        if ((!initialLoad && !refresh && _isLoadingMore.value) ||
            (refresh && _isRefreshing.value)) {
            return
        }

        if (initialLoad) {
            _uiState.value = HomeUiState.Loading
            currentPage = 1
            repositoriesList.clear()
        } else if (refresh) {
            _isRefreshing.value = true
            currentPage = 1
        } else {
            if (!hasMoreData) return
            _isLoadingMore.value = true
        }

        viewModelScope.launch {
            getTrendingRepositoriesUseCase(currentPage)
                .catch { e ->
                    Log.e("HomeViewModel", "Error loading trending: ${e.message}", e)

                    if (initialLoad) {
                        _uiState.value = HomeUiState.Error(e.localizedMessage ?: "Unknown error occurred")
                    } else if (refresh) {
                        _isRefreshing.value = false
                    } else {
                        _isLoadingMore.value = false
                    }
                }
                .collectLatest { result ->
                    if (initialLoad) {
                        handleInitialLoad(result)
                    } else if (refresh) {
                        handleRefresh(result)
                    } else {
                        handleLoadMore(result)
                    }
                }
        }
    }

    /**
     * 处理初始加载结果
     * @param result 仓库列表结果
     */
    private fun handleInitialLoad(result: RepositoriesResult) {
        repositoriesList.clear()
        repositoriesList.addAll(result.repositories)
        hasMoreData = result.hasMoreData

        if (repositoriesList.isEmpty()) {
            _uiState.value = HomeUiState.Empty
        } else {
            _uiState.value = HomeUiState.Success(repositoriesList.toList(), hasMoreData)
        }

        if (result.hasMoreData) currentPage++
    }

    /**
     * 处理刷新结果
     * @param result 仓库列表结果
     */
    private fun handleRefresh(result: RepositoriesResult) {
        _isRefreshing.value = false

        repositoriesList.clear()
        repositoriesList.addAll(result.repositories)
        hasMoreData = result.hasMoreData

        if (repositoriesList.isEmpty()) {
            _uiState.value = HomeUiState.Empty
        } else {
            _uiState.value = HomeUiState.Success(repositoriesList.toList(), hasMoreData)
        }

        if (result.hasMoreData) currentPage++
    }

    /**
     * 处理加载更多结果
     * @param result 仓库列表结果
     */
    private fun handleLoadMore(result: RepositoriesResult) {
        _isLoadingMore.value = false

        repositoriesList.addAll(result.repositories)
        hasMoreData = result.hasMoreData

        // 更新现有的Success状态，保持列表可见
        if (repositoriesList.isNotEmpty()) {
            _uiState.value = HomeUiState.Success(repositoriesList.toList(), hasMoreData)
        }

        if (result.hasMoreData) currentPage++
    }

    /**
     * 加载下一页数据
     * 如果当前不在加载中且有更多数据，则加载下一页
     */
    fun loadNextPage() {
        if (!_isLoadingMore.value && hasMoreData) {
            loadTrendingRepositories(initialLoad = false, refresh = false)
        }
    }

    /**
     * 刷新仓库列表
     * 重新从第一页加载数据
     */
    fun refresh() {
        loadTrendingRepositories(initialLoad = false, refresh = true)
    }
}

/**
 * 首页界面的状态密封类
 * 定义了首页界面可能的所有状态
 */
sealed class HomeUiState {
    /**
     * 加载状态，表示正在加载仓库列表
     */
    data object Loading : HomeUiState()
    
    /**
     * 空状态，表示没有数据
     */
    data object Empty : HomeUiState()
    
    /**
     * 成功状态，表示仓库列表加载成功
     * @property repositories 仓库列表
     * @property hasMoreData 是否有更多数据可供加载
     */
    data class Success(val repositories: List<Repository>, val hasMoreData: Boolean) : HomeUiState()
    
    /**
     * 错误状态，表示在加载过程中出现错误
     * @property message 错误信息
     */
    data class Error(val message: String) : HomeUiState()
}
