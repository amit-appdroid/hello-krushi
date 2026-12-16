package com.appdroid.hellokrushi.BhuNaksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Header;
import com.android.volley.NetworkResponse;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.BhuNaksha.Adepters.TahsilAdepterForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Holders.DistrictHolder;
import com.appdroid.hellokrushi.BhuNaksha.Holders.TalukaHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.PersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.ServeNumberPersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.ServeNoResponceHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.MainLoginForSaatBaara;
import com.appdroid.hellokrushi.R;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.Cookie;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;


public class TalukaListForBhuNaksha extends AppCompatActivity {

    private static final String TAG = "TalukaListForBhuNakshaAAA";
    DistrictHolder districtHolder;
    String flag;
    Dialog progressDialog;
    List<TalukaHolder> list;
    TahsilAdepterForBhuNaksha tahsilAdepterForBhuNaksha;
    RecyclerView recyclerView;

    String   websiteCookie;
    WebView webView;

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

        setContentView(R.layout.activity_taluka_list);
        webView = findViewById(R.id.webview);


        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        districtHolder = (DistrictHolder) getIntent().getSerializableExtra("all");
        flag = getIntent().getStringExtra("flag");

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();

        list = new ArrayList<>();




            getCokies();


       // getTahsilData();
    }

    private void getCokies() {
        webView = findViewById(R.id.webview);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setSupportZoom(true);
        webView.setWebViewClient(new WebViewClient(){
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                Log.d("onPageFinished", "onPageStarted: "+url);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onPageFinished(WebView view, String url) {

                String myCookies = CookieManager.getInstance().getCookie(url);
                websiteCookie = myCookies;

                if (websiteCookie!= null){
                    getTahsilData();
                }

                Log.d("onPageFinished", "final output: "+myCookies);
                super.onPageFinished(view, url);
            }
        });
           webView.loadUrl("https://mahabhunakasha.mahabhumi.gov.in/bhunaksha/27/index.jsp");
    }




    @SuppressLint("LongLogTag")
    private void getTahsilData() {

        Log.d(TAG, "getTahsilData: "+flag+" value : "+districtHolder.getValue().replace("A",""));
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, "state=27&level=2&codes="+flag+","+districtHolder.getValue().replace("A","")+",&hasmap=true");
        Request request = new Request.Builder()
                .url("https://mahabhunakasha.mahabhumi.gov.in/rest/Levels/ListsAfterLevel")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .addHeader("Cookie",
                        websiteCookie)
                .build();

        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                try  {
                    try {
                        Response response = client.newCall(request).execute();

                        ResponseBody responseBody = response.body();

                        Log.d(TAG, "exceptionFromME: "+responseBody);

                        JSONArray jsonArray = new JSONArray(responseBody.string());
                        Log.d(TAG, "FromData: "+jsonArray.length());

                        for (int i=0;i<jsonArray.length();i++){
                            Log.d(TAG, "FromData: "+jsonArray.get(i).toString());
                            if (i==0){
                                getTahsilName(jsonArray.get(i).toString());
                            }
                        }


                        progressDialog.dismiss();
                    } catch (IOException e) {
                        e.printStackTrace();

                        if(e.getLocalizedMessage().contains("timeout")){
                            getTahsilData();
                        }
                        Log.d(TAG, "exceptionFromME: "+e.getLocalizedMessage());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                   // getTahsilData();
                    Log.d(TAG, "exceptionFromMEA: "+e.getLocalizedMessage());
                }
            }
        });

        thread.start();

    }

    @SuppressLint("LongLogTag")
    private void getTahsilName(String toString)  {
        try {
            JSONArray jsonArray = new JSONArray(toString.toString());
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                Log.d(TAG, "getTahsilName: "+object.toString());
                TalukaHolder talukaHolder = new TalukaHolder();
                talukaHolder.setCode(object.getString("code"));
                talukaHolder.setValue(object.getString("value"));
                list.add(talukaHolder);
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    tahsilAdepterForBhuNaksha = new TahsilAdepterForBhuNaksha(list,TalukaListForBhuNaksha.this,flag,districtHolder,websiteCookie);
                    recyclerView.setAdapter(tahsilAdepterForBhuNaksha);
                    tahsilAdepterForBhuNaksha.notifyDataSetChanged();
                }
            });

        }catch (Exception e){
            Log.d(TAG, "getTahsilName: "+e.getLocalizedMessage());
        }

    }






}