# GitHub 客户端应用

这是一个使用Kotlin和Jetpack Compose构建的GitHub API交互Android应用。用户可以通过该应用搜索仓库、查看仓库详情、创建Issue以及管理GitHub账户。

## 目录结构

应用采用Clean Architecture架构设计，主要分为四个核心层次，确保关注点分离、可测试性和可维护性。

```
app/src/main/java/com/github/client/
├── data/             # 数据层，包含API接口、模型和仓库实现
│   ├── api/          # Retrofit API服务接口
│   ├── converter/    # 数据转换器
│   ├── local/        # 本地存储实现
│   ├── model/        # 数据模型
│   └── repository/   # 仓库模式实现
├── di/               # 依赖注入配置
├── domain/           # 领域层，包含业务逻辑和用例
│   ├── model/        # 领域模型
│   ├── repository/   # 领域仓库接口
│   └── usecase/      # 用例类
├── ui/               # UI层，包含Jetpack Compose组件
│   ├── components/   # 可复用UI组件
│   ├── navigation/   # 导航组件
│   ├── screens/      # 应用屏幕
│   ├── theme/        # 主题配置
│   ├── MainActivity.kt
│   └── MainViewModel.kt
└── GitHubClientApp.kt # 应用入口
```

## 功能特点

### 仓库浏览与搜索
- 首页展示热门GitHub仓库，支持下拉刷新和上拉加载更多
- 支持按关键词搜索仓库，并可按编程语言筛选结果（支持Kotlin、Java、Python、JavaScript、TypeScript等）
- 显示仓库的详细信息，包括名称、描述、星标数、分支数和问题数等

### 用户认证与个人资料
- 支持GitHub OAuth登录认证
- 展示已登录用户的个人资料和其拥有的仓库列表
- 提供登出功能

### Issue管理
- 允许用户为特定仓库创建新的Issue，输入标题和描述

## 架构设计

应用采用Clean Architecture架构，主要包含以下几层：

### UI层
包含Jetpack Compose UI组件，负责显示数据和处理用户交互。主要由屏幕(Screens)、组件(Components)和视图模型(ViewModel)组成。

```kotlin
// 主活动示例
class MainActivity : ComponentActivity() {
    // 设置Compose UI和导航
    setContent {
        GitHubClientTheme {
            // 应用导航
            AppNavigation(snackbarHostState = snackbarHostState)
        }
    }
}
```

### Domain层
包含业务逻辑和用例(UseCase)，定义应用的核心功能。这一层不依赖于具体实现，保持纯粹的业务逻辑。

```kotlin
// 用例示例
class SearchRepositoriesUseCase(private val gitHubRepository: GitHubRepository) {
    operator fun invoke(
        query: String,
        language: String? = null,
        sort: String = "stars",
        page: Int = 1
    ): Flow<RepositoriesResult> {
        // 业务逻辑实现
    }
}
```

### Data层
包含数据源和仓库实现，负责获取和缓存数据。这一层处理与外部系统的交互，如API调用和本地存储。

```kotlin
// API服务示例
interface GitHubService {
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("sort") sort: String = "stars",
        @Query("order") order: String = "desc",
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 30
    ): SearchRepositoriesResponse
    
    // 其他API方法...
}
```

### Framework层
包含外部框架和库的集成，如Retrofit、Koin和DataStore等。

```kotlin
// 应用入口与依赖注入配置
class GitHubClientApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@GitHubClientApp)
            modules(
                apiModule,
                repositoryModule,
                useCaseModule,
                viewModelModule
            )
        }
    }
}
```

## 导航系统

应用使用Jetpack Navigation组件管理屏幕之间的导航。导航图定义了所有屏幕和它们之间的转换关系。

```kotlin
// 导航示例
@Composable
fun AppNavigation(snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // 定义各个屏幕和导航路径
        composable(Screen.Home.route) { /* 主页 */ }
        composable(Screen.Search.route) { /* 搜索页 */ }
        composable(Screen.RepositoryDetails.route) { /* 仓库详情页 */ }
        composable(Screen.Login.route) { /* 登录页 */ }
        composable(Screen.Profile.route) { /* 个人资料页 */ }
        composable(Screen.CreateIssue.route) { /* 创建Issue页 */ }
    }
}
```

## 核心组件

### 主页(HomeScreen)
显示热门GitHub仓库列表，支持下拉刷新和上拉加载更多。顶部栏包含搜索和用户资料入口。

### 搜索页(SearchScreen)
提供仓库搜索功能，支持关键词搜索和编程语言筛选。

