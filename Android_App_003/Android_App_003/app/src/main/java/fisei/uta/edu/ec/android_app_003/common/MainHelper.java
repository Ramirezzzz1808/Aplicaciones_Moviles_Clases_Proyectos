package fisei.uta.edu.ec.android_app_003.common;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class MainHelper extends SQLiteOpenHelper {

    String CREATE_TABLE_BOOKS = "CREATE TABLE Books " +
            "(Code INTEGER PRIMARY KEY AUTOINCREMENT, Author TEXT, Description TEXT, Price REAL)";
    public MainHelper(@Nullable Context context, @Nullable String name,
                      @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    // 1) Crear objetos de base de datods
    // 2) Agregar datos de iniciales
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_BOOKS);
        // INSERT INTO Books(....................)
    }

    // 3) Para actualizar los objetos de datos
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(CREATE_TABLE_BOOKS);
    }
}
