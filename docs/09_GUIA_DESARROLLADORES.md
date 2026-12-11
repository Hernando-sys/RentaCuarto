# 09 · Guía para desarrolladores

## Recorrido del código

1. `MainActivity.kt` crea el entorno Compose.
2. `navigation/AppNavigation.kt` configura `NavHost`, rutas y fábricas manuales de ViewModels/repositorios.
3. La pantalla de `ui/` captura acciones y observa estado.
4. El ViewModel expone estado con `StateFlow`/`Flow` y ejecuta operaciones en corrutinas.
5. El Repository valida reglas y agrupa operaciones transaccionales.
6. Los DAO ejecutan consultas tipadas sobre Room.
7. Las Entity representan las tablas SQLite.

## Estructura actual

```text
app/src/main/java/com/rentacuarto/
├── MainActivity.kt
├── navigation/
│   ├── AppNavigation.kt
│   └── Routes.kt
├── data/
│   ├── local/
│   │   ├── RentaCuartoDatabase.kt
│   │   ├── entity/ (10 Entity)
│   │   └── dao/ (10 DAO)
│   └── repository/
│       ├── PropiedadesRepository.kt
│       ├── InquilinosRepository.kt
│       ├── ContratosRepository.kt
│       ├── CalculosCobros.kt
│       ├── CobrosRepository.kt
│       ├── GastosRepository.kt
│       └── ConsultasRepository.kt
├── ui/
│   ├── inicio/
│   ├── propiedades/
│   ├── contratos/
│   ├── economia/
│   ├── components/
│   └── theme/
└── util/
```

## Cómo añadir o modificar una funcionalidad

1. Identificar historia PB y RF/RN/RNF relacionados en `BACKLOG.md`.
2. Revisar criterios del UML y matriz de trazabilidad antes de modificar código.
3. Confirmar si existe Entity/DAO/Repository para evitar duplicar modelos.
4. Mantener SQL fuera de Composables y ViewModels.
5. Colocar reglas de negocio y transacciones en Repository; cálculos puros en utilidades testeables.
6. Exponer estado de carga/resultado/error de forma comprensible.
7. Añadir pruebas unitarias y/o instrumentadas según el nivel.
8. Comprobar navegación, estado vacío, accesibilidad y retroceso.
9. Actualizar documentos, abrir PR y solicitar revisión cruzada.

## Migraciones Room

La base actual está en **versión 3**. Si se modifica esquema:

1. Confirmar modelo de datos y necesidad del cambio.
2. Incrementar versión de Room.
3. Añadir migración incremental desde la última versión soportada.
4. Mantener `exportSchema = true` y versionar JSON de esquemas (actualmente es `false`; PBT03).
5. Añadir prueba de migración con datos representativos.
6. Nunca usar `fallbackToDestructiveMigration()` para ocultar errores de esquema.
7. Verificar FK, índices, índices únicos y datos existentes.

## Convenciones

- Código y textos en español, respetando nombres del dominio.
- `Screen` no conoce SQL; `DAO` no contiene lógica de negocio; `Repository` valida reglas y transacciones.
- No exponer mensajes SQLite/stack traces a la UI.
- Dinero en `Long` céntimos; conversiones por `DineroUtils`; evitar `Float`/`Double` para importes.
- Fechas ISO y `LocalDate`; periodos `YearMonth`.
- No crear columna `ocupada` en habitación ni saldo persistido redundante.
- Separar `origen=EFECTIVO` de `origen=GARANTIA`.
- Conservar historial y utilizar anulaciones lógicas para movimientos financieros.
- No incluir `.idea/`, `.gradle/`, `local.properties`, `.db`, claves ni datos reales en Git.

## Flujo Git

Rama por historia/tarea; PR con resumen, RF afectado, prueba ejecutada y evidencia. Un integrante distinto revisa cambios de contratos, importes y transacciones. No declarar aprobado un cambio por el mero hecho de compilar en el IDE.