### 仓库详情页(RepositoryDetailsScreen)
展示特定仓库的详细信息，并提供创建新Issue的入口。

### 登录页(LoginScreen)
处理GitHub OAuth登录流程。

### 个人资料页(ProfileScreen)
显示已登录用户的个人信息和其仓库列表，提供登出功能。

### 创建Issue页(CreateIssueScreen)
允许用户为特定仓库创建新的Issue。

## 技术栈

- **编程语言**: Kotlin
- **UI框架**: Jetpack Compose
- **网络请求**: Retrofit
- **依赖注入**: Koin
- **本地存储**: DataStore
- **异步编程**: Coroutines、Flow
- **单元测试**: Mockito

## 使用流程

### 浏览仓库
1. 打开应用，默认进入主页，显示热门仓库列表
2. 下拉屏幕可刷新列表
3. 上拉至列表底部可加载更多仓库
4. 点击仓库卡片可查看详情

### 搜索仓库
1. 在主页点击搜索图标进入搜索页
2. 输入关键词进行搜索
3. 可选：选择编程语言进行筛选
4. 点击搜索结果查看仓库详情

### 登录与个人资料
1. 在主页点击用户图标进入登录页
2. 点击"登录GitHub"按钮，会跳转到GitHub授权页面
3. 授权成功后，应用会自动返回并显示您的个人资料
4. 在个人资料页可查看您的仓库列表
5. 点击退出图标可登出账号

### 创建Issue
1. 在仓库详情页点击"New Issue"按钮
2. 输入Issue标题和描述
3. 点击"创建"按钮提交Issue

## 架构图

### 1. mermaid 类图

```mermaid
classDiagram
    direction BT
    
    %%% 应用入口
    class GitHubClientApp {
        +onCreate()
    }
    
    %%% UI层
    class MainActivity {
        -viewModel: MainViewModel
        -themeViewModel: ThemeViewModel
        -languageViewModel: LanguageViewModel
        +setContent()
        -handleOAuthCallback()
    }
    
    class MainViewModel {
        -loginUseCase: LoginUseCase
        -application: Application
        -_networkAvailable: MutableLiveData~Boolean~
        +networkAvailable: LiveData~Boolean~
        +setNetworkAvailability(isAvailable: Boolean)
        +handleOAuthCode(code: String)
    }
    
    class ThemeViewModel
    class LanguageViewModel
    class HomeViewModel
    class SearchViewModel
    class LoginViewModel
    class ProfileViewModel
    class RepositoryDetailsViewModel
    class CreateIssueViewModel
    
    %%% Domain层 - UseCase
    class SearchRepositoriesUseCase {
        -gitHubRepository: GitHubRepository
        +invoke(query: String, language: String?, page: Int)
        -toDomainModel()
    }
    
    class GetTrendingRepositoriesUseCase {
        -gitHubRepository: GitHubRepository
        +invoke(page: Int)
        -toDomainModel()
    }
    
    class GetRepositoryDetailsUseCase {
        -gitHubRepository: GitHubRepository
        +invoke(owner: String, repo: String)
        -toDomainModel()
    }
    
    class GetUserRepositoriesUseCase {
        -gitHubRepository: GitHubRepository
        -authRepository: AuthRepository
        +invoke(page: Int)
        -toDomainModel()
    }
    
    class LoginUseCase
    class LogoutUseCase
    class CheckAuthStatusUseCase
    
    %%% Domain层 - 模型
    class Repository
    class User
    class SearchResult
    class RepositoriesResult
    
    %%% Domain层 - 仓库接口
    class GitHubRepository {
        +searchRepositories()
        +getPopularRepositories()
        +getRepositoryDetails()
        +getCurrentUser()
        +getUserRepositories()
        +createIssue()
        +getTrendingRepositories()
    }
    
    class AuthRepository
    
    %%% Data层 - 仓库实现
    class GitHubRepositoryImpl {
        -gitHubService: GitHubService
    }
    
    class AuthRepositoryImpl
    
    %%% Data层 - API服务
    class GitHubService {
        +searchRepositories()
        +getPublicRepositories()
        +getRepository()
        +getCurrentUser()
        +getUserRepositories()
        +createIssue()
    }
    
    %%% Data层 - 数据模型
    class RepositoryResponse
    class UserResponse
    class SearchRepositoriesResponse
    class IssueResponse
    class IssueRequest
    
    %%% Data层 - 本地存储
    class MMKVManager {
        +initialize(context: Context)
    }
    
    class AuthPreferences
    
    %%% 依赖关系
    GitHubClientApp --> MMKVManager
    GitHubClientApp --> apiModule
    GitHubClientApp --> repositoryModule
    GitHubClientApp --> useCaseModule
    GitHubClientApp --> viewModelModule
    
    MainActivity --> MainViewModel
    MainActivity --> ThemeViewModel
    MainActivity --> LanguageViewModel
    MainActivity --> AppNavigation
    
    MainViewModel --> LoginUseCase
    HomeViewModel --> GetTrendingRepositoriesUseCase
    HomeViewModel --> CheckAuthStatusUseCase
    SearchViewModel --> SearchRepositoriesUseCase
    RepositoryDetailsViewModel --> GetRepositoryDetailsUseCase
    CreateIssueViewModel --> CreateIssueUseCase
    LoginViewModel --> CheckAuthStatusUseCase
    LoginViewModel --> LogoutUseCase
    ProfileViewModel --> GetUserRepositoriesUseCase
    
    SearchRepositoriesUseCase --> GitHubRepository
    GetTrendingRepositoriesUseCase --> GitHubRepository
    GetRepositoryDetailsUseCase --> GitHubRepository
    GetUserRepositoriesUseCase --> GitHubRepository
    GetUserRepositoriesUseCase --> AuthRepository
    LoginUseCase --> AuthRepository
    LogoutUseCase --> AuthRepository
    CheckAuthStatusUseCase --> AuthRepository
    CreateIssueUseCase --> GitHubRepository
    CreateIssueUseCase --> AuthRepository
    
    GitHubRepository <|-- GitHubRepositoryImpl
    AuthRepository <|-- AuthRepositoryImpl
    GitHubRepositoryImpl --> GitHubService
    AuthRepositoryImpl --> AuthPreferences
    
    RepositoryResponse ..> Repository
    RepositoryResponse ..> User
    
    apiModule --> GitHubService
    apiModule --> AuthPreferences
    repositoryModule --> GitHubRepository
    repositoryModule --> AuthRepository
    useCaseModule --> SearchRepositoriesUseCase
    viewModelModule --> MainViewModel
```

