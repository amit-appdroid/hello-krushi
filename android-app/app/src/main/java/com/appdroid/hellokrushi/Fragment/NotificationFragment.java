package com.appdroid.hellokrushi.Fragment;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Activities.NotificationsList;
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

public class NotificationFragment extends Fragment {

    private static final String TAG = "NotificationsList";
    RecyclerView recyclerView;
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
        getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        SharedPreferences sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        View view = inflater.inflate(R.layout.fragment_notification, container, false);
        previoustotal = 0;

        manager = new LinearLayoutManager(getContext());
        progressBarBottom = view.findViewById(R.id.progressBarBottom);
        progressBarBottom.setVisibility(View.GONE);
        shimmerEffect = view.findViewById(R.id.shimmerEffect);
        shimmerEffect.setVisibility(View.VISIBLE);
        shimmerEffect.startShimmer();

        recyclerView = view.findViewById(R.id.note);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(manager);
        list = new ArrayList<>();
        userId = FirebaseAuth.getInstance().getUid();
        emptyLayout = view.findViewById(R.id.emptyLayout);

        adepter = new NotificationAdepter(getContext(),list);
        recyclerView.setAdapter(adepter);
        recyclerView.setVisibility(View.GONE);

        try {
            getNoteData();
        }catch (Exception e){

        }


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

        return view;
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

                try {
                    new java.util.Timer().schedule(
                            new java.util.TimerTask() {
                                @Override
                                public void run() {

                                    try {
                                        getActivity().runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    shimmerEffect.setVisibility(View.GONE);
                                                    recyclerView.setVisibility(View.VISIBLE);
                                                }catch (Exception e){

                                                }

                                            }
                                        });
                                    }catch (Exception e){

                                    }


                                }
                            },
                            1000
                    );
                }catch (Exception e){

                }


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