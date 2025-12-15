package com.example.placestovisit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.placestovisit.R;
import com.example.placestovisit.data.Place;
import com.example.placestovisit.data.PlaceDao;
import com.example.placestovisit.data.AppDatabase;
import com.example.placestovisit.PlacesViewModel;

public class ChangePlaceActivity extends AppCompatActivity {

    private EditText editTextName;
    private Button buttonSelectOnMap;
    private Button buttonSave;
    private Button buttonBack;

    private PlacesViewModel viewModel;
    private Place currentPlace;

    private ActivityResultLauncher<Intent> mapResultLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.changeplace_activity);

        editTextName = findViewById(R.id.editTextText);
        buttonSelectOnMap = findViewById(R.id.button2);
        buttonSave = findViewById(R.id.button3);
        buttonBack = findViewById(R.id.button4);

        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        PlaceDao placeDao = db.placeDao();
        PlacesViewModel.Factory factory = new PlacesViewModel.Factory(placeDao);
        viewModel = new ViewModelProvider(this, factory).get(PlacesViewModel.class);

        long placeId = getIntent().getLongExtra("place_id", -1);
        if (placeId != -1) {
            viewModel.getPlaceById(placeId).observe(this, place -> {
                if (place != null) {
                    currentPlace = place;
                    editTextName.setText(place.name);
                }
            });
        }

        mapResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        double lat = result.getData().getDoubleExtra("selected_lat", 0);
                        double lng = result.getData().getDoubleExtra("selected_lon", 0);
                        if (currentPlace != null) {
                            currentPlace.apiId = lat + "," + lng;
                            currentPlace.latitude = lat;
                            currentPlace.longitude = lng;
                        }
                        Toast.makeText(this, "Координаты обновлены", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        buttonSelectOnMap.setOnClickListener(v -> {
            if (currentPlace != null) {
                Intent intent = new Intent(ChangePlaceActivity.this, ChoseMapActivity.class);
                if (currentPlace.apiId != null) {
                    String[] parts = currentPlace.apiId.split(",");
                    if (parts.length == 2) {
                        try {
                            double lat = Double.parseDouble(parts[0]);
                            double lng = Double.parseDouble(parts[1]);
                            intent.putExtra("lat", lat);
                            intent.putExtra("lng", lng);
                        } catch (NumberFormatException ignored) {}
                    }
                }
                mapResultLauncher.launch(intent);
            } else {
                Toast.makeText(this, "Сначала загрузите место", Toast.LENGTH_SHORT).show();
            }
        });

        buttonSave.setOnClickListener(v -> {
            if (currentPlace != null) {
                currentPlace.name = editTextName.getText().toString().trim();
                viewModel.updatePlace(currentPlace);
                Toast.makeText(this, "Место обновлено", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        buttonBack.setOnClickListener(v -> finish());
    }
}
