package com.appdroid.hellokrushi.satelliteFunctions;
import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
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
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.CropAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropHolderSat;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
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

public class NewAddToFarm extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapLoadedCallback, GoogleMap.OnMarkerDragListener, GoogleMap.OnMarkerClickListener {

    private static final String TAG = "NewAddToFarm";
    private static final int REQUEST_CODE = 1;
    SupportMapFragment supportMapFragment;
    FusedLocationProviderClient client;
    LocationRequest mLocationRequest;
    LocationCallback mLocationCallback;
    GoogleMap googleMap;
    Polygon polygon = null;
    List<LatLng> latLngList = new ArrayList<>();
    List<Marker> markerList = new ArrayList<>();
    Button calculate, nextButton;
    ImageView currentLocation, undo, delete, mapView, back;
    RelativeLayout toolbar, layoutCircumference;
    TextView area, length;
    boolean markerFlag = true;
    String userName;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang", MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang", "mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_new_add_to_farm);

        sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        userName = sharedPreferences.getString("userName", "");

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

        back.setOnClickListener(view -> onBackPressed());

        client = LocationServices.getFusedLocationProviderClient(this);

        nextButton.setOnClickListener(v -> {
            String encodedCoords = getEncodedCoordinates();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("encodedCoords", encodedCoords);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        undo.setOnClickListener(view -> undoLastMarker());

        delete.setOnClickListener(view -> clearMap());

        currentLocation.setOnClickListener(view -> checkLocationPermissionAndTurnOn());

        mapView.setOnClickListener(view -> showMapTypeMenu());

        layoutCircumference.setOnClickListener(view -> showLengthUnitMenu());

        toolbar.setOnClickListener(view -> showAreaUnitMenu());

        checkLocationPermissionAndTurnOn();

        supportMapFragment.getMapAsync(this);
    }

    private String getEncodedCoordinates() {
        try {
            if (!latLngList.isEmpty() && !latLngList.get(0).equals(latLngList.get(latLngList.size() - 1))) {
                latLngList.add(latLngList.get(0)); // Add the first point to the end to close the loop
            }
            StringBuilder coordBuilder = new StringBuilder();
            coordBuilder.append("[");
            for (int i = 0; i < latLngList.size(); i++) {
                LatLng point = latLngList.get(i);
                if (i > 0) coordBuilder.append(",");
                coordBuilder.append("[").append(point.longitude).append(",").append(point.latitude).append("]");
            }
            coordBuilder.append("]");
            return URLEncoder.encode(coordBuilder.toString(), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return "";
        }
    }

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase("")) return;
        Locale myLocale = new Locale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }

    private void checkLocationPermissionAndTurnOn() {
        PermissionListener permissionlistener = new PermissionListener() {
            @Override
            public void onPermissionGranted() {
                checkLocationAndTurnOn();
            }

            @Override
            public void onPermissionDenied(List<String> deniedPermissions) {
                Toast.makeText(NewAddToFarm.this, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
            }
        };

        TedPermission.create()
                .setPermissionListener(permissionlistener)
                .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                .check();
    }

    private void checkLocationAndTurnOn() {
        mLocationRequest = LocationRequest.create();
        mLocationRequest.setInterval(60000);
        mLocationRequest.setFastestInterval(5000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder lBuilder = new LocationSettingsRequest.Builder();
        lBuilder.addLocationRequest(mLocationRequest);
        lBuilder.setAlwaysShow(true);

        Task<LocationSettingsResponse> task = LocationServices.getSettingsClient(this).checkLocationSettings(lBuilder.build());

        task.addOnSuccessListener(locationSettingsResponse -> getCurentLocation());

        task.addOnFailureListener(e -> {
            if (e instanceof ResolvableApiException) {
                try {
                    ResolvableApiException resolvableApiException = (ResolvableApiException) e;
                    resolvableApiException.startResolutionForResult(NewAddToFarm.this, REQUEST_CODE);
                } catch (IntentSender.SendIntentException sendIntentException) {
                    sendIntentException.printStackTrace();
                }
            }
        });
    }

    private void getCurentLocation() {
        if (ActivityCompat.checkSelfPermission(NewAddToFarm.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) return;
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        // UI updates
                    }
                }
            }
        };

