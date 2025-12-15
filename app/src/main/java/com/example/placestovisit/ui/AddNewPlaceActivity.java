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

import com.example.placestovisit.PlacesViewModel;
import com.example.placestovisit.R;
import com.example.placestovisit.data.AppDatabase;
import com.example.placestovisit.data.Place;
import com.example.placestovisit.data.PlaceDao;

public class AddNewPlaceActivity extends AppCompatActivity {

    private EditText editTextName;
    private Button btnChooseOnMap;
    private Button btnAddPlace;
    private Button btnBack;

    private double selectedLat = 0.0;
    private double selectedLon = 0.0;
    private boolean coordsChosen = false;

    private PlacesViewModel viewModel;

    // Лаунчер для получения координат из ChoseMapActivity
    private ActivityResultLauncher<Intent> chooseMapLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.addnewplace_activity);

        // --- Инициализация View ---
        editTextName = findViewById(R.id.editTextText);
        btnChooseOnMap = findViewById(R.id.button2);
        btnAddPlace = findViewById(R.id.button3);
        btnBack = findViewById(R.id.button4);

        // Проверки на случай, если id в layout другие — чтобы не падало NPE
        if (editTextName == null || btnChooseOnMap == null || btnAddPlace == null || btnBack == null) {
            Toast.makeText(this, "Ошибка layout: проверь addnewplace_activity.xml и id элементов", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- ViewModel ---
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        PlaceDao placeDao = db.placeDao();
        PlacesViewModel.Factory factory = new PlacesViewModel.Factory(placeDao);
        viewModel = new ViewModelProvider(this, factory).get(PlacesViewModel.class);

        // --- Регистрация лаунчера (делаем это в onCreate чтобы не было проблем) ---
        chooseMapLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        // Ожидаем extras "selected_lat" и "selected_lon" (как у ChoseMapActivity)
                        selectedLat = result.getData().getDoubleExtra("selected_lat", 0.0);
                        selectedLon = result.getData().getDoubleExtra("selected_lon", 0.0);
                        coordsChosen = true;
                        // Подсказка для пользователя
                        Toast.makeText(AddNewPlaceActivity.this,
                                "Координаты выбраны: " + selectedLat + ", " + selectedLon,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        // если выбрали отмену — не ломаемся
                        // можно показать подсказку, но не обязательно
                    }
                }
        );

        // --- Обработчики кнопок ---
        btnBack.setOnClickListener(v -> finish());

        btnChooseOnMap.setOnClickListener(v -> {
            // Открываем ChoseMapActivity, ожидаем результат
            Intent i = new Intent(AddNewPlaceActivity.this, ChoseMapActivity.class);

            // можно передать стартовые координаты (если нужно) — не обязательно
            if (coordsChosen) {
                i.putExtra("lat", selectedLat);
                i.putExtra("lng", selectedLon);
            }

            chooseMapLauncher.launch(i);
        });

        btnAddPlace.setOnClickListener(v -> {
            String name = editTextName.getText() == null ? "" : editTextName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите название места", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!coordsChosen) {
                Toast.makeText(this, "Выберите координаты на карте", Toast.LENGTH_SHORT).show();
                return;
            }

            // ВНИМАНИЕ: храним координаты в apiId в формате "lat,lng" — это важно
            String apiId = selectedLat + "," + selectedLon;
            // Создаём объект Place. Конструктор у тебя используется так: Place(apiId, name, lat, lon)
            Place place = new Place(apiId, name, selectedLat, selectedLon);

            // Сохраняем через ViewModel (она сделает это в фоне)
            viewModel.addPlace(place);

            Toast.makeText(this, "Место добавлено", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
