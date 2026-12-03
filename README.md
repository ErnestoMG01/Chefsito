# Chefsito (`v1.0.2`)

Aplicación Android nativa (`com.upchiapas.chefsito`) con arquitectura **Offline-First + backend opcional** para planear recetas mexicanas con base en la despensa personal de cada usuario, el costo real que pagó por cada ingrediente y un presupuesto objetivo (diario o semanal).

Integra una capa de dominio con **Clean Architecture (Use Cases)**, persistencia local con **Room v5**, autenticación multiusuario **JWT + Bcrypt**, un backend **FastAPI + PostgreSQL** que puede ejecutarse localmente y un **motor de ingesta dinámica de recetas** conectado a APIs gastronómicas en vivo.

---

## Arquitectura del Sistema

```
UI (Jetpack Compose + Material 3 — Tema Cómic Mexicano)
        │  observa StateFlow
        ▼
ViewModels (ChefViewModel, RecipeViewModel, AuthViewModel, CommunityViewModel)
        │  invoca
        ▼
Capa de Dominio — Use Cases (domain/usecase/)
  ├── GenerateRecipePlanUseCase (Plan Día / Semana + Motor RecipeCosting)
  ├── PantryUseCases (GetAll, GetPantry, Save, Delete, ToggleStatus)
  ├── ProfileUseCases (UpdateImage, DeleteImage, UpdateData, Budget)
  └── GetCommunityRecipesUseCase
        │
        ▼
Repositorios (AuthRepository, RecipeRepository, IngredientRepository, CommunityRepository)
        │
        ├── Local (Offline-First): Room v5 (ChefsitoDatabase) + SharedPreferences por usuario
        ├── Backend opcional: FastAPI + SQLAlchemy Pool + PostgreSQL 16
        └── APIs Externas: TheMealDB (Mexican Cuisine) + DummyJSON Recipes
```

---

## Funcionalidades Principales

### 1. Autenticación multiusuario y perfil
- Registro e inicio de sesión híbridos: autentica contra el backend opcional usando **Bcrypt** y **JWT (`Bearer`)**, con respaldo local offline en Room.
- **Aislamiento completo por usuario:** cada usuario mantiene su propia despensa, presupuesto, perfil y favoritos sin colisiones en uso simultáneo.
- Perfil con selección y eliminación de foto de galería, datos del usuario y configuración del servidor de sincronización.

### 2. Motor de costos y planificación Día / Semana
- Cada ingrediente del catálogo se almacena como `"Cantidad + Nombre|CostoEstimado"`.
- `RecipeCosting.breakdown()` separa los ingredientes que el usuario **ya tiene en su despensa** (usando su `userCost` real) de los **faltantes** (usando el costo estimado en MXN).
- `GenerateRecipePlanUseCase` calcula hasta **3 alternativas por comida** (Desayuno, Comida y Cena) en vista **Día** y una planeación compacta de 7 días en vista **Semana**.

### 3. Catálogo dinámico de recetas
- **24 recetas mexicanas locales** precargadas en `RecipeSeed` y un catálogo del backend ampliable.
- **Ingesta automática desde APIs externas (`POST /api/v1/recipes/sync-external`):** consulta en vivo **TheMealDB (Cocina Mexicana)** y **DummyJSON**, traduce ingredientes, calcula sus costos estimados en MXN y los sincroniza desde el botón **Actualizar** en *Configurar Plan*.
- **Publicación directa de recetas (`+ Nueva receta`):** permite agregar nuevas recetas desde la app hacia el backend y Room, además de carga masiva JSON (`POST /api/v1/recipes/bulk`).

### 4. Experiencia de cocina, voz, PDF y perfil
- **Modo Paso a Paso + Audio Nativo (`TextToSpeech` `es-MX`):** botones *Escuchar receta* / *Escuchar paso* y *Detener audio* con liberación automática de recursos.
- **Exportación a PDF nativo (`PdfExporter`):** genera una ficha estilizada con `android.graphics.pdf.PdfDocument` (costos, ingredientes, pasos) y la abre o comparte vía `FileProvider`.
- **Recetas Inspiradoras de la Red:** sección interactiva en *Inicio* con vista de detalle (`CommunityRecipeDetailScreen`) y respaldo local offline.

