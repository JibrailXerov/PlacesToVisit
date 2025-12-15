package com.example.placestovisit.data;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "places")
public class Place {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String apiId;

    @NonNull
    public String name;

    public double latitude;
    public double longitude;

    public Place(@NonNull String apiId, @NonNull String name, double latitude, double longitude) {
        this.apiId = apiId;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
