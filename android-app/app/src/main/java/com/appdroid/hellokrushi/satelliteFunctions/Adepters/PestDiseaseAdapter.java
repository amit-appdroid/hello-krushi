package com.appdroid.hellokrushi.satelliteFunctions.Adepters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.PestDisease;

import java.util.List;

public class PestDiseaseAdapter extends RecyclerView.Adapter<PestDiseaseAdapter.ViewHolder> {

    private List<PestDisease> items;

    public PestDiseaseAdapter(List<PestDisease> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selling, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PestDisease item = items.get(position);
     ///   holder.textView.setText(item.getDiseaseName()); // Simplified example
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        ViewHolder(View view) {
            super(view);
        //    textView = view.findViewById(R.id.text_view);
        }
    }
}
