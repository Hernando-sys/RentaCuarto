# Seguridad y datos personales

RentaCuarto almacena localmente nombres, DNI, teléfonos, direcciones y movimientos económicos. No publiques datos reales ni archivos SQLite en issues, capturas, artefactos o repositorios.

## Reglas del repositorio

- No incluir `.db`, `.sqlite`, `.jks`, `.keystore`, `local.properties`, claves API, tokens ni secretos.
- Usar datos ficticios en capturas, informes e incidencias; difuminar datos reales si aparecen accidentalmente.
- Revisar historial Git, no solo archivos actuales, antes de afirmar que no hay secretos.
- Los datos ficticios están en `app/src/debug/`; verificar que no se compilen en Release.

## Política de respaldo Android aplicada

`app/src/main/AndroidManifest.xml` declara `android:allowBackup="false"`. `backup_rules.xml` y `data_extraction_rules.xml` excluyen los dominios `root`, `file`, `database`, `sharedpref`, `external` y los dominios de almacenamiento protegido del dispositivo; las reglas cubren cloud backup y device-transfer. No se configura cross-platform transfer porque el proyecto no incluye una app iOS ni dispone de bundleId/teamId de destino para la configuración exigida por Android.

Esta decisión prioriza la privacidad de los datos personales y financieros. **Consecuencia:** Android no realizará backup/restauración automática de esos datos; una reinstalación o migración de dispositivo puede perder la base local. La aplicación no incorpora actualmente exportación/importación explícita. El comportamiento de Auto Backup y Device Transfer debe verificarse en dispositivos/emuladores antes de usar datos reales.

## Limitaciones conocidas

- No hay autenticación ni aislamiento multiusuario; el alcance es un operador local.
- No hay sincronización remota ni cifrado de aplicación documentado en el alcance actual.
- La protección del dispositivo, el bloqueo de pantalla y el acceso físico siguen siendo responsabilidad del entorno operativo.
- Las constancias compartidas contienen información del abono; confirmar el destinatario en el chooser del sistema antes de compartir.

La app no se considera lista para datos productivos hasta completar QA de privacidad, migraciones, compatibilidad y seguridad del dispositivo.