### 2. mermaid 时序图

以下是应用中几个关键步骤的时序图：

#### 2.1 用户登录流程
```mermaid
sequenceDiagram
    participant 用户
    participant LoginScreen
    participant LoginViewModel
    participant CheckAuthStatusUseCase
    participant AuthRepository
    participant GitHubAuthService
    participant MainActivity
    participant MainViewModel
    participant LoginUseCase
    
    用户 ->> LoginScreen: 点击登录按钮
    LoginScreen ->> LoginScreen: 构建GitHub授权URL
    LoginScreen ->> 用户: 跳转到GitHub授权页面
    用户 -->> MainActivity: 授权成功后返回应用
    MainActivity ->> MainViewModel: 传递授权码
    MainViewModel ->> LoginUseCase: 调用登录用例
    LoginUseCase ->> AuthRepository: 请求获取访问令牌
    AuthRepository ->> GitHubAuthService: 发送授权码
    GitHubAuthService -->> AuthRepository: 返回访问令牌
    AuthRepository -->> LoginUseCase: 保存令牌并返回结果
    LoginUseCase -->> MainViewModel: 返回登录结果
    MainViewModel -->> MainActivity: 更新UI状态
    
    alt 登录成功
        MainActivity ->> 用户: 显示登录成功提示
        MainActivity ->> 用户: 导航到个人资料页
    else 登录失败
        MainActivity ->> 用户: 显示登录失败提示
    end
```

#### 2.2 搜索仓库流程
```mermaid
sequenceDiagram
    participant 用户
    participant SearchScreen
    participant SearchViewModel
    participant SearchRepositoriesUseCase
    participant GitHubRepository
    participant GitHubService
    participant RepositoryResponse
    participant Repository
    
    用户 ->> SearchScreen: 输入搜索关键词
    用户 ->> SearchScreen: 选择编程语言筛选
    用户 ->> SearchScreen: 点击搜索按钮
    SearchScreen ->> SearchViewModel: 提交搜索请求
    SearchViewModel ->> SearchRepositoriesUseCase: 调用搜索用例
    SearchRepositoriesUseCase ->> GitHubRepository: 执行仓库搜索
    GitHubRepository ->> GitHubService: 发送API请求
    GitHubService -->> GitHubRepository: 返回搜索结果
    GitHubRepository -->> SearchRepositoriesUseCase: 返回RepositoryResponse
    SearchRepositoriesUseCase ->> SearchRepositoriesUseCase: 转换为领域模型
    SearchRepositoriesUseCase -->> SearchViewModel: 返回SearchResult
    SearchViewModel -->> SearchScreen: 更新UI状态
    SearchScreen ->> 用户: 显示搜索结果列表
```

