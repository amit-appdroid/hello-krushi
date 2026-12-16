package com.appdroid.hellokrushi.satelliteFunctions;


import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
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
import com.facebook.shimmer.ShimmerFrameLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IrrigationData extends AppCompatActivity {
    String TAG = "IrrigationDataTAG";
    TableLayout tableLayout;
    FarmDetails farmDetails;
    Dialog loadingDialog;
    TextView tvMessage,date;
    String currentDate;
    ImageView back;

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
        setContentView(R.layout.activity_irrigation_data);

        nested = findViewById(R.id.nested);
        shimmerEffect = findViewById(R.id.shimmerEffect);

        back = findViewById(R.id.back);
        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.progress_dialog); // Make sure you have a layout `loading_dialog.xml` in your layouts
        loadingDialog.setCancelable(false); // Make it non-cancelable if you don't want users to cancel it

        tvMessage = findViewById(R.id.tvMessage);
        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");
        tableLayout = findViewById(R.id.tableIrrigation);

        date = findViewById(R.id.date);
         currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        date.setText("Date : "+currentDate);


        fetchIrrigationData();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

    }

    private void fetchIrrigationData() {

      //  loadingDialog.show(); // Show the loading dialog

        shimmerEffect.startShimmer();

        String url = "https://micro.satyukt.com/Irrigation/data?apikey=7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=&farmid="+farmDetails.getFarmId();
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response: " + response);
                        parseIrrigationData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        loadingDialog.dismiss(); // Show the loading dialog

                        shimmerEffect.setVisibility(View.GONE);
                        nested.setVisibility(View.VISIBLE);

                        Log.e(TAG, "Error: " + error.toString());
                    }
                });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }

    private void parseIrrigationData(String jsonResponse) {
        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);
            String irrigationDataUrl = jsonObject.getString("Irrigation_data");
            if (irrigationDataUrl == null || irrigationDataUrl.isEmpty()) {
                // Show the message and hide the table
                tvMessage.setText(R.string.corresponding_data_is_not_available);
                tvMessage.setVisibility(View.VISIBLE);
                tableLayout.setVisibility(View.GONE);
            } else {
                // Continue with existing logic to fetch detailed data
                fetchDetailedIrrigationData(irrigationDataUrl);
            }
        } catch (Exception e) {
            loadingDialog.dismiss(); // Show the loading dialog
            shimmerEffect.setVisibility(View.GONE);
            nested.setVisibility(View.VISIBLE);

            tvMessage.setText(R.string.corresponding_data_is_not_available);
            tvMessage.setVisibility(View.VISIBLE);
            tableLayout.setVisibility(View.GONE);
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
        }
    }

    private void fetchDetailedIrrigationData(String url) {

        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Detailed Response: " + response);
                        try {
                            updateTable(new JSONObject(response));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                      //  loadingDialog.dismiss(); // Show the loading dialog
                        shimmerEffect.setVisibility(View.GONE);
                        nested.setVisibility(View.VISIBLE);

                        Log.e(TAG, "Error: " + error.toString());
                    }
                });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }

    private void updateTable(JSONObject jsonObject) {

        try {
            JSONObject data = jsonObject.getJSONObject(currentDate); // Using fixed date for example
            addRowToTable("Surface", data.getJSONObject("Surface"));
            addRowToTable("Sprinkler", data.getJSONObject("Sprinkler"));
            addRowToTable("Drip", data.getJSONObject("Drip"));
//            loadingDialog.dismiss(); // Show the loading dialog

            shimmerEffect.setVisibility(View.GONE);
            nested.setVisibility(View.VISIBLE);


        } catch (Exception e) {
            // Error handling
            //loadingDialog.dismiss(); // Show the loading dialog
            tvMessage.setText("Error updating table");
            tvMessage.setVisibility(View.VISIBLE);
            tableLayout.setVisibility(View.GONE);


            shimmerEffect.setVisibility(View.GONE);
            nested.setVisibility(View.VISIBLE);


            Log.e(TAG, "Error updating table: " + e.getMessage());
        }
    }

    private void addRowToTable(String method, JSONObject data) throws JSONException {
        TableRow row = new TableRow(this);
        row.setBackgroundColor(getResources().getColor(R.color.backgroundHome));
        row.addView(createCell(method));
        row.addView(createCell(String.valueOf(data.getDouble("Gross_Irrig"))));
        row.addView(createCell(String.valueOf(data.getInt("Irrig_freq"))));

        tableLayout.addView(row);
    }

    private TextView createCell(String content) {
        TextView tv = new TextView(this);
        tv.setPadding(8, 8, 8, 8);
        tv.setText(content);
        return tv;
    }
}
