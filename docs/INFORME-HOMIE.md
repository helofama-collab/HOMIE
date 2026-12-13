# Informe de la app de ejemplo Homie

Prototipo funcional en Android del proyecto de empresa *Homie* (Dayron, Yeison y Ahmed, 2.º DAM).
Reproduce los tres mockups de la Figura 1 del PDF y completa lo que hace falta para poder enseñar la app de principio a fin:
guardar viviendas, mapa, chat con el propietario, perfil y plan Premium.

## 1. Qué hace la app

| Pestaña / pantalla | Qué se ve | Qué se puede hacer |
|---|---|---|
| **Buscar → requisitos** (mockup 1) | «Hola, Laura», Alquilar/Comprar, zonas, presupuesto, «Vivo con», «Necesito», fianza, fecha de entrada | Cambiar cualquier requisito; el botón cuenta en directo las viviendas que encajan («Ver las 23 viviendas que encajan») |
| **Buscar → resultados** (mockup 2) | «23 viviendas encajan contigo», chips con el resumen de requisitos, tarjetas con «Encaja al 98 %» | Guardar (corazón), pasar a **mapa** (Gran Canaria y Tenerife, con zoom), botón de filtros que vuelve a los requisitos |
| **Ficha** (mockup 3) | Precio, estadísticas, «Por qué encaja contigo» con un ✓ por requisito, Carmen R. verificada | Guardar, «Escribir a Carmen», ver accesibilidad y condiciones del anunciante |
| **Guardadas** | Las viviendas guardadas | Abrir la ficha, quitar de guardadas |
| **Mensajes** | Conversaciones con punto de no leído y contador en la barra | Chat con aviso de seguridad; el anunciante responde solo a los 1,8 s |
| **Perfil** | Nombre editable, plan, requisitos, avisos, «Cómo elegimos tus viviendas» | Probar Premium (4,99 €/mes, sin cobro real), activar avisos, restablecer la demo |

Todo se guarda en el móvil (SharedPreferences): requisitos, favoritos, conversaciones, nombre y plan.

## 2. Cómo funciona el matching (`domain/Matcher.kt`)

1. **Filtro duro**: una vivienda solo aparece si cumple TODO lo que pide el usuario
   - misma operación (alquiler/compra) y una de las zonas elegidas;
   - precio ≤ presupuesto;
   - si vive con perro / gato, el anuncio los admite; con niños, al menos 2 habitaciones;
   - ascensor, planta baja o baño adaptado si se marcan;
   - fianza ≤ la elegida (1 mes, 2 meses o más).
   En compra no cuentan mascotas ni fianza. La fecha de entrada no descarta viviendas: solo baja la afinidad (punto 2).
2. **Porcentaje de afinidad** (50–100 %): parte de 100 y resta
   - hasta 3 puntos si el precio se acerca al tope del presupuesto (más del 75 %);
   - 1 punto por semana de espera desde la fecha de entrada (máx. 6).
3. **Motivos**: cada requisito cumplido genera una línea de «Por qué encaja contigo» (presupuesto, perros de hasta 20 kg, ascensor, fianza, fecha).
4. **Orden**: afinidad, luego precio, luego id (resultado estable).
5. **Sin resultados**: la app propone el presupuesto mínimo que daría alguna vivienda («Subir el presupuesto a …»).

**Matching justo** (apartado de ética del PDF): solo se usan los requisitos que da el usuario; nunca origen, nacionalidad ni
datos sensibles, y no se puntúa a las personas. Se explica en el perfil («Cómo elegimos tus viviendas»).

## 3. Datos de ejemplo (`data/SampleListings.kt`)

53 anuncios (43 de alquiler y 10 de compra) en Las Palmas de G.C., Telde, Arucas y otros municipios de Gran Canaria y Tenerife
(el piloto del PDF es Las Palmas y Santa Cruz). Las fechas de disponibilidad son **relativas a hoy**, así que la demo sale igual
cualquier día: con los requisitos por defecto (Las Palmas + Telde, 900 €, perro, ascensor, fianza 1 mes, entrada el día 1 dentro
de dos meses) salen **23 viviendas**, la primera **Guanarteme 850 € al 98 %** y la segunda **Jinámar 790 € al 94 %**, como en los mockups.

## 4. Mockup frente a app

| Elemento del mockup | En la app |
|---|---|
| Mascota + «Hola, Laura» | Mascota recortada del PDF; el nombre se cambia en Perfil |
| Chips de zona con «+ Zona» | «+ Zona» abre un diálogo con todos los municipios agrupados por isla |
| Deslizador 400 € – 1.500 € | Deslizador propio (Canvas), pasos de 50 €; en compra 60.000 € – 400.000 € |
| «Ver las 23 viviendas que encajan» | El número se calcula en directo (plural correcto: «Ver la vivienda que encaja») |
| Botones mapa y filtros | Mapa propio dibujado (sin Google Maps, sin claves ni Internet); filtros vuelve a requisitos |
| Fotos de las viviendas | Ilustraciones dibujadas con Canvas (5 estilos) en vez de fotos reales con derechos |
| «Propietario / Inmobiliaria verificada» | Etiqueta según el tipo de anunciante |
| Barra inferior Buscar · Guardadas · Mensajes · Perfil | Igual, con contador de mensajes sin leer |

Añadido y no visible en los mockups: fecha de entrada, ficha completa (accesibilidad y condiciones), chat, perfil, Premium,
modo oscuro y escalado de letra.

## 5. Accesibilidad (objetivo WCAG 2.2 AA del PDF)

- Zonas táctiles de al menos 44 dp en chips y 48 dp en botones de icono.
- Todos los iconos con descripción para TalkBack; chips con rol de interruptor/selección; títulos marcados como encabezado.
- El deslizador de presupuesto se puede mover con TalkBack (acción *setProgress*).
- Letra escalable: probada a 1,3×; los elementos de hueco fijo limitan la escala con `CapFontScale`.
- Modo oscuro propio con contraste suficiente.

## 6. Comprobaciones hechas

| Comprobación | Resultado |
|---|---|
| `gradlew assembleDebug testDebugUnitTest` | BUILD SUCCESSFUL, sin avisos del compilador de Kotlin |
| Tests unitarios (`MatcherTest`, `SpanishFormatTest`, `SampleListingsTest`) | 32 tests, 0 fallos |
| Emulador Pixel 9 (Android, 1080×2424) | Requisitos, resultados, ficha, mapa, guardadas, mensajes, chat (envío y respuesta automática) y perfil funcionan; sin cierres en logcat |
| Modo oscuro + letra 1,3× | Se ve bien, sin textos cortados en la pantalla de requisitos |
| Scroll de la ficha | La barra superior se vuelve sólida y el texto ya no pasa por debajo de los botones |

## 7. Lo que no se pudo probar o es simulado

- No hay servidor: anuncios, verificación de propietarios y respuestas del chat son de ejemplo.
- Premium no cobra nada (lo dice el propio diálogo); los avisos no envían notificaciones reales.
- No se probó en un móvil físico ni con TalkBack activado de principio a fin.
- La web que menciona el PDF no forma parte de este prototipo.
