package com.scesi.horarios.ui.navigation

sealed class Screen(val route: String) {
    object Buscador : Screen("buscador")
    object Organizador : Screen("organizador")
    object Perfil : Screen("perfil")
    object Configuracion : Screen("configuracion")

    object DetalleCarrera : Screen("detalle_carrera/{careerCode}/{careerName}") {
        fun createRoute(careerCode: Int, careerName: String): String {
            return "detalle_carrera/$careerCode/$careerName"
        }
    }
}
