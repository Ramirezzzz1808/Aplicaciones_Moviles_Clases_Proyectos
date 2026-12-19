# BookManager — Clean Code / SOLID refactoring

This version keeps the Clean Architecture migration and improves naming and responsibility clarity for the domain: administration of books.

## Main changes
- Project name: `BookManager`.
- Java package: `ec.edu.uta.fisei.bookmanager`.
- `BooksApplication` -> `BooksApp` to avoid confusion with the Application layer.
- `MainActivity` -> `LoginActivity`.
- `SecondActivity` -> `BookManagementActivity`.
- `ThirdActivity` -> `BookListActivity`.
- `IBookRepository` -> `BookRepository` (Java interface naming convention).
- Infrastructure implementation -> `SQLiteBookRepository`.
- Removed XML `android:onClick` handlers; listeners are configured explicitly in Java.
- Removed dead browser action.
- Password is no longer sent to or displayed by another Activity.
- UI messages were moved to string resources.
- `Book` is immutable because the current use cases construct complete entities and do not require setters.

## Architecture
Presentation -> Application Use Cases -> BookRepository abstraction <- SQLiteBookRepository -> SQLite

`BooksApp` is the manual composition root where concrete dependencies are created and connected.

## Deliberately not added
- Hilt/Dagger: unnecessary for this small teaching project.
- CQRS/Mediator/Unit of Work: unnecessary for this CRUD.
- New domain validation rules: no business rules were invented during refactoring.
