package com.appdroid.hellokrushi.ECommers;


import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import com.appdroid.hellokrushi.ECommers.Adepters.LeadsAdapter;
import com.appdroid.hellokrushi.ECommers.Holders.LeadHolder;
import com.appdroid.hellokrushi.R;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class LeadsList extends AppCompatActivity {

    private ImageView back;
    private TextView toolbarTitle;
    private RecyclerView leadsRecyclerView;
    private RelativeLayout emptyLayout;
    private ShimmerFrameLayout shimmerEffect;
    private LottieAnimationView progressBarBottom;
    private LeadsAdapter leadsAdapter;
    private List<LeadHolder> leadsList;
    private String TAG = "LeadsListTAG";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leads_list);
        initializeViews();

    }

    private void initializeViews() {
        back = findViewById(R.id.back);
        toolbarTitle = findViewById(R.id.toolbarTitle);
        leadsRecyclerView = findViewById(R.id.leadsRecyclerView);
        emptyLayout = findViewById(R.id.emptyLayout);
        shimmerEffect = findViewById(R.id.shimmerEffect);
        progressBarBottom = findViewById(R.id.progressBarBottom);

        back.setOnClickListener(view -> finish());
        leadsList =new ArrayList<>();

        leadsAdapter = new LeadsAdapter(LeadsList.this,leadsList);
        leadsRecyclerView.setAdapter(leadsAdapter);
        setupRecyclerView();
    }
    private void setupRecyclerView() {

        leadsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        leadsRecyclerView.hasFixedSize();

        leadsRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int totalItemCount = layoutManager.getItemCount();
                int lastVisibleItem = layoutManager.findLastCompletelyVisibleItemPosition();

                if (!isLoading && totalItemCount <= (lastVisibleItem + 5)) {
                    getLeadsData(); // Load more items
                }
            }
        });

        getLeadsData();

    }



    private DocumentSnapshot lastVisible; // Last visible document
    private boolean isLoading = false; // Flag to track loading state

    private void getLeadsData() {
        if (isLoading) return; // Prevent multiple simultaneous loads
        isLoading = true;

        Log.d(TAG, "getLeadsData: "+leadsList.size());


        Query query = FirebaseFirestore.getInstance().collection("LeadUsers")
                .whereEqualTo("ownerId", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(5);

        if (lastVisible != null) {
            query = query.startAfter(lastVisible);
        }

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                if (!queryDocumentSnapshots.isEmpty()) {
                    lastVisible = queryDocumentSnapshots.getDocuments()
                            .get(queryDocumentSnapshots.size() - 1);

                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()){
                        LeadHolder leadHolder = document.toObject(LeadHolder.class);
                        leadHolder.setDocID(document.getId());
                        leadsList.add(leadHolder);
                    }

                    Log.d(TAG, "onSuccess: "+leadsList.size());
                    leadsAdapter.notifyDataSetChanged();
                    emptyLayout.setVisibility(View.GONE);
                }else {
                    if (lastVisible==null){
                        emptyLayout.setVisibility(View.VISIBLE);
                    }else {
                        emptyLayout.setVisibility(View.GONE);
                    }

                }
                shimmerEffect.setVisibility(View.GONE);
                leadsRecyclerView.setVisibility(View.VISIBLE);
                progressBarBottom.setVisibility(View.GONE);
                isLoading = false;
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("addOnFailureListener", "onFailure: " + e.getLocalizedMessage());
                isLoading = false;
            }
        });
    }


} 