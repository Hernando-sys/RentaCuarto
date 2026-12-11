# 01 · Descripción y alcance · RentaCuarto 1.1.0

## Contexto

RentaCuarto es una aplicación Android local para administrar el alquiler mensual de habitaciones residenciales por parte de un único actor: **Propietario/Administrador**. El inquilino es la persona responsable del contrato; no tiene sesión propia.

El producto organiza propiedades, habitaciones, inquilinos, contratos, rentas, cargos por servicio, abonos, depósitos en garantía, gastos y consultas económicas. La ocupación, los estados de renta, los saldos y los resultados se derivan de los registros persistidos; no deben duplicarse como estados independientes sin justificación.

## Objetivos específicos (UML, sección 1)

- **OE01:** disponibilidad confiable de habitaciones y coherencia con contratos.
- **OE02:** obligaciones mensuales consistentes y sin duplicación.
- **OE03:** seguimiento de cobranza, abonos, vencimientos y deudas.
- **OE04:** historial y trazabilidad contractual y de garantías.
- **OE05:** informes mensuales con cobros efectivamente recibidos y gastos clasificados.

## Organización funcional

- **A · Inmuebles y habitaciones:** RF01–RF03.
- **B · Inquilinos, contratos y garantías:** RF04–RF07 y RF18.
- **C · Rentas, cargos, abonos y estados de cuenta:** RF08–RF11, RF19 y RF21.
- **D · Panel, alertas e informes:** RF12–RF14, RF17, RF20 y RF22.
- **E · Gastos y evaluación económica:** RF15–RF16.

El proyecto corresponde al **Grupo 6** de Desarrollo de Sistemas Móviles. Las responsabilidades funcionales y la matriz de revisión cruzada se especifican en `docs/11_EQUIPO_Y_GESTION.md`.

El alcance normativo completo se conserva en `docs/06_TRAZABILIDAD_RF.md`, `docs/05_REGLAS_DE_NEGOCIO.md` y `docs/16_TRAZABILIDAD_RNF.md`.

## Restricciones y decisiones de dominio

- Android con minSdk 24; Kotlin, Jetpack Compose, Material 3, ViewModel, Room y SQLite.
- Aplicación local, sin servidor, autenticación ni sincronización en el alcance actual.
- Montos almacenados como `Long` en céntimos; presentación con dos decimales.
- Fechas persistidas como `AAAA-MM-DD`; periodos como `AAAA-MM`.
- El fin pactado no finaliza automáticamente un contrato; el cierre depende del fin real confirmado.
- La garantía pactada no equivale a dinero recibido.
- El origen `GARANTIA` identifica una aplicación interna y `DEVOLUCION` una salida vinculada al abono original; ninguno se contabiliza como cobro efectivo positivo.
- El resultado mensual es operativo: abonos efectivos del mes menos gastos del mismo periodo. No equivale a utilidad contable ni renta gravable.
- Las rentas se generan bajo demanda; no existe un programador mensual automático.

## Estado actual observado

La rama principal inspeccionada incluye Inicio, Alertas, Propiedades, Habitaciones, Inquilinos, Contratos y pantallas económicas para rentas, cargos, abonos, garantías, gastos e informes. El estado de implementación por RF se detalla en la matriz; todos los requisitos siguen pendientes de acreditación de QA Android.

## Fuera del alcance implementado

No se debe presentar como existente: API REST, Firebase, sincronización multidispositivo, cuentas de inquilinos, acceso multiusuario, respaldo en nube, libro de auditoría temporal completo ni generación automática programada de rentas.

## Fuente

`docs/referencias/RentaCuarto_Proyecto_UML.docx`, secciones 1–3. Es la fuente de alcance; los documentos de implementación describen lo que existe y no sustituyen al UML.
