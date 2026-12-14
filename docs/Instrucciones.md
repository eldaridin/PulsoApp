Actúa como un desarrollador Senior Android especialista en Kotlin y Jetpack Compose (Material 3). Tu objetivo es construir la interfaz de usuario completa y funcional de la aplicación móvil de finanzas personales llamada **"pulso."**, replicando con precisión el diseño, paleta de colores, jerarquía visual y componentes de las 3 pantallas de referencia, iniciando **todos los valores numéricos y listas en cero (estado limpio)** y utilizando **Pesos Chilenos (CLP)** como moneda.

### 1. Stack Técnico y Reglas Generales
- **Lenguaje y UI:** Kotlin + Jetpack Compose + Material 3.
- **Arquitectura:** MVVM con flujo de datos unidireccional (`StateFlow`) y navegación mediante `NavHost` (o estado de pestañas).
- **Cero datos ficticios (Clean State):** No cargues gastos ni ingresos de prueba. Todos los balances, ingresos, totales por categoría y listas de movimientos deben iniciar en `$0` / vacíos.
- **Fechas dinámicas:** Usa `java.time.LocalDate.now()` formateado en español para el mes actual en el Dashboard (ej. `"Diciembre 2026"`), la fecha de registro en el modal (ej. `"14 de diciembre de 2026"`) y la navegación de meses anteriores en el historial.
- **Formato numérico y moneda (CLP):** Formato chileno (`es-CL`) con signo `$` al inicio, punto para miles y **sin decimales** (ej. `$0`, `$25.990`, `-$12.500`). Usa `Long` o `BigDecimal` (con escala 0) para todos los cálculos financieros.

---

### 2. Sistema de Diseño (Design Tokens)
Configura estos colores exactos en `Theme.kt` / `Color.kt`:
- **NavyDark (Header superior):** `#131C2B`
- **NavySurface (Contenedores dentro del header):** `#1E293B`
- **CanvasLight (Fondo principal claro):** `#F6F7F2`
- **CardWhite (Superficie de tarjetas):** `#FFFFFF`
- **BorderSubtle (Bordes de tarjetas y divisores):** `#E5E7EB`
- **LimePrimary (Acento principal, botón +, CTA guardar, símbolo $):** `#D9F96B`
- **LimeSoftSurface (Fondo de selección, balance de cierre e importe):** `#EBF5D5`
- **LimeBorder (Borde activo de categoría e importe):** `#9DC44D`
- **TextPrimary (Texto principal oscuro):** `#111827`
- **TextSecondary (Subtítulos y etiquetas apagadas):** `#6B7280`
- **TextOnDarkMuted (Etiquetas dentro del header oscuro):** `#94A3B8`
- **KeypadBackground (Fondo del teclado numérico):** `#E5E7DF`

#### Catálogo de Categorías (Nombre, Color de punto/barra, Color de fondo de icono, Icono)
1. **Alquiler:** Punto `#B5D957` | Fondo icono `#F1F8E2` | Icono: Casa (`Icons.Outlined.Home`)
2. **Comida:** Punto `#5BB5A2` | Fondo icono `#E6F5F1` | Icono: Cubiertos (`Icons.Outlined.Restaurant`)
3. **Ahorro:** Punto `#8FA8E8` | Fondo icono `#EDF1FC` | Icono: Hucha/Calendario (`Icons.Outlined.Savings`)
4. **Gastos comunes:** Punto `#E8C15A` | Fondo icono `#FCF6E6` | Icono: Recibo (`Icons.Outlined.ReceiptLong`)
5. **Transporte:** Punto `#E89288` | Fondo icono `#FCECEB` | Icono: Autobús (`Icons.Outlined.DirectionsBus`)
6. **Gasto libre:** Punto `#B8A2E8` | Fondo icono `#F2EEFC` | Icono: Estrella (`Icons.Outlined.StarOutline`)
7. **Suscripciones:** Punto `#E8965A` | Fondo icono `#FCEEE6` | Icono: Sincronización (`Icons.Outlined.Autorenew`)

---

### 3. Especificación Detallada de Pantallas (Estado Inicial en $0)

