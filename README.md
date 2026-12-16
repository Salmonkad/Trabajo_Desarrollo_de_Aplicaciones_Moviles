# CMQ Salud — Gestión Documental Móvil

Aplicación móvil nativa para Android desarrollada en Kotlin y Jetpack Compose para la gestión, trazabilidad, validación y digitalización de documentos laborales y clínicos en centros de salud comunal (CESFAM y SAPU).

---

## 📋 Descripción del Proyecto

El sistema centraliza la recepción, registro, sincronización y validación de expedientes documentales de funcionarios en distintos establecimientos de salud. Resuelve la dispersión de trámites administrativos mediante una arquitectura híbrida **Offline-First** que combina persistencia local en **Room (SQLite)** con sincronización en la nube vía **API REST (Retrofit + MockAPI.io)**, además de segmentación de vistas y permisos por perfil de usuario.

---

## 🚀 Características Principales

* **Autenticación Institucional y Control por Roles:**
  * Inicio de sesión con validación de RUT chileno (módulo 11) y selector dinámico de centro de salud (ej. *CESFAM Quilpué*).
  * Segmentación de visibilidad y permisos según perfil:
    * **Funcionario:** Crea expedientes nuevos, visualiza exclusivamente sus propios registros y consulta motivos de rechazo.
    * **Jefatura / Administrativo:** Supervisa expedientes de su sucursal activa (excluyendo por privacidad la categoría confidencial *Antecedentes*) y gestiona aprobaciones/rechazos.
    * **Recursos Humanos / Administrador:** Acceso transversal a todos los centros y categorías, con facultades completas de aprobación, rechazo y depuración.

* **Gestión Documental Híbrida (Room + API REST):**
  * **Sincronización Automática:** Actualización automática de estados desde la nube al ingresar a la bandeja principal (`LaunchedEffect(Unit)`), con soporte de modo offline mediante caché SQLite y manejo de conflictos (`OnConflictStrategy.REPLACE`).
  * **Creación (`POST` / Insert):** Registro de expedientes con título, categoría clínica/administrativa, fecha y observaciones.
  * **Flujo de Validación (`PUT` / Update):** Cambio de estado administrativo (*Pendiente de Revisión* ➔ *Validado* / *Rechazado*) con diálogo interactivo y motivo obligatorio ($\ge 4$ caracteres) al rechazar.
  * **Eliminación Segura (`DELETE` / Delete):** Confirmación previa antes de eliminar registros en nube y base local.

* **Digitalización y Evidencia:**
  * **Cámara Nativa:** Captura de fotografías de respaldo mediante `TakePicture` y `FileProvider` con gestión de permisos en tiempo real.
  * **Galería:** Adjunto de imágenes locales desde el dispositivo mediante `GetContent()`.

* **Usabilidad Clínica (Material Design 3):**
  * Búsqueda dinámica en tiempo real por título, categoría o RUT del funcionario.
  * Badges semánticos de estado, vista rápida de notas/observaciones e indicadores visuales de carga y error de red con opción de reintento.

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Kotlin
* **Interfaz de Usuario:** Jetpack Compose (Material Design 3)
* **Arquitectura:** MVVM (Model - View - ViewModel) con `StateFlow` y Corrutinas (`viewModelScope`)
* **Persistencia Local:** Room Database (SQLite)
* **Conectividad Remota:** Retrofit 2 + Gson Converter + MockAPI.io (CRUD REST)
* **Carga de Imágenes:** Coil Compose
* **Navegación:** Jetpack Navigation Compose con rutas tipadas
* **Acceso a Hardware:** Android Camera Intent + AndroidX `FileProvider`
* **Calidad y Testing:** JUnit 4 + Mockito (`mockito-kotlin` + `kotlinx-coroutines-test`)

---

## 📂 Estructura del Proyecto

```text
cl.duoc.cmqsalud/
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt              # Configuración de base de datos Room
│   │   └── DocumentoDao.kt             # Consultas SQLite y operaciones CRUD locales
│   ├── remote/
│   │   ├── CmqApiService.kt            # Interfaz Retrofit (@GET, @POST, @PUT, @DELETE)
│   │   ├── DocumentoDto.kt             # Modelo de transferencia JSON (MockAPI.io)
│   │   └── RetrofitClient.kt           # Instancia singleton de Retrofit y Gson
│   └── repositorio/
│       └── DocumentoRepository.kt      # Única fuente de verdad, mapeo DTO ↔ Entidad y tolerancia offline
│
├── model/
│   ├── CategoriaDocumento.kt           # Categorías clínicas y administrativas
│   ├── DocumentoFuncionario.kt         # Entidad principal Room y modelo de dominio
│   ├── EstadoDocumento.kt              # Estados del flujo de validación
│   └── PerfilUsuario.kt                # Definición de roles y permisos
│
├── navegacion/
│   └── AppNavigation.kt                # NavHost y gestión de rutas
│
├── ui/
│   ├── componentes/
│   │   └── AppComponents.kt            # Paleta clínica Material 3 y TarjetaExpediente
│   ├── home/
│   │   └── HomeScreen.kt               # Bandeja por rol, sincronización, filtros y diálogos
│   ├── login/
│   │   └── LoginScreen.kt              # Acceso institucional, selector de centro y validación RUT
│   └── registro/
│       └── RegistroScreen.kt           # Formulario de ingreso, cámara, galería y FileProvider
│
└── viewmodel/
    └── DocumentoViewModel.kt           # Gestión reactiva de estado UI y corrutinas
