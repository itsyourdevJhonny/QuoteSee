package com.example.quotesee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.quotesee.cloudinary.CloudinaryManager
import com.example.quotesee.di.AppDatabase
import com.example.quotesee.navigation.topNavItems
import com.example.quotesee.ui.screens.HomeScreen
import com.example.quotesee.ui.screens.LoginScreen
import com.example.quotesee.ui.screens.MyQuotesScreen
import com.example.quotesee.ui.screens.ProfileScreen
import com.example.quotesee.ui.screens.RegisterScreen
import com.example.quotesee.ui.theme.OrangePrimary
import com.example.quotesee.ui.theme.QuoteSeeTheme
import com.example.quotesee.ui.theme.RedPrimary
import com.google.firebase.FirebaseApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        CloudinaryManager.init(this)

        FirebaseApp.initializeApp(this)

        setContent {
            QuoteSeeTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val context = LocalContext.current
    val userDao = remember { AppDatabase.getDatabase(context).userDao() }

    var startDestination by remember { mutableStateOf("login") }

    LaunchedEffect(Unit) {
        val loggedUser = userDao.getLoggedUser()

        if (loggedUser != null) {
            startDestination = "home"
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginClick = { navController.navigate("home") },
                onRegisterClick = { navController.navigate("register") }
            )
        }

        composable("register") {
            RegisterScreen(
                onRegisterClick = { navController.popBackStack() },
                onLoginClick = { navController.navigate("login") }
            )
        }

        composable(route = "home") {
            TopNavigationContainer(navController)
        }
    }
}

@Composable
fun TopNavigationContainer(mainNavController: NavHostController) {
    val bottomNavController = rememberNavController()

    Scaffold(bottomBar = { BottomBar(bottomNavController) }) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "home_tab",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home_tab") {
                HomeScreen(
                    onLogout = {
                        mainNavController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("my_quotes_tab") {
                MyQuotesScreen()
            }

            composable("profile_tab") {
                ProfileScreen()
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val items = topNavItems

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val gradientBrush = Brush.linearGradient(listOf(RedPrimary, OrangePrimary))
    val unselectedBrush = Brush.linearGradient(listOf(Color.White, Color.White))

    NavigationBar(
        containerColor = Color.Transparent,
        modifier = Modifier.background(RedPrimary.copy(alpha = 0.3f))
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(item.iconId),
                        contentDescription = "Gradient Icon",
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer(alpha = 0.99f)
                            .drawWithCache {
                                onDrawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = if (isSelected) unselectedBrush else gradientBrush,
                                        blendMode = BlendMode.SrcAtop
                                    )
                                }
                            },
                        tint = Color.White
                    )
                },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = if (isSelected) RedPrimary else Color.Transparent
                )
            )
        }
    }
}