// WeatherResponse.java
package com.example.placestovisit.data;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WeatherResponse {
    @SerializedName("main")
    public Main main;

    public class Main {
        @SerializedName("temp")
        public float temp; // температура в Кельвинах
    }
}
