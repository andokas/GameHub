# GameHub

**Aplicación Android para Gestión de Videojuegos**

---

## Índice

1. [Elementos de Valoración Utilizados](#1-elementos-de-valoración-utilizados)
2. [Descripción de Clases y Base de Datos](#2-descripción-de-clases-y-base-de-datos)
3. [Manual de Usuario](#3-manual-de-usuario)
4. [Dificultades Encontradas](#4-dificultades-encontradas)
5. [Fuentes Utilizadas](#5-fuentes-utilizadas)

---

## 1. Elementos de Valoración Utilizados

### 1.1 Elementos Básicos Implementados

#### RecyclerView con CardView
- **Funcionalidad**: Visualización eficiente de listas de videojuegos
- **Ubicación**: `CollectionFragment.java` y `BacklogFragment.java`
- **Implementación**: 
  - Adaptador personalizado `GameAdapter.java`
  - Layout de tarjeta `item_game.xml`
  - Soporte para GridLayoutManager (2 columnas en horizontal)
  - Animaciones de entrada para cada elemento (efecto caída)

#### Base de Datos Local
- **Funcionalidad**: Persistencia de datos de videojuegos
- **Implementación**:
  - Entity: `Game.java` (tabla games con 10 campos)
  - DAO: `GameDao.java` (operaciones CRUD + consultas personalizadas)
  - Database: `AppDatabase.java` (singleton, versión 1)
- **Datos almacenados**: título, plataforma, género, año, estado, calificación, horas jugadas, precio, fecha adquisición, notas

#### Diálogos (AlertDialog)
- **Funcionalidad**: Interacciones con el usuario
- **Implementación**:
  - Confirmación de eliminación de juegos
  - Selector de idioma (3 opciones: Español, English, Euskera)
  - Mensajes de confirmación al salir
  - Diálogos de éxito/error en operaciones

#### Notificaciones Locales
- **Funcionalidad**: Notificaciones push para recordatorios
- **Implementación**: `NotificationHelper.java`
- **Características**:
  - Canal de notificaciones "gamehub_channel"
  - Notificación al iniciar la app con estadísticas
  - Intent para abrir MainActivity al pulsar
  - Icono personalizado y estilo expandible

#### Control de Pila de Actividades
- **Funcionalidad**: Navegación coherente entre pantallas
- **Implementación**:
  - `launchMode="singleTop"` en MainActivity
  - `parentActivityName` en actividades secundarias
  - `finish()` y flags de Intent según contexto
  - Transiciones animadas entre actividades

### 1.2 Elementos Opcionales Implementados

#### ✅ 1. Utilización de Fragments
- **Funcionalidad**: Interfaz modular y adaptativa
- **Implementación**: 4 fragments principales
  - `CollectionFragment`: Lista de juegos en colección
  - `BacklogFragment`: Lista de juegos pendientes
  - `StatsFragment`: Estadísticas y resumen
  - `GameDetailFragment`: Detalle en modo dual-panel
- **Comportamiento según orientación**:
  - **Vertical**: Un solo panel, fragments en `fragmentContainer`
  - **Horizontal**: Dos paneles, lista + detalle simultáneos
  - Layouts: `layout/activity_main.xml` y `layout-land/activity_main.xml`

#### ✅ 2. Multiidioma (3 idiomas)
- **Funcionalidad**: Soporte completo para 3 idiomas
- **Implementación**:
  - Español (por defecto): `values/strings.xml`
  - English: `values-en/strings.xml`
  - Euskera: `values-eu/strings.xml`
- **Sistema de cambio**: `LocaleHelper.java`
  - Método `wrap()` en `attachBaseContext()` de todas las actividades
  - Persistencia con SharedPreferences
  - Selector de idioma en menú lateral

#### ✅ 3. Lectura/Escritura de Archivos de Texto
- **Funcionalidad**: Exportación e importación de datos
- **Implementación**: `FileHelper.java`
- **Operaciones**:
  - `exportGamesToFile()`: Exporta juegos a CSV en almacenamiento interno
  - `importGamesFromFile()`: Importa juegos desde archivo CSV
- **Formato**: CSV con separador "|" para compatibilidad
- **Ubicación**: `/data/data/com.example.gestorvideojuegos/files/gamehub_export.txt`

#### ✅ 4. Uso de Preferencias
- **Funcionalidad**: Configuración de usuario
- **Implementación**: `SettingsActivity.java` con SharedPreferences
- **Preferencias almacenadas**:
  - Idioma seleccionado (`language_pref`)
  - Tema visual (`theme_pref`) - claro/oscuro
  - Mostrar notificaciones (`notifications_enabled`)
  - Vista de lista/grid (`view_mode`)
  - Ordenación preferida (`sort_preference`)
- **Archivo**: `gamevault_prefs.xml`

#### ✅ 5. Estilos y Temas Personalizados
- **Funcionalidad**: Identidad visual coherente
- **Implementación**: `values/themes.xml`
- **Temas definidos**:
  - `Theme.GameHub`: Tema principal con Material Components
  - `Theme.GameHub.Splash`: Tema sin ActionBar para pantalla de inicio
- **Estilos personalizados**:
  - `GameHubToolbar`: Barra de herramientas con elevación
  - `GameHubButton`: Botones con esquinas redondeadas
  - `GameHubCard`: Tarjetas con sombra
  - `GameHubDialog`: Diálogos personalizados
- **Colores**: Paleta personalizada (colorPrimary, colorAccent, etc.)

#### ✅ 6. Intents Implícitos
- **Funcionalidad**: Interacción con otras apps
- **Implementación en `GameDetailActivity.java`**:
  - **Compartir**: Intent.ACTION_SEND para compartir título y plataforma
  - **Búsqueda Web**: Intent.ACTION_VIEW con URL de búsqueda Google

#### ✅ 7. Toolbar + NavigationDrawer
- **Funcionalidad**: Navegación principal de la aplicación
- **Implementación**: 
  - `Toolbar` en todas las actividades con estilo `GameHubToolbar`
  - `NavigationDrawer` en `MainActivity` con `DrawerLayout`
  - `NavigationView` con menú `menu/nav_menu.xml`
- **Elementos del menú**:
  - Mi Colección (icono: videogame_asset)
  - Backlog (icono: pending_actions)
  - Estadísticas (icono: bar_chart)
  - Configuración (icono: settings)
  - Exportar (icono: download)
  - Cambiar idioma (icono: language)


#### ✅ 8. Animaciones Personalizadas
- **Funcionalidad**: Experiencia de usuario fluida y atractiva
- **Implementación**: 8 archivos XML en `res/anim/`
- **Animaciones creadas**:
  - `fade_in.xml` / `fade_out.xml`: Transiciones suaves
  - `slide_in_right.xml` / `slide_out_left.xml`: Deslizamiento horizontal
  - `slide_in_left.xml` / `slide_out_right.xml`: Deslizamiento inverso
  - `splash_icon.xml`: Rebote y rotación del icono de inicio
  - `splash_title.xml` / `splash_subtitle.xml`: Entrada del texto
  - `item_animation_fall_down.xml`: Efecto caída en RecyclerView
  - `scale_up.xml`: Escala para FAB
- **Aplicadas en**:
  - Transiciones entre actividades (`overridePendingTransition()`)
  - Entrada de elementos de RecyclerView
  - SplashActivity
  - Transiciones de fragments
  - Estados vacíos (empty states)

---

## 2. Descripción de Clases y Base de Datos

### 2.1 Diagrama de Clases Principal

```
┌──────────────────────────────────────────────────────────────────────┐
│                          ARQUITECTURA GENERAL                         │
└──────────────────────────────────────────────────────────────────────┘

┌─────────────────┐     ┌──────────────────┐     ┌─────────────────┐
│   Activities    │     │    Fragments     │     │    Database     │
├─────────────────┤     ├──────────────────┤     ├─────────────────┤
│ SplashActivity  │     │CollectionFragment│     │  AppDatabase    │
│ MainActivity    │────▶│ BacklogFragment  │────▶│    GameDao      │
│GameDetailActivity│    │  StatsFragment   │     │   Game (Entity) │
│AddEditGameActivity    │GameDetailFragment│     └─────────────────┘
│SettingsActivity │     └──────────────────┘              │
└─────────────────┘              │                        │
        │                        │                        │
        ▼                        ▼                        ▼
┌─────────────────┐     ┌──────────────────┐     ┌─────────────────┐
│    Adapters     │     │     Utils        │     │     Models      │
├─────────────────┤     ├──────────────────┤     ├─────────────────┤
│  GameAdapter    │     │ NotificationHelper│    │      Game       │
└─────────────────┘     │   FileHelper     │     └─────────────────┘
                        │  LocaleHelper    │
                        └──────────────────┘
```

### 2.2 Clases Principales

#### 2.2.1 Activities

##### SplashActivity
```java
Clase: com.example.gestorvideojuegos.activities.SplashActivity
Hereda de: AppCompatActivity
```
- **Propósito**: Pantalla de carga inicial con animaciones
- **Ciclo de vida**:
  - `onCreate()`: Configura animaciones y handler de retardo
  - `attachBaseContext()`: Aplica contexto localizado
- **Métodos principales**:
  - `animateSplash()`: Carga y aplica 3 animaciones al icono y textos
- **Transición**: Navega a MainActivity después de 1800ms con fade

##### MainActivity
```java
Clase: com.example.gestorvideojuegos.activities.MainActivity
Hereda de: AppCompatActivity
Implementa: NavigationView.OnNavigationItemSelectedListener
```
- **Propósito**: Actividad principal con Navigation Drawer y gestión de fragments
- **Atributos**:
  - `DrawerLayout drawerLayout`
  - `NavigationView navigationView`
  - `Toolbar toolbar`
  - `FloatingActionButton fabAddGame`
  - `AppDatabase db`
  - `boolean isDualPane`: Indica si está en modo dual-panel
  - `GameDetailFragment detailFragment`: Fragment de detalle para landscape
- **Métodos principales**:
  - `loadFragment(Fragment, String)`: Carga fragment con animación
  - `onNavigationItemSelected(MenuItem)`: Gestiona clics en menú lateral
  - `showGameInDetailPane(Game)`: Muestra juego en panel derecho (landscape)
  - `updateNavHeader()`: Actualiza contador de juegos en header
  - `showLanguageDialog()`: Muestra selector de 3 idiomas
  - `exportGames()` / `importGames()`: Gestiona export/import de datos
- **Estados gestionados**: Colección, Backlog, Estadísticas

##### GameDetailActivity
```java
Clase: com.example.gestorvideojuegos.activities.GameDetailActivity
Hereda de: AppCompatActivity
```
- **Propósito**: Muestra detalle completo de un videojuego
- **Atributos**:
  - `Game game`: Objeto con datos del juego
  - `TextView` x10: Para mostrar todos los campos
- **Métodos principales**:
  - `loadGameData()`: Carga juego desde BD por ID
  - `populateViews()`: Rellena vistas con animación fade-in
  - `deleteGame()`: Elimina juego tras confirmación con AlertDialog
  - `editGame()`: Abre AddEditGameActivity en modo edición
  - `shareGame()`: Intent implícito ACTION_SEND
  - `searchGameOnline()`: Intent implícito ACTION_VIEW con URL Google
- **Menú de opciones**: Editar, Compartir, Buscar online, Eliminar

##### AddEditGameActivity
```java
Clase: com.example.gestorvideojuegos.activities.AddEditGameActivity
Hereda de: AppCompatActivity
```
- **Propósito**: Formulario para añadir o editar videojuegos
- **Modos**: 
  - Añadir (game_id = -1): Crea nuevo juego
  - Editar (game_id > 0): Modifica existente
- **Campos del formulario**:
  - EditText: título, plataforma, género, año, horas, precio, notas
  - Spinner: estado (Colección/Backlog)
  - RatingBar: calificación (0-5 estrellas)
  - DatePicker (diálogo): fecha de adquisición
- **Validaciones**:
  - Título obligatorio
  - Año entre 1950 y año actual
  - Precio no negativo
- **Métodos principales**:
  - `saveGame()`: Inserta o actualiza en BD
  - `showDatePicker()`: Muestra DatePickerDialog
  - `validateInput()`: Valida campos antes de guardar

##### SettingsActivity
```java
Clase: com.example.gestorvideojuegos.activities.SettingsActivity
Hereda de: AppCompatActivity
```
- **Propósito**: Pantalla de configuración de preferencias
- **Preferencias gestionadas**:
  - `SwitchCompat` para notificaciones
  - `RadioGroup` para vista (lista/grid)
  - `Spinner` para ordenación (título, año, calificación)
  - Botón para cambiar idioma
  - Botón para cambiar tema (futuro)
- **Métodos principales**:
  - `loadPreferences()`: Carga valores desde SharedPreferences
  - `savePreferences()`: Guarda cambios al salir
- **SharedPreferences**: Nombre "gamevault_prefs"

#### 2.2.2 Fragments

##### CollectionFragment
```java
Clase: com.example.gestorvideojuegos.fragments.CollectionFragment
Hereda de: Fragment
```
- **Propósito**: Muestra lista de juegos con estado "En Colección"
- **Atributos**:
  - `RecyclerView recyclerView`
  - `GameAdapter adapter`
  - `List<Game> gameList`
  - `View emptyStateView`: Vista cuando no hay juegos
- **Métodos principales**:
  - `loadGames()`: Consulta BD con `dao.getGamesByStatus(STATUS_COLLECTION)`
  - `onGameClick(Game)`: Maneja clic en modo single/dual-pane
  - `showEmptyState()` / `hideEmptyState()`: Animación de estado vacío
- **Configuración**: GridLayoutManager con 2 columnas en horizontal

##### BacklogFragment
```java
Clase: com.example.gestorvideojuegos.fragments.BacklogFragment
Hereda de: Fragment
```
- **Propósito**: Muestra lista de juegos pendientes (Backlog)
- **Estructura**: Idéntica a CollectionFragment pero filtra por `STATUS_BACKLOG`
- **Diferencias**: Icono de estado vacío y mensaje personalizados

##### StatsFragment
```java
Clase: com.example.gestorvideojuegos.fragments.StatsFragment
Hereda de: Fragment
```
- **Propósito**: Muestra estadísticas globales de la colección
- **Datos mostrados**:
  - Total de juegos
  - Juegos en colección vs backlog
  - Calificación promedio
  - Total de horas jugadas
  - Valor total de la colección
  - Juego más reciente
  - Juego mejor valorado
- **Consultas BD**:
  - `getTotalGames()`
  - `getGamesByStatus()`
  - `getAverageRating()`
  - `getTotalHoursPlayed()`
  - `getTotalPrice()`
- **Diseño**: CardViews con iconos para cada estadística

##### GameDetailFragment
```java
Clase: com.example.gestorvideojuegos.fragments.GameDetailFragment
Hereda de: Fragment
```
- **Propósito**: Versión fragment de GameDetailActivity para dual-pane
- **Interfaz**: `OnGameDeletedListener` para callback a MainActivity
- **Métodos principales**:
  - `showGameDetail(Game)`: Muestra datos del juego con animación
  - `showEmptyState()`: Muestra mensaje "Selecciona un juego"
- **Acciones**: Ver detalles (no editar/eliminar desde fragment)

#### 2.2.3 Adapters

##### GameAdapter
```java
Clase: com.example.gestorvideojuegos.adapters.GameAdapter
Hereda de: RecyclerView.Adapter<GameAdapter.GameViewHolder>
```
- **Propósito**: Adaptador para RecyclerView de juegos con animaciones
- **ViewHolder interno**:
  - `TextView tvTitle, tvPlatform, tvGenre, tvYear`
  - `RatingBar ratingBar`
  - `CardView cardView`
- **Atributos**:
  - `List<Game> gameList`: Lista de juegos a mostrar
  - `OnGameClickListener listener`: Interfaz para clics
  - `int lastPosition`: Para animación progresiva
  - `Context context`
- **Métodos principales**:
  - `onCreateViewHolder()`: Infla layout `item_game.xml`
  - `onBindViewHolder()`: Rellena datos y aplica animación
  - `setAnimation(View, int)`: Aplica animación fall-down si position > lastPosition
  - `getItemCount()`: Retorna tamaño de lista
- **Interfaz**:
```java
public interface OnGameClickListener {
    void onGameClick(Game game);
}
```

#### 2.2.4 Utils

##### NotificationHelper
```java
Clase: com.example.gestorvideojuegos.utils.NotificationHelper
```
- **Propósito**: Gestión de notificaciones locales
- **Constantes**:
  - `CHANNEL_ID = "gamehub_channel"`
  - `CHANNEL_NAME = "GameHub Notifications"`
  - `NOTIFICATION_ID = 1001`
- **Métodos**:
  - `createNotificationChannel(Context)`: Crea canal en Android 8+
  - `showStatsNotification(Context, int)`: Muestra notificación con estadísticas
- **Características**:
  - Intent a MainActivity al pulsar
  - Icono: `ic_launcher`
  - Estilo: BigTextStyle para textos largos
  - Prioridad: HIGH para mostrar siempre

##### FileHelper
```java
Clase: com.example.gestorvideojuegos.utils.FileHelper
```
- **Propósito**: Exportación e importación de juegos en CSV
- **Constantes**:
  - `FILE_NAME = "gamehub_export.txt"`
  - `DELIMITER = "|"`
- **Métodos**:
  - `exportGamesToFile(Context, List<Game>)`: Escribe juegos a archivo
    - Formato: `título|plataforma|género|año|estado|calificación|horas|precio|fecha|notas`
    - Ubicación: `context.getFilesDir()`
    - BufferedWriter para eficiencia
  - `importGamesFromFile(Context)`: Lee archivo y retorna lista
    - BufferedReader línea por línea
    - split() con delimiter
    - Manejo de errores con try-catch
- **Retorno**: Lista vacía si no existe archivo o error

##### LocaleHelper
```java
Clase: com.example.gestorvideojuegos.utils.LocaleHelper
```
- **Propósito**: Gestión de multiidioma persistente
- **Constantes**:
  - `LANG_ES = "es"` (Español - defecto)
  - `LANG_EN = "en"` (English)
  - `LANG_EU = "eu"` (Euskera)
  - `PREFS_NAME = "settings"`
  - `KEY_LANGUAGE = "language_pref"`
- **Métodos**:
  - `wrap(Context)`: Envuelve contexto con locale guardado
    - Llama a `updateResources()`
    - Retorna contexto modificado
  - `setLocale(Context, String)`: Guarda idioma en SharedPreferences
  - `getLanguage(Context)`: Obtiene idioma guardado (defecto: español)
  - `updateResources(Context, String)`: Aplica Locale a Configuration
- **Uso**: En `attachBaseContext()` de todas las actividades

#### 2.2.5 Models

##### Game
```java
Clase: com.example.gestorvideojuegos.models.Game
Anotación: @Entity(tableName = "games")
```
- **Propósito**: Entidad de Room para videojuego
- **Atributos**:
  - `@PrimaryKey(autoGenerate = true) int id`
  - `@ColumnInfo(name = "title") String title`
  - `@ColumnInfo(name = "platform") String platform`
  - `@ColumnInfo(name = "genre") String genre`
  - `@ColumnInfo(name = "year") int year`
  - `@ColumnInfo(name = "status") String status` (Colección/Backlog)
  - `@ColumnInfo(name = "rating") float rating` (0-5)
  - `@ColumnInfo(name = "hours_played") int hoursPlayed`
  - `@ColumnInfo(name = "price") double price`
  - `@ColumnInfo(name = "purchase_date") String purchaseDate`
  - `@ColumnInfo(name = "notes") String notes`
- **Constantes**:
  - `STATUS_COLLECTION = "Colección"`
  - `STATUS_BACKLOG = "Backlog"`
- **Métodos**:
  - Constructor completo
  - Getters y setters para todos los campos
  - Constructor vacío para Room

### 2.3 Base de Datos

#### 2.3.1 Diagrama Entidad-Relación

```
┌──────────────────────────────────────────────────────┐
│                    TABLE: games                      │
├────────────────────┬─────────────────────────────────┤
│ COLUMN             │ TYPE                            │
├────────────────────┼─────────────────────────────────┤
│ id (PK)            │ INTEGER (autoincrement)         │
│ title              │ TEXT (NOT NULL)                 │
│ platform           │ TEXT                            │
│ genre              │ TEXT                            │
│ year               │ INTEGER                         │
│ status             │ TEXT ("Colección"/"Backlog")    │
│ rating             │ REAL (0.0 - 5.0)                │
│ hours_played       │ INTEGER                         │
│ price              │ REAL                            │
│ purchase_date      │ TEXT (formato: dd/MM/yyyy)      │
│ notes              │ TEXT                            │
└────────────────────┴─────────────────────────────────┘
```

#### 2.3.2 GameDao (Data Access Object)

```java
Interface: com.example.gestorvideojuegos.database.GameDao
Anotación: @Dao
```

**Operaciones disponibles**:

1. **Insertar**:
```java
@Insert
void insert(Game game);
```

2. **Actualizar**:
```java
@Update
void update(Game game);
```

3. **Eliminar**:
```java
@Delete
void delete(Game game);
```

4. **Consultas**:
```java
// Obtener todos los juegos
@Query("SELECT * FROM games ORDER BY title ASC")
List<Game> getAllGames();

// Obtener juego por ID
@Query("SELECT * FROM games WHERE id = :gameId")
Game getGameById(int gameId);

// Filtrar por estado
@Query("SELECT * FROM games WHERE status = :status ORDER BY title ASC")
List<Game> getGamesByStatus(String status);

// Estadísticas
@Query("SELECT COUNT(*) FROM games")
int getTotalGames();

@Query("SELECT AVG(rating) FROM games WHERE rating > 0")
float getAverageRating();

@Query("SELECT SUM(hours_played) FROM games")
int getTotalHoursPlayed();

@Query("SELECT SUM(price) FROM games")
double getTotalPrice();

// Ordenación personalizada
@Query("SELECT * FROM games ORDER BY rating DESC LIMIT 1")
Game getTopRatedGame();

@Query("SELECT * FROM games ORDER BY id DESC LIMIT 1")
Game getMostRecentGame();
```

#### 2.3.3 AppDatabase

```java
Clase: com.example.gestorvideojuegos.database.AppDatabase
Hereda de: RoomDatabase
Anotación: @Database(entities = {Game.class}, version = 1, exportSchema = false)
```

**Patrón Singleton**:
```java
private static AppDatabase instance;

public static synchronized AppDatabase getInstance(Context context) {
    if (instance == null) {
        instance = Room.databaseBuilder(
            context.getApplicationContext(),
            AppDatabase.class,
            "gamevault_db"
        )
        .allowMainThreadQueries() // Solo para desarrollo
        .build();
    }
    return instance;
}

public abstract GameDao gameDao();
```

### 2.4 Diagrama de Navegación

```
┌─────────────────┐
│ SplashActivity  │
│   (1800ms)      │
└────────┬────────┘
         │ fade transition
         ▼
┌─────────────────────────────────────────────────────────┐
│             MainActivity (NavigationDrawer)             │
│  ┌──────────────────────────────────────────────────┐  │
│  │         Toolbar + DrawerToggle                   │  │
│  └──────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Fragment Container (Tabs via NavDrawer)         │  │
│  │  ┌────────────────────────────────────────────┐  │  │
│  │  │ CollectionFragment / BacklogFragment      │  │  │
│  │  │              / StatsFragment               │  │  │
│  │  └────────────────────────────────────────────┘  │  │
│  │  (landscape: + GameDetailFragment en panel 2)  │  │
│  └──────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────┐  │
│  │         FloatingActionButton (+)                 │  │
│  └──────────────────────────────────────────────────┘  │
└────┬─────────────────────────────────────┬────────────┘
     │                                      │
     │ Menú: Configuración                 │ FAB / Item Click
     ▼                                      ▼
┌──────────────────┐             ┌─────────────────────┐
│SettingsActivity  │             │AddEditGameActivity  │
│  - Notifications │             │  (ADD / EDIT mode)  │
│  - View Mode     │             │   - Formulario      │
│  - Language      │             │   - Validaciones    │
│  - Sort          │             └──────────┬──────────┘
└──────────────────┘                        │ Guardar
                                            ▼
                      ┌─────────────────────────────────┐
                      │    GameDetailActivity           │
      ┌───────────────│    (Solo en portrait)           │
      │               │  - Ver detalle completo         │
      │               │  - Editar / Eliminar            │
 Click│               │  - Compartir / Buscar online    │
 Item │               └─────────────────────────────────┘
 (portrait)                       │
      │                            │ Editar
      │                            ▼
      └──────────────────▶ AddEditGameActivity
                             (EDIT mode)

Intents Implícitos desde GameDetailActivity:
├─ ACTION_SEND    → Apps de compartir (WhatsApp, etc.)
└─ ACTION_VIEW    → Navegador web (búsqueda Google)
```

**Flujo de navegación**:
1. App inicia → SplashActivity (animada)
2. Tras 1.8s → MainActivity con CollectionFragment
3. NavigationDrawer permite cambiar entre fragments
4. FAB (+) → AddEditGameActivity (modo añadir)
5. Clic en item:
   - **Portrait**: Abre GameDetailActivity
   - **Landscape**: Muestra en GameDetailFragment (panel derecho)
6. Desde detalle: Editar → AddEditGameActivity (modo editar)
7. Configuración → SettingsActivity

---

## 3. Manual de Usuario

### 3.1 Requisitos del Sistema

- **Sistema Operativo**: Android 7.0 (API 24) o superior
- **Espacio**: ~15 MB
- **Permisos**: Notificaciones (opcional)

### 3.2 Instalación

1. Descargar archivo APK
2. Habilitar "Instalar apps desconocidas" en Configuración de Android
3. Ejecutar APK y seguir pasos de instalación

### 3.3 Inicio de la Aplicación

#### 3.3.1 Pantalla de Bienvenida (Splash Screen)

Al abrir GameHub por primera vez, aparece una pantalla animada con:
- Logo de la aplicación con efecto rebote
- Título "GameHub" con deslizamiento
- Subtítulo animado

![alt text](./fotos/Screenshot_2026-03-09-23-17-04-288_com.example.gestorvideojuegos.jpg)

Esta pantalla dura aproximadamente 2 segundos y te redirige automáticamente a la pantalla principal.

### 3.4 Pantalla Principal (MainActivity)

#### 3.4.1 Descripción General

La pantalla principal es el núcleo de GameHub, compuesta por:

**Elementos superiores**:
- **Barra de herramientas (Toolbar)**: Muestra el título de la sección actual
- **Icono de menú (≡)**: Abre el menú de navegación lateral

**Contenido central**:
- **Lista de videojuegos**: Muestra tus juegos según la sección seleccionada
- **Tarjetas (CardView)**: Cada juego se presenta en una tarjeta con:
  - Título del juego
  - Plataforma (ej: PlayStation 5, PC, Nintendo Switch)
  - Género (ej: RPG, Acción, Aventura)
  - Año de lanzamiento
  - Calificación (estrellas de 0 a 5)

**Botón flotante (+)**:
- Ubicado en la esquina inferior derecha
- Color: Naranja (#FF6E40)
- Función: Añadir nuevo videojuego

![alt text](./fotos/Screenshot_2026-03-09-23-17-52-618_com.example.gestorvideojuegos.jpg)

![alt text](./fotos/Screenshot_2026-03-09-23-18-03-245_com.example.gestorvideojuegos.jpg)

#### 3.4.2 Menú de Navegación Lateral (Navigation Drawer)

Para abrir el menú lateral:
1. Pulsa el icono de hamburguesa (≡) en la esquina superior izquierda
2. O desliza el dedo desde el borde izquierdo hacia la derecha

**Cabecera del menú**:
- Icono de GameHub
- Estadística rápida: "X juegos en total"

**Opciones del menú**:

1. **🎮 Mi Colección**
   - Muestra videojuegos que ya posees y has jugado/completado
   - Vista por defecto al iniciar la app

2. **⏳ Backlog**
   - Lista de juegos pendientes por jugar
   - Ideal para gestionar tu "pila de la vergüenza"

3. **📊 Estadísticas**
   - Resumen global de tu colección:
     - Total de juegos
     - Distribución (Colección vs Backlog)
     - Calificación promedio
     - Horas totales jugadas
     - Valor total invertido
     - Juego mejor valorado
     - Juego más reciente

4. **⚙️ Configuración**
   - Acceso a preferencias (ver sección 3.7)

5. **⬆️ Exportar Datos**
   - Guarda todos tus juegos en un archivo de texto
   - Ubicación: Almacenamiento interno de la app

6. **🌐 Cambiar Idioma**
   - Selector de 3 idiomas: Español, English, Euskera
   - Cambio instantáneo sin reiniciar app

![alt text](./fotos/Screenshot_2026-03-09-23-18-22-798_com.example.gestorvideojuegos.jpg)

### 3.5 Gestión de Videojuegos

#### 3.5.1 Añadir un Nuevo Videojuego

**Pasos**:

1. Pulsa el botón flotante **+** (naranja) en la esquina inferior derecha
2. Se abre el formulario "Añadir Videojuego"

**Campos del formulario**:

| Campo | Descripción | Obligatorio |
|-------|-------------|-------------|
| **Título** | Nombre del videojuego | ✅ Sí |
| **Plataforma** | Consola/PC donde se juega (ej: PS5, Xbox Series X, PC) | ❌ No |
| **Género** | Categoría (RPG, Shooter, Plataformas, etc.) | ❌ No |
| **Desarrollador** | Empresa que ha lo ha lanzado (Nintendo, Activision, Ubisoft, etc.) | ❌ No |
| **Año de lanzamiento** | Año de lanzamiento | ❌ No |
| **Puntuación** | Estrellas de 0 a 5 (arrastra el dedo) | ❌ No |
| **Estado** | Selector: "Colección" o "Backlog" | ✅ Sí |
| **Completado** | Checkbox (se selecciona si se ha completado el juego) | ✅ Sí |
| **Notas** | Comentarios personales, impresiones, recordatorios | ❌ No |

**Validaciones automáticas**:
- Si dejas el título vacío, aparece el error: *"El título es obligatorio"*

**Acciones**:
- **Guardar** (✅): Almacena el juego en la base de datos y vuelve a la lista
- **Cancelar** (flecha atrás): Descarta cambios y vuelve sin guardar

![alt text](./fotos/Screenshot_2026-03-09-23-18-37-526_com.example.gestorvideojuegos.jpg)

#### 3.5.2 Ver Detalle de un Videojuego

**En modo vertical (portrait)**:

1. Pulsa sobre cualquier tarjeta de juego en la lista
2. Se abre la pantalla de detalle completa (**GameDetailActivity**)

**Información mostrada**:
- Todos los campos del juego en vista de lectura
- Iconos visuales para cada campo
- Fecha formateada (ej: "12 de mayo de 2023")
- Calificación con estrellas visuales

![alt text](./fotos/Screenshot_2026-03-09-23-18-48-185_com.example.gestorvideojuegos.jpg)

**En modo horizontal (landscape)**:

1. La pantalla se divide en dos paneles:
   - **Panel izquierdo**: Lista de juegos
   - **Panel derecho**: Detalle del juego seleccionado
2. Al pulsar un juego, su detalle aparece inmediatamente en el panel derecho
3. No necesitas cambiar de pantalla (experiencia tipo tablet)

![alt text](./fotos/Screenshot_2026-03-09-23-19-25-701_com.example.gestorvideojuegos.jpg)

#### 3.5.3 Editar un Videojuego Existente

**Desde la pantalla de detalle**:

1. Pulsa el botón de **EDITAR** en la parte de abajo de los detalles
2. Se abre el mismo formulario de añadir, pero con datos pre-rellenados
3. Modifica los campos que desees
4. Pulsa **Guardar** para aplicar cambios

![alt text](./fotos/Screenshot_2026-03-09-23-19-42-972_com.example.gestorvideojuegos.jpg)

#### 3.5.4 Eliminar un Videojuego

**Desde la pantalla de detalle**:

1. Pulsa el botón de **ELIMINAR** (🗑️) en la parte de abajo de los detalles
2. Aparece un diálogo de confirmación: *"¿Eliminar este juego? "Esta acción no se puede deshacer"*
3. Opciones:
   - **Eliminar**: Borra permanentemente el juego
   - **Cancelar**: No hace nada y cierra el diálogo

![alt text](./fotos/Screenshot_2026-03-09-23-19-56-500_com.example.gestorvideojuegos.jpg)

### 3.6 Funciones Avanzadas

#### 3.6.1 Compartir Videojuego

**Desde la pantalla de detalle**:

1. Pulsa el botón de **COMPARTIR** en la parte de abajo de los detalles
2. Se abre el selector de compartir de Android
3. Elige la app (WhatsApp, Telegram, Email, etc.)

**Formato del mensaje compartido**:
```
Estoy jugando a [Título del juego] en [Plataforma]. Le doy un [Puntuación]/10. ¡Os lo recomiendo! #GameHub
```

![alt text](./fotos/Screenshot_2026-03-09-23-20-09-778_android.jpg)

#### 3.6.2 Buscar Juego en Internet

**Desde la pantalla de detalle**:

1. Pulsa el botón de **WEB** en la parte de abajo de los detalles
2. Se abre tu navegador predeterminado con una búsqueda de Google automática
3. Búsqueda: `[Título del juego] [Plataforma] game`

**Utilidad**: Ver reviews, guías, precio actual, DLCs, noticias, etc.

#### 3.6.3 Exportar Datos

1. Abre el menú lateral
2. Selecciona **"Exportar a fichero"**
3. Mensaje de confirmación: *"Se han exportado [num juegos] juegos correctamente"*
4. Ubicación del archivo: 
   ```
   /data/data/com.example.gestorvideojuegos/files/gamehub_export.txt
   ```

**Formato del archivo** (CSV con delimitador `|`):
```
Título|Plataforma|Género|Año|Estado|Calificación|Horas|Precio|Fecha|Notas
Elden Ring|PS5|RPG|2022|Colección|5.0|150|69.99|24/02/2022|GOTY 2022
Hollow Knight|PC|Metroidvania|2017|Backlog|4.5|0|14.99|15/06/2023|Pendiente jugar
```

#### 3.6.4 Estadísticas de la Colección

1. Abre el menú lateral
2. Selecciona **"📊 Estadísticas"**
3. Se muestra un dashboard con tarjetas informativas:

**Datos visualizados**:

| Estadística | Descripción |
|-------------|-------------|
| **Total de Juegos** | Suma de todos los juegos (Colección + Backlog) |
| **En Colección** | Juegos que ya posees |
| **En Backlog** | Juegos pendientes |
| **Completados** | Juegos ya completados |

![alt text](./fotos/Screenshot_2026-03-09-23-20-20-807_com.example.gestorvideojuegos.jpg)

### 3.7 Ajustes

#### 3.7.1 Acceso a Configuración

1. Abre el menú lateral
2. Selecciona **"Ajustes"**
3. Se abre **SettingsActivity**

![alt text](./fotos/Screenshot_2026-03-09-23-20-28-155_com.example.gestorvideojuegos.jpg)

#### 3.7.2 Opciones Disponibles

**1. Mostrar puntuación en la lista**
- **Tipo**: Interruptor
- **Función**: Elegir si se muestra la barra de puntuación en cada tarjeta
- **Por defecto**: Activado

**2. Mostrar desarrollador en la lista**
- **Tipo**: Interruptor
- **Función**: Elegir si se muestra el desarrollador en cada tarjeta
- **Por defecto**: Activado

#### 3.7.3 Guardar Cambios

- Los cambios se guardan automáticamente al salir de la pantalla
- Vuelves a MainActivity con las preferencias aplicadas

### 3.8 Multiidioma

#### 3.8.1 Idiomas Soportados

GameHub está completamente traducida a 3 idiomas:

1. **Español (es)** - Idioma por defecto

2. **English (en)** - Inglés

3. **Euskera (eu)** - Euskara

#### 3.8.2 Cambiar Idioma

1. Abre la barra lateral
2. Pulsa "Idioma" (o "Language" / "Hizkuntza")
3. Selecciona tu idioma preferido
4. La app se actualiza instantáneamente

![alt text](./fotos/Screenshot_2026-03-09-23-20-38-178_com.example.gestorvideojuegos.jpg)

![alt text](./fotos/Screenshot_2026-03-09-23-20-48-892_com.example.gestorvideojuegos.jpg)

![alt text](./fotos/Screenshot_2026-03-09-23-20-54-143_com.example.gestorvideojuegos.jpg)

**Persistencia**: El idioma seleccionado se guarda y se mantiene aunque cierres la app.

### 3.9 Animaciones

GameHub incluye múltiples animaciones para mejorar la experiencia:

**1. Splash Screen** (al iniciar):
- Icono rebota y rota
- Título y subtítulo se deslizan desde abajo

**2. Transiciones entre pantallas**:
- Slide-in desde derecha al abrir detalle
- Slide-out hacia izquierda al volver
- Fade al abrir splash

**3. RecyclerView**:
- Cada tarjeta de juego cae con efecto "fall-down"
- Animación progresiva (primera tarjeta → última)

**4. Botón flotante (+)**:
- Escala desde 0 al aparecer (efecto zoom)
- Retraso de 300ms para suavidad

**5. Fragment transitions**:
- Fade-in al cambiar de sección en NavigationDrawer

**6. Empty states**:
- Fade-in al mostrar mensaje de "sin juegos"

## 4. Dificultades Encontradas

### 4.1 Gestión de Contexto Localizado

**Problema**: Al implementar el sistema multiidioma con 3 idiomas, el cambio de idioma no se aplicaba correctamente en todas las actividades. Algunas pantallas mantenían el idioma anterior tras cambiar en el selector.

**Causa**: El método `LocaleHelper.wrap()` no se estaba invocando en todas las actividades. Android crea contextos independientes para cada Activity, y si no se sobrescribe `attachBaseContext()`, se usa el contexto del sistema (que podría estar en otro idioma).

**Solución implementada**:
```java
@Override
protected void attachBaseContext(Context newBase) {
    super.attachBaseContext(LocaleHelper.wrap(newBase));
}
```
Este código se añadió en **todas** las actividades:
- SplashActivity.java
- MainActivity.java
- GameDetailActivity.java
- AddEditGameActivity.java
- SettingsActivity.java

### 4.2 Animaciones en RecyclerView sin Lag

**Problema**: Al aplicar animaciones a cada elemento del RecyclerView (efecto fall-down), se producía lag visual al hacer scroll rápido. Los elementos ya visibles se volvían a animar repetidamente.

**Causa**: El método `onBindViewHolder()` se llama cada vez que un ViewHolder se recicla, no solo cuando aparece por primera vez. Sin control de posición, la animación se ejecutaba constantemente.

**Solución implementada**:
```java
private int lastPosition = -1;

@Override
public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
    // ... bind data ...
    setAnimation(holder.itemView, position);
}

private void setAnimation(View viewToAnimate, int position) {
    if (position > lastPosition) {
        Animation animation = AnimationUtils.loadAnimation(context, R.anim.item_animation_fall_down);
        viewToAnimate.startAnimation(animation);
        lastPosition = position;
    }
}
```

### 4.3 Sincronización de Fragments en Dual-Panel

**Problema**: Al eliminar un juego desde `GameDetailFragment` en modo landscape, la lista del panel izquierdo no se actualizaba automáticamente, mostrando aún el juego eliminado.

**Causa**: Los fragments no se comunican directamente entre sí. `GameDetailFragment` eliminaba el juego de la BD, pero `CollectionFragment` no recibía notificación del cambio.

**Solución implementada**:
1. Crear interfaz callback:
```java
public interface OnGameDeletedListener {
    void onGameDeleted();
}
```
2. Implementar en `GameDetailFragment`:
```java
private OnGameDeletedListener listener;

public void setOnGameDeletedListener(OnGameDeletedListener listener) {
    this.listener = listener;
}
```
3. Llamar al callback tras eliminar:
```java
db.gameDao().delete(currentGame);
if (listener != null) {
    listener.onGameDeleted();
}
```
4. Implementar en `MainActivity`:
```java
detailFragment.setOnGameDeletedListener(() -> {
    Fragment current = getSupportFragmentManager()
        .findFragmentById(R.id.fragmentContainer);
    if (current != null) {
        getSupportFragmentManager().beginTransaction()
            .detach(current).attach(current).commit();
    }
});
```

**Lección aprendida**: Para comunicación Fragment ↔ Fragment, usar el patrón **Observer** con callbacks a través de la Activity anfitriona. Nunca comunicación directa entre fragments.

---

## 5. Fuentes Utilizadas

1. **Android Developers**  
   URL: https://developer.android.com/docs  
   **Uso**: Documentación de componentes (RecyclerView, Room, Navigation, Fragments), guías de ciclo de vida, Material Design.

2. **Claude Sonnet 4.5**  
   **Proveedor**: Anthropic  
   **Uso**: Asistencia en el desarrollo de código, implementación de patrones de arquitectura, resolución de errores, generación de documentación técnica, sugerencias de mejores prácticas Android, y optimización de código.