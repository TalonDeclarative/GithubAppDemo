package com.github.client.ui.screens.login

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.client.R
import com.github.client.ui.components.LoadingView
import org.koin.androidx.compose.koinViewModel

/**
 * GitHub登录界面
 * 提供用户登录到GitHub的入口，处理不同的登录状态显示
 *
 * @param navigateToProfile 登录成功后导航到个人资料页面的回调
 * @param navigateBack 返回上一页的回调
 * @param viewModel 登录视图模型，默认为通过koinViewModel()获取的实例
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    /**
     * 登录成功后导航到个人资料页面的函数
     */
    navigateToProfile: () -> Unit,
    /**
     * 返回上一页的函数
     */
    navigateBack: () -> Unit,
    /**
     * 登录视图模型，管理登录状态和登录流程
     */
    viewModel: LoginViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    /**
     * 监听登录状态变化，当用户认证成功时导航到个人资料页面
     */
    LaunchedEffect(key1 = uiState) {
        if (uiState is LoginUiState.Authenticated) {
            navigateToProfile()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GitHub Login") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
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
            /**
             * 根据当前的登录状态显示不同的UI内容
             */
            when (val state = uiState) {
                /**
                 * 加载状态：显示加载指示器
                 */
                is LoginUiState.Loading -> {
                    LoadingView()
                }

                /**
                 * 未认证状态：显示登录界面，包括Logo、欢迎信息和登录按钮
                 */
                is LoginUiState.NotAuthenticated -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.github_logo),
                            contentDescription = null,
                            modifier = Modifier.size(120.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Welcome to GitHub Client",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Sign in with your GitHub account to access your repositories, create issues, and more.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                val intent =
                                    Intent(Intent.ACTION_VIEW, Uri.parse(viewModel.getAuthUrl()))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp)
                        ) {
                            Text("Sign in with GitHub")
                        }
                    }
                }

                /**
                 * 已认证状态：此状态下通常会通过LaunchedEffect自动导航到个人资料页面
                 */
                is LoginUiState.Authenticated -> {
                }

                /**
                 * 错误状态：显示错误信息和重试按钮
                 */
                is LoginUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.checkAuthStatus() }
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}