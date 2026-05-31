package com.example.citrus.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object History : Screen("history")
    object Scan : Screen("scan")
    object ScanHistory : Screen("scan_history")
    object Lapor : Screen("lapor")
    object Profile : Screen("profile")
    object Edukasi : Screen("edukasi")
    object DetailEdukasi : Screen("detail_edukasi/{articleId}") {
        fun createRoute(articleId: String) = "detail_edukasi/$articleId"
    }
    object Result : Screen("result/{imagePath}") {
        fun createRoute(imagePath: String) = "result/$imagePath"
    }
    object BankSampah : Screen("bank_sampah")
    object Login : Screen("login")
    object Register : Screen("register")
    object About : Screen("about")
    object Katalog : Screen("katalog")
}
