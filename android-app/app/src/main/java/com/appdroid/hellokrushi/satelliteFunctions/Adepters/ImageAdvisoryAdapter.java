package com.appdroid.hellokrushi.satelliteFunctions.Adepters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.ImageAdvisoryModel;
import com.bumptech.glide.Glide;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ImageAdvisoryAdapter extends RecyclerView.Adapter<ImageAdvisoryAdapter.ViewHolder> {
    private List<ImageAdvisoryModel> items;
    private Context context;

    public ImageAdvisoryAdapter(Context context, List<ImageAdvisoryModel> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.image_advisory_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ImageAdvisoryModel item = items.get(position);
        holder.cropName.setText(item.getCropName());
        holder.description.setText(item.getDescription());
        holder.diseaseName.setText(item.getDiseaseName());
        holder.diseaseSolution.setText(item.getDiseaseSolution());
        holder.nutrientDeficiency.setText(item.getNutrientDeficiency());
        holder.nutrientManagement.setText(item.getNutrientManagement());
        holder.pestName.setText(item.getPestName());
        holder.pestSolution.setText(item.getPestSolution());

        if (item.getImageURL() != null){

            Picasso.get().load(item.getImageURL()).into(holder.image);
        }else {
            holder.image.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView cropName, description, diseaseName, diseaseSolution, nutrientDeficiency, nutrientManagement, pestName, pestSolution;
        ImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cropName = itemView.findViewById(R.id.tvCropName);
            description = itemView.findViewById(R.id.tvDescription);
            diseaseName = itemView.findViewById(R.id.tvDiseaseName);
            diseaseSolution = itemView.findViewById(R.id.diseaseSolution);
            nutrientDeficiency = itemView.findViewById(R.id.tvNutrientDeficiency);
            nutrientManagement = itemView.findViewById(R.id.tvNutrientManagement);
            pestName = itemView.findViewById(R.id.tvPestName);
            pestSolution = itemView.findViewById(R.id.tvPestSolution);
            image = itemView.findViewById(R.id.image);
        }
    }
}
