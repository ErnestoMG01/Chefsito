# Manual Técnico

**Chefsito — Documentación de arquitectura, implementación, compilación y puesta en marcha**

Universidad Politécnica de Chiapas
Tecnología de la Información e Innovación Digital
Desarrollo de Aplicaciones Móviles

| Campo | Valor |
|---|---|
| Elaborado por | Ernesto Montes García, Erick de Jesús Nafate Nafate |
| Versión del documento | 1.2 |
| Versión del software | v1.0.2 (`versionCode` 3) |
| Fecha | 02/12/2026 |
| Repositorio | <https://github.com/ErnestoMG01/Chefsito> |
| Estado | Revisado y aprobado para entrega |

---

## Contenido

- [01 Control documental](#01-control-documental)
  - [1.1 Historial de versiones](#11-historial-de-versiones)
  - [1.2 Revisión y aprobación](#12-revisión-y-aprobación)
  - [1.3 Índice del documento](#13-índice-del-documento)
- [02 Identificación y alcance](#02-identificación-y-alcance)
- [03 Arquitectura y diseño](#03-arquitectura-y-diseño)
- [04 Tecnologías e implementación](#04-tecnologías-e-implementación)
- [05 Datos e interfaces](#05-datos-e-interfaces)
- [06 Instalación y configuración](#06-instalación-y-configuración)
- [07 Compilación y despliegue](#07-compilación-y-despliegue)
- [08 Seguridad y calidad técnica](#08-seguridad-y-calidad-técnica)
- [09 Operación y mantenimiento](#09-operación-y-mantenimiento)
- [10 Anexos y referencias](#10-anexos-y-referencias)

---

# 01 Control documental

## 1.1 Historial de versiones

| Versión | Fecha | Autor | Cambio / versión de software |
|---|---|---|---|
| 1.0 | 02/11/2026 | Ernesto Montes García, Erick de Jesús Nafate Nafate | Versión inicial del manual correspondiente a `v1.0.0`. |
| 1.1 | 02/12/2026 | Ernesto Montes García, Erick de Jesús Nafate Nafate | Se reestructura el documento a los 10 apartados de la rúbrica; se documenta la compilación, la firma y la instalación de `v1.0.1`; se corrige el fallo de arranque release provocado por R8. |
| 1.2 | 02/12/2026 | Ernesto Montes García, Erick de Jesús Nafate Nafate | Se actualiza a `v1.0.2` (`versionCode` 3); se ajusta el texto del botón de sincronización a **Actualizar**; se retiran del repositorio y de la documentación las referencias de despliegue en nube, las credenciales y los datos sensibles; se conserva la funcionalidad de la aplicación y se actualizan las evidencias. |

## 1.2 Revisión y aprobación

| Rol | Responsable | Fecha | Estado |
|---|---|---|---|
| Elaboración | Ernesto Montes García | 02/12/2026 | Concluido |
| Revisión técnica | Erick de Jesús Nafate Nafate | 02/12/2026 | Concluido |
| Aprobación para entrega | Equipo Chefsito | 02/12/2026 | Aprobado |

## 1.3 Índice del documento

| Apartado | Contenido |
|---|---|
| 01 | Control documental, historial y aprobación. |
| 02 | Identificación, alcance, requisitos, restricciones y glosario. |
| 03 | Arquitectura, componentes, flujos y decisiones técnicas. |
| 04 | Tecnologías, estructura del código, repositorio y dependencias. |
| 05 | Modelo de datos, diccionario, almacenamiento e interfaces. |
| 06 | Instalación y configuración del entorno. |
| 07 | Compilación, firma digital, APK/AAB, instalación, actualización y reversión. |
| 08 | Seguridad, privacidad, permisos y atributos de calidad. |
| 09 | Operación, registros, respaldos, diagnóstico y mantenimiento. |
| 10 | Evidencias, documentación complementaria, lista de verificación y referencias. |

---

# 02 Identificación y alcance

## 2.1 Introducción

Chefsito es una aplicación Android nativa para planificar comidas mexicanas a partir de la despensa del usuario, del costo real que este captura por ingrediente y de un presupuesto objetivo diario o semanal. La aplicación opera con arquitectura **offline-first**: la fuente de verdad local es Room (SQLite) y el backend es un componente **opcional** de sincronización multiusuario.

El sistema calcula el costo de cada receta separando los ingredientes que el usuario ya posee de los que le faltan, y genera hasta tres alternativas por tipo de comida (Desayuno, Comida y Cena) para un día o una semana. Adicionalmente ofrece modo de cocina paso a paso, lectura por voz, exportación a PDF, favoritos por usuario, catálogo dinámico y consulta de recetas externas.

Este manual permite comprender, instalar, compilar, firmar, poner en marcha, operar y mantener la versión entregada. El despliegue en infraestructura de nube no forma parte del alcance documentado de esta entrega; la puesta en marcha se realiza de forma local y la aplicación conserva su operación offline.

## 2.2 Alcance y destinatarios

**Módulos incluidos**

| Módulo | Descripción |
|---|---|
| Splash | Pantalla de carga con identidad visual y versión de la aplicación. |
| Auth | Registro e inicio de sesión con backend opcional (JWT + Bcrypt) y respaldo local en Room. |
| Home | Inicio con accesos rápidos, resumen y recetas de la comunidad vía API externa. |
| Plan | Planificación Día/Semana, alternativas por comida, desglose de costos y catálogo dinámico. |
| Favoritos | Recetas marcadas por el usuario activo, aisladas por `userId`. |
| Perfil | Datos del usuario, foto de galería, visibilidad de contraseña y URL del servidor de sincronización. |
| Despensa | Captura y edición de costo real por ingrediente y presupuesto objetivo. |
| Detalle de receta | Resumen, costos, modo paso a paso, TextToSpeech y exportación a PDF. |
| Detalle comunitario | Detalle de recetas obtenidas de la API externa. |

**Plataforma:** Android, `minSdk 24` (Android 7.0), `targetSdk 35` (Android 15), `compileSdk 37`.

**Versión entregada:** `v1.0.2`, `versionCode 3`, `versionName 1.0.2`, tag anotado `v1.0.2`.

**Destinatarios:** desarrolladores, administradores de sistemas, personal de soporte técnico y evaluadores académicos.

**Exclusiones:** no se realiza publicación en Google Play; la distribución es mediante APK/AAB firmados y un GitHub Release. El backend es opcional y se ejecuta en un entorno local de laboratorio; no se documenta ni se incluye infraestructura de nube en el repositorio.

## 2.3 Requisitos y restricciones

| ID | Requisito | Componente asociado |
|---|---|---|
| RF-01 | Registro e inicio de sesión con validación de correo y contraseña. | `AuthViewModel`, `AuthRepositoryImpl`, `AuthScreen` |
| RF-02 | Autenticación con JWT y Bcrypt, con respaldo local. | `ChefsitoCloudApiService`, `security.py`, `UserDao` |
| RF-03 | Captura de costo real (`userCost`) por ingrediente. | `PantryScreen`, `IngredientEntity`, `ChefViewModel` |
| RF-04 | Generación de plan Día/Semana con hasta 3 alternativas por comida. | `RecipeViewModel`, `GenerateRecipePlanUseCase` |
| RF-05 | Cálculo de costo total, ingredientes faltantes y ajuste al presupuesto. | `RecipeCosting`, `RecipeRepositoryImpl` |
| RF-06 | Favoritos aislados por usuario. | `UserFavoriteEntity`, `RecipeDao`, `RecipeRepositoryImpl` |
| RF-07 | Modo paso a paso con progreso. | `RecipeDetailScreen` |
| RF-08 | Lectura por voz en español (`es-MX`). | `TextToSpeech` en `RecipeDetailScreen` |
| RF-09 | Exportación de receta a PDF y compartición segura. | `PdfExporter`, `FileProvider` |
| RF-10 | Foto de perfil desde galería, persistida por usuario. | `ProfileScreen`, `ImageUtils`, `SessionManager` |
| RF-11 | Catálogo dinámico: sincronización y publicación de recetas en el backend opcional. | `PlanScreen`, `RecipeRepositoryImpl`, endpoints `/api/v1/recipes` |
| RF-12 | Recetas de la comunidad con estados de carga, éxito y error. | `CommunityViewModel`, `CommunityRepositoryImpl` |

| ID | Restricción | Justificación |
|---|---|---|
| R-01 | `fallbackToDestructiveMigration(dropAllTables = true)` en Room v5. | Simplifica la entrega académica; las recetas se resiembran. |
| R-02 | Hash local SHA-256 sin salt; el backend usa Bcrypt con salt. | El hash local es solo respaldo offline; no se usa en producción. |
| R-03 | `usesCleartextTraffic="true"` para el backend HTTP local. | El entorno de laboratorio no cuenta con certificado TLS. |
| R-04 | Backend opcional ejecutado en un entorno local. | Entorno académico con recursos limitados; la app funciona offline. |
| R-05 | `allowBackup="true"` sin exclusiones específicas. | Comodidad de restauración en la demo; revisar para producción. |

## 2.4 Glosario y documentos relacionados

| Término | Definición |
|---|---|
| Room | Biblioteca de persistencia local sobre SQLite para Android. |
| KSP | Kotlin Symbol Processing; genera código de Room en compilación. |
| Jetpack Compose | Kit de UI declarativa de Android. |
| Navigation Compose | Navegación por rutas para Compose. |
| Coil | Carga de imágenes remotas en Compose. |
| JWT | JSON Web Token usado para autenticar al usuario contra el backend. |
| Bcrypt | Función de hash de contraseñas con salt, usada en el backend. |
| FileProvider | Proveedor de archivos de Android para compartir URIs de forma segura. |
| PdfDocument | API nativa de Android para generar PDF. |
| TTS | TextToSpeech, síntesis de voz nativa. |
| R8 | Optimizador y ofuscador de código de Android Gradle Plugin. |
| AAB | Android App Bundle, formato de publicación firmado. |
| `versionCode` | Entero incremental que identifica la versión para el sistema. |
| `versionName` | Cadena visible de versión para el usuario. |

**Documentos relacionados**

- `README.md` — descripción general, arquitectura y guía rápida.
- `docs/evidencias/` — salidas reales de compilación, firma, instalación y operación.
- `docs/img/` — diagramas del sistema.
- Especificación de requisitos y manual de usuario del proyecto.

---

# 03 Arquitectura y diseño

## 3.1 Contexto del sistema

| Actor / componente | Responsabilidad |
|---|---|
| Usuario | Captura despensa y costos, define presupuesto, genera planes, cocina y exporta recetas. |
| Room (SQLite) | Persistencia local de usuarios, recetas, despensa y favoritos. |
| SharedPreferences | Sesión, JWT, URL del servidor, presupuesto y foto por usuario. |
| API DummyJSON | Recetas de inspiración para la sección de la comunidad. |
| Backend opcional (FastAPI + PostgreSQL) | Autenticación JWT, sincronización de despensa/favoritos y catálogo dinámico. |
| FileProvider | Compartición segura de los PDF generados. |

![Diagrama de contexto de Chefsito.](img/fig-01-contexto.png)

**Figura 1.** Contexto del sistema: el usuario interactúa con la app, que usa Room, SharedPreferences y FileProvider en el dispositivo, la API DummyJSON y el backend opcional.

![Flujo de información principal.](img/fig-02-flujo-informacion.png)

**Figura 2.** Flujo de información principal entre despensa, planificación, motor de costos y pantallas.

## 3.2 Arquitectura de software

Chefsito aplica Clean Architecture con dependencias unidireccionales: la UI desconoce los detalles de persistencia y solo interactúa con ViewModels, casos de uso y repositorios.

![Arquitectura en capas.](img/fig-03-arquitectura.png)

**Figura 3.** Arquitectura en capas: UI, Domain y Data, con Room y los clientes HTTP hacia DummyJSON y el backend opcional.

| Capa | Paquetes | Responsabilidad |
|---|---|---|
| Presentación | `ui/screens`, `ui/viewmodel`, `ui/recipe`, `ui/navigation` | Compose + Material 3; ViewModels con `StateFlow`. |
| Dominio | `domain/usecase`, `domain/model`, `data/domain` | Reglas de negocio puras: costos, planificación y casos de uso. |
| Datos | `data/local`, `data/remote`, `data/repository` | Room v5, clientes HTTP nativos y repositorios. |

Patrones aplicados: **Repository**, **Use Case**, **ViewModel + StateFlow**, **inyección manual de dependencias** en `ChefsitoApplication` y **seed automático** del catálogo.

## 3.3 Catálogo de componentes

| Componente | Responsabilidad | Dependencias |
|---|---|---|
| `ui/screens/plan/PlanScreen.kt` | Selector Día/Semana, presupuesto, alternativas por comida, catálogo dinámico. | `RecipeViewModel`, `ChefViewModel` |
| `ui/screens/pantry/PantryScreen.kt` | Alta, edición y eliminación de ingredientes con costo real. | `ChefViewModel` |
| `ui/screens/profile/ProfileScreen.kt` | Perfil, foto y configuración del servidor de sincronización. | `ChefViewModel`, `SessionManager` |
| `ui/screens/auth/AuthScreen.kt` | Login y registro con validaciones. | `AuthViewModel` |
| `ui/screens/recipe/RecipeDetailScreen.kt` | Resumen, paso a paso, TTS y PDF. | `RecipeViewModel`, `PdfExporter` |
| `ui/recipe/RecipeViewModel.kt` | Orquesta plan, favoritos y catálogo dinámico. | `RecipeRepository`, `GenerateRecipePlanUseCase` |
| `data/domain/RecipeCosting.kt` | Separa ingredientes propios de faltantes y calcula el ajuste al presupuesto. | `RecipeEntity`, `IngredientEntity` |
| `data/repository/RecipeRepositoryImpl.kt` | Recomendación, seed, favoritos y sincronización con el backend. | DAOs, `ChefsitoCloudApiService` |
| `data/repository/AuthRepositoryImpl.kt` | Login/registro híbrido backend + Room. | `UserDao`, `ChefsitoCloudApiService` |
| `data/local/ChefsitoDatabase.kt` | Room v5 con cuatro entidades. | DAOs y entidades |
| `utils/SessionManager.kt` | Sesión, JWT, URL del backend y foto. | `SharedPreferences` |
| `utils/PdfExporter.kt` | Generación de PDF nativo. | `PdfDocument`, `FileProvider` |
| `backend/app/main.py` | API REST FastAPI. | SQLAlchemy, PostgreSQL, seguridad JWT |

## 3.4 Flujos y reglas de negocio

**Generación del plan (Día / Semana)**

1. El usuario elige Día o Semana e ingresa el presupuesto en MXN.
2. En modo Día se usa el día actual; en modo Semana se reparte el presupuesto entre siete días.
3. `RecipeViewModel.generateRecipe()` invoca `GenerateRecipePlanUseCase`.
4. El caso de uso obtiene catálogo y despensa del usuario activo.
5. `RecipeCosting.breakdown()` separa ingredientes disponibles (costo real) de faltantes (costo estimado).
6. Las opciones se ordenan por: más ingredientes en despensa, ajuste al presupuesto, menor costo faltante y menor costo total.
7. Se devuelven hasta tres alternativas por comida en Día y la mejor opción por comida en Semana.

![Flujo de generación del plan.](img/fig-04-flujo-plan.png)

**Figura 4.** Flujo de generación del plan Día/Semana.

**Autenticación**

1. El usuario captura correo y contraseña.
2. `AuthViewModel` valida formato y coincidencia.
3. `AuthRepositoryImpl` intenta el backend; si no hay red, aplica respaldo local en Room.
4. Se guarda sesión y JWT en `SessionManager` y se navega a Home.

![Flujo de autenticación.](img/fig-05-flujo-autenticacion.png)

**Figura 5.** Autenticación con backend opcional y respaldo local.

**Exportación a PDF**

1. El usuario pulsa "Descargar receta en PDF".
2. `PdfExporter` genera el documento con título, tipo de comida, costos, ingredientes y pasos.
3. Se guarda en `getExternalFilesDir(DIRECTORY_DOCUMENTS)` con respaldo en `filesDir/documents`.
4. Se abre con `ACTION_VIEW` o se comparte con `FileProvider`.

![Flujo de exportación a PDF.](img/fig-06-flujo-pdf.png)

**Figura 6.** Exportación de receta a PDF.

## 3.5 Decisiones técnicas

| Decisión | Justificación | Alternativa descartada | Consecuencia |
|---|---|---|---|
| Room como fuente de verdad local | Consultas tipadas y persistencia estructurada. | Solo SharedPreferences | Mayor complejidad inicial, mejor integridad. |
| Migración destructiva en Room v5 | Entrega académica; el catálogo se resiembra. | Migraciones incrementales | Pérdida de datos al cambiar esquema. |
| `HttpURLConnection` + `org.json` | Cero dependencias HTTP adicionales. | Retrofit/OkHttp | Más código, menos dependencias. |
| JWT + Bcrypt en backend | Autenticación multiusuario. | Sesiones en memoria | Requiere backend disponible. |
| R8 con `packageScope = setOf("androidx.**")` | Evita el reempaquetado de `kotlin.sequences` que provocaba `IllegalAccessError` al arrancar el APK release. | Desactivar R8 por completo | Se conserva la optimización y el APK arranca correctamente. |
| Firma release con KeyStore propio | Requisito de entrega y actualizaciones futuras. | APK debug | Artefacto válido para distribución. |

> **Corrección documentada.** La primera compilación release (`v1.0.0`) verificaba la firma pero cerraba la aplicación al iniciar con `IllegalAccessError: Class kotlin.sequences.d extended by class re1 is inaccessible`. El análisis del `mapping.txt` confirmó que R8 reempaquetaba clases *package-private* de la stdlib de Kotlin. Se corrigió limitando `packageScope` y añadiendo la regla `-keep class kotlin.sequences.** { *; }`. La corrección se validó instalando y ejecutando el APK en un dispositivo Android (ver apartado 07 y evidencias).

---

# 04 Tecnologías e implementación

## 4.1 Inventario tecnológico

| Tecnología | Versión | Propósito | Licencia |
|---|---|---|---|
| Kotlin | 2.2.10 | Lenguaje principal | Apache 2.0 |
| Android Gradle Plugin | 9.3.3 | Construcción Android | Apache 2.0 |
| Gradle | 9.6.0 | Sistema de construcción | Apache 2.0 |
| Jetpack Compose BOM | 2026.02.01 | UI declarativa | Apache 2.0 |
| Material 3 | vía Compose BOM | Componentes de diseño | Apache 2.0 |
| Navigation Compose | 2.9.0 | Navegación | Apache 2.0 |
| Room + KSP | 2.8.4 / KSP 2.3.11 | Persistencia local | Apache 2.0 |
| Coil | 2.7.0 | Imágenes remotas | Apache 2.0 |
| Android SDK | compileSdk 37, targetSdk 35, minSdk 24 | Plataforma | Apache 2.0 |
| JDK | 17 (Temurin 17.0.16) | Compilación | GPLv2 + Classpath Exception |
| Android Build-Tools | 36.0.0 | `aapt2`, `apksigner` | Apache 2.0 |
| JUnit | 4.13.2 | Pruebas unitarias | EPL 2.0 |
| FastAPI | 0.115.6 | API REST | MIT |
| Uvicorn | 0.32.1 | Servidor ASGI | BSD |
| SQLAlchemy | 2.0.36 | ORM | MIT |
| PostgreSQL | 16 | Base de datos | PostgreSQL License |
| Bcrypt / PyJWT | 4.0.1 / 2.10.1 | Hash y tokens | Apache 2.0 / MIT |
| Docker / Compose | 27+ / v2 | Contenedores | Apache 2.0 |

## 4.2 Estructura del código fuente

```
Chefsito/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       ├── keepRules/rules.keep
│       ├── res/
│       └── java/com/example/chefsito/
│           ├── ChefsitoApplication.kt
│           ├── MainActivity.kt
│           ├── data/{domain,local,remote,repository}/
│           ├── domain/{model,usecase}/
│           ├── ui/{screens,viewmodel,recipe,navigation,components,theme}/
│           └── utils/
├── backend/
│   ├── Dockerfile
│   ├── requirements.txt
│   ├── .env.example
│   └── app/{main,database,models,schemas,security,recipe_ingestor}.py
├── docs/
│   ├── manual-tecnico.md
│   ├── img/
│   └── evidencias/
├── gradle/libs.versions.toml
├── docker-compose.yml
└── README.md
```

Convenciones: paquete de código `com.example.chefsito`, `namespace`/`applicationId` `com.upchiapas.chefsito`; entidades con sufijo `Entity`, DAOs con `Dao`, repositorios `Repository`/`RepositoryImpl` y ViewModels con `ViewModel`.

## 4.3 Repositorio y gestión de versiones

| Elemento | Valor |
|---|---|
| URL | <https://github.com/ErnestoMG01/Chefsito.git> |
| Rama de entrega | `main` (rama por defecto) |
| Rama de integración | `feat/243873` (fusionada en `main`) |
| Etiqueta | `v1.0.2` (tag anotado) |
| Estrategia | Ramas `feat/243873` y `feat/253414` integradas; `main` como versión final |
| Catálogo de dependencias | `gradle/libs.versions.toml` |
| Convención de commits | `feat:`, `fix:`, `refactor:`, `docs:`, `chore:`, `merge:` |

Obtención del código:

```bash
git clone https://github.com/ErnestoMG01/Chefsito.git
cd Chefsito
git checkout main        # o: git checkout v1.0.2
```

## 4.4 Implementación de componentes críticos

| Componente | Ruta | Responsabilidad | Entradas / salidas |
|---|---|---|---|
| Motor de costos | `data/domain/RecipeCosting.kt` | Separa ingredientes propios y faltantes; tolera acentos y mayúsculas. | `RecipeEntity`, despensa, presupuesto → `RecipeCostBreakdown` |
| Planificación | `domain/usecase/GenerateRecipePlanUseCase.kt` | Genera plan diario y semanal. | Presupuesto, día, tipo → `RecipePlanResult` |
| Repositorio de recetas | `data/repository/RecipeRepositoryImpl.kt` | Recomendación, favoritos, seed y sincronización con el backend. | Filtros → recetas y costos |
| Autenticación | `data/repository/AuthRepositoryImpl.kt` | Login/registro backend con respaldo local. | Credenciales → `UserEntity` + JWT |
| Sesión | `utils/SessionManager.kt` | Usuario activo, token, URL y foto. | `Context` → SharedPreferences |
| PDF | `utils/PdfExporter.kt` | Documento nativo con costos y pasos. | Receta, desglose → archivo PDF |
| Backend | `backend/app/main.py` | Endpoints REST y reglas de negocio. | HTTP/JSON → respuestas tipadas |

## 4.5 Dependencias y licencias

Todas las dependencias Android se declaran en `gradle/libs.versions.toml` y se consumen desde `app/build.gradle.kts`. Las dependencias del backend están fijadas en `backend/requirements.txt`. No se usan bibliotecas de IA, servicios de pago ni SDK propietarios. Las licencias son compatibles con un proyecto académico: Apache 2.0, MIT, BSD, EPL 2.0 y PostgreSQL License.

---

# 05 Datos e interfaces

## 5.1 Modelo de datos

Persistencia local con Room v5 (`ChefsitoDatabase`):

| Entidad | Tabla | Clave | Relaciones |
|---|---|---|---|
| `UserEntity` | `users` | `id` autoincremental | Correo único. |
| `RecipeEntity` | `recipes` | `id` autoincremental | `source` y `externalId` para sincronización. |
| `IngredientEntity` | `ingredients` | `id` autoincremental | Índice único `userId + name`. |
| `UserFavoriteEntity` | `user_favorites` | `userId + recipeId` | Relación N:M usuario-receta. |

![Modelo entidad-relación.](img/fig-07-modelo-datos.png)

**Figura 7.** Modelo entidad-relación de `ChefsitoDatabase` versión 5.

En el backend, PostgreSQL replica el aislamiento multiusuario:

| Tabla | Columnas principales | Restricciones |
|---|---|---|
| `users` | `id`, `name`, `email`, `password_hash`, `budget`, `phone` | `email` único; hash Bcrypt. |
| `recipes` | `id`, `title`, `description`, `meal_type`, `day_of_week`, `ingredients`, `steps`, `estimated_price`, `source`, `external_id` | `external_id` único cuando aplica. |
| `user_pantry` | `id`, `user_id`, `name`, `category`, `user_cost`, `is_in_pantry` | Único `user_id + name`; FK a `users`. |
| `user_favorites` | `user_id`, `recipe_id` | PK compuesta; FK a `users` y `recipes`. |

## 5.2 Diccionario de datos

| Campo | Tipo | Restricción | Descripción |
|---|---|---|---|
| `UserEntity.id` | Long | PK autoincremental | Identificador local. |
| `UserEntity.name` | String | No nulo | Nombre del usuario. |
| `UserEntity.email` | String | Único, minúsculas | Correo normalizado. |
| `UserEntity.passwordHash` | String | No nulo | SHA-256 local. |
| `UserEntity.createdAt` | Long | No nulo | Marca de tiempo en ms. |
| `RecipeEntity.title` | String | No nulo | Nombre del platillo. |
| `RecipeEntity.description` | String | No nulo | Descripción. |
| `RecipeEntity.mealType` | String | `Desayuno`, `Comida`, `Cena` | Tipo de comida. |
| `RecipeEntity.dayOfWeek` | String | Lunes–Domingo | Día sugerido. |
| `RecipeEntity.ingredients` | String | `Cantidad + Nombre\|Costo` por línea | Ingredientes con costo estimado. |
| `RecipeEntity.steps` | String | Pasos separados por salto de línea | Instrucciones. |
| `RecipeEntity.estimatedPrice` | Double | No nulo | Costo estimado en MXN. |
| `RecipeEntity.prepTimeMinutes` | Int | No nulo | Tiempo de preparación. |
| `RecipeEntity.difficulty` | String | Fácil/Media/Difícil | Dificultad. |
| `RecipeEntity.source` | String | No nulo | Origen de la receta. |
| `RecipeEntity.externalId` | String | No nulo | Identificador remoto. |
| `IngredientEntity.userId` | Long | No nulo | Propietario. |
| `IngredientEntity.name` | String | No nulo | Nombre del ingrediente. |
| `IngredientEntity.category` | String | No nulo | Categoría. |
| `IngredientEntity.userCost` | Double | No nulo | Costo real pagado. |
| `IngredientEntity.isInPantry` | Boolean | No nulo | Disponibilidad. |
| `UserFavoriteEntity.createdAt` | Long | No nulo | Fecha de marcado. |

## 5.3 Inicialización y evolución

- **Versión de Room:** 5.
- **Migración:** `fallbackToDestructiveMigration(dropAllTables = true)`.
- **Seed:** `ChefsitoApplication.onCreate()` invoca `seedIfEmpty()`; el catálogo local contiene 24 recetas mexicanas (8 desayunos, 8 comidas y 8 cenas).
- **Backend:** al iniciar, si el catálogo está vacío, se cargan las recetas base del catálogo.
- **Sincronización:** las recetas del backend se importan sin duplicados mediante `externalId`.
- **Aislamiento:** despensa, favoritos y presupuesto se filtran por `userId`.

## 5.4 Interfaces e integraciones

**API REST del backend**

| Método | Ruta | Autenticación | Descripción |
|---|---|---|---|
| GET | `/health` | Ninguna | Estado del servicio y de la base de datos. |
| POST | `/api/v1/auth/register` | Ninguna (rate limit) | Registro con Bcrypt. |
| POST | `/api/v1/auth/login` | Ninguna (rate limit) | Login y emisión de JWT. |
| GET | `/api/v1/auth/me` | Bearer JWT | Perfil del usuario. |
| PUT | `/api/v1/auth/me` | Bearer JWT | Actualización de perfil. |
| GET | `/api/v1/recipes` | Opcional | Catálogo de recetas. |
| POST | `/api/v1/recipes` | JWT | Alta de receta. |
| GET | `/api/v1/pantry` | Bearer JWT | Despensa del usuario. |
| POST | `/api/v1/pantry` | Bearer JWT | Alta/actualización de ingrediente. |
| DELETE | `/api/v1/pantry/{item_name}` | Bearer JWT | Eliminación de ingrediente. |
| GET | `/api/v1/favorites` | Bearer JWT | Favoritos del usuario. |
| POST | `/api/v1/favorites/{recipe_id}/toggle` | Bearer JWT | Alterna favorito. |

**Integraciones externas**

| Interfaz | Ruta | Entrada / salida | Manejo de errores |
|---|---|---|---|
| DummyJSON | `GET https://dummyjson.com/recipes?limit=8` | JSON → `List<CommunityRecipe>` | `CommunityUiState.Error` con respaldo local. |
| TheMealDB | Consumida por el backend | JSON → recetas normalizadas | `sync-external` reporta importadas/actualizadas. |
| Backend local | `http://10.0.2.2:8000` (configurable) | REST + JWT | Timeout → modo local. |
| FileProvider | `${applicationId}.fileprovider` | URI del PDF | `exported=false`, `grantUriPermissions=true`. |
| SharedPreferences | `chefsito_session`, `chefsito_prefs_<userId>` | Clave-valor | `MODE_PRIVATE`. |

---

# 06 Instalación y configuración

## 6.1 Requisitos del entorno

**Dispositivo**

- Android 7.0 (API 24) o superior; recomendado Android 13 o superior.
- 50 MB libres como mínimo.
- 2 GB de RAM recomendados.
- Conectividad opcional para el modo local; necesaria para el backend y recetas de la comunidad.
- Puertos: 8000 (backend local) y 443 (HTTPS externo).

**Desarrollo**

- JDK 17.
- Android Studio compatible con AGP 9.3.3.
- Android SDK con Build-Tools 36.0.0 y plataforma 37.
- Gradle 9.6.0 (wrapper incluido).
- Docker y Docker Compose para el backend.
- Python 3.12 o superior y PostgreSQL 16 si se ejecuta el backend sin Docker.

## 6.2 Preparación e instalación

```bash
git clone https://github.com/ErnestoMG01/Chefsito.git
cd Chefsito
git checkout main
```

1. Abrir la carpeta raíz en Android Studio y sincronizar Gradle.
2. Crear `keystore.properties` a partir de `keystore.properties.example` para compilar release (ver 7.2).
3. Compilar debug: `.\gradlew.bat assembleDebug`.
4. Instalar: `adb install -r app\build\outputs\apk\debug\app-debug.apk`.

**Backend local (opcional)**

```bash
cp backend/.env.example .env
# Completar .env con los valores locales; no se documentan credenciales.
docker compose up -d --build
curl http://127.0.0.1:8000/health
```

## 6.3 Parámetros de configuración

| Parámetro | Ubicación | Valor / formato |
|---|---|---|
| `applicationId` | `app/build.gradle.kts` | `com.upchiapas.chefsito` |
| `versionName` | `app/build.gradle.kts` | `1.0.2` |
| `versionCode` | `app/build.gradle.kts` | `3` |
| `minSdk` / `targetSdk` | `app/build.gradle.kts` | 24 / 35 |
| `storeFile` | `keystore.properties` | `app/chefsito-release.jks` |
| `keyAlias` | `keystore.properties` | `chefsito_release` |
| `api_base_url` | `SessionManager.kt` / Perfil | `http://10.0.2.2:8000` |
| `POSTGRES_DB` | `.env` local | `chefsito_db` |

> Las contraseñas, claves de firma y claves de API se configuran localmente en archivos ignorados por Git. No se incluyen en este manual, en el repositorio ni en las evidencias.

## 6.4 Verificación de instalación

- `.\gradlew.bat assembleDebug` finaliza con `BUILD SUCCESSFUL`.
- El APK se instala y muestra la pantalla Splash con `v1.0.2`.
- El registro/login llega a Home.
- El catálogo local muestra las 24 recetas sembradas.
- El plan genera alternativas con desglose de costos.
- `GET /health` responde `200` con `database_connected: true` cuando el backend local está activo.

---

# 07 Compilación y despliegue

## 7.1 Identificador y versionado

| Propiedad | Valor |
|---|---|
| Nombre oficial | Chefsito |
| `applicationId` | `com.upchiapas.chefsito` |
| `namespace` | `com.upchiapas.chefsito` |
| `versionName` | `1.0.2` |
| `versionCode` | `3` |
| `minSdk` | 24 |
| `targetSdk` | 35 |
| `compileSdk` | 37 |
| Icono | Adaptativo propio (`mipmap/ic_launcher` + `monochrome`) |
| Etiqueta | `@string/app_name` = `Chefsito` |

Configuración en `app/build.gradle.kts`:

```kotlin
defaultConfig {
    applicationId = "com.upchiapas.chefsito"
    minSdk = 24
    targetSdk = 35
    versionCode = 3
    versionName = "1.0.2"
}
```

## 7.2 KeyStore y configuración de firma

El KeyStore se generó con `keytool` y **no se versiona** (`.gitignore` excluye `*.jks` y `keystore.properties`). La plantilla `keystore.properties.example` documenta las claves necesarias sin incluir valores reales.

```bash
keytool -genkeypair \
  -v \
  -keystore app/chefsito-release.jks \
  -alias chefsito_release \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=Ernesto Montes Garcia, OU=Ingenieria en Software, O=UPChiapas, L=Suchiapa, ST=Chiapas, C=MX"
```

`keytool` solicita las contraseñas de forma interactiva; no se escriben en el comando ni se documentan.

Datos del certificado:

| Propiedad | Valor |
|---|---|
| Alias | `chefsito_release` |
| Algoritmo | RSA 2048 bits |
| Validez | 01/12/2026 – 18/04/2054 |
| SHA-256 del certificado | `1D:50:1B:42:15:9C:66:97:B9:D1:14:25:40:44:70:C1:6E:5C:CE:E6:EA:87:05:5A:F6:ED:B0:BA:A0:71:ED:CF` |

`app/build.gradle.kts` lee la configuración desde `keystore.properties` (o variables de entorno) y crea la configuración `release` solo si los valores existen. Las credenciales se suministran localmente y no se reproducen en el manual:

```kotlin
signingConfigs {
    create("release") {
        storeFile = rootProject.file(storePath)
        keyAlias = alias
        // Las contraseñas se cargan desde keystore.properties o variables de entorno.
    }
}
buildTypes {
    release {
        signingConfig = signingConfigs.findByName("release")
        optimization {
            enable = true
            packageScope = setOf("androidx.**")
        }
    }
}
```

## 7.3 Instalación y puesta en marcha

Una vez generado el APK firmado (apartado 7.4), se instala y se inicia la aplicación:

```powershell
adb install -r app\build\outputs\apk\release\app-release.apk
adb shell am start -n com.upchiapas.chefsito/com.example.chefsito.MainActivity
```

Comprobaciones (evidencia en `docs/evidencias/07-compilacion/07-instalacion-adb.txt` y `08-app-ejecutando.png`):

1. El sistema instala el paquete `com.upchiapas.chefsito` con `versionName=1.0.2` y `versionCode=3`.
2. La aplicación abre en la pantalla Splash y navega a Auth/Home sin cerrarse.
3. El registro y el login funcionan.
4. La sección Plan genera el menú y muestra costos.
5. El PDF se genera y se abre o comparte.
6. El botón **Actualizar** sincroniza el catálogo cuando el backend está disponible.

> **Validación realizada.** El APK se instala y ejecuta en un dispositivo Android compatible. La comprobación incluye `versionCode`, `versionName`, ausencia de cierres en `logcat` y captura de la pantalla principal. La instalación por ADB puede requerir habilitar la opción **Instalar por USB** en dispositivos con capas de personalización restrictivas.

## 7.4 Compilación release (APK y AAB)

Comandos ejecutados desde la raíz del proyecto (Windows):

```powershell
.\gradlew.bat clean testDebugUnitTest assembleRelease bundleRelease
```

Resultado: `BUILD SUCCESSFUL`. La tarea `minifyReleaseWithR8` se ejecuta con R8 y la firma se aplica automáticamente.

| Artefacto | Ruta | Tamaño |
|---|---|---|
| APK firmado | `app/build/outputs/apk/release/app-release.apk` | 3.74 MB (3 920 567 bytes) |
| AAB firmado | `app/build/outputs/bundle/release/app-release.aab` | 5.60 MB (5 873 317 bytes) |
| Mapeo R8 | `app/build/outputs/mapping/release/mapping.txt` | — |

> **Nota técnica.** Durante la primera compilación release se detectó un fallo de arranque por reempaquetado de R8. La configuración final usa `packageScope = setOf("androidx.**")` y la regla `-keep class kotlin.sequences.** { *; }` en `app/src/main/keepRules/rules.keep`. Tras la corrección, el APK arranca correctamente.

## 7.5 Verificación de la firma

**APK (esquema v2):**

```powershell
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
& "$sdk\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs `
  app\build\outputs\apk\release\app-release.apk
```

Salida relevante:

```
Verifies
Verified using v2 scheme (APK Signature Scheme v2): true
Number of signers: 1
Signer #1 certificate DN: CN=Ernesto Montes Garcia, OU=Ingenieria en Software, O=UPChiapas, L=Suchiapa, ST=Chiapas, C=MX
Signer #1 certificate SHA-256 digest: 1d501b42159c6697b9d11425404470c16e5ccee6ea87055af6edb0baa071edcf
```

**AAB:**

```powershell
& "$env:JAVA_HOME\bin\jarsigner.exe" -verify -verbose -certs `
  app\build\outputs\bundle\release\app-release.aab
```

Salida: `jar verified.` con firma `SHA256withRSA` de 2048 bits.

**Hashes SHA-256**

| Archivo | SHA-256 |
|---|---|
| `app-release.apk` | `C48C8E622B6A9FEEFCC096A9EAB818441038909525016DD4C44974B1FF3E8248` |
| `app-release.aab` | `9D72AAD1011889942A8EBC4E283D0C29F4812718B3F75E5C5B980B2222A3F9E7` |

Las salidas completas se conservan en `docs/evidencias/07-compilacion/`.

## 7.6 Puesta en marcha del backend local (opcional)

La aplicación funciona sin backend. Para habilitar la sincronización multiusuario en un entorno local:

```bash
cp backend/.env.example .env
# Completar los valores locales en .env (archivo ignorado por Git).
docker compose up -d --build
curl -s http://127.0.0.1:8000/health
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8000/docs
docker ps --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
```

Desde el emulador Android, la URL `http://10.0.2.2:8000` apunta al host local. Desde un dispositivo físico, configurar en **Perfil → Servidor de sincronización** la URL del equipo que ejecuta el backend en la red local. El despliegue en infraestructura de nube queda fuera del alcance de esta entrega y no se incluye en el repositorio.

## 7.7 Actualización y reversión

**Actualización**

1. Incrementar `versionCode` (y `versionName` si cambia la funcionalidad).
2. Recompilar y firmar con el mismo KeyStore.
3. Instalar con `adb install -r` o distribuir el nuevo APK/AAB.
4. Verificar la firma y los hashes.

**Reversión**

1. Conservar los artefactos de la versión anterior en el GitHub Release.
2. Reinstalar el APK anterior con `adb install -r -d` (permite downgrade controlado).
3. Si el problema es de datos, limpiar el almacenamiento de la app (la migración es destructiva).

## 7.8 Evidencias del procedimiento

| Evidencia | Archivo |
|---|---|
| Generación del KeyStore | `docs/evidencias/07-compilacion/01-keytool.txt` |
| Compilación APK | `docs/evidencias/07-compilacion/02-assemble-release.txt` |
| Compilación AAB | `docs/evidencias/07-compilacion/03-bundle-release.txt` |
| Verificación APK | `docs/evidencias/07-compilacion/04-apksigner-verify.txt` |
| Verificación AAB | `docs/evidencias/07-compilacion/05-jarsigner-verify.txt` |
| Hashes | `docs/evidencias/07-compilacion/06-sha256.txt` |
| Instalación y arranque | `docs/evidencias/07-compilacion/07-instalacion-adb.txt` |
| Captura de la app | `docs/evidencias/07-compilacion/08-app-ejecutando.png` |

---

# 08 Seguridad y calidad técnica

## 8.1 Controles de seguridad

| Control | Implementación | Estado |
|---|---|---|
| Hash de contraseñas | Bcrypt (12 rondas + salt) en backend; SHA-256 en respaldo local | Implementado |
| Autenticación | JWT `Bearer` con expiración de 7 días | Implementado |
| Autorización | Filtros por `user_id` en despensa y favoritos | Implementado |
| Rate limiting | Límite por IP en login/registro | Implementado |
| Secretos | Variables de entorno; `.env`, KeyStore y credenciales fuera de Git | Implementado |
| Contenedores | Usuario no root y `HEALTHCHECK` | Implementado |
| Transporte | HTTP en el entorno local (`usesCleartextTraffic`) | Limitación |
| Respaldos Android | `allowBackup="true"` sin exclusiones | Limitación |
| Tokens en reposo | JWT en SharedPreferences sin cifrar | Limitación |

> El repositorio no contiene contraseñas, claves de API, claves privadas ni archivos de configuración con credenciales reales. Las evidencias se limitan a resultados de compilación, firma, instalación y pruebas funcionales.

## 8.2 Privacidad y permisos

Permisos declarados:

| Permiso | Uso |
|---|---|
| `android.permission.INTERNET` | Backend opcional y API de recetas. |

No se solicitan ubicación, contactos, cámara ni almacenamiento externo. La foto de perfil se selecciona mediante `ActivityResultContracts.GetContent` y se copia al almacenamiento interno privado. El PDF se guarda en el directorio de la aplicación y se comparte con `FileProvider` (`exported=false`, `grantUriPermissions=true`).

## 8.3 Atributos de calidad (ISO/IEC 25010)

| Atributo | Evaluación |
|---|---|
| Funcionalidad | Núcleo offline completo; módulos de sincronización dependientes del backend opcional. |
| Eficiencia | Room con consultas indexadas; pool de conexiones en el backend. |
| Compatibilidad | Android 7.0–15; API REST estándar. |
| Usabilidad | Navegación inferior, estados de carga y mensajes de error. |
| Fiabilidad | Respaldo local ante fallos de red; seed automático. |
| Seguridad | Bcrypt, JWT, aislamiento por usuario y rate limiting. |
| Mantenibilidad | Clean Architecture, Use Cases y catálogo de versiones. |
| Portabilidad | Gradle wrapper y configuración por variables de entorno. |

## 8.4 Verificación técnica

| Verificación | Comando / evidencia | Resultado |
|---|---|---|
| Pruebas unitarias | `.\gradlew.bat testDebugUnitTest` | 6 pruebas aprobadas |
| Firma APK | `apksigner verify` | v2 válida |
| Firma AAB | `jarsigner -verify` | `jar verified` |
| Backend health | `GET /health` | `200`, base conectada |
| Catálogo del backend | `GET /api/v1/recipes` | 36 recetas base (ampliable con sincronización) |
| Registro/login | `POST /auth/register`, `/auth/login` | Token JWT emitido |
| Perfil autenticado | `GET /auth/me` | `200` con el usuario |
| Despensa y favoritos | `GET/POST /pantry`, `GET /favorites` | Operaciones aisladas por usuario |
| Instalación | `adb install` + arranque | App operativa |

## 8.5 Riesgos y limitaciones

| Riesgo | Impacto | Mitigación |
|---|---|---|
| HTTP sin TLS en el entorno local | Credenciales expuestas en la red local | Migrar a HTTPS antes de producción |
| SHA-256 sin salt en Room | Hash local débil | Usar Bcrypt/Argon2 con salt |
| Migración destructiva | Pérdida de datos al actualizar | Exportar datos o implementar migraciones |
| `allowBackup="true"` | Copia de JWT y base local | Desactivar o excluir preferencias sensibles |
| Backend opcional no disponible | Sincronización inactiva | Modo offline y URL configurable |

---

# 09 Operación y mantenimiento

## 9.1 Operación y observabilidad

- La app no requiere servicios propios; el ciclo de vida lo gestiona Android.
- `ChefsitoApplication.onCreate()` siembra el catálogo si está vacío.
- El backend local se opera con Docker Compose y `HEALTHCHECK`.
- La observabilidad se basa en `logcat`, `docker logs`, `/health` y Swagger.

## 9.2 Registros

| Fuente | Comando | Uso |
|---|---|---|
| App Android | `adb logcat -s AndroidRuntime` | Excepciones y cierres. |
| Backend | `docker logs --tail 200 chefsito_cloud_api` | Errores de API y base de datos. |
| Estado | `curl http://127.0.0.1:8000/health` | Disponibilidad y conexión a BD. |
| Contenedores | `docker ps` | Estado y puertos. |

## 9.3 Respaldos y recuperación

- **Room:** base local en el almacenamiento privado de la app.
- **Preferencias:** `chefsito_session` y `chefsito_prefs_<userId>`.
- **PostgreSQL:** volumen Docker `pgdata`.
- **Recuperación:** reinstalar la versión anterior y restaurar el volumen/base.
- **RPO/RTO:** no definidos formalmente (entorno académico).

## 9.4 Diagnóstico y solución de problemas

| Síntoma | Causa probable | Acción | Verificación |
|---|---|---|---|
| La app cierra al abrir en release | Reempaquetado de R8 | Aplicar `packageScope` y keep rules; recompilar | La app abre y navega |
| `curl` da `Bad hostname` | Se usaron los signos `< >` | Escribir la URL sin corchetes angulares | `200 OK` |
| Timeout desde la PC pero `200` local | Firewall del equipo o URL incorrecta | Verificar puerto 8000 y la URL configurada | `curl` responde |
| `INSTALL_FAILED_USER_RESTRICTED` (MIUI) | Instalación por USB restringida | Activar "Instalar por USB" y confirmar en el teléfono | `adb install` exitoso |
| `/health` con `database_connected:false` | `DATABASE_URL` incorrecta | Revisar `.env` y reiniciar el contenedor | `database_connected:true` |
| Login falla sin red | Backend inaccesible | La app usa respaldo local | Sesión inicia en modo local |
| No aparecen recetas nuevas | Sin token o sin conexión | Iniciar sesión y reintentar **Actualizar** | Catálogo actualizado |
| PDF no se abre | Sin visor instalado | Se comparte con `FileProvider` | Diálogo de compartir |

## 9.5 Mantenimiento

- Revisar `gradle/libs.versions.toml` y `backend/requirements.txt`.
- Ejecutar `testDebugUnitTest` y `lintVitalRelease` antes de cada release.
- Rotar las credenciales locales según la política del equipo.
- Incrementar `versionCode` en cada entrega.
- Conservar el KeyStore en un lugar seguro; sin él no se pueden firmar actualizaciones.

---

# 10 Anexos y referencias

## 10.1 Evidencias

| Evidencia | Ubicación |
|---|---|
| Diagramas del sistema | `docs/img/fig-01..fig-08` |
| KeyStore y firma | `docs/evidencias/07-compilacion/01-keytool.txt` |
| Compilación y verificación | `docs/evidencias/07-compilacion/02..06` |
| Instalación y arranque | `docs/evidencias/07-compilacion/07..08` |
| Salud del backend | `docs/evidencias/08-seguridad/02-backend-health.txt` |
| Operación (capturas) | `docs/evidencias/09-operacion/` |

## 10.2 Documentación complementaria

| Documento | Descripción |
|---|---|
| `README.md` | Visión general, arquitectura y guía rápida. |
| `docs/manual-tecnico.md` | Este documento. |
| `app/build.gradle.kts` | Configuración de compilación y firma. |
| `backend/app/main.py` | Contrato de la API. |

## 10.3 Lista de verificación de entrega

- [x] Repositorio público con `main` actualizada y tag `v1.0.2`.
- [x] `.gitignore` protege KeyStore, `.env`, `local.properties`, APK y AAB.
- [x] `applicationId`, `versionName` y `versionCode` correctos.
- [x] Icono y nombre oficial verificados en el APK.
- [x] KeyStore generado y firma configurada.
- [x] APK firmado y verificado con `apksigner`.
- [x] AAB firmado y verificado con `jarsigner`.
- [x] APK release instalado y ejecutándose.
- [x] Backend local probado y documentado.
- [x] Manual con los 10 apartados y diagramas numerados.
- [x] Evidencias reales en `docs/evidencias/`.
- [x] Sin contraseñas, claves de API ni datos sensibles en el repositorio.
- [x] Limitaciones declaradas y justificadas.

## 10.4 Referencias

[1] ISO/IEC/IEEE 15289:2019. *Content of life-cycle information items (documentation)*. <https://www.iso.org/standard/74909.html>

[2] ISO/IEC/IEEE 12207:2026. *Software life cycle processes*. <https://www.iso.org/standard/90219.html>

[3] ISO/IEC 25010:2023. *Product quality model*. <https://www.iso.org/standard/78176.html>

[4] NIST SP 800-218 (2022). *Secure Software Development Framework v1.1*. <https://csrc.nist.gov/pubs/sp/800/218/final>

[5] Android Developers. *Sign your app*. <https://developer.android.com/studio/publish/app-signing>

[6] Android Developers. *Android App Bundle*. <https://developer.android.com/guide/app-bundle>

[7] Android Developers. *Room persistence library*. <https://developer.android.com/training/data-storage/room>

[8] FastAPI. *Documentation*. <https://fastapi.tiangolo.com/>

[9] PostgreSQL Global Development Group. *PostgreSQL 16 Documentation*. <https://www.postgresql.org/docs/16/>

[10] Docker Inc. *Docker Compose documentation*. <https://docs.docker.com/compose/>
