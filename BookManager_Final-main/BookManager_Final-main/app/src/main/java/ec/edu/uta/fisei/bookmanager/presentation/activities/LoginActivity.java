package ec.edu.uta.fisei.bookmanager.presentation.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import dagger.hilt.android.AndroidEntryPoint;
import ec.edu.uta.fisei.bookmanager.R;

@AndroidEntryPoint
public class LoginActivity extends AppCompatActivity {
    private static final String DEMO_USERNAME = "user";
    private static final String DEMO_PASSWORD = "user";
    public static final String EXTRA_USERNAME = "ec.edu.uta.fisei.bookmanager.USERNAME";

    private EditText editTextUsername;
    private EditText editTextPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        applySystemBarInsets();
        bindViews();
        configureActions();
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void bindViews() {
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
    }

    private void configureActions() {
        Button buttonLogin = findViewById(R.id.buttonLogin);
        Button buttonClose = findViewById(R.id.buttonClose);

        buttonLogin.setOnClickListener(view -> login());
        buttonClose.setOnClickListener(view -> finish());
    }

    private void login() {
        String username = editTextUsername.getText().toString().trim();
        String password = editTextPassword.getText().toString();

        if (!DEMO_USERNAME.equals(username) || !DEMO_PASSWORD.equals(password)) {
            Toast.makeText(this, R.string.message_invalid_credentials, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, BookManagementActivity.class);
        intent.putExtra(EXTRA_USERNAME, username);
        startActivity(intent);
    }
}
