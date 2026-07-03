package com.scesi.horarios.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scesi.horarios.R
import com.scesi.horarios.core.database.HorariosDatabase
import com.scesi.horarios.core.datastore.PreferencesManager
import com.scesi.horarios.core.network.NetworkModule
import com.scesi.horarios.data.repository.CareerRepository
import com.scesi.horarios.data.repository.ScheduleRepository
import com.scesi.horarios.ui.configuracion.ConfiguracionScreen
import com.scesi.horarios.ui.configuracion.ConfiguracionViewModel
import com.scesi.horarios.ui.configuracion.ConfiguracionViewModelFactory
import com.scesi.horarios.ui.horarios.HorariosScreen
import com.scesi.horarios.ui.horarios.HorariosViewModel
import com.scesi.horarios.ui.horarios.HorariosViewModelFactory
import com.scesi.horarios.ui.perfil.PerfilScreen

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: Int
) {
    object Horarios : BottomNavItem(Screen.Horarios.route, Icons.Default.DateRange, R.string.organizador)
    object Perfil : BottomNavItem(Screen.Perfil.route, Icons.Default.Person, R.string.perfil)
}

@Composable
fun AppNavigation(
    database: HorariosDatabase,
    preferencesManager: PreferencesManager
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val apiService = NetworkModule.provideApiService()
    val careerRepository = CareerRepository(apiService, database.careerDao())
    val scheduleRepository = ScheduleRepository(database.selectedGroupDao())

    val bottomNavItems = listOf(
        BottomNavItem.Horarios,
        BottomNavItem.Perfil
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.label)) },
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Horarios.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Horarios.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Horarios.route) {
                val viewModel: HorariosViewModel = viewModel(
                    factory = HorariosViewModelFactory(careerRepository, scheduleRepository)
                )
                HorariosScreen(viewModel = viewModel)
            }

            composable(Screen.Perfil.route) {
                PerfilScreen(
                    onNavigateToSettings = {
                        navController.navigate(Screen.Configuracion.route)
                    }
                )
            }

            composable(Screen.Configuracion.route) {
                val viewModel: ConfiguracionViewModel = viewModel(
                    factory = ConfiguracionViewModelFactory(preferencesManager, careerRepository)
                )
                ConfiguracionScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

        }
    }
}
