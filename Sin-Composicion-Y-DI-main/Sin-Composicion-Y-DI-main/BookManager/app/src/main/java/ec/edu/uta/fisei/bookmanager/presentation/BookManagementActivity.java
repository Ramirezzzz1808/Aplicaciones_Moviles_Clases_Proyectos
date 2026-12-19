package ec.edu.uta.fisei.bookmanager.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ec.edu.uta.fisei.bookmanager.R;
import ec.edu.uta.fisei.bookmanager.application.usecases.CreateBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.DeleteBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetBookByCodeUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.UpdateBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;
import ec.edu.uta.fisei.bookmanager.infrastructure.persistence.BookDatabaseHelper;
import ec.edu.uta.fisei.bookmanager.infrastructure.repositories.SQLiteBookRepository;

public class BookManagementActivity extends AppCompatActivity {
    private TextView textViewSessionInfo;
    private EditText editTextCode;
    private EditText editTextAuthor;
    private EditText editTextDescription;
    private EditText editTextPrice;

    private CreateBookUseCase createBookUseCase;
    private GetBookByCodeUseCase getBookByCodeUseCase;
    private UpdateBookUseCase updateBookUseCase;
    private DeleteBookUseCase deleteBookUseCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_management);
        applySystemBarInsets();
        bindViews();
        configureUseCases();
        configureActions();
        showSessionInfo();
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void bindViews() {
        textViewSessionInfo = findViewById(R.id.textViewSessionInfo);
        editTextCode = findViewById(R.id.editTextCode);
        editTextAuthor = findViewById(R.id.editTextAuthor);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPrice = findViewById(R.id.editTextPrice);
    }

    private void configureUseCases() {
        // Construcción local e intencional para esta versión didáctica:
        // no existe Composition Root, contenedor de DI ni Hilt.
        BookDatabaseHelper databaseHelper = new BookDatabaseHelper(this);
        BookRepository repository = new SQLiteBookRepository(databaseHelper);

        createBookUseCase = new CreateBookUseCase(repository);
        getBookByCodeUseCase = new GetBookByCodeUseCase(repository);
        updateBookUseCase = new UpdateBookUseCase(repository);
        deleteBookUseCase = new DeleteBookUseCase(repository);
    }

    private void configureActions() {
        Button buttonCreate = findViewById(R.id.buttonCreate);
        Button buttonSearch = findViewById(R.id.buttonSearch);
        Button buttonUpdate = findViewById(R.id.buttonUpdate);
        Button buttonDelete = findViewById(R.id.buttonDelete);
        Button buttonShowAll = findViewById(R.id.buttonShowAll);

        buttonCreate.setOnClickListener(view -> createBook());
        buttonSearch.setOnClickListener(view -> searchBook());
        buttonUpdate.setOnClickListener(view -> updateBook());
        buttonDelete.setOnClickListener(view -> deleteBook());
        buttonShowAll.setOnClickListener(view -> showAllBooks());
    }

    private void showSessionInfo() {
        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        if (username == null || username.isEmpty()) {
            textViewSessionInfo.setText("");
            return;
        }
        textViewSessionInfo.setText(getString(R.string.session_user, username));
    }

    private void createBook() {
        Double price = readPrice();
        if (price == null) {
            return;
        }

        Book book = new Book(
                editTextAuthor.getText().toString().trim(),
                editTextDescription.getText().toString().trim(),
                price);

        long id = createBookUseCase.execute(book);
        showOperationResult(id > 0, R.string.book_created, R.string.book_create_error);

        if (id > 0) {
            clearBookForm();
        }
    }

    private void searchBook() {
        Integer code = readCode();
        if (code == null) {
            return;
        }

        Book book = getBookByCodeUseCase.execute(code);
        if (book == null) {
            Toast.makeText(this, R.string.book_not_found, Toast.LENGTH_SHORT).show();
            clearBookForm();
            return;
        }

        showBook(book);
    }

    private void updateBook() {
        Integer code = readCode();
        Double price = readPrice();
        if (code == null || price == null) {
            return;
        }

        Book book = new Book(
                code,
                editTextAuthor.getText().toString().trim(),
                editTextDescription.getText().toString().trim(),
                price);

        int affectedRows = updateBookUseCase.execute(book);
        showOperationResult(affectedRows > 0, R.string.book_updated, R.string.book_update_error);

        if (affectedRows > 0) {
            clearBookForm();
        }
    }

    private void deleteBook() {
        Integer code = readCode();
        if (code == null) {
            return;
        }

        int affectedRows = deleteBookUseCase.execute(code);
        showOperationResult(affectedRows > 0, R.string.book_deleted, R.string.book_delete_error);

        if (affectedRows > 0) {
            clearBookForm();
        }
    }

    private void showAllBooks() {
        startActivity(new Intent(this, BookListActivity.class));
    }

    private void showBook(Book book) {
        editTextCode.setText(String.valueOf(book.getCode()));
        editTextAuthor.setText(book.getAuthor());
        editTextDescription.setText(book.getDescription());
        editTextPrice.setText(String.valueOf(book.getPrice()));
    }

    private Integer readCode() {
        String value = editTextCode.getText().toString().trim();
        if (value.isEmpty()) {
            Toast.makeText(this, R.string.code_required, Toast.LENGTH_SHORT).show();
            return null;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            Toast.makeText(this, R.string.invalid_code, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private Double readPrice() {
        String value = editTextPrice.getText().toString().trim();
        if (value.isEmpty()) {
            Toast.makeText(this, R.string.price_required, Toast.LENGTH_SHORT).show();
            return null;
        }

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            Toast.makeText(this, R.string.invalid_price, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void showOperationResult(boolean success, int successMessage, int errorMessage) {
        Toast.makeText(this, success ? successMessage : errorMessage, Toast.LENGTH_SHORT).show();
    }

    private void clearBookForm() {
        editTextCode.setText("");
        editTextAuthor.setText("");
        editTextDescription.setText("");
        editTextPrice.setText("");
    }
}