#### Pantalla 1: Inicio (Dashboard Principal)
- **Bloque Superior Oscuro (`#131C2B`, padding horizontal `20.dp`):**
  1. **Top Bar:** A la izquierda, icono cuadrado redondeado (`8.dp`) en `#D9F96B` con 3 barras verticales ascendentes en `#131C2B` + texto `"pulso."` en blanco (`22.sp`, ExtraBold). A la derecha, botón píldora en `#1E293B` con icono de calendario y el mes/año actual.
  2. **Balance:** Etiqueta `"BALANCE DEL MES"` (`11.sp`, uppercase, letterSpacing `1.sp`, `#94A3B8`). Debajo, el símbolo `"$"` en `#D9F96B` (`26.sp`, Bold) seguido de la cifra grande iniciando en `"0"` en blanco (`44.sp`, ExtraBold). Debajo, flecha diagonal `↗` en `#D9F96B` + texto `"Disponible después de gastos y ahorro"` (`12.sp`, `#94A3B8`).
  3. **Tarjeta Resumen Ingresos/Gastos (Interactiva):** Contenedor redondeado (`16.dp`) en `#1E293B` con borde sutil, dividido en dos columnas iguales por una línea vertical:
     - *Izquierda (Clickable):* Icono flecha `↙` dentro de cuadrado redondeado oscuro + etiqueta `"Ingresos"` + monto inicial `"$0"` (blanco, Bold). **Al pulsar sobre esta columna, debe abrirse un modal o diálogo con el teclado numérico para que el usuario ingrese o edite sus ingresos del mes**, recalculando automáticamente el `Balance del mes` (`Ingresos - Gastos y ahorro`).
     - *Derecha:* Icono flecha `↗` dentro de cuadrado redondeado oscuro + etiqueta `"Gastos y ahorro"` + monto inicial `"$0"` (blanco, Bold).
- **Cuerpo Inferior Claro (`#F6F7F2`, scrollable):**
  1. **Sección "Por categoría":** Título `"Por categoría"` (`18.sp`, Bold) a la izquierda y badge píldora con el mes actual en mayúsculas (`#E5E7EB`, texto `#4B5563`, `11.sp`, Bold) a la derecha.
  2. **Tarjeta de Desglose (`CardWhite`, `16.dp` radius):**
     - **Barra horizontal segmentada (`8.dp` de alto):** Cuando el total de gastos sea `$0`, renderiza una barra vacía continua en gris neutro (`#E5E7EB`) sin errores de división por cero. A medida que se registren gastos, divide la barra proporcionalmente con los colores de cada categoría.
     - **Cuadrícula de 2 columnas:** Muestra las 7 categorías todas iniciando en `"$0"`:
       - Columna 1: Alquiler (`$0`), Ahorro (`$0`), Transporte (`$0`), Suscripciones (`$0`).
       - Columna 2: Comida (`$0`), Gastos comunes (`$0`), Gasto libre (`$0`).
  3. **Sección "Últimos movimientos":** Título `"Últimos movimientos"` (`18.sp`, Bold) a la izquierda y botón `"Ver todo >"` (`13.sp`, verde oliva `#5C7A29`) a la derecha.
  4. **Tarjeta de Movimientos (`CardWhite`, `16.dp` radius):**
     - **Estado vacío (cuando no hay registros):** Muestra un contenedor centrado con un icono sutil y el texto `"Aún no tienes gastos registrados este mes"` (`13.sp`, `#6B7280`).
     - **Estado con datos:** Lista con divisores finos (`#F3F4F6`) mostrando icono en caja redondeada (`40.dp`), título del gasto, `"Categoría · fecha"` y monto negativo en negrita (ej. `"-$12.500"`).
- **Barra de Navegación Inferior:**
  - Izquierda: Tab `"Inicio"` con píldora activa `#EBF5D5`.
  - Centro: Botón flotante prominente cuadrado redondeado (`56.dp`, radius `18.dp`) en `#D9F96B` con icono `+` en `#111827`.
  - Derecha: Tab `"Historial"` en gris inactivo.

---

#### Pantalla 2: Modal "Nuevo gasto" (Bottom Sheet)
Se abre al pulsar el botón `+` del dashboard como un `ModalBottomSheet` blanco con esquinas superiores redondeadas (`24.dp`) y handle superior gris:
1. **Cabecera:** Título `"Nuevo gasto"` (`22.sp`, ExtraBold) y subtítulo con la fecha actual (`13.sp`, `#6B7280`). A la derecha, botón circular gris claro (`#F3F4F6`, `36.dp`) con icono `✕`.
2. **Caja de Importe:** Contenedor redondeado (`16.dp`) con fondo `#EBF5D5`, borde de `1.5.dp` en `#9DC44D` y padding `16.dp`:
   - Etiqueta superior: `"IMPORTE"` (`11.sp`, uppercase, Bold, `#4D6B1D`).
   - Valor: Símbolo `"$"` (`24.sp`, Bold, `#658C26`), cifra inicial `"0"` (`36.sp`, ExtraBold, `#111827`) formateada automáticamente con puntos de miles mientras se escribe (ej. `"15.000"`), seguida de una barra vertical de cursor (`#658C26`).
