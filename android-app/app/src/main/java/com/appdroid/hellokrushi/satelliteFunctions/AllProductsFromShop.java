package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import com.appdroid.hellokrushi.Adapter.ProductAdapter;
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.reactivex.annotations.NonNull;

public class AllProductsFromShop extends AppCompatActivity {

    private static final String TAG = "AllProductsFromShopTAG";
    private RecyclerView recyclerViewForProducts;
    private ProductAdapter productAdapter;
    private List<ProductHolder> productsList;
    private boolean isFetching = false;
    private DocumentSnapshot lastVisibleProduct;
    ShopHolder shopHolder;
    TextView toolbarTitle;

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
        setContentView(R.layout.activity_all_products_from_shop);

        shopHolder = (ShopHolder) getIntent().getSerializableExtra("all");

        toolbarTitle = findViewById(R.id.toolbarTitle);

        productsList = new ArrayList<>();

        recyclerViewForProducts = findViewById(R.id.recyclerViewForProducts);
        recyclerViewForProducts.setLayoutManager(new GridLayoutManager(this,2));
        productAdapter = new ProductAdapter(productsList, this, "instant");
        recyclerViewForProducts.setAdapter(productAdapter);

        toolbarTitle.setText(shopHolder.getShopName());


        fetchProducts();
        setupPagination();

    }


    private void fetchProducts() {
        if (isFetching) {
            return;
        }
        isFetching = true;

        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING)
                .whereEqualTo("shopID", shopHolder.getDocID())
                .limit(8);

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                productsList.clear();
                for (DocumentSnapshot document : task.getResult()) {
                    ProductHolder product = document.toObject(ProductHolder.class);
                    productsList.add(product);
                }
                lastVisibleProduct = task.getResult().getDocuments().get(task.getResult().size() - 1);
                productAdapter.notifyDataSetChanged();
            } else {
                Log.d("Firestore Error", task.getException().getMessage());
            }
            isFetching = false;
        });
    }

    private void setupPagination() {
        recyclerViewForProducts.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!recyclerView.canScrollVertically(1) && !isFetching) { // Check if at the bottom
                    loadMoreProducts();
                }
            }
        });
    }

    private void loadMoreProducts() {
        if (lastVisibleProduct == null) {
            return; // No more data to load
        }

        isFetching = true;
        Query nextQuery = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING)
                .whereEqualTo("shopID", shopHolder.getDocID())
                .startAfter(lastVisibleProduct)
                .limit(8);

        nextQuery.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (DocumentSnapshot document : task.getResult()) {
                    ProductHolder product = document.toObject(ProductHolder.class);
                    productsList.add(product);
                }
                if (!task.getResult().isEmpty()) {
                    lastVisibleProduct = task.getResult().getDocuments().get(task.getResult().size() - 1);
                } else {
                    lastVisibleProduct = null; // No more data to load
                }
                Log.d(TAG, "loadMoreProducts: "+productsList.size());


                productAdapter.notifyDataSetChanged();
            } else {
                Log.d("Firestore Pagination", task.getException().getMessage());
            }
            isFetching = false;
        });
    }


}