package com.example.citrus

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.citrus.ui.navigation.NavigationItem
import com.example.citrus.ui.navigation.Screen
import com.example.citrus.ui.screens.AboutScreen
import com.example.citrus.ui.screens.KatalogScreen
import com.example.citrus.ui.screens.history.HistoryScreen
import com.example.citrus.ui.screens.history.HistoryDetailScreen
import com.example.citrus.ui.screens.login.LoginScreen
import com.example.citrus.ui.screens.profile.ProfileScreen
import com.example.citrus.ui.screens.profile.ChangePasswordScreen
import com.example.citrus.ui.screens.homepage.HomeScreen
import com.example.citrus.ui.screens.register.RegisterScreen
import com.example.citrus.ui.screens.edukasi.EdukasiScreen
import com.example.citrus.ui.screens.edukasi.EdukasiViewModel
import com.example.citrus.ui.screens.edukasi.DetailEdukasiScreen
import com.example.citrus.ui.screens.deteksi.ScanScreen
import com.example.citrus.ui.screens.deteksi.ResultScreen

@Composable
fun CitrusApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val startDestination = Screen.Splash.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }

        composable(Screen.Login.route) {
            LoginScreen(navController)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }

        composable(Screen.Home.route) {
            MainScreenWithScaffold(navController) {
                HomeScreen(navController)
            }
        }

        composable(Screen.History.route) {
            MainScreenWithScaffold(navController) {
                HistoryScreen(navController)
            }
        }

        composable(
            route = "history_detail/{historyId}",
            arguments = listOf(navArgument("historyId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("historyId") ?: 0
            HistoryDetailScreen(historyId = id, navController = navController)
        }

        composable(Screen.ScanHistory.route) {
            MainScreenWithScaffold(navController) {
                Text("History Scan Placeholder")
            }
        }

        composable(Screen.Scan.route) {
            ScanScreen(navController)
        }

        composable(Screen.Lapor.route) {
            MainScreenWithScaffold(navController) {
                Text("Lapor Screen Placeholder")
            }
        }

        composable("lapor_success") {
            Text("Lapor Success Placeholder")
        }

        composable(Screen.Profile.route) {
            MainScreenWithScaffold(navController) {
                ProfileScreen(navController)
            }
        }

        composable(Screen.Edukasi.route) {
            MainScreenWithScaffold(navController) {
                val viewModel: EdukasiViewModel = hiltViewModel()
                EdukasiScreen(
                    viewModel = viewModel,
                    onArticleClick = { articleId ->
                        navController.navigate(Screen.DetailEdukasi.createRoute(articleId))
                    }
                )
            }
        }

        composable(
            route = Screen.DetailEdukasi.route,
            arguments = listOf(navArgument("articleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId").orEmpty()
            val viewModel: EdukasiViewModel = hiltViewModel()
            DetailEdukasiScreen(
                articleId = articleId,
                viewModel = viewModel,
                onBackClick = { navController.navigateUp() }
            )
        }

        composable("change_password") {
            ChangePasswordScreen(navController)
        }

        composable("result/{imagePath}", arguments = listOf(navArgument("imagePath") {
            type = NavType.StringType
        })) { backStackEntry ->
            val imagePath = backStackEntry.arguments?.getString("imagePath").orEmpty()
            ResultScreen(imagePath = imagePath, navController = navController)
        }

        composable(Screen.BankSampah.route) {
            MainScreenWithScaffold(navController) {
                Text("Bank Sampah Screen Placeholder")
            }
        }

        composable(Screen.About.route) {
            AboutScreen(navController)
        }

        composable(Screen.Katalog.route) {
            KatalogScreen(navController)
        }
    }
}

@Composable
fun MainScreenWithScaffold(
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route.orEmpty()

    Scaffold(
        topBar = {
            if (currentRoute !in listOf(Screen.Splash.route, Screen.Login.route, Screen.Register.route, Screen.Home.route, Screen.Scan.route, "result/{imagePath}", "history_detail/{historyId}", "change_password")) {
                TopBar(currentRoute)
            }
        },
        bottomBar = {
            if (currentRoute in listOf(Screen.Home.route, Screen.Edukasi.route, Screen.Scan.route, Screen.History.route, Screen.Profile.route)) {
                BottomBar(navController)
            }
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            content()
        }
    }
}

@Composable
fun TopBar(currentRoute: String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF4B675C),
                shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
            )
            .statusBarsPadding()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = when (currentRoute) {
                Screen.Lapor.route -> "Lapor"
                Screen.History.route -> "Riwayat"
                Screen.Profile.route -> "Profil"
                Screen.Edukasi.route -> "Edukasi"
                Screen.BankSampah.route -> "Map Bank Sampah"
                else -> "Citrus"
            },
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BottomBar(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        NavigationItem(
            title = "Home",
            iconResId = R.drawable.icon_home,
            screen = Screen.Home
        ),
        NavigationItem(
            title = "Edukasi",
            iconResId = R.drawable.icon_report,
            screen = Screen.Edukasi
        ),
        NavigationItem(
            title = "Scan",
            iconResId = R.drawable.icon_scan,
            screen = Screen.Scan
        ),
        NavigationItem(
            title = "History",
            iconResId = R.drawable.icon_history,
            screen = Screen.History
        ),
        NavigationItem(
            title = "Profile",
            iconResId = R.drawable.icon_profile,
            screen = Screen.Profile,
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFF4B675C)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navigationItems.forEach { item ->
                if (item.screen == Screen.Scan) {
                    // Tombol Scan Putih di Tengah (Sesuai Hi-Fi)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    restoreState = true
                                    launchSingleTop = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = item.iconResId),
                            contentDescription = item.title,
                            colorFilter = ColorFilter.tint(Color(0xFF4B675C)),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                restoreState = true
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = item.iconResId),
                            contentDescription = item.title,
                            tint = if (currentRoute == item.screen.route) Color(0xFF00C853) else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CitrusAppPreview() {
    CitrusApp()
}

@Preview(showBackground = true)
@Composable
fun TopBarPreview() {
    TopBar(currentRoute = Screen.Home.route)
}

@Preview(showBackground = true)
@Composable
fun BottomBarPreview() {
    BottomBar(navController = rememberNavController())
}
