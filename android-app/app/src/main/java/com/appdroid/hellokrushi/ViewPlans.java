package com.appdroid.hellokrushi;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.appdroid.hellokrushi.Adapter.PackageAdapter;
import com.appdroid.hellokrushi.Adapter.PlansAdapter;
import com.appdroid.hellokrushi.Holder.PackageHolder;
import com.appdroid.hellokrushi.Holder.PlansHolder;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewPlans extends AppCompatActivity {
    /*private RecyclerView recyclerViewPlans;
    private PlansAdapter plansAdapter;
    private List<PlansHolder> plansList;*/

    ArrayList<PackageHolder> packageList;

    ViewPager2 viewPager2;
    Handler sliderHandler = new Handler();
    PackageAdapter packageAdepter;

    Dialog progressDialog;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_plans);

        /*recyclerViewPlans = findViewById(R.id.recyclerViewPlans);
        recyclerViewPlans.setHasFixedSize(true);
        recyclerViewPlans.setLayoutManager(new LinearLayoutManager(this));

        plansList = new ArrayList<>();
        plansAdapter = new PlansAdapter(this, plansList);
        recyclerViewPlans.setAdapter(plansAdapter);

        loadPlans();*/

        packageList = new ArrayList<>();

        viewPager2 = findViewById(R.id.viewPager);

        getPackages();
    }

    private void getPackages() {

        Query query = FirebaseFirestore.getInstance().collection("Packages").orderBy("srno", Query.Direction.ASCENDING);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    PackageHolder packageHolder = documentSnapshot.toObject(PackageHolder.class);
                    packageList.add(packageHolder);
                }
                packageAdepter = new PackageAdapter(ViewPlans.this,packageList,viewPager2);
                viewPager2.setAdapter(packageAdepter);

                viewPager2.setOffscreenPageLimit(3);
                viewPager2.setClipChildren(false);
                viewPager2.setClipToPadding(false);

                viewPager2.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

                CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
                compositePageTransformer.addTransformer(new MarginPageTransformer(40));
                compositePageTransformer.addTransformer(new ViewPager2.PageTransformer() {
                    @Override
                    public void transformPage(@NonNull View page, float position) {
                        float r = 1-Math.abs(position);
                        page.setScaleY(0.85f + r * 0.14f);
                    }
                });

                viewPager2.setPageTransformer(compositePageTransformer);
                viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);
                        sliderHandler.removeCallbacks(sliderRunnable);
                        sliderHandler.postDelayed(sliderRunnable,2000);
                        Log.d("viewPager2TAG", "onPageSelected: "+position);
                        Toast.makeText(ViewPlans.this,"onPageSelected: "+position,Toast.LENGTH_SHORT).show();
                    }

                });
            }
        });
    }

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            viewPager2.setCurrentItem(viewPager2.getCurrentItem()+1);
            Toast.makeText(ViewPlans.this,"onPageSelectedA: "+viewPager2.getCurrentItem()+1,Toast.LENGTH_SHORT).show();
        }
    };

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable,2000);
    }

    private void loadPlans() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Plans").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                //plansList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    PlansHolder plan = document.toObject(PlansHolder.class);
                    //plansList.add(plan);
                }
                //plansAdapter.notifyDataSetChanged();
            } else {
                // Handle the error
            }
        });
    }


}