package com.example.shesecure.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.shesecure.helper.PlaceStorageHelper;
import com.example.shesecure.models.Place;
import java.util.List;

public class PlaceViewModel extends AndroidViewModel {
    private final LiveData<List<Place>> allPlaces;

    public PlaceViewModel(@NonNull Application application) {
        super(application);
        allPlaces = PlaceStorageHelper.getPlaces(application);
    }

    public LiveData<List<Place>> getAllPlaces() {
        return allPlaces;
    }

    public void deleteAllPlaces() {
        PlaceStorageHelper.deleteAllPlaces(getApplication());
    }

    public void addPlace(Place place) {
        PlaceStorageHelper.addPlace(getApplication(), place);
    }

    public void removePlace(Place place) {
        PlaceStorageHelper.removePlace(getApplication(), place);
    }
}
