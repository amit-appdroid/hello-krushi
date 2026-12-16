package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.FarmsListingAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ViewFarmDetails extends AppCompatActivity implements OnMapReadyCallback, FarmsListingAdapter.OnFarmClickListener {

    String TAG = "ViewFarmDetailsTAG";
    String farmID;
    String apiKey = "7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=";

    private GoogleMap googleMap;
    private TextView tvFarmName, tvFarmCropType, tvVariety, tvFarmArea, tvCropAge, tvSowingDate, tvLocation;
    private Spinner spinnerAreaUnits;
    private double areaInHectares;  // This will hold the area which you will convert according to the selection

    Farm farm;
    RelativeLayout soilReport,soilMoisture,cropHealth,LSWI,cropCalender,irrigationActivity,imageAdvisory,pestAndDisease,weatherData;
    FarmDetails farmDetails;

    Button editFarm;
    String farmFirebaseDocID;

    Dialog progressDialog;
    ImageView back;

    Dialog paymentDialog;
    TextView pay,cancel;
    ImageView lockIconSoilReport, lockIconSoilMoisture, lockIconCropHealth, lockIconLSWI, lockIconCropCalender, lockIconIrrigation, lockIconImageAdvisory, lockIconPestDisease, lockIconWeather;

    String demoFlag;
    RelativeLayout mainLayout;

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

    RecyclerView recyclerView;
    List<Farm> farmList;
    FarmsListingAdapter adapter;
    FirebaseFirestore db;
    ImageView addNewFarm;
    RelativeLayout agriDoctor,videoCalls;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_view_farm_details);

        videoCalls = findViewById(R.id.videoCalls);
        agriDoctor = findViewById(R.id.agriDoctor);

        mainLayout = findViewById(R.id.mainLayout);
        mainLayout.setVisibility(View.GONE);
        back = findViewById(R.id.back);
        farm = getIntent().getParcelableExtra("FARM_DETAILS");
        farmFirebaseDocID = getIntent().getStringExtra("farmFirebaseDocID");
        editFarm = findViewById(R.id.editFarm);

        addNewFarm = findViewById(R.id.addNewFarm);


        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerViewForFarmsList);
        farmList = new ArrayList<>();
        adapter = new FarmsListingAdapter(farmList, ViewFarmDetails.this);

        // Set a horizontal LinearLayoutManager
        LinearLayoutManager horizontalLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(horizontalLayoutManager);
        recyclerView.setAdapter(adapter);
        adapter.setOnFarmClickListener(this);

        //       getDemoFarm();

        /*lockIconSoilReport = findViewById(R.id.lockIcon1);
        lockIconSoilMoisture = findViewById(R.id.lockIcon2);
        lockIconCropHealth = findViewById(R.id.lockIcon3);
        lockIconLSWI = findViewById(R.id.lockIcon4);
        lockIconCropCalender = findViewById(R.id.lockIcon5);
        lockIconIrrigation = findViewById(R.id.lockIcon6);
        lockIconImageAdvisory = findViewById(R.id.lockIcon7);
        lockIconPestDisease = findViewById(R.id.lockIcon8);
        lockIconWeather = findViewById(R.id.lockIcon9);*/

        progressDialog = new Dialog(ViewFarmDetails.this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCancelable(false);
        progressDialog.show();

        if (farm != null) {
            Log.d(TAG, "onCreate: " + farm.getCenter());
        }

        farmID = farm.getFarmID();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        paymentDialog = new Dialog(ViewFarmDetails.this);
        paymentDialog.setContentView(R.layout.sat_payment_dialog);
        cancel = paymentDialog.findViewById(R.id.cancel);
        pay = paymentDialog.findViewById(R.id.pay);

        tvFarmName = findViewById(R.id.tvFarmName);
        tvFarmCropType = findViewById(R.id.tvFarmCropType);
        tvVariety = findViewById(R.id.variety);
        tvFarmArea = findViewById(R.id.tvFarmArea);
        tvCropAge = findViewById(R.id.cropAge);
        tvSowingDate = findViewById(R.id.tvSowingDate);
        tvLocation = findViewById(R.id.tvLocation);
        spinnerAreaUnits = findViewById(R.id.spinnerAreaUnits);
        soilReport = findViewById(R.id.soilReport);
        soilMoisture = findViewById(R.id.soilMoisture);
        cropHealth = findViewById(R.id.cropHealth);
        LSWI = findViewById(R.id.LSWI);
        cropCalender = findViewById(R.id.cropCalender);
        irrigationActivity = findViewById(R.id.irrigationActivity);
        imageAdvisory = findViewById(R.id.imageAdvisory);
        pestAndDisease = findViewById(R.id.pestAndDisease);
        weatherData = findViewById(R.id.weatherData);

        // Setup based on payment status
        //setupLockIcons(farm);

        videoCalls.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {



                if (farm.getStatus().equals("paid")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("http://api.whatsapp.com/send?phone="+"+91"+agriDoctorPhoneNumber + "&text="+agriDoctorVideoCallLink));
                    startActivity(intent);
                } else {
                    showPaymentDialog();
                }


            }
        });

        agriDoctor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (farm.getStatus().equals("paid")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("http://api.whatsapp.com/send?phone="+"+91"+agriDoctorPhoneNumber + "&text="+preDefineMassage));
                    startActivity(intent);
                } else {
                    showPaymentDialog();
                }



            }
        });

        addNewFarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ViewFarmDetails.this, SelectFarmDetails.class));
            }
        });
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        editFarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "CHEANNNNNNNNN : " + farmDetails.getFirebaseDocID());
                Intent i = new Intent(ViewFarmDetails.this, EditFarm.class);
                i.putExtra("FARM_DETAILS", farmDetails);
                i.putExtra("farmFirebaseDocID", farmFirebaseDocID);
                startActivity(i);
            }
        });

        demoFlag = getIntent().getStringExtra("DEMO");

        try {
            if (getIntent().getStringExtra("DEMO").equals("YES")) {
                editFarm.setVisibility(View.GONE);
            }
        } catch (Exception e) {
        }

        soilReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, SoilReport.class);
                    i.putExtra("farmId", farmID);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        soilMoisture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, SoilMoisture.class);
                    i.putExtra("farmId", farmID);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        cropHealth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, CropHealth.class);
                    i.putExtra("farmId", farmID);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        LSWI.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, LSWI.class);
                    i.putExtra("farmId", farmID);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        cropCalender.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Log.d("CropCalenderTAG", "onClick: " + farmDetails.getCropAge());
                    Intent i = new Intent(ViewFarmDetails.this, CropCalender.class);
                    i.putExtra("FARM_DETAILS", farmDetails);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        irrigationActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, IrrigationData.class);
                    i.putExtra("FARM_DETAILS", farmDetails);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        imageAdvisory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, ImageAdvisoryActivity.class);
                    i.putExtra("FARM_DETAILS", farmDetails);
                    i.putExtra("DEMO", demoFlag);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        pestAndDisease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, PestAndDisease.class);
                    i.putExtra("FARM_DETAILS", farmDetails);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        weatherData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (farm.getStatus().equals("paid")) {
                    Intent i = new Intent(ViewFarmDetails.this, WeatherFunctionality.class);
                    i.putExtra("FARM_DETAILS", farmDetails);
                    startActivity(i);
                } else {
                    showPaymentDialog();
                }
            }
        });

        setUpSpinner();

        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ViewFarmDetails.this, SatellitePayment.class);
                i.putExtra("all", farm);
                startActivity(i);
            }
        });

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                paymentDialog.dismiss();
            }
        });


        getAgriDoctorData();
        getFarms();
    }

    //Create method appInstalledOrNot


    String agriDoctorPhoneNumber,agriDoctorVideoCallLink,preDefineMassage;

    private void getAgriDoctorData() {
        DocumentReference documentReference  = FirebaseFirestore.getInstance().collection("AppVersion")
                .document("info");

        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                agriDoctorPhoneNumber = documentSnapshot.getString("agriDoctorPhone");
                agriDoctorVideoCallLink = documentSnapshot.getString("agriDoctorVideoCallLink");
                preDefineMassage = documentSnapshot.getString("preDefineMassage");
            }
        });
    }






    private void getFarms() {
        db.collection("SatToFarm").whereEqualTo("firebaseUserId",
                FirebaseAuth.getInstance().getCurrentUser().getUid()).orderBy("date", Query.Direction.DESCENDING).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Farm farm = document.toObject(Farm.class);
                    farm.setDocID(document.getId());
                    farm.setCrop_type(document.getString("crop_type"));
                    farmList.add(farm);
                }
                adapter.notifyDataSetChanged();
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                Log.w(TAG, "Error getting documents.", task.getException());
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "addOnFailureListener: " + e.getLocalizedMessage());
            }
        });

    }

    private void showPaymentDialog() {
        paymentDialog.show();
    }
