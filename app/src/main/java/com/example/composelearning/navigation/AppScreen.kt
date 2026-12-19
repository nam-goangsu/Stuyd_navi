package com.example.composelearning.navigation

sealed class AppScreen(
    val route: String,
    val title: String,
    val shortLabel: String
) {
    data object Home : AppScreen("home", "홈", "홈")
    data object Page1 : AppScreen("page1", "페이지 1", "1")
    data object Page2 : AppScreen("page2", "페이지 2", "2")
    data object Page3 : AppScreen("page3", "이미지", "3")
    data object Page4 : AppScreen("page4", "외부 파일", "4")
    data object Page5 : AppScreen("page5", "카메라", "5")
    data object Page6 : AppScreen("page6", "파일 탐색기", "6")
    data object Api : AppScreen("api", "인터넷 API", "API")
    data object Database : AppScreen("database", "SQLite", "DB")
}

val screens = listOf(
    AppScreen.Home,
    AppScreen.Page1,
    AppScreen.Page2,
    AppScreen.Page3,
    AppScreen.Page4,
    AppScreen.Page5,
    AppScreen.Page6,
    AppScreen.Api,
    AppScreen.Database
)



/**
 * 하단 탭관련
 *
 *
 * **/
