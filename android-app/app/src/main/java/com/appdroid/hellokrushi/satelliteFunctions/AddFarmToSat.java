package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropHolder;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.maps.android.SphericalUtil;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


import android.widget.Toast;

import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.OnMapsSdkInitializedCallback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import in.galaxyofandroid.spinerdialog.OnSpinerItemClick;
import in.galaxyofandroid.spinerdialog.SpinnerDialog;


public class AddFarmToSat extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapLoadedCallback,
        OnMapsSdkInitializedCallback
        ,GoogleMap.OnMarkerDragListener,GoogleMap.OnMarkerClickListener {

    private static final String TAG = "chetanCode";  //ca-app-pub-1728255709313137/6050421885  adid
    SupportMapFragment supportMapFragment;
    FusedLocationProviderClient client;

    LocationRequest mLocationRequest;
    LocationCallback mLocationCallback;

    GoogleMap googleMap;
    Polygon polygon = null;
    Polyline polyline = null;
    List<LatLng> latLngList = new ArrayList();
    List<Marker> markerList = new ArrayList<>();

    Button calculate;
    ImageView currentLocation, close;

    private int checkCode = 0x1;
    ImageView undo, delete, mapView;

    RelativeLayout toolbar,layoutCircumference;
    TextView area;
    ImageView back;

    TextView length;
    PolylineOptions polylineOptions;

    boolean markerFlag = true;
    String userName;
    SharedPreferences sharedPreferences;

    List<CropHolder> cropHolderLists;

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

    private RewardedAd mRewardedAd;
    Button nextButton;
    String localeName;
    ArrayList<String> crops ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
         localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_add_farm_to_sat);
        cropHolderLists = new ArrayList<>();
        crops = new ArrayList<>();

        sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        userName = sharedPreferences.getString("userName","");

        supportMapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        nextButton = findViewById(R.id.nextButton);

        calculate = findViewById(R.id.cal);
        currentLocation = findViewById(R.id.currentLocation);

        undo = findViewById(R.id.undo);
        delete = findViewById(R.id.delete);
        mapView = findViewById(R.id.mapView);
        toolbar = findViewById(R.id.layoutFor);
        area = findViewById(R.id.area);
        length = findViewById(R.id.length);
        layoutCircumference = findViewById(R.id.layoutCircumference);

        back = findViewById(R.id.back);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        client = LocationServices.getFusedLocationProviderClient(this);

        calculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.i(TAG, "computeArea " +   SphericalUtil.computeLength(latLngList));

            }
        });


        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {

                        showDetailsDialog();

                }catch (Exception e){
                    Log.d(TAG, "nextButton: "+e.getLocalizedMessage());
                }

            }
        });

        //setUpAd();

       // setUpRewardedVideoAd();

        undo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (latLngList.size() > 1) {
                    Marker marker = markerList.get(markerList.size() - 1);
                    marker.remove();

                    latLngList.remove((latLngList.size() - 1));
                    markerList.remove((markerList.size() - 1));

                    if (polygon != null) {
                        polygon.remove();
                    }

                    PolygonOptions polygonOptions = new PolygonOptions().addAll(latLngList).clickable(true);
                    polygonOptions.strokeWidth(2);
                    polygonOptions.clickable(true);

                    polygon = googleMap.addPolygon(polygonOptions);
                    polygon.setFillColor(0x7F00FF00);
                    polygon.setStrokeColor(Color.GREEN);
                } else if (latLngList.size() == 1) {

                    for (Marker marker : markerList) {
                        marker.remove();
                    }
                    latLngList.clear();
                    markerList.clear();

                } else {
                    undo.setVisibility(View.GONE);
                }
            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (polygon != null) {
                    polygon.remove();
                }
                for (Marker marker : markerList) {
                    marker.remove();
                }

                markerList.clear();
                latLngList.clear();
                googleMap.clear();
                checkLocationAndTurnOn();

            }
        });

        currentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              /*  if (ActivityCompat.checkSelfPermission(LandMesurement.this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

                    PermissionListener permissionlistener = new PermissionListener() {
                        @Override
                        public void onPermissionGranted() {
                            getCurentLocation();
                        }

                        @Override
                        public void onPermissionDenied(List<String> deniedPermissions) {

                        }
                    };

                    TedPermission.create()
                            .setPermissionListener(permissionlistener)
                            .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                            .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                            .check();



                }else {
                    ActivityCompat.requestPermissions(LandMesurement.this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION},44);
                }*/

                PermissionListener permissionlistener = new PermissionListener() {
                    @Override
                    public void onPermissionGranted() {

                        checkLocationAndTurnOn();

                    }

                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {

                    }
                };

                TedPermission.create()
                        .setPermissionListener(permissionlistener)
                        .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                        .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        .check();

            }
        });

        mapView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(AddFarmToSat.this, mapView);

                // Inflating popup menu from popup_menu.xml file
                popupMenu.getMenuInflater().inflate(R.menu.map_option_item, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {
                        // Toast message on menu item clicked
                        //     Toast.makeText(AddFarmToSat.this, "You Clicked " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();

                        if (menuItem.getTitle().equals("Default")) {
                            googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                        } else if (menuItem.getTitle().equals("Satellite")) {
                            googleMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                        } else if (menuItem.getTitle().equals("Terrain")) {
                            googleMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
                        } else if (menuItem.getTitle().equals("Hybrid")) {
                            googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                        }
                        return true;
                    }
                });
                // Showing the popup menu
                popupMenu.show();
            }
        });

        layoutCircumference.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(AddFarmToSat.this, toolbar);

                popupMenu.getMenuInflater().inflate(R.menu.length_unit_menu, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {

                        if (menuItem.getTitle().equals("मीटर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            length.setText(getString(R.string.length)+String.format("%.2f", SphericalUtil.computeLength(latLngList))+getString(R.string.meter));

                        } else if (menuItem.getTitle().equals("किलोमीटर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            length.setText(getString(R.string.length)+String.format("%.2f", (SphericalUtil.computeLength(latLngList))* 0.001)+getString(R.string.kilometer));

                        }else if (menuItem.getTitle().equals("फूट")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            length.setText(getString(R.string.length)+String.format("%.2f", (SphericalUtil.computeLength(latLngList))* 3.28084)+getString(R.string.feet));


                        }
                        return true;
                    }
                });
                // Showing the popup menu
                popupMenu.show();
            }
        });

        toolbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                PopupMenu popupMenu = new PopupMenu(AddFarmToSat.this, toolbar);

                popupMenu.getMenuInflater().inflate(R.menu.units_menu, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {

                        if (menuItem.getTitle().equals("हेक्टर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format((SphericalUtil.computeArea(latLngList) / 10000)) + getString(R.string.hectare_ha));
                        } else if (menuItem.getTitle().equals("एकर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area )+ df.format((SphericalUtil.computeArea(latLngList) * 0.000247)) + getString(R.string.acre_ac));

                        } else if (menuItem.getTitle().equals("चौरस मीटर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);


                            area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList)) + getString(R.string.sq_mt));

                        } else if (menuItem.getTitle().equals("चौरस किलोमीटर")) {
                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);
                            area.setText(getString(R.string.area) + df.format((SphericalUtil.computeArea(latLngList) / 1000000)) + getString(R.string.sq_km));

                        } else if (menuItem.getTitle().equals("चौरस फूट")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format((SphericalUtil.computeArea(latLngList) * 10.76391)) + getString(R.string.sq_ft));

                        } else if (menuItem.getTitle().equals("चौरस यार्ड")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format((SphericalUtil.computeArea(latLngList) * 1.19599)) + getString(R.string.sq_yard));

                        } else if (menuItem.getTitle().equals("चौरस मैल")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format((SphericalUtil.computeArea(latLngList) * 3.861E-7)) +getString( R.string.sq_mile));

                        } else if (menuItem.getTitle().equals("गुंठा")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format((SphericalUtil.computeArea(latLngList) / 101.17)) + getString(R.string.guntha));

                        } else if (menuItem.getTitle().equals("बिघा")) {
                            double v = (SphericalUtil.computeArea(latLngList) * 0.000247);
                            double finalGuntha = v * 1.6;

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format(finalGuntha) + " बिघा");

                        }
                        return true;
                    }
                });
                // Showing the popup menu
                popupMenu.show();

            }
        });

        PermissionListener permissionlistener = new PermissionListener() {
            @Override
            public void onPermissionGranted() {


                checkLocationAndTurnOn();

            }

            @Override
            public void onPermissionDenied(List<String> deniedPermissions) {

            }
        };

        TedPermission.create()
                .setPermissionListener(permissionlistener)
                .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                .check();
        supportMapFragment.getMapAsync(this);

        inflater = LayoutInflater.from(this);
        dialogView = inflater.inflate(R.layout.dialog_crop_details, null);
        dialogBuilder = new AlertDialog.Builder(this);
        dialogBuilder.setView(dialogView);
        dialog = dialogBuilder.create();
        close = dialogView.findViewById(R.id.close);
         farmsType = dialogView.findViewById(R.id.farmsType);
        cropNameEditText = dialogView.findViewById(R.id.cropNameEditText);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.farm_type, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        farmsType.setAdapter(adapter);
        setupCropNameAutoComplete(cropNameEditText);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        farmsType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedType = parent.getItemAtPosition(position).toString();

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Another interface callback
            }
        });



    }

    private ProgressDialog progressDialog;

    private void showLoadingDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting... Please wait.");
        progressDialog.setCancelable(false);  // Optional: make the dialog non-cancelable
        progressDialog.show();
    }

    private void dismissLoadingDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }


    private void submitFarmDetails(String cropType, List<LatLng> coordinates, String sowingDate, String cropVariety, String farmName) {
        try {
            // Base URL
            String baseUrl = "https://micro.satyukt.com/postjson2";
            if (!coordinates.isEmpty() && !coordinates.get(0).equals(coordinates.get(coordinates.size() - 1))) {
                coordinates.add(coordinates.get(0)); // Add the first point to the end to close the loop
            }
            // Prepare coordinates in the required format and encode
            StringBuilder coordBuilder = new StringBuilder();
            coordBuilder.append("[");
            for (int i = 0; i < coordinates.size(); i++) {
                LatLng point = coordinates.get(i);
                if (i > 0) coordBuilder.append(",");
                coordBuilder.append("[" + point.longitude + "," + point.latitude + "]");
            }

            int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);


            coordBuilder.append("]");
            String encodedCoords = URLEncoder.encode(coordBuilder.toString(), "UTF-8");

            // Prepare other parameters
            String encodedName = URLEncoder.encode(farmName, "UTF-8");
            String encodedCropType = URLEncoder.encode(cropType, "UTF-8");
            String encodedCategory = URLEncoder.encode(selectedType.toLowerCase(), "UTF-8");
            String encodedSowingDate = URLEncoder.encode(sowingDate, "UTF-8");
            String encodedCropVariety = URLEncoder.encode(cropVariety, "UTF-8");
            String encodedKey = URLEncoder.encode("7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=", "UTF-8");

            // Concatenate all parameters to the base URL
            String fullUrl = baseUrl + "?name=" + encodedName + "&coordinates=" + encodedCoords + "&croptype=" + encodedCropType
                    + "&category=" + encodedCategory + "&sowingdate=" + encodedSowingDate + "&crop_variety=" + encodedCropVariety
                    + "&key=" + encodedKey;

            Log.d(TAG, "submitFarmDetails: "+fullUrl);

            // Send GET request
            RequestQueue queue = Volley.newRequestQueue(this);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, fullUrl,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {

                            Log.d("CHETANASHOK", "StringRequest: " + response);
                            saveToFirebase(response,cropType);
                            Toast.makeText(AddFarmToSat.this, "Farm submitted successfully!", Toast.LENGTH_SHORT).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            dismissLoadingDialog();

                            if (error instanceof TimeoutError) {
                                Log.e("CHETANASHOK", "onErrorResponse: " + error.toString());
                                Toast.makeText(AddFarmToSat.this, "Error submitting farm details", Toast.LENGTH_SHORT).show();
                            } else {
                                Log.e("CHETANASHOK", "onErrorResponse: " + error.toString());

                                Toast.makeText(AddFarmToSat.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            }


                        }
                    });
            stringRequest.setRetryPolicy(policy);
            queue.add(stringRequest);
        } catch (UnsupportedEncodingException e) {
            Log.e("CHETANASHOK", "Encoding Error: " + e.getMessage());
        }
    }



    private void saveToFirebase(String response, String cropType) {

        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);

        String  docId =  sharedPreferences.getString("docID","");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray coordinatesArray = jsonObject.getJSONObject("geo_json")
                    .getJSONObject("geometry")
                    .getJSONArray("coordinates")
                    .getJSONArray(0);  // Get the first polygon (outer boundary)

            List<GeoPoint> geoPoints = new ArrayList<>();
            for (int i = 0; i < coordinatesArray.length(); i++) {
                JSONArray coord = coordinatesArray.getJSONArray(i);
                double lat = coord.getDouble(1);
                double lon = coord.getDouble(0);
                geoPoints.add(new GeoPoint(lat, lon));  // Create a GeoPoint for each coordinate
            }

            Map<String, Object> farmData = new HashMap<>();
            farmData.put("name", jsonObject.getString("name"));
            farmData.put("area", jsonObject.getDouble("Area"));

            farmData.put("center", new GeoPoint(jsonObject.getJSONArray("Center").getDouble(1),
                    jsonObject.getJSONArray("Center").getDouble(0)));

            farmData.put("district", jsonObject.getString("District"));
            farmData.put("state", jsonObject.getString("State"));
            farmData.put("crop_type", cropType);
            farmData.put("coordinates", geoPoints);  // Save the list of GeoPoints
            farmData.put("farmID",jsonObject.getString("ID"));
            farmData.put("user_id",jsonObject.getString("user_id"));
            farmData.put("farmType",selectedType);
            farmData.put("status","unpaid");


            // Add a new document with a generated ID in collection "farms"
            db.collection("Userinfo")
                    .document(docId)
                    .collection("SatToFarm")
                    .add(farmData)
                    .addOnSuccessListener(documentReference -> {

                        dismissLoadingDialog();
                        Intent i = new Intent(AddFarmToSat.this,FarmsListFromSat.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finishAffinity();

                        Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                      //  Toast.makeText(getApplicationContext(), "Farm saved to Firestore!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error adding document", e);
                        Toast.makeText(getApplicationContext(), "Error saving farm to Firestore", Toast.LENGTH_SHORT).show();
                    });

        } catch (JSONException e) {
            Log.e(TAG, "Json parsing error: " + e.getMessage());
            Toast.makeText(getApplicationContext(), "Parsing error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }



    LayoutInflater inflater;
    View dialogView;
    AlertDialog.Builder dialogBuilder;
    TextView cropNameEditText;
    String selectedType;
    Spinner farmsType;
    AlertDialog dialog;

    TextInputEditText name,varietyEditText;
    TextView sowingDateEditText;
    Button finishButton;
    private void showDetailsDialog() {
        // Inflate the custom layout for the dialog




        // Access dialog views and set up
        name = dialogView.findViewById(R.id.name);
        varietyEditText = dialogView.findViewById(R.id.varietyEditText);
        sowingDateEditText = dialogView.findViewById(R.id.sowingDateEditText);
        finishButton = dialogView.findViewById(R.id.finishButton);

        finishButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cropName = cropNameEditText.getText().toString();
                String variety = varietyEditText.getText().toString();
                String sowingDate = sowingDateEditText.getText().toString();

                String  farmName = name.getText().toString();

                if (farmName.isEmpty()) {
                    Toast.makeText(AddFarmToSat.this, "Please enter a farm name", Toast.LENGTH_SHORT).show();
                    name.setError("Please enter a farm name");
                    return; // Stop the function execution
                }

                if (cropName.isEmpty()) {
                    Toast.makeText(AddFarmToSat.this, "Please enter a crop name", Toast.LENGTH_SHORT).show();
                    return; // Stop the function execution
                }

                if (selectedType.equals("Select Category")){
                    Toast.makeText(AddFarmToSat.this, "Please select farm category...", Toast.LENGTH_SHORT).show();
                    return; // Stop the function execution
                }

                if (sowingDate.isEmpty()) {
                    Toast.makeText(AddFarmToSat.this, "Please enter a sowing date", Toast.LENGTH_SHORT).show();
                    return; // Stop the function execution
                }





                // Call the API with the data
                showLoadingDialog();  // Show loading dialog
                submitFarmDetails(cropHolderLists.get(cropSelectedPosition).getEnglish(), latLngList, sowingDate, variety,farmName);
            }
        });


        // Set up the sowing date picker
        sowingDateEditText.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                            sowingDateEditText.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                        }
                    }, year, month, day);
                     datePickerDialog.show();
        });

        // Set dialog buttons


        dialogBuilder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        cropNameEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                spinnerDialog.showSpinerDialog();
            }
        });


        dialog.show();
    }


    private void setupCropNameAutoComplete(TextView cropNameEditText) {

        Log.d(TAG, "setupCropNameAutoComplete: "+localeName);


        Query query  = FirebaseFirestore.getInstance().collection("Crops").orderBy("sr", Query.Direction.DESCENDING);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    CropHolder cropHolder = documentSnapshot.toObject(CropHolder.class);
                    cropHolder.setDocId(documentSnapshot.getId());
                    cropHolderLists.add(cropHolder);
                    if (localeName.equals("mr")){
                        crops.add(cropHolder.getMarathi());
                    }else {
                        crops.add(cropHolder.getEnglish());
                    }
                }

                cropNameEditText.setVisibility(View.VISIBLE);
                setUpSeachAbleCropDialog(crops,cropNameEditText);

            }
        });
    }
    SpinnerDialog spinnerDialog;
    private void setUpSeachAbleCropDialog(ArrayList<String> crops, TextView cropNameEditText) {


        spinnerDialog=new SpinnerDialog(AddFarmToSat.this,crops,"Select or Search City"
                ,R.style.DialogAnimations_SmileWindow,"Submit");// With 	Animation

        spinnerDialog.setCancellable(true); // for cancellable
        spinnerDialog.setShowKeyboard(false);// for open keyboard by default


        spinnerDialog.bindOnSpinerListener(new OnSpinerItemClick() {
            @Override
            public void onClick(String item, int position) {
                cropNameEditText.setText(item);
                cropSelectedPosition = position;
            }
        });
    }

    int cropSelectedPosition;

    private void setUpRewardedVideoAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, "ca-app-pub-1728255709313137/6050421885", adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(RewardedAd rewardedAd) {
                mRewardedAd = rewardedAd;
                Log.d("CHETANBHAU", "Ad was loaded.");
                showRewardedVideoAd(); // Show the ad if it's loaded
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.d("CHETANBHAU", loadAdError.getMessage());
                loadMap(); // Load the map directly if ad fails to load
            }
        });
    }

    private void showRewardedVideoAd() {
        if (mRewardedAd != null) {
            mRewardedAd.show(AddFarmToSat.this, rewardItem -> {
                // Handle the reward
                Log.d("CHETANBHAU", "The user earned the reward.");
                loadMap(); // Load the map after showing the ad
            });

            mRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    // Called when ad is dismissed.
                    Log.d("CHETANBHAU", "Ad dismissed fullscreen content.");
                    loadMap(); // Load the map after the ad is dismissed
                }

                @Override
                public void onAdFailedToShowFullScreenContent(AdError adError) {
                    // Called when ad fails to show.
                    Log.e("CHETANBHAU", "Ad failed to show fullscreen content.");
                    loadMap(); // Load the map if ad fails to show
                }
            });
        } else {
            Log.d("CHETANBHAU", "The rewarded ad wasn't ready yet.");
            loadMap(); // Fallback to load the map if ad wasn't ready
        }
    }

    private void loadMap() {
        // Here, you should include your logic to load the map.
        // This can be as simple as calling the method that initializes your map.

    }

    private void checkLocationAndTurnOn() {
        mLocationRequest = LocationRequest.create();
        mLocationRequest.setInterval(60000);
        mLocationRequest.setFastestInterval(5000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder lBuilder = new LocationSettingsRequest.Builder();
        lBuilder.addLocationRequest(mLocationRequest);
        lBuilder.setAlwaysShow(true);

        SettingsClient client = LocationServices.getSettingsClient(this);

        Task<LocationSettingsResponse> task = client.checkLocationSettings(lBuilder.build());

        task.addOnSuccessListener(new OnSuccessListener<LocationSettingsResponse>() {
            @Override
            public void onSuccess(LocationSettingsResponse locationSettingsResponse) {

                getCurentLocation();
            }
        });

        task.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

                if (e instanceof ResolvableApiException) {

                    try {
                        ResolvableApiException resolvableApiException = (ResolvableApiException) e;
                        resolvableApiException.startResolutionForResult(AddFarmToSat.this, checkCode);
                    } catch (IntentSender.SendIntentException sendIntentException) {
                        sendIntentException.printStackTrace();
                    }
                }

            }
        });

    }

    private void getCurentLocation() {

        Log.d(TAG, "getCurentLocation: call ");

        if (ActivityCompat.checkSelfPermission(AddFarmToSat.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "getCurentLocation: call getting return ");
            return;

        }

        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        //TODO: UI updates.
                    }
                }
            }
        };

        LocationServices.getFusedLocationProviderClient(AddFarmToSat.this).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(AddFarmToSat.this).getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null) {

                    markerList.clear();
                    latLngList.clear();
                    googleMap.clear();

                    LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                  //  LatLng currentLatLng = new LatLng(13.132934, 77.516074);

                    MarkerOptions markerOptions = new MarkerOptions().position(currentLatLng)
                            .icon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_farmer_img__2_)));

                    markerOptions.title(userName+" तुम्ही इथे आहात.!");

                    Marker marker = googleMap.addMarker(markerOptions);
                    marker.setTag(-1);
                    assert marker != null;
                    marker.showInfoWindow();

                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 18));

                    setMapListener();


                }else {
                    Log.d("GettingLocation", "Null  but onSuccess: ");
                    checkLocationAndTurnOn();

                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("GettingLocation", "onFailure: ");
                checkLocationAndTurnOn();
            }
        });

    }

    InterstitialAd interstitial;

    private void setUpAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,getString(R.string.landMeasurement), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        interstitial = interstitialAd;
                        Log.i(TAG, "onAdLoaded");
                        if (interstitial != null) {
                            interstitial.show(AddFarmToSat.this);
                        } else {
                            Log.d("TAG", "The interstitial ad wasn't ready yet.");
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.d(TAG, loadAdError.toString());
                        interstitial = null;
                    }
                });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 44) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                getCurentLocation();
            }
        }
    }

    private Bitmap getMarkerBitmapFromView(@DrawableRes int resId) {

        View customMarkerView = ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.view_custom_marker, null);
        ImageView markerImageView = (ImageView) customMarkerView.findViewById(R.id.profile_image);
        markerImageView.setImageResource(resId);
        customMarkerView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        customMarkerView.layout(0, 0, customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight());
        customMarkerView.buildDrawingCache();
        Bitmap returnedBitmap = Bitmap.createBitmap(customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(returnedBitmap);
        canvas.drawColor(Color.WHITE, PorterDuff.Mode.SRC_IN);
        Drawable drawable = customMarkerView.getBackground();
        if (drawable != null)
            drawable.draw(canvas);
        customMarkerView.draw(canvas);
        return returnedBitmap;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {


        try {
            Log.d(TAG, "onMapReady: "+map);
        }catch (Exception e){
            Log.d(TAG, "onMapReady Error "+e.getLocalizedMessage());
        }

        map.setMapType(GoogleMap.MAP_TYPE_HYBRID);
        map.getUiSettings().setMyLocationButtonEnabled(true);

        polylineOptions = new PolylineOptions();
        polylineOptions.color(Color.RED);
        polylineOptions.width(5);


        googleMap = map;
        googleMap.setBuildingsEnabled(false);
        googleMap.setOnMarkerClickListener(this);
        googleMap.setOnMarkerDragListener(this);
        googleMap.setOnMapLoadedCallback(this);


        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            return;
        }

        //googleMap.setMyLocationEnabled(true);

        if (googleMap != null){
            setMapListener();
        }else{

        }

    }

    private void setMapListener() {

        googleMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(@NonNull LatLng latLng) {

                try {
                    if (markerFlag){
                        {
                            MarkerOptions markerOptions = new MarkerOptions().draggable(true).position(latLng)
                                    .icon(BitmapDescriptorFactory
                                            .fromBitmap(getMarkerBitmapFromView(R.drawable.ic_locator_1)));

                            markerOptions.title("नं:"+(markerList.size()+1));

                            Marker marker = googleMap.addMarker(markerOptions);

                            marker.setTag(markerList.size());
                            marker.showInfoWindow();

                            latLngList.add(latLng);
                            markerList.add(marker);

                            if (polygon != null){
                                polygon.remove();
                            }
                            PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
                            polygonOptions.strokeWidth(2);
                            polygonOptions.clickable(true);
                            polygon = googleMap.addPolygon(polygonOptions);

                            polygon.setFillColor(0x7F00FF00);
                            polygon.setStrokeColor(Color.GREEN);

                            //  area.setText(""+SphericalUtil.computeArea(latLngList));
                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+df.format((SphericalUtil.computeArea(latLngList) * 0.000247))+getString(R.string.acre_ac));
                            length.setText(getString(R.string.length)+String.format("%.2f", SphericalUtil.computeLength(latLngList))+getString(R.string.meter));

                            if (latLngList.size()>2){
                                nextButton.setVisibility(View.VISIBLE);
                            }

                            undo.setVisibility(View.VISIBLE);
                        }
                    }else {
                        markerFlag = true;

                        for (Marker marker : markerList){
                            marker.setIcon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_locator_1)));
                        }

                    }
                }catch (Exception e){

                }


            }
        });

    }

    @Override
    public void onMarkerDrag(@NonNull Marker marker) {

        // List<LatLng> list = new ArrayList<>();


        Log.d("IMPPPPPPPP", "onMarkerDrag: ");
/*        list.add(latLngList.get(0));
        list.add(latLngList.get(1));
        list.add(marker.getPosition());
        polylineOptions.addAll(list);*/

        if (polygon != null){
            polygon.remove();
        }

        int point = (Integer) marker.getTag();
        latLngList.set((point),marker.getPosition());

        markerList.set(point,marker);

        PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
        polygonOptions.strokeWidth(2);
        polygonOptions.clickable(true);
        polygon = googleMap.addPolygon(polygonOptions);
        polygon.setFillColor(0x7F00FF00);
        polygon.setStrokeColor(Color.GREEN);


    }

    @Override
    public void onMarkerDragEnd(@NonNull Marker marker) {

        Log.d("IMPPPPPPPP", "onMarkerDragEnd: ");

        try {

         /*   String str=marker.getId();
            String numberOnly= str.replaceAll("[^0-9]", "");


            markerList.add((Integer.parseInt(numberOnly)-1),marker);
            latLngList.add((Integer.parseInt(numberOnly)-1),marker.getPosition());*/

         /*   markerList.add((Integer) marker.getTag(),marker);
            latLngList.add((Integer) marker.getTag(),marker.getPosition());*/


            int point = (Integer) marker.getTag();

            if (point != -1){
                latLngList.set((point),marker.getPosition());

                markerList.set(point,marker);

                if (polygon != null){
                    polygon.remove();
                }
                PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
                polygonOptions.strokeWidth(2);
                polygonOptions.clickable(true);
                polygon = googleMap.addPolygon(polygonOptions);
                polygon.setFillColor(0x7F00FF00);
                polygon.setStrokeColor(Color.GREEN);

                //  area.setText(""+SphericalUtil.computeArea(latLngList));
                DecimalFormat df = new DecimalFormat();
                df.setMaximumFractionDigits(2);

                area.setText(getString(R.string.area)+df.format((SphericalUtil.computeArea(latLngList) * 0.000247))+getString(R.string.acre_ac));
                length.setText(getString(R.string.length)+String.format("%.2f", SphericalUtil.computeLength(latLngList))+getString(R.string.meter));
            }


        }catch (Exception e){
            Log.d("ACA", "onMarkerDragEnd: "+e.getLocalizedMessage());
        }


    }

    @Override
    public void onMarkerDragStart(@NonNull Marker marker) {
        Log.d("IMPPPPPPPP", "onMarkerDragStart: ");
        Log.d("ACA", "Dataaaaa:ID : "+marker.getId()+" Zindex:"+marker.getZIndex()+" Tag:"+marker.getTag());
        try {
          /*  String str=marker.getId();
            String numberOnly = str.replaceAll("[^0-9]", "");
            latLngList.remove((Integer.parseInt(numberOnly)-1));
            markerList.remove((Integer.parseInt(numberOnly)-1));*/

            Log.d("ACA", "Before: "+latLngList.size()+" markerSize:"+markerList.size()+" position : "+marker.getTag());

            //test

            int position = (int) marker.getTag();
           /* latLngList.remove(position);
            markerList.remove(position);*/




            Log.d("ACA", "After:ID : "+latLngList.size()+" markerSize:"+markerList.size());

            /*if (polygon != null){
                polygon.remove();
            }
            PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
            polygonOptions.strokeWidth(2);
            polygonOptions.clickable(true);
            polygon = googleMap.addPolygon(polygonOptions);
            polygon.setFillColor(0x7F00FF00);
            polygon.setStrokeColor(Color.GREEN);*/

        }catch (Exception e){
            Log.d("ACA", "onMarkerDragStart:From "+e.getLocalizedMessage());
        }


        //     Toast.makeText(this, ""+marker.getId(), Toast.LENGTH_SHORT).show();

    }

    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {

        int point = (Integer) marker.getTag();

        if (point != -1){
            marker.setIcon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_locator_2)));
            markerFlag = false;
            googleMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
                @Override
                public void onCameraMove() {
                    LatLng midLatLng = googleMap.getCameraPosition().target;
              /*  if (marker!=null) {
                    marker.setPosition(midLatLng);
                }*/

                    try {
                        if (!markerFlag){
                            if (polygon != null){
                                polygon.remove();
                            }

                            int point = (Integer) marker.getTag();
                            latLngList.set((point),midLatLng);
                            marker.setPosition(midLatLng);
                            markerList.set(point,marker);

                            PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
                            polygonOptions.strokeWidth(2);
                            polygonOptions.clickable(true);
                            polygon = googleMap.addPolygon(polygonOptions);
                            polygon.setFillColor(0x7F00FF00);
                            polygon.setStrokeColor(Color.GREEN);

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+df.format((SphericalUtil.computeArea(latLngList) * 0.000247))+getString(R.string.acre_ac));
                            length.setText(getString(R.string.length)+String.format("%.2f", SphericalUtil.computeLength(latLngList))+getString(R.string.meter));

                        }
                    }catch (Exception e){

                    }

                }
            });
        }

        return false;
    }

    @Override
    public void onMapLoaded() {
        Log.d(TAG, "onMapLoaded: ");
    }

    @Override
    public void onMapsSdkInitialized(@NonNull MapsInitializer.Renderer renderer) {
        Log.d(TAG, "onMapsSdkInitialized: ");
    }
}