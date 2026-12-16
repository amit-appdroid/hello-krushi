package com.appdroid.hellokrushi.VideoLibrary;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VideosList extends AppCompatActivity {
    List<VideoHolder> list;
    RecyclerView recyclerView;
    VideoListAdepter videoAdepter;

    public static Boolean isScrolling = true;
    public  int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    LinearLayoutManager manager;
    DocumentSnapshot lastVisible;
    static NestedScrollView nestedScrollView;
    LottieAnimationView loadingAnim;
    ImageView back;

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

        setContentView(R.layout.activity_videos_list);

        back = findViewById(R.id.back);
        loadingAnim = findViewById(R.id.loadingAnim);

        nestedScrollView = findViewById(R.id.nestedScrollView);
        recyclerView = findViewById(R.id.chaptersRecyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setNestedScrollingEnabled(false);
        manager = new LinearLayoutManager(this);
        list = new ArrayList<>();
        recyclerView.setLayoutManager(manager);

        videoAdepter = new VideoListAdepter(VideosList.this,list);
        recyclerView.setAdapter(videoAdepter);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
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

                    Log.d("TAG", "currentitek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems+" previase "+previoustotal);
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
        /*                progress_layout.setVisibility(View.VISIBLE);
                        fetchData(totalItems);

*/

                        loadingAnim.setVisibility(View.VISIBLE);
                        nextCall();

                    }
                }
            }
        });
        nestedScrollView.setNestedScrollingEnabled(true);

        getCourseContent();
    }

    private void getCourseContent() {
        Query query = FirebaseFirestore.getInstance().collection("VideoLibrary")
                .orderBy("date", Query.Direction.ASCENDING).limit(10);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  :queryDocumentSnapshots.getDocuments()){
                    VideoHolder videoHolder = documentSnapshot.toObject(VideoHolder.class);
                    videoHolder.setDocID(documentSnapshot.getId());
                    list.add(videoHolder);
                }


                try {
                    lastVisible = queryDocumentSnapshots.getDocuments()
                            .get(queryDocumentSnapshots.size() -1);

                }catch (Exception e){

                }

                videoAdepter.notifyDataSetChanged();
            }
        });
    }

    private void nextCall() {
        Query query = FirebaseFirestore.getInstance().collection("VideoLibrary")
                .orderBy("date", Query.Direction.ASCENDING).startAfter(lastVisible).limit(10);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  :queryDocumentSnapshots.getDocuments()){
                    VideoHolder courseContentHolder = documentSnapshot.toObject(VideoHolder.class);
                    list.add(courseContentHolder);
                }

                try {
                    lastVisible = queryDocumentSnapshots.getDocuments()
                            .get(queryDocumentSnapshots.size() -1);

                }catch (Exception e){

                }

                videoAdepter.notifyDataSetChanged();
                loadingAnim.setVisibility(View.GONE);
            }
        });

    }

}