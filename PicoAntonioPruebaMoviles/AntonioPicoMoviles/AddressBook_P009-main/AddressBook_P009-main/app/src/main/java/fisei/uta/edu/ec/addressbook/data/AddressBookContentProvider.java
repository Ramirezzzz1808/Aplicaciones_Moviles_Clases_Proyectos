// AddressBookContentProvider.java
// ContentProvider subclass for manipulating the app's database
package fisei.uta.edu.ec.addressbook.data;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.os.Bundle;

import fisei.uta.edu.ec.addressbook.R;
import fisei.uta.edu.ec.addressbook.data.DatabaseDescription.Contact;

public class AddressBookContentProvider extends ContentProvider {
    // used to access the database
    private AddressBookDatabaseHelper dbHelper;

    // UriMatcher helps ContentProvider determine operation to perform
    private static final UriMatcher uriMatcher =
            new UriMatcher(UriMatcher.NO_MATCH);

    // constants used with UriMatcher to determine operation to perform
    private static final int ONE_CONTACT = 1;
    private static final int CONTACTS = 2;

    // static block to configure this ContentProvider's UriMatcher
    static {
        uriMatcher.addURI(DatabaseDescription.AUTHORITY,
                Contact.TABLE_NAME + "/#", ONE_CONTACT);
        uriMatcher.addURI(DatabaseDescription.AUTHORITY,
                Contact.TABLE_NAME, CONTACTS);
    }

    // called when the AddressBookContentProvider is created
    @Override
    public boolean onCreate() {
        dbHelper = new AddressBookDatabaseHelper(getContext());
        return true;
    }

    // required method: Not used in this app, so we return null
    @Override
    public String getType(Uri uri) {
        return null;
    }

    // query the database
    @Override
    public Cursor query(Uri uri, String[] projection,
                        String selection, String[] selectionArgs, String sortOrder) {

        SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
        queryBuilder.setTables(Contact.TABLE_NAME);

        switch (uriMatcher.match(uri)) {
            case ONE_CONTACT:
                queryBuilder.appendWhere(
                        Contact._ID + "=" + uri.getLastPathSegment());
                break;
            case CONTACTS:
                break;
            default:
                throw new UnsupportedOperationException(
                        getContext().getString(R.string.invalid_query_uri) + uri);
        }

        Cursor cursor = queryBuilder.query(dbHelper.getReadableDatabase(),
                projection, selection, selectionArgs, null, null, sortOrder);

        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    // insert a new contact in the database
    @Override
    public Uri insert(Uri uri, ContentValues values) {
        Uri newContactUri = null;

        switch (uriMatcher.match(uri)) {
            case CONTACTS:
                long rowId = dbHelper.getWritableDatabase().insert(
                        Contact.TABLE_NAME, null, values);

                if (rowId > 0) {
                    newContactUri = Contact.buildContactUri(rowId);
                    getContext().getContentResolver().notifyChange(uri, null);
                }
                else
                    throw new SQLException(
                            getContext().getString(R.string.insert_failed) + uri);
                break;
            default:
                throw new UnsupportedOperationException(
                        getContext().getString(R.string.invalid_insert_uri) + uri);
        }

        return newContactUri;
    }

    // update an existing contact in the database
    @Override
    public int update(Uri uri, ContentValues values,
                      String selection, String[] selectionArgs) {
        int numberOfRowsUpdated;

        switch (uriMatcher.match(uri)) {
            case ONE_CONTACT:
                String id = uri.getLastPathSegment();
                numberOfRowsUpdated = dbHelper.getWritableDatabase().update(
                        Contact.TABLE_NAME, values, Contact._ID + "=" + id,
                        selectionArgs);
                break;
            default:
                throw new UnsupportedOperationException(
                        getContext().getString(R.string.invalid_update_uri) + uri);
        }

        if (numberOfRowsUpdated != 0) {
            getContext().getContentResolver().notifyChange(uri, null);
            getContext().getContentResolver().notifyChange(
                    Contact.CONTENT_URI, null);
        }

        return numberOfRowsUpdated;
    }

    // delete an existing contact from the database
    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        int numberOfRowsDeleted;

        switch (uriMatcher.match(uri)) {
            case ONE_CONTACT:
                String id = uri.getLastPathSegment();
                numberOfRowsDeleted = dbHelper.getWritableDatabase().delete(
                        Contact.TABLE_NAME, Contact._ID + "=" + id, selectionArgs);
                break;
            default:
                throw new UnsupportedOperationException(
                        getContext().getString(R.string.invalid_delete_uri) + uri);
        }

        if (numberOfRowsDeleted != 0) {
            getContext().getContentResolver().notifyChange(uri, null);
            getContext().getContentResolver().notifyChange(
                    Contact.CONTENT_URI, null);
        }

        return numberOfRowsDeleted;
    }

    // ---------------------------------------------------------------
    // NUEVO: Eliminación múltiple con regla TODO O NADA.
    // Recibe los IDs como un String separado por comas.
    // Devuelve un Bundle con:
    //   - "success" = true  -> se eliminaron todos correctamente
    //   - "success" = false -> había favoritos, no se eliminó nada,
    //                          y "message" trae los nombres de los favoritos
    // ---------------------------------------------------------------
    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if ("deleteMultiple".equals(method) && extras != null) {
            String idsArg = extras.getString("ids");
            Bundle result = new Bundle();

            if (idsArg == null || idsArg.isEmpty()) {
                result.putBoolean("success", false);
                result.putString("message", "No hay contactos seleccionados");
                return result;
            }

            String[] ids = idsArg.split(",");
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.beginTransaction();

            try {
                // 1. Construir la cláusula WHERE con los IDs seleccionados
                StringBuilder where = new StringBuilder(Contact._ID + " IN (");
                for (int i = 0; i < ids.length; i++) {
                    where.append(ids[i]);
                    if (i < ids.length - 1) where.append(",");
                }
                where.append(")");

                // 2. Consultar cuáles son favoritos
                Cursor cursor = db.query(Contact.TABLE_NAME,
                        new String[]{Contact.COLUMN_NAME, Contact.COLUMN_FAVORITE},
                        where.toString(), null, null, null, null);

                StringBuilder favoritos = new StringBuilder();
                boolean hayFavoritos = false;
                while (cursor.moveToNext()) {
                    int favIndex = cursor.getColumnIndex(
                            Contact.COLUMN_FAVORITE);
                    if (cursor.getInt(favIndex) == 1) {
                        hayFavoritos = true;
                        if (favoritos.length() > 0) favoritos.append(", ");
                        favoritos.append(cursor.getString(
                                cursor.getColumnIndex(Contact.COLUMN_NAME)));
                    }
                }
                cursor.close();

                // 3. Si hay al menos un favorito, no se elimina nada
                if (hayFavoritos) {
                    db.endTransaction();
                    result.putBoolean("success", false);
                    result.putString("message", favoritos.toString());
                    return result;
                }

                // 4. Si no hay favoritos, eliminar todos en la misma transacción
                int deleted = db.delete(Contact.TABLE_NAME,
                        where.toString(), null);
                db.setTransactionSuccessful();
                db.endTransaction();

                if (deleted > 0) {
                    getContext().getContentResolver().notifyChange(
                            Contact.CONTENT_URI, null);
                }
                result.putBoolean("success", true);
                result.putInt("deleted", deleted);
                return result;

            } catch (Exception e) {
                db.endTransaction();
                result.putBoolean("success", false);
                result.putString("message", "Error: " + e.getMessage());
                return result;
            }
        }

        return super.call(method, arg, extras);
    }
}