package com.example.shesecure.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shesecure.R;
import com.example.shesecure.models.Complaint;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {

    private List<Complaint> complaints;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public ComplaintAdapter(List<Complaint> complaints) {
        this.complaints = complaints;
    }

    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complaint, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        Complaint complaint = complaints.get(position);
        holder.titleTextView.setText(complaint.getTitle());
        holder.descriptionTextView.setText(complaint.getDescription());
        holder.statusTextView.setText(complaint.getStatus());

        if (complaint.getDateTime() != null) {
            holder.dateTextView.setText(dateFormat.format(complaint.getDateTime()));
            holder.timeTextView.setText(timeFormat.format(complaint.getDateTime()));
        } else {
            holder.dateTextView.setText("N/A");
            holder.timeTextView.setText("N/A");
        }

        if (complaint.getAdminMessage() != null && !complaint.getAdminMessage().isEmpty()) {
            holder.adminMessageTextView.setText("Admin Note: " + complaint.getAdminMessage());
            holder.adminMessageTextView.setVisibility(View.VISIBLE);
        } else {
            holder.adminMessageTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return complaints.size();
    }

    static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView descriptionTextView;
        TextView statusTextView;
        TextView dateTextView;
        TextView timeTextView;
        TextView adminMessageTextView;

        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.complaint_title_text_view);
            descriptionTextView = itemView.findViewById(R.id.complaint_description_text_view);
            statusTextView = itemView.findViewById(R.id.tvComplaintStatus);
            dateTextView = itemView.findViewById(R.id.tv_complaint_date);
            timeTextView = itemView.findViewById(R.id.tv_complaint_time);
            adminMessageTextView = itemView.findViewById(R.id.tvAdminMessage);
        }
    }
}
