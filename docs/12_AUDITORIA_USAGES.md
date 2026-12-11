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
| `CalculosCobros` | Repositorios y pruebas unitarias | FIFO, saldo y estado de renta |
| `RentaCuartoDatabase` | Android/Room y pruebas | Persistencia y migraciones |

## Procedimiento de verificación

1. En Android Studio ejecutar Find Usages (Alt+F7) sobre el símbolo.
2. Clasificar usos: producción UI, ViewModel, Repository, DAO/Room, test, framework o generación KSP.
3. Comprobar si el símbolo está expuesto por una interfaz/contrato.
4. Si carece de consumidores y no participa en contrato técnico, abrir una tarea de eliminación con pruebas de regresión.
5. No eliminar DAO/Entity por un contador de usos del IDE.
6. Registrar archivo, símbolo, evidencia y decisión.

## Limitaciones

Esta guía no sustituye una inspección de todos los símbolos desde el IDE ni un análisis de cobertura. Las pruebas Android deben ejecutarse para acreditar los caminos que solo se activan mediante framework.
