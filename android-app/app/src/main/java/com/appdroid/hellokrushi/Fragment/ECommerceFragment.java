package com.appdroid.hellokrushi.Fragment;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;
import static android.content.Context.MODE_PRIVATE;



import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Handler;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Activities.ListOfProducts;
import com.appdroid.hellokrushi.Activities.PaymentActivity;
import com.appdroid.hellokrushi.Activities.ProductList;
import com.appdroid.hellokrushi.Activities.UploadProductServiceActivity;
import com.appdroid.hellokrushi.Adapter.PackageAdapter;
import com.appdroid.hellokrushi.Adapter.SearchListAdepter;
import com.appdroid.hellokrushi.Adapter.SliderAdepter;
import com.appdroid.hellokrushi.Holder.PackageHolder;
import com.appdroid.hellokrushi.Holder.SliderHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.SearchQueryRoomHolder;
import com.appdroid.hellokrushi.room.UserPostsRoomDatabase;
import com.denzcoskun.imageslider.ImageSlider;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;
import com.makeramen.roundedimageview.RoundedImageView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ECommerceFragment extends Fragment {

    private static final String TAG = "ECommerceFragment";
    List<SearchQueryRoomHolder> searchQueryRoomHolders;
    SearchListAdepter searchListAdepter;
    public static AlertDialog alertDialog;
    AlertDialog.Builder builder;
    RelativeLayout noSearchHistory, ecomBanner;
    EditText searchBar;

    TextView uploadProducts;
    LinearLayout searchLayout;
    ImageView search_voice_btn;
    private int mRequestCode = 11;
    LocationRequest mLocationRequest;
    LocationCallback mLocationCallback;

    private int checkCode = 0x1;

    public void getSpeechInput() {

        Locale locale = new Locale("mar_IN");

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN");
        if (intent.resolveActivity(getContext().getPackageManager()) != null) {
            someActivityResultLauncher.launch(intent);
        } else {
            Toast.makeText(getContext(), "Your Device Don't Support Speech Input", Toast.LENGTH_SHORT).show();
        }
    }

    ImageSlider imageSlider;
    ArrayList<PackageHolder> sliderList;

    ActivityResultLauncher<Intent> someActivityResultLauncher ;
    String pinCode;
    TextView locationPinCode;

    ImageView changeLocation;
    SharedPreferences locationSharedPreferences;
    LinearLayout locationLayout,linearLayoutNotGettingLocation;

    NestedScrollView mainLayout;
    Button enableLocation;

    RelativeLayout shetmaal, fertilizers, rental, nursery, organic_fertilizers, tools_vehicles, realEstate, animalTrade, seeds, agriBusiness, agriTourism;
    Intent i;

    RelativeLayout majurKamgar,plumberWiremen,pashuChikitsak,poultryFarm,sheliMendhiPalan,dugdhVyavsay,shetiSeva,krushiPrakriyaUdyog,itarVyavsay;

    ViewPager2 viewPager2;
    Handler sliderHandler = new Handler();
    PackageAdapter sliderAdepter;

    Dialog progressDialog;
    TextView textViewForProgressDialog;

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
    }

    SharedPreferences sharedPreferences;

        String  isPaidUser;
    SharedPreferences userDataSharedPref;
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragmen

        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);

         userDataSharedPref = getContext().getSharedPreferences("userData", MODE_PRIVATE);

        isPaidUser = userDataSharedPref.getString("isPaidUser","false");

        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        View view = inflater.inflate(R.layout.fragment_e_commerce, container, false);

        progressDialog = new Dialog(getContext());
        progressDialog.setContentView(R.layout.progress_dialog);
        textViewForProgressDialog = progressDialog.findViewById(R.id.per);
        textViewForProgressDialog.setVisibility(View.VISIBLE);
        textViewForProgressDialog.setText(R.string.please_wait);
        mainLayout = view.findViewById(R.id.mainLayout);
        sliderList = new ArrayList<>();

        ecomBanner = view.findViewById(R.id.ecom_banner);
        viewPager2 = view.findViewById(R.id.viewPager2);

        locationSharedPreferences  = getContext().getSharedPreferences("Location", MODE_PRIVATE);
        pinCode = locationSharedPreferences.getString("pinCode", "");

        locationPinCode = view.findViewById(R.id.locationPinCode);
        enableLocation = view.findViewById(R.id.enableLocation);

        linearLayoutNotGettingLocation = view.findViewById(R.id.linearLayoutNotGettingLocation);
        linearLayoutNotGettingLocation.setVisibility(View.VISIBLE);

        shetiSeva = view.findViewById(R.id.shetiSeva);
        krushiPrakriyaUdyog  = view.findViewById(R.id.krushiPrakriyaUdyog);

        dugdhVyavsay = view.findViewById(R.id.dugdhVyavsay);

        sheliMendhiPalan = view.findViewById(R.id.sheliMendhiPalan);

        poultryFarm = view.findViewById(R.id.poultryFarm);
        pashuChikitsak = view.findViewById(R.id.pashuChikitsak);

        majurKamgar = view.findViewById(R.id.majurKamgar);

        plumberWiremen = view.findViewById(R.id.plumberWiremen);

        shetmaal = view.findViewById(R.id.shetmaal);
        fertilizers = view.findViewById(R.id.fertilizers);
        rental = view.findViewById(R.id.rental);
        nursery = view.findViewById(R.id.nursery);
        organic_fertilizers = view.findViewById(R.id.khate);
        tools_vehicles = view.findViewById(R.id.avjareVahne);
        realEstate = view.findViewById(R.id.realEstate);
        animalTrade = view.findViewById(R.id.animalTrade);
        seeds = view.findViewById(R.id.seeds);
        agriBusiness = view.findViewById(R.id.agriBusiness);
        agriTourism = view.findViewById(R.id.krushiParyatan);

        itarVyavsay = view.findViewById(R.id.itarVyavsay);

        changeLocation = view.findViewById(R.id.changeLocation);

        uploadProducts = view.findViewById(R.id.uploadProducts);


         SharedPreferences forLocation  = getContext().getSharedPreferences("Location", MODE_PRIVATE);
         String longTest  = forLocation.getString("longitude","");

        if (isLocationEnabled() && !longTest.isEmpty()){

            linearLayoutNotGettingLocation.setVisibility(View.GONE);
            mainLayout.setVisibility(View.VISIBLE);
            uploadProducts.setVisibility(View.VISIBLE);
        }else {
            linearLayoutNotGettingLocation.setVisibility(View.VISIBLE);
            mainLayout.setVisibility(View.GONE);
            uploadProducts.setVisibility(View.GONE);
        }

        locationLayout = view.findViewById(R.id.locationLayout);

        search_voice_btn = view.findViewById(R.id.search_voice_btn);

        Log.d(TAG, "onCreateView: "+isPaidUser);
        if (!isPaidUser.equals("true")){
            //getSliderData();
            ecomBanner.setVisibility(View.VISIBLE);
        }else {
            //viewPager2.setVisibility(View.GONE);
            ecomBanner.setVisibility(View.GONE);
        }

        ecomBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), PaymentActivity.class);
                startActivity(intent);
            }
        });
        itarVyavsay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","इतर व्यवसाय");
                startActivity(i);
            }
        });

        krushiPrakriyaUdyog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","कृषी प्रक्रीया उद्योग");
                startActivity(i);
            }
        });

        shetiSeva.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","शेतीविषयक सेवा");
                startActivity(i);
            }
        });
        dugdhVyavsay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","दुग्धव्यवसाय");
                startActivity(i);
            }
        });


        sheliMendhiPalan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","शेळी/मेंढीपालन");
                startActivity(i);
            }
        });
        poultryFarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","पोल्ट्री फार्म");
                startActivity(i);
            }
        });


        pashuChikitsak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","पशू चिकित्सक");
                startActivity(i);
            }
        });

        plumberWiremen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","प्लंबर/वायरमन");
                startActivity(i);
            }
        });
        majurKamgar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","मजूर/कामगार/चिटबाॅय");
                startActivity(i);
            }
        });


        shetmaal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","शेतमाल");
                startActivity(i);
            }
        });
        fertilizers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","खत दुकान / कृषी सेवा केंद्र");
                startActivity(i);
            }
        });
        rental.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","भाडेतत्वावर सेवा");
                startActivity(i);
            }
        });
        nursery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","रोपवाटीका");
                startActivity(i);
            }
        });
        organic_fertilizers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","खते");
                startActivity(i);
            }
        });
        tools_vehicles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","अवजारे व वाहने");
                startActivity(i);
            }
        });
        realEstate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","जमीन खरेदी विक्री");
                startActivity(i);
            }
        });
        animalTrade.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","पशू खरेदी विक्री");
                startActivity(i);
            }
        });

        seeds.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","बी-बियाणे खरेदी विक्री");
                startActivity(i);
            }
        });

        agriBusiness.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","शेतीपूरक व्यवसाय");
                startActivity(i);
            }
        });


        agriTourism.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i = new Intent(getContext(), ProductList.class);
                i.putExtra("pincode",pinCode);
                i.putExtra("category","कृषी पर्यटन केंद्र");
                startActivity(i);
            }
        });


        {

        Rect displayRectangle = new Rect();
        Window window = getActivity().getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        builder = new AlertDialog.Builder(getContext(),R.style.CustomAlertDialog);
        ViewGroup viewGroup = view.findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.full_screen_search_dialog, viewGroup, false);
        dialogView.setMinimumWidth((int)(displayRectangle.width() * 1f));
        dialogView.setMinimumHeight((int)(displayRectangle.height() * 1f));
        builder.setView(dialogView);

        alertDialog = builder.create();

        noSearchHistory = dialogView.findViewById(R.id.noSearchHistory);

        searchQueryRoomHolders = new ArrayList<>();
        searchLayout = view.findViewById(R.id.searchLayout);

        searchListAdepter = new SearchListAdepter(getContext(),searchQueryRoomHolders, "non");

        alertDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {

                searchQueryRoomHolders.clear();
                searchBar.setText("");
            }
        });
        search_voice_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getSpeechInput();
            }
        });


        search_voice_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSpeechInput();
            }
        });

        }

        uploadProducts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getContext(), UploadProductServiceActivity.class));
            }
        });

        {

            someActivityResultLauncher = registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            if (result.getResultCode() == Activity.RESULT_OK) {
                                // There are no request codes
                                Intent data = result.getData();
                                ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                                // searchBar.setText(result.get(0));
                                //  uploadSearchQuery(result.get(0));

                                performActionForSearch(results.get(0));
                                //      searchBar.setText("");
                            }
                        }
                    });

        }

        changeLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                PermissionListener permissionlistener = new PermissionListener() {
                    @Override
                    public void onPermissionGranted() {
                        enableUserLocation();
                    }

                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {
                        Toast.makeText(getContext(), "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                    }
                };
                TedPermission.create()
                        .setPermissionListener(permissionlistener)
                        .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                        .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        .check();
            }
        });

        enableLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PermissionListener permissionlistener = new PermissionListener() {
                    @Override
                    public void onPermissionGranted() {
                        enableUserLocation();
                    }

                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {
                        Toast.makeText(getContext(), "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                    }
                };
                TedPermission.create()
                        .setPermissionListener(permissionlistener)
                        .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                        .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        .check();
            }
        });

        return view;
    }
    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            viewPager2.setCurrentItem(viewPager2.getCurrentItem()+1);
        }
    };

    protected boolean isLocationEnabled(){
        String le = Context.LOCATION_SERVICE;
        LocationManager  locationManager = (LocationManager) getContext().getSystemService(le);
        if(!locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)){
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable,2000);
    }


