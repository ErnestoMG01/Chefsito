# Chefsito (`v1.0.0`)

Aplicación Android nativa (`com.upchiapas.chefsito`) con arquitectura híbrida **Offline-First + Cloud AWS** para planear recetas mexicanas con base en la despensa personal de cada usuario, el costo real que pagó por cada ingrediente y un presupuesto objetivo (diario o semanal).

Integra una capa de dominio con **Clean Architecture (Use Cases)**, persistencia local con **Room v5**, autenticación multiusuario **JWT + Bcrypt**, un servidor backend desplegado en **Amazon EC2 + Amazon RDS (PostgreSQL 16)** con Docker y un **motor de ingesta dinámica de recetas** conectado a APIs gastronómicas en vivo.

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
        ├── Backend Cloud AWS: FastAPI + SQLAlchemy Pool + PostgreSQL 16 (EC2 + RDS + Docker)
        └── APIs Externas: TheMealDB (Mexican Cuisine) + DummyJSON Recipes
```

---

## Funcionalidades Principales

### 1. Autenticación Multiusuario Concurrente y Seguridad
- Registro e inicio de sesión híbridos: autentica contra el backend desplegado en **AWS EC2 + RDS PostgreSQL** usando **Bcrypt (12 rondas + salt)** y **JWT (`Bearer`)**, con respaldo local offline en Room.
- **Aislamiento completo por usuario:** tanto en PostgreSQL (`user_pantry`, `user_favorites`) como en Room v5 (`IngredientEntity.userId`, `UserFavoriteEntity`), cada usuario mantiene su propia despensa, presupuesto, perfil y favoritos sin colisiones en uso simultáneo.
- **Seguridad en AWS y API:** Rate Limiting por IP contra fuerza bruta, Security Groups con puerto `5432` restringido exclusivamente al backend, firewall `UFW`, contenedor Docker con usuario no privilegiado (`USER chefsito`) y gestión estricta de credenciales por variables de entorno (`.env`).

### 2. Motor de Costos y Planificación Día / Semana
- Cada ingrediente del catálogo se almacena como `"Cantidad + Nombre|CostoEstimado"`.
- `RecipeCosting.breakdown()` separa los ingredientes que el usuario **ya tiene en su despensa** (usando su `userCost` real) de los **faltantes** (usando el costo estimado en MXN).
- `GenerateRecipePlanUseCase` calcula hasta **3 alternativas por comida** (Desayuno, Comida y Cena) en vista **Día** y una planeación compacta de 7 días en vista **Semana**.

### 3. Catálogo Dinámico de Recetas (Siempre Actualizado)
- **36 recetas mexicanas base en la nube** (24 locales precargadas en `RecipeSeed` + 12 recetas mexicanas adicionales en el catálogo cloud de AWS).
- **Ingesta automática desde APIs externas (`POST /api/v1/recipes/sync-external`):** consulta en vivo **TheMealDB (Cocina Mexicana)** y **DummyJSON**, traduce ingredientes, calcula sus costos estimados en MXN y los sincroniza a la app desde el botón **Actualizar de AWS** en *Configurar Plan*.
- **Publicación directa de recetas (`+ Nueva receta`):** permite agregar nuevas recetas desde la app hacia AWS RDS y Room para que todos los usuarios accedan al instante, además de carga masiva JSON (`POST /api/v1/recipes/bulk`).

### 4. Experiencia de Cocina, Voz, PDF y Perfil
- **Modo Paso a Paso + Audio Nativo (`TextToSpeech` `es-MX`):** botones *Escuchar receta* / *Escuchar paso* y *Detener audio* con liberación automática de recursos.
- **Exportación a PDF nativo (`PdfExporter`):** genera una ficha estilizada con `android.graphics.pdf.PdfDocument` (costos, ingredientes, pasos) y la abre o comparte vía `FileProvider`.
- **Recetas Inspiradoras de la Red:** sección interactiva en *Inicio* con vista de detalle (`CommunityRecipeDetailScreen`) y respaldo local offline.
- **Perfil y Galería:** selección y **eliminación** de foto de perfil con confirmación, visibilidad de contraseñas y configuración en vivo del endpoint del servidor AWS.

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
├── backend/                                  # Servidor Cloud API (Python 3.12 + FastAPI + PostgreSQL)
│   ├── Dockerfile                            # Contenedor multi-worker con usuario no-root y HEALTHCHECK
│   ├── requirements.txt                      # Dependencias fijadas de Python
│   ├── .env.example                          # Plantilla segura de variables de entorno (sin secretos)
│   └── app/
│       ├── main.py                           # Endpoints REST (Auth, Recipes, Pantry, Favorites, Sync)
│       ├── database.py                       # Motor SQLAlchemy + Connection Pool multiusuario
│       ├── models.py                         # Esquema relacional PostgreSQL (users, recipes, user_pantry, user_favorites)
│       ├── schemas.py                        # Validación Pydantic v2
│       ├── security.py                       # Bcrypt, JWT Bearer, Rate Limiting por IP
│       └── recipe_ingestor.py                # Seed cloud + Ingestador en vivo (TheMealDB + DummyJSON)
├── gradle/libs.versions.toml                 # Catálogo centralizado de versiones Android/Compose/Room
├── docker-compose.yml                        # Orquestación Docker (API FastAPI + PostgreSQL 16)
├── deploy_aws_ec2.sh                         # Script de aprovisionamiento y firewall UFW para AWS EC2
├── AWS_DEPLOYMENT_GUIDE.md                   # Guía completa de despliegue y seguridad en AWS Lab
├── .gitignore                                # Exclusión de binarios, logs, keystores y archivos .env
└── README.md
```

