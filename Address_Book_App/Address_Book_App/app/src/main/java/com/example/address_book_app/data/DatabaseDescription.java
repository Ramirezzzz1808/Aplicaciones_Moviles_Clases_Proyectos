package com.example.address_book_app.data;

import android.net.Uri;
import android.provider.BaseColumns;

public class DatabaseDescription {
    // Nombre de la autoridad para el ContentProvider usando tu paquete
    public static final String AUTHORITY = "com.example.address_book_app.data";

    // URI base para interactuar con el ContentProvider
    private static final Uri BASE_CONTENT_URI = Uri.parse("content://" + AUTHORITY);

    // Clase interna que define los contenidos de la tabla "contacts"
    public static final class Contact implements BaseColumns {
        public static final String TABLE_NAME = "contacts";

        // Uri de contenido para la tabla contacts
        public static final Uri CONTENT_URI =
                BASE_CONTENT_URI.buildUpon().appendPath(TABLE_NAME).build();

        // Nombres de las columnas de la tabla
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_PHONE = "phone";
        public static final String COLUMN_EMAIL = "email";
        public static final String COLUMN_STREET = "street";
        public static final String COLUMN_CITY = "city";
        public static final String COLUMN_STATE = "state";
        public static final String COLUMN_ZIP = "zip";

        // Método estático para construir la URI de un contacto específico por ID
        public static Uri buildContactUri(long id) {
            return CONTENT_URI.buildUpon().appendPath(Long.toString(id)).build();
        }
    }
}