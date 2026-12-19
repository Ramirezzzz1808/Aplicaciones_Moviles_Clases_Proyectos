package fisei.uta.ec.app_002.dal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

import fisei.uta.ec.app_002.common.MainHelper;
import fisei.uta.ec.app_002.entities.Book;

public class BookDAL {

    private MainHelper helper;
    private SQLiteDatabase sql;
    private Context context;

    public BookDAL(Context context) {
        this.context = context;
    }

    public void openReadable() {
        helper = new MainHelper(context, "DB_BOOKS", null, 1);
        sql = helper.getReadableDatabase();
    }

    public void openWritable() {
        helper = new MainHelper(context, "DB_BOOKS", null, 1);
        // CORREGIDO: Se cambia getReadableDatabase por getWritableDatabase
        sql = helper.getWritableDatabase();
    }

    public void close() {
        if (sql != null && sql.isOpen()) {
            sql.close();
        }
    }

    public long insert(Book book) {
        long count = 0;
        openWritable(); // Abre DB en modo escritura

        try {
            ContentValues values = new ContentValues();
            values.put("Author", book.getAuthor());
            values.put("Description", book.getDescription());
            values.put("Price", book.getPrice());

            count = sql.insert("Books", null, values);
        } catch (Exception exception) {
            throw exception;
        } finally {
            close(); // Cierra la conexión de manera segura
        }
        return count;
    }

    public Book selectByCode(int code) {
        openReadable();
        Book book = null;

        try {
            String select = "SELECT Author, Description, Price " +
                    "FROM Books " +
                    "WHERE Code=" + code;
            Cursor cursor = sql.rawQuery(select, null);
            if (cursor.moveToFirst()) {
                book = new Book();
                book.setCode(code);
                book.setAuthor(cursor.getString(0));
                book.setDescription(cursor.getString(1));
                book.setPrice(cursor.getDouble(2));
            }
            cursor.close();
        } catch (Exception exception) {
            throw exception;
        } finally {
            close();
        }
        return book;
    }

    public ArrayList<Book> selectAll() {
        openReadable();
        ArrayList<Book> arrayList = new ArrayList<>();

        // CORREGIDO: Espacio agregado antes de FROM
        String select = "SELECT Code, Author, Description, Price FROM Books";

        Cursor cursor = sql.rawQuery(select, null);

        // CORREGIDO: Bucle do-while para no perder el primer registro
        if (cursor.moveToFirst()) {
            do {
                Book book = new Book();
                book.setCode(cursor.getInt(0));
                book.setAuthor(cursor.getString(1));
                book.setDescription(cursor.getString(2));
                book.setPrice(cursor.getDouble(3));

                arrayList.add(book);
            } while (cursor.moveToNext());
        }

        cursor.close();
        close();
        return arrayList;
    }

    public int update(Book book) {
        openWritable();
        int rowsAffected = 0;

        try {
            ContentValues values = new ContentValues();
            values.put("Author", book.getAuthor());
            values.put("Description", book.getDescription());
            values.put("Price", book.getPrice());

            // CORREGIDO: Uso del método nativo update de SQLite
            rowsAffected = sql.update("Books", values, "Code = ?", new String[]{String.valueOf(book.getCode())});
        } catch (Exception exception) {
            throw exception;
        } finally {
            close();
        }

        return rowsAffected;
    }

    public int delete(int code) {
        openWritable();
        int rowsDeleted = 0;

        try {
            // CORREGIDO: Uso del método nativo delete de SQLite
            rowsDeleted = sql.delete("Books", "Code = ?", new String[]{String.valueOf(code)});
        } catch (Exception exception) {
            throw exception;
        } finally {
            close();
        }

        return rowsDeleted;
    }
}