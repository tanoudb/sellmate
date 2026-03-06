package com.sellmate.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sellmate.app.R
import com.sellmate.app.data.local.entity.UserEntity
import com.sellmate.app.domain.model.UserRole
import com.sellmate.app.ui.screens.ArticleDetailScreen
import com.sellmate.app.ui.screens.CatalogScreen
import com.sellmate.app.ui.screens.HomeScreen
import com.sellmate.app.ui.screens.LotScreen
import com.sellmate.app.ui.screens.SettingsScreen
import com.sellmate.app.ui.screens.StatsScreen
import com.sellmate.app.ui.viewmodel.ArticleDetailViewModel
import com.sellmate.app.ui.viewmodel.CatalogViewModel
import com.sellmate.app.ui.viewmodel.LotViewModel
import com.sellmate.app.ui.viewmodel.SettingsViewModel
import com.sellmate.app.ui.viewmodel.StatsViewModel

private enum class Route(val path: String, val label: String) {
    Home("home", "Accueil"),
    Catalog("catalog", "Catalogue"),
    Lots("lots", "Lots"),
    Stats("stats", "Statistiques"),
    Settings("settings", "Paramètres"),
    ArticleDetail("article/{articleId}", "Article")
}

private data class NavTab(
    val route: Route,
    val icon: @Composable () -> Unit
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SellmateNav(
    currentUser: UserEntity,
    catalogViewModel: CatalogViewModel,
    articleDetailViewModel: ArticleDetailViewModel,
    settingsViewModel: SettingsViewModel,
    statsViewModel: StatsViewModel,
    lotViewModel: LotViewModel
) {
    val navController = rememberNavController()
    val tabs = listOf(
        NavTab(Route.Home) { Icon(Icons.Outlined.Home, contentDescription = null) },
        NavTab(Route.Catalog) { Icon(Icons.Outlined.Inventory, contentDescription = null) },
        NavTab(Route.Lots) { Icon(Icons.Outlined.ShoppingCart, contentDescription = null) },
        NavTab(Route.Stats) { Icon(Icons.Outlined.BarChart, contentDescription = null) }
    )

    val backStack by navController.currentBackStackEntryAsState()
    val currentDestination = backStack?.destination
    val currentRoute = currentDestination?.route
    val isMainRoute = currentRoute == Route.Home.path ||
        currentRoute == Route.Catalog.path ||
        currentRoute == Route.Lots.path ||
        currentRoute == Route.Stats.path
    val title = when (currentRoute) {
        Route.Home.path -> Route.Home.label
        Route.Catalog.path -> Route.Catalog.label
        Route.Lots.path -> Route.Lots.label
        Route.Stats.path -> Route.Stats.label
        Route.Settings.path -> Route.Settings.label
        Route.ArticleDetail.path -> Route.ArticleDetail.label
        else -> "SellMate"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Row {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sellmate_logo),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isMainRoute) "  SellMate · $title" else "  $title"
                        )
                    }
                },
                navigationIcon = {
                    if (!isMainRoute) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Retour"
                            )
                        }
                    }
                },
                actions = {
                    if (isMainRoute) {
                        IconButton(
                            onClick = {
                                navController.navigate(Route.Settings.path) {
                                    launchSingleTop = true
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Paramètres"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (isMainRoute) {
                NavigationBar(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                ) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == tab.route.path } == true,
                            onClick = {
                                navController.navigate(tab.route.path) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = tab.icon,
                            label = { Text(tab.route.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home.path,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Home.path) {
                HomeScreen(
                    viewModel = catalogViewModel
                )
            }
            composable(Route.Catalog.path) {
                CatalogScreen(
                    viewModel = catalogViewModel,
                    isAdmin = currentUser.role == UserRole.ADMIN,
                    onOpenArticle = { articleId ->
                        navController.navigate("article/$articleId")
                    }
                )
            }
            composable(
                route = Route.ArticleDetail.path,
                arguments = listOf(navArgument("articleId") { type = NavType.LongType })
            ) { entry ->
                val articleId = entry.arguments?.getLong("articleId") ?: 0L
                ArticleDetailScreen(
                    articleId = articleId,
                    isAdmin = currentUser.role == UserRole.ADMIN,
                    viewModel = articleDetailViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Route.Stats.path) {
                StatsScreen(viewModel = statsViewModel)
            }
            composable(Route.Lots.path) {
                LotScreen(viewModel = lotViewModel)
            }
            composable(Route.Settings.path) {
                SettingsScreen(
                    isAdmin = currentUser.role == UserRole.ADMIN,
                    currentUserEmail = currentUser.email,
                    viewModel = settingsViewModel
                )
            }
        }
    }
}
