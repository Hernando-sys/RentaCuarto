# Diagramas UML y de procesos

El catálogo conserva las 18 figuras del UML académico. Las figuras 13, 15 y 17 se actualizaron para reflejar las clases y el esquema físico Room v4; la 07 incorpora el flujo de devolución de abonos. Las restantes mantienen su contenido académico base. Los diagramas no constituyen pruebas de ejecución.

| Archivo | Figura | Sección UML |
|---|---|---|
| [01-modelo-conceptual.png](01-modelo-conceptual.png) | Modelo conceptual | 4 |
| [02-casos-de-uso.png](02-casos-de-uso.png) | Casos de uso | 5.2 |
| [03-flujo-operativo.png](03-flujo-operativo.png) | Proceso integral | 5.4 |
| [04-actividad-registrar-contrato.png](04-actividad-registrar-contrato.png) | Registrar contrato (RF05) | 5.5.1 |
| [05-actividad-finalizar-contrato.png](05-actividad-finalizar-contrato.png) | Finalizar contrato (RF06) | 5.5.2 |
| [06-actividad-generar-rentas.png](06-actividad-generar-rentas.png) | Generar rentas (RF08) | 5.5.3 |
| [07-actividad-abonos.png](07-actividad-abonos.png) | Gestionar abonos y devolución vinculada a un abono efectivo | 5.5.4 + implementación Room v4 |
| [08-actividad-estado-cuenta.png](08-actividad-estado-cuenta.png) | Estado de cuenta (RF11) | 5.5.5 |
| [09-actividad-gastos.png](09-actividad-gastos.png) | Gestionar gastos (RF15) | 5.5.6 |
| [10-actividad-resultado.png](10-actividad-resultado.png) | Resultado económico (RF16) | 5.5.7 |
| [11-actividad-garantia.png](11-actividad-garantia.png) | Garantía (RF18) | 5.5.8 |
| [12-actividad-cargos-servicio.png](12-actividad-cargos-servicio.png) | Cargos (RF21) | 5.5.9 |
| [13-modelo-clases.png](13-modelo-clases.png) | Modelo de clases persistentes Room v4 (incluye anulaciones y referencia de devolución) | UML 5.6 + entidades Room v4 |
| [14-estados-contrato.png](14-estados-contrato.png) | Estados de contrato | 5.7.1 |
| [15-estados-renta.png](15-estados-renta.png) | Estados de renta: pendiente, vencida, pagada y anulada lógicamente | UML 5.7.2 + Room v4 |
| [16-estados-garantia.png](16-estados-garantia.png) | Estados de garantía | 5.7.3 |
| [17-modelo-entidad-relacion.png](17-modelo-entidad-relacion.png) | Modelo entidad-relación físico Room v4 con 10 tablas, campos e índices relevantes | UML 6.2 + Room v4 |
| [18-diagrama-gantt.png](18-diagrama-gantt.png) | Cronograma relativo T1–T10 | 7 |

El esquema físico y sus diferencias se documentan en `../04_MODELO_DE_DATOS.md`.

## Fuentes de edición

El ZIP de `main` recibido contiene las 18 figuras exportadas en PNG y el presente índice, pero **no contiene los archivos fuente Graphviz `.dot`** que se mencionaban en versiones anteriores de esta documentación. Por tanto, las figuras no pueden regenerarse ni editarse a nivel de diagrama desde este paquete. No se reconstruyeron archivos `.dot` a partir de imágenes para evitar presentar una fuente inferida como original.

Para modificar o regenerar las cuatro figuras asociadas al modelo Room v4, el equipo debe recuperar y adjuntar sus fuentes originales: `07-actividad-abonos`, `13-modelo-clases`, `15-estados-renta` y `17-modelo-entidad-relacion`. Si se recuperan, una salida PNG puede regenerarse con Graphviz usando `dot -Tpng -Gdpi=160 archivo.dot -o archivo.png`.

El cierre documental 1.2.0 no cambió el modelo persistente ni el UML, por lo que no alteró ninguna de las 18 figuras existentes.
