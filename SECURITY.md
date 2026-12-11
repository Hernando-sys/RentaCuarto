# Seguridad y datos personales

RentaCuarto es una aplicación local que puede almacenar nombres, DNI, teléfonos, direcciones y movimientos económicos de inquilinos. No publiques datos reales ni archivos de base SQLite.

## Reglas de repositorio

- No incluir `.db`, `.sqlite`, `.jks`, `.keystore`, `local.properties`, claves API, tokens ni secretos.
- Usar exclusivamente datos ficticios en capturas, informes e incidencias; difuminar datos reales si aparecen accidentalmente.
- Revisar historial Git, no solo archivos actuales, antes de afirmar que no hay secretos.
- La variante Debug puede insertar datos ficticios; comprobar que no se incluyan en Release.

## Respaldo Android: hallazgo abierto

El `app/src/main/AndroidManifest.xml` inspeccionado declara:

```xml
android:allowBackup="true"
```

El manifiesto también referencia `@xml/backup_rules` y `@xml/data_extraction_rules`. Los archivos deben revisarse y probarse; no se debe afirmar que el respaldo está desactivado mientras `allowBackup` sea `true`.

Antes de usar datos reales, el equipo debe acordar una política: deshabilitar Auto Backup si no forma parte del producto, o definir exclusiones explícitas y probarlas en las versiones Android relevantes. La decisión debe actualizar manifest, reglas XML, guía de instalación, README y QA en una sola tarea.

## Limitaciones de seguridad

- No hay autenticación ni aislamiento multiusuario; el alcance es un operador local.
- No hay sincronización ni cifrado de aplicación documentado en el alcance actual.
- La protección del dispositivo, bloqueo de pantalla, backups del sistema y acceso físico deben considerarse antes de un uso productivo.

La aplicación no debe presentarse como preparada para datos productivos hasta cerrar la política de respaldo y las pruebas de privacidad.
