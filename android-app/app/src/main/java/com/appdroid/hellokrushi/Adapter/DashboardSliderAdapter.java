package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Holder.SliderHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;

import java.util.List;

public class DashboardSliderAdapter extends RecyclerView.Adapter<DashboardSliderAdapter.ViewHolder>{
    Context context;
    List<SliderHolder> list;

    public DashboardSliderAdapter(Context context, List<SliderHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.dash_slider_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SliderHolder newsHolder = list.get(position);
       // Glide.with(context).load(newsHolder.getSliderImage()).into(holder.slide);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView slide;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            slide = itemView.findViewById(R.id.slideImage);
        }
    }
}
