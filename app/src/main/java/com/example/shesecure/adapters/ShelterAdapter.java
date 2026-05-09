package com.example.shesecure.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.shesecure.R;
import com.example.shesecure.model.Shelter;
import com.google.android.gms.maps.model.LatLng;
import java.util.List;

public class ShelterAdapter extends RecyclerView.Adapter<ShelterAdapter.ShelterViewHolder> {

    private final List<Shelter> shelters;
    private final Context context;

    public ShelterAdapter(List<Shelter> shelters, Context context) {
        this.shelters = shelters;
        this.context = context;
    }

    @NonNull
    @Override
    public ShelterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shelter, parent, false);
        return new ShelterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShelterViewHolder holder, int position) {
        Shelter shelter = shelters.get(position);
        holder.shelterNameTextView.setText(shelter.getName());
        holder.shelterTypeTextView.setText(shelter.getType());

        if (shelter.getDistance() > 0) {
            float distanceInKm = shelter.getDistance() / 1000;
            holder.shelterDistanceTextView.setText(String.format("%.2f km away", distanceInKm));
            holder.shelterDistanceTextView.setVisibility(View.VISIBLE);
        } else {
            holder.shelterDistanceTextView.setVisibility(View.GONE);
        }

        if (shelter.getLocation() != null) {
            holder.directionsButton.setVisibility(View.VISIBLE);
            holder.directionsButton.setOnClickListener(v -> {
                LatLng location = shelter.getLocation();
                Uri gmmIntentUri = Uri.parse("google.navigation:q=" + location.latitude + "," + location.longitude);
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                context.startActivity(mapIntent);
            });
        } else {
            holder.directionsButton.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(shelter.getContact())) {
            holder.shelterContactTextView.setText(shelter.getContact());
            holder.callButton.setVisibility(View.VISIBLE);
            holder.callButton.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + shelter.getContact()));
                context.startActivity(intent);
            });
        } else {
            holder.shelterContactTextView.setVisibility(View.GONE);
            holder.callButton.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return shelters.size();
    }

    static class ShelterViewHolder extends RecyclerView.ViewHolder {
        TextView shelterNameTextView;
        TextView shelterTypeTextView;
        TextView shelterDistanceTextView;
        TextView shelterContactTextView;
        Button directionsButton;
        Button callButton;

        public ShelterViewHolder(@NonNull View itemView) {
            super(itemView);
            shelterNameTextView = itemView.findViewById(R.id.shelter_name_text_view);
            shelterTypeTextView = itemView.findViewById(R.id.shelter_type_text_view);
            shelterDistanceTextView = itemView.findViewById(R.id.shelter_distance_text_view);
            shelterContactTextView = itemView.findViewById(R.id.shelter_contact_text_view);
            directionsButton = itemView.findViewById(R.id.directions_button);
            callButton = itemView.findViewById(R.id.call_button);
        }
    }
}
