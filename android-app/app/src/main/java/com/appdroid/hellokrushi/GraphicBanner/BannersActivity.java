package com.appdroid.hellokrushi.GraphicBanner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class BannersActivity extends AppCompatActivity {
    private ShimmerFrameLayout shimmerEffect1, shimmerEffect2, shimmerEffectAllGraphic;
    private RelativeLayout catLayout1, catLayout2, layoutLast;
    private RecyclerView cat1RecyclerView, cat2RecyclerView, allCatRecyclerView;
    private List<BannerHolder> bannerList1, bannerList2, allBannerList;
    private BannerAdapter bannerAdapter1, bannerAdapter2;
    private AllBannerAdapter allAdapter;
    private TextView txtCat1, txtCat2, viewMoreCat1, viewMoreCat2;
    private String cat1, cat2, catDocId1, catDocId2;
    private LinearLayout loadMoreImages;
    ImageView backLayout;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_banners);
        backLayout = findViewById(R.id.back);

        findViews();
        viewMoreCat1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(BannersActivity.this, GraphicList.class);
                i.putExtra("category",catDocId1);
                startActivity(i);
            }
        });
        viewMoreCat2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(BannersActivity.this, GraphicList.class);
                i.putExtra("category",catDocId2);
                startActivity(i);
            }
        });
        loadMoreImages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(BannersActivity.this, GraphicList.class);
                i.putExtra("category","all");
                startActivity(i);
            }
        });

        backLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void getFirstScroll() {
        Query query = FirebaseFirestore.getInstance().collection("BannerCategory").whereEqualTo("prNo",1);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    catDocId1 = documentSnapshot.getId();
                    Log.d("TAG", "catDocId: "+catDocId1);
                    if (catDocId1 != null) {
                        getBanners(catDocId1,"scroll1");
                        cat1 = documentSnapshot.getString("name");
                        txtCat1.setText(cat1);
                    }
                }
                getSecondScroll();
            }
        });
    }

    private void getSecondScroll() {
        Query query = FirebaseFirestore.getInstance().collection("BannerCategory").whereEqualTo("prNo",2);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    catDocId2 = documentSnapshot.getId();
                    Log.d("TAG", "catDocId: "+catDocId2);
                    if (catDocId2 != null) {
                        getBanners(catDocId2,"scroll2");
                        cat2 = documentSnapshot.getString("name");
                        txtCat2.setText(cat2);
                    }
                }
            }
        });
    }

    private void getBanners(String catDocId, String scroll) {
        Query query = FirebaseFirestore.getInstance().collection("BannerContent").whereEqualTo("categoryId",catDocId).limit(6);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                String catDocId;
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    BannerHolder bannerHolder = documentSnapshot.toObject(BannerHolder.class);
                    if(scroll.equals("scroll1")) {
                        bannerList1.add(bannerHolder);
                    }else{
                        bannerList2.add(bannerHolder);
                    }
                    Log.d("TAG", "catDocId: "+bannerHolder.imageName);
                }
                if(scroll.equals("scroll1")) {
                    bannerAdapter1 = new BannerAdapter(bannerList1, BannersActivity.this);
                    cat1RecyclerView.setAdapter(bannerAdapter1);
                    shimmerEffect1.setVisibility(View.GONE);
                    catLayout1.setVisibility(View.VISIBLE);
                }else{
                    bannerAdapter2 = new BannerAdapter(bannerList2, BannersActivity.this);
                    cat2RecyclerView.setAdapter(bannerAdapter2);
                    shimmerEffect2.setVisibility(View.GONE);
                    catLayout2.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void findViews() {
        shimmerEffect1 = findViewById(R.id.shimmerEffect1);
        shimmerEffect2 = findViewById(R.id.shimmerEffect2);
        shimmerEffectAllGraphic = findViewById(R.id.shimmerEffectAllGraphic);
        catLayout1 = findViewById(R.id.catLayout1);
        catLayout2 = findViewById(R.id.catLayout2);
        layoutLast = findViewById(R.id.layoutLast);
        allCatRecyclerView = findViewById(R.id.allImageRecyclerView);
        allBannerList = new ArrayList<>();
        allCatRecyclerView.hasFixedSize();
        allCatRecyclerView.setLayoutManager(new GridLayoutManager(BannersActivity.this,3));
        cat1RecyclerView = findViewById(R.id.cat1RecyclerView);
        bannerList1 = new ArrayList<>();
        cat1RecyclerView.hasFixedSize();
        cat1RecyclerView.setLayoutManager(new LinearLayoutManager(BannersActivity.this,LinearLayoutManager.HORIZONTAL,false));
        cat2RecyclerView = findViewById(R.id.cat2RecyclerView);
        bannerList2 = new ArrayList<>();
        cat2RecyclerView.hasFixedSize();
        cat2RecyclerView.setLayoutManager(new LinearLayoutManager(BannersActivity.this,LinearLayoutManager.HORIZONTAL,false));
        txtCat1 = findViewById(R.id.txtCat1);
        txtCat2 = findViewById(R.id.txtCat2);
        viewMoreCat1 = findViewById(R.id.viewMoreCat1);
        viewMoreCat2 = findViewById(R.id.viewMoreCat2);
        loadMoreImages = findViewById(R.id.loadMoreImages);

        getFirstScroll();
        getAllBanners();
    }

    private void getAllBanners() {
        Query query = FirebaseFirestore.getInstance().collection("BannerContent").orderBy("date", Query.Direction.DESCENDING).limit(15);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    BannerHolder bannerHolder = documentSnapshot.toObject(BannerHolder.class);
                    allBannerList.add(bannerHolder);
                    Log.d("TAG", "catDocId: "+bannerHolder.imageName);
                }
                allAdapter = new AllBannerAdapter(allBannerList, BannersActivity.this);
                allCatRecyclerView.setAdapter(allAdapter);
                shimmerEffectAllGraphic.setVisibility(View.GONE);
                layoutLast.setVisibility(View.VISIBLE);
            }
        });
    }
    
}