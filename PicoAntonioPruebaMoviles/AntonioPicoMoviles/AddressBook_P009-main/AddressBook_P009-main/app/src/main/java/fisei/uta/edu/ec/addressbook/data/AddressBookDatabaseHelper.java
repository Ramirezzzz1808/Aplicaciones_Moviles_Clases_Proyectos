// AddressBookDatabaseHelper.java
// SQLiteOpenHelper subclass that defines the app's database
package fisei.uta.edu.ec.addressbook.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import fisei.uta.edu.ec.addressbook.data.DatabaseDescription.Contact;

class AddressBookDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "AddressBook.db";
    // NUEVO: subimos la versión porque cambió el esquema
    private static final int DATABASE_VERSION = 2;

    // constructor
    public AddressBookDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // creates the contacts table when the database is created
    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL para crear la tabla contacts
        final String CREATE_CONTACTS_TABLE =
                "CREATE TABLE " + Contact.TABLE_NAME + "(" +
                        Contact._ID + " integer primary key, " +
                        Contact.COLUMN_NAME + " TEXT, " +
                        Contact.COLUMN_PHONE + " TEXT, " +
                        Contact.COLUMN_EMAIL + " TEXT, " +
                        Contact.COLUMN_STREET + " TEXT, " +
                        Contact.COLUMN_CITY + " TEXT, " +
                        Contact.COLUMN_STATE + " TEXT, " +
                        Contact.COLUMN_ZIP + " TEXT, " +
                        // NUEVO: columna favorite con valor por defecto 0 (no favorito)
                        Contact.COLUMN_FAVORITE + " INTEGER DEFAULT 0);";
        db.execSQL(CREATE_CONTACTS_TABLE); // create the contacts table
    }

    // Define cómo actualizar la BD cuando cambia el esquema
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        // NUEVO: si la BD ya existía en versión 1, agregamos la columna favorite
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + Contact.TABLE_NAME +
                    " ADD COLUMN " + Contact.COLUMN_FAVORITE +
                    " INTEGER DEFAULT 0");
        }
    }
}