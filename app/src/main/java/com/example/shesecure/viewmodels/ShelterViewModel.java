package com.example.shesecure.viewmodels;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.shesecure.database.AppDatabase;
import com.example.shesecure.model.Shelter;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class ShelterViewModel extends AndroidViewModel {

    private static final String TAG = "ShelterViewModel";
    private MutableLiveData<List<Shelter>> shelterList;
    private final ExecutorService executorService;

    public ShelterViewModel(Application application) {
        super(application);
        executorService = AppDatabase.databaseWriteExecutor;
    }

    public LiveData<List<Shelter>> getShelters() {
        if (shelterList == null) {
            shelterList = new MutableLiveData<>();
            loadShelters();
        }
        return shelterList;
    }

    private void loadShelters() {
        executorService.execute(() -> {
            try {
                InputStream is = getApplication().getAssets().open("shelters.json");
                int size = is.available();
                byte[] buffer = new byte[size];
                int bytesRead = is.read(buffer);
                is.close();
                if (bytesRead > 0) {
                    String json = new String(buffer, StandardCharsets.UTF_8);
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<Shelter>>() {}.getType();
                    List<Shelter> shelters = gson.fromJson(json, listType);
                    if (shelters != null) {
                        shelterList.postValue(shelters);
                    } else {
                        Log.e(TAG, "Parsed shelters list is null. JSON might be malformed.");
                    }
                } else {
                    Log.e(TAG, "Failed to read shelters.json, file is empty.");
                }
            } catch (IOException | JsonParseException e) {
                Log.e(TAG, "Error loading or parsing shelters.json", e);
            }
        });
    }
}
