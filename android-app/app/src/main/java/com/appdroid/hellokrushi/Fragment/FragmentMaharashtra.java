package com.appdroid.hellokrushi.Fragment;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FragmentMaharashtra extends Fragment {

    private static final String TAG = "appdroidTech";
    RecyclerView recyclerView;
    LinearLayoutManager manager_jalgaon_jilha;

    List<NewsHolder> newsList;
    public static HorizontalNewsAdapter adepter;

    public static Boolean isScrolling = true;
    public static int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    RelativeLayout progress_layout;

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


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        View view = inflater.inflate(R.layout.fragment_maharashtra, container, false);

        isScrolling = true;
        previoustotal = 0;

        recyclerView = view.findViewById(R.id.recyclerView_maharashtra);
        recyclerView.hasFixedSize();
        manager_jalgaon_jilha = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(manager_jalgaon_jilha);

        newsList = new ArrayList<>();
        progress_layout = view.findViewById(R.id.progress_layout);
        extractPost(getString(R.string.sarkariYojna));

        adepter = new HorizontalNewsAdapter(newsList,getContext());
        recyclerView.setAdapter(adepter);

        recyclerView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL){

                    //   isScrolling = true;

                }

            }
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                currentItems = manager_jalgaon_jilha.getChildCount();
                totalItems = manager_jalgaon_jilha.getItemCount();
                scrollOutItems = manager_jalgaon_jilha.findFirstVisibleItemPosition();

                Log.d("appdroidssssssssss", "current itek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems +" is scro "+isScrolling +" previas totoal "+previoustotal);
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
                    fetchData(totalItems);

                }

            }
        });

        return view;
    }

    public void extractPost(String URL){
        progress_layout.setVisibility(View.VISIBLE);

        RequestQueue queue = Volley.newRequestQueue(getContext());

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

                            p.setFeature_image(jsonObjectdata.getString("jetpack_featured_media_url"));
                            // p.setVideo(jsonObjectdata.getString("video"));

                            Log.d("SSSSSSSSAAAAA", "onResponse: "+p.getId());
                            adepter.notifyDataSetChanged();
                        }

                        newsList.add(p);
                        progress_layout.setVisibility(View.GONE);
                    }catch (JSONException e){
                        e.printStackTrace();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        queue.add(request);
    }

    private void fetchData(int totalItems) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                extractPost(getString(R.string.sarkariYojna)+"&offset="+totalItems);
            }
        },1000);
    }

}