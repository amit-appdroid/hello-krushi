package com.appdroid.hellokrushi.ECommers;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;

import com.appdroid.hellokrushi.ECommers.Adepters.ShopAdapter;
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.ShopsAdepter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ShopsList   extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ShopsAdepter adapter;
    private List<ShopHolder> shopList;
    private FirebaseFirestore db;
    private DocumentSnapshot lastVisible;
    private boolean isLoading = false;
    private boolean isLastItemReached = false;
    private ProgressBar progressBar;
    private NestedScrollView nestedScrollView;

    private static final int LIMIT = 10;

    String category;
    ImageView back;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shops_list);
        category = getIntent().getStringExtra("category");
        back = findViewById(R.id.back);

        recyclerView = findViewById(R.id.recyclerView);
        nestedScrollView = findViewById(R.id.nestedScrollView);
        progressBar = findViewById(R.id.progressBar);

        shopList = new ArrayList<>();
        adapter = new ShopsAdepter(shopList, this);
        recyclerView.setLayoutManager(new GridLayoutManager(this,2));
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        fetchShops();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {
                    if (!isLoading && !isLastItemReached) {
                        isLoading = true;
                        progressBar.setVisibility(View.VISIBLE);
                        fetchShops();
                    }
                }
            }
        });

    }

    private void fetchShops() {


        Query query = db.collection("Shops")
                .orderBy("date", Query.Direction.ASCENDING).whereEqualTo("categorySelected",category)  .limit(LIMIT);



        if (lastVisible != null) {
            query = query.startAfter(lastVisible);
        }

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult() != null && !task.getResult().isEmpty()) {
                    for (DocumentSnapshot document : task.getResult()) {
                        ShopHolder shop = document.toObject(ShopHolder.class);
                        shop.setDocID(document.getId());
                        shopList.add(shop);
                    }
                    adapter.notifyDataSetChanged();
                    lastVisible = task.getResult().getDocuments().get(task.getResult().size() - 1);
                    if (task.getResult().size() < LIMIT) {
                        isLastItemReached = true;
                    }
                } else {
                    isLastItemReached = true;
                }
                isLoading = false;
                progressBar.setVisibility(View.GONE);
            } else {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                Log.d("ShopsListActivity", "Error getting documents: ", task.getException());
            }
        });
    }

}