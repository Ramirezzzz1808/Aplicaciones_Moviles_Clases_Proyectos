package fisei.uta.edu.ec.android_app_003;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Button buttonClose;
    //private EditText et1;
    private EditText editTextUser;
    //private EditText et2;
    private  EditText editTextPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //********************************************************
        // Obtener las referencias de los controles de XML (GUI)
        buttonClose = this.findViewById(R.id.buttonClose);

        //et1 =  (EditText) findViewById(R.id.editTextUser);//Editable
        //et2 = findViewById(R.id.editTextPassword);
        editTextUser =  (EditText) findViewById(R.id.editTextUser);//Editable
        editTextPassword = findViewById(R.id.editTextPassword);

        //********************************************************
        // Listeners para los controles (Views)
        buttonClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                //Toast.makeText(getApplicationContext(), "Cerrar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // método para asociar aún evento
    public  void buttonCloseClic(View view) {
        //this.finish();
        finish();
    }
    public void buttonOkClic (View view) {
        String user = editTextUser.getText().toString();
        String password = editTextPassword.getText().toString();

        if (user.equals("user") && password.equals("user")) {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class );

            // pasar parámetro al activity
            intent.putExtra("userParameter", user);
            intent.putExtra("passwordParameter", password);

            this.startActivity(intent);
        }
        else {
            Toast.makeText(this,
                    "Usuario y/o clave incorrectos", Toast.LENGTH_SHORT).show();
        }
    }
}