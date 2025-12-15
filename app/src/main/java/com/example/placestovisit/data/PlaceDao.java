package com.example.placestovisit.data;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PlaceDao {

    @Query("SELECT * FROM places WHERE id = :id LIMIT 1")
    LiveData<Place> getPlaceById(long id);


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Place place);

    @Query("SELECT * FROM places ORDER BY name ASC")
    LiveData<List<Place>> getAllPlaces();

    @Query("SELECT * FROM places WHERE apiId = :apiId LIMIT 1")
    Place findByApiId(String apiId);

    @Query("DELETE FROM places WHERE id = :id")
    int deleteById(long id);

    @Update
    int update(Place place);

    @Query("SELECT * FROM places WHERE name = :name")
    LiveData<List<Place>> findByName(String name);

}
