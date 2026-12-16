package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Holder.WeatherHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;

import java.util.List;

public class WeatherAdapter extends RecyclerView.Adapter<WeatherAdapter.ViewHolder>  {

    Context context;
    List<WeatherHolder> list;

    public WeatherAdapter(Context context, List<WeatherHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.weather_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeatherHolder weatherHolder = list.get(position);
        holder.temperature.setText(weatherHolder.getTemp().substring(0,2) +"°C");
        String weather = weatherHolder.getDescription();
        Log.d("aaaaaaaaaa", "description :"+weatherHolder.getDescription());
        if (weather.contains("cloud")){
            Glide.with(context).load(R.drawable.weather).into(holder.weatherIcon);
            holder.description.setText(R.string.cloudy);
        }else if (weather.contains("clear") || weather.contains("sunny")){
            Glide.with(context).load(R.drawable.sunny).into(holder.weatherIcon);
            holder.description.setText(R.string.mostly_sunny);
        }else if (weather.contains("heavy")){
            Glide.with(context).load(R.drawable.thunderstorm).into(holder.weatherIcon);
            holder.description.setText(R.string.heavy_rain);
        }else if (weather.contains("rain")){
            Glide.with(context).load(R.drawable.drizzeling).into(holder.weatherIcon);
            holder.description.setText(R.string.light_sprinkles);
        }
        holder.minMaxTemperature.setText(context.getString(R.string.min)+weatherHolder.getMinTemp().substring(0,2)+"°C / "+context.getString(R.string.max)+weatherHolder.getMaxTemp().substring(0,2)+"°C");
        holder.wind.setText(weatherHolder.getWind()+"\nkm/hr");
        holder.humidity.setText(weatherHolder.getHumidity().substring(0,2)+"\ng/m3");
        holder.location.setText(weatherHolder.getTime()+context.getString(R.string.after));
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

        ImageView weatherIcon;
        TextView temperature, minMaxTemperature, description, wind, humidity, location;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            weatherIcon = itemView.findViewById(R.id.weatherIcon);
            temperature = itemView.findViewById(R.id.temperature);
            minMaxTemperature = itemView.findViewById(R.id.minMaxTemperature);
            description = itemView.findViewById(R.id.description);
            wind = itemView.findViewById(R.id.wind);
            humidity = itemView.findViewById(R.id.humidity);
            location = itemView.findViewById(R.id.location);
        }
    }
}
