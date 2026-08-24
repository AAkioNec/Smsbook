package com.example.smsbook.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smsbook.ui.screens.ExportScreen
import com.example.smsbook.ui.screens.HomeScreen
import com.example.smsbook.ui.screens.ListScreen
import com.example.smsbook.ui.screens.ReviewScreen
import com.example.smsbook.ui.screens.SettingsScreen
import com.example.smsbook.ui.screens.StatsScreen
import com.example.smsbook.ui.theme.SmsBookTheme
import com.example.smsbook.ui.viewmodel.ListViewModel

private data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomNavItem("home", "首页", Icons.Filled.Home),
    BottomNavItem("list", "账单", Icons.AutoMirrored.Filled.List),
    BottomNavItem("stats", "统计", Icons.Filled.PieChart),
    BottomNavItem("export", "导出", Icons.Filled.Share),
    BottomNavItem("settings", "设置", Icons.Filled.Settings),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmsBookTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val listViewModel: ListViewModel = viewModel()

    var hasSmsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasSmsPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasSmsPermission) permissionLauncher.launch(Manifest.permission.READ_SMS)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route
                bottomItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    hasSmsPermission = hasSmsPermission,
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.READ_SMS) },
                    onOpenReview = { navController.navigate("review") },
                    onOpenModified = {
                        listViewModel.setRemarkFilter(true)
                        navController.navigate("list") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenUnmodified = {
                        listViewModel.setRemarkFilter(false)
                        navController.navigate("list") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable("list") { ListScreen(listViewModel) }
            composable("stats") { StatsScreen() }
            composable("export") { ExportScreen() }
            composable("review") { ReviewScreen(onBack = { navController.popBackStack() }) }
            composable("settings") { SettingsScreen() }
        }
    }
}
