package ec.edu.uta.fisei.bookmanager.presentation.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import ec.edu.uta.fisei.bookmanager.R;
import ec.edu.uta.fisei.bookmanager.application.usecases.CreateBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.DeleteBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetBookByCodeUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.UpdateBookUseCase;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

@AndroidEntryPoint
public class BookManagementActivity extends AppCompatActivity {
    @Inject CreateBookUseCase createBookUseCase;
    @Inject GetBookByCodeUseCase getBookByCodeUseCase;
    @Inject UpdateBookUseCase updateBookUseCase;
    @Inject DeleteBookUseCase deleteBookUseCase;

    private TextView textViewSessionInfo;
    private EditText editTextCode;
    private EditText editTextAuthor;
    private EditText editTextDescription;
    private EditText editTextPrice;

    private final ActivityResultLauncher<Intent> bookListLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    int bookCode = result.getData().getIntExtra(BookListActivity.EXTRA_BOOK_CODE, -1);
                    if (bookCode > 0) {
                        editTextCode.setText(String.valueOf(bookCode));
                        searchBook();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_management);
        applySystemBarInsets();
        bindViews();
        configureActions();
        showSessionUser();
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

    private void showSessionUser() {
        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        if (username == null || username.trim().isEmpty()) {
            textViewSessionInfo.setText(R.string.session_user_unknown);
            return;
        }
        textViewSessionInfo.setText(getString(R.string.session_user, username));
    }

    private void createBook() {
        Book book = readBookForCreation();
        if (book == null) {
            return;
        }

        long id = createBookUseCase.execute(book);
        showOperationResult(id > 0, R.string.message_book_created, R.string.message_book_not_created);
        if (id > 0) {
            clearBookForm();
        }
    }

    private void searchBook() {
        Integer code = readRequiredCode();
        if (code == null) {
            return;
        }

        Book book = getBookByCodeUseCase.execute(code);
        if (book == null) {
            Toast.makeText(this, R.string.message_book_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        showBook(book);
    }

    private void updateBook() {
        Book book = readBookForUpdate();
        if (book == null) {
            return;
        }

        int affectedRows = updateBookUseCase.execute(book);
        showOperationResult(affectedRows > 0, R.string.message_book_updated, R.string.message_book_not_updated);
        if (affectedRows > 0) {
            clearBookForm();
        }
    }

    private void deleteBook() {
        Integer code = readRequiredCode();
        if (code == null) {
            return;
        }

        int affectedRows = deleteBookUseCase.execute(code);
        showOperationResult(affectedRows > 0, R.string.message_book_deleted, R.string.message_book_not_deleted);
        if (affectedRows > 0) {
            clearBookForm();
        }
    }

    private void showAllBooks() {
        bookListLauncher.launch(new Intent(this, BookListActivity.class));
    }

    private Book readBookForCreation() {
        String author = editTextAuthor.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        Double price = readRequiredPrice();

        if (author.isEmpty()) {
            editTextAuthor.setError(getString(R.string.validation_author_required));
            return null;
        }
        if (description.isEmpty()) {
            editTextDescription.setError(getString(R.string.validation_description_required));
            return null;
        }
        if (price == null) {
            return null;
        }

        return new Book(author, description, price);
    }

    private Book readBookForUpdate() {
        Integer code = readRequiredCode();
        if (code == null) {
            return null;
        }

        Book bookWithoutCode = readBookForCreation();
        if (bookWithoutCode == null) {
            return null;
        }

        return new Book(
                code,
                bookWithoutCode.getAuthor(),
                bookWithoutCode.getDescription(),
                bookWithoutCode.getPrice());
    }

    private Integer readRequiredCode() {
        String value = editTextCode.getText().toString().trim();
        if (value.isEmpty()) {
            editTextCode.setError(getString(R.string.validation_code_required));
            return null;
        }

        try {
            int code = Integer.parseInt(value);
            if (code <= 0) {
                editTextCode.setError(getString(R.string.validation_code_positive));
                return null;
            }
            return code;
        } catch (NumberFormatException exception) {
            editTextCode.setError(getString(R.string.validation_code_invalid));
            return null;
        }
    }

    private Double readRequiredPrice() {
        String value = editTextPrice.getText().toString().trim();
        if (value.isEmpty()) {
            editTextPrice.setError(getString(R.string.validation_price_required));
            return null;
        }

        try {
            double price = Double.parseDouble(value);
            return price;
        } catch (NumberFormatException exception) {
            editTextPrice.setError(getString(R.string.validation_price_invalid));
            return null;
        }
    }

    private void showBook(Book book) {
        editTextCode.setText(String.valueOf(book.getCode()));
        editTextAuthor.setText(book.getAuthor());
        editTextDescription.setText(book.getDescription());
        editTextPrice.setText(String.valueOf(book.getPrice()));
    }

    private void clearBookForm() {
        editTextCode.setText("");
        editTextAuthor.setText("");
        editTextDescription.setText("");
        editTextPrice.setText("");
        editTextCode.requestFocus();
    }

    private void showOperationResult(boolean success, int successMessage, int errorMessage) {
        Toast.makeText(this, success ? successMessage : errorMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_book_management, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menuCreateBook) {
            createBook();
            return true;
        }
        if (itemId == R.id.menuSearchBook) {
            searchBook();
            return true;
        }
        if (itemId == R.id.menuUpdateBook) {
            updateBook();
            return true;
        }
        if (itemId == R.id.menuDeleteBook) {
            deleteBook();
            return true;
        }
        if (itemId == R.id.menuShowAllBooks) {
            showAllBooks();
            return true;
        }
        if (itemId == R.id.menuAbout) {
            Toast.makeText(this, R.string.message_about, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
