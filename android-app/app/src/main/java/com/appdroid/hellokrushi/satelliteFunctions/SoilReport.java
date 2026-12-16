package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class SoilReport extends AppCompatActivity {

    String farmId;
    String apiKey;
    TextView btnViewPDF;
    TextView btnDownloadPDF;
    String  pdfUrl;

    Dialog progrssDialog;
    LinearLayout layout1;
    String TAG = "SoilReportTAG";
    ImageView back;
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

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_soil_report);

        back = findViewById(R.id.back);

        farmId = getIntent().getStringExtra("farmId");
        apiKey = getString(R.string.apiKey);
         btnViewPDF = findViewById(R.id.btnViewPDF);
         btnDownloadPDF = findViewById(R.id.btnDownloadPDF);
        layout1 = findViewById(R.id.layout1);
        layout1.setVisibility(View.GONE);

        progrssDialog = new Dialog(SoilReport.this);
        progrssDialog.setContentView(R.layout.progress_dialog);
        progrssDialog.setCancelable(false);
       // progrssDialog.show();


        shimmerEffect = findViewById(R.id.shimmerEffect);
        shimmerEffect.startShimmer();

        fetchSoilReport();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        btnViewPDF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pdfUrl != null) {
                    viewPdf(pdfUrl);
                } else {
                    Toast.makeText(SoilReport.this, "PDF URL not available.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDownloadPDF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pdfUrl != null) {
                    downloadPdf(pdfUrl);
                } else {
                    Toast.makeText(SoilReport.this, "PDF URL not available.", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    private void fetchSoilReport() {
        String url = "https://micro.satyukt.com/user/soilreport/pdf/" + farmId + "?key=" + apiKey;

        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "onResponse: "+response);
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            pdfUrl = jsonObject.getString("pdf"); // Assuming 'pdf' is the key for the PDF URL
                           // progrssDialog.dismiss();

                            shimmerEffect.setVisibility(View.GONE);
                            layout1.setVisibility(View.VISIBLE);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.d(TAG, "JSONException: "+e.getLocalizedMessage());
                            Toast.makeText(SoilReport.this, "Error parsing JSON", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                Toast.makeText(SoilReport.this, "Error fetching PDF URL: " + error.toString(), Toast.LENGTH_SHORT).show();
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }

    private void viewPdf(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.parse(url), "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        startActivity(Intent.createChooser(intent, "Open PDF"));
    }

    private void downloadPdf(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }

}