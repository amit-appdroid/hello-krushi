package com.appdroid.hellokrushi.DroneBooking;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.appdroid.hellokrushi.DroneBooking.Adepter.DroneOrderAdapter;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.DroneBooking.Holders.DroneOrder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class DroneOrders extends AppCompatActivity {

    private static final String TAG = "DroneOrders";
    private RecyclerView ordersRecyclerView;
    private DroneOrderAdapter orderAdapter;
    private List<DroneOrder> orderList;
    private FirebaseFirestore db;
    private DocumentSnapshot lastVisible;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private final int limit = 10; // Define the limit for pagination
    private View progressBarBottom;
    private View emptyLayout;
    private View shimmerEffect;

    ImageView back;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drone_orders);
        back = findViewById(R.id.back);

        db = FirebaseFirestore.getInstance();
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView);
        progressBarBottom = findViewById(R.id.progressBarBottom);
        emptyLayout = findViewById(R.id.emptyLayout);
        shimmerEffect = findViewById(R.id.shimmerEffect);

        orderList = new ArrayList<>();
        orderAdapter = new DroneOrderAdapter(orderList);

        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        ordersRecyclerView.setAdapter(orderAdapter);


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        loadInitialOrders();

        ordersRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null && layoutManager.findLastCompletelyVisibleItemPosition() == orderList.size() - 1) {
                    if (!isLoading && !isLastPage) {
                        loadMoreOrders();
                    }
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            super.onBackPressed();
        } else {
            Intent intent = new Intent(DroneOrders.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finishAffinity();
        }
    }
    private void loadInitialOrders() {
        isLoading = true;
        shimmerEffect.setVisibility(View.VISIBLE);

        Query query = db.collection("DroneBookings")
                .orderBy("date", Query.Direction.DESCENDING)
                .whereEqualTo("userId", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .limit(limit);

        query.get().addOnCompleteListener(task -> {
            isLoading = false;
            shimmerEffect.setVisibility(View.GONE);

            if (task.isSuccessful()) {
                QuerySnapshot querySnapshot = task.getResult();
                if (!querySnapshot.isEmpty()) {
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        DroneOrder order = document.toObject(DroneOrder.class);
                        orderList.add(order);
                    }
                    lastVisible = querySnapshot.getDocuments().get(querySnapshot.size() - 1);
                    orderAdapter.notifyDataSetChanged();
                    emptyLayout.setVisibility(View.GONE);

                    if (querySnapshot.size() < limit) {
                        isLastPage = true;
                    }
                } else {
                    emptyLayout.setVisibility(View.VISIBLE);
                }
            } else {
                Toast.makeText(DroneOrders.this, "Failed to load orders", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Error getting documents: ", task.getException());
            }
        });
    }

    private void loadMoreOrders() {
        if (lastVisible == null) return;

        isLoading = true;
        progressBarBottom.setVisibility(View.VISIBLE);

        Query query = db.collection("DroneBookings")
                .orderBy("date", Query.Direction.DESCENDING)
                .whereEqualTo("userId", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .startAfter(lastVisible)
                .limit(limit);

        query.get().addOnCompleteListener(task -> {
            isLoading = false;
            progressBarBottom.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                QuerySnapshot querySnapshot = task.getResult();
                if (!querySnapshot.isEmpty()) {
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        DroneOrder order = document.toObject(DroneOrder.class);
                        orderList.add(order);
                    }
                    lastVisible = querySnapshot.getDocuments().get(querySnapshot.size() - 1);
                    orderAdapter.notifyDataSetChanged();

                    if (querySnapshot.size() < limit) {
                        isLastPage = true;
                    }
                } else {
                    isLastPage = true;
                }
            } else {
                Toast.makeText(DroneOrders.this, "Failed to load more orders", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Error getting documents: ", task.getException());
            }
        });
    }
}
