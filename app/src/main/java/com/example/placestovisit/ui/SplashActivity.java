package com.example.placestovisit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.placestovisit.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.splash_activity);


        View rootView = findViewById(android.R.id.content);


        rootView.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListtActivity.class);
            startActivity(intent);
        });


    }
}