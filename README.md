# Habit Tracker App

Esta es una aplicación de seguimiento de hábitos desarrollada en Android usando Kotlin, Jetpack Compose, Room y Navigation Compose. A continuación se detalla cómo se resolvieron los requerimientos planteados:

## 1. Persistencia de Hábitos (Room)
Se implementó Room como ORM para la base de datos local. Se crearon dos entidades principales:
- `Habit`: Almacena la información básica del hábito (nombre, descripción, color, racha actual y mejor racha).
- `HabitHistory`: Registra el historial diario, guardando la fecha (`dateEpochDay`) en la que un hábito se marca como completado.
El DAO (`HabitDao`) maneja las consultas usando `Flow` para que la UI reaccione automáticamente a los cambios en la base de datos.

## 2. Añadir Historial por Días
El historial por días se logró creando la entidad `HabitHistory` relacionada a `Habit` mediante una clave foránea (Foreign Key). Cada vez que el usuario marca un hábito como completado en la `HomeScreen`, se inserta un registro en la tabla `habit_history` con la fecha actual (usando `LocalDate.now().toEpochDay()`).

## 3. Rachas (Streaks)
La lógica de rachas se maneja en el `HabitViewModel` dentro de la función `toggleHabitCompleted`. Al marcar un hábito como completado, se incrementa la propiedad `currentStreak` en la entidad `Habit`. Si el usuario lo desmarca, la racha disminuye. También se lleva el control de la `highestStreak` (Mejor Racha) usando `maxOf`. Esta información se refleja inmediatamente en la interfaz de usuario.

## 4. Filtros (Completados/No Completados)
En la pantalla principal (`HomeScreen`) se añadieron botones de tipo `FilterChip`. El estado del filtro se almacena en el `HabitViewModel` usando un `StateFlow` (`_filter`). 
Al dibujar la lista de hábitos con `LazyColumn`, el composable `HabitItem` evalúa si el hábito cumple con el filtro actual (usando el estado de completado de hoy) y, si no lo cumple, hace un retorno temprano (`return`), ocultándolo de la vista.

## 5. Cambio de Color al Marcar un Hábito
Cada hábito tiene un color asociado elegido por el usuario durante su creación (guardado como un valor numérico `Long` en Room). En `HabitItem`, cuando el hábito se marca como completado, el color de la tarjeta cambia a dicho color con opacidad (`Color(habit.color).copy(alpha = 0.8f)`). Si no está completado, mantiene el color por defecto de superficie variante (`MaterialTheme.colorScheme.surfaceVariant`).

---

## Requerimientos de Navegación y Arquitectura

1. **Navegación entre Pantallas & Paso de Parámetros**: Se implementó `NavHost` en `MainActivity.kt`. Se definieron rutas dinámicas como `add_edit_habit?habitId={habitId}` para pasar parámetros (como el ID del hábito) entre las pantallas.
2. **Buenas Prácticas (Sealed Class)**: Se creó una `sealed class Screen` en `Navigation.kt`. Esto proporciona una forma fuertemente tipada y segura de manejar las rutas (`Screen.Home`, `Screen.AddEditHabit`, `Screen.HabitDetail`).
3. **Manejo del Back Stack y Botón de Regreso**: En las pantallas secundarias (`AddEditHabitScreen` y `HabitDetailScreen`), tanto los botones de "Guardar/Eliminar" como el botón de retroceso en el `TopAppBar` utilizan `navController.popBackStack()`. Esto elimina la pantalla actual de la pila y regresa a la anterior de forma limpia.
4. **Persistencia y Arquitectura**: Se usó el patrón MVVM (Model-View-ViewModel). La capa de datos (Room) se comunica con el `HabitViewModel`, el cual expone flujos de datos reactivos (`StateFlow`) a la UI de Compose.

El código de cada archivo se encuentra debidamente documentado con comentarios explicando su funcionalidad principal.