        LocationServices.getFusedLocationProviderClient(NewAddToFarm.this).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(NewAddToFarm.this).getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                markerList.clear();
                latLngList.clear();
                googleMap.clear();
                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                MarkerOptions markerOptions = new MarkerOptions().position(currentLatLng)
                        .icon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_farmer_img__2_)))
                        .title(userName + " तुम्ही इथे आहात.!");
                Marker marker = googleMap.addMarker(markerOptions);
                if (marker != null) {
                    marker.setTag(-1);
                    marker.showInfoWindow();
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 18));
                    setMapListener();
                }
            } else {
                checkLocationAndTurnOn();
            }
        }).addOnFailureListener(e -> checkLocationAndTurnOn());
    }

    private Bitmap getMarkerBitmapFromView(@DrawableRes int resId) {
        View customMarkerView = ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.view_custom_marker, null);
        ImageView markerImageView = customMarkerView.findViewById(R.id.profile_image);
        markerImageView.setImageResource(resId);
        customMarkerView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        customMarkerView.layout(0, 0, customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight());
        customMarkerView.buildDrawingCache();
        Bitmap returnedBitmap = Bitmap.createBitmap(customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(returnedBitmap);
        canvas.drawColor(Color.WHITE, PorterDuff.Mode.SRC_IN);
        Drawable drawable = customMarkerView.getBackground();
        if (drawable != null) drawable.draw(canvas);
        customMarkerView.draw(canvas);
        return returnedBitmap;
    }

    private void setMapListener() {
        googleMap.setOnMapClickListener(latLng -> {
            if (markerFlag) {
                MarkerOptions markerOptions = new MarkerOptions().draggable(true).position(latLng)
                        .icon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_locator_1)))
                        .title("नं:" + (markerList.size() + 1));
                Marker marker = googleMap.addMarker(markerOptions);
                if (marker != null) {
                    marker.setTag(markerList.size());
                    marker.showInfoWindow();
                    latLngList.add(latLng);
                    markerList.add(marker);
                    if (polygon != null) polygon.remove();
                    PolygonOptions polygonOptions = new PolygonOptions().addAll(latLngList).clickable(true).strokeWidth(2).clickable(true);
                    polygon = googleMap.addPolygon(polygonOptions);
                    polygon.setFillColor(0x7F00FF00);
                    polygon.setStrokeColor(Color.GREEN);
                    DecimalFormat df = new DecimalFormat();
                    df.setMaximumFractionDigits(2);
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 0.000247) + getString(R.string.acre_ac));
                    length.setText(getString(R.string.length) + String.format("%.2f", SphericalUtil.computeLength(latLngList)) + getString(R.string.meter));
                    if (latLngList.size() > 2) nextButton.setVisibility(View.VISIBLE);
                    undo.setVisibility(View.VISIBLE);
                }
            } else {
                markerFlag = true;
                if (polygon != null){
                    polygon.remove();
                }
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

                for (Marker marker : markerList){
                    marker.setIcon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_locator_1)));
                }
            }
        });
    }

    private void undoLastMarker() {
        if (latLngList.size() > 1) {
            Marker marker = markerList.get(markerList.size() - 1);
            marker.remove();
            latLngList.remove(latLngList.size() - 1);
            markerList.remove(markerList.size() - 1);
            if (polygon != null) polygon.remove();
            PolygonOptions polygonOptions = new PolygonOptions().addAll(latLngList).clickable(true).strokeWidth(2).clickable(true);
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

    private void clearMap() {
        if (polygon != null) polygon.remove();
        for (Marker marker : markerList) {
            marker.remove();
        }
        markerList.clear();
        latLngList.clear();
        googleMap.clear();
        checkLocationAndTurnOn();
    }

    private void showMapTypeMenu() {
        PopupMenu popupMenu = new PopupMenu(NewAddToFarm.this, mapView);
        popupMenu.getMenuInflater().inflate(R.menu.map_option_item, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            switch (menuItem.getTitle().toString()) {
                case "Default":
                    googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                    break;
                case "Satellite":
                    googleMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                    break;
                case "Terrain":
                    googleMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
                    break;
                case "Hybrid":
                    googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                    break;
            }
            return true;
        });
        popupMenu.show();
    }

    private void showLengthUnitMenu() {
        PopupMenu popupMenu = new PopupMenu(NewAddToFarm.this, toolbar);
        popupMenu.getMenuInflater().inflate(R.menu.length_unit_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            DecimalFormat df = new DecimalFormat();
            df.setMaximumFractionDigits(2);
            switch (menuItem.getTitle().toString()) {
                case "मीटर":
                    length.setText(getString(R.string.length) + String.format("%.2f", SphericalUtil.computeLength(latLngList)) + getString(R.string.meter));
                    break;
                case "किलोमीटर":
                    length.setText(getString(R.string.length) + String.format("%.2f", SphericalUtil.computeLength(latLngList) * 0.001) + getString(R.string.kilometer));
                    break;
                case "फूट":
                    length.setText(getString(R.string.length) + String.format("%.2f", SphericalUtil.computeLength(latLngList) * 3.28084) + getString(R.string.feet));
                    break;
            }
            return true;
        });
        popupMenu.show();
    }

    private void showAreaUnitMenu() {
        PopupMenu popupMenu = new PopupMenu(NewAddToFarm.this, toolbar);
        popupMenu.getMenuInflater().inflate(R.menu.units_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            DecimalFormat df = new DecimalFormat();
            df.setMaximumFractionDigits(2);
            switch (menuItem.getTitle().toString()) {
                case "हेक्टर":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) / 10000) + getString(R.string.hectare_ha));
                    break;
                case "एकर":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 0.000247) + getString(R.string.acre_ac));
                    break;
                case "चौरस मीटर":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList)) + getString(R.string.sq_mt));
                    break;
                case "चौरस किलोमीटर":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) / 1000000) + getString(R.string.sq_km));
                    break;
                case "चौरस फूट":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 10.76391) + getString(R.string.sq_ft));
                    break;
                case "चौरस यार्ड":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 1.19599) + getString(R.string.sq_yard));
                    break;
                case "चौरस मैल":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 3.861E-7) + getString(R.string.sq_mile));
                    break;
                case "गुंठा":
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) / 101.17) + getString(R.string.guntha));
                    break;
                case "बिघा":
                    double v = SphericalUtil.computeArea(latLngList) * 0.000247;
                    double finalGuntha = v * 1.6;
                    area.setText(getString(R.string.area) + df.format(finalGuntha) + " बिघा");
                    break;
            }
            return true;
        });
        popupMenu.show();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
        googleMap.setBuildingsEnabled(false);
        googleMap.setOnMarkerClickListener(this);
        googleMap.setOnMarkerDragListener(this);
        googleMap.setOnMapLoadedCallback(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        googleMap.setMyLocationEnabled(true);
        if (googleMap != null) setMapListener();
    }

    @Override
    public void onMapLoaded() {
        // Add logic if required
    }

    @Override
    public void onMarkerDrag(@NonNull Marker marker) {
       // updatePolygon(marker);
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

/*
    @Override
    public void onMarkerDragEnd(@NonNull Marker marker) {
        updatePolygon(marker);
    }
*/

    @Override
    public void onMarkerDragStart(@NonNull Marker marker) {
        // Add logic if required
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
                            Log.d(TAG, "onCameraMove: "+polygon.getId());


                            int point = (Integer) marker.getTag();
                            latLngList.set((point),midLatLng);
                            marker.setPosition(midLatLng);
                            markerList.set(point,marker);

                         /*   PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
                            polygonOptions.strokeWidth(2);
                            polygonOptions.clickable(true);
                            polygon = googleMap.addPolygon(polygonOptions);
                            polygon.setFillColor(0x7F00FF00);
                            polygon.setStrokeColor(Color.GREEN);

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+df.format((SphericalUtil.computeArea(latLngList) * 0.000247))+getString(R.string.acre_ac));
                            length.setText(getString(R.string.length)+String.format("%.2f", SphericalUtil.computeLength(latLngList))+getString(R.string.meter));*/

                        }
                    }catch (Exception e){

                    }

                }
            });
        }

        return false;
    }
