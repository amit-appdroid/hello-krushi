package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.ImageAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.DateUrlHolder;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class CropHealth extends AppCompatActivity {

    LineChart chart;
    List<Entry> entries;
    String TAG = "CropHealthTAG";
    String  FARM_ID ;
    Dialog loadingDialog;
    ImageView image, back;
    Button moreImages;
    List<DateUrlHolder> imagesList;
    ShimmerFrameLayout shimmerEffect;
    NestedScrollView nested;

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
        setContentView(R.layout.activity_crop_health);
        nested = findViewById(R.id.nested);

        back = findViewById(R.id.back);
        imagesList = new ArrayList<>();

        shimmerEffect = findViewById(R.id.shimmerEffect);
        shimmerEffect.startShimmer();

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.progress_dialog);
     //   loadingDialog.show();


        image = findViewById(R.id.image);
        moreImages = findViewById(R.id.moreImages);

        chart = findViewById(R.id.chart);
        entries = new ArrayList<>();

        FARM_ID =  getIntent().getStringExtra("farmId");
        Log.d(TAG, "onCreate: "+FARM_ID);
        fetchNDVIData();


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        moreImages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (imagesList != null){
                    if (imagesList.size()>0){
                        showFullScreenDialog(imagesList);
                    }
                }

            }
        });

    }

    private void showFullScreenDialog(List<DateUrlHolder> imagesList) {
        Dialog fullScreenDialog = new Dialog(this, android.R.style.Theme_Light_NoTitleBar_Fullscreen);
        fullScreenDialog.setContentView(R.layout.full_screen_image_dialog);
        ImageView close = fullScreenDialog.findViewById(R.id.close);
        RecyclerView recyclerView = fullScreenDialog.findViewById(R.id.imageRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new ImageAdapter(this, imagesList));
        fullScreenDialog.show();

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fullScreenDialog.dismiss();
            }
        });
    }


    public void fetchNDVIData() {
        String url = "https://micro.satyukt.com/api/info?key=7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=&farm_id="+FARM_ID;
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

                            List<DateUrlHolder> list = new ArrayList<>();

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject dateObj = response.getJSONObject(i);
                                long dateMillis = dateObj.getLong("Date");
                                Date date = new Date(dateMillis);
                                String formattedDate = sdf.format(date);

                                JSONObject zonalStatsObj = dateObj.getJSONObject("zonalStats");
                                String soilMoisture = zonalStatsObj.getString("ndvi");

                                JSONObject pngObject = dateObj.getJSONObject("png");
                                String imageUrl = pngObject.getString("ndvi");

                                if (!imageUrl.equals("None")) {
                                    imagesList.add(new DateUrlHolder(imageUrl, formattedDate));
                                }


                                if (!soilMoisture.equals("None")) {
                                    //  Log.d(TAG,"Date: " + formattedDate + " - Soil Moisture Value: " + soilMoisture);
                                    list.add(new DateUrlHolder(soilMoisture,formattedDate));


                                } else {
                                    // Log.d(TAG,"Date: " + formattedDate + " - No Soil Moisture data available for this date.");
                                }
                            }






                            for (DateUrlHolder holder : list) {
                                Log.d("HARSHA_SHARMA", "Unsorted date: " + holder.getDate());
                            }

                            // Sort the list by dates
                            sortDateUrlHolders(list);

                            for (DateUrlHolder holder : list) {
                                Log.d("HARSHA_SHARMA", "Sorted date: " + holder.getDate());
                            }

                            // Now display the chart with sorted data
                            fetchAndDisplayChart(list);



                            Collections.sort(imagesList, (o1, o2) -> o1.getDate().compareTo(o2.getDate()));
                            displayImages(imagesList); // Method to set up RecyclerView and Adapter



                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.d(TAG, "Exception: "+e.getLocalizedMessage());
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Log.d(TAG, "onErrorResponse: "+error.getMessage());
                System.out.println("Error retrieving data: " + error.getMessage());
            }
        });
        jsonArrayRequest.setRetryPolicy(policy);
        queue.add(jsonArrayRequest);
    }

    private void displayImages(List<DateUrlHolder> imagesList) {

        if (imagesList.size() != 0){
            Glide.with(CropHealth.this).load(imagesList.get(0).getUrl()).into(image);
            moreImages.setVisibility(View.VISIBLE);
        }

    }

    public void sortDateUrlHolders(List<DateUrlHolder> holders) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        Collections.sort(holders, (holder1, holder2) -> {
            try {
                Date date1 = sdf.parse(holder1.getDate());
                Date date2 = sdf.parse(holder2.getDate());
                return date1.compareTo(date2);
            } catch (ParseException e) {
                Log.e(TAG, "Parsing error in sortDateUrlHolders", e);
                return 0;
            }
        });

    }

    public void fetchAndDisplayChart(List<DateUrlHolder> dateUrlHolders) {
        RequestQueue queue = Volley.newRequestQueue(this);
        List<Entry> entries = new ArrayList<>(dateUrlHolders.size()); // Pre-size for number of data points
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);

        AtomicInteger completedRequests = new AtomicInteger(0); // Counter for completed requests

        for (int i = 0; i < dateUrlHolders.size(); i++) {
            DateUrlHolder holder = dateUrlHolders.get(i);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, holder.getUrl(),
                    response -> {
                        try {
                            JSONArray jsonArray = new JSONArray(response);
                            JSONObject jsonObject = jsonArray.getJSONObject(0);
                            float mean = Float.parseFloat(jsonObject.getString("mean"));

                            Date date = sdf.parse(holder.getDate());
                            long xValue = date.getTime();
                            synchronized (entries) {
                                entries.add(new Entry(xValue, mean)); // Synchronize addition to list
                            }
                            if (completedRequests.incrementAndGet() == dateUrlHolders.size()) {
                                updateChart(entries); // Update chart if all requests are completed
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error in response handling", e);
                        }
                    },
                    error -> {
                        Log.e(TAG, "Volley error", error);
                        if (completedRequests.incrementAndGet() == dateUrlHolders.size()) {
                            updateChart(entries); // Ensure chart is updated even if some requests fail
                        }
                    });
            queue.add(stringRequest);
        }
    }

    public void updateChart(List<Entry> entries) {
        Collections.sort(entries, (e1, e2) -> Float.compare(e1.getX(), e2.getX())); // Sort entries by X value

        LineDataSet smDataSet = new LineDataSet(entries, "NDVI");
        smDataSet.setColor(Color.BLUE);
        smDataSet.setValueTextColor(Color.BLACK);
        smDataSet.setCircleColor(Color.BLUE);
        smDataSet.setCircleRadius(3f);
        smDataSet.setLineWidth(2f);
        smDataSet.setValueTextSize(9f);
        smDataSet.setValueFormatter(new MyValueFormatter()); // Apply custom ValueFormatter

      /*  List<Entry> optimalEntries = new ArrayList<>();
        for (Entry entry : entries) {
            optimalEntries.add(new Entry(entry.getX(), 0.5f));
        }
        LineDataSet optimalDataSet = new LineDataSet(optimalEntries, "Optimal SM");
        optimalDataSet.setColor(Color.RED);
        optimalDataSet.setLineWidth(2f);
        optimalDataSet.setCircleColor(Color.RED);
        optimalDataSet.setCircleRadius(3f);
        optimalDataSet.setDrawCircles(true);
        optimalDataSet.setDrawValues(true);
        optimalDataSet.setValueTextColor(Color.RED);
        optimalDataSet.setValueTextSize(9f);
        optimalDataSet.setValueFormatter(new MyValueFormatter()); // Apply custom ValueFormatter


        optimalDataSet.setDrawFilled(true);
        optimalDataSet.setFillColor(Color.parseColor("#80FF0000")); // Semi-transparent red
        optimalDataSet.setFillAlpha(50); // Adjust the fill transparency*/

        LineData lineData = new LineData(smDataSet);

        runOnUiThread(() -> {
            chart.setData(lineData);

            XAxis xAxis = chart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date((long) value));
                }
            });
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setLabelRotationAngle(-45);

            YAxis leftAxis = chart.getAxisLeft();
            leftAxis.setAxisMinimum(0.0f);
            leftAxis.setAxisMaximum(1.0f);
            chart.getAxisRight().setEnabled(false);

            chart.invalidate(); // Refresh the chart to display the new data

            shimmerEffect.setVisibility(View.GONE);
            nested.setVisibility(View.VISIBLE);
            //loadingDialog.dismiss();
        });
    }
}