package fisei.uta.ec.app_002;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import fisei.uta.ec.app_002.entities.Book;

public class BookAdapter extends ArrayAdapter<Book> {

    private Context context;
    private List<Book> bookList;

    public BookAdapter(@NonNull Context context, int resource,@NonNull List<Book> bookList){
        super(context,resource, bookList);
        // Configurar el contexto
        this.context=context;
        this.bookList=bookList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        //return super.getView(position, convertView, parent);
        if(convertView == null){
            convertView = LayoutInflater.from(context).inflate(R.layout.row_content, parent, false);
        }
        //recuperar la final actual del ListView
        Book book = bookList.get(position);

        //Crear variables auxilirares para obtener las referencias de los controles visuales
        TextView textViewCode = convertView.findViewById(R.id.textViewCode);
        TextView textViewAuthor = convertView.findViewById(R.id.textViewAuthor);
        TextView textViewDescription = convertView.findViewById(R.id.textViewDescription);
        TextView textViewPrice = convertView.findViewById(R.id.textViewPrice);

        //mostrar la fila actual en el layout personalizado
        textViewCode.setText(String.valueOf(book.getCode()));
        textViewAuthor.setText(book.getAuthor());
        textViewDescription.setText(book.getDescription());
        textViewPrice.setText(String.valueOf(book.getPrice()));

        return convertView;
    }

    @NonNull
    @Override
    public String toString(){
        return super.toString();
    }
}
