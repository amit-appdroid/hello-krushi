package com.appdroid.hellokrushi.BhuNaksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;

import com.appdroid.hellokrushi.BhuNaksha.Adepters.GaavAdepterForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Adepters.TahsilAdepterForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Holders.DistrictHolder;
import com.appdroid.hellokrushi.BhuNaksha.Holders.GaavHolderForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Holders.TalukaHolder;
import com.appdroid.hellokrushi.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class GaavList extends AppCompatActivity {

    private static final String TAG = "GaavListA";
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    String flag;
    Dialog progressDialog;
    RecyclerView recyclerView;
    List<GaavHolderForBhuNaksha> list;
    String  websiteCookie;
    GaavAdepterForBhuNaksha adepter;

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

        setContentView(R.layout.activity_gaav_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        districtHolder = (DistrictHolder) getIntent().getSerializableExtra("districtHolder");
        talukaHolder = (TalukaHolder) getIntent().getSerializableExtra("talukaHolder");
        flag = getIntent().getStringExtra("flag");
        websiteCookie = getIntent().getStringExtra("websiteCookie");

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();
        getVillageData();
    }

    @SuppressLint("LongLogTag")
    private void getVillageData() {

        Log.d(TAG, "getTahsilData: "+flag+" value : "+districtHolder.getValue().replace("A",""));
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, "state=27&level=3&codes="+flag+","+districtHolder.getValue().replace("A","")+","+talukaHolder.getCode()+",&hasmap=true");
        Request request = new Request.Builder()
                .url("https://mahabhunakasha.mahabhumi.gov.in/rest/Levels/ListsAfterLevel")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .addHeader("Cookie", websiteCookie)
                .build();

        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                try  {
                    try {
                        Response response = client.newCall(request).execute();

                        ResponseBody responseBody = response.body();

                        JSONArray jsonArray = new JSONArray(responseBody.string());
                        Log.d(TAG, "FromData: "+jsonArray.length());

                        for (int i=0;i<jsonArray.length();i++){
                            Log.d(TAG, "FromData: "+jsonArray.get(i).toString());
                            if (i==0){
                                getVillageName(jsonArray.get(i).toString());
                            }
                        }


                        progressDialog.dismiss();
                    } catch (IOException e) {
                        e.printStackTrace();

                        if(e.getLocalizedMessage().contains("timeout")){
                            getVillageData();
                        }
                        Log.d(TAG, "exceptionFromME: "+e.getLocalizedMessage());
                    }
                } catch (Exception e) {
                    e.printStackTrace();

                    Log.d(TAG, "exceptionFromMEA: "+e.getLocalizedMessage());
                }
            }
        });

        thread.start();

    }

    private void getVillageName(String toString) {
      //  Log.d(TAG, "getVillageName: "+toString);

        try {
            JSONArray jsonArray = new JSONArray(toString.toString());
            for (int i = 1; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                Log.d(TAG, "getVillageName: "+object.toString());
                GaavHolderForBhuNaksha holder = new GaavHolderForBhuNaksha();
                holder.setCode(object.getString("code"));
                holder.setValue(object.getString("value"));
                list.add(holder);
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    adepter = new GaavAdepterForBhuNaksha(list,GaavList.this,flag,districtHolder,talukaHolder,websiteCookie);
                    recyclerView.setAdapter(adepter);
                    adepter.notifyDataSetChanged();
                }
            });

        }catch (Exception e){
            Log.d(TAG, "getTahsilName: "+e.getLocalizedMessage());
        }

    }


}