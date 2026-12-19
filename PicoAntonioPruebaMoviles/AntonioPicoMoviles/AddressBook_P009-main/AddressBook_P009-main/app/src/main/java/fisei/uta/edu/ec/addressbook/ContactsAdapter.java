// ContactsAdapter.java
// Subclass of RecyclerView.Adapter that binds contacts to RecyclerView
package fisei.uta.edu.ec.addressbook;

import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.HashSet;
import java.util.Set;

import fisei.uta.edu.ec.addressbook.data.DatabaseDescription.Contact;

public class ContactsAdapter
        extends RecyclerView.Adapter<ContactsAdapter.ViewHolder> {

    // interface implemented by ContactsFragment to respond
    // when the user touches an item in the RecyclerView
    public interface ContactClickListener {
        void onClick(Uri contactUri);
    }

    // NUEVO: listener para long-press (activar selección múltiple)
    public interface ContactLongClickListener {
        void onLongClick(long rowID);
    }

    // nested subclass of RecyclerView.ViewHolder
    public class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView textView;
        // NUEVO: referencias a la estrella y al checkbox
        public final TextView favoriteIcon;
        public final CheckBox checkBox;
        private long rowID;

        public ViewHolder(View itemView) {
            super(itemView);
            textView = (TextView) itemView.findViewById(android.R.id.text1);
            // NUEVO: obtener referencias a la estrella y al checkbox
            favoriteIcon = (TextView) itemView.findViewById(R.id.favoriteIcon);
            checkBox = (CheckBox) itemView.findViewById(R.id.selectCheckBox);

            // Click normal: si estamos en modo selección, toggle; si no, abrir detalle
            itemView.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (selectionMode) {
                                if (longClickListener != null) {
                                    longClickListener.onLongClick(rowID);
                                }
                            } else {
                                clickListener.onClick(
                                        Contact.buildContactUri(rowID));
                            }
                        }
                    }
            );

            // NUEVO: long-click para activar selección múltiple
            itemView.setOnLongClickListener(
                    new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View view) {
                            if (longClickListener != null) {
                                longClickListener.onLongClick(rowID);
                                return true;
                            }
                            return false;
                        }
                    }
            );
        }

        public void setRowID(long rowID) {
            this.rowID = rowID;
        }
    }

    // ContactsAdapter instance variables
    private Cursor cursor = null;
    private final ContactClickListener clickListener;
    // NUEVO: listener de long-click
    private ContactLongClickListener longClickListener;

    // NUEVO: modo selección y conjunto de IDs seleccionados
    private boolean selectionMode = false;
    private final Set<Long> selectedIds = new HashSet<>();

    // constructor
    public ContactsAdapter(ContactClickListener clickListener) {
        this.clickListener = clickListener;
    }

    // NUEVO: registrar listener de long-click
    public void setLongClickListener(ContactLongClickListener listener) {
        this.longClickListener = listener;
    }

    // NUEVO: activar/desactivar modo selección
    public void setSelectionMode(boolean enabled) {
        selectionMode = enabled;
        if (!enabled) selectedIds.clear();
        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    // NUEVO: toggle de selección de un contacto
    public void toggleSelection(long id) {
        if (selectedIds.contains(id)) {
            selectedIds.remove(id);
        } else {
            selectedIds.add(id);
        }
        if (selectedIds.isEmpty()) {
            selectionMode = false;
        }
        notifyDataSetChanged();
    }

    // NUEVO: obtener IDs seleccionados
    public Set<Long> getSelectedIds() {
        return selectedIds;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // NUEVO: usamos el layout personalizado con checkbox y estrella
        View view = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.contact_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        cursor.moveToPosition(position);
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
        holder.setRowID(id);

        // Nombre
        holder.textView.setText(cursor.getString(
                cursor.getColumnIndexOrThrow(Contact.COLUMN_NAME)));

        // NUEVO: mostrar estrella si es favorito
        int favIndex = cursor.getColumnIndex(Contact.COLUMN_FAVORITE);
        boolean esFavorito = favIndex >= 0 && cursor.getInt(favIndex) == 1;
        holder.favoriteIcon.setText(esFavorito ? "★" : "☆");
        holder.favoriteIcon.setTextColor(esFavorito
                ? Color.parseColor("#FFB300") : Color.LTGRAY);

        // NUEVO: mostrar checkbox solo si estamos en modo selección
        holder.checkBox.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
        holder.checkBox.setChecked(selectedIds.contains(id));

        // NUEVO: resaltar si está seleccionado
        if (selectedIds.contains(id)) {
            holder.itemView.setBackgroundColor(Color.LTGRAY);
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    // swap this adapter's current Cursor for a new one
    public void swapCursor(Cursor cursor) {
        this.cursor = cursor;
        notifyDataSetChanged();
    }
}