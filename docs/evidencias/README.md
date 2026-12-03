# Evidencias de la entrega — Chefsito v1.0.2

Este directorio contiene las salidas reales obtenidas durante la compilación, firma,
instalación y operación de la versión `v1.0.2` (`versionCode 3`).

## 07 — Compilación, firma e instalación

| Archivo | Contenido |
|---|---|
| `07-compilacion/01-keytool.txt` | Datos del KeyStore y huella SHA-256 del certificado de firma. |
| `07-compilacion/02-assemble-release.txt` | Salida completa del build limpio `clean testDebugUnitTest assembleRelease bundleRelease`. |
| `07-compilacion/03-bundle-release.txt` | Extracto de las tareas de empaquetado y firma del AAB. |
| `07-compilacion/04-apksigner-verify.txt` | Verificación del APK con `apksigner` (esquema v2, un firmante). |
| `07-compilacion/05-jarsigner-verify.txt` | Verificación del AAB con `jarsigner` (SHA256withRSA, 2048 bits). |
| `07-compilacion/06-sha256.txt` | Hashes SHA-256 y tamaños de APK y AAB. |
| `07-compilacion/07-instalacion-adb.txt` | Instalación, arranque, versión instalada y ausencia de cierres. |
| `07-compilacion/08-app-ejecutando.png` | Captura de la app en ejecución mostrando la versión instalada. |

## 08 — Verificación del backend

| Archivo | Contenido |
|---|---|
| `08-seguridad/02-backend-health.txt` | Registro de la verificación del backend local (`/health`, `/docs`, catálogo y autenticación). |

## 09 — Operación

| Archivo | Contenido |
|---|---|
| `09-operacion/01-home.png` | Inicio con usuario registrado y recetas de la comunidad cargadas desde la API. |
| `09-operacion/02-perfil.png` | Perfil con datos del usuario y configuración del servidor de sincronización. |
| `09-operacion/05-plan-generado.png` | Plan del día con alternativas por tipo de comida y desglose de costos. |

## Reproducción

```powershell
# Compilación y firma
.\gradlew.bat clean testDebugUnitTest assembleRelease bundleRelease

# Verificación
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
& "$sdk\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs `
  app\build\outputs\apk\release\app-release.apk
& "$env:JAVA_HOME\bin\jarsigner.exe" -verify `
  app\build\outputs\bundle\release\app-release.aab

# Instalación y arranque
adb install app\build\outputs\apk\release\app-release.apk
adb shell am start -n com.upchiapas.chefsito/com.example.chefsito.MainActivity
```

> La instalación se valida en un dispositivo Android compatible. En equipos con capas de
> personalización restrictivas puede ser necesario habilitar la opción **Instalar por USB**
> para aceptar instalaciones por ADB.
