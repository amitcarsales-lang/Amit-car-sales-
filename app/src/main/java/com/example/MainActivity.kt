package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.AmitViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: AmitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AmitCarSalesTheme {
                AmitCarSalesApp(viewModel = viewModel)
            }
        }
    }
}

data class BottomNavItem(val title: String, val route: String, val icon: ImageVector)

@Composable
fun AmitCarSalesApp(viewModel: AmitViewModel) {
    val navController = rememberNavController()

    val bottomNavItems = listOf(
        BottomNavItem("Home", "home", Icons.Default.Home),
        BottomNavItem("Cars", "cars", Icons.Default.DirectionsCar),
        BottomNavItem("Offers", "offers", Icons.Default.LocalOffer),
        BottomNavItem("Search", "search", Icons.Default.Search),
        BottomNavItem("More", "more", Icons.Default.Apps)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    val showBottomBar = bottomNavItems.any { currentRoute == it.route } || currentRoute.startsWith("search")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route || (item.route == "search" && currentRoute.startsWith("search"))
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (selected) AutoRed else AutoTextGrey
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (selected) AutoRed else AutoTextGrey
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = AutoRed.copy(alpha = 0.15f)
                            )
                        )
                    }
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
                    viewModel = viewModel,
                    onNavigateToCars = { navController.navigate("cars") },
                    onNavigateToOffers = { navController.navigate("offers") },
                    onNavigateToSearch = { query ->
                        if (query.isNotEmpty()) {
                            navController.navigate("search?query=$query")
                        } else {
                            navController.navigate("search")
                        }
                    },
                    onNavigateToCompare = { navController.navigate("compare") },
                    onNavigateToTools = { toolType ->
                        when (toolType) {
                            "Colours" -> navController.navigate("car_details/creta")
                            "Variants" -> navController.navigate("variant_details/creta_so")
                            "Specs" -> navController.navigate("car_details/creta")
                            else -> navController.navigate("tools/$toolType")
                        }
                    },
                    onNavigateToCarDetails = { modelId ->
                        navController.navigate("car_details/${modelId.lowercase()}")
                    }
                )
            }

            composable("cars") {
                CarsScreen(
                    viewModel = viewModel,
                    onNavigateToCarDetails = { modelId ->
                        navController.navigate("car_details/${modelId.lowercase()}")
                    }
                )
            }

            composable("offers") {
                OffersScreen(
                    viewModel = viewModel,
                    onNavigateToCarDetails = { modelId ->
                        navController.navigate("car_details/${modelId.lowercase()}")
                    }
                )
            }

            composable(
                route = "search?query={query}",
                arguments = listOf(navArgument("query") { defaultValue = ""; nullable = true })
            ) { backStackEntry ->
                val query = backStackEntry.arguments?.getString("query") ?: ""
                SearchScreen(
                    viewModel = viewModel,
                    initialQuery = query,
                    onNavigateToCarDetails = { modelId ->
                        navController.navigate("car_details/${modelId.lowercase()}")
                    },
                    onNavigateToVariant = { variantId ->
                        navController.navigate("variant_details/$variantId")
                    }
                )
            }

            composable("more") {
                MoreScreen(
                    viewModel = viewModel,
                    onNavigateToTools = { toolType ->
                        navController.navigate("tools/$toolType")
                    },
                    onNavigateToCompare = { navController.navigate("compare") }
                )
            }

            composable(
                route = "car_details/{modelId}",
                arguments = listOf(navArgument("modelId") { type = NavType.StringType })
            ) { backStackEntry ->
                val modelId = backStackEntry.arguments?.getString("modelId") ?: "creta"
                CarDetailsScreen(
                    modelId = modelId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToVariant = { variantId ->
                        navController.navigate("variant_details/$variantId")
                    },
                    onNavigateToCompare = { navController.navigate("compare") },
                    onNavigateToTools = { toolType ->
                        navController.navigate("tools/$toolType")
                    }
                )
            }

            composable(
                route = "variant_details/{variantId}",
                arguments = listOf(navArgument("variantId") { type = NavType.StringType })
            ) { backStackEntry ->
                val variantId = backStackEntry.arguments?.getString("variantId") ?: "creta_so"
                VariantDetailsScreen(
                    variantId = variantId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable("compare") {
                CompareScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = "tools/{toolType}",
                arguments = listOf(navArgument("toolType") { type = NavType.StringType })
            ) { backStackEntry ->
                val toolType = backStackEntry.arguments?.getString("toolType") ?: "EMI"
                when (toolType) {
                    "EMI", "OnRoad", "Exchange" -> {
                        SalesToolsScreen(
                            viewModel = viewModel,
                            initialTab = toolType,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    "CRM", "TestDrive" -> {
                        CrmScreen(
                            viewModel = viewModel,
                            initialTab = toolType,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    "DeliveryChecklist", "PdiChecklist" -> {
                        ChecklistsScreen(
                            viewModel = viewModel,
                            initialTab = if (toolType == "PdiChecklist") "PDI" else "Delivery",
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    "FAQ" -> {
                        FaqScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    "Notifications" -> {
                        NotificationsScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() },
                            onNavigateToOffers = { navController.navigate("offers") },
                            onNavigateToCars = { navController.navigate("cars") }
                        )
                    }
                    "Admin" -> {
                        AdminScreen(
                            viewModel = viewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    else -> {
                        SalesToolsScreen(
                            viewModel = viewModel,
                            initialTab = "EMI",
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

