package com.example.mymroject;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class PlaceDetailActivity extends AppCompatActivity {

    private TextView weatherTemp;
    private TextView weatherStatus;
    private TextView weatherIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        // Link UI elements
        ImageView placeImage = findViewById(R.id.place_image);
        TextView placeName = findViewById(R.id.place_name);
        TextView placeType = findViewById(R.id.place_type);
        TextView placeDescription = findViewById(R.id.place_description);
        Button btnOpenLocation = findViewById(R.id.btn_open_location);

        weatherTemp = findViewById(R.id.weather_temp);
        weatherStatus = findViewById(R.id.weather_status);
        weatherIcon = findViewById(R.id.weather_icon);

        // Get data from MainActivity
        Intent intent = getIntent();

        String name = intent.getStringExtra("place_name");
        String type = intent.getStringExtra("place_type");
        String description = intent.getStringExtra("place_description");
        String imageUri = intent.getStringExtra("place_image"); // 🟢 صار String بدل int
        double lat = intent.getDoubleExtra("lat", 0.0);
        double lng = intent.getDoubleExtra("lng", 0.0);

        // Display place information
        placeName.setText(name != null ? name : "Unknown Place");
        placeType.setText(type != null ? type : "");
        placeDescription.setText(description != null ? description : "No description available.");

        // 🟢 عرض الصورة سواء كانت من الموارد أو من المعرض
        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                int resId = Integer.parseInt(imageUri); // إذا القيمة رقم (R.drawable)
                placeImage.setImageResource(resId);
            } catch (NumberFormatException e) {
                placeImage.setImageURI(Uri.parse(imageUri)); // إذا القيمة URI من المعرض
            }
        } else {
            placeImage.setImageResource(R.drawable.ic_launcher_foreground); // صورة افتراضية
        }

        // Load real-time weather based on location
        if (lat != 0.0 && lng != 0.0) {
            new LoadWeatherTask().execute(lat, lng);
        } else {
            showDefaultWeather();
        }

        // Open location in Google Maps
        btnOpenLocation.setOnClickListener(v -> {
            if (lat != 0.0 && lng != 0.0) {
                String geoUri = "geo:" + lat + "," + lng + "?q=" + lat + "," + lng;
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "No coordinates available for this place", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDefaultWeather() {
        if (weatherStatus != null) weatherStatus.setText("Weather unavailable");
        if (weatherTemp != null) weatherTemp.setText("--°C");
        if (weatherIcon != null) weatherIcon.setText("❓");
    }

    /**
     * Fetch real-time weather from Open-Meteo (Free API)
     */
    private class LoadWeatherTask extends AsyncTask<Double, Void, String> {

        @Override
        protected String doInBackground(Double... params) {
            double lat = params[0];
            double lng = params[1];

            try {
                String urlString = "https://api.open-meteo.com/v1/forecast?" +
                        "latitude=" + lat +
                        "&longitude=" + lng +
                        "&current=temperature_2m,weather_code" +
                        "&timezone=Asia/Muscat";

                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                return response.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String jsonResponse) {
            if (jsonResponse == null) {
                showDefaultWeather();
                return;
            }

            try {
                JSONObject json = new JSONObject(jsonResponse);
                JSONObject current = json.getJSONObject("current");

                double temp = current.getDouble("temperature_2m");
                int code = current.getInt("weather_code");

                // Update UI
                if (weatherTemp != null) weatherTemp.setText(temp + "°C");
                if (weatherStatus != null) weatherStatus.setText(getWeatherDescription(code));
                if (weatherIcon != null) weatherIcon.setText(getWeatherEmoji(code));

            } catch (Exception e) {
                e.printStackTrace();
                showDefaultWeather();
            }
        }

        private String getWeatherDescription(int code) {
            switch (code) {
                case 0: return "Clear sky";
                case 1: case 2: case 3: return "Partly cloudy";
                case 45: case 48: return "Fog";
                case 61: case 63: case 65: return "Rain";
                case 80: case 81: case 82: return "Rain showers";
                default: return "Cloudy";
            }
        }

        private String getWeatherEmoji(int code) {
            switch (code) {
                case 0: return "☀️";
                case 1: case 2: case 3: return "⛅";
                case 45: case 48: return "🌫️";
                case 61: case 63: case 65: return "🌧️";
                case 80: case 81: case 82: return "🌦️";
                default: return "☁️";
            }
        }
    }
}
