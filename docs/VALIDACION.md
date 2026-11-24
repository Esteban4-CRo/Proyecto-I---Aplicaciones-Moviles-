# Validación de DogApp

Entorno: Windows, Android Studio JBR, Gradle 8.11.1, SDK de compilación 36 y emulador Pixel 6 con Android 14 / API 34.

## Pruebas automáticas

| Comprobación | Resultado | Evidencia |
|---|---|---|
| APK de depuración | Compilación correcta | `app/build/outputs/apk/debug/app-debug.apk` |
| Pruebas JVM | 12 pruebas aprobadas | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Android Lint | Sin errores; advertencias de versiones y optimización | `app/build/reports/lint-results-debug.html` |
| Dog CEO desde Android | Aprobada | `LiveApiSmokeTest`: catálogo, fotografía de Akita, guardado y limpieza |
| Room en Android | Aprobada | `RoomCrudTest`: insertar, reabrir base, observar, actualizar y eliminar |
| Pantallas en Android | Aprobada | `AppFlowTest`: login visible, agenda, ficha, edición, recreación, eliminación y validación de formulario |

Las pruebas del repositorio verifican turnos autogenerados, normalización de texto, límites, validación de teléfono y síntoma, rutas de subrazas, cambio de imagen, edición sin conexión cuando se conserva la raza, eliminación selectiva y ausencia de escrituras parciales ante errores de red. MockWebServer comprueba los contratos Retrofit sin depender de la API pública.

La prueba instrumentada de pantallas establece una sesión autenticada exclusivamente desde el APK de pruebas para aislar la biometría. Esto **no constituye evidencia de autenticación con una huella real**. No existe ese acceso en el código de producción. Ejecutar las pruebas instrumentadas en un emulador de pruebas dedicado, sin datos personales.

## Reproducción

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

Alternativa para conservar capturas tras la ejecución (Android SDK `platform-tools` en PATH):

```powershell
.\gradlew.bat assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e liveApi true com.dogapp.test/androidx.test.runner.AndroidJUnitRunner
adb pull /sdcard/Android/data/com.dogapp/files/ ./capturas
```

## Verificación pendiente en dispositivo físico

1. Registrar una huella, abrir DogApp y verificar el título, subtítulo y botón Cancelar del diálogo nativo.
2. Cancelar y presentar una huella incorrecta: la agenda debe permanecer inaccesible. Presentar la correcta: debe abrir la agenda.
3. Pulsar Atrás desde la agenda: debe verse el escritorio, nunca el login. Matar el proceso y abrir de nuevo: debe pedir autenticación.
4. Crear una cita usando el catálogo real y verificar la imagen de la raza. Desconectar internet durante otra creación: comprobar el mensaje, conservar campos y reintentar.
5. Editar sin cambiar raza con internet desconectado; comprobar que mantiene turno e imagen. Cambiar raza con internet conectado y verificar foto nueva.
6. Probar tamaño de fuente ampliado, TalkBack, pantalla pequeña y horizontal. Confirmar que se puede desplazar hasta Guardar y que el teclado no cubre los controles.

## Alcance académico

La ejecución en teléfono físico, validación del sensor, aceptación por parte de los integrantes y sustentación son actividades pendientes del equipo. La gestión del tablero y el envío al campus no se realizaron. No se sustituyen esas actividades por estados de completado ficticios.

La comprobación de red real es optativa: se activa con `-e liveApi true`. Sin ese argumento se omite y las otras dos pruebas instrumentadas permanecen independientes de la disponibilidad de Dog CEO.