/*    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        int point = (Integer) marker.getTag();
        if (point != -1) {
            marker.setIcon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_locator_2)));
            markerFlag = false;
            googleMap.setOnCameraMoveListener(() -> {
                LatLng midLatLng = googleMap.getCameraPosition().target;
                if (!markerFlag) {
                    if (polygon != null) polygon.remove();
                    int point1 = (Integer) marker.getTag();
                    latLngList.set(point1, midLatLng);
                    marker.setPosition(midLatLng);
                    markerList.set(point1, marker);
                    PolygonOptions polygonOptions = new PolygonOptions().addAll(latLngList).clickable(true).strokeWidth(2).clickable(true);
                    polygon = googleMap.addPolygon(polygonOptions);
                    polygon.setFillColor(0x7F00FF00);
                    polygon.setStrokeColor(Color.GREEN);
                    DecimalFormat df = new DecimalFormat();
                    df.setMaximumFractionDigits(2);
                    area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 0.000247) + getString(R.string.acre_ac));
                    length.setText(getString(R.string.length) + String.format("%.2f", SphericalUtil.computeLength(latLngList)) + getString(R.string.meter));
                }
            });
        }
        return false;
    }*/

    private void updatePolygon(@NonNull Marker marker) {
        int point = (Integer) marker.getTag();
        if (point != -1) {
            latLngList.set(point, marker.getPosition());
            markerList.set(point, marker);
            if (polygon != null) polygon.remove();
            PolygonOptions polygonOptions = new PolygonOptions().addAll(latLngList).clickable(true).strokeWidth(2).clickable(true);
            polygon = googleMap.addPolygon(polygonOptions);
            polygon.setFillColor(0x7F00FF00);
            polygon.setStrokeColor(Color.GREEN);
            DecimalFormat df = new DecimalFormat();
            df.setMaximumFractionDigits(2);
            area.setText(getString(R.string.area) + df.format(SphericalUtil.computeArea(latLngList) * 0.000247) + getString(R.string.acre_ac));
            length.setText(getString(R.string.length) + String.format("%.2f", SphericalUtil.computeLength(latLngList)) + getString(R.string.meter));
        }
    }
}

