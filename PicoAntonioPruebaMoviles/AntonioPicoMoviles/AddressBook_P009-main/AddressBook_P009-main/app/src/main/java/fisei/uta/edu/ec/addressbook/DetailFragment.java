// DetailFragment.java
// Fragment subclass that displays one contact's details
package fisei.uta.edu.ec.addressbook;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;

import fisei.uta.edu.ec.addressbook.data.DatabaseDescription.Contact;

public class DetailFragment extends Fragment
        implements LoaderManager.LoaderCallbacks<Cursor> {

    // callback methods implemented by MainActivity
    public interface DetailFragmentListener {
        void onContactDeleted();
        void onEditContact(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;

    private DetailFragmentListener listener;
    private Uri contactUri;

    private TextView nameTextView;
    private TextView phoneTextView;
    private TextView emailTextView;
    private TextView streetTextView;
    private TextView cityTextView;
    private TextView stateTextView;
    private TextView zipTextView;

    // NUEVO: estado de favorito actual
    private boolean esFavorito = false;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (DetailFragmentListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        setHasOptionsMenu(true);

        Bundle arguments = getArguments();
        if (arguments != null)
            contactUri = arguments.getParcelable(MainActivity.CONTACT_URI);

        View view =
                inflater.inflate(R.layout.fragment_details, container, false);

        nameTextView = (TextView) view.findViewById(R.id.nameTextView);
        phoneTextView = (TextView) view.findViewById(R.id.phoneTextView);
        emailTextView = (TextView) view.findViewById(R.id.emailTextView);
        streetTextView = (TextView) view.findViewById(R.id.streetTextView);
        cityTextView = (TextView) view.findViewById(R.id.cityTextView);
        stateTextView = (TextView) view.findViewById(R.id.stateTextView);
        zipTextView = (TextView) view.findViewById(R.id.zipTextView);

        LoaderManager.getInstance(this).initLoader(
                CONTACT_LOADER, null, this);
        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_details_menu, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_edit) {
            listener.onEditContact(contactUri);
            return true;
        }
        else if (itemId == R.id.action_delete) {
            deleteContact();
            return true;
        }
        else if (itemId == R.id.action_favorite) { // NUEVO
            toggleFavorite();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // NUEVO: alternar favorito y persistir en SQLite
    private void toggleFavorite() {
        esFavorito = !esFavorito;

        ContentValues values = new ContentValues();
        values.put(Contact.COLUMN_FAVORITE, esFavorito ? 1 : 0);

        getActivity().getContentResolver().update(
                contactUri, values, null, null);

        getActivity().invalidateOptionsMenu();

        Toast.makeText(getContext(),
                esFavorito ? "Marcado como favorito" : "Desmarcado como favorito",
                Toast.LENGTH_SHORT).show();
    }

    // NUEVO: cambiar el ícono según estado
    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
        MenuItem favItem = menu.findItem(R.id.action_favorite);
        if (favItem != null) {
            favItem.setIcon(esFavorito
                    ? android.R.drawable.btn_star_big_on
                    : android.R.drawable.btn_star_big_off);
        }
    }

    private void deleteContact() {
        if (getActivity() == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.confirm_title);
        builder.setMessage(R.string.confirm_message);

        builder.setPositiveButton(R.string.button_delete,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int button) {
                        if (getActivity() != null && contactUri != null) {
                            getActivity().getContentResolver().delete(
                                    contactUri, null, null);
                        }
                        if (listener != null) {
                            listener.onContactDeleted();
                        }
                    }
                }
        );

        builder.setNegativeButton(R.string.button_cancel, null);
        builder.create().show();
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        CursorLoader cursorLoader;
        if (id == CONTACT_LOADER) {
            cursorLoader = new CursorLoader(getActivity(),
                    contactUri, null, null, null, null);
        }
        else {
            cursorLoader = null;
        }
        return cursorLoader;
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor data) {
        if (data != null && data.moveToFirst()) {
            int nameIndex = data.getColumnIndex(Contact.COLUMN_NAME);
            int phoneIndex = data.getColumnIndex(Contact.COLUMN_PHONE);
            int emailIndex = data.getColumnIndex(Contact.COLUMN_EMAIL);
            int streetIndex = data.getColumnIndex(Contact.COLUMN_STREET);
            int cityIndex = data.getColumnIndex(Contact.COLUMN_CITY);
            int stateIndex = data.getColumnIndex(Contact.COLUMN_STATE);
            int zipIndex = data.getColumnIndex(Contact.COLUMN_ZIP);
            int favIndex = data.getColumnIndex(Contact.COLUMN_FAVORITE);

            nameTextView.setText(data.getString(nameIndex));
            phoneTextView.setText(data.getString(phoneIndex));
            emailTextView.setText(data.getString(emailIndex));
            streetTextView.setText(data.getString(streetIndex));
            cityTextView.setText(data.getString(cityIndex));
            stateTextView.setText(data.getString(stateIndex));
            zipTextView.setText(data.getString(zipIndex));

            // NUEVO: leer estado de favorito
            esFavorito = favIndex >= 0 && data.getInt(favIndex) == 1;
            getActivity().invalidateOptionsMenu();
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) { }
}