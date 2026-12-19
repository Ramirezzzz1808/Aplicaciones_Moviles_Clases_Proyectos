package com.example.address_book_app.data;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.address_book_app.data.DatabaseDescription.Contact;

public class AddressBookContentProvider extends ContentProvider {
    private AddressBookDatabaseHelper dbHelper;

    private static final int CONTACTS = 100;
    private static final int ONE_CONTACT = 101;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(DatabaseDescription.AUTHORITY, Contact.TABLE_NAME, CONTACTS);
        uriMatcher.addURI(DatabaseDescription.AUTHORITY, Contact.TABLE_NAME + "/#", ONE_CONTACT);
    }

    @Override
    public boolean onCreate() {
        dbHelper = new AddressBookDatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {

        SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
        queryBuilder.setTables(Contact.TABLE_NAME);

        switch (uriMatcher.match(uri)) {
            case ONE_CONTACT:
                queryBuilder.appendWhere(Contact._ID + "=" + uri.getLastPathSegment());
                break;
            case CONTACTS:
                break;
            default:
                throw new UnsupportedOperationException("URI no soportada: " + uri);
        }

        Cursor cursor = queryBuilder.query(
                dbHelper.getReadableDatabase(),
                projection, selection, selectionArgs, null, null, sortOrder);

        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }

        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        Uri newContactUri = null;

        if (uriMatcher.match(uri) == CONTACTS) {
            long rowID = dbHelper.getWritableDatabase().insert(Contact.TABLE_NAME, null, values);

            if (rowID > 0) {
                newContactUri = Contact.buildContactUri(rowID);
                if (getContext() != null) {
                    getContext().getContentResolver().notifyChange(uri, null);
                }
            } else {
                throw new SQLException("Error al insertar fila en: " + uri);
            }
        } else {
            throw new UnsupportedOperationException("URI no soportada: " + uri);
        }

        return newContactUri;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        int numberOfRowsUpdated;

        if (uriMatcher.match(uri) == ONE_CONTACT) {
            String id = uri.getLastPathSegment();
            numberOfRowsUpdated = dbHelper.getWritableDatabase().update(
                    Contact.TABLE_NAME, values, Contact._ID + "=" + id, selectionArgs);
        } else {
            throw new UnsupportedOperationException("URI no soportada: " + uri);
        }

        if (numberOfRowsUpdated != 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return numberOfRowsUpdated;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        int numberOfRowsDeleted;

        if (uriMatcher.match(uri) == ONE_CONTACT) {
            String id = uri.getLastPathSegment();
            numberOfRowsDeleted = dbHelper.getWritableDatabase().delete(
                    Contact.TABLE_NAME, Contact._ID + "=" + id, selectionArgs);
        } else {
            throw new UnsupportedOperationException("URI no soportada: " + uri);
        }

        if (numberOfRowsDeleted != 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return numberOfRowsDeleted;
    }
}