#### 2.3 创建Issue流程
```mermaid
sequenceDiagram
    participant 用户
    participant CreateIssueScreen
    participant CreateIssueViewModel
    participant CreateIssueUseCase
    participant AuthRepository
    participant GitHubRepository
    participant GitHubService
    
    用户 ->> CreateIssueScreen: 输入Issue标题和描述
    用户 ->> CreateIssueScreen: 点击创建按钮
    CreateIssueScreen ->> CreateIssueViewModel: 提交Issue数据
    CreateIssueViewModel ->> CreateIssueUseCase: 调用创建Issue用例
    CreateIssueUseCase ->> AuthRepository: 获取访问令牌
    AuthRepository -->> CreateIssueUseCase: 返回访问令牌
    CreateIssueUseCase ->> GitHubRepository: 请求创建Issue
    GitHubRepository ->> GitHubService: 发送API请求
    GitHubService -->> GitHubRepository: 返回创建结果
    GitHubRepository -->> CreateIssueUseCase: 返回IssueResponse
    CreateIssueUseCase -->> CreateIssueViewModel: 返回创建结果
    CreateIssueViewModel -->> CreateIssueScreen: 更新UI状态
    
    alt 创建成功
        CreateIssueScreen ->> 用户: 显示创建成功提示
        CreateIssueScreen ->> 用户: 返回仓库详情页
    else 创建失败
        CreateIssueScreen ->> 用户: 显示创建失败提示
    end
```

### 3. mermaid 流程图

以下流程图展示了GitHub客户端应用的核心流程和组件交互：

```mermaid
flowchart TD
    subgraph "应用启动与初始化"
        A[GitHubClientApp] -->|初始化| B[MMKVManager]
        A -->|启动依赖注入| C[Koin DI容器]
        C -->|加载模块| D1[apiModule]
        C -->|加载模块| D2[repositoryModule]
        C -->|加载模块| D3[useCaseModule]
        C -->|加载模块| D4[viewModelModule]
        A -->|启动主界面| E[MainActivity]
        E -->|初始化| F[AppNavigation]
        E -->|创建| G[MainViewModel]
        G -->|处理网络状态| H[NetworkMonitor]
    end

    subgraph "登录认证流程"
        I[LoginScreen] -->|请求登录| J[LoginViewModel]
        J -->|生成认证URL| K[GitHub OAuth]
        K -->|返回授权码| L[MainActivity]
        L -->|传递授权码| G
        G -->|调用登录用例| M[LoginUseCase]
        M -->|交换令牌| N[AuthRepository]
        N -->|网络请求| O[AuthService]
        O -->|GitHub API| P[GitHub服务器]
        P -->|返回访问令牌| O
        O -->|存储令牌| Q[AuthPreferences]
    end

    subgraph "数据请求流程 - 以搜索仓库为例"
        R[SearchScreen] -->|输入搜索关键词| S[SearchViewModel]
        S -->|调用搜索用例| T[SearchRepositoriesUseCase]
        T -->|调用仓库接口| U[GitHubRepository]
        U -->|网络请求| V[GitHubService]
        V -->|GitHub API| P
        P -->|返回仓库数据| V
        V -->|数据转换| W[Domain Model]
        W -->|更新UI状态| S
        S -->|展示搜索结果| R
    end

    subgraph "架构数据流"
        X[UI层
        Activities/Screens/ViewModels] -->|调用| Y[Domain层
        Use Cases/Repository接口]
        Y -->|实现| Z[Data层
        Repository实现/API Services/Models]
        Z -->|返回数据| Y
        Y -->|返回数据| X
    end

    %% 连接各个主要流程
    G -->|验证认证状态| M
    L -->|导航至| I
    E -->|导航至| R
```

## 构建与开发

### 环境要求
- Android Studio 最新版
- JDK 11
- Android SDK 35 (Android 15)
- 最低支持Android 10 (API 29)

### 配置步骤
1. 克隆仓库到本地
2. 在Android Studio中打开项目
3. 确保已安装所需的SDK版本
4. 构建并运行应用

## 注意事项
- 应用需要网络连接才能正常工作
- 某些功能（如创建Issue、查看个人资料）需要GitHub账号登录
- 登录时需要授权应用访问您的GitHub账户信息