package com.github.client.ui.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.github.client.R
import com.github.client.ui.AuthViewModel
import com.github.client.ui.LanguageViewModel
import com.github.client.ui.components.ErrorView
import com.github.client.ui.components.LoadingView
import com.github.client.ui.components.RepositoryItem
import com.github.client.ui.theme.ThemeViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
/**
 * 用户个人资料屏幕
 * 显示用户信息、仓库列表以及提供语言和主题设置功能
 *
 * @param navigateToRepositoryDetails 导航到仓库详情页的函数
 * @param navigateToLogin 导航到登录页的函数
 * @param navigateBack 返回上一页的函数
 * @param authViewModel 认证视图模型，默认使用koinViewModel
 * @param viewModel 个人资料视图模型，默认使用koinViewModel
 * @param themeViewModel 主题视图模型，默认使用koinViewModel
 * @param languageViewModel 语言视图模型，默认使用koinViewModel
 */
fun ProfileScreen(
    /** 导航到仓库详情页的函数，接收仓库所有者和仓库名 */
    navigateToRepositoryDetails: (owner: String, repo: String) -> Unit,
    /** 导航到登录页的函数 */
    navigateToLogin: () -> Unit,
    /** 返回上一页的函数 */
    navigateBack: () -> Unit,
    /** 认证视图模型，管理登录状态 */
    authViewModel: AuthViewModel = koinViewModel(),
    /** 个人资料视图模型，管理用户资料数据 */
    viewModel: ProfileViewModel = koinViewModel(),
    /** 主题视图模型，管理应用主题 */
    themeViewModel: ThemeViewModel = koinViewModel(),
    /** 语言视图模型，管理应用语言 */
    languageViewModel: LanguageViewModel = koinViewModel()
) {
    /** 个人资料界面状态 */
    val uiState by viewModel.uiState.collectAsState()
    /** 当前上下文 */
    val context = LocalContext.current
    /** 用户登录状态 */
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    /** 协程作用域 */
    val coroutineScope = rememberCoroutineScope()

    /**
     * 初始化时加载用户资料
     */
    LaunchedEffect(key1 = Unit) {
        viewModel.loadUserProfile()
    }

    /**
     * 监听UI状态变化，如果是登出状态则导航到登录页
     */
    LaunchedEffect(key1 = uiState) {
        if (uiState is ProfileUiState.LoggedOut) {
            navigateToLogin()
        }
    }

    /**
     * 监听登录状态变化，如果未登录则导航到登录页
     */
    LaunchedEffect(key1 = isLoggedIn) {
        if (!isLoggedIn) {
            navigateToLogin()
        }
    }

    /**
     * 控制退出登录对话框的显示状态
     */
    val showLogoutDialog = remember { mutableStateOf(false) }
    
    /**
     * 控制语言选择对话框的显示状态
     */
    val showLanguageDialog = remember { mutableStateOf(false) }

    if (showLogoutDialog.value) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog.value = false },
                title = { Text(stringResource(R.string.logout_dialog_title)) },
                text = { Text(stringResource(R.string.logout_dialog_message)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog.value = false
                            viewModel.logout()
                        }
                    ) {
                        Text(stringResource(R.string.logout_button))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showLogoutDialog.value = false }
                    ) {
                        Text(stringResource(R.string.cancel_button))
                    }
                }
            )
        }
    
    // 语言选择对话框
    if (showLanguageDialog.value) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog.value = false },
            title = { Text(stringResource(R.string.select_language)) },
            text = {
                Column {
                    languageViewModel.supportedLanguages.forEach { (code, displayName) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    languageViewModel.setLanguage(code)
                                    // 选中语言时不立即关闭对话框，让用户可以通过确认按钮确认
                                }
                        ) {
                            RadioButton(
                                selected = languageViewModel.currentLanguage == code,
                                onClick = {
                                    languageViewModel.setLanguage(code)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(displayName)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLanguageDialog.value = false
                        // 重新创建Activity以应用新语言
                        // val mainActivity = LocalContext.current as? androidx.appcompat.app.AppCompatActivity
                        // mainActivity?.recreate()
                    }
                ) {
                    Text(stringResource(R.string.confirm_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLanguageDialog.value = false }
                ) {
                    Text(stringResource(R.string.cancel_button))
                }
            }
        )
    }

    Scaffold(
        topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.profile_title)) },
                    navigationIcon = {
                        IconButton(onClick = navigateBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = stringResource(R.string.back_icon_description)
                            )
                        }
                    },
                    actions = {
                        // 语言切换按钮
                        IconButton(onClick = { showLanguageDialog.value = true }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = stringResource(R.string.language_icon_description)
                            )
                        }
                        // 主题切换按钮
                        IconButton(onClick = { themeViewModel.toggleTheme() }) {
                            Image(
                                painter = painterResource(
                                    id = if (themeViewModel.isDarkTheme) R.drawable.img_light_mode else R.drawable.img_night_mode
                                ),
                                contentDescription = if (themeViewModel.isDarkTheme) stringResource(R.string.switch_to_light_mode) else stringResource(R.string.switch_to_dark_mode),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        // 退出登录按钮
                        IconButton(onClick = { showLogoutDialog.value = true }) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "登出"
                            )
                        }
                    }
                )
            }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is ProfileUiState.Loading -> {
                    LoadingView()
                }

                is ProfileUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            UserProfileHeader(
                                user = state.user,
                                onOpenGitHub = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(state.user.htmlUrl))
                                    context.startActivity(intent)
                                }
                            )

                            Divider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

                            Text(
                                text = stringResource(R.string.repositories_title),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        items(state.repositories) { repo ->
                            RepositoryItem(
                                repository = repo,
                                onClick = {
                                    navigateToRepositoryDetails(repo.owner.login, repo.name)
                                }
                            )
                        }

                        if (state.hasMoreRepos) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    LaunchedEffect(Unit) {
                                        viewModel.loadMoreRepositories()
                                    }
                                }
                            }
                        }
                    }
                }

                is ProfileUiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.loadUserProfile() }
                    )
                }

                is ProfileUiState.LoggedOut -> {
                }
            }
        }
    }
}

@Composable
/**
 * 用户个人资料头部组件
 * 显示用户头像、用户名和GitHub链接按钮
 *
 * @param user 用户信息对象
 * @param onOpenGitHub 打开GitHub个人主页的回调函数
 */
fun UserProfileHeader(
    /** 用户信息对象，包含头像、用户名等信息 */
    user: com.github.client.domain.model.User,
    /** 打开GitHub个人主页的回调函数 */
    onOpenGitHub: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = user.avatarUrl,
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = user.login,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(onClick = onOpenGitHub) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.view_on_github))
            }
    }
}