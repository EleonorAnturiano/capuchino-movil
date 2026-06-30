package com.scesi.horarios.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.scesi.horarios.ui.buscador.BuscadorScreen
import com.scesi.horarios.ui.buscador.BuscadorViewModel
import com.scesi.horarios.ui.buscador.BuscadorViewModelFactory
import com.scesi.horarios.ui.configuracion.ConfiguracionScreen
import com.scesi.horarios.ui.configuracion.ConfiguracionViewModel
import com.scesi.horarios.ui.configuracion.ConfiguracionViewModelFactory
import com.scesi.horarios.ui.detallecarrera.DetalleCarreraScreen
import com.scesi.horarios.ui.detallecarrera.DetalleCarreraViewModel
import com.scesi.horarios.ui.detallecarrera.DetalleCarreraViewModelFactory
import com.scesi.horarios.ui.organizador.OrganizadorScreen
import com.scesi.horarios.ui.organizador.OrganizadorViewModel
import com.scesi.horarios.ui.organizador.OrganizadorViewModelFactory
import com.scesi.horarios.ui.perfil.PerfilScreen

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: Int
) {
    object Buscador : BottomNavItem(Screen.Buscador.route, Icons.Default.Search, R.string.buscador)
    object Organizador : BottomNavItem(Screen.Organizador.route, Icons.Default.DateRange, R.string.organizador)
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
    val careerRepository = remember { CareerRepository(apiService, database.careerDao()) }
    val scheduleRepository = remember { ScheduleRepository(database.selectedGroupDao()) }

    val bottomNavItems = listOf(
        BottomNavItem.Buscador,
        BottomNavItem.Organizador,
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
                                        popUpTo(Screen.Buscador.route) { saveState = true }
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
            startDestination = Screen.Buscador.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Buscador.route) {
                val vm: BuscadorViewModel = viewModel(
                    factory = BuscadorViewModelFactory(careerRepository)
                )
                BuscadorScreen(
                    viewModel = vm,
                    onCareerClick = { career ->
                        navController.navigate(
                            Screen.DetalleCarrera.createRoute(career.code, career.name)
                        )
                    }
                )
            }

            composable(Screen.Organizador.route) {
                val vm: OrganizadorViewModel = viewModel(
                    factory = OrganizadorViewModelFactory(scheduleRepository)
                )
                OrganizadorScreen(viewModel = vm)
            }

            composable(Screen.Perfil.route) {
                PerfilScreen(
                    onNavigateToSettings = { navController.navigate(Screen.Configuracion.route) }
                )
            }

            composable(Screen.Configuracion.route) {
                val vm: ConfiguracionViewModel = viewModel(
                    factory = ConfiguracionViewModelFactory(preferencesManager, careerRepository)
                )
                ConfiguracionScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.DetalleCarrera.route,
                arguments = listOf(
                    navArgument("careerCode") { type = NavType.StringType },
                    navArgument("careerName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val vm: DetalleCarreraViewModel = viewModel(
                    factory = DetalleCarreraViewModelFactory(
                        savedStateHandle = backStackEntry.savedStateHandle,
                        careerRepository = careerRepository,
                        scheduleRepository = scheduleRepository
                    )
                )
                DetalleCarreraScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
