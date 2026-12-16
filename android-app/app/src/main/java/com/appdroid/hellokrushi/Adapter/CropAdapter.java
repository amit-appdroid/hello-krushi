package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.CropDetails;
import com.appdroid.hellokrushi.Holder.CropHolder;
import com.appdroid.hellokrushi.Holder.PikHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropAdapter.ViewHolder> {

    Context context;
    List<CropHolder> list;

    public CropAdapter(Context context, List<CropHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public CropAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.crop_item,parent,false);

        return new CropAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CropAdapter.ViewHolder holder, int position) {
        CropHolder cropHolder = list.get(position);
        holder.cropName.setText(cropHolder.getCropName());
        Glide.with(context).load(cropHolder.getCropImage()).into(holder.cropImage);

        holder.cropItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, CropDetails.class);
                i.putExtra("Crop",cropHolder);
                context.startActivity(i);

            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout cropItem;
        RoundedImageView cropImage;
        TextView cropName;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cropImage = itemView.findViewById(R.id.cropImage);
            cropName = itemView.findViewById(R.id.cropName);
            cropItem = itemView.findViewById(R.id.cropItem);
        }
    }
}
