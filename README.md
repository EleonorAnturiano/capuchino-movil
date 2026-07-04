# App de Horarios SCESI

Aplicación Android nativa para consultar y armar horarios universitarios de la FCyT.

## Características

- Consultar oferta de horarios por carrera
- Seleccionar grupos de cada materia
- Armar horario semanal personalizado
- Detección automática de colisiones entre clases
- Soporte offline con caché local
- Tema claro/oscuro

## Stack Tecnológico

- **Plataforma:** Android Nativo
- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Arquitectura:** MVVM (capas)
- **Navegación:** Navigation Compose
- **Estado:** ViewModel + StateFlow
- **Red:** Retrofit + OkHttp
- **Persistencia:** Room + DataStore
- **Serialización:** Kotlinx Serialization

## Requisitos

- Android Studio Flamingo o superior
- JDK 17
- Android SDK 24+
- Gradle 8.2+

## Instalación

1. Clonar el repositorio
2. Abrir el proyecto en Android Studio
3. Sincronizar Gradle
4. Ejecutar en emulador o dispositivo físico

## Estructura del Proyecto

```
com.scesi.horarios/
├── core/           # Configuración de red, BD, DataStore
├── domain/         # Modelos de dominio
├── data/           # DTOs, mappers, repositorios
└── ui/             # Pantallas, ViewModels, navegación
```

## Build

```bash
./gradlew assembleDebug
```

## Versión

1.0.0

## Créditos

Proyecto formativo SCESI - Área de Desarrollo Móvil