3. **Selector de Categoría:**
   - Etiqueta `"Categoría"` (`14.sp`, Bold).
   - Cuadrícula de chips (`2 filas`: arriba 4 chips `[Gastos comunes, Alquiler, Suscripciones, Ahorro]`; abajo 3 chips `[Transporte, Comida, Gasto libre]`).
   - Ninguna categoría viene seleccionada por defecto (al tocar una, muestra fondo `#EBF5D5`, borde `#9DC44D` y check `✓` en la esquina superior derecha).
4. **Campo Descripción:** `OutlinedTextField` redondeado (`14.dp`), icono de lápiz `✎` y placeholder `"Descripción (opcional)"` (si se deja vacío al guardar, usará el nombre de la categoría como título del movimiento).
5. **Botón Principal:** Botón de ancho completo (`52.dp` alto, radius `16.dp`), fondo `#D9F96B`, texto `"✓ Guardar gasto"`. **Debe permanecer deshabilitado (`enabled = false`, opacidad reducida) mientras el importe sea `$0` o no se haya elegido una categoría.** Al guardar, suma el gasto, actualiza el balance, actualiza la barra por categoría y cierra el modal.
6. **Teclado Numérico Integrado (Adaptado a CLP):** Pegado al borde inferior sobre fondo `#E5E7DF` con padding `12.dp`. Cuadrícula de 4x3 teclas blancas (`1`–`9`, `000` en la esquina inferior izquierda en lugar de coma decimal, `0` al centro, y retroceso `⌫` en `#D5D8CE` a la derecha) que construye el monto entero en tiempo real.

---

#### Pantalla 3: Historial Mensual
Se activa al pulsar el tab `"Historial"`:
- **Bloque Superior Oscuro (`#131C2B`):**
  1. Etiqueta superior: `"ARCHIVO DE GASTOS"` (`11.sp`, uppercase, Bold, `#D9F96B`).
  2. Título: `"Historial mensual"` (`28.sp`, ExtraBold, blanco).
  3. **Selector de Mes:** Barra redondeada (`14.dp`) en `#1E293B` con flecha izquierda `<`, centro con icono de calendario + mes seleccionado + chevron `⌄`, y flecha derecha `>`.
- **Cuerpo Inferior Claro (`#F6F7F2`):**
  1. **Tarjeta Balance de Cierre:** Contenedor redondeado (`16.dp`) en `#EBF5D5` con borde `#CBE09E`:
     - Fila superior: `"BALANCE DE CIERRE"` a la izquierda y badge `"Mes cerrado"` (o `"Mes en curso"` si es el mes actual) a la derecha.
     - Monto principal iniciando en `"$0"` (`34.sp`, ExtraBold, `#111827`).
     - Fila inferior en 2 columnas: `"Ingresos"` (`$0`) y `"Gastos y ahorro"` (`$0`).
  2. **Cabecera de Movimientos:** `"Movimientos"` a la izquierda y mes seleccionado en mayúsculas a la derecha.
  3. **Tarjeta de Movimientos Agrupados (`CardWhite`, `16.dp` radius):**
     - Si el mes seleccionado tiene movimientos, agrúpalos dinámicamente bajo los encabezados `"ÚLTIMA SEMANA"` (días 16 al 31) y `"PRIMERA QUINCENA"` (días 1 al 15).
     - Si el mes seleccionado no tiene movimientos, muestra el estado vacío `"Sin movimientos registrados en este mes"`.
- **Barra de Navegación Inferior:** Misma barra blanca de 2 tabs (`Inicio` inactivo y `Historial` activo con píldora `#EBF5D5`), sin el botón `+`.

---

### 4. Entregables Esperados
Genera el código limpio, modular y compilable en Kotlin organizándolo en:
1. `ui/theme/Color.kt` y `Theme.kt`
2. `util/CurrencyFormatter.kt` (formateador CLP con `NumberFormat.getInstance(Locale("es", "CL"))` y prefijo `$`)
3. `model/ExpenseModels.kt` (modelos con estado inicial limpio en `$0`)
4. `viewmodel/PulsoViewModel.kt` (lógica reactiva para ingresar/editar ingresos mensuales, registrar gastos, calcular balances y filtrar historial por mes)
5. `ui/components/` (`CategoryProgressBar`, `TransactionRow`, `CustomNumericKeypad`, `PulsoBottomBar`, `EditIncomeSheet`)
6. `ui/screens/DashboardScreen.kt`, `NewExpenseSheet.kt` y `HistoryScreen.kt`
7. `MainActivity.kt` integrando toda la aplicación funcional.