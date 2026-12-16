package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Adapter.ProductAdapter;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.ProductHolderForRoom;
import com.appdroid.hellokrushi.room.ProductsViewModel;
import com.appdroid.hellokrushi.room.UserPostsRoomDatabase;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class OfflineSavedProducts extends AppCompatActivity {
    private static final String TAG = "AAAAADVCAAC";
    RecyclerView recyclerView;
    GridLayoutManager manager;
    List<ProductHolder> productsList;
    ProductAdapter adapter;

    LottieAnimationView progressBar;
    ImageView back;

    List<ProductHolderForRoom> list;
    List<ProductHolder> productHolderList;

     RelativeLayout noDataFound;
    ProductsViewModel productsViewModel;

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


        setContentView(R.layout.activity_offline_saved_products);

        recyclerView = findViewById(R.id.recyclerView);
        manager = new GridLayoutManager(OfflineSavedProducts.this,2);
        recyclerView.setLayoutManager(manager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.hasFixedSize();
        productsList = new ArrayList<>();

        productHolderList = new ArrayList<>();
        noDataFound = findViewById(R.id.loadingAnim);


        adapter = new ProductAdapter(productHolderList, OfflineSavedProducts.this,"fromNormal");
        recyclerView.setAdapter(adapter);


        progressBar = findViewById(R.id.progressBar);
        back = findViewById(R.id.back);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        list = new ArrayList<>();

        getSavedProducts();

        productsViewModel = new ViewModelProvider(this).get(ProductsViewModel.class);
        productsViewModel.getAllNews().observe(OfflineSavedProducts.this, new Observer<List<ProductHolderForRoom>>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onChanged(List<ProductHolderForRoom> productHolderForRooms) {
                if (productHolderForRooms.size() == 0){
                    noDataFound.setVisibility(View.VISIBLE);
                }else {
                    noDataFound.setVisibility(View.GONE);
                }
            }
        });
    }

    private void getSavedProducts() {
        Thread  thread  = new Thread(new Runnable() {
            @Override
            public void run() {
                List<ProductHolderForRoom> RoomHolders = UserPostsRoomDatabase.getInstance(OfflineSavedProducts.this)
                        .postsDao()
                        .getAllProducts();


                list.clear();

                list.addAll(RoomHolders);

                runOnUiThread(new Runnable() {

                    @SuppressLint("NotifyDataSetChanged")
                    @Override
                    public void run() {



                        Log.d("AAAAASS", "run: "+RoomHolders.size());

                        if (RoomHolders.size()>0){
                            recyclerView.setVisibility(View.VISIBLE);
                            getProducts(list);
                        }else {
                            noDataFound.setVisibility(View.VISIBLE);
                        }


            /*            // Stuff that updates the UI
                        if (RoomHolders.size()>0){


                   //         shimmerFrameLayout.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                            adapter.notifyDataSetChanged();


                        }else {

                     //       shimmerFrameLayout.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.GONE);

                        }
                       *//* if (searchQueryRoomHolders.size()==0){
                            //noSearchHistory.setVisibility(View.VISIBLE);
                        }else {
                            //noSearchHistory.setVisibility(View.GONE);
                        }*/


                    }
                });


            }
        });
        thread.start();
    }

    private void getProducts(List<ProductHolderForRoom> list) {


        for (ProductHolderForRoom holderForRoom : list){

            DocumentReference documentReference = FirebaseFirestore.getInstance().collection("ECommerce").document(holderForRoom.getDocID());
            documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                @Override
                public void onSuccess(DocumentSnapshot documentSnapshot) {
                    try {
                        ProductHolder productHolder = documentSnapshot.toObject(ProductHolder.class);
                        productHolder.setDocId(documentSnapshot.getId());

                        Log.d(TAG, "onSuccess: "+productHolder.getTitle());
                        productHolderList.add(productHolder);
                        adapter.notifyDataSetChanged();
                    }catch (Exception e){
                        deleteProductFromRoom(holderForRoom.getDocID());
                    }

                }

            });

        }

         Log.d(TAG, "onSuccess: "+productHolderList.size());

    }

    private void deleteProductFromRoom(String docID) {

        AsyncTask.execute(new Runnable() {
            @Override
            public void run() {
                // Insert Data
                UserPostsRoomDatabase.getInstance(OfflineSavedProducts.this).postsDao()
                        .deleteProductFromRoom(docID);
            }
        });


    }
}