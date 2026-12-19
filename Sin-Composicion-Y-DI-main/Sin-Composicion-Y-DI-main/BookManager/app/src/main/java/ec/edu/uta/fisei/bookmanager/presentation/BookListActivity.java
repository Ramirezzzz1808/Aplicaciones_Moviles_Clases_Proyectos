package ec.edu.uta.fisei.bookmanager.presentation;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import ec.edu.uta.fisei.bookmanager.R;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetAllBooksUseCase;
import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;
import ec.edu.uta.fisei.bookmanager.infrastructure.persistence.BookDatabaseHelper;
import ec.edu.uta.fisei.bookmanager.infrastructure.repositories.SQLiteBookRepository;

public class BookListActivity extends AppCompatActivity {
    private ListView listViewBooks;
    private GetAllBooksUseCase getAllBooksUseCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_list);
        applySystemBarInsets();

        listViewBooks = findViewById(R.id.listViewBooks);
        // Sin Composition Root, contenedor de DI ni Hilt.
        BookDatabaseHelper databaseHelper = new BookDatabaseHelper(this);
        BookRepository repository = new SQLiteBookRepository(databaseHelper);
        getAllBooksUseCase = new GetAllBooksUseCase(repository);

        showBooks();
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showBooks() {
        List<Book> books = getAllBooksUseCase.execute();
        ArrayList<String> bookRows = new ArrayList<>();

        for (Book book : books) {
            bookRows.add(formatBook(book));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                bookRows);
        listViewBooks.setAdapter(adapter);
    }

    private String formatBook(Book book) {
        return book.getCode() + " | "
                + book.getAuthor() + " | "
                + book.getDescription() + " | "
                + book.getPrice();
    }
}
