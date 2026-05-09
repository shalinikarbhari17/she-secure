package com.example.shesecure.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.shesecure.R;
import com.example.shesecure.models.Place;
import com.example.shesecure.viewmodels.PlaceViewModel;

import java.util.ArrayList;
import java.util.List;

public class ListFragment extends Fragment {

    private ArrayAdapter<String> adapter;
    private PlaceViewModel placeViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ListView listView = view.findViewById(R.id.list_view);
        Button clearButton = view.findViewById(R.id.clear_button);

        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, new ArrayList<>());
        listView.setAdapter(adapter);

        placeViewModel = new ViewModelProvider(this).get(PlaceViewModel.class);
        placeViewModel.getAllPlaces().observe(getViewLifecycleOwner(), this::updateUI);

        clearButton.setOnClickListener(v -> placeViewModel.deleteAllPlaces());
    }

    private void updateUI(List<Place> placeList) {
        if (placeList == null) {
            return;
        }
        List<String> placeNames = new ArrayList<>();
        for (Place place : placeList) {
            placeNames.add(place.getName());
        }

        adapter.clear();
        adapter.addAll(placeNames);
        adapter.notifyDataSetChanged();
    }
}
