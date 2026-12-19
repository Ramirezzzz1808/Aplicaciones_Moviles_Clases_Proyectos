# BookManager — Refactorización final

## Objetivo
Transformar la versión mejorada de `Android_App_003` en un proyecto de administración de libros con Clean Architecture, SOLID, Clean Code e inyección de dependencias con Hilt.

## Arquitectura

- `domain`: entidad `Book`, sin dependencias de Android.
- `application`: contrato `BookRepository` y casos de uso CRUD, sin Hilt ni Android.
- `infrastructure`: SQLite y la implementación `SQLiteBookRepository`.
- `presentation`: Activities y Adapter.
- `composition`: `BookManagerApp` y módulos Hilt que ensamblan las dependencias.

## Cambios principales

- `MainActivity` → `LoginActivity`.
- `SecondActivity` → `BookManagementActivity`.
- `ThirdActivity` → `BookListActivity`.
- `BookDAL` → contrato `BookRepository` + implementación `SQLiteBookRepository`.
- `MainHelper` → `BookDatabaseHelper`.
- Se eliminó SQL directo de las Activities.
- Se eliminó `android:onClick` y se usan listeners explícitos.
- La contraseña ya no se envía ni se muestra en otra Activity.
- Se eliminaron código muerto, imports no usados, acceso al navegador y menú contextual sin función de negocio.
- Consultas SQLite usan parámetros en `WHERE`.
- Se corrigió el recorrido de todos los libros para no omitir el primer registro.
- El Adapter usa ViewHolder.
- Se añadieron validaciones de entrada para evitar errores de conversión.
- Se añadieron pruebas unitarias básicas de los casos de uso usando un repositorio falso.

## Hilt

Hilt se limita a la parte externa. `domain` y `application` siguen siendo Java puro. `UseCaseModule` crea los casos de uso; `RepositoryModule` enlaza `BookRepository` con `SQLiteBookRepository`; `DatabaseModule` proporciona `BookDatabaseHelper`.

## Observación sobre autenticación

El login sigue siendo demostrativo (`user` / `user`) porque la aplicación original no contiene un sistema real de autenticación. La contraseña no se persiste ni se propaga entre Activities. Para producción debería reemplazarse por autenticación real.
