package com.appdroid.hellokrushi.satelliteFunctions.Adepters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.bumptech.glide.Glide;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class FarmsListingAdapter extends RecyclerView.Adapter<FarmsListingAdapter.FarmViewHolder> {
    private List<Farm> farmList;
    private OnFarmClickListener onFarmClickListener;
    Context context;
    private int selectedItemPosition = 0;

    public FarmsListingAdapter(List<Farm> farmList, Context context) {
        this.farmList = farmList;
        this.context = context;
    }

    public void setOnFarmClickListener(OnFarmClickListener listener) {
        this.onFarmClickListener = listener;
    }

    @NonNull
    @Override
    public FarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.crop_item_for_sat, parent, false);
        return new FarmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FarmViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Farm farm = farmList.get(position);
        Glide.with(context).load(farm.getCropImage()).into(holder.img);

        // Update the visibility based on the selected position
        if (position == selectedItemPosition) {
            holder.imgBorder.setVisibility(View.VISIBLE);
        } else {
            holder.imgBorder.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (onFarmClickListener != null) {
                onFarmClickListener.onFarmClick(farm);
                int previousPosition = selectedItemPosition;
                selectedItemPosition = position;
                notifyItemChanged(previousPosition);
                notifyItemChanged(selectedItemPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return farmList.size();
    }

    public interface OnFarmClickListener {
        void onFarmClick(Farm farm);
    }

    class FarmViewHolder extends RecyclerView.ViewHolder {
        CircleImageView img;
        ImageView imgBorder;

        public FarmViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.img);
            imgBorder = itemView.findViewById(R.id.imgBorder);
        }
    }
}
