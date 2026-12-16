package com.appdroid.hellokrushi.mahabhumi;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Holder.DistrictHolder;

import java.util.List;

public class DistrictAdapter extends RecyclerView.Adapter<DistrictAdapter.ViewHolder> {

    private final List<DistrictHolder> districts;
    private final OnDistrictClickListener listener;

    public interface OnDistrictClickListener {
        void onDistrictClick(String value);
    }

    public DistrictAdapter(List<DistrictHolder> districts, OnDistrictClickListener listener) {
        this.districts = districts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistrictHolder district = districts.get(position);


        holder.textView.setText(district.getName());
        holder.textView.setOnClickListener(v -> listener.onDistrictClick(district.getId()));
    }

    private String extractNumericValue(String input) {
        if (input == null) return "";
        // Remove all non-digit characters
        return input.replaceAll("[^0-9]", "");
    }

    @Override
    public int getItemCount() {
        return districts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(android.R.id.text1);
        }


    }
}