/*

    private void setupLockIcons(Farm farm) {
        boolean isPaid = "paid".equals(farm.getStatus());

        Log.d(TAG, "setupLockIcons: "+farm.getStatus());

        lockIconSoilReport.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconSoilMoisture.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconCropHealth.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconLSWI.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconCropCalender.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconIrrigation.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconImageAdvisory.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconPestDisease.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
        lockIconWeather.setVisibility(isPaid ? View.INVISIBLE : View.VISIBLE);
    }
*/

    private void makeModelForFarmDetails(String jsonDetails) {
        try {
            JSONObject jsonObject = new JSONObject(jsonDetails);

            String name = jsonObject.getString("name");
            String cropType = jsonObject.getString("crop_type");
            String variety = jsonObject.optString("variety", "Not specified");
            double area = jsonObject.getDouble("area");
            int cropAge = jsonObject.optInt("crop_stage", 0);
            String sowingDate = jsonObject.getString("Sowing_date");
            String location = jsonObject.getString("District") + ", " + jsonObject.getString("State");

            JSONObject geoJson = jsonObject.getJSONObject("geo_json");
            JSONObject geometry = geoJson.getJSONObject("geometry");
            JSONArray coordinatesArray = geometry.getJSONArray("coordinates").getJSONArray(0);
            List<LatLng> boundaryPoints = new ArrayList<>();
            for (int i = 0; i < coordinatesArray.length(); i++) {
                JSONArray coordinatePair = coordinatesArray.getJSONArray(i);
                double lat = coordinatePair.getDouble(1);
                double lng = coordinatePair.getDouble(0);
                boundaryPoints.add(new LatLng(lat, lng));
            }

            LatLng center = getPolygonCentroid(boundaryPoints);

            farmDetails = new FarmDetails(farmID, name, cropType, variety, area,
                    cropAge, sowingDate, location, boundaryPoints, center);

            farmDetails.setFirebaseDocID(farmFirebaseDocID);

            Log.d(TAG, "makeModelForFarmDetails: " + farmDetails.getFirebaseDocID());

        } catch (JSONException e) {
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
        }
    }

    private void fetchFarmDetails(String farmID, String apiKey) {
        Log.d(TAG, "fetchFarmDetails: " + farmID + " api key " + apiKey);
        String url = "https://micro.satyukt.com/showPolygon?farmID=" + farmID + "&key=" + apiKey;

        RequestQueue queue = Volley.newRequestQueue(this);
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Farm details fetched: " + response);
                        processFarmDetails(response);
                        makeModelForFarmDetails(response);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error fetching farm details: " + error.toString());
                Toast.makeText(ViewFarmDetails.this, "Failed to fetch farm details", Toast.LENGTH_SHORT).show();
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }

    private void processFarmDetails(String jsonDetails) {
        try {
            JSONObject jsonObject = new JSONObject(jsonDetails);
            JSONObject geoJson = jsonObject.getJSONObject("geo_json");
            JSONObject geometry = geoJson.getJSONObject("geometry");
            JSONArray coordinatesArray = geometry.getJSONArray("coordinates").getJSONArray(0);
            String farmName = jsonObject.getString("name"); // Get farm name from JSON

            JSONArray centerArray = jsonObject.getJSONArray("Center");
            LatLng center = new LatLng(centerArray.getDouble(1), centerArray.getDouble(0)); // Note the order of lat and lng

            List<LatLng> polygonPoints = new ArrayList<>();
            for (int i = 0; i < coordinatesArray.length(); i++) {
                JSONArray coordinatePair = coordinatesArray.getJSONArray(i);
                double lng = coordinatePair.getDouble(0);
                double lat = coordinatePair.getDouble(1);
                polygonPoints.add(new LatLng(lat, lng));
            }

            if (!polygonPoints.isEmpty()) {
                drawPolygonOnMap(polygonPoints, farmName, center);

                tvFarmName.setText(jsonObject.getString("name"));
                tvFarmCropType.setText(jsonObject.getString("crop_type"));

                if (!jsonObject.getString("variety").equals("")) {
                    tvVariety.setText(jsonObject.optString("variety", "Not specified"));
                } else {
                    tvVariety.setText("None");
                }
                areaInHectares = jsonObject.getDouble("area");

                tvFarmArea.setText(String.format("%.2f Acre", jsonObject.getDouble("area")));
                tvCropAge.setText(jsonObject.optInt("crop_stage", 0) + " days");
                tvSowingDate.setText(jsonObject.getString("Sowing_date"));
                tvLocation.setText(jsonObject.getString("District") + ", " + jsonObject.getString("State"));

                progressDialog.dismiss();
                mainLayout.setVisibility(View.VISIBLE);
            }
        } catch (JSONException e) {
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        // Configure the map as needed
        this.googleMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE); // Set map type to satellite

        fetchFarmDetails(farmID, apiKey);
    }

    private void drawPolygonOnMap(List<LatLng> polygonPoints, String farmName, LatLng center) {
        // Add the polygon to the map
        PolygonOptions polygonOptions = new PolygonOptions();
        polygonOptions.addAll(polygonPoints);
        polygonOptions.strokeColor(Color.RED); // Line color
        polygonOptions.fillColor(0x7F00FF00); // Fill color with some transparency
        googleMap.addPolygon(polygonOptions);

        LatLng centroid = getPolygonCentroid(polygonPoints);
        MarkerOptions markerOptions = new MarkerOptions()
                .position(centroid)
                .title(farmName)
                .visible(true);

        Marker marker = googleMap.addMarker(markerOptions);
        marker.showInfoWindow();

        // Adjust the view to the polygon
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        for (LatLng point : polygonPoints) {
            builder.include(point);
        }
        LatLngBounds bounds = builder.build();
        int padding = 30; // adjust padding as needed
        googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
    }

    private LatLng getPolygonCentroid(List<LatLng> points) {
        double latitude = 0;
        double longitude = 0;
        int n = points.size();

        for (LatLng point : points) {
            latitude += point.latitude;
            longitude += point.longitude;
        }

        return new LatLng(latitude / n, longitude / n);
    }

    private void setUpSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.area_units, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAreaUnits.setAdapter(adapter);
        spinnerAreaUnits.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateAreaDisplay(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void updateAreaDisplay(int unitType) {
        double areaInAcres = areaInHectares * 2.47105;  // Convert initial area from hectares to acres

        double area = 0;
        switch (unitType) {
            case 0: // हेक्टर
                area = areaInAcres / 2.47105;  // Convert back from acres to hectares
                break;
            case 1: // एकर
                area = areaInAcres;  // Already in acres, no conversion needed
                break;
            case 2: // चौरस मीटर
                area = areaInAcres * 4046.86;  // Convert acres to square meters
                break;
            case 3: // चौरस किलोमीटर
                area = areaInAcres / 247.105;  // Convert acres to square kilometers
                break;
            case 4: // चौरस फूट
                area = areaInAcres * 43560;  // Convert acres to square feet
                break;
            case 5: // चौरस यार्ड
                area = areaInAcres * 4840;  // Convert acres to square yards
                break;
            case 6: // चौरस मैल
                area = areaInAcres / 640;  // Convert acres to square miles
                break;
            case 7: // गुंठा
                area = areaInAcres * 40;  // Convert acres to guntha
                break;
            case 8: // बिघा
                area = areaInAcres / 1.5983;  // Convert acres to bigha, assuming 1 acre = 1.5983 bigha (standard in some parts of India, check local conversions)
                break;
        }
        tvFarmArea.setText(String.format(Locale.getDefault(), "%.2f", area) + " " + spinnerAreaUnits.getSelectedItem().toString());
    }

    @Override
    public void onFarmClick(Farm farm) {
        // Update the farmID and fetch the new farm details
        this.farmID = farm.getFarmID();
        this.farm = farm;
        progressDialog.show();
        fetchFarmDetails(farmID, apiKey);
        //setupLockIcons(farm);
    }
}
