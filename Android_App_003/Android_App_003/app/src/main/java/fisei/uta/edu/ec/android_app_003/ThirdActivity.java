package fisei.uta.edu.ec.android_app_003;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

import fisei.uta.edu.ec.android_app_003.dal.BookDAL;
import fisei.uta.edu.ec.android_app_003.entities.Book;

public class ThirdActivity extends AppCompatActivity {

    private ListView listViewData;
    private Button buttonSelectAll;
    private ArrayList<Book> bookArrayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_third);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listViewData = findViewById(R.id.listViewData);
        buttonSelectAll = findViewById(R.id.buttonSelectAll);

        // Cargar los libros desde la base de datos usando la capa DAL
        BookDAL dal = new BookDAL(this);
        bookArrayList = dal.selectAll();

        // Asignar el adaptador personalizado
        BookAdapter bookAdapter = new BookAdapter(this, 0, bookArrayList);
        listViewData.setAdapter(bookAdapter);

        // Evento cuando se selecciona UN SOLO libro de la lista
        listViewData.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Book book = (Book) listViewData.getAdapter().getItem(position);

                if (book != null) {
                    String code = String.valueOf(book.getCode());

                    Intent intent = new Intent();
                    // Adjuntar el código del libro al Intent
                    intent.setData(Uri.parse(code));

                    // Establecer el resultado OK y regresar a la actividad previa
                    setResult(Activity.RESULT_OK, intent);
                    finish();
                }
            }
        });

        // Evento cuando se presiona el botón "Seleccionar Todos"
        buttonSelectAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                // Enviar la palabra clave "ALL" en el Intent
                intent.setData(Uri.parse("ALL"));

                setResult(Activity.RESULT_OK, intent);
                finish();
            }
        });
    }
}