package ec.edu.uta.fisei.bookmanager.infrastructure.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;
import ec.edu.uta.fisei.bookmanager.infrastructure.persistence.BookDatabaseHelper;

/** SQLite implementation of the repository contract. */
public class SQLiteBookRepository implements BookRepository {
    private final BookDatabaseHelper databaseHelper;

    public SQLiteBookRepository(BookDatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    @Override
    public long add(Book book) {
        try (SQLiteDatabase database = databaseHelper.getWritableDatabase()) {
            return database.insert(
                    BookDatabaseHelper.TABLE_BOOKS,
                    null,
                    toContentValues(book));
        }
    }

    @Override
    public Book getByCode(int code) {
        String[] columns = bookColumns();
        String selection = BookDatabaseHelper.COLUMN_CODE + " = ?";
        String[] selectionArgs = {String.valueOf(code)};

        try (SQLiteDatabase database = databaseHelper.getReadableDatabase();
             Cursor cursor = database.query(
                     BookDatabaseHelper.TABLE_BOOKS,
                     columns,
                     selection,
                     selectionArgs,
                     null,
                     null,
                     null)) {

            if (!cursor.moveToFirst()) {
                return null;
            }

            return mapBook(cursor);
        }
    }

    @Override
    public List<Book> getAll() {
        List<Book> books = new ArrayList<>();

        try (SQLiteDatabase database = databaseHelper.getReadableDatabase();
             Cursor cursor = database.query(
                     BookDatabaseHelper.TABLE_BOOKS,
                     bookColumns(),
                     null,
                     null,
                     null,
                     null,
                     BookDatabaseHelper.COLUMN_CODE + " ASC")) {

            while (cursor.moveToNext()) {
                books.add(mapBook(cursor));
            }
        }

        return books;
    }

    @Override
    public int update(Book book) {
        String whereClause = BookDatabaseHelper.COLUMN_CODE + " = ?";
        String[] whereArgs = {String.valueOf(book.getCode())};

        try (SQLiteDatabase database = databaseHelper.getWritableDatabase()) {
            return database.update(
                    BookDatabaseHelper.TABLE_BOOKS,
                    toContentValues(book),
                    whereClause,
                    whereArgs);
        }
    }

    @Override
    public int delete(int code) {
        String whereClause = BookDatabaseHelper.COLUMN_CODE + " = ?";
        String[] whereArgs = {String.valueOf(code)};

        try (SQLiteDatabase database = databaseHelper.getWritableDatabase()) {
            return database.delete(
                    BookDatabaseHelper.TABLE_BOOKS,
                    whereClause,
                    whereArgs);
        }
    }

    private String[] bookColumns() {
        return new String[] {
                BookDatabaseHelper.COLUMN_CODE,
                BookDatabaseHelper.COLUMN_AUTHOR,
                BookDatabaseHelper.COLUMN_DESCRIPTION,
                BookDatabaseHelper.COLUMN_PRICE
        };
    }

    private ContentValues toContentValues(Book book) {
        ContentValues values = new ContentValues();
        values.put(BookDatabaseHelper.COLUMN_AUTHOR, book.getAuthor());
        values.put(BookDatabaseHelper.COLUMN_DESCRIPTION, book.getDescription());
        values.put(BookDatabaseHelper.COLUMN_PRICE, book.getPrice());
        return values;
    }

    private Book mapBook(Cursor cursor) {
        int code = cursor.getInt(cursor.getColumnIndexOrThrow(BookDatabaseHelper.COLUMN_CODE));
        String author = cursor.getString(cursor.getColumnIndexOrThrow(BookDatabaseHelper.COLUMN_AUTHOR));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(BookDatabaseHelper.COLUMN_DESCRIPTION));
        double price = cursor.getDouble(cursor.getColumnIndexOrThrow(BookDatabaseHelper.COLUMN_PRICE));

        return new Book(code, author, description, price);
    }
}
