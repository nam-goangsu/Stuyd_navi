package com.example.composelearning

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.composelearning.navigation.AppScreen
import com.example.composelearning.navigation.screens
import com.example.composelearning.ui.ApiScreen
import com.example.composelearning.ui.DatabaseScreen
import com.example.composelearning.ui.HomeScreen
import com.example.composelearning.ui.SamplePage
import com.example.composelearning.ui.Page3Screen
import com.example.composelearning.ui.ExternalFilesScreen
import com.example.composelearning.ui.CameraScreen
import com.example.composelearning.ui.FileExplorerScreen
import com.example.composelearning.ui.theme.ComposeLearningTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /*val transparentColor = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(transparentColor, transparentColor),
            navigationBarStyle = SystemBarStyle.auto(transparentColor, transparentColor)
        )*/

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        setContent {
            ComposeLearningTheme {

                Surface(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    1
                    val navController = rememberNavController()
                    val backStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = backStackEntry?.destination?.route

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),

                        // 상단 상태 표시줄과 하단 시스템 영역 처리
                        contentWindowInsets = WindowInsets.safeDrawing,

                        bottomBar = {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 4.dp)
                            ) {

                                screens.forEach { screen ->

                                    NavigationBarItem(
                                        selected = currentRoute == screen.route,

                                        onClick = {
                                            navController.navigate(screen.route) {
                                                launchSingleTop = true
                                                restoreState = true

                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                            }
                                        },

                                        icon = {
                                            Text(screen.shortLabel)
                                        },

                                        label = {
                                            Text(
                                                screen.title,
                                                maxLines = 1
                                            )
                                        }
                                    )
                                }
                            }
                        }

                    ) { innerPadding ->

                        NavHost(
                            navController = navController,
                            startDestination = AppScreen.Home.route,

                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(
                                    color = androidx.compose.ui.graphics.Color(
                                        153,
                                        193,
                                        255,
                                        225
                                    )
                                )

                        ) {

                            composable(AppScreen.Home.route) {
                                HomeScreen(
                                    onNavigate = {
                                        navController.navigate(it)
                                    }
                                )
                            }

                            screens
                                .filter { it !is AppScreen.Home }
                                .forEach { screen ->

                                    composable(screen.route) {

                                        when (screen) {
                                            AppScreen.Page3 -> Page3Screen()
                                            AppScreen.Page4 -> ExternalFilesScreen()
                                            AppScreen.Page5 -> CameraScreen()
                                            AppScreen.Page6 -> FileExplorerScreen()
                                            AppScreen.Api -> ApiScreen()
                                            AppScreen.Database -> DatabaseScreen()

                                            else -> {
                                                val pageNumber = when (screen) {
                                                    AppScreen.Page2 ->2
                                                    else -> 1 // AppScreen.Page1 및 기본값
                                                }

                                                SamplePage(
                                                    pageNumber = pageNumber,
                                                    title = screen.title,
                                                    onNavigate = { targetRoute ->
                                                        navController.navigate(targetRoute) {
                                                            popUpTo(navController.graph.startDestinationId) {
                                                                saveState = true
                                                            }
                                                            launchSingleTop = true
                                                            restoreState = true
                                                        }
                                                    },
                                                    onBack = {
                                                        navController.popBackStack()
                                                    }

                                                )
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }
    }
}
/**
WindowCompat.setDecorFitsSystemWindows(window, false)	시스템 영역을 직접 처리하도록 설정
Modifier.safeDrawingPadding()	상태 표시줄과 시스템 내비게이션 영역 회피
innerPadding	하단 NavigationBar에 콘텐츠가 가려지지 않도록 여백 적용
Modifier.fillMaxSize()	화면 전체 크기 사용
**/