package com.example.flag_quiz;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private boolean isFirstLaunch = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Configurar la Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Establecer valores por defecto de SharedPreferences si es la primera vez
        PreferenceManager.setDefaultValues(this, R.xml.preferences, false);

        // Registrar escuchador para cambios en preferencias
        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(preferenceChangeListener);
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (isFirstLaunch) {
            MainActivityFragment quizFragment = (MainActivityFragment)
                    getSupportFragmentManager().findFragmentById(R.id.quizFragment);

            if (quizFragment != null) {
                SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
                quizFragment.updateGuessRows(preferences);
                quizFragment.updateRegions(preferences);
                quizFragment.resetQuiz();
            }
            isFirstLaunch = false;
        }
    }

    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener =
            new SharedPreferences.OnSharedPreferenceChangeListener() {
                @Override
                public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
                    MainActivityFragment quizFragment = (MainActivityFragment)
                            getSupportFragmentManager().findFragmentById(R.id.quizFragment);

                    if (quizFragment != null) {
                        if (key.equals("pref_numberOfChoices")) {
                            quizFragment.updateGuessRows(sharedPreferences);
                            quizFragment.resetQuiz();
                        } else if (key.equals("pref_regionsToInclude")) {
                            quizFragment.updateRegions(sharedPreferences);
                            quizFragment.resetQuiz();
                        }
                    }
                    Toast.makeText(MainActivity.this, "Configuración actualizada", Toast.LENGTH_SHORT).show();
                }
            };

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            android.content.Intent intent = new android.content.Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}