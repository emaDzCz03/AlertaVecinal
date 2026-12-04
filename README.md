# AlertaVecinal

Aplicación Android nativa para que los ciudadanos reporten incidencias urbanas (baches, alumbrado, basura, fugas de agua, inseguridad) con su ubicación, las validen con votos de la comunidad y den seguimiento a su estado.

Proyecto integrador de la unidad **Persistencia de datos**, Desarrollo de Aplicaciones Móviles.

## Tecnologías

- Kotlin y Jetpack Compose (Material 3)
- Supabase: Auth, PostgreSQL con PostGIS, Storage
- Room: caché local de reportes cercanos
- DataStore: preferencias del usuario
- Hilt: inyección de dependencias
- OSMDroid con teselas de MapTiler (OpenStreetMap)
- Coroutines y Flow / StateFlow

## Arquitectura

El proyecto sigue Clean Architecture. La regla de dependencia va hacia `domain`: la capa de dominio no importa nada de Android ni de SDKs externos.

```mermaid
graph TD
    UI[presentation<br/>Compose, ViewModels, UiState/UiEvent] --> DOM[domain<br/>modelos, casos de uso, contratos]
    DATA[data<br/>Supabase, Room, DataStore, LocationManager] -->|implementa| DOM
    DI[di<br/>módulos Hilt] -->|vincula| DATA
    DI -->|provee| UI
```

Estructura de paquetes en `app/src/main/java/com/example/alertavecinal`:

| Paquete | Responsabilidad |
|---|---|
| `domain` | Modelos (`IncidentReport`, `UserPreferences`, `GeoLocation`), interfaces de repositorio y casos de uso |
| `data` | DTOs remotos, entidades de Room, DataStore, mappers `toDomain()`, implementaciones de los repositorios |
| `presentation` | Pantallas Compose (login, mapa, prueba, ajustes), ViewModels y clases selladas `UiState`/`UiEvent` |
| `di` | Módulos Hilt: cliente de Supabase, base de datos, repositorios (`@Binds`) y casos de uso |

## Flujo de datos

```mermaid
sequenceDiagram
    participant U as Usuario
    participant VM as ViewModel
    participant UC as Caso de uso
    participant R as Repositorio
    participant C as Room (caché)
    participant S as Supabase
    U->>VM: Abre el mapa
    VM->>UC: Reportes cercanos
    UC->>R: observeNearby(lat, lng, radio)
    R->>C: Lee caché
    C-->>R: Reportes guardados
    R-->>VM: Emite caché (funciona sin conexión)
    R->>S: nearby_incidents (RPC)
    S-->>R: Reportes actualizados
    R->>C: Guarda caché
    R-->>VM: Emite datos nuevos
```

## Seguridad en la nube

Las reglas están en `supabase/schema.sql`:

- **Lectura pública** de reportes y votos.
- **Escritura solo con sesión iniciada**, y el autor debe ser el usuario autenticado.
- **Voto único por usuario**: clave primaria compuesta `(report_id, user_id)`.
- **No votar tu propio reporte**: política RLS sobre `incident_votes`.
- **Fotos**: cada usuario sube solo a su carpeta `{user_id}/`.
- **Estado del reporte**: ningún ciudadano puede cambiarlo; lo actualiza el administrador desde el panel.

## Configuración

### 1. Supabase

1. Crea un proyecto en [supabase.com](https://supabase.com).
2. En **SQL Editor**, ejecuta el archivo `supabase/schema.sql` completo.
3. En **Authentication → Providers → Email**, desactiva **Confirm email** para pruebas.
4. En **Settings → API Keys** copia la **Publishable key**. **No** uses la *secret key* en la app.

### 2. MapTiler

1. Crea una cuenta en [cloud.maptiler.com](https://cloud.maptiler.com).
2. En **API Keys** crea una clave sin restricciones de user-agent ni de origen.

### 3. Credenciales en `local.properties`

Este archivo está en `.gitignore` y **no se sube al repositorio**. Crea o edita `local.properties` en la raíz del proyecto:

```properties
SUPABASE_URL=https://tu-proyecto.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_...
MAPTILER_KEY=tu-clave-de-maptiler
```

Sin estas tres claves la app compila, pero no puede iniciar sesión ni cargar el mapa.

### 4. Compilar y ejecutar

1. Abre el proyecto en Android Studio y sincroniza Gradle.
2. Ejecuta las pruebas unitarias:
   ```bash
   ./gradlew test
   ```
3. Ejecuta la app en un dispositivo físico o emulador (Run ▶).

## Pruebas

Las pruebas unitarias corren en la JVM y no necesitan emulador:

- `CreateReportUseCaseTest`, `VoteReportUseCaseTest`, `GetNearbyIncidentsUseCaseTest`: casos de uso de reportes.
- `SignInUseCaseTest`, `GetCurrentLocationUseCaseTest`, `UpdatePreferencesUseCaseTest`: casos de uso de sesión, ubicación y preferencias.
- `LoginViewModelTest`: ViewModel de acceso.
- `IncidentMappersTest`: mappers entre DTO y dominio.

## Estado de funcionalidades

| Funcionalidad | Estado |
|---|---|
| Registro e inicio de sesión (Supabase Auth) | Completo |
| Ajustes persistidos con DataStore (radio, categorías, tema) | Completo |
| Mapa con OSMDroid y reportes cercanos | Completo |
| Ubicación GPS con permisos en tiempo de ejecución | Completo |
| Caché de reportes en Room (modo sin conexión) | Completo |
| Votación con voto único y estado visible | Completo |
| Formulario de reporte con foto (cámara o galería) y compresión | Pendiente |
| Marcadores diferenciados por categoría y estado | Pendiente |
| Actualización en tiempo real | Pendiente |
| Cola de sincronización offline | Pendiente |

## Autores

Emmanuel — Desarrollo de Aplicaciones Móviles.
Abner — Desarrollo de Aplicaciones Móviles.
