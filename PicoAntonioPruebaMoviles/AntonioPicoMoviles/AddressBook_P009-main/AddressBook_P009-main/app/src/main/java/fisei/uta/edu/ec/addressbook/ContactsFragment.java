// ContactsFragment.java
// Fragment subclass that displays the alphabetical list of contact names
package fisei.uta.edu.ec.addressbook;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Set;

import fisei.uta.edu.ec.addressbook.data.DatabaseDescription.Contact;

public class ContactsFragment extends Fragment
        implements LoaderManager.LoaderCallbacks<Cursor> {

    // callback method implemented by MainActivity
    public interface ContactsFragmentListener {
        void onContactSelected(Uri contactUri);
        void onAddContact();
    }

    private static final int CONTACTS_LOADER = 0;

    private ContactsFragmentListener listener;
    private ContactsAdapter contactsAdapter;
    // NUEVO: referencia al ActionMode (barra contextual)
    private ActionMode actionMode;

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        setHasOptionsMenu(true);

        View view = inflater.inflate(
                R.layout.fragment_contacts, container, false);
        RecyclerView recyclerView =
                (RecyclerView) view.findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(getActivity().getBaseContext()));

        contactsAdapter = new ContactsAdapter(
                new ContactsAdapter.ContactClickListener() {
                    @Override
                    public void onClick(Uri contactUri) {
                        listener.onContactSelected(contactUri);
                    }
                }
        );

        // NUEVO: listener de long-click para activar selección múltiple
        contactsAdapter.setLongClickListener(
                new ContactsAdapter.ContactLongClickListener() {
                    @Override
                    public void onLongClick(long rowID) {
                        contactsAdapter.toggleSelection(rowID);
                        actualizarActionMode();
                    }
                }
        );

        recyclerView.setAdapter(contactsAdapter);
        recyclerView.addItemDecoration(new ItemDivider(getContext()));
        recyclerView.setHasFixedSize(true);

        FloatingActionButton addButton =
                (FloatingActionButton) view.findViewById(R.id.addButton);
        addButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        listener.onAddContact();
                    }
                }
        );

        return view;
    }

    // NUEVO: actualizar o terminar el ActionMode según la selección
    private void actualizarActionMode() {
        int count = contactsAdapter.getSelectedIds().size();

        if (count == 0) {
            if (actionMode != null) {
                actionMode.finish();
            }
            return;
        }

        if (actionMode == null) {
            actionMode = ((AppCompatActivity) getActivity())
                    .startSupportActionMode(actionModeCallback);
        }
        actionMode.setTitle(count + " seleccionado(s)");
    }

    // NUEVO: ActionModeCallback para la barra contextual
    private final ActionMode.Callback actionModeCallback =
            new ActionMode.Callback() {
                @Override
                public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                    mode.getMenuInflater().inflate(
                            R.menu.fragment_contacts_context, menu);
                    return true;
                }

                @Override
                public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                    return false;
                }

                @Override
                public boolean onActionItemClicked(ActionMode mode,
                                                   MenuItem item) {

                    if (item.getItemId() == R.id.action_delete_selected) {
                        eliminarSeleccionados();
                        mode.finish();
                        return true;
                    }
                    return false;
                }

                @Override
                public void onDestroyActionMode(ActionMode mode) {
                    contactsAdapter.setSelectionMode(false);
                    actionMode = null;
                }
            };

    // NUEVO: lógica TODO O NADA
    private void eliminarSeleccionados() {
        Set<Long> idsSet = contactsAdapter.getSelectedIds();
        if (idsSet.isEmpty()) return;

        // Construir la cadena de IDs separados por coma
        StringBuilder ids = new StringBuilder();
        for (Long id : idsSet) {
            if (ids.length() > 0) ids.append(",");
            ids.append(id);
        }

        // Llamar al ContentProvider vía ContentResolver.call
        Bundle extras = new Bundle();
        extras.putString("ids", ids.toString());

        Bundle result = getActivity().getContentResolver().call(
                Contact.CONTENT_URI, "deleteMultiple", null, extras);

        if (result != null && result.getBoolean("success")) {
            Toast.makeText(getContext(),
                    "Contactos eliminados: " + result.getInt("deleted"),
                    Toast.LENGTH_LONG).show();
        } else if (result != null) {
            String mensaje = result.getString("message");
            Toast.makeText(getContext(),
                    "No se puede eliminar. Contactos favoritos: " + mensaje,
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (ContactsFragmentListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        LoaderManager.getInstance(this).initLoader(
                CONTACTS_LOADER, null, this);
    }

    // Recarga la lista (llamado desde MainActivity tras eliminar o guardar)
    public void updateContactList() {
        LoaderManager.getInstance(this).restartLoader(
                CONTACTS_LOADER, null, this);
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        switch (id) {
            case CONTACTS_LOADER:
                return new CursorLoader(getActivity(),
                        Contact.CONTENT_URI,
                        null,
                        null,
                        null,
                        Contact.COLUMN_NAME + " COLLATE NOCASE ASC");
            default:
                return null;
        }
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor data) {
        contactsAdapter.swapCursor(data);
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {
        contactsAdapter.swapCursor(null);
    }
}