---

## Estructura y Organización del Repositorio

```
Chefsito/
├── app/                                      # Aplicación Android (Kotlin + Jetpack Compose)
│   ├── build.gradle.kts                      # Dependencias y configuración Android (compileSdk 37, minSdk 24)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/                           # Animaciones HTML/WebView de marca
│       └── java/com/example/chefsito/
│           ├── ChefsitoApplication.kt        # Contenedor de dependencias (Data + Domain)
│           ├── MainActivity.kt               # NavHost, Scaffold y ViewModelFactories
│           ├── data/
│           │   ├── domain/RecipeCosting.kt   # Motor determinista de costos
│           │   ├── local/                    # ChefsitoDatabase v5, DAOs, Entidades y RecipeSeed
│           │   ├── remote/                   # ChefsitoCloudApiService, CommunityApiService, DTOs y Mappers
│           │   └── repository/               # Auth, Recipe, Ingredient y Community Repositories
│           ├── domain/
│           │   ├── model/                    # Modelos de dominio (CommunityModels, RecipePlanModels)
│           │   └── usecase/                  # GenerateRecipePlan, Pantry, Profile y Community Use Cases
│           ├── ui/                           # Pantallas Compose, Componentes, Tema, Navegación y ViewModels
│           └── utils/                        # SessionManager, PdfExporter, ImageUtils, PasswordHasher
├── backend/                                  # Servidor API (Python 3.12 + FastAPI + PostgreSQL)
│   ├── Dockerfile                            # Contenedor multi-worker con usuario no-root y HEALTHCHECK
│   ├── requirements.txt                      # Dependencias fijadas de Python
│   ├── .env.example                          # Plantilla local de variables de entorno (sin secretos)
│   └── app/
│       ├── main.py                           # Endpoints REST (Auth, Recipes, Pantry, Favorites, Sync)
│       ├── database.py                       # Motor SQLAlchemy + Connection Pool multiusuario
│       ├── models.py                         # Esquema relacional PostgreSQL
│       ├── schemas.py                        # Validación Pydantic v2
│       ├── security.py                       # Bcrypt, JWT Bearer, Rate Limiting por IP
│       └── recipe_ingestor.py                # Seed del catálogo + Ingestador en vivo
├── gradle/libs.versions.toml                 # Catálogo centralizado de versiones Android/Compose/Room
├── docker-compose.yml                        # Orquestación local (API FastAPI + PostgreSQL 16)
├── docs/
│   ├── manual-tecnico.md                     # Manual técnico de 10 apartados
│   ├── img/                                  # Diagramas del sistema (fig-01..fig-08)
│   └── evidencias/                           # Evidencias de compilación, firma y operación
├── .gitignore                                # Exclusión de binarios, logs, keystores y archivos .env
└── README.md
```

---

## Instalación y Ejecución

### Requisitos
- **Android:** Android Studio compatible con AGP `9.3.3`, JDK 17+, Android SDK (`minSdk = 24`, `targetSdk = 35`).
- **Backend:** Docker y Docker Compose (o Python 3.12 + PostgreSQL 16).

### 1. Compilar y ejecutar la app Android
```bash
# Clonar el repositorio (rama main, versión entregada)
git clone https://github.com/ErnestoMG01/Chefsito.git
cd Chefsito

# Compilar el APK Debug (Windows)
.\gradlew.bat assembleDebug

# Compilar el APK Debug (macOS / Linux)
./gradlew assembleDebug
```
El APK generado se ubica en `app/build/outputs/apk/debug/app-debug.apk`.

### 2. Ejecutar el backend local (opcional)
1. Crea tu archivo `.env` a partir de la plantilla (nunca lo subas a Git):
   ```bash
   cp backend/.env.example .env
   # Completa .env con los valores locales de PostgreSQL y las claves de seguridad.
   ```
2. Levanta los servicios:
   ```bash
   docker compose up -d --build
   ```
