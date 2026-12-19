package fisei.uta.ec.app_002;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

import fisei.uta.ec.app_002.common.MainHelper;
import fisei.uta.ec.app_002.dal.BookDAL;
import fisei.uta.ec.app_002.entities.Book;

public class ThirdActivity extends AppCompatActivity {
    private ListView listViewData;
    ArrayList<String> list; //mostrar el nombre del autor

    ArrayAdapter adapter; //auxiliar para mantener los datos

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
        listViewData.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Book book = new Book();
                book = (Book)listViewData.getAdapter().getItem(position);

                String code = String.valueOf(book.getCode());
                //Toast.makeText(getApplicationContext(), code, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent();
                // adjuntar el dato al intent
                intent.setData(Uri.parse(code));

                //regresar el dato
                setResult(Activity.RESULT_OK, intent);
                finish();
            }
        });
        //recuperar los datos
        //list = fillListView(); //retornar un ArrayList

        //adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, list);
        BookDAL dal = new BookDAL(this);
        bookArrayList = dal.selectAll();

        //crear el Adapter personalizado
        BookAdapter bookAdapter = new BookAdapter(this, 0, bookArrayList);

        //listViewData.setAdapter(adapter);
        listViewData.setAdapter(bookAdapter);
    }

    private ArrayList<String> fillListView(){
        MainHelper helper = new MainHelper(this, "DB_BOOKS", null, 1);
        SQLiteDatabase sqLiteDatabase = helper.getReadableDatabase();

        ArrayList<String> arrayList = new ArrayList<String>();

        String select = "SELECT Code, Author, Description, Price " +
                    "FROM Books";

        Cursor cursor = sqLiteDatabase.rawQuery(select, null);

        if(cursor.moveToFirst()){
            while (cursor.moveToNext()){
                arrayList.add(cursor.getString(0)+" "+ cursor.getString(1));
            }
        }
        cursor.close();
        sqLiteDatabase.close();
        return arrayList;
    }


}