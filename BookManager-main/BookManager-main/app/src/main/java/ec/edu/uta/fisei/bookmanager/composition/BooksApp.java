package ec.edu.uta.fisei.bookmanager.composition;

import android.app.Application;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.application.usecases.CreateBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.DeleteBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetAllBooksUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetBookByCodeUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.UpdateBookUseCase;
import ec.edu.uta.fisei.bookmanager.infrastructure.persistence.BookDatabaseHelper;
import ec.edu.uta.fisei.bookmanager.infrastructure.repositories.SQLiteBookRepository;

/**
 * Composition root. Creates and connects the concrete dependencies used by the app.
 */
public class BooksApp extends Application {
    private BookRepository bookRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        BookDatabaseHelper databaseHelper = new BookDatabaseHelper(this);
        bookRepository = new SQLiteBookRepository(databaseHelper);
    }

    public CreateBookUseCase createBookUseCase() {
        return new CreateBookUseCase(bookRepository);
    }

    public GetBookByCodeUseCase getBookByCodeUseCase() {
        return new GetBookByCodeUseCase(bookRepository);
    }

    public GetAllBooksUseCase getAllBooksUseCase() {
        return new GetAllBooksUseCase(bookRepository);
    }

    public UpdateBookUseCase updateBookUseCase() {
        return new UpdateBookUseCase(bookRepository);
    }

    public DeleteBookUseCase deleteBookUseCase() {
        return new DeleteBookUseCase(bookRepository);
    }
}
