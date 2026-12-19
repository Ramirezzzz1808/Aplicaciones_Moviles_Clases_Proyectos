package fisei.uta.edu.ec.android_app_003;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import fisei.uta.edu.ec.android_app_003.dal.BookDAL;
import fisei.uta.edu.ec.android_app_003.entities.Book;

public class SecondActivity extends AppCompatActivity {
    private TextView textViewData;
    private EditText editTextCode;
    private EditText editTextAuthor;
    private EditText editTextDescription;
    private EditText editTextPrice;

    // Registrador del resultado de la actividad hija (ThirdActivity)
    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult o) {
                    if (o.getResultCode() == Activity.RESULT_OK && o.getData() != null) {
                        Intent intent = o.getData();
                        String codeStr = intent.getDataString();

                        if (codeStr != null && !codeStr.isEmpty()) {
                            // Evaluación de selección "TODOS" o libro individual
                            if (codeStr.equals("ALL")) {
                                textViewData.setText("Usted seleccionó todos los libros");
                                cleanControls();
                            } else {
                                try {
                                    int code = Integer.parseInt(codeStr);
                                    textViewData.setText("Usted seleccionó el libro con el código " + code);

                                    BookDAL dal = new BookDAL(SecondActivity.this);
                                    Book book = dal.selectByCode(code);

                                    if (book != null) {
                                        editTextCode.setText(String.valueOf(book.getCode()));
                                        editTextAuthor.setText(book.getAuthor());
                                        editTextDescription.setText(book.getDescription());
                                        editTextPrice.setText(String.valueOf(book.getPrice()));
                                    } else {
                                        Toast.makeText(SecondActivity.this, "No se encontraron los datos del libro", Toast.LENGTH_SHORT).show();
                                    }
                                } catch (NumberFormatException e) {
                                    Toast.makeText(SecondActivity.this, "Código recibido inválido", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_second);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textViewData = findViewById(R.id.textViewData);
        editTextCode = findViewById(R.id.editTextCode);
        editTextAuthor = findViewById(R.id.editTextAuthor);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPrice = findViewById(R.id.editTextPrice);

        this.registerForContextMenu(editTextPrice);

        Bundle parameters = this.getIntent().getExtras();
        if (parameters != null) {
            String user = parameters.getString("userParameter", "");
            String password = parameters.getString("passwordParameter", "");
            textViewData.setText("Usuario: " + user + "   Password: " + password);
        }
    }

    public void buttonBrowserClic(View view) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.google.com"));
        startActivity(intent);
    }

    public void buttonInsertClic(View view) {
        String author = editTextAuthor.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String priceStr = editTextPrice.getText().toString().trim();

        if (author.isEmpty() || description.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            BookDAL dal = new BookDAL(this);

            Book book = new Book();
            book.setAuthor(author);
            book.setDescription(description);
            book.setPrice(price);

            long count = dal.insert(book);

            if (count > 0) {
                Toast.makeText(this, "Registro insertado correctamente", Toast.LENGTH_SHORT).show();
                cleanControls();
            } else {
                Toast.makeText(this, "No se pudo insertar el registro", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "El precio debe ser numérico", Toast.LENGTH_SHORT).show();
        }
    }

    private void cleanControls() {
        editTextCode.setText("");
        editTextAuthor.setText("");
        editTextDescription.setText("");
        editTextPrice.setText("");
    }

    public void buttonSearchClic(View view) {
        String code = editTextCode.getText().toString().trim();

        if (code.isEmpty()) {
            Toast.makeText(this, "Ingrese un código para buscar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            BookDAL dal = new BookDAL(this);
            Book book = dal.selectByCode(Integer.parseInt(code));

            if (book != null) {
                editTextCode.setText(String.valueOf(book.getCode()));
                editTextAuthor.setText(book.getAuthor());
                editTextDescription.setText(book.getDescription());
                editTextPrice.setText(String.valueOf(book.getPrice()));
            } else {
                Toast.makeText(this, "No existe el registro con ese código", Toast.LENGTH_SHORT).show();
                cleanControls();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "El código debe ser numérico", Toast.LENGTH_SHORT).show();
        }
    }

    public void buttonModifiedClic(View view) {
        String codeStr = editTextCode.getText().toString().trim();
        String author = editTextAuthor.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String priceStr = editTextPrice.getText().toString().trim();

        if (codeStr.isEmpty() || author.isEmpty() || description.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos incluyendo el código", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            BookDAL dal = new BookDAL(this);
            Book book = new Book();
            book.setCode(Integer.parseInt(codeStr));
            book.setAuthor(author);
            book.setDescription(description);
            book.setPrice(Double.parseDouble(priceStr));

            int count = dal.update(book);

            if (count > 0) {
                Toast.makeText(this, "Registro actualizado correctamente", Toast.LENGTH_SHORT).show();
                cleanControls();
            } else {
                Toast.makeText(this, "No se pudo actualizar el registro", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valores numéricos inválidos", Toast.LENGTH_SHORT).show();
        }
    }

    public void buttonDeleteClic(View view) {
        String codeStr = editTextCode.getText().toString().trim();

        if (codeStr.isEmpty()) {
            Toast.makeText(this, "Ingrese el código del libro a eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            BookDAL dal = new BookDAL(this);
            int count = dal.delete(Integer.parseInt(codeStr));

            if (count > 0) {
                Toast.makeText(this, "Registro eliminado correctamente", Toast.LENGTH_SHORT).show();
                cleanControls();
            } else {
                Toast.makeText(this, "No se pudo eliminar el registro", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "El código debe ser numérico", Toast.LENGTH_SHORT).show();
        }
    }

    public void butttonShowAllClic(View view) {
        Intent intent = new Intent(this, ThirdActivity.class);
        activityResultLauncher.launch(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        //return super.onCreateOptionsMenu(menu);
        this.getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemSelected = item.getItemId();

        if (itemSelected == R.id.menuAbout) {
            Toast.makeText(this, "Presiono: Acerca de...", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (itemSelected == R.id.menuSubmenuInsert) {
            Toast.makeText(this, "Presiono: Insertar", Toast.LENGTH_SHORT).show();
            buttonInsertClic(null);
            return true;
        }
        if (itemSelected == R.id.menuSubmenuSearch) {
            Toast.makeText(this, "Presiono: Buscar", Toast.LENGTH_SHORT).show();
            buttonSearchClic(null);
            return true;
        }
        if (itemSelected == R.id.menuSubmenuModified) {
            Toast.makeText(this, "Presiono: Modificar", Toast.LENGTH_SHORT).show();
            buttonModifiedClic(null);
            return true;
        }
        if (itemSelected == R.id.menuSubmenuDelete) {
            Toast.makeText(this, "Presiono: Borrar", Toast.LENGTH_SHORT).show();
            buttonDeleteClic(null);
            return true;
        }
        if (itemSelected == R.id.menuSubmenuShowAll) {
            Toast.makeText(this, "Presiono: Mostrar Todos", Toast.LENGTH_SHORT).show();
            butttonShowAllClic(null);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {

        if (v.getId() == R.id.editTextPrice) {
            //menu.setHeaderTitle();
        getMenuInflater().inflate(R.menu.menu_context, menu);
        }
        super.onCreateContextMenu(menu, v, menuInfo);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        return super.onContextItemSelected(item);
    }
}