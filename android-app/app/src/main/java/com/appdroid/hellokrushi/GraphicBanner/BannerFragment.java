package com.appdroid.hellokrushi.GraphicBanner;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class BannerFragment extends Fragment {

    private ShimmerFrameLayout shimmerEffect1, shimmerEffect2, shimmerEffectAllGraphic;
    private RelativeLayout catLayout1, catLayout2, layoutLast;
    private RecyclerView cat1RecyclerView, cat2RecyclerView, allCatRecyclerView;
    private List<BannerHolder> bannerList1, bannerList2, allBannerList;
    private BannerAdapter bannerAdapter1, bannerAdapter2;
    private AllBannerAdapter allAdapter;
    private TextView txtCat1, txtCat2, viewMoreCat1, viewMoreCat2;
    private String cat1, cat2, catDocId1, catDocId2;
    private LinearLayout loadMoreImages;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_banner, container, false);

        findViews(view);
        viewMoreCat1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), GraphicList.class);
                i.putExtra("category",catDocId1);
                startActivity(i);
            }
        });
        viewMoreCat2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), GraphicList.class);
                i.putExtra("category",catDocId2);
                startActivity(i);
            }
        });
        loadMoreImages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), GraphicList.class);
                i.putExtra("category","all");
                startActivity(i);
            }
        });
        return view;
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
                    bannerAdapter1 = new BannerAdapter(bannerList1, getContext());
                    cat1RecyclerView.setAdapter(bannerAdapter1);
                    shimmerEffect1.setVisibility(View.GONE);
                    catLayout1.setVisibility(View.VISIBLE);
                }else{
                    bannerAdapter2 = new BannerAdapter(bannerList2, getContext());
                    cat2RecyclerView.setAdapter(bannerAdapter2);
                    shimmerEffect2.setVisibility(View.GONE);
                    catLayout2.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void findViews(View view) {
        shimmerEffect1 = view.findViewById(R.id.shimmerEffect1);
        shimmerEffect2 = view.findViewById(R.id.shimmerEffect2);
        shimmerEffectAllGraphic = view.findViewById(R.id.shimmerEffectAllGraphic);
        catLayout1 = view.findViewById(R.id.catLayout1);
        catLayout2 = view.findViewById(R.id.catLayout2);
        layoutLast = view.findViewById(R.id.layoutLast);
        allCatRecyclerView = view.findViewById(R.id.allImageRecyclerView);
        allBannerList = new ArrayList<>();
        allCatRecyclerView.hasFixedSize();
        allCatRecyclerView.setLayoutManager(new GridLayoutManager(getContext(),3));
        cat1RecyclerView = view.findViewById(R.id.cat1RecyclerView);
        bannerList1 = new ArrayList<>();
        cat1RecyclerView.hasFixedSize();
        cat1RecyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL,false));
        cat2RecyclerView = view.findViewById(R.id.cat2RecyclerView);
        bannerList2 = new ArrayList<>();
        cat2RecyclerView.hasFixedSize();
        cat2RecyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL,false));
        txtCat1 = view.findViewById(R.id.txtCat1);
        txtCat2 = view.findViewById(R.id.txtCat2);
        viewMoreCat1 = view.findViewById(R.id.viewMoreCat1);
        viewMoreCat2 = view.findViewById(R.id.viewMoreCat2);
        loadMoreImages = view.findViewById(R.id.loadMoreImages);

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
                    allAdapter = new AllBannerAdapter(allBannerList, getContext());
                    allCatRecyclerView.setAdapter(allAdapter);
                    shimmerEffectAllGraphic.setVisibility(View.GONE);
                    layoutLast.setVisibility(View.VISIBLE);
            }
        });
    }
}