package com.appdroid.hellokrushi.ECommers;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.ECommers.Adepters.LeadsAdapter;
import com.appdroid.hellokrushi.ECommers.Adepters.QuerysAdapter;
import com.appdroid.hellokrushi.ECommers.Holders.LeadHolder;
import com.appdroid.hellokrushi.ECommers.Holders.QueryHolder;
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

public class QueryActivity extends AppCompatActivity {

    private ImageView back;
    private TextView toolbarTitle;
    private RecyclerView leadsRecyclerView;
    private RelativeLayout emptyLayout;
    private ShimmerFrameLayout shimmerEffect;
    private LottieAnimationView progressBarBottom;
    private QuerysAdapter leadsAdapter;
    private List<QueryHolder> queryHolderList;
    private String TAG = "QueryActivityTAG";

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
        setContentView(R.layout.activity_querys_activty);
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
        queryHolderList =new ArrayList<>();

        leadsAdapter = new QuerysAdapter(QueryActivity.this,queryHolderList);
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

        Log.d(TAG, "getLeadsData: "+queryHolderList.size());


        Query query = FirebaseFirestore.getInstance().collection("ReviesFromShopUsers")
                .whereEqualTo("storeAuthId", FirebaseAuth.getInstance().getCurrentUser().getUid())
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
                        QueryHolder queryHolder = document.toObject(QueryHolder.class);
                        queryHolder.setDocID(document.getId());
                        queryHolderList.add(queryHolder);
                    }

                    Log.d(TAG, "onSuccess: "+queryHolderList.size());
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