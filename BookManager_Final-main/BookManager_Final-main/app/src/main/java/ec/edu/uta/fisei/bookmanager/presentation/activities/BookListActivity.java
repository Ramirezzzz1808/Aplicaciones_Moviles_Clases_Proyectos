package ec.edu.uta.fisei.bookmanager.presentation.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import ec.edu.uta.fisei.bookmanager.R;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetAllBooksUseCase;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;
import ec.edu.uta.fisei.bookmanager.presentation.adapters.BookAdapter;

@AndroidEntryPoint
public class BookListActivity extends AppCompatActivity {
    public static final String EXTRA_BOOK_CODE = "ec.edu.uta.fisei.bookmanager.BOOK_CODE";

    @Inject GetAllBooksUseCase getAllBooksUseCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_list);
        applySystemBarInsets();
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
        ListView listViewBooks = findViewById(R.id.listViewBooks);
        listViewBooks.setAdapter(new BookAdapter(this, books));
        listViewBooks.setOnItemClickListener((parent, view, position, id) -> {
            Book selectedBook = (Book) parent.getItemAtPosition(position);
            Intent result = new Intent();
            result.putExtra(EXTRA_BOOK_CODE, selectedBook.getCode());
            setResult(RESULT_OK, result);
            finish();
        });
    }
}
