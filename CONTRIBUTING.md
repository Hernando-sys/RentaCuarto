# Cómo contribuir a RentaCuarto

## Antes de cambiar código

- Lee `README.md`, `docs/INDICE.md`, `BACKLOG.md` y la trazabilidad del RF/RNF involucrado.
- Usa el UML `docs/referencias/RentaCuarto_Proyecto_UML.docx` como fuente del alcance: 22 RF, 18 RN y 16 RNF.
- Confirma `main` actualizado y crea una rama por historia/tarea.

```bash
git switch main
git pull origin main
git switch -c feat/pb-xx-descripcion
```

## Pull Request mínimo

- Explicar qué cambia, por qué y qué PB/RF/RN/RNF afecta.
- Incluir criterio de aceptación y prueba ejecutada (comando, resultado, dispositivo/API).
- Adjuntar capturas/logs sin datos personales reales.
- Si cambia Room, agregar migración incremental, exportar esquema y probar conservación de datos.
- Actualizar `docs/06_TRAZABILIDAD_RF.md`, `docs/16_TRAZABILIDAD_RNF.md`, `docs/07_ESTADO_Y_PENDIENTES.md` y `CHANGELOG.md` cuando corresponda.
- Solicitar revisión de otro integrante, especialmente para contratos y dinero.

## Reglas de integridad

- No borrar contratos ni movimientos históricos para cuadrar un saldo.
- Conservar origen `GARANTIA` separado de cobros efectivos.
- No calcular pagos con `Float`/`Double`.
- No subir `.idea/`, `.gradle/`, bases `.db`, contraseñas, tokens, claves de firma ni datos personales.
- Datos ficticios únicamente en `app/src/debug/`.

## Convención de commits

Ejemplos: `feat: agregar constancia de abono`, `fix: excluir habitaciones archivadas`, `test: cubrir contrato futuro`, `docs: actualizar RNF03`.
