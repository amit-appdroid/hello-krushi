package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Holder.NotificationAdepter;
import com.appdroid.hellokrushi.Holder.NotificationHolder;
import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NotificationsList extends AppCompatActivity {

    private static final String TAG = "NotificationsList";
    RecyclerView recyclerView;
    ImageView back;
    LinearLayoutManager manager;
    String userId;
    List<NotificationHolder> list;
    NotificationAdepter adepter;

    public static int previoustotal= 0;
    int page =1;
    int currentItems, totalItems,scrollOutItems;
    boolean nowFistTimeScrolling = true;
    DocumentSnapshot lastVisible;
    public static Boolean isScrollingForNew = true;

    Query nextQuery;
    int limit = 10;

    LottieAnimationView progressBarBottom;
     boolean isLastItemReached = false;
     RelativeLayout emptyLayout;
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
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_notifications_list);
        previoustotal = 0;

        manager = new LinearLayoutManager(this);
        progressBarBottom = findViewById(R.id.progressBarBottom);
        progressBarBottom.setVisibility(View.GONE);
        shimmerEffect = findViewById(R.id.shimmerEffect);
        shimmerEffect.startShimmer();

         back = findViewById(R.id.back);
         recyclerView = findViewById(R.id.note);
         recyclerView.hasFixedSize();
         recyclerView.setLayoutManager(manager);
         list = new ArrayList<>();
         userId = FirebaseAuth.getInstance().getUid();
         emptyLayout = findViewById(R.id.emptyLayout);

        adepter = new NotificationAdepter(NotificationsList.this,list);
        recyclerView.setAdapter(adepter);
        recyclerView.setVisibility(View.GONE);

         back.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {
                 onBackPressed();
             }
         });

         getNoteData();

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

                currentItems = manager.getChildCount();
                totalItems = manager.getItemCount();
                scrollOutItems = manager.findFirstVisibleItemPosition();

                if (isScrollingForNew) {
                    if (totalItems > previoustotal) {

                        previoustotal = totalItems;
                        page++;

                        isScrollingForNew = false;

                    }

                }

                if (!isScrollingForNew && (currentItems+scrollOutItems) == totalItems){


                    isScrollingForNew = true;



                    if (nowFistTimeScrolling){

                        progressBarBottom.setVisibility(View.VISIBLE);

                        nextQuery = FirebaseFirestore.getInstance().collection("Notifications")
                                .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("postHolderUserId",userId)
                                .startAfter(lastVisible).limit(limit);
                        featchData(nextQuery);
                    }

                }

            }
        });




    }

    private void featchData(Query nextQuery) {

        nextQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    NotificationHolder notificationHolder = documentSnapshot.toObject(NotificationHolder.class);
                    list.add(notificationHolder);
                }

                if (queryDocumentSnapshots.getDocuments().size() != 0){

                    lastVisible =queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.getDocuments().size() - 1);
                    if (queryDocumentSnapshots.getDocuments().size() < limit) {
                        isLastItemReached = true;
                    }
                }else {

                }

                progressBarBottom.setVisibility(View.GONE);

                adepter.notifyDataSetChanged();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
            }
        });

    }

    private void getNoteData() {
       Query query = FirebaseFirestore.getInstance().collection("Notifications")
               .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("postHolderUserId",userId).limit(limit);

       query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
           @Override
           public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                 NotificationHolder notificationHolder = documentSnapshot.toObject(NotificationHolder.class);
                 list.add(notificationHolder);
               }
               if (queryDocumentSnapshots.getDocuments().size()>0){
                   lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);

               }else {
                   shimmerEffect.setVisibility(View.GONE);
                   progressBarBottom.setVisibility(View.GONE);
                   emptyLayout.setVisibility(View.VISIBLE);

               }

               new java.util.Timer().schedule(
                       new java.util.TimerTask() {
                           @Override
                           public void run() {
                               runOnUiThread(new Runnable() {
                                   @Override
                                   public void run() {
                                       shimmerEffect.setVisibility(View.GONE);
                                       recyclerView.setVisibility(View.VISIBLE);
                                   }
                               });

                           }
                       },
                       1000
               );

               adepter.notifyDataSetChanged();

           }
       }).addOnFailureListener(new OnFailureListener() {
           @Override
           public void onFailure(@NonNull Exception e) {
               Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
           }
       });

    }
}