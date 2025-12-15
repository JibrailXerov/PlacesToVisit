package com.example.placestovisit.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.placestovisit.R;
import com.example.placestovisit.data.WeatherApi;
import com.example.placestovisit.data.WeatherResponse;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ViewPlaceActivity extends AppCompatActivity {

    private MapView mapView;
    private TextView weatherView;

    private static final String OPENWEATHER_API_KEY = "ab04fb666759cf2dae44f0909d110c3d";
    private static final String BASE_URL = "https://api.openweathermap.org/";

    // координаты
    private double lat = Double.NaN;
    private double lng = Double.NaN;
    private String placeName = "";

    private MapObjectCollection mapObjects;
    private PlacemarkMapObject placemark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.viewplace_activity);

        mapView = findViewById(R.id.mapView2);
        weatherView = findViewById(R.id.weatherView);

        // Получаем данные из Intent: ключи должны совпадать с тем, что кладут в ListtActivity
        placeName = getIntent().getStringExtra("place_name");
        String apiId = getIntent().getStringExtra("place_apiId"); // ожидаем "lat,lng"

        if (apiId == null || apiId.trim().isEmpty()) {
            Toast.makeText(this, "Координаты не переданы", Toast.LENGTH_LONG).show();
            weatherView.setText("Нет координат");
            // инициализируем mapObjects (чтобы не было NPE), но маркера не будет
            safeInitMapObjects();
            return;
        }

        // Парсим coords
        try {
            String[] parts = apiId.split(",");
            if (parts.length < 2) throw new IllegalArgumentException("Invalid coords");
            lat = Double.parseDouble(parts[0].trim());
            lng = Double.parseDouble(parts[1].trim());
        } catch (Exception e) {
            Toast.makeText(this, "Неверный формат координат: " + apiId, Toast.LENGTH_LONG).show();
            weatherView.setText("Неверные координаты");
            safeInitMapObjects();
            return;
        }

        // Инициализируем коллекцию объектов карты и ставим маркер + центрируем
        mapObjects = mapView.getMap().getMapObjects();
        Point point = new Point(lat, lng);

        mapObjects.clear();
        placemark = mapObjects.addPlacemark(point);

        // Центрируем камеру (без анимации) — так надёжнее
        mapView.getMap().move(new CameraPosition(point, 15.0f, 0.0f, 0.0f));

        // Пока показываем название/координаты в weatherView — потом заменим на температуру
        weatherView.setText(placeName != null && !placeName.isEmpty() ? placeName :
                String.format("Координаты: %.5f, %.5f", lat, lng));

        // Загружаем погоду, если есть ключ
        if (OPENWEATHER_API_KEY == null || OPENWEATHER_API_KEY.isEmpty() || OPENWEATHER_API_KEY.contains("ВАШ")) {
            // подсказка — если ключ не задан
            weatherView.setText("нет апи ключа");
        } else {
            loadWeather(lat, lng);
        }
    }

    private void safeInitMapObjects() {
        if (mapView != null) {
            try {
                mapObjects = mapView.getMap().getMapObjects();
            } catch (Exception ignored) { }
        }
    }

    private void loadWeather(double lat, double lon) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        WeatherApi api = retrofit.create(WeatherApi.class);

        // Вызов на 3 аргумента (lat, lon, apiKey) — если у тебя в WeatherApi другой сигнатуры, сообщи.
        Call<WeatherResponse> call = api.getWeather(lat, lon, OPENWEATHER_API_KEY);

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(@NonNull Call<WeatherResponse> call, @NonNull Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().main != null) {
                    float temp = response.body().main.temp;
                    float tempC;
                    // OpenWeather часто возвращает в K — если число > 200, конвертируем в °C
                    if (temp > 200.0f) tempC = temp - 273.15f;
                    else tempC = temp;
                    weatherView.setText(String.format("%.1f°C", tempC));
                } else {
                    weatherView.setText("Ошибка получения погоды");
                }
            }

            @Override
            public void onFailure(@NonNull Call<WeatherResponse> call, @NonNull Throwable t) {
                weatherView.setText("Ошибка сети: " + (t.getMessage() != null ? t.getMessage() : ""));
            }
        });
    }

    // --- MapKit lifecycle: MapKitFactory должен быть инициализирован в Application.onCreate() ---
    @Override
    protected void onStart() {
        super.onStart();
        try {
            MapKitFactory.getInstance().onStart();
        } catch (Exception ignored) { }
        if (mapView != null) mapView.onStart();
    }

    @Override
    protected void onStop() {
        if (mapView != null) mapView.onStop();
        try {
            MapKitFactory.getInstance().onStop();
        } catch (Exception ignored) { }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        // MapView cleanup (safe calls)
        try { if (mapView != null) mapView.onStop(); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
