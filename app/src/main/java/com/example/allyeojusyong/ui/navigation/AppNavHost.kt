package com.example.allyeojusyong.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.allyeojusyong.ui.DeadlineViewModel
import com.example.allyeojusyong.ui.home.HomeScreen
import com.example.allyeojusyong.ui.screens.*
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors


object Routes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val INPUT = "input"
    const val LOADING = "loading"
    const val RESULT = "result"
    const val MULTI = "multi"   // AI가 마감을 여러 개 찾았을 때 체크 목록
    const val DETAIL = "detail/{id}"
    fun detail(id: String) = "detail/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "홈", Icons.Default.Home),
    Tab(Routes.CALENDAR, "캘린더", Icons.Default.DateRange),
    Tab(Routes.SETTINGS, "설정", Icons.Default.Settings)
)

@Composable
fun AppNavHost(viewModel: DeadlineViewModel, shareTick: Int=0, startDestination: String = Routes.HOME) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val isTopLevel = tabs.any { it.route == route }
    // 다른 앱에서 공유하기로 들어오면 홈을 깔아 둔 채로
    // 글은 바로 분석 화면으로, 사진은 코멘트를 달 수 있게 입력 화면으로 이동
    LaunchedEffect(shareTick) {
        if (shareTick > 0) {
            val target = if (AppStore.attachments.isNotEmpty()) Routes.INPUT else Routes.LOADING
            nav.navigate(target) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            if (isTopLevel) {
                NavigationBar(containerColor = AppColors.Card) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AppColors.Ink,
                                selectedTextColor = AppColors.Ink,
                                indicatorColor = AppColors.GreenCard,
                                unselectedIconColor = AppColors.SubText,
                                unselectedTextColor = AppColors.SubText
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (route == Routes.HOME || route == Routes.CALENDAR) {
                FloatingActionButton(
                    onClick = { nav.navigate(Routes.INPUT) },
                    containerColor = AppColors.Ink,
                    contentColor = Color.White,
                    shape = CircleShape
                ) { Icon(Icons.Default.Add, contentDescription = "마감 추가") }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenDetail = { nav.navigate(Routes.detail(it)) }
                )
            }
            composable(Routes.CALENDAR) {
                CalendarScreen(
                    viewModel = viewModel,
                    onOpenDetail = { nav.navigate(Routes.detail(it)) },
                    onAdd = { nav.navigate(Routes.INPUT) }
                )
            }
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.INPUT) {
                InputScreen(
                    onBack = {
                        AppStore.clearDraft()
                        nav.popBackStack()
                    },
                    onExtract = { nav.navigate(Routes.LOADING) },
                    onManual = {
                        AppStore.startManual()
                        nav.navigate(Routes.RESULT)
                    }
                )
            }
            composable(Routes.LOADING) {
                LoadingScreen(
                    onSuccess = { multiple ->
                        nav.navigate(if (multiple) Routes.MULTI else Routes.RESULT) {
                            popUpTo(Routes.LOADING) { inclusive = true }
                        }
                    },
                    onCancel = { nav.popBackStack() }
                )
            }
            composable(Routes.RESULT) {
                ResultScreen(
                    viewModel = viewModel,
                    onSave = { nav.popBackStack(Routes.HOME, inclusive = false) },
                    onRetry = {
                        nav.navigate(Routes.LOADING) {
                            popUpTo(Routes.RESULT) { inclusive = true }
                        }
                    },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(Routes.MULTI) {
                MultiResultScreen(
                    viewModel = viewModel,
                    onSave = { nav.popBackStack(Routes.HOME, inclusive = false) },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(
                Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStack ->
                DetailScreen(
                    id = backStack.arguments?.getString("id") ?: "",
                    viewModel = viewModel,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}