package com.scesi.horarios.ui.navigation

sealed class Screen(val route: String) {
    object Horarios : Screen("horarios")
    object Perfil : Screen("perfil")
    object Configuracion : Screen("configuracion")

    // Legacy routes (deprecated)
    @Deprecated("Use Horarios instead")
    object Buscador : Screen("buscador")
    @Deprecated("Use Horarios instead")
    object Organizador : Screen("organizador")

    object DetalleCarrera : Screen("detalle_carrera/{careerCode}/{careerName}") {
        fun createRoute(careerCode: Int, careerName: String): String {
            return "detalle_carrera/$careerCode/$careerName"
        }
    }
}
