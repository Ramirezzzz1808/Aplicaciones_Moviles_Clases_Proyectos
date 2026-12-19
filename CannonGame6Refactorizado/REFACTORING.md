# Reporte de Refactorización: Migración a Clean Architecture en CannonGame6

Este documento detalla la reestructuración de arquitectura, correcciones visuales/runtime y optimizaciones de UI/UX aplicadas al proyecto **CannonGame6Refactorizado** para migrar desde una estructura monolítica original hacia una arquitectura limpia (**Clean Architecture**) combinada con el patrón **MVVM** (Model-View-ViewModel).

---

## 1. Reestructuración de Arquitectura (Clean Architecture)

El código fuente en Java/Kotlin fue reorganizado en tres capas fundamentales con la inversión de dependencias como principio rector:

```text
fisei.uta.ec.cannongame6refactorizado/
├── domain/                      # Capa de Dominio (Lógica Pura del Juego)
│   ├── model/                   # Entidades (Cannon, Cannonball, Blocker, Target, GameElement)
│   └── repository/              # Interfaz de repositorios (GameAudioRepository)
│
├── data/                        # Capa de Datos (Implementaciones de Framework)
│   └── repository/              # Implementación del audio con SoundPool (GameAudioRepositoryImpl)
│
└── presentation/                # Capa de Presentación (UI / ViewModels / Canvas)
    ├── customview/              # Lienzo e hilo secundario (CannonView)
    ├── dialogs/                 # Cuadros de diálogo (GameOverDialogFragment)
    ├── view/                    # Controladores de UI (MainActivity, MainActivityFragment)
    └── viewmodel/               # Gestión de estado reactivo (CannonGameViewModel)

```
## 2. Principales Cambios por Capa y Componente

### A. Capa de Dominio (`domain`)
* **Aislamiento del Framework de Android:** Se extrajo la lógica matemática, física y posicional de los modelos (`Cannon`, `Cannonball`, `Blocker`, `Target`, `GameElement`) eliminando cualquier dependencia directa de bibliotecas gráficas o de UI (`View`, `Canvas`, `Context`).
* **Desacoplamiento de Audio (Inversión de Dependencias - DIP):** Se definió la interfaz abstracta `GameAudioRepository` para la gestión de efectos de sonido. Esto garantiza que la lógica del juego no dependa de cómo Android reproduce los archivos de audio.

### B. Capa de Datos (`data`)
* **Implementación del Repositorio de Audio (`GameAudioRepositoryImpl`):** Se implementó la interfaz `GameAudioRepository` utilizando `SoundPool` de Android. Esta clase encapsula la carga y reproducción de los efectos de sonido (`blocker_hit.wav`, `cannon_fire.wav`, `target_hit.wav`).

### C. Capa de Presentación (`presentation`)
* **Gestión de Estado Centralizada (`CannonGameViewModel`):**
  * Toda la lógica de cálculo de puntuación, penalizaciones por fallo, recompensas por acierto, temporizador del juego y cálculo de colisiones se trasladó al ViewModel.
  * Se utilizaron instancias de **`LiveData`** (`gameEndedEvent`, `gameResultMsgId`) para notificar cambios de estado a la vista de manera reactiva y segura frente a cambios de configuración.
* **Separación de Responsabilidades en `CannonView`:**
  * Su responsabilidad quedó limitada a la renderización gráfica en el canvas a través de un hilo secundario (`CannonThread`) y a la captura de gestos táctiles (`onTouchEvent`).
* **Modularización de Diálogos (`GameOverDialogFragment`):**
  * Reestructurado para extender de `DialogFragment` utilizando `AlertDialog.Builder`, respetando las guías modernas de Android para componentes modulares de UI.

---

## 3. Correcciones de BUGS y Ajustes de UX/UI

* **Solución a la Deformación del Cañón al Iniciar:**
  * **Problema:** Al arrancar el juego, el cañón aparecía deformado o con una longitud incorrecta, y solo adoptaba su proporción real tras tocar la pantalla.
  * **Causa:** `newGame()` se llamaba de manera prematura cuando las dimensiones de la pantalla (`screenWidth` y `screenHeight`) valían $0 \times 0$.
  * **Solución:** Se delegó la creación e inicialización del juego al método `onSizeChanged(...)` de `CannonView`, garantizando que `newGame()` trabaje sobre dimensiones físicas reales en píxeles.
* **Bloqueo de Orientación en Modo Horizontal:**
  * Se configuró `android:screenOrientation="sensorLandscape"` en la `MainActivity` dentro del `AndroidManifest.xml` para bloquear la rotación vertical (portrait) y mantener la experiencia de juego en horizontal.
* **Inmersión a Pantalla Completa (Sin Barra de Título):**
  * Se configuraron los temas base en `themes.xml` e `themes.xml (night)` heredando de `Theme.AppCompat.Light.NoActionBar`.
  * Se ocultaron las barras del sistema mediante `WindowInsetsControllerCompat` en `MainActivityFragment`.

---

## 4. Estructura de Recursos (`res/`)

Se conservó la estructura estándar obligatoria de Android para los recursos del proyecto:

* `res/layout/`: Contenedores XML para la Activity y el Fragment (`activity_main.xml` y `fragment_main.xml`).
* `res/raw/`: Archivos de sonido de efectos (`blocker_hit.wav`, `cannon_fire.wav`, `target_hit.wav`).
* `res/values/`:
  * `colors.xml`: Paleta completa de colores requerida por los temas y elementos visuales.
  * `strings.xml`: Textos y formatos dinamizados (`time_remaining_format`, `results_format`).
  * `themes/`: Estilos de la aplicación configurados en modo `NoActionBar`.