---

## Instalación y Ejecución

### Requisitos
- **Android:** Android Studio compatible con AGP `9.3.3`, JDK 17+, Android SDK (`minSdk = 24`, `targetSdk = 35`).
- **Backend / AWS:** Docker y Docker Compose (o Python 3.12 + PostgreSQL 16).

### 1. Compilar y Ejecutar la App Android
```bash
# Clonar el repositorio en la rama de integración
git clone -b feat/develop https://github.com/ErnestoMG01/Chefsito.git
cd Chefsito

# Compilar el APK Debug (Windows)
.\gradlew.bat assembleDebug

# Compilar el APK Debug (macOS / Linux)
./gradlew assembleDebug
```
El APK generado se ubica en `app/build/outputs/apk/debug/app-debug.apk`.

### 2. Ejecutar el Backend con Docker (Local o AWS EC2)
1. Crea tu archivo `.env` a partir de la plantilla (nunca lo subas a Git):
   ```bash
   cp backend/.env.example .env
   # Edita .env con tus credenciales seguras de PostgreSQL / Amazon RDS y JWT_SECRET_KEY
   ```
2. Levanta los servicios:
   ```bash
   docker compose up -d --build
   ```
3. Verifica el despliegue:
   - Healthcheck: `http://<HOST>:8000/health`
   - Documentación interactiva Swagger UI: `http://<HOST>:8000/docs`

Para el despliegue completo en **AWS Academy Learner Lab (EC2 + Amazon RDS + Elastic IP + Security Groups)** consulta [AWS_DEPLOYMENT_GUIDE.md](AWS_DEPLOYMENT_GUIDE.md).

---

## Gestión de Ramas, Versionado y Equipo

### Estrategia de Ramas y Control de Versiones
- `main`: rama base inicial del repositorio.
- `feat/develop`: rama principal de integración donde converge la versión final del proyecto.
- `feat/243873`: rama de desarrollo para backend cloud AWS, base de datos multiusuario, sincronización remota y catálogo dinámico.
- `feat/253414`: rama de desarrollo para Clean Architecture (capa de dominio / Use Cases), refactorización de ViewModels, mejoras de UI en Perfil y exportador PDF.
- **Nomenclatura de commits:** Convención descriptiva (`feat:`, `fix:`, `refactor:`, `chore:`, `docs:`, `merge:`).
- **Control de versiones (SemVer):** Entrega final identificada mediante el tag anotado **`v1.0.0`**.

### Integrantes y Participación
- **Ernesto (`Ernesto` — rama `feat/243873`):** Autenticación, motor de costos, catálogo mexicano, API externa, backend cloud AWS (FastAPI + PostgreSQL + Docker + RDS/EC2), aislamiento multiusuario e ingesta dinámica de recetas.
- **Jesús Nafate (`nafatejesus` — rama `feat/253414`):** Arquitectura de navegación y UI base, sesión y WebView, capa de dominio (Use Cases + DTOs/Mappers), refactorización de ViewModels, eliminación de foto de perfil y rediseño de exportación PDF.

---

## Protección de Credenciales y Archivos Sensibles
- Los archivos `.env`, `local.properties`, `keystore.properties`, almacenes de claves (`*.jks`, `*.keystore`, `keyChefsito`), llaves SSH (`*.pem`, `*.ppk`), binarios compilados (`*.apk`, `*.aab`) y logs (`*.log`) están excluidos mediante [.gitignore](.gitignore).
- Ninguna contraseña de base de datos, secreto JWT o llave de firma está almacenada en el código fuente. Todas las configuraciones sensibles se inyectan mediante variables de entorno usando [backend/.env.example](backend/.env.example) como plantilla.
