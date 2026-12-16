package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.appdroid.hellokrushi.Adapter.PostShowingAdapter;
import com.appdroid.hellokrushi.Adapter.ProductAdapter;
import com.appdroid.hellokrushi.ECommers.AddShop;
import com.appdroid.hellokrushi.ECommers.LeadsList;
import com.appdroid.hellokrushi.ECommers.QueryActivity;
import com.appdroid.hellokrushi.ECommers.ShopDetails;
import com.appdroid.hellokrushi.Holder.PostHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class UserProfile extends AppCompatActivity {

    CircleImageView profile;
    ImageView back;
    TextView name, contact, city,contactTXT;
    TextView edit;
    public static RecyclerView recyclerView;
    LinearLayoutManager manager;
    List<PostHolder> postOptions;
    PostShowingAdapter adapter;

    String currentUID = FirebaseAuth.getInstance().getUid();
    String uid;
    static ProgressDialog progressDialog;
    UserInfo userInfo;
    int LAUNCH_SECOND_ACTIVITY = 1;

    RecyclerView recyclerViewForProducts;
    LinearLayoutManager managerForProducts;
    List<ProductHolder> productsList;
    ProductAdapter productAdapter;

    ShimmerFrameLayout shimmerFrameLayout;
    ImageView viewMore, profileBG;
    TextView more,labelForProducts;

    TextView viewSheti,curentLocation;
    private int mRequestCode = 11;
    LocationRequest mLocationRequest;
    LocationCallback mLocationCallback;

    String longitude,latitude;
    private int checkCode = 0x1;
    LinearLayout linearLayoutNotGettingLocation;
    ImageView opecEffect;

    LinearLayout productTitleLayout;
    HorizontalScrollView horizontalScroller;
    NestedScrollView nestedScrollView;

    public static Boolean isScrolling = true;
    public static  int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    DocumentSnapshot lastVisible;
    ImageView setting;

    LottieAnimationView progressBarBottom;
    ShimmerFrameLayout shimmer_profile_layout;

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
    SharedPreferences sharedPreferences;
    TextView addStore, viewShop;
    TextView viewLeads;
    String  isPaidUser;
    SharedPreferences userDataSharedPref;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);

        userDataSharedPref = getSharedPreferences("userData", MODE_PRIVATE);
        isPaidUser = userDataSharedPref.getString("isPaidUser","false");


        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_user_profile);

        isScrolling = true;
        previoustotal = 0;

        progressBarBottom = findViewById(R.id.progressBarBottom);
        linearLayoutNotGettingLocation = findViewById(R.id.linearLayoutNotGettingLocation);
        opecEffect = findViewById(R.id.opecEffect);
        productTitleLayout = findViewById(R.id.productTitleLayout);
        horizontalScroller = findViewById(R.id.horizontalScroller);

        nestedScrollView = findViewById(R.id.nestedScrollView);

        shimmer_profile_layout = findViewById(R.id.shimmer_profile_layout);
        profileBG = findViewById(R.id.profileBG);

        nestedScrollView.setVisibility(View.GONE);
        shimmer_profile_layout.setVisibility(View.VISIBLE);
        shimmer_profile_layout.startShimmer();
        addStore = findViewById(R.id.addStore);
        //contactTXT = findViewById(R.id.contactTXT);

        viewLeads = findViewById(R.id.viewLeads);


        {
            recyclerViewForProducts = findViewById(R.id.recyclerViewForProducts);
            managerForProducts = new LinearLayoutManager(UserProfile.this, LinearLayoutManager.HORIZONTAL, false);
            recyclerViewForProducts.setLayoutManager(managerForProducts);
            recyclerViewForProducts.setItemAnimator(new DefaultItemAnimator());
            recyclerViewForProducts.hasFixedSize();
            productsList = new ArrayList<>();
            productAdapter = new ProductAdapter(productsList, UserProfile.this,"instant");
            recyclerViewForProducts.setAdapter(productAdapter);

            shimmerFrameLayout = findViewById(R.id.shimmer_view_container);
            viewMore = findViewById(R.id.viewMore);
            more = findViewById(R.id.more);
            shimmerFrameLayout.startShimmer();
            labelForProducts = findViewById(R.id.labelForProducts);

            viewSheti = findViewById(R.id.viewSheti);
            curentLocation = findViewById(R.id.curentLocation);


            sharedPreferences  =getSharedPreferences("Location",MODE_PRIVATE);
            longitude = sharedPreferences.getString("longitude","");
            latitude = sharedPreferences.getString("latitude","");

        }

        uid = getIntent().getStringExtra("UserId");


        Log.d("TAGgggggggg", "UserId: "+uid);

        profile = findViewById(R.id.profilePic);
        back = findViewById(R.id.back);
        name = findViewById(R.id.userName);
        contact = findViewById(R.id.contactNo);
        city = findViewById(R.id.cityName);
        edit = findViewById(R.id.edit);
        viewShop = findViewById(R.id.viewShop);

        recyclerView = findViewById(R.id.profilePost);
        postOptions = new ArrayList<>();
        manager = new LinearLayoutManager(this);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(manager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());

        adapter = new PostShowingAdapter(postOptions, UserProfile.this,UserProfile.this,"fromProfile");
        recyclerView.setAdapter(adapter);
        setting = findViewById(R.id.setting);

        if (currentUID.equals(uid)){
            edit.setVisibility(View.VISIBLE);

            //contactTXT.setVisibility(View.VISIBLE);
            contact.setVisibility(View.VISIBLE);
        }else{
            edit.setVisibility(View.GONE);
            //contactTXT.setVisibility(View.GONE);
            contact.setVisibility(View.GONE);
            viewSheti.setVisibility(View.GONE);
        }


        setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(UserProfile.this,SettingActivity.class));
            }
        });

        viewLeads.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UserProfile.this, LeadsList.class));
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        curentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkLocationAndTurnOn();
            }
        });

        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent i = new Intent(UserProfile.this, EditProfile.class);
                i.putExtra("userInfo", userInfo);
                startActivityForResult(i, LAUNCH_SECOND_ACTIVITY);

            }
        });

        Log.d("CHETANGIRNARE", "onCreate: "+isPaidUser);
        if (isPaidUser.equals("true")){
            viewShop.setVisibility(View.VISIBLE);
            viewLeads.setVisibility(View.VISIBLE);
        }else {
            viewShop.setVisibility(View.GONE);
            viewLeads.setVisibility(View.GONE);
        }

        viewShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (userInfo.getIsPaidUser().equals("true")){
                    Intent i = new Intent(UserProfile.this, ShopDetails.class);
                    i.putExtra("userInfo", userInfo);
                    startActivityForResult(i, LAUNCH_SECOND_ACTIVITY);
                }
            }
        });

        viewMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent  = new Intent(UserProfile.this, ListOfProducts.class);
                intent.putExtra("key",uid);
                intent.putExtra("flag","fromUserProfile");
                startActivity(intent);
            }
        });

        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent  = new Intent(UserProfile.this, ListOfProducts.class);
                intent.putExtra("key",uid);
                intent.putExtra("flag","fromUserProfile");
                startActivity(intent);
            }
        });

        viewSheti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(UserProfile.this,ViewSheti.class);
                startActivity(intent);
            }
        });

        curentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PermissionListener permissionlistener = new PermissionListener() {
                    @Override
                    public void onPermissionGranted() {
                        enableUserLocation();
                    }

                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {
                        Toast.makeText(UserProfile.this, "Permission Denied" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                    }
                };
                TedPermission.create()
                        .setPermissionListener(permissionlistener)
                        .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                        .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        .check();
            }
        });




        if (!latitude.equals("")){
            getProductsData();
            linearLayoutNotGettingLocation.setVisibility(View.GONE);
            opecEffect.setVisibility(View.GONE);

            horizontalScroller.setVisibility(View.VISIBLE);
            productTitleLayout.setVisibility(View.VISIBLE);

        }else {

            linearLayoutNotGettingLocation.setVisibility(View.VISIBLE);
            opecEffect.setVisibility(View.VISIBLE);
            horizontalScroller.setVisibility(View.GONE);
            productTitleLayout.setVisibility(View.GONE);
        }


        addStore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UserProfile.this, AddShop.class));
            }
        });



        getCurrentUserInfo();



        loadPost(uid);




        nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                View view = (View) nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                int diff = (view.getBottom() - (nestedScrollView.getHeight() + nestedScrollView.getScrollY()));
                if (diff == 0) {

                    currentItems = manager.getChildCount();
                    totalItems = manager.getItemCount();
                    scrollOutItems = manager.findFirstVisibleItemPosition();

                    if (isScrolling) {
                        if (totalItems > previoustotal) {
                            previoustotal = totalItems;
                            page++;
                            isScrolling = false;
                        }
                    }

                    if (!isScrolling && (currentItems+scrollOutItems) == totalItems){


                        isScrolling = true;


                       Query nextQuery = FirebaseFirestore.getInstance().collection("postFeedData").whereEqualTo("uid", uid)
                                .orderBy("date", Query.Direction.DESCENDING)
                                .startAfter(lastVisible).limit(5);

                        progressBarBottom.setVisibility(View.VISIBLE);
                        fetchNextPostsData(nextQuery);
                    }
                }
            }
        });

    }

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(UserProfile.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(UserProfile.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        SettingsClient client = LocationServices.getSettingsClient(UserProfile.this);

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

        if (ActivityCompat.checkSelfPermission(UserProfile.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(UserProfile.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        LocationServices.getFusedLocationProviderClient(UserProfile.this).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(UserProfile.this).getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @SuppressLint("MissingPermission")
            @Override
            public void onSuccess(Location location) {
                if (location != null) {

                    Log.d("CheckingLocation", "Location: "+location.getLatitude());

                    LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                    getAddress(UserProfile.this,latLng.latitude,latLng.longitude);

                }else {
                    Log.d("CheckingLocation", "Location: is null ");
                    checkLocationAndTurnOn();
                }
            }
        });

    }

    public  void getAddress(Context context, double LATITUDE, double LONGITUDE) {

        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null && addresses.size() > 0) {



                String postalCode = addresses.get(0).getPostalCode();



                SharedPreferences.Editor editor  = context.getSharedPreferences("Location",Context.MODE_PRIVATE).edit();
                editor.putString("longitude", String.valueOf(LONGITUDE));
                editor.putString("latitude", String.valueOf(LATITUDE));
                editor.putString("pinCodeForSearch", postalCode.toString());
                editor.putString("pinCode", postalCode.toString());

                editor.apply();



                linearLayoutNotGettingLocation.setVisibility(View.GONE);
                opecEffect.setVisibility(View.GONE);

                horizontalScroller.setVisibility(View.VISIBLE);
                productTitleLayout.setVisibility(View.VISIBLE);

                getProductsData();


            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return;
    }

    private void getProductsData() {
        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("ownerId",uid).limit(8);

        query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.w("SSSSSSSS", "Listen failed.", error);
                    return;
                }

                if (value.getDocuments() != null){
                    productsList.clear();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productsList.add(productModel);
                    }
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    recyclerViewForProducts.setVisibility(View.VISIBLE);

                    viewMore.setVisibility(View.VISIBLE);
                    productAdapter.notifyDataSetChanged();

                    if (value.getDocuments().size()==0){
                        shimmerFrameLayout.setVisibility(View.GONE);
                        recyclerViewForProducts.setVisibility(View.GONE);
                        viewMore.setVisibility(View.GONE);
                        more.setVisibility(View.GONE);
                        labelForProducts.setVisibility(View.GONE);
                    }

                }

            }
        });
    }

    private void getCurrentUserInfo() {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID", uid).limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    userInfo = new UserInfo();

                    userInfo = documentSnapshot.toObject(UserInfo.class);
                    userInfo.setDocID(documentSnapshot.getId());

                    name.setText(userInfo.getUserName());
                    contact.setText(userInfo.getUserContact());
                    city.setText(userInfo.getVillage());

                    if (!userInfo.getUserProfilePic().equals("")) {
                        Glide.with(profile.getContext()).load(userInfo.getUserProfilePic()).into(profile);
                    }else {
                        loadProfilePic(userInfo.getUserName());
                    }

                }

                shimmer_profile_layout.setVisibility(View.GONE);
                nestedScrollView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadProfilePic(String userName) {
        char first = userName.charAt(0);

        switch (first){
            case 'A' :
            case 'a' :
                Glide.with(UserProfile.this).load(R.drawable.ic_a).into(profile);
                break;
            case 'B' :
            case 'b' :
                Glide.with(UserProfile.this).load(R.drawable.ic_b).into(profile);
                break;
            case 'C' :
            case 'c' :
                Glide.with(UserProfile.this).load(R.drawable.ic_c).into(profile);
                break;
            case 'D' :
            case 'd' :
                Glide.with(UserProfile.this).load(R.drawable.ic_d).into(profile);
                break;
            case 'E' :
            case 'e' :
                Glide.with(UserProfile.this).load(R.drawable.ic_e).into(profile);
                break;
            case 'F' :
                Glide.with(UserProfile.this).load(R.drawable.ic_f).into(profile);
                break;
            case 'f' :
                Glide.with(UserProfile.this).load(R.drawable.ic_f).into(profile);
                break;
            case 'G' :
                Glide.with(UserProfile.this).load(R.drawable.ic_g).into(profile);
                break;
            case 'g' :
                Glide.with(UserProfile.this).load(R.drawable.ic_g).into(profile);
                break;
            case 'H' :
                Glide.with(UserProfile.this).load(R.drawable.ic_h).into(profile);
                break;
            case 'h' :
                Glide.with(UserProfile.this).load(R.drawable.ic_h).into(profile);
                break;
            case 'I' :
                Glide.with(UserProfile.this).load(R.drawable.ic_i).into(profile);
                break;
            case 'i' :
                Glide.with(UserProfile.this).load(R.drawable.ic_i).into(profile);
                break;
            case 'J' :
                Glide.with(UserProfile.this).load(R.drawable.ic_j).into(profile);
                break;
            case 'j' :
                Glide.with(UserProfile.this).load(R.drawable.ic_j).into(profile);
                break;

            case 'K' :
                Glide.with(UserProfile.this).load(R.drawable.ic_k).into(profile);
                break;
            case 'k' :
                Glide.with(UserProfile.this).load(R.drawable.ic_k).into(profile);
                break;
            case 'L' :
                Glide.with(UserProfile.this).load(R.drawable.ic_l).into(profile);
                break;
            case 'l' :
                Glide.with(UserProfile.this).load(R.drawable.ic_l).into(profile);
                break;
            case 'M' :
                Glide.with(UserProfile.this).load(R.drawable.ic_m).into(profile);
                break;
            case 'm' :
                Glide.with(UserProfile.this).load(R.drawable.ic_m).into(profile);
                break;
            case 'N' :
                Glide.with(UserProfile.this).load(R.drawable.ic_n).into(profile);
                break;
            case 'n' :
                Glide.with(UserProfile.this).load(R.drawable.ic_n).into(profile);
                break;
            case 'O' :
                Glide.with(UserProfile.this).load(R.drawable.ic_o).into(profile);
                break;
            case 'o' :
                Glide.with(UserProfile.this).load(R.drawable.ic_o).into(profile);
                break;
            case 'P' :
                Glide.with(UserProfile.this).load(R.drawable.ic_p).into(profile);
                break;
            case 'p' :
                Glide.with(UserProfile.this).load(R.drawable.ic_p).into(profile);
                break;
            case 'Q' :
                Glide.with(UserProfile.this).load(R.drawable.ic_q).into(profile);
                break;
            case 'q' :
                Glide.with(UserProfile.this).load(R.drawable.ic_q).into(profile);
                break;
            case 'R' :
                Glide.with(UserProfile.this).load(R.drawable.ic_r).into(profile);
                break;
            case 'r' :
                Glide.with(UserProfile.this).load(R.drawable.ic_r).into(profile);
                break;
            case 'S' :
                Glide.with(UserProfile.this).load(R.drawable.ic_s).into(profile);
                break;
            case 's' :
                Glide.with(UserProfile.this).load(R.drawable.ic_s).into(profile);
                break;
            case 'T' :
                Glide.with(UserProfile.this).load(R.drawable.ic_t).into(profile);
                break;
            case 't' :
                Glide.with(UserProfile.this).load(R.drawable.ic_t).into(profile);
                break;
            case 'U' :
                Glide.with(UserProfile.this).load(R.drawable.ic_u).into(profile);
                break;
            case 'u' :
                Glide.with(UserProfile.this).load(R.drawable.ic_u).into(profile);
                break;
            case 'V' :
                Glide.with(UserProfile.this).load(R.drawable.ic_v).into(profile);
                break;
            case 'v' :
                Glide.with(UserProfile.this).load(R.drawable.ic_v).into(profile);
                break;
            case 'W' :
                Glide.with(UserProfile.this).load(R.drawable.ic_w).into(profile);
                break;
            case 'w' :
                Glide.with(UserProfile.this).load(R.drawable.ic_w).into(profile);
                break;
            case 'X' :
                Glide.with(UserProfile.this).load(R.drawable.ic_x).into(profile);
                break;
            case 'x' :
                Glide.with(UserProfile.this).load(R.drawable.ic_x).into(profile);
                break;
            case 'Y' :
                Glide.with(UserProfile.this).load(R.drawable.ic_y).into(profile);
                break;
            case 'y' :
                Glide.with(UserProfile.this).load(R.drawable.ic_y).into(profile);
                break;
            case 'Z' :
                Glide.with(UserProfile.this).load(R.drawable.ic_z).into(profile);
                break;
            case 'z' :
                Glide.with(UserProfile.this).load(R.drawable.ic_z).into(profile);
                break;
            default:

                Glide.with(UserProfile.this).load(R.drawable.profile_1).into(profile);
                break;
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == LAUNCH_SECOND_ACTIVITY) {
            if(resultCode == Activity.RESULT_OK){
                String result = data.getStringExtra("result");
                if (result.equals("update")){
                    getCurrentUserInfo();
                }


            }
            if (resultCode == Activity.RESULT_CANCELED) {
                // Write your code if there's no result
            }
        }
    } //onActivityResult

    public void loadPost(String uid) {
        progressBarBottom.setVisibility(View.VISIBLE);

        Query query = FirebaseFirestore.getInstance().collection("postFeedData").whereEqualTo("uid", uid)
                .orderBy("date", Query.Direction.DESCENDING).limit(5);

        postOptions.clear();

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot  : queryDocumentSnapshots.getDocuments()){
                    PostHolder postHolder = snapshot.toObject(PostHolder.class);
                    postHolder.setPostId(snapshot.getId());
                    postOptions.add(postHolder);
                }
                progressBarBottom.setVisibility(View.GONE);

                if (queryDocumentSnapshots.getDocuments().size()>0){
                    lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                }
                adapter.notifyDataSetChanged();


            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: "+e);
            }
        });

    }

    private void fetchNextPostsData(Query query) {

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot  : queryDocumentSnapshots.getDocuments()){
                    PostHolder postHolder = snapshot.toObject(PostHolder.class);
                    postHolder.setPostId(snapshot.getId());
                    postOptions.add(postHolder);
                }
                progressBarBottom.setVisibility(View.GONE);
                adapter.notifyDataSetChanged();

                if (queryDocumentSnapshots.getDocuments().size()>0){
                    lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                }

            }
        });

    }


}