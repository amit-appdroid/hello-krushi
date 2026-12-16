package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.RetryPolicy;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropCalendarEvent;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CropCalender extends AppCompatActivity {
    FarmDetails farmDetails;
    String TAG = "CropCalenderTAG";
    TextView tvCropCalendarDetails,dateRange;
    ImageView btnNext, btnPrevious, back;
    int currentStartDay, currentEndDay;

    Dialog loadingDialog;
    TextView tvTodayDate;
    String localeName;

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
        localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_crop_calender);

        back = findViewById(R.id.back);
        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");
        tvCropCalendarDetails = findViewById(R.id.tvCropCalendarDetails);
        dateRange = findViewById(R.id.dateRange);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.progress_dialog); // Make sure you have a layout `loading_dialog.xml` in your layouts
        loadingDialog.setCancelable(true); // Make it non-cancelable if you don't want users to cancel it

        // Find the today date TextView
        tvTodayDate = findViewById(R.id.todayDate);
        tvTodayDate.setText(getCurrentDate()); // Set the current date

        if (farmDetails != null) {
            Log.d(TAG, "crop age: " + farmDetails.getCropAge());
            Log.d(TAG, "crop type: " + farmDetails.getCropType());
            fetchCropCalendar(farmDetails.getFarmId(), farmDetails.getCropAge()); // Start from initial range start day or default
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        currentEndDay = farmDetails.getCropAge();
        currentStartDay = farmDetails.getCropAge();

        btnNext.setOnClickListener(v -> {
            // Proceed to the next day after the current range and fetch new data
            dateRange.setText((currentEndDay+1)+getString(R.string.day_of_showing));

            fetchCropCalendar(farmDetails.getFarmId(), currentEndDay + 1);
        });

        btnPrevious.setOnClickListener(v -> {
            // Go back to the day before the current range and fetch new data, ensure it doesn't go below initial sowing date
            dateRange.setText((currentEndDay-1)+getString(R.string.day_of_showing));
            if (currentStartDay >= 1) {
                fetchCropCalendar(farmDetails.getFarmId(), currentStartDay - 1);
            }
        });

    }

    private String getCurrentDate() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()) + " (TODAY)";
    }

    private void fetchCropCalendar(String farmId, int sowingDay) {

        Log.d(TAG, "fetchCropCalendar: "+sowingDay);
        loadingDialog.show(); // Show the loading dialog
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);


        String url ;

        if (localeName.equals("en")){
            url = "https://micro.satyukt.com/display/crop/calender/v2?key=7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=&farm_id="
                    + farmId + "&sowing_date="+sowingDay+"&crop="+farmDetails.getCropType()+"&lang=en";

        }else {
            url = "https://micro.satyukt.com/display/crop/calender/v2?key=7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=&farm_id="
                    + farmId + "&sowing_date="+sowingDay+"&crop="+farmDetails.getCropType()+"&lang=mr";

        }


        // Use Volley to fetch data and update UI
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {

                    Log.d(TAG, "fetchCropCalendar: "+response);
                    parseCropCalendarResponse(response,sowingDay);

                },
                error -> {
                    Log.e(TAG, "Volley error", error);
                    loadingDialog.dismiss();
                    Toast.makeText(CropCalender.this, "Error fetching crop calendar data", Toast.LENGTH_SHORT).show();
                });

        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }

    private void parseCropCalendarResponse(String jsonResponse, int sowingDay) {
        try {
            JSONArray jsonArray = new JSONArray(jsonResponse);
            if (jsonArray.length() > 0) {
                JSONObject jsonObject = jsonArray.getJSONObject(0); // Assuming only one event at a time

                String range = jsonObject.getString("Range");
                String recommended = jsonObject.getString("Recommended").replaceAll("\r\n", " "); // Clean new lines
                String status = jsonObject.getString("status");

                // Parse the range to get the next or previous sowing date
                parseRange(range);

                // Create a new CropCalendarEvent instance
                CropCalendarEvent event = new CropCalendarEvent();
                event.setRange(range);
                event.setRecommended(recommended);
                event.setStatus(status);

                // Display or use your event data
                displayCropCalendarEvent(event);
            }
        } catch (JSONException e) {
            loadingDialog.dismiss();
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
            tvCropCalendarDetails.setText(R.string.no_advisory_is_available_for_this_crop);
            currentStartDay = sowingDay;
            currentEndDay = sowingDay;
        }
    }

    private void displayCropCalendarEvent(CropCalendarEvent event) {
        // Here, update your UI elements or store the event for further use
        Log.d(TAG, "Event Range: " + event.getRange());
        Log.d(TAG, "Recommendations: " + event.getRecommended());


        if (event.getRange().equals("0")){
            dateRange.setText(R.string.showing_today);
        }else {
            dateRange.setText(event.getRange()+getString(R.string.days_of_showing));
        }
        tvCropCalendarDetails.setText(event.getRecommended());

        loadingDialog.dismiss();
    }

    private void parseRange(String range) {
        String[] parts = range.split("-");
        if (parts.length == 2) {
            try {
                currentStartDay = Integer.parseInt(parts[0].trim());
                currentEndDay = Integer.parseInt(parts[1].trim());

                // Update button states based on the new range


                // Log the parsed range for debugging
                Log.d(TAG, "Parsed range: Start = " + currentStartDay + ", End = " + currentEndDay);
            } catch (NumberFormatException e) {
                Log.e(TAG, "Error parsing range", e);
                currentEndDay = Integer.parseInt(range);
                currentStartDay = Integer.parseInt(range);
            }
        } else {
            Log.e(TAG, "Range format error");
        }
    }



}