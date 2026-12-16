package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.appdroid.hellokrushi.Adapter.ReviewAdapter;
import com.appdroid.hellokrushi.Holder.Review;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class NewSatelliteService extends AppCompatActivity {
    private ImageView back;
    private RecyclerView recyclerView;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;
    private FirebaseFirestore db;
    Button submitBTN;

    private LinearLayout agriDoctor, agriDoctorExpanded;
    private LinearLayout videoCalls, videoCallsExpanded;
    private LinearLayout soilReport, soilReportExpanded;
    private LinearLayout pestAndDisease, pestAndDiseaseExpanded;
    private LinearLayout imageAdvisory, imageAdvisoryExpanded;
    private LinearLayout cropCalender, cropCalenderExpanded;
    private LinearLayout soilMoisture, soilMoistureExpanded;
    private LinearLayout irrigation, irrigationExpanded;
    private LinearLayout weatherData, weatherDataExpanded;
    private LinearLayout cropHealth, cropHealthExpanded;
    private LinearLayout LSWI, LSWIExpanded;

    private boolean isAgriDoctorVisible = false;
    private boolean isVideoCallsVisible = false;
    private boolean isSoilReportVisible = false;
    private boolean isPestAndDiseaseVisible = false;
    private boolean isImageAdvisoryVisible = false;
    private boolean isCropCalenderVisible = false;
    private boolean isSoilMoistureVisible = false;
    private boolean isIrrigationVisible = false;
    private boolean isWeatherDataVisible = false;
    private boolean isCropHealthVisible = false;
    private boolean isLSWIVisible = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_satellite_service);

        initializeVariable();
        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.reviewRecycler);

        submitBTN = findViewById(R.id.submitBTN);

        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(reviewList, NewSatelliteService.this);
        recyclerView.setAdapter(reviewAdapter);

        submitBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(NewSatelliteService.this, SelectFarmDetails.class));
            }
        });

        toggleVisibility(agriDoctor, agriDoctorExpanded, new boolean[]{isAgriDoctorVisible});
        toggleVisibility(videoCalls, videoCallsExpanded, new boolean[]{isVideoCallsVisible});
        toggleVisibility(soilReport, soilReportExpanded, new boolean[]{isSoilReportVisible});
        toggleVisibility(pestAndDisease, pestAndDiseaseExpanded, new boolean[]{isPestAndDiseaseVisible});
        toggleVisibility(imageAdvisory, imageAdvisoryExpanded, new boolean[]{isImageAdvisoryVisible});
        toggleVisibility(cropCalender, cropCalenderExpanded, new boolean[]{isCropCalenderVisible});
        toggleVisibility(soilMoisture, soilMoistureExpanded, new boolean[]{isSoilMoistureVisible});
        toggleVisibility(irrigation, irrigationExpanded, new boolean[]{isIrrigationVisible});
        toggleVisibility(weatherData, weatherDataExpanded, new boolean[]{isWeatherDataVisible});
        toggleVisibility(cropHealth, cropHealthExpanded, new boolean[]{isCropHealthVisible});
        toggleVisibility(LSWI, LSWIExpanded, new boolean[]{isLSWIVisible});

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        fetchReviews();
    }

    private void toggleVisibility(View layout, final View expandedView, final boolean[] isVisible) {
        layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isVisible[0]) {
                    expandedView.setVisibility(View.GONE);
                } else {
                    expandedView.setVisibility(View.VISIBLE);
                }
                isVisible[0] = !isVisible[0];
            }
        });
    }

    private void initializeVariable() {

        back = findViewById(R.id.back);

        agriDoctor = findViewById(R.id.agriDoctor);
        agriDoctorExpanded = findViewById(R.id.agriDoctorExpanded);
        videoCalls = findViewById(R.id.videoCalls);
        videoCallsExpanded = findViewById(R.id.videoCallsExpanded);
        soilReport = findViewById(R.id.soilReport);
        soilReportExpanded = findViewById(R.id.soilReportExpanded);
        pestAndDisease = findViewById(R.id.pestAndDisease);
        pestAndDiseaseExpanded = findViewById(R.id.pestAndDiseaseExpanded);
        imageAdvisory = findViewById(R.id.imageAdvisory);
        imageAdvisoryExpanded = findViewById(R.id.imageAdvisoryExpanded);
        cropCalender = findViewById(R.id.cropCalender);
        cropCalenderExpanded = findViewById(R.id.cropCalenderExpanded);
        soilMoisture = findViewById(R.id.soilMoisture);
        soilMoistureExpanded = findViewById(R.id.soilMoistureExpanded);
        irrigation = findViewById(R.id.irrigation);
        irrigationExpanded = findViewById(R.id.irrigationExpanded);
        weatherData = findViewById(R.id.weatherData);
        weatherDataExpanded = findViewById(R.id.weatherDataExpanded);
        cropHealth = findViewById(R.id.cropHealth);
        cropHealthExpanded = findViewById(R.id.cropHealthExpanded);
        LSWI = findViewById(R.id.LSWI);
        LSWIExpanded = findViewById(R.id.LSWIExpanded);
    }

    private void fetchReviews() {
        db.collection("Reviews")
                .whereEqualTo("type", "sat")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Review review = document.toObject(Review.class);
                            reviewList.add(review);
                        }
                        Log.d("fetchReviews", "fetchReviews: "+reviewList.size());
                        reviewAdapter.notifyDataSetChanged();
                    } else {
                        // Handle the error
                        Log.d("fetchReviews", "fetchReviews: error");
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d("fetchReviews", "fetchReviews: "+e.getLocalizedMessage());
                    }
                });
    }
}
