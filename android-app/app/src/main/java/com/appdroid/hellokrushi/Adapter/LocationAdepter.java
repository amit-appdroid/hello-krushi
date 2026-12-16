package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Fragment.MainFragment;
import com.appdroid.hellokrushi.Holder.LocationHolder;
import com.appdroid.hellokrushi.R;
import com.kwabenaberko.openweathermaplib.model.common.Main;

import java.util.List;

public class LocationAdepter extends RecyclerView.Adapter<LocationAdepter.ViewHolder>{
    List<LocationHolder> list;
    Context context;

    public LocationAdepter(List<LocationHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       View view = LayoutInflater.from(context).inflate(R.layout.citys_item,parent,false);
       return new LocationAdepter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        LocationHolder locationHolder = list.get(position);
        holder.cityName.setText(locationHolder.getOriginalName()+","+locationHolder.getState()+","+locationHolder.getCountry());

        /*holder.cityName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainFragment.loadWetherForcast(locationHolder.getId());
                MainFragment.dialog.dismiss();
            }
        });*/

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView cityName;
        public ViewHolder(@NonNull View view) {
            super(view);
            cityName = view.findViewById(R.id.cityName);
        }
    }
}
