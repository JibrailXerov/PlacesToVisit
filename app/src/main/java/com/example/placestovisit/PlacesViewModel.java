package com.example.placestovisit;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.placestovisit.data.*;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


public class PlacesViewModel extends ViewModel {

    private final Executor executor = Executors.newSingleThreadExecutor();
    private final PlaceDao placeDao;
    public PlacesViewModel(PlaceDao dao) {
        this.placeDao = dao;
    }

    public static class Factory implements ViewModelProvider.Factory {
        private final PlaceDao dao;
        public Factory(PlaceDao dao) { this.dao = dao; }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(PlacesViewModel.class)) {
                return (T) new PlacesViewModel(dao);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }

    public LiveData<Place> getPlaceById(long id) {
        return placeDao.getPlaceById(id);
    }

    // -------------------------
    // Добавление места
    public void addPlace(Place place) {
        executor.execute(() -> placeDao.insert(place));
    }

    // -------------------------
    // Обновление места
    public void updatePlace(Place place) {
        executor.execute(() -> placeDao.update(place));
    }

    // -------------------------
    // Удаление места по ID
    public void deletePlace(long id) {
        executor.execute(() -> placeDao.deleteById(id));
    }

    // -------------------------
    // Получение всех мест (LiveData — Room сам в фоне)
    public LiveData<List<Place>> getAllPlaces() {
        return placeDao.getAllPlaces();
    }

    // Получение всех мест без сортировки
    public LiveData<List<Place>> getAll() {
        return placeDao.getAllPlaces();
    }

    // -------------------------
    // Поиск по apiId (возвращает один объект)
    public void findByApiId(String apiId, Callback<Place> callback) {
        executor.execute(() -> {
            Place place = placeDao.findByApiId(apiId);
            callback.onResult(place);
        });
    }

    // -------------------------
    // Поиск по имени (возвращает LiveData — Room сам в фоне)
    public LiveData<List<Place>> findByName(String name) {
        return placeDao.findByName(name);
    }

    // -------------------------
    // Простенький callback интерфейс для поиска по apiId
    public interface Callback<T> {
        void onResult(T result);
    }
}
