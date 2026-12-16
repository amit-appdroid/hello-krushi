package com.appdroid.hellokrushi.DroneBooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;

import com.appdroid.hellokrushi.Adapter.ReviewAdapter;
import com.appdroid.hellokrushi.Holder.Review;
import com.appdroid.hellokrushi.R;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DroneBooking extends AppCompatActivity {

    private ImageView droneImage,back;
    private TextView droneDescription;
    private EditText inputFarmArea;
    private Button btnNext;
    String localeName;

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
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;
    RecyclerView recyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_drone_booking);


        recyclerView = findViewById(R.id.droneReviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));


        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(reviewList, DroneBooking.this);
        recyclerView.setAdapter(reviewAdapter);

        back = findViewById(R.id.back);
        droneImage = findViewById(R.id.droneImage);
        droneDescription = findViewById(R.id.droneDescription);
        inputFarmArea = findViewById(R.id.inputFarmArea);
        btnNext = findViewById(R.id.btnNext);

        // droneDescription.setText(getString(R.string.drone_service_description));

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
             /*   String farmArea = inputFarmArea.getText().toString();
                if (!farmArea.isEmpty() && isValidArea(farmArea)) {
                    // Proceed with booking logic
                    bookDroneService(farmArea);
                } else {
                    // Show error to user
                    inputFarmArea.setError(getString(R.string.please_enter_a_valid_farm_area));
                    inputFarmArea.requestFocus();
                }*/
                Intent intent =  new Intent(DroneBooking.this,Order.class);
                intent.putExtra("all",droneInfoHolder);
                startActivity(intent);
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        getDroneInfo();
        fetchReviews();
    }




    private void fetchReviews() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Reviews")
                .whereEqualTo("type", "drone")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Review review = document.toObject(Review.class);
                            reviewList.add(review);
                        }
                        reviewAdapter.notifyDataSetChanged();
                    } else {
                        // Handle the error
                    }
                });
    }

    DroneInfoHolder droneInfoHolder;
    private void getDroneInfo() {
        DocumentReference documentReference = FirebaseFirestore.getInstance().collection("DroneInfo")
                .document("dkOBGQ8JCu3yYlgQQyIA");

        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                droneInfoHolder = documentSnapshot.toObject(DroneInfoHolder.class);
                droneInfoHolder.setDocID(documentSnapshot.getId());
                setUpData(droneInfoHolder);
            }
        });
    }

    private void setUpData(DroneInfoHolder droneInfoHolder) {
        Glide.with(DroneBooking.this).load(droneInfoHolder.getImg()).into(droneImage);

        if (localeName.equals("mr")){
            droneDescription.setText(droneInfoHolder.getDescriptionMarathi());
        }else {
            droneDescription.setText(droneInfoHolder.getDescription());
        }

    }

    private boolean isValidArea(String area) {
        // Implement your validation logic here
        // For example, check if the area is a number and greater than a minimum size
        try {
            double farmArea = Double.parseDouble(area);
            return farmArea >= 1; // assuming 1 acre is the minimum required
        } catch (NumberFormatException e) {
            return false;
        }
    }
    private void bookDroneService(String farmArea) {

        Intent intent = new Intent(DroneBooking.this, ConfirmationActivity.class);
        intent.putExtra("area",inputFarmArea.getText().toString());
        intent.putExtra("all",droneInfoHolder);
        startActivity(intent);
    }
}