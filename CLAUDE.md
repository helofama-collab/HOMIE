# Homie

App Android de ejemplo (Kotlin + Jetpack Compose, paquete `com.example.homie`, minSdk 26) del proyecto de empresa **Homie**:
plataforma de alquiler de larga duración y compra de vivienda en Canarias que cruza los requisitos del inquilino
(presupuesto, zona, mascotas, accesibilidad, fianza y fecha) con las condiciones del propietario y **solo enseña las viviendas
que encajan**, con su porcentaje de afinidad. Funciona sin Internet: los anuncios son de ejemplo y el chat responde solo.

## Dónde está cada cosa

- `docs/Proyecto_Empresa_Homie.pdf` — documento del proyecto de empresa (la app debe cumplirlo).
  Para leerlo sin `pdftoppm`: `pdftotext -layout -enc UTF-8 docs/Proyecto_Empresa_Homie.pdf salida.txt`.
- `docs/mockups/*.png` — los 3 mockups de la Figura 1 (requisitos, resultados, ficha) y el prototipo completo.
  **Si PDF y mockups se contradicen, manda el mockup.**
- `docs/INFORME-HOMIE.md` — informe con las decisiones, cómo funciona el matching, mockup frente a app y qué se probó. Mantenerlo al día.

## Compilar y probar

```
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
gradlew.bat assembleDebug testDebugUnitTest
```

- Java: el JDK de Android Studio (`jbr`); el proyecto lo pide en `gradle/gradle-daemon-jvm.properties`.
- **No cambiar** versiones de Gradle, AGP, Kotlin ni `compileSdk`/`targetSdk` (37). Dependencias nuevas, solo por `gradle/libs.versions.toml`.
- Tests unitarios: `app/src/test/java/com/example/homie/` (32 tests, JUnit 4, sin Android). Informe HTML en `app/build/reports/tests/`.
- Si `gradlew` falla con `Unable to establish loopback connection`: el `TEMP` en formato corto 8.3 rompe los sockets AF_UNIX del JDK.
  Exportar `JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=%USERPROFILE%\.gradle\jdk-sockets` (carpeta corta ya existente).

## Estructura (`app/src/main/java/com/example/homie/`)

| Carpeta | Contenido |
|---|---|
| `domain/` | **Lógica pura, sin `android.*`, con tests**: `Model` (zonas, requisitos, anuncio, rangos de presupuesto), `Matcher` (filtro + porcentaje + motivos), `SpanishFormat` |
| `data/` | `SampleListings` (53 anuncios de ejemplo, fechas relativas a hoy), `HomiePrefs` (SharedPreferences), `Chat` (conversaciones en JSON) |
| `ui/` | `HomieApp` (pestañas y pila de pantallas), `HomieViewModel` (todo el estado), `Navigation`, `Texts` (frases que dependen de los datos) |
| `ui/theme/` | `Color` (`HomieColors` claro/oscuro), `Type` (`HomieText`), `Theme` |
| `ui/components/` | Chips, botones, `BudgetSlider`, `HouseIllustration` (dibujo de la vivienda en Canvas), `ListingCard`, `BottomNavBar`, `CapFontScale` |
| `ui/<pantalla>/` | `search/` (mockup 1 + diálogo de zonas), `results/` (mockup 2 + mapa), `detail/` (mockup 3), `saved/`, `messages/` (lista + chat), `profile/` |

## Reglas del proyecto

- **Textos**: todos en español en `res/values/strings.xml` (plurales con `plurals`, meses como `string-array`).
- **Números**: formato español escrito a mano (`SpanishFormat`): `1.500 €`, `98 %`, con espacio duro.
- **Colores**: los de la marca (azul marino, rojo teja, beige, amarillo) en `ui/theme/Color.kt`. Sin color dinámico.
- **Iconos**: vector drawables propios en `res/drawable/ic_*.xml`; la mascota y el logo son PNG sacados del PDF.
- **Matching justo**: solo se usan los requisitos que da el usuario. Nunca datos sensibles ni puntuación de personas.
- **Datos de ejemplo**: con los requisitos por defecto deben salir **23 viviendas**, la primera Guanarteme al 98 % y la segunda
  Jinámar al 94 %, como en los mockups, sea cual sea el día (lo comprueba `SampleListingsTest`).
- Navegación sin librería: `Route` + una pila por pestaña en el ViewModel; el botón atrás del sistema la respeta.

## Probar en el emulador

- `adb install -r app\build\outputs\apk\debug\app-debug.apk` y `adb shell am start -n com.example.homie/.MainActivity`.
- Modo oscuro: `adb shell cmd uimode night yes|no`. Letra grande: `adb shell settings put system font_scale 1.3` (volver con `1.0`).
- Perfil → «Restablecer la demo» deja la app como recién instalada (Laura, requisitos del mockup, chat de ejemplo).
