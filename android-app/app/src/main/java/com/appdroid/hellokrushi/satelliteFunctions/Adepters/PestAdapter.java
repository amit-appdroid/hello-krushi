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
import com.appdroid.hellokrushi.satelliteFunctions.Holder.PestModel;
import com.bumptech.glide.Glide;
import com.squareup.picasso.Picasso;


import java.util.List;

public class PestAdapter extends RecyclerView.Adapter<PestAdapter.PestViewHolder> {

    private List<PestModel> pests;
    Context context;
    public PestAdapter(List<PestModel> pests, Context context) {
        this.context = context;

        this.pests = pests;
    }

    @NonNull
    @Override
    public PestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.pest_item, parent, false);
        return new PestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PestViewHolder holder, int position) {
        PestModel pest = pests.get(position);
        holder.tvPestName.setText(pest.getPestName());
        holder.tvSymptoms.setText(pest.getSymptoms());

        if (pest.getPestImgUrl() != null){
            if (pest.getPestImgUrl().size()>0){
                Picasso.get().load(pest.getPestImgUrl().get(0)).into(holder.image);
            }else {
                holder.image.setVisibility(View.GONE);
            }
        }else {
            holder.image.setVisibility(View.GONE);
        }


        // Set other fields similarly
    }

    @Override
    public int getItemCount() {
        return pests.size();
    }

    static class PestViewHolder extends RecyclerView.ViewHolder {
        TextView tvPestName, tvSymptoms; // Add other fields
        ImageView image;
        public PestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPestName = itemView.findViewById(R.id.tvPestName);
            tvSymptoms = itemView.findViewById(R.id.tvSymptoms);
            image = itemView.findViewById(R.id.image);
            // Initialize other views
        }
    }
}
