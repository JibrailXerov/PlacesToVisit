package com.example.placestovisit.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.placestovisit.PlacesAdapter;
import com.example.placestovisit.PlacesViewModel;
import com.example.placestovisit.R;
import com.example.placestovisit.data.AppDatabase;
import com.example.placestovisit.data.Place;
import com.example.placestovisit.data.PlaceDao;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class ListtActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton floatingActionButton;
    private PlacesAdapter adapter;
    private PlacesViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.listt);

        recyclerView = findViewById(R.id.recyclerView);
        floatingActionButton = findViewById(R.id.floatingActionButton_AddNew);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        PlaceDao placeDao = db.placeDao();

        PlacesViewModel.Factory factory = new PlacesViewModel.Factory(placeDao);
        viewModel = new ViewModelProvider(this, factory).get(PlacesViewModel.class);

        adapter = new PlacesAdapter(this, new ArrayList<>(), new PlacesAdapter.OnItemActionListener() {
            @Override
            public void onEdit(Place place, int position) {
                Intent i = new Intent(ListtActivity.this, ChangePlaceActivity.class);
                i.putExtra("place_id", place.id);
                startActivity(i);
            }

            @Override
            public void onShowOnMap(Place place, int position) {
                // Открываем экран просмотра места в приложении
                Intent i = new Intent(ListtActivity.this, ViewPlaceActivity.class);
                i.putExtra("place_name", place.name);
                i.putExtra("place_apiId", place.apiId); // "lat,lng" или null
                startActivity(i);
            }

            @Override
            public void onDelete(Place place, int position) {
                viewModel.deletePlace(place.id);
            }

            @Override
            public void onItemClick(Place place, int position) {
                // можно открыть детальный экран
            }
        });

        recyclerView.setAdapter(adapter);

        viewModel.getAllPlaces().observe(this, places -> adapter.updateList(places));

        floatingActionButton.setOnClickListener(v ->
                startActivity(new Intent(ListtActivity.this, AddNewPlaceActivity.class))
        );
    }
}
