package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Adapter.HorizontalNewsAdapter;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PashupalanActivity extends AppCompatActivity {

    private static final String TAG = "LocationSathi";
    RecyclerView recyclerView;
    RelativeLayout progress_layout;
    ImageView back;
    RelativeLayout animalTrade;

    NestedScrollView nestedScrollView;
    String link,flag;
    public static Boolean isScrolling = true;
    public static  int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    List<NewsHolder> newsList;
    public  static HorizontalNewsAdapter adepter;
    LinearLayoutManager manager;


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

    RelativeLayout sellAnimals,buyAnimals;
    SharedPreferences locationSharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        locationSharedPreferences  = getSharedPreferences("Location", MODE_PRIVATE);
        String pinCode = locationSharedPreferences.getString("pinCode", "");

        setContentView(R.layout.activity_pashupalan);

        sellAnimals = findViewById(R.id.sellAnimals);
        buyAnimals = findViewById(R.id.buyAnimals);

        isScrolling = true;
        previoustotal = 0;

        nestedScrollView = findViewById(R.id.nestedScrollView);
        back = findViewById(R.id.back);
        animalTrade = findViewById(R.id.animalTrade);
        progress_layout = findViewById(R.id.progress_layout);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();

        manager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(manager);

        ViewCompat.setNestedScrollingEnabled(recyclerView, false);

        newsList = new ArrayList<>();

        adepter = new HorizontalNewsAdapter(newsList,this);
        recyclerView.setAdapter(adepter);

        sellAnimals.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(PashupalanActivity.this, UploadProductServiceActivity.class);
                i.putExtra("fromSellAnimal","fromSellAnimal");
                startActivity(i);
            }
        });

        buyAnimals.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(PashupalanActivity.this, ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","पशू खरेदी विक्री");
                startActivity(i);
            }
        });


        nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                View view = (View) nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                int diff = (view.getBottom() - (nestedScrollView.getHeight() + nestedScrollView.getScrollY()));
                if (diff == 0) {
                    //code to fetch more data for endless scrolling
                    currentItems = manager.getChildCount();
                    totalItems = manager.getItemCount();
                    scrollOutItems = manager.findFirstVisibleItemPosition();

                    Log.d("appdroid ", "current itek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems);
                    if (isScrolling) {
                        if (totalItems > previoustotal) {
                            previoustotal = totalItems;
                            page++;
                            isScrolling = false;
                        }
                    }

                    if (!isScrolling && (currentItems+scrollOutItems) == totalItems){

                        Log.d("currentItem", "onScrolled: "+currentItems);

                        Log.d("scrollOutItems", "onScrolled: "+scrollOutItems);
                        Log.d("totalItems", "onScrolled: "+totalItems);

                        isScrolling = true;
                        progress_layout.setVisibility(View.VISIBLE);
                        fetchData(totalItems);
                    }
                }
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        animalTrade.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ProductList.class);
                i.putExtra("pincode","pinCode");
                i.putExtra("category","पशू खरेदी विक्री");
                startActivity(i);
            }
        });

        extractPost(getString(R.string.aarogya));
    }

    public void extractPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.length());
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < response.length(); i++){
                    try {
                        NewsHolder p = new NewsHolder();
                        {
                            JSONObject jsonObjectdata = response.getJSONObject(i);
                            //Log.d("date", "onResponse: " + jsonObjectdata.getString("date"));

                            p.setDate(jsonObjectdata.getString("date"));

                            p.setId(jsonObjectdata.getLong("id"));

                            JSONObject titleObject = jsonObjectdata.getJSONObject("title");
                            p.setTitle(titleObject.getString("rendered"));

                            JSONObject shareLinkObj = jsonObjectdata.getJSONObject("guid");
                            p.setLink(shareLinkObj.getString("rendered"));

                            JSONObject contentObject = jsonObjectdata.getJSONObject("content");
                            p.setContent(contentObject.getString("rendered"));

                            JSONObject excerptObject = jsonObjectdata.getJSONObject("excerpt");
                            p.setExcerpt(excerptObject.getString("rendered"));

                            //       p.setVideo(jsonObjectdata.getString("video"));

                            p.setFeature_image(jsonObjectdata.getString("jetpack_featured_media_url"));

                            Log.d("SSSSSSSSAAAAA", "onResponse: "+p.getId());
                            adepter.notifyDataSetChanged();
                        }

                        newsList.add(p);
                        progress_layout.setVisibility(View.GONE);
                        //coronaDetail.setVisibility(View.VISIBLE);
                    }catch (JSONException e){
                        e.printStackTrace();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                //  Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        queue.add(request);
    }

    private void fetchData(int totalItems) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                extractPost(getString(R.string.aarogya)+"&offset="+totalItems);
            }
        },1000);
    }

}