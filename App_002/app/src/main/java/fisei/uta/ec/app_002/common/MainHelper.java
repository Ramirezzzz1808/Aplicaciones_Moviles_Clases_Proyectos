package fisei.uta.ec.app_002.common;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class MainHelper extends SQLiteOpenHelper {

    // CORREGIDO: Se agregó la columna Description que te faltaba
    String CREATE_TABLE_BOOKS = "CREATE TABLE Books (" +
            "Code INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "Author TEXT, " +
            "Description TEXT, " +
            "Price REAL)";

    public MainHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_BOOKS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // CORREGIDO: Borrar la tabla vieja antes de recrearla si cambia la versión
        db.execSQL("DROP TABLE IF EXISTS Books");
        onCreate(db);
    }
}