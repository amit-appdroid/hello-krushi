package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.WeatherModel;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WeatherFunctionality extends AppCompatActivity {
    String TAG = "WeatherActivityTAG";
    List<WeatherModel> weatherList;
    FarmDetails farmDetails;


    private RecyclerView weatherRecyclerView;
    LinearLayoutManager manager;
    ApiWeatherAdapter adapter;
    List<WeatherModel> upcomingList;

    private ImageView back, weatherIcon;
    private TextView day, thunder, temperature, narrative, wind, humidity;

    private Dialog progressDialog;
    private NestedScrollView nestedScrollView;

    ShimmerFrameLayout shimmerEffect;

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_weather_functionality);
        shimmerEffect = findViewById(R.id.shimmerEffect);

        findIds();
        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");
        weatherList = new ArrayList<>();
        fetchWeatherData();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void findIds() {
        back = findViewById(R.id.back);
        nestedScrollView = findViewById(R.id.nested);
        weatherIcon = findViewById(R.id.weatherIcon);
        day = findViewById(R.id.day);
        thunder = findViewById(R.id.thunder);
        temperature = findViewById(R.id.temprature);
        narrative = findViewById(R.id.narrative);
        wind = findViewById(R.id.wind);
        humidity = findViewById(R.id.humidity);
        weatherRecyclerView = findViewById(R.id.weatherRecyclerView);
        manager = new GridLayoutManager(this, 2);
        weatherRecyclerView.hasFixedSize();
        weatherRecyclerView.setLayoutManager(manager);

        progressDialog = new Dialog(WeatherFunctionality.this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCancelable(false);
        //progressDialog.show();

        shimmerEffect.startShimmer();

    }

    RequestQueue queue;

    private void fetchWeatherData() {
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);


        String url = "https://micro.satyukt.com/weather/data/daypart?key="+getString(R.string.apiKey)+"&farm_id="+farmDetails.getFarmId();
         queue = Volley.newRequestQueue(this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (isFinishing() || isDestroyed()) {
                    return; // Stop processing if the activity is no longer valid
                }

                parseWeatherData(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error fetching weather data: " + error.getMessage());
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (queue != null){
            queue.stop();
        }

    }

    private void parseWeatherData(String response) {
        try {
            JSONArray jsonArray = new JSONArray(response);
            List<WeatherModel> weatherList = new ArrayList<>();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String windSpeed = jsonObject.getString("WindSpeed");
                String cloudCover = jsonObject.getString("cloudCover");
                String narrative = jsonObject.getString("narrative");
                String precipChance = jsonObject.getString("precipChance");
                String precipType = jsonObject.getString("precipType");
                String qpf = jsonObject.getString("qpf");
                String relativeHumidity = jsonObject.getString("relativeHumidity");
                String sunriseTimeLocal = jsonObject.getString("sunriseTimeLocal");
                List<Double> temperature = parseTemperature(jsonObject.getString("temperature"));
                String thunderCategory = jsonObject.getString("thunderCategory");
                String validTimeUtc = jsonObject.getString("validTimeUtc");
                String windDirection = jsonObject.getString("windDirection");

                WeatherModel weather = new WeatherModel(windSpeed, cloudCover, narrative, precipChance, precipType, qpf,
                        relativeHumidity, sunriseTimeLocal, temperature, thunderCategory,
                        validTimeUtc, windDirection);
                weatherList.add(weather);
            }

            temperature.setText(weatherList.get(0).getTemperature().get(0).toString().substring(0,2)+"°C - "
                    +weatherList.get(0).getTemperature().get(1).toString().substring(0,2)+"°C");
            narrative.setText(weatherList.get(0).getNarrative());
            thunder.setText(weatherList.get(0).getThunderCategory());
            wind.setText(weatherList.get(0).getWindSpeed()+"m/s");
            humidity.setText(weatherList.get(0).getRelativeHumidity()+" %");

            String weather = weatherList.get(0).getThunderCategory();
            if (weather.contains("cloudy")){
                Glide.with(this).load(R.drawable.weather).into(weatherIcon);
            }else if (weather.contains("clear") || weather.contains("sunny")){
                Glide.with(this).load(R.drawable.sunny).into(weatherIcon);
            }else if (weather.contains("heavy")){
                Glide.with(this).load(R.drawable.thunderstorm).into(weatherIcon);
            }else if (weather.contains("overcast") || weather.contains("rain")){
                Glide.with(this).load(R.drawable.drizzeling).into(weatherIcon);
            }

            // Create a new list from the original one, excluding the first element
            upcomingList = new ArrayList<>(weatherList.subList(1, weatherList.size()));

            adapter = new ApiWeatherAdapter(this, upcomingList);
            weatherRecyclerView.setAdapter(adapter);

           // progressDialog.dismiss();
            shimmerEffect.setVisibility(View.GONE);
            nestedScrollView.setVisibility(View.VISIBLE);
            Log.d(TAG, "parseWeatherData: "+weatherList.size());

            // Update your UI here with the list of weather data
        } catch (JSONException e) {
            Log.d(TAG, "parseWeatherData: "+e.getLocalizedMessage());
            e.printStackTrace();
        }
    }

    private List<Double> parseTemperature(String temperatureJson) {
        // Assuming temperature is in the format "[min, max]"
        temperatureJson = temperatureJson.replace("[", "").replace("]", "");
        String[] temps = temperatureJson.split(", ");
        List<Double> temperatures = new ArrayList<>();
        for (String temp : temps) {
            temperatures.add(Double.parseDouble(temp.trim()));
        }
        return temperatures;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (queue != null) {
            queue.cancelAll("TAG"); // Use TAG to cancel specific requests if multiple are present
        }
    }




}