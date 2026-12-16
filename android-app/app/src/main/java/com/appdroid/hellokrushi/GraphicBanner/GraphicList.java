package com.appdroid.hellokrushi.GraphicBanner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class GraphicList extends AppCompatActivity {

    private ShimmerFrameLayout shimmerEffect;
    private RecyclerView recyclerView;
    private List<BannerHolder> graphicsList;
    private AllBannerAdapter adapter;
    private String catDocID;
    private ImageView back;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graphic_list);

        catDocID = getIntent().getStringExtra("category");
        back = findViewById(R.id.back);

        shimmerEffect = findViewById(R.id.shimmerEffect);
        recyclerView = findViewById(R.id.recyclerView);
        graphicsList = new ArrayList<>();

        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new GridLayoutManager(GraphicList.this,3));

        getGraphics();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void getGraphics() {
        Query query;
        if (catDocID.equals("all")) {
            query = FirebaseFirestore.getInstance().collection("BannerContent").orderBy("date", Query.Direction.DESCENDING).limit(18);
        }else{
            query = FirebaseFirestore.getInstance().collection("BannerContent").whereEqualTo("categoryId", catDocID).limit(18);
        }
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    BannerHolder bannerHolder = documentSnapshot.toObject(BannerHolder.class);
                    graphicsList.add(bannerHolder);
                    Log.d("TAG", "catDocId: "+bannerHolder.imageName);
                }
                adapter = new AllBannerAdapter(graphicsList, GraphicList.this);
                recyclerView.setAdapter(adapter);
                shimmerEffect.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });
    }
}