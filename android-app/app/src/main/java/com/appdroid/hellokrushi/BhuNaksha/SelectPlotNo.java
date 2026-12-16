package com.appdroid.hellokrushi.BhuNaksha;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;

import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.BajarbhavDataPack.BajarBhavData;
import com.appdroid.hellokrushi.BhuNaksha.Adepters.PlotNoAdepterForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Holders.DistrictHolder;
import com.appdroid.hellokrushi.BhuNaksha.Holders.GaavHolderForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Holders.TalukaHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.FinalResultActivity;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SelectPlotNo extends AppCompatActivity {
    private static final String TAG = "SelectPlotNo";
    public static  DistrictHolder districtHolder;
    public static  TalukaHolder talukaHolder;
    public static GaavHolderForBhuNaksha villageHolder;
    public static String flag;

    Dialog progressDialog;
    RecyclerView recyclerView;
    List<String> list;
    PlotNoAdepterForBhuNaksha adepter;
    String websiteCookie;
    public static void getFinalResult(String plotNo, Context context) {


        String link = "https://mahabhunakasha.mahabhumi.gov.in/bhunaksha/ScalarDatahandler?OP=5&state=27&levels="+flag+","+districtHolder.getValue().replace("A","")+","+talukaHolder.getCode()+","+villageHolder.getCode()+",VM,null,&plotno="+plotNo;

        StringRequest stringRequest = new StringRequest(com.android.volley.Request.Method.GET, link, new com.android.volley.Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.d(TAG, "onResponse: "+response.trim());
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    Log.d(TAG, "onResponse: "+jsonObject.getString("plotInfoLinks"));

                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.d(TAG, "onResponse:ERRE "+e.getLocalizedMessage());
                }
            }
        }, new com.android.volley.Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
            }
        });

        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(stringRequest);



    }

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

        setContentView(R.layout.activity_select_plot_no);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();

        Intent intent = getIntent();
        districtHolder = (DistrictHolder) intent.getSerializableExtra("districtHolder");
        talukaHolder = (TalukaHolder) intent.getSerializableExtra("talukaHolder");
        villageHolder = (GaavHolderForBhuNaksha) intent.getSerializableExtra("villageHolder");
        flag = intent.getStringExtra("flag");
        websiteCookie = getIntent().getStringExtra("websiteCookie");

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();
        recyclerView.setLayoutManager(new LinearLayoutManager(this){
            @Override
            public void onLayoutCompleted(RecyclerView.State state) {
                super.onLayoutCompleted(state);
                progressDialog.dismiss();
            }
        });

        try {
            getVVVVExtentGeoref();
        } catch (IOException e) {
            e.printStackTrace();
        }

        setUpAd();


    }

    private void getVVVVExtentGeoref() throws IOException {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();

        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");

        RequestBody body = RequestBody.create(mediaType, "state=27&gisLevels="+flag+","+districtHolder.getValue().replace("A","")+","+talukaHolder.getCode()+","+villageHolder.getCode()+",VM,null,&srs=0");

        Request request = new Request.Builder()
                .url("https://mahabhunakasha.mahabhumi.gov.in/rest/MapInfo/getVVVVExtentGeoref")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .addHeader("Cookie", websiteCookie)
                .build();


        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                try  {
                    Response response = client.newCall(request).execute();

                    JSONObject jsonObject = new JSONObject(response.body().string());
                    Log.d(TAG, "getVVVVExtentGeoref: "+jsonObject.getString("gisCode"));

                    getPlotNoList(jsonObject.getString("gisCode"));

                } catch (Exception e) {
                    e.printStackTrace();

                    Log.d(TAG, "getVVVVExtentGeorefEXCE: "+e.getLocalizedMessage());
                }
            }
        });

        thread.start();



    }

    InterstitialAd interstitial;

    private void setUpAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,getString(R.string.bhuNakshaFullScreenAd), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        interstitial = interstitialAd;
                        Log.i(TAG, "onAdLoaded");

                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.d(TAG, loadAdError.toString());
                        interstitial = null;
                    }
                });
    }


    private void getPlotNoList(String gisCode) {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, "state=27&logedLevels="+gisCode);
        Request request = new Request.Builder()
                .url("https://mahabhunakasha.mahabhumi.gov.in/rest/VillageMapService/kidelistFromGisCodeMH")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .addHeader("Cookie", websiteCookie)
                .build();

        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                try  {
                    Response response = client.newCall(request).execute();
                    JSONArray jsonArray = new JSONArray(response.body().string());

                    for (int i = 0;i<jsonArray.length();i++){
                        String plotNo = jsonArray.getString(i).toString();
                        list.add(plotNo);
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            adepter = new PlotNoAdepterForBhuNaksha(list,SelectPlotNo.this,flag,districtHolder,talukaHolder,gisCode,websiteCookie);
                            recyclerView.setAdapter(adepter);
                            adepter.notifyDataSetChanged();

                            Log.d(TAG, "CHETANVISHAL: "+list.size());
                            //progressDialog.dismiss();
                            showAd();
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    Log.d(TAG, "getPlotNoListEXCE: "+e.getLocalizedMessage());
                }
            }
        });



        thread.start();
    }

    private void showAd() {
        if (interstitial != null) {
            interstitial.show(SelectPlotNo.this);
        } else {
            Log.d("TAG", "The interstitial ad wasn't ready yet.");
        }
    }
}