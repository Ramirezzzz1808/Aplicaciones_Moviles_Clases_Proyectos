package fisei.uta.ec.app_002;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import fisei.uta.ec.app_002.dal.BookDAL;
import fisei.uta.ec.app_002.entities.Book;

public class FourActivity extends AppCompatActivity {

    private EditText editTextCode, editTextAuthor, editTextDescription, editTextPrice;
    private EditText textViewData;
    private int testCode =1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_four);

        editTextCode = findViewById(R.id.editTextCode);
        editTextAuthor = findViewById(R.id.editTextAuthor);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPrice = findViewById(R.id.editTextPrice);
    }

    private boolean validateInputs() {
        String author = editTextAuthor.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String priceStr = editTextPrice.getText().toString().trim();

        if (author.isEmpty()) {
            editTextAuthor.setError("El autor no puede estar vacío");
            editTextAuthor.requestFocus();
            return false;
        }

        if (author.length() > 50) {
            editTextAuthor.setError("El autor no puede tener más de 50 caracteres");
            editTextAuthor.requestFocus();
            return false;
        }

        if (description.isEmpty()) {
            editTextDescription.setError("La descripción no puede estar vacía");
            editTextDescription.requestFocus();
            return false;
        }

        if (priceStr.isEmpty()) {
            editTextPrice.setError("Ingrese un precio");
            editTextPrice.requestFocus();
            return false;
        }

        try {
            double price = Double.parseDouble(priceStr);
            if (price < 10 || price > 100) {
                editTextPrice.setError("El precio debe estar entre 10 y 100 dólares");
                editTextPrice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            editTextPrice.setError("Ingrese un precio válido");
            editTextPrice.requestFocus();
            return false;
        }

        return true;
    }

    // 1. INSERCIÓN DE DATOS
    public void buttonInsertClic(View view) {
        insertWithClass();
    }

    private void insertWithClass() {
        if (!validateInputs()) {
            return;
        }

        BookDAL dal = new BookDAL(this);
        dal.openWritable();

        String author = editTextAuthor.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        double price = Double.parseDouble(editTextPrice.getText().toString().trim());

        Book book = new Book();
        book.setAuthor(author);
        book.setDescription(description);
        book.setPrice(price);

        long count = dal.insert(book);
        dal.close(); // Siempre cerrar la conexión

        if (count > 0) {
            Toast.makeText(this, "Registro insertado con éxito", Toast.LENGTH_SHORT).show();
            cleanControls();
        } else {
            Toast.makeText(this, "Error: No se pudo insertar en la base de datos", Toast.LENGTH_SHORT).show();
        }
    }

    // 2. BÚSQUEDA DE DATOS
    public void buttonSearchClic(View view) {
        searchWithClass();
    }

    private void searchWithClass() {
        String code = editTextCode.getText().toString().trim();

        if (code.isEmpty()) {
            Toast.makeText(this, "Ingrese un código para buscar", Toast.LENGTH_SHORT).show();
            return;
        }

        BookDAL dal = new BookDAL(this);
        dal.openReadable();

        try {
            Book book = dal.selectByCode(Integer.parseInt(code));
            dal.close();

            if (book != null) {
                editTextAuthor.setText(book.getAuthor());
                editTextDescription.setText(book.getDescription());
                editTextPrice.setText(String.valueOf(book.getPrice()));
            } else {
                Toast.makeText(this, "No existe el registro con el código: " + code, Toast.LENGTH_SHORT).show();
                cleanControls();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "El código debe ser numérico", Toast.LENGTH_SHORT).show();
        }
    }

    // 3. MODIFICACIÓN DE DATOS
    public void buttonModifiedClic(View view) {
        modifiedWithClass();
    }

    private void modifiedWithClass() {
        String code = editTextCode.getText().toString().trim();

        if (code.isEmpty()) {
            Toast.makeText(this, "Ingrese el código del registro a modificar", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validateInputs()) {
            return;
        }

        BookDAL dal = new BookDAL(this);
        dal.openWritable();

        Book book = new Book();
        book.setCode(Integer.parseInt(code));
        book.setAuthor(editTextAuthor.getText().toString().trim());
        book.setDescription(editTextDescription.getText().toString().trim());
        book.setPrice(Double.parseDouble(editTextPrice.getText().toString().trim()));

        int rowsUpdated = dal.update(book);
        dal.close();

        if (rowsUpdated > 0) {
            Toast.makeText(this, "Registro modificado correctamente", Toast.LENGTH_SHORT).show();
            cleanControls();
        } else {
            Toast.makeText(this, "No se pudo modificar (Código no encontrado)", Toast.LENGTH_SHORT).show();
        }
    }

    // 4. ELIMINACIÓN DE DATOS
    public void buttonDeleteClic(View view) {
        String code = editTextCode.getText().toString().trim();

        if (code.isEmpty()) {
            Toast.makeText(this, "Ingrese el código a eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        BookDAL dal = new BookDAL(this);
        dal.openWritable();

        int rowsDeleted = dal.delete(Integer.parseInt(code)); // Usar DAL directamente
        dal.close();

        if (rowsDeleted > 0) {
            Toast.makeText(this, "Registro eliminado correctamente", Toast.LENGTH_SHORT).show();
            cleanControls();
        } else {
            Toast.makeText(this, "No se encontró ningún registro con ese código", Toast.LENGTH_SHORT).show();
        }
    }

    // 5. MOSTRAR TODOS LOS REGISTROS
    public void buttonShowAllClick(View view) {
        // Redirige a ThirdActivity para visualizar el ListView completo
        Intent intent = new Intent(this, ThirdActivity.class);
        //startActivity(intent);
        startActivityForResult(intent, testCode);
    }

    private void cleanControls() {
        editTextCode.setText("");
        editTextAuthor.setText("");
        editTextDescription.setText("");
        editTextPrice.setText("");
    }

    //se ejecuta cuando la venta hija se cierra
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data){
        super.onActivityResult(requestCode, resultCode, data);

        if((requestCode == testCode) && (resultCode == RESULT_OK)){
            textViewData.setText("Selecciono el libro con el codigo: " + data.getDataString());
        }
    }

}