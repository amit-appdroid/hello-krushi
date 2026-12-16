package com.appdroid.hellokrushi.Fragment;

import static android.content.Context.CONNECTIVITY_SERVICE;
import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;

import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Activities.NewsCatActivity;
import com.appdroid.hellokrushi.Activities.NewsListActivity;
import com.appdroid.hellokrushi.Adapter.HorizontalNewsAdapter;
import com.appdroid.hellokrushi.Adapter.Slider;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FragmentHome extends Fragment {
    NestedScrollView nested;
    ShimmerFrameLayout shimmer;

    RecyclerView recyclerView, batmyaRecyclerView, bajarbhavRecyclerView, rajkaranRecyclerView, aarthikRecyclerView;
    List<NewsHolder> sliderList;
    Slider sliderAdepter;

    List<NewsHolder> batmyaList, bajarbhavList, rajkaranList, aarthikList;
    public static HorizontalNewsAdapter batmyaAdapter, bajarbhavAdapter, rajkaranAdapter, aarthikAdapter;
    LinearLayoutManager manager, batmyaManager, bajarbhavManager, rajkaranManager, aarthikManager;

    TextView batmyaMore, bajarbhavMore, rajkaranMore, aarthikMore;
    TextView batmyaViewMore, bajarbhavViewMore, rajkaranViewMore, aarthikViewMore;

    ViewPager2 viewPager2;
    Button retryBTN;
    Dialog internetConnectionDialog;
    RelativeLayout progress_layout;

    Handler handler;
    Intent intent;

    public FragmentHome() {
    }

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
    }

    SharedPreferences sharedPreferences;


    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        nested = view.findViewById(R.id.nestedScrollView);
        shimmer = view.findViewById(R.id.top_shimmer_view_container);

        batmyaMore = view.findViewById(R.id.batmyaMore);
        bajarbhavMore = view.findViewById(R.id.bajarbhavMore);
        rajkaranMore = view.findViewById(R.id.rajkaranMore);
        aarthikMore = view.findViewById(R.id.aarthikMore);

        batmyaViewMore = view.findViewById(R.id.batmyaViewMore);
        bajarbhavViewMore = view.findViewById(R.id.bajarbhavViewMore);
        rajkaranViewMore = view.findViewById(R.id.rajkaranViewMore);
        aarthikViewMore = view.findViewById(R.id.aarthikViewMore);

        handler = new Handler();
        viewPager2 = view.findViewById(R.id.viewPager2);
        progress_layout = view.findViewById(R.id.progress_layout);
        internetConnectionDialog = new Dialog(getContext());
        internetConnectionDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        internetConnectionDialog.setCancelable(false);
        internetConnectionDialog.setContentView(R.layout.no_internet_dialog);

        retryBTN = internetConnectionDialog.findViewById(R.id.retryBTN);

        retryBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isNetworkAvailable()){
                    getSliderData(getString(R.string.sliderCat));
                    extractPost(getString(R.string.fistTenPostForAllCategories));
                    internetConnectionDialog.dismiss();
                }
            }
        });

        sliderList = new ArrayList<>();

        viewPager2.setAdapter(sliderAdepter);

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                //selectedIndicater(position);
                super.onPageSelected(position);
                handler.removeCallbacks(runnable);
                handler.postDelayed(runnable,3000);
            }
        });

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        manager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(manager);

        batmyaRecyclerView = view.findViewById(R.id.batmyaRecyclerView);
        batmyaRecyclerView.hasFixedSize();
        batmyaManager = new LinearLayoutManager(getContext());
        batmyaRecyclerView.setLayoutManager(batmyaManager);

        bajarbhavRecyclerView = view.findViewById(R.id.bajarbhavRecyclerView);
        bajarbhavRecyclerView.hasFixedSize();
        bajarbhavManager = new LinearLayoutManager(getContext());
        bajarbhavRecyclerView.setLayoutManager(bajarbhavManager);

        rajkaranRecyclerView = view.findViewById(R.id.rajkaranRecyclerView);
        rajkaranRecyclerView.hasFixedSize();
        rajkaranManager = new LinearLayoutManager(getContext());
        rajkaranRecyclerView.setLayoutManager(rajkaranManager);

        aarthikRecyclerView = view.findViewById(R.id.aarthikRecyclerView);
        aarthikRecyclerView.hasFixedSize();
        aarthikManager = new LinearLayoutManager(getContext());
        aarthikRecyclerView.setLayoutManager(aarthikManager);

        ViewCompat.setNestedScrollingEnabled(recyclerView, false);
        ViewCompat.setNestedScrollingEnabled(batmyaRecyclerView, false);
        ViewCompat.setNestedScrollingEnabled(bajarbhavRecyclerView, false);
        ViewCompat.setNestedScrollingEnabled(rajkaranRecyclerView, false);
        ViewCompat.setNestedScrollingEnabled(aarthikRecyclerView, false);

        batmyaList = new ArrayList<>();
        bajarbhavList = new ArrayList<>();
        rajkaranList = new ArrayList<>();
        aarthikList = new ArrayList<>();

        sliderAdepter = new Slider(getContext(),sliderList);
        viewPager2.setAdapter(sliderAdepter);

        batmyaAdapter = new HorizontalNewsAdapter(batmyaList,getContext());
        batmyaRecyclerView.setAdapter(batmyaAdapter);

        bajarbhavAdapter = new HorizontalNewsAdapter(bajarbhavList,getContext());
        bajarbhavRecyclerView.setAdapter(bajarbhavAdapter);

        rajkaranAdapter = new HorizontalNewsAdapter(rajkaranList,getContext());
        rajkaranRecyclerView.setAdapter(rajkaranAdapter);

        aarthikAdapter = new HorizontalNewsAdapter(aarthikList,getContext());
        aarthikRecyclerView.setAdapter(aarthikAdapter);

        batmyaMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.fistTenPostForAllCategories));
                startActivity(intent);
            }
        });

        bajarbhavMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.bajarbhav));
                startActivity(intent);
            }
        });

        rajkaranMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.rajkiya));
                startActivity(intent);
            }
        });

        aarthikMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.rashtriya));
                startActivity(intent);
            }
        });

        batmyaViewMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.fistTenPostForAllCategories));
                startActivity(intent);
            }
        });

        bajarbhavViewMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.bajarbhav));
                startActivity(intent);
            }
        });

        rajkaranViewMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.rajkiya));
                startActivity(intent);
            }
        });

        aarthikViewMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent =new Intent(getContext(), NewsListActivity.class);
                intent.putExtra("link",getString(R.string.rashtriya));
                startActivity(intent);
            }
        });

        if (!isNetworkAvailable()){
            internetConnectionDialog.show();
        }else {
            internetConnectionDialog.dismiss();
            getSliderData(getString(R.string.sliderCat));
            extractPost(getString(R.string.fistTenPostForAllCategories));
             extractBajarbhavPost(getString(R.string.bajarbhav));
            extractRajkaranPost(getString(R.string.rajkiya));
            extractAarthikPost(getString(R.string.rashtriya));
        }

        return view;
    }

    private Runnable runnable = new Runnable() {
        @Override
        public void run() {

            Log.d("TAG", "run: insilder "+viewPager2.getCurrentItem() + " size "+sliderList.size());
            if (viewPager2.getCurrentItem() != (sliderList.size()-1)){
                viewPager2.setCurrentItem(viewPager2.getCurrentItem() + 1);
            }else {
                viewPager2.setCurrentItem(0);
            }

        }
    };

    private void getSliderData(String URL) {

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.length());
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < 5; i++){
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
                            sliderAdepter.notifyDataSetChanged();
                        }

                        sliderList.add(p);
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

    public void extractPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.length());
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < 5; i++){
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
                            batmyaAdapter.notifyDataSetChanged();
                        }

                        batmyaList.add(p);
                        progress_layout.setVisibility(View.GONE);
                        shimmer.setVisibility(View.GONE);
                        nested.setVisibility(View.VISIBLE);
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

    public void extractBajarbhavPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.length());
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < 5; i++){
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



                            bajarbhavAdapter.notifyDataSetChanged();
                        }

                        bajarbhavList.add(p);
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

    public void extractRajkaranPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.length());
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < 5; i++){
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
                            rajkaranAdapter.notifyDataSetChanged();
                        }

                        rajkaranList.add(p);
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

    public void extractAarthikPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.length());
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < 5; i++){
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
                            aarthikAdapter.notifyDataSetChanged();
                        }

                        aarthikList.add(p);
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


    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService( CONNECTIVITY_SERVICE );
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}