3. Verifica el despliegue:
   - Healthcheck: `http://127.0.0.1:8000/health`
   - Documentación interactiva Swagger UI: `http://127.0.0.1:8000/docs`

La aplicación funciona sin backend. Para el emulador Android, la URL `http://10.0.2.2:8000` apunta al host local; para un dispositivo físico, configura la URL del equipo en **Perfil → Servidor de sincronización**.

### 3. Compilar y firmar el release (APK + AAB)

El proyecto lee la configuración de firma desde `keystore.properties` (no versionado) o desde variables de entorno. La plantilla `keystore.properties.example` documenta las claves necesarias sin incluir valores reales.

```powershell
# Compilar, probar y firmar
.\gradlew.bat clean testDebugUnitTest assembleRelease bundleRelease
```

| Artefacto | Ruta | Firma |
|---|---|---|
| APK release | `app/build/outputs/apk/release/app-release.apk` | APK Signature Scheme v2 |
| AAB release | `app/build/outputs/bundle/release/app-release.aab` | `SHA256withRSA` (JAR signing) |

Verificación:

```powershell
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
& "$sdk\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs `
  app\build\outputs\apk\release\app-release.apk
& "$env:JAVA_HOME\bin\jarsigner.exe" -verify `
  app\build\outputs\bundle\release\app-release.aab
```

- `versionCode = 3`, `versionName = "1.0.2"`, `applicationId = com.upchiapas.chefsito`.
- Certificado release: RSA 2048, SHA-256 `1D:50:1B:42:15:9C:66:97:B9:D1:14:25:40:44:70:C1:6E:5C:CE:E6:EA:87:05:5A:F6:ED:B0:BA:A0:71:ED:CF`.
- Los binarios no se versionan; se adjuntan al **[GitHub Release `v1.0.2`](https://github.com/ErnestoMG01/Chefsito/releases/tag/v1.0.2)** junto con `SHA256SUMS.txt` y el manual técnico en PDF.
- El procedimiento completo, los hashes y las evidencias están en el [Manual Técnico](docs/manual-tecnico.md) (apartado 07) y en [docs/evidencias](docs/evidencias/README.md).

---

## Gestión de Ramas, Versionado y Equipo

### Estrategia de ramas y control de versiones
- `main`: rama por defecto y **versión final entregada** (`v1.0.2`).
- `feat/develop`: rama de integración donde convergió el proyecto antes de la entrega.
- `feat/243873`: rama de desarrollo para backend, base de datos multiusuario, sincronización remota y catálogo dinámico.
- `feat/253414`: rama de desarrollo para Clean Architecture (capa de dominio / Use Cases), refactorización de ViewModels, mejoras de UI en Perfil y exportador PDF.
- **Nomenclatura de commits:** convención descriptiva (`feat:`, `fix:`, `refactor:`, `chore:`, `docs:`, `merge:`).
- **Control de versiones (SemVer):** entrega final identificada mediante el tag anotado **`v1.0.2`** (`versionCode 3`). Las versiones previas `v1.0.0` y `v1.0.1` se conservan como historial.

### Integrantes y participación
- **Ernesto (`Ernesto` — rama `feat/243873`):** autenticación, motor de costos, catálogo mexicano, API externa, backend (FastAPI + PostgreSQL + Docker), aislamiento multiusuario e ingesta dinámica de recetas.
- **Jesús Nafate (`nafatejesus` — rama `feat/253414`):** arquitectura de navegación y UI base, sesión y WebView, capa de dominio (Use Cases + DTOs/Mappers), refactorización de ViewModels, eliminación de foto de perfil y rediseño de exportación PDF.

---

## Archivos Sensibles

- Los archivos `.env`, `local.properties`, `keystore.properties`, almacenes de claves (`*.jks`, `*.keystore`), llaves SSH (`*.pem`, `*.ppk`), binarios compilados (`*.apk`, `*.aab`) y logs (`*.log`) están excluidos mediante [.gitignore](.gitignore).
- Las credenciales reales se configuran localmente y no se versionan. El repositorio no contiene contraseñas, claves de API ni claves privadas.
