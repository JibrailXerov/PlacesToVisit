package com.example.placestovisit;

import android.app.Application;
import com.yandex.mapkit.MapKitFactory;

public class App extends Application {
    private static final String MAPKIT_API_KEY = "526514c0-02ba-4054-920d-852b255ab462";

    @Override
    public void onCreate() {
        super.onCreate();
        // обязательно setApiKey перед initialize
        MapKitFactory.setApiKey(MAPKIT_API_KEY.trim());
        MapKitFactory.initialize(this);
    }
}
