# AlertaVecinal

Aplicación Android nativa para que los ciudadanos reporten incidencias urbanas (baches, alumbrado, basura, fugas de agua, inseguridad) con su ubicación, las validen con votos de la comunidad y den seguimiento a su estado.

Proyecto integrador de la unidad **Persistencia de datos**, Desarrollo de Aplicaciones Móviles.

## Tecnologías

- Kotlin y Jetpack Compose (Material 3)
- Supabase: Auth, PostgreSQL con PostGIS, Storage
- Room: caché local de reportes cercanos y cola de reportes pendientes
- DataStore: preferencias del usuario (radio, categorías y tema)
- Hilt: inyección de dependencias
- OSMDroid con teselas de MapTiler (basadas en OpenStreetMap)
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
| `domain` | Modelos (`IncidentReport`, `UserPreferences`, `GeoLocation`, `SubmitOutcome`), interfaces de repositorio y casos de uso |
| `data` | DTOs remotos, entidades de Room, DataStore, mappers `toDomain()`, ubicación, compresión de fotos, conectividad y cola de pendientes |
| `presentation` | Pantallas Compose (login, mapa, reportar, seguimiento, ajustes), ViewModels y clases selladas `UiState`/`UiEvent` |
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

## Modo sin conexión

- **Mapa:** muestra los últimos reportes guardados en Room cuando no hay red.
- **Reportes:** si no hay conexión, o si el envío falla por red, el reporte se guarda en Room con su foto ya comprimida. Al abrir la pestaña Reportar se intenta enviar lo pendiente.
- **Validación:** los reportes con datos inválidos no se guardan en la cola.

## Seguridad en la nube

Las reglas están en `supabase/schema.sql`:

- **Lectura pública** de reportes y votos.
- **Escritura solo con sesión iniciada**, y el autor debe ser el usuario autenticado.
- **Voto único por usuario**: clave primaria compuesta `(report_id, user_id)`.
- **No votar tu propio reporte**: política RLS sobre `incident_votes`.
- **Fotos**: cada usuario sube solo a su carpeta `{user_id}/`.
- **Estado del reporte**: ningún ciudadano puede cambiarlo; lo actualiza el administrador desde el panel de Supabase.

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

## Pantallas

| Pestaña | Función |
|---|---|
| Mapa | Reportes cercanos con marcadores por estado (color) y categoría (letra). Centrado en la ubicación real. |
| Reportar | Formulario con título, descripción, categoría, foto de galería y ubicación GPS. |
| Seguimiento | Lista de reportes cercanos con su estado, votos y botón de votar. Al tocar un reporte se abre su detalle con foto. |
| Ajustes | Radio de búsqueda, categorías visibles, tema oscuro y cerrar sesión. |

## Pruebas

Las pruebas unitarias corren en la JVM y no necesitan emulador:

- `CreateReportUseCaseTest`, `VoteReportUseCaseTest`, `GetNearbyIncidentsUseCaseTest`: casos de uso de reportes.
- `SubmitReportUseCaseTest`: envío con y sin conexión, y cola de pendientes.
- `SignInUseCaseTest`, `GetCurrentLocationUseCaseTest`, `UpdatePreferencesUseCaseTest`: casos de uso de sesión, ubicación y preferencias.
- `LoginViewModelTest`: ViewModel de acceso.
- `IncidentMappersTest`: mappers entre DTO y dominio.

## Estado de funcionalidades

| Funcionalidad | Estado   |
|---|----------|
| Registro e inicio de sesión (Supabase Auth) | Completo |
| Ajustes persistidos con DataStore (radio, categorías, tema) | Completo |
| Mapa con OSMDroid y reportes cercanos | Completo |
| Marcadores diferenciados por estado y categoría | Completo |
| Ubicación GPS con permisos en tiempo de ejecución | Completo |
| Formulario de reporte con foto de galería y compresión | Completo |
| Caché de reportes en Room (mapa sin conexión) | Completo |
| Cola de reportes pendientes (envío al recuperar conexión) | Completo |
| Votación con voto único | Completo |
| Seguimiento del estado en lista | Completo |
| Respaldo de actualización cada 30 segundos | Completo |
| Actualización en tiempo real con Supabase Realtime (reportes y votos) | Completo |
| Pantalla de detalle de reporte (foto, descripción, estado y votos) | Completo |
| Foto desde cámara | Completo |

## Lista de verificación para la demostración

Según la especificación, la demostración debe mostrar:

- [ ] Crear un reporte con foto real desde la pestaña Reportar.
- [ ] Ver el reporte aparecer en otro dispositivo conectado (o en el panel de Supabase) sin refrescar.
- [ ] Cambiar el estado de un reporte y ver el cambio de color en el mapa.
- [ ] Usar la app en modo avión: el mapa muestra los reportes guardados en Room.
- [ ] Crear un reporte sin conexión, quitar el modo avión y verlo enviarse.
- [ ] Ejecutar `./gradlew test` y mostrar que las pruebas pasan.

## Diseño de interfaz

La interfaz sigue un estilo sobrio e institucional, pensado para que el ciudadano entienda rápido qué hacer en cada pantalla.

- **Color principal:** azul institucional `#1F4E79`, usado en botones, títulos y elementos activos. Los tonos de superficie son azul grisáceos, sin el color lavanda por defecto de Material 3.
- **Tema claro y oscuro:** ambos usan la misma paleta de marca. El tema oscuro se activa desde Ajustes.
- **Logo:** un pin de mapa en azul con un círculo blanco central. Aparece en el icono de la app, en la pantalla de acceso y en la cabecera de cada pestaña.
- **Estados del reporte:** rojo para Pendiente, naranja para En revisión y verde para Resuelto. El mismo código de color se usa en el mapa, en las tarjetas de Seguimiento y en el detalle.
- **Navegación:** cuatro pestañas en la parte inferior (Mapa, Reportar, Seguimiento y Ajustes) con una cabecera que muestra el logo y la sección actual.
- **Textos en español:** las categorías se muestran como "Bache", "Alumbrado", "Fuga de agua", etc., nunca con sus nombres técnicos.

Las decisiones de diseño se tomaron para una app de uso comunitario: poco color, jerarquía clara y acciones principales siempre visibles.

## Uso de inteligencia artificial

Este proyecto fue desarrollado con apoyo de **Claude**, un asistente de inteligencia artificial de Anthropic.

Claude se utilizó para:

- Proponer la estructura de paquetes y la separación por capas, y revisar que la regla de dependencia se cumpliera.
- Escribir borradores de código Kotlin, pruebas unitarias, consultas SQL de Supabase y la configuración de Gradle.
- Revisar errores de compilación y de ejecución a partir de los mensajes que el estudiante compartió.
- Redactar partes de esta documentación.

El estudiante revisó, probó en dispositivo y ajustó cada parte del código. Las decisiones de diseño, la configuración de Supabase y la validación del funcionamiento son responsabilidad del estudiante.

## Autor

Emmanuel — Desarrollo de Aplicaciones Móviles.
Abner — Desarrollo de Aplicaciones Móviles.
