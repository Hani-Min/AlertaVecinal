# AlertaVecinal

App Android para reportar incidencias urbanas (baches, alumbrado, basura, seguridad) con foto y ubicación. Funciona sin internet: los reportes se guardan en el teléfono y se suben a la nube cuando hay conexión.

Proyecto integrador de Desarrollo de Aplicaciones Móviles — ITVO.

## Tecnologías
- Kotlin + Jetpack Compose (Material 3)
- Clean Architecture (domain / data / presentation / di)
- Room (caché local y cola offline)
- DataStore (preferencias: radio, categorías, tema)
- Supabase (Auth, base de datos Postgres y Storage de fotos)
- Koin (inyección de dependencias)
- JUnit + kotlinx-coroutines-test (pruebas unitarias)

## Arquitectura

```mermaid
flowchart TB
    subgraph presentation["presentation (pantallas Compose + ViewModels)"]
        UI[Pantallas] --> VM[ViewModels]
    end

    subgraph domain["domain (Kotlin puro, sin Android)"]
        UC[Casos de uso<br/>GetNearbyIncidents, CreateReport,<br/>ConfirmReport, UpdatePreferences]
        REPO[Interfaces<br/>IncidentRepository, PreferencesRepository,<br/>AuthRepository, LocationTracker]
        MODEL[Modelos<br/>IncidentReport, NewReport, UserPreferences]
        UC --> REPO
    end

    subgraph data["data (implementaciones)"]
        IMPL[IncidentRepositoryImpl<br/>repositorio híbrido]
        ROOM[(Room<br/>caché + cola offline)]
        DS[(DataStore<br/>preferencias)]
        REMOTE[RemoteIncidentDataSource<br/>AuthRepositoryImpl]
        IMPL --> ROOM
        IMPL --> REMOTE
    end

    subgraph cloud["Supabase"]
        DB[(Postgres + RLS)]
        ST[(Storage<br/>incident-photos)]
        AUTH[Auth]
    end

    DI[di: Koin<br/>AppModule] -.une interfaces con implementaciones.-> data

    VM --> UC
    REPO -.implementa.- IMPL
    REPO -.implementa.- DS
    REMOTE --> DB
    REMOTE --> ST
    REMOTE --> AUTH
```

## Flujo offline
1. Al crear un reporte se guarda primero en Room con `pendingSync = true`.
2. Se intenta subir la foto a Storage y el reporte a la tabla `incidents`.
3. Si no hay internet, queda en la cola; `syncPendingReports()` lo sube después y descarga lo nuevo.
4. Las pantallas siempre leen de Room, así que la app muestra datos aunque no haya conexión.

## Seguridad
- Reglas RLS en Supabase: solo usuarios autenticados leen reportes; cada quien crea reportes y confirmaciones solo a su nombre; un usuario confirma un reporte solo una vez (llave compuesta).
- Las llaves de Supabase se leen de `local.properties`, que no se sube a Git.

## Configuración
1. Crear un proyecto en Supabase y ejecutar el script SQL de tablas, reglas y bucket.
2. Agregar en `local.properties`:
   ```
   SUPABASE_URL=https://TU-PROYECTO.supabase.co
   SUPABASE_KEY=TU_LLAVE_PUBLISHABLE
   ```
3. Sincronizar Gradle y ejecutar la app (minSdk 26).

## Pruebas
`app/src/test/.../UseCasesTest.kt`: 4 pruebas de `GetNearbyIncidentsUseCase` (filtro por distancia y categoría) y `UpdatePreferencesUseCase` (validación del radio).

## Equipo
- Parte A (arquitectura, datos, nube, DI, pruebas): Karla Edith Mejía Antonio
- Parte B (pantallas, mapa, cámara): *Dulce Maria Rodríguez García *