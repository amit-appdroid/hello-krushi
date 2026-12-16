package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Adapter.ProductAdapter;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ListOfProducts extends AppCompatActivity {

    private static final String TAG = "AAAAADVCAAC";
    RecyclerView recyclerView;
    GridLayoutManager manager;
    List<ProductHolder> productsList;
    ProductAdapter adapter;

    String key;

    public static Boolean isScrollingForNew = true;
    public static int previoustotal= 0;
    int page =1;
    int currentItems, totalItems,scrollOutItems;
    boolean nowFistTimeScrolling = true;

    private boolean isScrolling = false;
    private boolean isLastItemReached = false;

    LottieAnimationView progressBar;
    ImageView back;

    Query nextQuery,searchNextQuery;
    DocumentSnapshot lastVisible;

    String intentFlag;
    TextView searchKeyPrecenter;
    int limit = 8;
    String pinCode;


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


        setContentView(R.layout.activity_list_of_products);
        previoustotal = 0;

        key = getIntent().getStringExtra("key");
        intentFlag =getIntent().getStringExtra("flag");

        back = findViewById(R.id.back);

        SharedPreferences locationSharedPreferences  = getSharedPreferences("Location", Context.MODE_PRIVATE);
        pinCode = locationSharedPreferences.getString("pinCodeForSearch", "");

        recyclerView = findViewById(R.id.recyclerView);
        manager = new GridLayoutManager(ListOfProducts.this,2);
        recyclerView.setLayoutManager(manager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.hasFixedSize();
        productsList = new ArrayList<>();
        adapter = new ProductAdapter(productsList, ListOfProducts.this,"fromNormal");
        recyclerView.setAdapter(adapter);

        progressBar = findViewById(R.id.progressBar);
        searchKeyPrecenter = findViewById(R.id.searchKeyPrecenter);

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

                Log.d("appdroidssssssssss", isScrollingForNew+"current itek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems +" is scro "+isScrollingForNew +" previas totoal "+previoustotal);
                if (isScrollingForNew) {
                    if (totalItems > previoustotal) {

                        previoustotal = totalItems;
                        page++;

                        isScrollingForNew = false;

                    }

                }

                if (!isScrollingForNew && (currentItems+scrollOutItems) == totalItems){

                    Log.d("currentItem", "onScrolled: "+currentItems);
                    Log.d("scrollOutItems", "onScrolled: "+scrollOutItems);
                    Log.d("totalItems", "onScrolled: "+totalItems);

                    isScrollingForNew = true;
                    progressBar.setVisibility(View.VISIBLE);

                   Log.d(TAG, "onScrolled:sagggg  scroll firstTime "+nowFistTimeScrolling);

                    if (nowFistTimeScrolling){
                       Log.d("AAAFSCSF", "onScrolled:sagggg  scroll firstTime");

                        if (intentFlag.equals("fromSearch")){
                            searchNextQuery = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .orderBy("date", Query.Direction.DESCENDING)
                                    .whereArrayContains("keywords",key).whereEqualTo("pinCode",pinCode)
                                    .startAfter(lastVisible).limit(limit);

                        }else  if (intentFlag.equals("fromUserProfile")){
                            nextQuery = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("ownerId",key)
                                    .startAfter(lastVisible).limit(limit);
                        }else  {
                            nextQuery = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("category",key).whereEqualTo("pinCode",pinCode)
                                    .startAfter(lastVisible).limit(limit);
                        }

                    }

                    if (intentFlag.equals("fromSearch")){
                         featchDataForSearchResult(searchNextQuery);
                    }else {
                        featchData(nextQuery);
                    }

                }

            }
        });

        if (intentFlag.equals("fromSearch")){
            searchKeyPrecenter.setText(key+" साठी शोध परिणाम");
                getProductsFromSearch();
        }else if (intentFlag.equals("fromUserProfile")){
            searchKeyPrecenter.setVisibility(View.GONE);
            getProductsWithUserId(key);
        }else {
            searchKeyPrecenter.setText(key);
            getProductsWithPagination(key);
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

    }

    private void getProductsWithUserId(String key) {

        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("ownerId",key).limit(8);


        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {

                if (value.getDocuments() != null){
                    productsList.clear();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productsList.add(productModel);
                    }
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();

                    if (value.getDocuments().size()>0){
                        lastVisible = value.getDocuments().get(value.size() - 1);
                    }

                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("AAADASD", "onFailure: "+e.getLocalizedMessage());
            }
        });

    }

    private void getProductsFromSearch() {
        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING).whereArrayContains("keywords",key).whereEqualTo("pinCode",pinCode).limit(8);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {

                if (value.getDocuments() != null){
                    productsList.clear();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productsList.add(productModel);
                    }
                  /*  shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);*/
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();

                    if (value.getDocuments().size()>0){
                        lastVisible = value.getDocuments().get(value.size() - 1);
                    }

                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("AAADASD", "onFailure: "+e.getLocalizedMessage());
            }
        });
    }

    private void featchDataForSearchResult(Query searchNextQuerys) {

        if (searchNextQuerys != null){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    searchNextQuerys.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> t) {
                            if (t.isSuccessful()) {
                                for (DocumentSnapshot d : t.getResult()) {
                                    ProductHolder productModel = d.toObject(ProductHolder.class);
                                    productModel.setDocId(d.getId());

                                    productsList.add(productModel);
                                }

                                progressBar.setVisibility(View.GONE);
                                if (t.getResult().size() != 0){
                                    Log.d("lastvisible", "onComplete: post samplya "+t.getResult().size());
                                    lastVisible = t.getResult().getDocuments().get(t.getResult().size() - 1);
                                    if (t.getResult().size() < limit) {
                                        isLastItemReached = true;
                                    }
                                }else {
                                    Log.d("lastvisible", "onComplete: post samplya "+t.getResult().size());
                                }
                                adapter.notifyDataSetChanged();
                                progressBar.setVisibility(View.GONE);

                            }else {

                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d("DDDDDDDDDDDDDDDDAAAAAAA", "onFailure: "+e.getLocalizedMessage());
                        }
                    });

                }
            },1000);
        }

    }

    public void featchData(Query nextQuery){

        if (nextQuery != null){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    nextQuery.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> t) {
                            if (t.isSuccessful()) {
                                for (DocumentSnapshot d : t.getResult()) {
                                    ProductHolder productModel = d.toObject(ProductHolder.class);
                                    productModel.setDocId(d.getId());

                                    productsList.add(productModel);
                                }

                                progressBar.setVisibility(View.GONE);
                                if (t.getResult().size() != 0){
                                    Log.d("lastvisible", "onComplete: post samplya "+t.getResult().size());
                                    lastVisible = t.getResult().getDocuments().get(t.getResult().size() - 1);
                                    if (t.getResult().size() < limit) {
                                        isLastItemReached = true;
                                    }
                                }else {
                                    Log.d("lastvisible", "onComplete: post samplya "+t.getResult().size());
                                }
                                adapter.notifyDataSetChanged();
                                progressBar.setVisibility(View.GONE);

                            }else {

                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d("DDDDDDDDDDDDDDDDAAAAAAA", "onFailure: "+e.getLocalizedMessage());
                        }
                    });

                }
            },1000);
        }

    }

    private void getProductsWithPagination(String key) {

        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("category",key).whereEqualTo("pinCode",pinCode).limit(8);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {

                if (value.getDocuments() != null){
                    productsList.clear();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productsList.add(productModel);
                    }
                  /*  shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);*/
                    recyclerView.setVisibility(View.VISIBLE);

                    adapter.notifyDataSetChanged();

                    if (value.getDocuments().size()>0){
                        lastVisible = value.getDocuments().get(value.size() - 1);
                    }

                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("AAADASD", "onFailure: "+e.getLocalizedMessage());
            }
        });

    /*    query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.w("SSSSSSSS", "Listen failed.", error);
                    return;
                }

                if (value.getDocuments() != null){
                    productsList.clear();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productsList.add(productModel);
                    }
                  *//*  shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);*//*
                    recyclerView.setVisibility(View.VISIBLE);

                    adapter.notifyDataSetChanged();

                    if (value.getDocuments().size()>0){
                        lastVisible = value.getDocuments().get(value.size() - 1);
                    }

                }

            }
        });*/
    }

}