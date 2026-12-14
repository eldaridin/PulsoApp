# PulsoApp

Aplicación Android para registrar gastos y controlar el balance mensual.

## Stack

- Kotlin
- Jetpack Compose con Material 3
- AndroidX Lifecycle + ViewModel (`StateFlow`)
- Gradle Kotlin DSL
- `minSdk 26`, `targetSdk 37`, `compileSdk 37`
- Java 11

## Arquitectura

La UI usa Jetpack Compose y observa estado expuesto por `PulsoViewModel`. El ViewModel concentra la lógica de pantalla: selección de mes, alta y edición de gastos, edición de ingreso mensual y cálculo de totales.

`PulsoStorage` guarda el estado en un archivo JSON (`pulso_state.json`) dentro de `filesDir`. La app no usa red ni base de datos externa.

## Funcionalidad

- Dashboard del mes actual: ingreso, total gastado, balance y acumulados por categoría.
- Historial mensual con navegación entre meses.
- Registro, edición y eliminación de gastos.
- Edición del ingreso por mes.

## Modelo de datos

- `Expense`: `id`, `amount`, `category`, `description`, `date`.
- `ExpenseCategory`: categorías fijas con etiqueta, color e icono.
- Ingreso mensual indexado por `YearMonth`.

## Estructura

```text
app/src/main/java/com/example/pulsoapp/
├── data/        Persistencia local (JSON)
├── model/       Estado y modelos de dominio
├── ui/          Pantallas, componentes y tema Compose
├── util/        Formateo y utilidades
└── viewmodel/   Estado de UI y operaciones
```
