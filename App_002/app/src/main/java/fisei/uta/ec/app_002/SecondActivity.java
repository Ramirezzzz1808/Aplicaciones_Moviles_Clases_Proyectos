package fisei.uta.ec.app_002;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SecondActivity extends AppCompatActivity {

    private TextView textViewData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_second);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textViewData = findViewById(R.id.textViewData);

        // Obtener parámetros enviados desde MainActivity
        Bundle parameters = this.getIntent().getExtras();
        if (parameters != null) {
            String user = parameters.getString("userParameters", "");
            String password = parameters.getString("passwordParameter", "");
            textViewData.setText("Usuario: " + user + " | Password: " + password);
        }
    }

    // Acción para el botón Navegador Web
    public void buttonBrowserClic(View view) {
        String url = "https://www.google.com";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    // Acción para abrir la app de Google Maps centrado en Ecuador / UTA
    public void openGoogleMaps(View view) {
        // Coordenadas de la UTA en Ambato con la etiqueta de búsqueda
        Uri gmmIntentUri = Uri.parse("geo:-1.2692, -78.6253?q=Universidad+Técnica+de+Ambato");

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        // Verificar si existe la app de Google Maps instalada
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // Si el emulador no tiene la app instalada, lo abre en el navegador web
            Intent webMapIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=-1.2692,-78.6253"));
            startActivity(webMapIntent);
        }
    }

    public void openFourActivity(View view) {
        Intent intent = new Intent(this, FourActivity.class);
        startActivity(intent);
    }

}