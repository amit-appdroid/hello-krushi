package com.appdroid.hellokrushi.satelliteFunctions;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Adapter.WeatherAdapter;
import com.appdroid.hellokrushi.Holder.WeatherHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.WeatherModel;
import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ApiWeatherAdapter extends RecyclerView.Adapter<ApiWeatherAdapter.ViewHolder>  {

    Context context;
    List<WeatherModel> list;

    public ApiWeatherAdapter(Context context, List<WeatherModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.api_weather_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeatherModel weatherModel = list.get(position);

        holder.temperature.setText(weatherModel.getTemperature().get(0).toString().substring(0,2)+"°C");
        holder.minMaxTemperature.setText(weatherModel.getTemperature().get(1).toString().substring(0,2)+"°C");
        holder.description.setText(weatherModel.getThunderCategory());
        holder.wind.setText(weatherModel.getWindSpeed()+"m/s");
        holder.humidity.setText(weatherModel.getRelativeHumidity()+" %");

        long dateSec = Long.parseLong(weatherModel.getValidTimeUtc());
        Date date = new Date(dateSec * 1000);
        // Format the date
        SimpleDateFormat formatter = new SimpleDateFormat("dd, MMM yyyy", Locale.getDefault());
        String formattedDate = formatter.format(date);
        holder.location.setText(formattedDate);

        String weather = weatherModel.getThunderCategory();
        if (weather.contains("cloudy") || weather.contains("Cloudy")){
            Glide.with(context).load(R.drawable.weather).into(holder.weatherIcon);
        }else if (weather.contains("Clear") || weather.contains("clear")){
            Glide.with(context).load(R.drawable.sunny).into(holder.weatherIcon);
        }else if (weather.contains("heavy") || weather.contains("Heavy")){
            Glide.with(context).load(R.drawable.thunderstorm).into(holder.weatherIcon);
        }else if (weather.contains("overcast") || weather.contains("rain") || weather.contains("Overcast") || weather.contains("Rain")){
            Glide.with(context).load(R.drawable.drizzeling).into(holder.weatherIcon);
        }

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
