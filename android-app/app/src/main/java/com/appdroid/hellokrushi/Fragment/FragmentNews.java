package com.appdroid.hellokrushi.Fragment;

import static android.content.Context.CONNECTIVITY_SERVICE;
import static android.content.Context.MODE_PRIVATE;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Adapter.HorizontalNewsAdapter;
import com.appdroid.hellokrushi.Adapter.SliderAdepter;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FragmentNews extends Fragment {

    private static final String TAG = "appdroidTech";
    RecyclerView recyclerView;

    public static Boolean isScrolling = true;
    public static  int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    List<NewsHolder> newsList;
    public  static HorizontalNewsAdapter adepter;
    LinearLayoutManager manager;

    List<NewsHolder> sliderList;
    SliderAdepter sliderAdepter;

    /*ViewPager2 viewPager2;
    TextView[] dots;
    LinearLayout indecatersLayout;
    Handler handler;*/

    NestedScrollView nestedScrollView;
    String link,flag;

    Button retryBTN;
    Dialog internetConnectionDialog;
    RelativeLayout progress_layout;

    public FragmentNews(String link, String flag) {
        this.link = link;
        this.flag = flag;
    }

    public FragmentNews() {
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


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        View view = inflater.inflate(R.layout.fragment_news, container, false);

        isScrolling = true;
        previoustotal = 0;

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
                    //getSliderData(getString(R.string.sliderCat));
                    extractPost(getString(R.string.fistTenPostForAllCategories));
                    internetConnectionDialog.dismiss();
                }
            }
        });

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();

        manager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(manager);

        ViewCompat.setNestedScrollingEnabled(recyclerView, false);

        newsList = new ArrayList<>();

        adepter = new HorizontalNewsAdapter(newsList,getContext());
        recyclerView.setAdapter(adepter);

        nestedScrollView = view.findViewById(R.id.nested);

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

        if (!isNetworkAvailable()){
            internetConnectionDialog.show();
        }else {
            internetConnectionDialog.dismiss();
            //getSliderData(getString(R.string.sliderCat));
            extractPost(getString(R.string.fistTenPostForAllCategories));
        }

        return view;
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
                    extractPost(getString(R.string.fistTenPostForAllCategories)+"&offset="+totalItems);
            }
        },1000);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService( CONNECTIVITY_SERVICE );
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}