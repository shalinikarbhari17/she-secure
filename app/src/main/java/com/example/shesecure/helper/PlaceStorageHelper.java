package com.example.shesecure.helper;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.shesecure.database.AppDatabase;
import com.example.shesecure.models.Place;

import java.util.List;

public class PlaceStorageHelper {

    public static void savePlaces(Context context, List<Place> places) {
        AppDatabase db = AppDatabase.getDatabase(context);
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.placeDao().deleteAll();
            db.placeDao().insertAll(places);
        });
    }

    public static LiveData<List<Place>> getPlaces(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        return db.placeDao().getAllPlaces();
    }

    public static void deleteAllPlaces(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        AppDatabase.databaseWriteExecutor.execute(db.placeDao()::deleteAll);
    }

    public static void addPlace(Context context, Place place) {
        AppDatabase db = AppDatabase.getDatabase(context);
        AppDatabase.databaseWriteExecutor.execute(() -> db.placeDao().insert(place));
    }

    public static void removePlace(Context context, Place place) {
        AppDatabase db = AppDatabase.getDatabase(context);
        AppDatabase.databaseWriteExecutor.execute(() -> db.placeDao().delete(place));
    }
}
