package com.appdroid.hellokrushi.satelliteFunctions.Adepters;


import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.DiseaseModel;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.squareup.picasso.Picasso;


import java.util.List;

public class DiseaseAdapter extends RecyclerView.Adapter<DiseaseAdapter.DiseaseViewHolder> {

    private List<DiseaseModel> diseases;
    String  TAG = "DiseaseAdapter";
    Context context;
    public DiseaseAdapter(List<DiseaseModel> diseases, Context context) {
        this.diseases = diseases;
        this.context =context;
    }

    @NonNull
    @Override
    public DiseaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.disease_item, parent, false);
        return new DiseaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiseaseViewHolder holder, int position) {
        DiseaseModel disease = diseases.get(position);
        holder.tvDiseaseName.setText(disease.getDiseaseName());
        holder.tvSymptoms.setText(disease.getSymptoms());

        if (disease.getDiseaseImgUrl() != null){
            Log.d(TAG, "onBindViewHolder: "+disease.getDiseaseImgUrl().size());
            if (disease.getDiseaseImgUrl().size()>0){
                Log.d(TAG, "onBindViewHolder: "+disease.getDiseaseImgUrl().get(0));

                Picasso.get().load(disease.getDiseaseImgUrl().get(0)).into(holder.image);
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
        return diseases.size();
    }

    static class DiseaseViewHolder extends RecyclerView.ViewHolder {
        TextView tvDiseaseName, tvSymptoms; // Add other fields
        ImageView image;
        public DiseaseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDiseaseName = itemView.findViewById(R.id.tvDiseaseName);
            tvSymptoms = itemView.findViewById(R.id.tvSymptomsDisease);
            // Initialize other views
            image = itemView.findViewById(R.id.image);
        }
    }
}

