package ec.edu.uta.fisei.bookmanager.infrastructure.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;
import ec.edu.uta.fisei.bookmanager.infrastructure.persistence.BookDatabaseHelper;

public final class SQLiteBookRepository implements BookRepository {
    private final BookDatabaseHelper databaseHelper;

    @Inject
    public SQLiteBookRepository(BookDatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    @Override
    public long create(Book book) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        ContentValues values = toContentValues(book);
        return database.insert(BookDatabaseHelper.TABLE_BOOKS, null, values);
    }

    @Override
    public Book findByCode(int code) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        String selection = BookDatabaseHelper.COLUMN_CODE + " = ?";
        String[] selectionArgs = {String.valueOf(code)};

        try (Cursor cursor = database.query(
                BookDatabaseHelper.TABLE_BOOKS,
                null,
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
    public List<Book> findAll() {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<Book> books = new ArrayList<>();

        try (Cursor cursor = database.query(
                BookDatabaseHelper.TABLE_BOOKS,
                null,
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
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        String whereClause = BookDatabaseHelper.COLUMN_CODE + " = ?";
        String[] whereArgs = {String.valueOf(book.getCode())};
        return database.update(
                BookDatabaseHelper.TABLE_BOOKS,
                toContentValues(book),
                whereClause,
                whereArgs);
    }

    @Override
    public int deleteByCode(int code) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        String whereClause = BookDatabaseHelper.COLUMN_CODE + " = ?";
        String[] whereArgs = {String.valueOf(code)};
        return database.delete(BookDatabaseHelper.TABLE_BOOKS, whereClause, whereArgs);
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
