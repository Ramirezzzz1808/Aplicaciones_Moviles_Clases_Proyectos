package ec.edu.uta.fisei.bookmanager.presentation.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;

import ec.edu.uta.fisei.bookmanager.R;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public final class BookAdapter extends ArrayAdapter<Book> {
    private final LayoutInflater inflater;

    public BookAdapter(@NonNull Context context, @NonNull List<Book> books) {
        super(context, R.layout.row_book, books);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.row_book, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Book book = getItem(position);
        if (book != null) {
            holder.code.setText(String.valueOf(book.getCode()));
            holder.author.setText(book.getAuthor());
            holder.description.setText(book.getDescription());
            holder.price.setText(String.format(Locale.getDefault(), "%.2f", book.getPrice()));
        }

        return convertView;
    }

    private static final class ViewHolder {
        private final TextView code;
        private final TextView author;
        private final TextView description;
        private final TextView price;

        private ViewHolder(View view) {
            code = view.findViewById(R.id.textViewBookCode);
            author = view.findViewById(R.id.textViewBookAuthor);
            description = view.findViewById(R.id.textViewBookDescription);
            price = view.findViewById(R.id.textViewBookPrice);
        }
    }
}
