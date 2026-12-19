package ec.edu.uta.fisei.bookmanager.infrastructure.persistence;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public final class BookDatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "books.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_BOOKS = "Books";
    public static final String COLUMN_CODE = "Code";
    public static final String COLUMN_AUTHOR = "Author";
    public static final String COLUMN_DESCRIPTION = "Description";
    public static final String COLUMN_PRICE = "Price";

    private static final String CREATE_BOOKS_TABLE =
            "CREATE TABLE " + TABLE_BOOKS + " (" +
                    COLUMN_CODE + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_AUTHOR + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT NOT NULL, " +
                    COLUMN_PRICE + " REAL NOT NULL)";

    public BookDatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(CREATE_BOOKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        // No schema migrations are required while DATABASE_VERSION remains 1.
        // Add explicit, non-destructive migrations when the schema evolves.
    }
}
