package com.example.address_book_app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;

import com.example.address_book_app.data.DatabaseDescription.Contact;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface AddEditFragmentListener {
        void onAddEditCompleted(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;
    private AddEditFragmentListener listener;
    private Uri contactUri;
    private boolean addingNewContact = true;

    private TextInputEditText nameEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText streetEditText;
    private TextInputEditText cityEditText;
    private TextInputEditText stateEditText;
    private TextInputEditText zipEditText;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (AddEditFragmentListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(R.layout.fragment_add_edit, container, false);

        nameEditText = view.findViewById(R.id.nameEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        emailEditText = view.findViewById(R.id.emailEditText);
        streetEditText = view.findViewById(R.id.streetEditText);
        cityEditText = view.findViewById(R.id.cityEditText);
        stateEditText = view.findViewById(R.id.stateEditText);
        zipEditText = view.findViewById(R.id.zipEditText);

        FloatingActionButton saveButton = view.findViewById(R.id.saveFloatingActionButton);
        saveButton.setOnClickListener(v -> {
            hideKeyboard();
            saveContact();
        });

        Bundle args = getArguments();
        if (args != null) {
            addingNewContact = false;
            contactUri = args.getParcelable("contact_uri");
        }

        if (!addingNewContact) {
            LoaderManager.getInstance(this).initLoader(CONTACT_LOADER, null, this);
        }

        return view;
    }

    private void saveContact() {
        ContentValues values = new ContentValues();
        values.put(Contact.COLUMN_NAME, nameEditText.getText().toString());
        values.put(Contact.COLUMN_PHONE, phoneEditText.getText().toString());
        values.put(Contact.COLUMN_EMAIL, emailEditText.getText().toString());
        values.put(Contact.COLUMN_STREET, streetEditText.getText().toString());
        values.put(Contact.COLUMN_CITY, cityEditText.getText().toString());
        values.put(Contact.COLUMN_STATE, stateEditText.getText().toString());
        values.put(Contact.COLUMN_ZIP, zipEditText.getText().toString());

        if (addingNewContact) {
            Uri newUri = getActivity().getContentResolver().insert(Contact.CONTENT_URI, values);
            if (newUri != null) {
                listener.onAddEditCompleted(newUri);
            }
        } else {
            getActivity().getContentResolver().update(contactUri, values, null, null);
            listener.onAddEditCompleted(contactUri);
        }
    }

    private void hideKeyboard() {
        View view = getActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)
                    getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, @Nullable Bundle args) {
        return new CursorLoader(getActivity(), contactUri, null, null, null, null);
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

            nameEditText.setText(data.getString(nameIndex));
            phoneEditText.setText(data.getString(phoneIndex));
            emailEditText.setText(data.getString(emailIndex));
            streetEditText.setText(data.getString(streetIndex));
            cityEditText.setText(data.getString(cityIndex));
            stateEditText.setText(data.getString(stateIndex));
            zipEditText.setText(data.getString(zipIndex));
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) { }
}