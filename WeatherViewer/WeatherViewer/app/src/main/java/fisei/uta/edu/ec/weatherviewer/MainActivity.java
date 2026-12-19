package fisei.uta.edu.ec.weatherviewer;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private final List<Weather> weatherList = new ArrayList<>();
    private WeatherArrayAdapter weatherArrayAdapter;
    private ListView weatherListView;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        weatherListView = findViewById(R.id.weatherListView);
        weatherArrayAdapter = new WeatherArrayAdapter(this, weatherList);
        weatherListView.setAdapter(weatherArrayAdapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> {
            EditText locationEditText = findViewById(R.id.locationEditText);
            URL url = createURL(locationEditText.getText().toString());

            if (url != null) {
                dismissKeyboard(locationEditText);
                getWeather(url);
            } else {
                Snackbar.make(findViewById(R.id.coordinatorLayout),
                        R.string.invalid_url, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void dismissKeyboard(View view) {
        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private URL createURL(String city) {
        String apiKey = getString(R.string.api_key);
        String baseUrl = getString(R.string.web_service_url);
        try {
            String urlString = baseUrl +
                    URLEncoder.encode(city, StandardCharsets.UTF_8.toString()) +
                    "&units=imperial&APPID=" + apiKey;
            return new URL(urlString);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Reemplaza al AsyncTask GetWeatherTask del libro
    private void getWeather(URL url) {
        executor.execute(() -> {
            HttpURLConnection connection = null;
            JSONObject result = null;

            try {
                connection = (HttpURLConnection) url.openConnection();
                int response = connection.getResponseCode();

                if (response == HttpURLConnection.HTTP_OK) {
                    StringBuilder builder = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            builder.append(line);
                        }
                    }
                    result = new JSONObject(builder.toString());
                } else {
                    mainHandler.post(() -> Snackbar.make(
                            findViewById(R.id.coordinatorLayout),
                            R.string.connect_error, Snackbar.LENGTH_LONG).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> Snackbar.make(
                        findViewById(R.id.coordinatorLayout),
                        R.string.connect_error, Snackbar.LENGTH_LONG).show());
            } finally {
                if (connection != null) connection.disconnect();
            }

            final JSONObject weather = result;
            if (weather != null) {
                mainHandler.post(() -> {
                    convertJSONtoArrayList(weather);
                    weatherArrayAdapter.notifyDataSetChanged();
                    weatherListView.smoothScrollToPosition(0);
                });
            }
        });
    }

    // Adaptado al endpoint gratuito "5 day / 3 hour forecast"
    private void convertJSONtoArrayList(JSONObject forecast) {
        weatherList.clear();

        try {
            JSONArray list = forecast.getJSONArray("list");

            for (int i = 0; i < list.length(); ++i) {
                JSONObject entry = list.getJSONObject(i);

                // Este endpoint da datos cada 3 horas (40 entradas para 5 días).
                // Nos quedamos solo con la lectura del mediodía de cada día
                // para tener "un elemento por día", como en el libro original.
                String dtText = entry.getString("dt_txt");
                if (!dtText.contains("12:00:00")) {
                    continue;
                }

                // "main" reemplaza a "temp" del endpoint antiguo
                JSONObject main = entry.getJSONObject("main");
                JSONObject weather = entry.getJSONArray("weather").getJSONObject(0);

                weatherList.add(new Weather(
                        entry.getLong("dt"),
                        main.getDouble("temp_min"),
                        main.getDouble("temp_max"),
                        main.getDouble("humidity"),
                        weather.getString("description"),
                        weather.getString("icon")));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}