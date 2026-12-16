package com.appdroid.hellokrushi.Activities;

import static android.graphics.Color.parseColor;
import static android.graphics.Color.rgb;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.BajarbhavDataPack.BajarBhavData;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.OnMapsSdkInitializedCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.maps.android.SphericalUtil;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LandMesurement extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapLoadedCallback,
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
    ImageView currentLocation;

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


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_land_mesurement);

         sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        userName = sharedPreferences.getString("userName","");

        supportMapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);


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


        //setUpAd();

        setUpRewardedVideoAd();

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
                PopupMenu popupMenu = new PopupMenu(LandMesurement.this, mapView);

                // Inflating popup menu from popup_menu.xml file
                popupMenu.getMenuInflater().inflate(R.menu.map_option_item, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {
                        // Toast message on menu item clicked
                   //     Toast.makeText(LandMesurement.this, "You Clicked " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();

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
                PopupMenu popupMenu = new PopupMenu(LandMesurement.this, toolbar);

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

                PopupMenu popupMenu = new PopupMenu(LandMesurement.this, toolbar);

                popupMenu.getMenuInflater().inflate(R.menu.units_menu, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem menuItem) {

                        if (menuItem.getTitle().equals("हेक्टर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) / 10000)) +getString(R.string.hectare_ha));
                        } else if (menuItem.getTitle().equals("एकर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) * 0.000247)) + getString(R.string.acre_ac));

                        } else if (menuItem.getTitle().equals("चौरस मीटर")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format(SphericalUtil.computeArea(latLngList)) + getString(R.string.sq_mt));

                        } else if (menuItem.getTitle().equals("चौरस किलोमीटर")) {
                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);
                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) / 1000000)) + getString(R.string.sq_km));

                        } else if (menuItem.getTitle().equals("चौरस फूट")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) * 10.76391)) + getString(R.string.sq_ft));

                        } else if (menuItem.getTitle().equals("चौरस यार्ड")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) * 1.19599)) + getString(R.string.sq_yard));

                        } else if (menuItem.getTitle().equals("चौरस मैल")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) * 3.861E-7)) + getString(R.string.sq_mile));

                        } else if (menuItem.getTitle().equals("गुंठा")) {

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area)+ df.format((SphericalUtil.computeArea(latLngList) / 101.17)) + getString(R.string.guntha));

                        } else if (menuItem.getTitle().equals("बिघा")) {
                            double v = (SphericalUtil.computeArea(latLngList) * 0.000247);
                            double finalGuntha = v * 1.6;

                            DecimalFormat df = new DecimalFormat();
                            df.setMaximumFractionDigits(2);

                            area.setText(getString(R.string.area) + df.format(finalGuntha) + getString(R.string.bigha));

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
    }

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
            mRewardedAd.show(LandMesurement.this, rewardItem -> {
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
                        resolvableApiException.startResolutionForResult(LandMesurement.this, checkCode);
                    } catch (IntentSender.SendIntentException sendIntentException) {
                        sendIntentException.printStackTrace();
                    }
                }

            }
        });

    }

    private void getCurentLocation() {

        Log.d(TAG, "getCurentLocation: call ");

        if (ActivityCompat.checkSelfPermission(LandMesurement.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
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

        LocationServices.getFusedLocationProviderClient(LandMesurement.this).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(LandMesurement.this).getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null) {

                    markerList.clear();
                    latLngList.clear();
                    googleMap.clear();

                        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                        MarkerOptions markerOptions = new MarkerOptions().position(currentLatLng)
                                .icon(BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(R.drawable.ic_farmer_img__2_)));

                        markerOptions.title(userName+getString(R.string.you_are_here));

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
                            interstitial.show(LandMesurement.this);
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

                            undo.setVisibility(View.VISIBLE);
                        }
                    }else {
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

/*        if (polygon != null){
            Log.d("IMPPPPPPPP", "onMarkerDrag: remove");
            polygon.remove();
        }else {
            Log.d("IMPPPPPPPP", "onMarkerDrag: remove");
        }


        int point = (Integer) marker.getTag();
        latLngList.set((point),marker.getPosition());

        markerList.set(point,marker);

        PolygonOptions polygonOptions  = new PolygonOptions().addAll(latLngList).clickable(true);
        polygonOptions.strokeWidth(2);
        polygonOptions.clickable(true);
        polygon = googleMap.addPolygon(polygonOptions);
        polygon.setFillColor(0x7F00FF00);
        polygon.setStrokeColor(Color.GREEN);*/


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

    @Override
    public void onMapLoaded() {
        Log.d(TAG, "onMapLoaded: ");
    }

    @Override
    public void onMapsSdkInitialized(@NonNull MapsInitializer.Renderer renderer) {
        Log.d(TAG, "onMapsSdkInitialized: ");
    }
}