/*    private void sliderRelentedStuff() {
        sliderAdepter = new PackageAdapter(getContext(),sliderList,viewPager2);
        viewPager2.setAdapter(sliderAdepter);

        viewPager2.setOffscreenPageLimit(3);
        viewPager2.setClipChildren(false);
        viewPager2.setClipToPadding(false);

        viewPager2.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

        *//*CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(40));
        compositePageTransformer.addTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(@NonNull View page, float position) {
                float r = 1-Math.abs(position);
                page.setScaleY(0.85f + r * 0.14f);
            }
        });*//*

        //viewPager2.setPageTransformer(compositePageTransformer);
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable,4000);
            }

        });
    }*/

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#r equestPermissions for more details.
            return;
        }

        checkLocationAndTurnOn();
    }

    private void checkLocationAndTurnOn() {

        mLocationRequest = LocationRequest.create();
        mLocationRequest.setInterval(60000);
        mLocationRequest.setFastestInterval(5000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder lBuilder = new LocationSettingsRequest.Builder();
        lBuilder.addLocationRequest(mLocationRequest);
        lBuilder.setAlwaysShow(true);

        SettingsClient client = LocationServices.getSettingsClient(getContext());

        Task<LocationSettingsResponse> task = client.checkLocationSettings(lBuilder.build());

        task.addOnSuccessListener(new OnSuccessListener<LocationSettingsResponse>() {
            @Override
            public void onSuccess(LocationSettingsResponse locationSettingsResponse) {

                Log.d(TAG, "onSuccess:LocationSettingsResponse ");

                getCurentLocation();
            }
        });

        task.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());

                if (e instanceof ResolvableApiException) {

                    try {
                        ResolvableApiException resolvableApiException = (ResolvableApiException) e;
                        //  resolvableApiException.startResolutionForResult(getActivity(), checkCode);

                        startIntentSenderForResult(resolvableApiException.getResolution().getIntentSender(), checkCode, null, 0, 0, 0, null);

                    } catch (IntentSender.SendIntentException sendIntentException) {
                        sendIntentException.printStackTrace();
                    }
                }

            }
        });

    }

    private void getCurentLocation() {

        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        LocationServices.getFusedLocationProviderClient(getContext()).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(getContext()).getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @SuppressLint("MissingPermission")
            @Override
            public void onSuccess(Location location) {
                if (location != null) {

                    Log.d("CheckingLocation", "Location: "+location.getLatitude());

                    LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                    getAddress(getContext(),latLng.latitude,latLng.longitude);

                }else {
                    Log.d("CheckingLocation", "Location: is null ");
                    checkLocationAndTurnOn();
                }
            }
        });

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d(TAG, "onActivityResult: "+requestCode+" resuly Code "+resultCode);

        if (requestCode == mRequestCode && resultCode == RESULT_OK) {
            double latitude = data.getDoubleExtra("latitude", 0.00);
            double longitude = data.getDoubleExtra("longitude", 0.00);

            Log.d(TAG, "onActivityResult:latitude : " + latitude + " longitude: " + longitude);
            getAddress(getContext(),latitude,longitude);
        }else if (requestCode == checkCode) {

            if(resultCode==RESULT_OK){
                progressDialog.show();
                enableUserLocation();
            }else if(resultCode==RESULT_CANCELED){
                Toast.makeText(getContext(), R.string.please_turn_on_the_gps,
                        Toast.LENGTH_SHORT).show();
            }

        }
    }

    public  void getAddress(Context context, double LATITUDE, double LONGITUDE) {

        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null && addresses.size() > 0) {

                String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                String city = addresses.get(0).getLocality();
                String state = addresses.get(0).getAdminArea();
                String country = addresses.get(0).getCountryName();
                String postalCode = addresses.get(0).getPostalCode();
                String knownName = addresses.get(0).getFeatureName(); // Only if available else return NULL

                Log.d(TAG, "getAddress:  address " + address);
                Log.d(TAG, "getAddress:  LONGITUDE " + LONGITUDE);
                Log.d(TAG, "getAddress:  LATITUDE " + LATITUDE);
                Log.d(TAG, "getAddress:  postalCode " + postalCode);
                Log.d(TAG, "getAddress:  knownName " + knownName);

                SharedPreferences.Editor editor  = context.getSharedPreferences("Location", MODE_PRIVATE).edit();


                editor.putString("longitude", String.valueOf(LONGITUDE));
                editor.putString("latitude", String.valueOf(LATITUDE));

                editor.putString("pinCodeForSearch", postalCode.toString());
                editor.putString("pinCode", postalCode.toString());

                editor.apply();

                locationPinCode.setText("Result For Pin Code "+postalCode);
                pinCode = postalCode;


                linearLayoutNotGettingLocation.setVisibility(View.GONE);
                mainLayout.setVisibility(View.VISIBLE);
                uploadProducts.setVisibility(View.VISIBLE);

                if (progressDialog.isShowing()){
                    progressDialog.dismiss();
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return;
    }

    private void getSliderData() {

        Query query = FirebaseFirestore.getInstance().collection("Packages").orderBy("srno", Query.Direction.ASCENDING);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    PackageHolder sliderHolder = documentSnapshot.toObject(PackageHolder.class);
                    Log.d(TAG, "packages: "+sliderHolder.getPackageName());
                    sliderList.add(sliderHolder);
                }
          //      sliderRelentedStuff();

            }
        });
    }

    private void performActionForSearch(String query) {
        SearchQueryRoomHolder searchHolder = new SearchQueryRoomHolder();

        searchHolder.setQuery(query);

        InsertAsnkTask insertAsnkTask = new InsertAsnkTask();
        insertAsnkTask.execute(searchHolder);

        Intent intent = new Intent(getContext(), ListOfProducts.class);
        intent.putExtra("key",query);
        intent.putExtra("flag","fromSearch");
        startActivity(intent);

        alertDialog.dismiss();

    }

    public class InsertAsnkTask extends AsyncTask<SearchQueryRoomHolder,Void,Void> {
        @Override
        protected Void doInBackground(SearchQueryRoomHolder... search) {
            UserPostsRoomDatabase.getInstance(getContext())
                    .postsDao()
                    .insertSearch(search[0]);

            return null;
        }
    }


}