# Trazabilidad del miniproyecto

Identificadores tomados del PDF de planificación; son referencias documentales, no estados de Jira. Los nombres completos del README prevalecen sobre las abreviaturas del PDF.

| Tareas | Responsable del módulo | Evidencia local |
|---|---|---|
| MP1-01, 02 | Samuel Esteban Grajales | Gradle Wrapper, configuración app, nav_graph.xml y cinco Fragments |
| MP1-03 | Juan Pablo Giraldo | CitaEntity, CitaDao, AppDatabase, CitaRepository y esquema Room |
| MP1-04 | Gustavo Salazar Urrutia | DogApi, cliente Retrofit, catálogo y endpoints por raza/subraza |
| MP1-05 | Esteban Campino Cadena | Recursos de color, fuente, encabezados y ProgressBar |
| MP1-06 a 12 | Samuel Esteban Grajales | LoginFragment, Lottie, BiometricPrompt e ícono propio |
| MP1-13 a 18 | Juan Pablo Giraldo | HomeFragment, CitaAdapter, StateFlow de Room y botón Atrás |
| MP1-19 a 27 | Gustavo Salazar Urrutia | NewFragment, FormViewModel, autocompletado y validación |
| MP1-28 a 32 | Esteban Campino Cadena | DetailFragment, foto superpuesta y eliminación persistente |
| MP1-33 a 39 | Jhoan Munoz Alzate | EditFragment, precarga, conservación del turno y actualización |
| MP1-40 | Jhoan Munoz Alzate | Pruebas JVM, Room y flujo de pantallas; biometría física pendiente |
| MP1-41 | Esteban Campino Cadena | Revisión de pantallazos y capturas del emulador; hardware y accesibilidad pendientes |
| MP1-42 | Juan Pablo Giraldo | Historial Git; gestión de Jira excluida por solicitud del usuario |
| MP1-43 | Jhoan Munoz Alzate | Documento de entrega local; nombre oficial, enlace Jira y envío al campus pendientes |

## Diferencias explícitas frente al documento

1. Se consulta el endpoint de foto por raza, corrigiendo la referencia al endpoint aleatorio general.
2. Se incluye una animación Lottie original en lugar de una descarga de LottieFiles.
3. No se inventan códigos estudiantiles, nombre de equipo, enlace de tablero, estados de tareas ni participación personal.
4. La edición conserva el síntoma original porque HU 5.0 solo especifica modificar los cuatro campos de texto.
5. Teléfono acepta de uno a diez dígitos: el enunciado fija un máximo, no exige exactamente diez.
6. Una raza debe corresponder al catálogo; no se almacenan rutas arbitrarias en la API.
