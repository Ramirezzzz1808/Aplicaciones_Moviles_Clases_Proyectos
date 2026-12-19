package ec.edu.uta.fisei.bookmanager.presentation;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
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
import ec.edu.uta.fisei.bookmanager.composition.BooksApp;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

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
        BooksApp app = (BooksApp) getApplication();
        getAllBooksUseCase = app.getAllBooksUseCase();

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

        // Evento al presionar un libro de la lista
        listViewBooks.setOnItemClickListener((parent, view, position, id) -> {
            if (position < books.size()) {
                Book selectedBook = books.get(position);
                String code = String.valueOf(selectedBook.getCode());

                Intent intent = new Intent();
                intent.setData(Uri.parse(code)); // Pasa el código en la URI del Intent

                setResult(Activity.RESULT_OK, intent);
                finish(); // Cierra esta pantalla y regresa a la anterior
            }
        });
    }

    private String formatBook(Book book) {
        return book.getCode() + " | "
                + book.getAuthor() + " | "
                + book.getDescription() + " | "
                + book.getPrice();
    }
}