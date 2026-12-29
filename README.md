# Cinefalo · Android starter

Primera entrega del proyecto Cinefalo: aplicación Android con una base compartida para móvil y Android TV.

## Incluye
- Proyecto Android Studio con Kotlin y Jetpack Compose.
- Navegación inicial: Inicio, Catálogo, Mi lista, Complementos y Ajustes.
- Interfaz oscura cinematográfica adaptable a pantallas grandes.
- Pantalla de complementos con controles locales de activar/desactivar y cambiar orden.
- Diálogo de demostración para añadir una dirección de addon.

## Importante
Esta entrega es un **prototipo visual y de navegación**, no un cliente Stremio terminado.
Todavía no autentica cuentas Stremio, no instala ni consulta addons reales, no conecta Debrid y no reproduce contenido. Los controles de addons son demostrativos y se reinician al cerrar la app.

## Abrir
1. Descomprime el ZIP.
2. Abre la carpeta `Cinefalo_Android_Starter` desde Android Studio.
3. Deja que Gradle sincronice las dependencias.
4. Ejecuta en un dispositivo Android o emulador.

El proyecto requiere Android Studio reciente y Android SDK 36. Si el catálogo de dependencias no está disponible en tu instalación, actualiza las versiones desde el gestor de SDK/Gradle.

## Próximas fases
1. Investigar e implementar autenticación compatible con cuentas Stremio.
2. Implementar cliente de protocolo de addons y persistencia local.
3. Integrar servicios Debrid mediante sus mecanismos oficiales.
4. Integrar Media3/ExoPlayer y metadatos reales.
5. Pulir navegación con mando, accesibilidad y rendimiento en Android TV.
