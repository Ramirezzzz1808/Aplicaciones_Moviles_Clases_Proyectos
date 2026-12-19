# BookManager — versión sin Composition Root ni contenedor DI

Esta variante parte de `BookManager_CleanArchitecture_Refactored` y conserva Domain, Application, Infrastructure y Presentation.

Cambios didácticos:
- Se eliminó el paquete `composition` y `BooksApp`.
- Se eliminó `android:name=.composition.BooksApp` del Manifest.
- No usa Hilt ni ningún contenedor de inyección de dependencias.
- `BookManagementActivity` y `BookListActivity` construyen localmente `BookDatabaseHelper`, `SQLiteBookRepository` y sus casos de uso.

Importante: los casos de uso siguen recibiendo `BookRepository` por constructor. 
Esto mantiene Application desacoplada de `SQLiteBookRepository` y respeta la Dependency Rule. 
Técnicamente hay inyección por constructor, pero no hay Composition Root ni contenedor/framework de DI. 
El objetivo de esta versión es hacer visible el problema de construir dependencias dentro de Presentation
antes de introducir composición manual y luego Hilt.
