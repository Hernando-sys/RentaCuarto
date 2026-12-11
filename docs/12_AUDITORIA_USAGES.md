# 12 · Auditoría de referencias y funciones sin uso

## Principio

`Find Usages` es una referencia estática, no prueba absoluta de utilidad o inutilidad. Room genera implementaciones de DAO; Android invoca callbacks del ciclo de vida; Compose puede ejecutar funciones desde callbacks. No se agregan llamadas ficticias para elevar contadores.

## Conexiones estáticas relevantes encontradas

| Capa | Consumidor | Destino |
|---|---|---|
| `CobrosRepository` | `CobrosViewModel` | `CobrosScreen`, `RentaEconomica`, `GarantiasScreen` |
| `GastosRepository` | `GastosViewModel` / `ConsultasViewModel` | `GastosScreen`, `InformesScreen` |
| `ConsultasRepository` | `ConsultasViewModel` | `InformesScreen`, filtros de historial y consulta de cierre |
| `ContratosRepository` | `ContratosViewModel` | Formularios y finalización de contrato |
| `PropiedadesRepository` | `PropiedadesViewModel` | Listado, edición y archivo/reactivación |
| `CalculosCobros` | `CobrosRepository`, `ReconciliadorCobros` y pruebas unitarias | FIFO, saldo, estado de renta y resultado operativo |
| `ReconciliadorCobros` | `CobrosRepository` | Redistribución transaccional después de generar renta, corregir/anular abono, registrar devolución, modificar cargo y liquidar garantía |
| `RentaCuartoDatabase` | Android/Room y pruebas | Persistencia y migraciones |

## Procedimiento de verificación

1. En Android Studio ejecutar Find Usages (Alt+F7) sobre el símbolo.
2. Clasificar usos: producción UI, ViewModel, Repository, DAO/Room, test, framework o generación KSP.
3. Comprobar si el símbolo está expuesto por una interfaz/contrato.
4. Si carece de consumidores y no participa en contrato técnico, abrir una tarea de eliminación con pruebas de regresión.
5. No eliminar DAO/Entity por un contador de usos del IDE.
6. Registrar archivo, símbolo, evidencia y decisión.

## Resultado de la revisión estática 1.1.0

No se eliminó ningún símbolo por un contador de referencias aislado. Las funciones de repositorio/DAO pueden activarse por Compose, Navigation, Room o callbacks del framework. En la revisión del paquete se confirmó la conexión de los nuevos flujos de devolución, conciliación, alertas, informes por rango y gráfico. No se afirma que todos los símbolos se hayan auditado individualmente con Find Usages en Android Studio.

## Limitaciones

Esta guía no sustituye una inspección de todos los símbolos desde el IDE ni un análisis de cobertura. Las pruebas Android deben ejecutarse para acreditar los caminos que solo se activan mediante framework.


## Catálogo y utilidades revisadas en la consolidación 1.1.0

- `CategoriasGasto.valores` y `CategoriasGasto.contiene()` centralizan las seis categorías de RN13 para que la pantalla y el repositorio no mantengan listas divergentes.
- `PeriodosUtils.ultimosSeis()` se retiró porque la consulta seleccionable usa `PeriodosUtils.rango()` y no había consumidores de producción. Las pruebas quedaron enfocadas en el rango inclusivo realmente usado.
- `ContratoDao.contarSinFinalizar()` y `AplicacionAbonoDao.listarContratoAhora()` se conservaron: existen consumidores en pruebas instrumentadas y validan invariantes Room.
- `CalculosCobros.saldoContrato()` se conserva como función pura documentada de RN10 y tiene pruebas unitarias; no se elimina una regla de dominio por aparecer fuera de la UI.
