package com.example.placestovisit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.placestovisit.R;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.InputListener;
import com.yandex.mapkit.map.Map;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;

public class ChoseMapActivity extends AppCompatActivity {

    private MapView mapView;
    private Button addpointButton;
    private Button backButton;

    private Point selectedPoint = null;
    private PlacemarkMapObject marker = null;
    private MapObjectCollection mapObjects;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);


        setContentView(R.layout.chosemap_activity);

        mapView = findViewById(R.id.mapView);
        addpointButton = findViewById(R.id.addpoint_button);
        backButton = findViewById(R.id.back_button);

        if (mapView == null) {
            Toast.makeText(this, "Ошибка: mapView == null (проверь id в XML)", Toast.LENGTH_LONG).show();
            return;
        }

        mapObjects = mapView.getMap().getMapObjects();

        mapView.getMap().addInputListener(new InputListener() {
            @Override
            public void onMapTap(Map map, Point point) {
                selectedPoint = point;
                mapObjects.clear();
                marker = mapObjects.addPlacemark(point);
                Toast.makeText(ChoseMapActivity.this,
                        "Выбрано: " + point.getLatitude() + ", " + point.getLongitude(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onMapLongTap(Map map, Point point) { }
        });

        addpointButton.setOnClickListener(v -> {
            if (selectedPoint == null) {
                Toast.makeText(ChoseMapActivity.this, "Сначала тапни по карте, чтобы выбрать точку", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent result = new Intent();
            result.putExtra("selected_lat", selectedPoint.getLatitude());
            result.putExtra("selected_lon", selectedPoint.getLongitude());
            setResult(RESULT_OK, result);
            finish();
        });

        backButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        MapKitFactory.getInstance().onStart(); // старт MapKit instance
        mapView.onStart();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        MapKitFactory.getInstance().onStop();
        super.onStop();
    }
}
