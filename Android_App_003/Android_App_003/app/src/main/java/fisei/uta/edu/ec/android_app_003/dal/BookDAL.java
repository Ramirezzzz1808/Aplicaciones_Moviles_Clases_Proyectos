package fisei.uta.edu.ec.android_app_003.dal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

import fisei.uta.edu.ec.android_app_003.common.MainHelper;
import fisei.uta.edu.ec.android_app_003.entities.Book;

public class BookDAL {
    private MainHelper helper;
    private SQLiteDatabase sql;
    private final Context context;

    public BookDAL(Context context) {
        this.context = context;
    }

    private void openReadable() {
        helper = new MainHelper(context, "DB_BOOKS", null, 1);
        sql = helper.getReadableDatabase();
    }

    private void openWritable() {
        helper = new MainHelper(context, "DB_BOOKS", null, 1);
        sql = helper.getWritableDatabase();
    }

    public void close() {
        if (sql != null && sql.isOpen()) {
            sql.close();
        }
    }

    public long insert(Book book) {
        long count = 0;
        openWritable();

        try {
            ContentValues values = new ContentValues();
            values.put("Author", book.getAuthor());
            values.put("Description", book.getDescription());
            values.put("Price", book.getPrice());

            count = sql.insert("Books", null, values);
        } catch (Exception exception) {
            throw exception;
        } finally {
            close();
        }

        return count;
    }

    public Book selectByCode(int code) {
        openReadable();
        Book book = null;

        try {
            String select = "SELECT Code, Author, Description, Price " +
                    "FROM Books " +
                    "WHERE Code=" + code;

            Cursor cursor = sql.rawQuery(select, null);

            if (cursor.moveToFirst()) {
                book = new Book();
                book.setCode(cursor.getInt(0));
                book.setAuthor(cursor.getString(1));
                book.setDescription(cursor.getString(2));
                book.setPrice(Double.parseDouble(cursor.getString(3)));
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

        String select = "SELECT Code, Author, Description, Price FROM Books";

        Cursor cursor = sql.rawQuery(select, null);

        if (cursor.moveToFirst()) {
            do {
                Book book = new Book();
                book.setCode(cursor.getInt(0));
                book.setAuthor(cursor.getString(1));
                book.setDescription(cursor.getString(2));
                book.setPrice(Double.parseDouble(cursor.getString(3)));

                arrayList.add(book);
            } while (cursor.moveToNext());
        }

        cursor.close();
        close();

        return arrayList;
    }

    public int update(Book book) {
        int count = 0;
        openWritable();

        try {
            ContentValues values = new ContentValues();
            values.put("Author", book.getAuthor());
            values.put("Description", book.getDescription());
            values.put("Price", book.getPrice());

            count = sql.update("Books", values, "Code =" + book.getCode(), null);
        } catch (Exception exception) {
            throw exception;
        } finally {
            close();
        }

        return count;
    }

    public int delete(int code) {
        openWritable();
        int count = 0;

        try {
            count = sql.delete("Books", "Code =" + code, null);
        } catch (Exception exception) {
            throw exception;
        } finally {
            close();
        }

        return count;
    }
}