# DogApp

Agenda de atención veterinaria desarrollada en Kotlin para Android Studio. Miniproyecto 1 de Desarrollo de Aplicaciones para Dispositivos Móviles, Universidad del Valle.

La aplicación permite ingresar con biometría, registrar pacientes, consultar su ficha, actualizar sus datos y eliminar citas. La agenda se conserva localmente con Room y las fotografías se obtienen de Dog CEO según la raza seleccionada.

## Integrantes

| Integrante | Código | GitHub |
|---|---|---|
| Esteban Campino Cadena | 2369228 | [Esteban4-CRo](https://github.com/Esteban4-CRo) |
| Gustavo Salazar Urrutia | No suministrado | [Miuted-wakeup](https://github.com/Miuted-wakeup) |
| Samuel Esteban Grajales | 2369226 | [saesgru1025-design](https://github.com/saesgru1025-design) |
| Juan Pablo Giraldo | No suministrado | [pablg23](https://github.com/pablg23) |
| Jhoan Munoz Alzate | No suministrado | [jhoanmunoz24](https://github.com/jhoanmunoz24) |

## Abrir y ejecutar

1. Clonar este repositorio y abrir su carpeta raíz en Android Studio.
2. Usar JDK 17 o superior como Gradle JDK; se puede seleccionar el JBR incluido en Android Studio. Instalar Android SDK 36 desde SDK Manager.
3. Sincronizar Gradle. El Wrapper fija Gradle 8.11.1; no se necesita instalar Gradle globalmente.
4. Ejecutar la configuración `app` en Android 8.0 (API 26) o superior.
5. Registrar una huella en los ajustes de seguridad del teléfono o emulador. Pulsar la huella animada de DogApp para abrir el diálogo biométrico nativo.

Se necesita internet para descargar el catálogo y la fotografía al crear una cita o cambiar su raza. Consultar, eliminar y editar sin cambiar la raza funciona con los registros locales. Las imágenes previamente descargadas pueden estar disponibles en la caché de Coil; una imagen no disponible muestra el recurso local de respaldo.

No hay contraseñas de prueba, acceso simulado ni botón para omitir la biometría en la aplicación. La disponibilidad y modalidad de la biometría fuerte dependen del dispositivo. El sistema Android administra el sensor y las huellas; DogApp no almacena datos biométricos.

## Funciones

| Historia | Implementación |
|---|---|
| HU 1.0 | Login oscuro, imagen transparente, fuente Lilita One, animación Lottie y BiometricPrompt. Manejo de falta de sensor, huellas sin registrar, cancelación y rechazo. |
| HU 2.0 | Agenda reactiva, tarjetas con fotografía circular, turno autogenerado, estado vacío y acceso a nueva cita. Atrás envía la tarea al fondo. |
| HU 3.0 | Campos con etiquetas flotantes y límites 15/30/10, autocompletado por prefijo de dos letras, seis síntomas y guardado validado. |
| HU 4.0 | Fotografía y ficha superpuestas, propietario, teléfono, turno, eliminación inmediata y acceso a edición. |
| HU 5.0 | Precarga, conservación del síntoma y turno, actualización de imagen solo al cambiar de raza y retorno a la agenda. |

Los formularios conservan su contenido al recrear la pantalla. Los botones de escritura se deshabilitan durante la operación para evitar duplicados. Una falla al obtener la foto no deja registros parciales. La sesión se conserva durante cambios de configuración y vuelve a requerir autenticación tras la muerte del proceso.

## Arquitectura

```text
Fragments + ViewBinding + Navigation
                 |
            ViewModels
                 |
          CitaRepository
           /          \
     Room / SQLite    Retrofit / Dog CEO
```

- `data/local`: entidad, DAO y base de datos; esquema de versión 1 exportado en `app/schemas`.
- `data/remote`: contratos Retrofit y respuestas de API.
- `repository`: validación, catálogo de razas y coordinación de imagen/persistencia.
- `viewmodel`: estado de agenda y formularios, coroutines, StateFlow y SavedStateHandle.
- `ui`: cinco Fragments, adaptador con DiffUtil y componentes compartidos.

No se usa migración destructiva. Un cambio futuro del esquema debe aumentar su versión y añadir una migración explícita. La base de datos contiene datos personales de los propietarios: se excluye de respaldo y transferencia, no se registra en logs y no se envía a Dog CEO.

## API y decisiones de implementación

- Catálogo: `GET https://dog.ceo/api/breeds/list/all`.
- Foto por raza: `GET https://dog.ceo/api/breed/{raza}/images/random`.
- Foto por subraza: `GET https://dog.ceo/api/breed/{raza}/{subraza}/images/random`.

El endpoint general `breeds/image/random` citado en el enunciado devuelve cualquier raza; se utiliza el endpoint específico para cumplir el requisito de correspondencia entre raza y foto. Véase la [documentación de Dog CEO](https://dog.ceo/dog-api/documentation/breed).

La huella utiliza una animación JSON original en Lottie, incluida en el repositorio, en lugar de depender de un archivo descargable de LottieFiles. La cabeza de perro es un recurso generado para este proyecto. Las decisiones visuales y las licencias están en [docs/DESIGN.md](docs/DESIGN.md) y [docs/ASSETS.md](docs/ASSETS.md).

## Verificación

En Windows:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

En macOS/Linux, usar `./gradlew`. La segunda orden requiere un dispositivo o emulador conectado. Consultar [docs/VALIDACION.md](docs/VALIDACION.md) para resultados, cobertura y comprobaciones pendientes en hardware real.

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions compila, ejecuta las pruebas unitarias y Lint y publica el APK como artefacto de la ejecución. La versión de depuración sirve para instalar y sustentar el proyecto; no es una publicación firmada para Google Play.

## Organización del trabajo

La distribución de módulos sigue el documento de planificación: Samuel, base y login; Juan Pablo, Room y agenda; Gustavo, API y creación; Esteban, recursos y detalle; Jhoan, edición y pruebas. La correspondencia de tareas está en [docs/TRAZABILIDAD.md](docs/TRAZABILIDAD.md).

Esta entrega se preparó con asistencia de Codex. Los metadatos de autor de los commits se configuraron con las identidades suministradas por el solicitante; el push se realiza desde la cuenta autorizada de Esteban4-CRo. Estos metadatos no acreditan por sí solos contribuciones personales ni autenticación en las otras cuentas. Cada integrante debe revisar y comprender su módulo antes de la sustentación.

Jira queda fuera de esta entrega por instrucción expresa. No se han creado, asignado ni cerrado tareas allí. No se ha enviado ningún documento al campus virtual. El nombre oficial del equipo y los códigos faltantes deben completarse antes de la entrega académica.

## Capturas

Capturas del emulador Android 14 con datos de prueba.

<p><img src="docs/screenshots/files/01-login.png" width="210" alt="Login biométrico"> <img src="docs/screenshots/files/02-agenda.png" width="210" alt="Agenda de citas"> <img src="docs/screenshots/files/05-nueva-cita.png" width="210" alt="Formulario de nueva cita"></p>

[Documento de entrega preparado](docs/DogApp_entrega.pdf). Completar los datos académicos pendientes antes de enviarlo.
