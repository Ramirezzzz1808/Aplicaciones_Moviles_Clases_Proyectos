# Reporte de Refactorización: Migración a Clean Architecture y Buenas Prácticas en Doodlz

Este documento detalla los cambios, mejoras arquitectónicas y optimizaciones de UI/UX aplicadas al proyecto **Doodlz** para migrar desde una estructura monolítica original hacia una arquitectura limpia (**Clean Architecture**) bajo el patrón **MVVM** (Model-View-ViewModel).

---

## 1. Reestructuración de Arquitectura (Clean Architecture)

El código se organizó explícitamente en tres capas fundamentales con responsabilidades claramente delimitadas:

fisei.uta.ec.doodlz5refactorizado/
├── domain/                  # Capa de Dominio (Reglas de Negocio Puras)
│   ├── model/
│   │   └── DrawingOptions.java
│   └── repository/
│       └── DrawingRepository.java (Interfaz)
│
├── data/                    # Capa de Datos (Persistencia, APIs, MediaStore)
│   └── repository/
│       └── ImageRepository.java (Implementación)
│
└── presentation/            # Capa de Presentación (UI / ViewModels / Eventos)
├── view/
│   ├── MainActivity.java
│   └── MainActivityFragment.java
├── customview/
│   └── DoodleView.java
├── dialogs/
│   ├── ColorDialogFragment.java
│   ├── LineWidthDialogFragment.java
│   └── EraseImageDialogFragment.java
└── viewmodel/
└── DoodleViewModel.java


### Principales Beneficios:
* **Independencia de Frameworks**: La capa `domain` contiene las definiciones esenciales del modelo sin acoplamiento a las APIs de Android.
* **Inversión de Control (IoC)**: `DoodleViewModel` interactúa con la abstracción `DrawingRepository` en lugar de una implementación rígida.
* **Separación de Responsabilidades**: Las vistas solo manejan renderizado y recolección de eventos de usuario.

---

## 2. Cambios y Mejoras por Componente

### Capa de Presentación (`presentation`)

#### **`MainActivity.java`**
* **Cambio**: Se simplificó eliminando la lógica de inflado de menús y callbacks redundantes.
* **Propósito**: Actúa únicamente como contenedor de la interfaz de usuario e inicializador de la barra de acciones (`Toolbar`).

#### **`MainActivityFragment.java`**
* **Cambio**: Centralización de la lógica del menú usando `MenuProvider` y reemplazo de estructuras condicionales `if/else` por `switch` para el manejo de IDs del menú.
* **Mejora**: Integración limpia del sensor acelerómetro para detectar sacudidas y abrir el diálogo de borrado.
* **Corrección de Bug**: Se ajustó la instanciación del `ViewModel` compartiendo el contexto necesario para evitar bloqueos y *crashes* durante la ejecución del proceso de impresión (`PrintHelper`).

#### **`DoodleView.java`**
* **Optimización de Rendimiento**: En el método `onDraw`, se reemplazó la iteración sobre `pathMap.keySet()` por `pathMap.values()`, eliminando búsquedas dobles en memoria en cada fotograma.
* **Estabilidad**: Adición de validación de nulos en `onSizeChanged` y `onDraw` para prevenir cierres inesperados al inicializar la pantalla.

#### **`DoodleViewModel.java`**
* **Patrón Reactivo**: Se emplearon `MutableLiveData` e inmutabilidad en la actualización de opciones de dibujo (`DrawingOptions`), garantizando que la UI reaccione de inmediato ante cambios de color o grosor.
* **Manejo de Estado**: Exposición de un LiveData para coordinar el estado de los diálogos visibles en pantalla.

---

### Capa de Datos (`data`)

#### **`ImageRepository.java`**
* **Compatibilidad Android 10+ (Scoped Storage)**: Refactorización en el guardado de imágenes utilizando `ContentResolver` y `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` en versiones recientes de Android, garantizando compatibilidad sin requerir permisos de escritura globales.
* **Soporte de Impresión**: Encapsulamiento del servicio `PrintHelper` para abstracción del envío de mapas de bits a impresoras o PDFs.

---

### Recorte y Limpieza de Recursos (`res/`)

1. **`res/menu/menu.xml`**:
    * Estandarización de los 5 íconos principales (`color`, `line_width`, `delete`, `save`, `print`) forzando la visualización directa mediante `app:showAsAction="always"`.
    * Eliminación de menús desplegables u *overflow menus*.

2. **Eliminación de Archivos Obsoletos**:
    * **`doodle_fragment_menu.xml`**: Eliminado del directorio `layout` por ser un recurso no utilizado.
    * **`strings.xml`**: Se removieron identificadores duplicados o en conflicto (`menuitem_color`, `menuitem_erase`, etc.), manteniendo únicamente las cadenas necesarias para la interfaz.

---

## 3. Estado Final del Proyecto

* **Mantenibilidad**: Código modular y legible.
* **Performance**: Reducción de sobrecarga de renderizado en `DoodleView`.
* **Pruebas**: Facilidad de implementación de pruebas unitarias sobre el ViewModel y Repositorios sin depender de contexto de interfaz de usuario.