package com.appdroid.hellokrushi.Activities;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Adapter.HotSearchListAdepter;
import com.appdroid.hellokrushi.Adapter.HotSearchListForOutsideAdepter;
import com.appdroid.hellokrushi.Adapter.ProductAdapter;
import com.appdroid.hellokrushi.Adapter.ReviewAdapter;
import com.appdroid.hellokrushi.Adapter.SearchListAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.ECommers.ShopsList;
import com.appdroid.hellokrushi.Holder.DistrictDataSet;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolderForRegistration;
import com.appdroid.hellokrushi.Holder.HotSearchHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;
import com.appdroid.hellokrushi.retrofit.OurRetrofit;
import com.appdroid.hellokrushi.room.SearchQueryRoomHolder;
import com.appdroid.hellokrushi.room.UserPostsRoomDatabase;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.ShopsAdepter;
import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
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
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import ch.hsr.geohash.GeoHash;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import uk.co.mgbramwell.geofire.android.GeoFire;
import uk.co.mgbramwell.geofire.android.model.BoundingBox;
import uk.co.mgbramwell.geofire.android.model.Distance;
import uk.co.mgbramwell.geofire.android.model.DistanceUnit;
import uk.co.mgbramwell.geofire.android.model.QueryLocation;
import uk.co.mgbramwell.geofire.android.query.GeoFireQuery;
import uk.co.mgbramwell.geofire.android.utils.BoundingBoxUtils;

public class ProductList extends AppCompatActivity {

    private static final String TAG = "ProductListAA";
    String pinCode;
    static String category;
    int limit = 30;
    TextView toolbarTitle;

    static RecyclerView recyclerView;
    RecyclerView recyclerViewForSearch,hotSearchRecyclerView;
    GridLayoutManager manager;
    static List<ProductHolder> productsList;
    List<ProductHolder> tempProductList;
    static ProductAdapter adapter;

    public static Boolean isScrollingForNew = true;
    public static int previoustotal= 0;
    int page =1;
    int currentItems, totalItems,scrollOutItems;
    boolean nowFistTimeScrolling = true;
    private boolean isScrolling = false;


    Query nextQuery = null,searchNextQuery;
    static DocumentSnapshot lastVisible;

    LottieAnimationView progressBar;
    static RelativeLayout noDataFound;
    ImageView back;

    static String longitude;
    static String latitude;
    RelativeLayout searchLayout;

    List<SearchQueryRoomHolder> searchQueryRoomHolders;
    SearchListAdepter searchListAdepter;
    HotSearchListAdepter hotSearchListAdepter;
    public static AlertDialog alertDialog;
    AlertDialog.Builder builder;
    RelativeLayout noSearchHistory;
    EditText searchBar;
    ImageView search_voice_btn;

    ActivityResultLauncher<Intent> someActivityResultLauncher ;
    static boolean executedFromSearch = false;
     boolean executedFromFilter = false;
    static String searchQuery;

    static TextView clearButton;
    static TextView searchTitle;
    List<HotSearchHolder> hotSearchHolderList;
    ImageView filter;
    public final static double AVERAGE_RADIUS_OF_EARTH_KM = 6371;
    BottomSheetDialog sheetDialogForFilter;

    Spinner districtSpinner;
    List<DistrictHolderForRegistration> districtList;
    List<String> districtNamesForList;
    private ArrayAdapter<String> districtAdepter;
    String selectedDistrict = "कृपया जिल्हा निवडा";
    int selectedDistrictPosition,selectedTalukaPosition;

    Spinner talukaSpinner;
    private ArrayAdapter<String>  talukaAdepter;
    String selectedTaluka = "कृपया तालुका निवडा";
    List<TalukaHolders> talukaHoldersList;
    List<String> talukaNamesForList;

    Spinner villageSpinner;
    private ArrayAdapter<String> villageAdepter;
    String selectedVillage = "कृपया गाव निवडा";
    List<VillagesHolder> villagesHolderList;
    List<String> villageNamesForList;
    Button submitFilterBTN;

    Chip districtChip,tahsilChip,villageChip;
    public static boolean highToLowFlag,lowToHighFlag;
    RadioGroup radioGroupForFiler;
    ImageView filterByPrice;

    BottomSheetDialog filterByPriceSheet;
    ImageView close,closeForPrice;

    RecyclerView recyclerViewForHotSearchOutside;
    HotSearchListForOutsideAdepter hotSearchListForOutsideAdepter;
    List<HotSearchHolder> hotSearchHolderListForOutSide;


    LinearLayout locationLayout,linearLayoutNotGettingLocation;
    Button enableLocation;


    LocationRequest mLocationRequest;
    LocationCallback mLocationCallback;
    private int checkCode = 0x1;
    private int mRequestCode = 11;
    Dialog progressDialog;
    TextView textViewForProgressDialog;

    RelativeLayout lay1,shoplayout;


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

    RecyclerView shopRecyclerView;
    List<ShopHolder> shopHolderList;


    private NestedScrollView nestedScrollView;
    private boolean isLoading = false;
    private boolean isLastItemReached = false;

    TextView seeMoreShops;
     @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferencesA = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferencesA.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_product_list);
         seeMoreShops = findViewById(R.id.seeMoreShops);
         shoplayout  = findViewById(R.id.shoplayout);

        nestedScrollView = findViewById(R.id.nestedScrollView);

         seeMoreShops.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {
                 Intent i = new Intent(ProductList.this, ShopsList.class);
                 i.putExtra("category",category);
                 startActivity(i);
             }
         });




        {
            shopRecyclerView = findViewById(R.id.shopRecyclerView);
            shopRecyclerView.setHasFixedSize(true);

            shopRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,
                    false));

            shopHolderList = new ArrayList<>();

            linearLayoutNotGettingLocation = findViewById(R.id.linearLayoutNotGettingLocation);
            linearLayoutNotGettingLocation.setVisibility(View.VISIBLE);
            enableLocation = findViewById(R.id.enableLocation);

            progressDialog = new Dialog(ProductList.this);
            progressDialog.setContentView(R.layout.progress_dialog);
            textViewForProgressDialog = progressDialog.findViewById(R.id.per);
            textViewForProgressDialog.setVisibility(View.VISIBLE);
            textViewForProgressDialog.setText("Please Wait");
            lay1 = findViewById(R.id.lay1);

            allAboutLocationEbable();

            recyclerViewForHotSearchOutside = findViewById(R.id.hotSearchRecyclerView);
            recyclerViewForHotSearchOutside.hasFixedSize();
            recyclerViewForHotSearchOutside.setLayoutManager(new LinearLayoutManager(ProductList.this, LinearLayoutManager.HORIZONTAL, false));
            hotSearchHolderListForOutSide = new ArrayList<>();

            hotSearchListForOutsideAdepter = new HotSearchListForOutsideAdepter(ProductList.this, hotSearchHolderListForOutSide);

            highToLowFlag = false;
            lowToHighFlag = false;

            districtChip = findViewById(R.id.districtChip);
            tahsilChip = findViewById(R.id.tahsilChip);
            villageChip = findViewById(R.id.villageChip);

            filterByPrice = findViewById(R.id.filterByPrice);

            filterByPriceSheet = new BottomSheetDialog(this);
            filterByPriceSheet.setContentView(R.layout.filter_by_price);

            executedFromFilter = false;
            SharedPreferences sharedPreferences = getSharedPreferences("Location", MODE_PRIVATE);
            longitude = sharedPreferences.getString("longitude", "");
            latitude = sharedPreferences.getString("latitude", "");

            sheetDialogForFilter = new BottomSheetDialog(ProductList.this);
            sheetDialogForFilter.setContentView(R.layout.filter_bottom_sheet);
            close = sheetDialogForFilter.findViewById(R.id.close);

            radioGroupForFiler = sheetDialogForFilter.findViewById(R.id.radioGroupForFiler);
            closeForPrice = filterByPriceSheet.findViewById(R.id.closeForPrice);

            districtSpinner = sheetDialogForFilter.findViewById(R.id.districtSpinner);
            talukaSpinner = sheetDialogForFilter.findViewById(R.id.talukaSpinner);
            villageSpinner = sheetDialogForFilter.findViewById(R.id.villageSpinner);
            submitFilterBTN = sheetDialogForFilter.findViewById(R.id.submitFilterBTN);

            filter = findViewById(R.id.filter);

            searchTitle = findViewById(R.id.searchTitle);
            clearButton = findViewById(R.id.clearButton);

            previoustotal = 0;

            noDataFound = findViewById(R.id.loadingAnim);

            pinCode = getIntent().getStringExtra("pincode");
            category = getIntent().getStringExtra("category");


            toolbarTitle = findViewById(R.id.toolbarTitle);
            back = findViewById(R.id.back);
            progressBar = findViewById(R.id.progressBar);

            recyclerView = findViewById(R.id.recyclerView);
            manager = new GridLayoutManager(ProductList.this, 2);
            recyclerView.setLayoutManager(manager);
            recyclerView.setItemAnimator(new DefaultItemAnimator());
            recyclerView.hasFixedSize();
            productsList = new ArrayList<>();
            productsList.clear();
            adapter = new ProductAdapter(productsList, ProductList.this, "fromNormal");
            recyclerView.setAdapter(adapter);

            toolbarTitle.setText(category);

            searchLayout = findViewById(R.id.searchLayout);
            search_voice_btn = findViewById(R.id.search_voice_btn);


            SharedPreferences forLocation = getSharedPreferences("Location", Context.MODE_PRIVATE);
            String longTest = forLocation.getString("longitude", "");

            if (isLocationEnabled() && !longTest.isEmpty()) {
                linearLayoutNotGettingLocation.setVisibility(View.GONE);
                lay1.setVisibility(View.VISIBLE);
            } else {
                linearLayoutNotGettingLocation.setVisibility(View.VISIBLE);
                lay1.setVisibility(View.GONE);
            }

            if (category.equals("खत दुकान / कृषी सेवा केंद्र")) {
                filterByPrice.setVisibility(View.GONE);
            }

            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    sheetDialogForFilter.dismiss();
                }
            });

            closeForPrice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    filterByPriceSheet.dismiss();
                }
            });

            filter.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    districtSpinner.post(new Runnable() {
                        @Override
                        public void run() {
                            if (districtAdepter != null) {
                                districtSpinner.setSelection(districtAdepter.getPosition("कृपया जिल्हा निवडा"));
                            }

                        }
                    });

                    districtSpinner.setVisibility(View.GONE);
                    talukaSpinner.setVisibility(View.GONE);
                    villageSpinner.setVisibility(View.GONE);


                    sheetDialogForFilter.show();
                }
            });

            radioGroupForFiler.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(RadioGroup radioGroup, int i) {
                    switch (i) {
                        case R.id.lowToHigh:

                            highToLowFlag = false;
                            lowToHighFlag = true;
                            previoustotal = 0;


                            priceFilterFunct();

                            break;
                        case R.id.highToLow:
                            highToLowFlag = true;
                            lowToHighFlag = false;
                            previoustotal = 0;

                            priceFilterFunct();


                            break;
                    }
                }
            });

            districtChip.setOnCloseIconClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    districtChip.setVisibility(View.GONE);
                    resetData();
                    Query query = null;

                    previoustotal = 0;


                    if ((villageChip.getVisibility() == View.VISIBLE)) {

                        selectedDistrict = "कृपया जिल्हा निवडा";
                        selectedTaluka = "कृपया तालुका निवडा";

                        if (lowToHighFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("village", selectedVillage).orderBy("nextPrice", Query.Direction.ASCENDING).limit(limit);
                        } else if (highToLowFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("village", selectedVillage).orderBy("nextPrice", Query.Direction.DESCENDING).limit(limit);
                        } else {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("village", selectedVillage).limit(limit);
                        }

                        getDataNow(query);

                    } else if ((tahsilChip.getVisibility() == View.VISIBLE)) {


                        selectedVillage = "कृपया गाव निवडा";

                        if (lowToHighFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("tahsil", selectedTaluka).orderBy("nextPrice", Query.Direction.ASCENDING)
                                    .limit(limit);
                        } else if (highToLowFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("tahsil", selectedTaluka).orderBy("nextPrice", Query.Direction.DESCENDING)
                                    .limit(limit);
                        } else {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("tahsil", selectedTaluka).limit(limit);
                        }


                        getDataNow(query);

                    } else {
                        executedFromSearch = false;
                        executedFromFilter = false;
                        previoustotal = 0;
                        getProductWithNearByLocation(category);
                    }

                }
            });

            tahsilChip.setOnCloseIconClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    tahsilChip.setVisibility(View.GONE);
                    resetData();
                    previoustotal = 0;
                    Query query = null;


                    districtChip.setEnabled(true);

                    selectedTaluka = "कृपया तालुका निवडा";

                    if (lowToHighFlag) {
                        query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                .whereEqualTo("district", selectedDistrict).orderBy("nextPrice", Query.Direction.ASCENDING)
                                .limit(limit);
                    } else if (highToLowFlag) {
                        query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                .whereEqualTo("district", selectedDistrict).orderBy("nextPrice", Query.Direction.DESCENDING)
                                .limit(limit);
                    } else {
                        query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                .whereEqualTo("district", selectedDistrict).limit(limit);
                    }

                    getDataNow(query);


                }
            });

            villageChip.setOnCloseIconClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    villageChip.setVisibility(View.GONE);
                    resetData();
                    previoustotal = 0;
                    Query query = null;


                    tahsilChip.setEnabled(true);


                    selectedVillage = "कृपया गाव निवडा";

                    if (lowToHighFlag) {
                        query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                .whereEqualTo("tahsil", selectedTaluka).orderBy("nextPrice", Query.Direction.ASCENDING)
                                .limit(limit);
                    } else if (highToLowFlag) {
                        query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                .whereEqualTo("tahsil", selectedTaluka).orderBy("nextPrice", Query.Direction.DESCENDING)
                                .limit(limit);
                    } else {
                        query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                .whereEqualTo("tahsil", selectedTaluka).limit(limit);
                    }


                    getDataNow(query);


                }
            });

/*
            recyclerView.setOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);

                    if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL) {
                        //   isScrolling = true;
                    }

                }

                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);

                    currentItems = manager.getChildCount();
                    totalItems = manager.getItemCount();
                    scrollOutItems = manager.findFirstVisibleItemPosition();

                    Log.d("appdroidssssssssss", isScrollingForNew + "current itek " + currentItems + " total Item " + totalItems + " scrollout " + scrollOutItems + " is scro " + isScrollingForNew + " previas totoal " + previoustotal);
                    if (isScrollingForNew) {
                        if (totalItems > previoustotal) {

                            previoustotal = totalItems;
                            page++;

                            isScrollingForNew = false;

                        }

                    }

                    if (!isScrollingForNew && (currentItems + scrollOutItems) == totalItems) {

                        Log.d("currentItem", "onScrolled: " + currentItems);
                        Log.d("scrollOutItems", "onScrolled: " + scrollOutItems);
                        Log.d("totalItems", "onScrolled: " + totalItems);

                        isScrollingForNew = true;
                        progressBar.setVisibility(View.VISIBLE);


                        Log.d("firstTimeAAAAAAAAAAAA", "firstTime " + nowFistTimeScrolling);

                        if (nowFistTimeScrolling) {
                            Log.d("AAAFSCSF", "onScrolled:sagggg  scroll firstTime executedFromSearch : " + executedFromSearch);


                            QueryLocation queryLocation = QueryLocation.fromDegrees(Double.parseDouble(latitude), Double.parseDouble(longitude));
                            Distance searchDistance = new Distance(500.0, DistanceUnit.KILOMETERS);


                            BoundingBoxUtils geoPointUtils = new BoundingBoxUtils(searchDistance.getUnit());
                            BoundingBox boundingBox = geoPointUtils.getBoundingBox(queryLocation, searchDistance.getDistance());

                            CollectionReference collectionReference = FirebaseFirestore.getInstance().collection("ECommerce");
                            GeoFire geoFire = new GeoFire(collectionReference);


                            if (executedFromSearch) {

                                if (lowToHighFlag) {

                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.ASCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .whereArrayContains("keywords", searchQuery.toLowerCase(Locale.ROOT))
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else if (highToLowFlag) {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .whereArrayContains("keywords", searchQuery.toLowerCase(Locale.ROOT))
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .whereArrayContains("keywords", searchQuery.toLowerCase(Locale.ROOT))
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                }


                            } else if (executedFromFilter) {

                                Log.d(TAG, "onScrolledLLLL " + executedFromFilter + " selectedDistrict: " + selectedDistrict
                                        + " selectedTaluka : " + selectedTaluka + " selectedVillage: " + selectedVillage);


                                //  order by From filter baki aahe...///////////


                                if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा") && !selectedVillage.equals("कृपया गाव निवडा")) {


                                    if (lowToHighFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("village", selectedVillage)

                                                .orderBy("nextPrice", Query.Direction.ASCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else if (highToLowFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("village", selectedVillage)

                                                .orderBy("nextPrice", Query.Direction.DESCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("village", selectedVillage)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    }


                                } else if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && selectedTaluka.equals("कृपया तालुका निवडा")) {

                                    Log.d(TAG, "onScrolledLLLL:" + " from2");

                                    Log.d("executedFromFilter", "onScrolled:2 :" + selectedDistrict);

                                    if (lowToHighFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)

                                                .whereEqualTo("district", selectedDistrict)
                                                .orderBy("nextPrice", Query.Direction.ASCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else if (highToLowFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("district", selectedDistrict)
                                                .orderBy("nextPrice", Query.Direction.DESCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("district", selectedDistrict)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    }


                                } else if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा") && selectedVillage.equals("कृपया गाव निवडा")) {
                                    Log.d(TAG, "onScrolledLLLL:" + " from3");

                                    Log.d("executedFromFilter", "onScrolled: :" + selectedTaluka);

                                    if (lowToHighFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("tahsil", selectedTaluka)
                                                .orderBy("nextPrice", Query.Direction.ASCENDING)

                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else if (highToLowFlag) {

                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("tahsil", selectedTaluka)
                                                .orderBy("nextPrice", Query.Direction.DESCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("tahsil", selectedTaluka)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    }

                                }

                            } else {

                                if (lowToHighFlag) {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.ASCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else if (highToLowFlag) {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                }


                            }

                        }

                        getNextData(nextQuery);

                    }

                }
            });
*/

            submitFilterBTN.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {


                    if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा") && !selectedVillage.equals("कृपया गाव निवडा")) {

                        Query query;

                        if (lowToHighFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .whereEqualTo("category", category).whereEqualTo("village", selectedVillage)
                                    .orderBy("nextPrice", Query.Direction.ASCENDING).limit(limit);
                        } else if (highToLowFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .whereEqualTo("category", category).whereEqualTo("village", selectedVillage)
                                    .orderBy("nextPrice", Query.Direction.DESCENDING).limit(limit);
                        } else {
                            query = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .whereEqualTo("category", category).whereEqualTo("village", selectedVillage).limit(limit);
                        }


                        getDataNow(query);

                        districtChip.setText(selectedDistrict);
                        tahsilChip.setText(selectedTaluka);
                        villageChip.setText(selectedVillage);

                        districtChip.setVisibility(View.VISIBLE);
                        tahsilChip.setVisibility(View.VISIBLE);
                        villageChip.setVisibility(View.VISIBLE);

                        districtChip.setEnabled(false);
                        tahsilChip.setEnabled(false);


                    } else if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && selectedTaluka.equals("कृपया तालुका निवडा")) {

                        districtChip.setText(selectedDistrict);


                        Query query = null;


                        if (lowToHighFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .whereEqualTo("category", category).whereEqualTo("district", selectedDistrict)
                                    .orderBy("nextPrice", Query.Direction.ASCENDING).limit(limit);
                        } else if (highToLowFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .whereEqualTo("category", category).whereEqualTo("district", selectedDistrict)
                                    .orderBy("nextPrice", Query.Direction.DESCENDING).limit(limit);
                        } else {
                            query = FirebaseFirestore.getInstance().collection("ECommerce")
                                    .whereEqualTo("category", category).whereEqualTo("district", selectedDistrict)
                                    .limit(limit);
                        }

                        getDataNow(query);

                        districtChip.setVisibility(View.VISIBLE);
                        tahsilChip.setVisibility(View.GONE);
                        villageChip.setVisibility(View.GONE);


                    } else if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा") && selectedVillage.equals("कृपया गाव निवडा")) {

                        districtChip.setText(selectedDistrict);
                        tahsilChip.setText(selectedTaluka);


                        Query query = null;


                        if (lowToHighFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("tahsil", selectedTaluka).orderBy("nextPrice", Query.Direction.ASCENDING).limit(limit);
                        } else if (highToLowFlag) {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("tahsil", selectedTaluka).orderBy("nextPrice", Query.Direction.DESCENDING).limit(limit);
                        } else {
                            query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category", category)
                                    .whereEqualTo("tahsil", selectedTaluka).limit(limit);
                        }

                        getDataNow(query);

                        districtChip.setVisibility(View.VISIBLE);
                        tahsilChip.setVisibility(View.VISIBLE);
                        villageChip.setVisibility(View.GONE);

                        districtChip.setEnabled(false);

                    }

                    sheetDialogForFilter.dismiss();
                }
            });
        }


        nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {
                    // Check if not already loading
                    if (!isLoading && !isLastItemReached && lastVisible != null) {
                        isLoading = true;
                        progressBar.setVisibility(View.VISIBLE);
                        // Fetch next set of data


                        Log.d("firstTimeAAAAAAAAAAAA", "firstTime " + nowFistTimeScrolling);

                        if (nowFistTimeScrolling) {
                            Log.d("AAAFSCSF", "onScrolled:sagggg  scroll firstTime executedFromSearch : " + executedFromSearch);


                            QueryLocation queryLocation = QueryLocation.fromDegrees(Double.parseDouble(latitude), Double.parseDouble(longitude));
                            Distance searchDistance = new Distance(500.0, DistanceUnit.KILOMETERS);


                            BoundingBoxUtils geoPointUtils = new BoundingBoxUtils(searchDistance.getUnit());
                            BoundingBox boundingBox = geoPointUtils.getBoundingBox(queryLocation, searchDistance.getDistance());

                            CollectionReference collectionReference = FirebaseFirestore.getInstance().collection("ECommerce");
                            GeoFire geoFire = new GeoFire(collectionReference);


                            if (executedFromSearch) {

                                if (lowToHighFlag) {

                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.ASCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .whereArrayContains("keywords", searchQuery.toLowerCase(Locale.ROOT))
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else if (highToLowFlag) {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .whereArrayContains("keywords", searchQuery.toLowerCase(Locale.ROOT))
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .whereArrayContains("keywords", searchQuery.toLowerCase(Locale.ROOT))
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                }


                            } else if (executedFromFilter) {

                                Log.d(TAG, "onScrolledLLLL " + executedFromFilter + " selectedDistrict: " + selectedDistrict
                                        + " selectedTaluka : " + selectedTaluka + " selectedVillage: " + selectedVillage);


                                //  order by From filter baki aahe...///////////


                                if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा") && !selectedVillage.equals("कृपया गाव निवडा")) {


                                    if (lowToHighFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("village", selectedVillage)

                                                .orderBy("nextPrice", Query.Direction.ASCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else if (highToLowFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("village", selectedVillage)

                                                .orderBy("nextPrice", Query.Direction.DESCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("village", selectedVillage)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    }


                                } else if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && selectedTaluka.equals("कृपया तालुका निवडा")) {

                                    Log.d(TAG, "onScrolledLLLL:" + " from2");

                                    Log.d("executedFromFilter", "onScrolled:2 :" + selectedDistrict);

                                    if (lowToHighFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)

                                                .whereEqualTo("district", selectedDistrict)
                                                .orderBy("nextPrice", Query.Direction.ASCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else if (highToLowFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("district", selectedDistrict)
                                                .orderBy("nextPrice", Query.Direction.DESCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("district", selectedDistrict)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    }


                                } else if (!selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा") && selectedVillage.equals("कृपया गाव निवडा")) {
                                    Log.d(TAG, "onScrolledLLLL:" + " from3");

                                    Log.d("executedFromFilter", "onScrolled: :" + selectedTaluka);

                                    if (lowToHighFlag) {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("tahsil", selectedTaluka)
                                                .orderBy("nextPrice", Query.Direction.ASCENDING)

                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else if (highToLowFlag) {

                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("tahsil", selectedTaluka)
                                                .orderBy("nextPrice", Query.Direction.DESCENDING)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    } else {
                                        nextQuery = geoFire.query()
                                                .whereEqualTo("category", category)
                                                .whereEqualTo("tahsil", selectedTaluka)
                                                .startAfter(lastVisible)
                                                .limit(limit)
                                                .build();
                                    }

                                }

                            } else {

                                if (lowToHighFlag) {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.ASCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else if (highToLowFlag) {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .orderBy("nextPrice", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                } else {
                                    nextQuery = geoFire.query()
                                            .whereEqualTo("category", category)
                                            .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                                            .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                                            .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                                            .startAfter(lastVisible)
                                            .limit(limit)
                                            .build();
                                }


                            }

                        }







                        getNextData();
                    }
                }
            }
        });



        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        Rect displayRectangle = new Rect();
        Window window = ProductList.this.getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        builder = new AlertDialog.Builder(ProductList.this,R.style.CustomAlertDialog);

        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(ProductList.this).inflate(R.layout.full_screen_search_dialog, viewGroup, false);
        dialogView.setMinimumWidth((int)(displayRectangle.width() * 1f));
        dialogView.setMinimumHeight((int)(displayRectangle.height() * 1f));
        builder.setView(dialogView);

        alertDialog = builder.create();
        hotSearchHolderList  = new ArrayList<>();

        recyclerViewForSearch = dialogView.findViewById(R.id.recentSearchRecyclerView);
        recyclerViewForSearch.hasFixedSize();
        recyclerViewForSearch.setLayoutManager(new LinearLayoutManager(ProductList.this));

        hotSearchRecyclerView = dialogView.findViewById(R.id.hotSearchRecyclerView);
        hotSearchRecyclerView.hasFixedSize();
        hotSearchRecyclerView.setLayoutManager(new LinearLayoutManager(ProductList.this));

        noSearchHistory = dialogView.findViewById(R.id.noSearchHistory);

        searchQueryRoomHolders = new ArrayList<>();
        searchLayout = findViewById(R.id.searchLayout);

        searchListAdepter = new SearchListAdepter(ProductList.this,searchQueryRoomHolders, "non");
        hotSearchListAdepter = new HotSearchListAdepter(ProductList.this,hotSearchHolderList);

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

        districtSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedDistrict = adapterView.getSelectedItem().toString();
                if (!selectedDistrict.equals("कृपया जिल्हा निवडा")){
                    selectedDistrictPosition = i;
                    getTalukaList(i);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        talukaSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedTaluka = adapterView.getSelectedItem().toString();
                if (!selectedTaluka.equals("कृपया तालुका निवडा")){
                    try {
                        selectedTalukaPosition = i;
                        getVillagesList(i);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        villageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedVillage = adapterView.getSelectedItem().toString();

            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        filterByPrice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                filterByPriceSheet.show();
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


        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
/*                executedFromSearch = false;
                executedFromFilter = false;
*//*                isLastItemReached = false;
                isLoading = false;*//*
                previoustotal = 0;
                getProductWithNearByLocation(category);
                clearButton.setVisibility(View.GONE);
                searchTitle.setVisibility(View.GONE);
                noDataFound.setVisibility(View.GONE);*/

                resetData();
            }
        });

        searchLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ImageView back;

                TextView clearHistory;

                back = dialogView.findViewById(R.id.back);
                searchBar = dialogView.findViewById(R.id.searchQuery);

                clearHistory = dialogView.findViewById(R.id.clearHistory);

                getSearchHistory(recyclerViewForSearch);

                getHotSearchCall(hotSearchRecyclerView);

                searchBar.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                        searchListAdepter.getFilter().filter(charSequence.toString());

                    }

                    @Override
                    public void afterTextChanged(Editable editable) {

                    }
                });

                searchBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                    @Override
                    public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                            //    Toast.makeText(MainActivity.this, ""+searchBar.getText().toString(), Toast.LENGTH_SHORT).show();

                            performActionForSearch(searchBar.getText().toString());
                            searchBar.setText("");
                            return true;
                        }
                        return false;
                    }
                });

                back.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                    }
                });

                clearHistory.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                UserPostsRoomDatabase.getInstance(ProductList.this).postsDao().clearAllHistory();
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        searchListAdepter.notifyItemRangeRemoved(0,searchQueryRoomHolders.size());
                                        searchQueryRoomHolders.clear();

                                        try {
                                            SearchListAdepter.searchListAll.clear();
                                        }catch (Exception e) {

                                        }

                                       // noSearchHistory.setVisibility(View.VISIBLE);
                                    }
                                });

                            }
                        }).start();
                    }
                });

                alertDialog.show();

            }
        });

        getVibhagList();

        getShopsList();

        getHotSearchForOutside(recyclerViewForHotSearchOutside);

        if(!latitude.isEmpty()){
            getProductWithNearByLocation(category);

            //fetchInitialData();
        }

    }

    private void resetData() {
        // Reset all necessary flags and lists
        isLoading = false;
        isLastItemReached = false;
        executedFromSearch = false;
        executedFromFilter = false;
        searchQuery = "";
        lastVisible = null;

        // Clear product list
        productsList.clear();
        adapter.notifyDataSetChanged();

        // Update UI components
        searchTitle.setVisibility(View.GONE);
        clearButton.setVisibility(View.GONE);
        noDataFound.setVisibility(View.GONE);

        // Reset and fetch initial data
        getProductWithNearByLocation(category);
    }


    ShopsAdepter shopsAdepter;
    private void getShopsList() {
        Query query = FirebaseFirestore.getInstance().collection("Shops")
                .orderBy("date", Query.Direction.ASCENDING).whereEqualTo("categorySelected",category).limit(10);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                 for (DocumentSnapshot documentSnapshot: queryDocumentSnapshots.getDocuments()){
                     ShopHolder shopHolder = documentSnapshot.toObject(ShopHolder.class);
                     shopHolder.setDocID(documentSnapshot.getId());
                     shopHolderList.add(shopHolder);
                 }
                shopsAdepter   = new ShopsAdepter(shopHolderList, ProductList.this);
                shopRecyclerView.setAdapter(shopsAdepter);

                if (shopHolderList.size() == 0){
                    shoplayout.setVisibility(View.GONE);
                }else {
                    shoplayout.setVisibility(View.VISIBLE);
                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

                Log.d(TAG, "addOnFailureListener: "+e.getLocalizedMessage());
            }
        });
    }

/*    private void fetchInitialData() {
        double latitude = Double.parseDouble(this.latitude); // User's current latitude
        double longitude = Double.parseDouble(this.longitude); // User's current longitude

        double earthRadius = 6371.0; // Earth's radius in kilometers
        double latChange = 500 / earthRadius;
        double lonChange = Math.toDegrees(500 / (earthRadius * Math.cos(Math.toRadians(latitude))));

        double minLat = latitude - Math.toDegrees(latChange);
        double maxLat = latitude + Math.toDegrees(latChange);
        double minLon = longitude - lonChange;
        double maxLon = longitude + lonChange;

       // String lowerGeohash = com.github.davidmoten.geo.GeoHash.encodeHash(minLat, minLon, 6);
    //    String upperGeohash = com.github.davidmoten.geo.GeoHash.encodeHash(maxLat, maxLon, 6);


        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .whereEqualTo("category", category)   .orderBy("geohash", Query.Direction.ASCENDING)
                        .startAt(lowerGeohash).endAt(upperGeohash);


        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {

                for (QueryDocumentSnapshot document : task.getResult()) {
                    ProductHolder product = document.toObject(ProductHolder.class);
                    productsList.add(product);
                }

                Log.d(TAG, "fetchInitialData: "+productsList.size());
                recyclerView.setVisibility(View.VISIBLE);

                noDataFound.setVisibility(View.GONE);
                // Update your UI with the nearby products
                adapter.notifyDataSetChanged();
            } else {
                Log.d(TAG, "Error getting documents: ", task.getException());
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "addOnFailureListener: "+e.getLocalizedMessage());
            }
        });

    }*/


    String selectedDivition = "कृपया विभाग निवडा";
    int selectedDivistionPosition;
    List<VibhagHolder> vibhagHolderList;
    List<String> vibhagNameList;
    private ArrayAdapter<String> vibhagAdepter;

    Spinner vibhagSpinner;

    private void getVibhagList() {
        vibhagSpinner = sheetDialogForFilter.findViewById(R.id.vibhagSpinner);

        vibhagHolderList = new ArrayList<>();
        vibhagNameList = new ArrayList<>();
        Query  query = FirebaseFirestore.getInstance()
                .collection("SaatBara").orderBy("name");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                vibhagNameList.add("कृपया विभाग निवडा");
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    VibhagHolder vibhagHolder = documentSnapshot.toObject(VibhagHolder.class);
                    vibhagHolder.setDocID(documentSnapshot.getId());

                    vibhagHolderList.add(vibhagHolder);
                    vibhagNameList.add(vibhagHolder.getBaseText());
                }

                vibhagAdepter = new ArrayAdapter<>(ProductList.this, R.layout.spinner_layout,
                        vibhagNameList);
                vibhagAdepter.setDropDownViewResource(android.R.layout.simple_expandable_list_item_1);
                vibhagSpinner.setAdapter(vibhagAdepter);
                vibhagSpinner.setVisibility(View.VISIBLE);

            }
        });


        vibhagSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedDivition = adapterView.getSelectedItem().toString().trim();

                if (!selectedDivition.equals("कृपया विभाग निवडा")){
                    selectedDivistionPosition = i;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    getDistrictList();

                                }
                            });

                        }
                    });

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }


    private void allAboutLocationEbable() {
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
                        Toast.makeText(ProductList.this, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                    }
                };
                TedPermission.create()
                        .setPermissionListener(permissionlistener)
                        .setDeniedMessage("If you reject permission,you can not use this weather service\n\nPlease turn on permissions at [Setting] > [Permission]")
                        .setPermissions(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        .check();
            }
        });
    }

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(ProductList.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(ProductList.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        SettingsClient client = LocationServices.getSettingsClient(ProductList.this);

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

        if (ActivityCompat.checkSelfPermission(ProductList.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(ProductList.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        LocationServices.getFusedLocationProviderClient(ProductList.this).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(ProductList.this).getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @SuppressLint("MissingPermission")
            @Override
            public void onSuccess(Location location) {
                if (location != null) {

                    Log.d("CheckingLocation", "Location: "+location.getLatitude());

                    LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                    getAddress(ProductList.this,latLng.latitude,latLng.longitude);

                }else {
                    Log.d("CheckingLocation", "Location: is null ");
                    checkLocationAndTurnOn();
                }
            }
        });

    }

    protected boolean isLocationEnabled(){
        String le = Context.LOCATION_SERVICE;
        LocationManager locationManager = (LocationManager) ProductList.this.getSystemService(le);
        if(!locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)){
            return false;
        } else {
            return true;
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

                SharedPreferences.Editor editor  = context.getSharedPreferences("Location",Context.MODE_PRIVATE).edit();


                editor.putString("longitude", String.valueOf(LONGITUDE));
                editor.putString("latitude", String.valueOf(LATITUDE));

                editor.putString("pinCodeForSearch", postalCode.toString());
                editor.putString("pinCode", postalCode.toString());

                editor.apply();

                pinCode = postalCode;


                linearLayoutNotGettingLocation.setVisibility(View.GONE);
                lay1.setVisibility(View.VISIBLE);
           /*     mainLayout.setVisibility(View.VISIBLE);
                uploadProducts.setVisibility(View.VISIBLE);
*/

                if(!latitude.isEmpty()){
                    getProductWithNearByLocation(category);
                }

                if (progressDialog.isShowing()){
                    progressDialog.dismiss();
                }

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d(TAG, "onActivityResult: "+requestCode+" resuly Code "+resultCode);

        if (requestCode == mRequestCode && resultCode == RESULT_OK) {
            double latitude = data.getDoubleExtra("latitude", 0.00);
            double longitude = data.getDoubleExtra("longitude", 0.00);

            Log.d(TAG, "onActivityResult:latitude : " + latitude + " longitude: " + longitude);
            getAddress(ProductList.this,latitude,longitude);
        }else if (requestCode == checkCode) {

            if(resultCode==RESULT_OK){
                progressDialog.show();
                enableUserLocation();
            }else if(resultCode==RESULT_CANCELED){
                Toast.makeText(ProductList.this, getString(R.string.please_turn_on_the_gps),
                        Toast.LENGTH_SHORT).show();
            }

        }
    }

    private void priceFilterFunct() {

        Log.d(TAG, "priceFilterFunct: "+executedFromSearch);

        if(executedFromSearch){
            gettingDataFromSearch(searchTitle.getText().toString().replace("शोध :",""));
        }else {
            if ((districtChip.getVisibility() == View.GONE) && (tahsilChip.getVisibility() == View.GONE) && (villageChip.getVisibility() == View.GONE)){

                getProductWithNearByLocation(category);

            }else if ((districtChip.getVisibility() == View.VISIBLE) && (tahsilChip.getVisibility() == View.VISIBLE) && (villageChip.getVisibility() == View.VISIBLE)){


                Query query;
                if (lowToHighFlag){
                    query = FirebaseFirestore.getInstance().collection("ECommerce")
                            .whereEqualTo("category",category).whereEqualTo("village",selectedVillage)
                            .orderBy("nextPrice", Query.Direction.ASCENDING).limit(limit);

                }else if (highToLowFlag){
                    query = FirebaseFirestore.getInstance().collection("ECommerce")
                            .whereEqualTo("category",category).whereEqualTo("village",selectedVillage)
                            .orderBy("nextPrice", Query.Direction.DESCENDING).limit(limit);
                }else {
                    query = FirebaseFirestore.getInstance().collection("ECommerce")
                            .whereEqualTo("category",category).whereEqualTo("village",selectedVillage)
                            .limit(limit);
                }

                getDataNow(query);

            }else if ((districtChip.getVisibility() == View.VISIBLE) && (tahsilChip.getVisibility() == View.VISIBLE)){
                Query query;
                if (lowToHighFlag){
                    query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category",category)
                            .whereEqualTo("tahsil",selectedTaluka).orderBy("nextPrice", Query.Direction.ASCENDING)
                            .limit(limit);
                }else if (highToLowFlag){
                    query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category",category)
                            .whereEqualTo("tahsil",selectedTaluka).orderBy("nextPrice", Query.Direction.DESCENDING)
                            .limit(limit);
                }else {
                    query = FirebaseFirestore.getInstance().collection("ECommerce").whereEqualTo("category",category)
                            .whereEqualTo("tahsil",selectedTaluka).limit(limit);
                }

                getDataNow(query);

            }else if ((districtChip.getVisibility() == View.VISIBLE)){

                Query query;

                if (lowToHighFlag){
                    query =  FirebaseFirestore.getInstance().collection("ECommerce")
                            .whereEqualTo("category",category).whereEqualTo("district",selectedDistrict)
                            .orderBy("nextPrice", Query.Direction.ASCENDING).limit(limit);
                }else if (highToLowFlag){
                    query =  FirebaseFirestore.getInstance().collection("ECommerce")
                            .whereEqualTo("category",category).whereEqualTo("district",selectedDistrict)
                            .orderBy("nextPrice", Query.Direction.DESCENDING).limit(limit);
                }else {
                    query =  FirebaseFirestore.getInstance().collection("ECommerce")
                            .whereEqualTo("category",category).whereEqualTo("district",selectedDistrict)
                            .limit(limit);
                }

                getDataNow(query);
            }
        }

    }

    private void getDataNow(Query query) {
        previoustotal = 0;
        executedFromFilter = true;
        sheetDialogForFilter.dismiss();

        tempProductList = new ArrayList<>();
        productsList.clear();

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {
                if (value.getDocuments() != null) {
                    productsList.clear();

                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude), Double.parseDouble(longitude), Double.parseDouble(productModel.getLatitude()), Double.parseDouble(productModel.getLongitude())));
                        productsList.add(productModel);
                        Log.d(TAG, "onSuccess:callAAAAAAA " + productModel.getTitle());
                    }

                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();

                    if (value.getDocuments().size() > 0) {
                        noDataFound.setVisibility(View.GONE);
                        lastVisible = value.getDocuments().get(value.size() - 1);

                        // Set nextQuery for pagination
                        nextQuery = query.startAfter(lastVisible).limit(limit);
                    } else {
                        noDataFound.setVisibility(View.VISIBLE);
                        lastVisible = null; // No more documents
                    }
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onSuccess:callAAAAAAA " + e.getLocalizedMessage());
            }
        });
    }



    /*    private void getDataNow(Query query) {


        previoustotal = 0;
        executedFromFilter=true;
        sheetDialogForFilter.dismiss();

        tempProductList = new ArrayList<>();
        productsList.clear();

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {
                if (value.getDocuments() != null){
                    productsList.clear();

                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(productModel.getLatitude()),Double.parseDouble(productModel.getLongitude())));
                        productsList.add(productModel);
                        Log.d(TAG, "onSuccess:callAAAAAAA "+productModel .getTitle());
                    }

                 *//*   Collections.sort(productsList, new Comparator<ProductHolder>(){
                        public int compare(ProductHolder o1, ProductHolder o2){
                            if(o1.getNearDis() == o2.getNearDis())
                                return 0;
                            return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                        }
                    });*//*

                    recyclerView.setVisibility(View.VISIBLE);

                    adapter.notifyDataSetChanged();



                    if (value.getDocuments().size()>0){
                        noDataFound.setVisibility(View.GONE);
                        lastVisible = value.getDocuments().get(value.size() - 1);
                    }else {
                        noDataFound.setVisibility(View.VISIBLE);
                    }

                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onSuccess:callAAAAAAA "+e.getLocalizedMessage());
            }
        });

     *//*   tempProductList = new ArrayList<>();
        productsList.clear();
        QueryLocation queryLocation = QueryLocation.fromDegrees(Double.parseDouble(latitude),Double.parseDouble(longitude));
        Distance searchDistance = new Distance(1000, DistanceUnit.KILOMETERS);




        BoundingBoxUtils geoPointUtils = new BoundingBoxUtils(searchDistance.getUnit());
        BoundingBox boundingBox = geoPointUtils.getBoundingBox(queryLocation, searchDistance.getDistance());


        CollectionReference collectionReference = FirebaseFirestore.getInstance().collection("ECommerce");
        GeoFire geoFire = new GeoFire(collectionReference);


        geoFire.query()
                .whereEqualTo("category",category)
                .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())

                .limit(7)
                .build().get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot value) {

                        if (value.getDocuments() != null){
                            productsList.clear();

                            for (DocumentSnapshot document : value.getDocuments()) {
                                ProductHolder productModel = document.toObject(ProductHolder.class);
                                productModel.setDocId(document.getId());
                                productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(productModel.getLatitude()),Double.parseDouble(productModel.getLongitude())));
                                productsList.add(productModel);
                                Log.d(TAG, "onSuccess:call :  "+productModel.getTitle());
                            }

                            Collections.sort(productsList, new Comparator<ProductHolder>(){
                                public int compare(ProductHolder o1, ProductHolder o2){
                                    if(o1.getNearDis() == o2.getNearDis())
                                        return 0;
                                    return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                                }
                            });

                            recyclerView.setVisibility(View.VISIBLE);

                            adapter.notifyDataSetChanged();

                            if (value.getDocuments().size()>0){
                                lastVisible = value.getDocuments().get(value.size() - 1);
                            }else {
                                noDataFound.setVisibility(View.VISIBLE);
                            }

                        }

                    }
                });
*//*
    }*/
    List<TalukaHolder> talukaHolderListFromFirebase;
    private void getTalukaList(int ia) {

        talukaNamesForList = new ArrayList<>();
        talukaHoldersList = new ArrayList<>();

        talukaHolderListFromFirebase = new ArrayList<>();
        talukaHolderListFromFirebase = new ArrayList<>();
        String docID = districtHolderList.get(selectedDistrictPosition-1).getDocID();


        Query query = FirebaseFirestore.getInstance().collection
                        ("SaatBara")
                .document(vibhagHolderList.get(selectedDivistionPosition-1).getDocID())
                .collection("District")
                .document(docID).collection("Talukas").orderBy("dtname");


        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                talukaNamesForList.add("कृपया तालुका निवडा");

                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    TalukaHolder talukaHolder = documentSnapshot.toObject(TalukaHolder.class);
                    talukaHolder.setDocID(documentSnapshot.getId());
                    talukaHolderListFromFirebase.add(talukaHolder);
                    talukaNamesForList.add(talukaHolder.getDtname());
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        talukaAdepter = new ArrayAdapter<>(ProductList.this, R.layout.spinner_layout, talukaNamesForList);
                        talukaAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        talukaSpinner.setAdapter(talukaAdepter);
                        talukaSpinner.setVisibility(View.VISIBLE);

                    }
                });


            }
        });
    }
    List<VillageHolder> villageHoldersFromFirebase;
    private void getVillagesList(int i) throws JSONException {

        villageHoldersFromFirebase = new ArrayList<>();
        villagesHolderList= new ArrayList<>();
        villageNamesForList = new ArrayList<>();

        villageNamesForList.clear();
        villagesHolderList.clear();
        villageHoldersFromFirebase.clear();

        String docID = districtHolderList.get(selectedDistrictPosition-1).getDocID();


        Query query = FirebaseFirestore.getInstance().collection
                        ("SaatBara")
                .document(vibhagHolderList.get(selectedDivistionPosition-1).getDocID())
                .collection("District")
                .document(docID).collection("Talukas")
                .document(talukaHolderListFromFirebase.get(selectedTalukaPosition-1).getDocID())
                .collection("Villages").orderBy("village_name");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                villageNamesForList.add("कृपया गाव निवडा");


                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    VillageHolder villageHolder =  documentSnapshot.toObject(VillageHolder.class);
                    villageHolder.setDocId(documentSnapshot.getId());
                    villageHoldersFromFirebase.add(villageHolder);

                    villageNamesForList.add(villageHolder.getVillage_name());
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        villageAdepter = new ArrayAdapter<>(ProductList.this, R.layout.spinner_layout, villageNamesForList);
                        villageAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        villageSpinner.setAdapter(villageAdepter);
                        villageSpinner.setVisibility(View.VISIBLE);


                    }
                });

            }
        });

    }

    List<DistrictHolder> districtHolderList;

    private void getDistrictList() {


        districtList= new ArrayList<>();
        districtNamesForList = new ArrayList<>();
        districtHolderList = new ArrayList<>();

        districtList.clear();
        districtNamesForList.clear();


        Query query = FirebaseFirestore.getInstance().collection
                        ("SaatBara")
                .document(vibhagHolderList.get(selectedDivistionPosition-1).getDocID())
                .collection("District")
                .orderBy("name");


        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                districtNamesForList.add("कृपया जिल्हा निवडा");
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    DistrictHolder districtHolder = documentSnapshot.toObject(DistrictHolder.class);
                    districtHolder.setDocID(documentSnapshot.getId());


                    DistrictHolderForRegistration districtHolderForRegistration = new DistrictHolderForRegistration();
                    districtHolderForRegistration.setDistcode(districtHolder.getId());
                    districtHolderForRegistration.setDistname(districtHolder.getName());

                    districtList.add(districtHolderForRegistration);

                    districtHolderList.add(districtHolder);

                    districtNamesForList.add(districtHolderForRegistration.getDistname());

                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        districtAdepter = new ArrayAdapter<>(ProductList.this, R.layout.spinner_layout, districtNamesForList);
                        districtAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        districtSpinner.setAdapter(districtAdepter);
                        districtSpinner.setVisibility(View.VISIBLE);

                    }
                });
            }
        });

 /*       String link = "https://digitalsatbara.mahabhumi.gov.in//aaplichawdi/Home/GetDestrict/";
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        StringRequest stringRequest  =new StringRequest(Request.Method.POST, link, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {

                    JSONArray jArray = new JSONArray(response);
                    Log.d("nextCallToServer", "JsonObjectRequest: "+jArray.length());
                    districtNamesForList.add("कृपया जिल्हा निवडा");
                    for (int i = 0;i<jArray.length();i++){
                        JSONObject jsonObject = jArray.getJSONObject(i);
                        DistrictHolderForRegistration districtHolder = new DistrictHolderForRegistration();
                        districtHolder.setDistcode(jsonObject.getString("distcode"));
                        districtHolder.setDistname(jsonObject.getString("distname"));
                        districtList.add(districtHolder);
                        districtNamesForList.add(districtHolder.getDistname());
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            districtAdepter = new ArrayAdapter<>(ProductList.this, R.layout.spinner_layout, districtNamesForList);
                            districtAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            districtSpinner.setAdapter(districtAdepter);


                        }
                    });

                } catch (JSONException e) {
                    e.printStackTrace();

                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                getDistrictList();
            }
        });
        stringRequest.setRetryPolicy(policy);
        RequestQueue queue = Volley.newRequestQueue(ProductList.this);
        queue.add(stringRequest);
*/
    }


    private void getHotSearchCall(RecyclerView recyclerViewForSearch) {

        Log.d(TAG, "AAAAAAAAAASSSSS: "+category);
        hotSearchHolderList.clear();
        Query query = FirebaseFirestore.getInstance().collection("HotSearch").whereEqualTo("category",category).whereEqualTo("whereToShow","inside");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {

                    HotSearchHolder hotSearchHolder = documentSnapshot.toObject(HotSearchHolder.class);
                    hotSearchHolderList.add(hotSearchHolder);

                }
                recyclerViewForSearch.setAdapter(hotSearchListAdepter);
                hotSearchListAdepter.notifyDataSetChanged();

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
            }
        });

    }

    private void getHotSearchForOutside(RecyclerView recyclerViewForSearch) {

        Log.d(TAG, "AAAAAAAAAASSSSS: "+category);
        hotSearchHolderListForOutSide.clear();

        Query query = FirebaseFirestore.getInstance().collection("HotSearch").whereEqualTo("category",category).whereEqualTo("whereToShow","outside");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {

                    HotSearchHolder hotSearchHolder = documentSnapshot.toObject(HotSearchHolder.class);
                    hotSearchHolderListForOutSide.add(hotSearchHolder);

                }
                recyclerViewForSearch.setAdapter(hotSearchListForOutsideAdepter);
                hotSearchListForOutsideAdepter.notifyDataSetChanged();

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
            }
        });

    }

    public static int calculateDistanceInKilometer(double userLat, double userLng, double venueLat, double venueLng) {

        double latDistance = Math.toRadians(userLat - venueLat);
        double lngDistance = Math.toRadians(userLng - venueLng);

        Log.d(TAG, "calculateDistanceInKilometer: userLat :"+userLat+" lngDis:"+userLng);
        Log.d(TAG, "calculateDistanceInKilometer: venueLat "+venueLat+" lngDis:"+venueLng);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(userLat)) * Math.cos(Math.toRadians(venueLat))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));


        Log.d(TAG, "calculateDistanceInKilometer: "+(Math.round(AVERAGE_RADIUS_OF_EARTH_KM * c)));
        return (int) (Math.round(AVERAGE_RADIUS_OF_EARTH_KM * c));
    }

    public static void gettingDataFromSearch(String query) {

        Log.d(TAG, "gettingDataFromSearch:Call :"+query +" lowToHighFlag: "+lowToHighFlag+" highToLowFlag: "+highToLowFlag);

        searchTitle.setText("शोध :"+query);
        searchTitle.setVisibility(View.VISIBLE);
        clearButton.setVisibility(View.VISIBLE);


        previoustotal = 0;

        QueryLocation queryLocation = QueryLocation.fromDegrees(Double.parseDouble(latitude),Double.parseDouble(longitude));
        Distance searchDistance = new Distance(500, DistanceUnit.KILOMETERS);

        BoundingBoxUtils geoPointUtils = new BoundingBoxUtils(searchDistance.getUnit());
        BoundingBox boundingBox = geoPointUtils.getBoundingBox(queryLocation, searchDistance.getDistance());


        CollectionReference collectionReference = FirebaseFirestore.getInstance().collection("ECommerce");
        GeoFire geoFire = new GeoFire(collectionReference);

        GeoFireQuery geoFireQuery;

        if (lowToHighFlag){
            geoFireQuery = geoFire.query()
                    .whereEqualTo("category",category)
                    .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                    .orderBy("nextPrice", Query.Direction.ASCENDING)
                    .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                    .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                    .whereArrayContains("keywords",query.toLowerCase(Locale.ROOT))
                    .limit(30);
        }else if (highToLowFlag){
            geoFireQuery = geoFire.query()
                    .whereEqualTo("category",category)
                    .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                    .orderBy("nextPrice", Query.Direction.DESCENDING)
                    .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                    .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                    .whereArrayContains("keywords",query.toLowerCase(Locale.ROOT))
                    .limit(30);
        }else {

            Log.d(TAG, "gettingDataFromSearch:Call :"+query);
            geoFireQuery = geoFire.query()
                    .whereEqualTo("category",category)
                    .orderBy("geoFireLocation", Query.Direction.DESCENDING)

                    .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                    .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())
                    .whereArrayContains("keywords",query.toLowerCase(Locale.ROOT))
                    .limit(30);
        }


        geoFireQuery.build()
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error!=null){
                            Log.d(TAG,"onEventGettingDataFromSearch Error:"+error.getMessage());
                        }else {

                            if (value.getDocuments() != null){
                                productsList.clear();
                                executedFromSearch = true;
                                searchQuery = query;
                                Log.d(TAG,"onEventGettingDataFromSearch Error:"+searchQuery+" size:"+value.getDocuments().size());
                                for (DocumentSnapshot document : value.getDocuments()) {
                                    ProductHolder productModel = document.toObject(ProductHolder.class);
                                    productModel.setDocId(document.getId());
                                    productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(productModel.getLatitude()),Double.parseDouble(productModel.getLongitude())));
                                    productsList.add(productModel);
                                }

                            /*    Collections.sort(productsList, new Comparator<ProductHolder>(){
                                    public int compare(ProductHolder o1, ProductHolder o2){
                                        if(o1.getNearDis() == o2.getNearDis())
                                            return 0;
                                        return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                                    }
                                });*/


                                recyclerView.setVisibility(View.VISIBLE);

                                adapter.notifyDataSetChanged();

                                if (value.getDocuments().size()>0){
                                    lastVisible = value.getDocuments().get(value.size() - 1);
                                    noDataFound.setVisibility(View.GONE);
                                }else {
                                    noDataFound.setVisibility(View.VISIBLE);
                                }

                            }
                        }


                    }
                });
    }

    private void getProductWithNearByLocation(String category) {

        Log.d(TAG, "getProductWithNearByLocation:latitude "+latitude+" longitude:"+longitude+" flag : "+lowToHighFlag+" highToLow: "+highToLowFlag);

        tempProductList = new ArrayList<>();
        productsList.clear();

        QueryLocation queryLocation = QueryLocation.fromDegrees(Double.parseDouble(latitude)
                ,Double.parseDouble(longitude));

        Distance searchDistance = new Distance(1000, DistanceUnit.KILOMETERS);

        BoundingBoxUtils geoPointUtils = new BoundingBoxUtils(searchDistance.getUnit());
        BoundingBox boundingBox = geoPointUtils.getBoundingBox(queryLocation, searchDistance.getDistance());


        CollectionReference collectionReference = FirebaseFirestore.getInstance().collection("ECommerce");
        GeoFire geoFire = new GeoFire(collectionReference);

       GeoFireQuery query;

       if (lowToHighFlag){

           query = geoFire.query()
                   .whereEqualTo("category",category)
                   .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                   .orderBy("nextPrice", Query.Direction.ASCENDING)
                   .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                   .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())

                   .limit(30);

       }else if (highToLowFlag){
           query = geoFire.query()
                   .whereEqualTo("category",category)
                   .orderBy("geoFireLocation", Query.Direction.DESCENDING)
                   .orderBy("nextPrice", Query.Direction.DESCENDING)
                   .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                   .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())

                   .limit(30);
       }else {

           Log.d(TAG, "getProductWithNearByLocation: ");
           query = geoFire.query()
                   .whereEqualTo("category",category)
                   .orderBy("geoFireLocation", Query.Direction.DESCENDING)

                   .whereGreaterThanOrEqualTo("geoFireLocation", boundingBox.getMinimumMatch())
                   .whereLessThanOrEqualTo("geoFireLocation", boundingBox.getMaximumMatch())

                   .limit(30);
       }

        query.build().get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot value) {

                        if (value.getDocuments() != null){
                            productsList.clear();


                            for (DocumentSnapshot document : value.getDocuments()) {
                                ProductHolder productModel = document.toObject(ProductHolder.class);
                                productModel.setDocId(document.getId());
                                productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(productModel.getLatitude()),Double.parseDouble(productModel.getLongitude())));
                                productsList.add(productModel);
                                Log.d(TAG, "onSuccess:call :  "+productModel.getTitle());
                            }

                            Collections.sort(productsList, (o1, o2) -> {
                                if(o1.getNearDis() == o2.getNearDis())
                                    return 0;
                                return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                            });

                            recyclerView.setVisibility(View.VISIBLE);

                            adapter.notifyDataSetChanged();

                            if (value.getDocuments().size()>0){
                                lastVisible = value.getDocuments().get(value.size() - 1);
                                noDataFound.setVisibility(View.GONE);
                            }else {
                                noDataFound.setVisibility(View.VISIBLE);
                            }

                        }

                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d(TAG, "onFailureAAAAAAAAAAAAAAAA: "+e.getLocalizedMessage());
                    }
                });
     }

    private void getNextData() {
        if (nextQuery == null) {
            // No more data to load
            progressBar.setVisibility(View.GONE);
            isLoading = false;
            return;
        }

        nextQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {
                if (value.getDocuments() != null && !value.isEmpty()) {
                    List<ProductHolder> nextDataTempList = new ArrayList<>();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude), Double.parseDouble(longitude), Double.parseDouble(productModel.getLatitude()), Double.parseDouble(productModel.getLongitude())));
                        nextDataTempList.add(productModel);
                    }

                    Collections.sort(nextDataTempList, new Comparator<ProductHolder>() {
                        public int compare(ProductHolder o1, ProductHolder o2) {
                            if (o1.getNearDis() == o2.getNearDis())
                                return 0;
                            return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                        }
                    });

                    productsList.addAll(nextDataTempList);
                    adapter.notifyDataSetChanged();

                    if (value.getDocuments().size() > 0) {
                        lastVisible = value.getDocuments().get(value.size() - 1);

                        // Update nextQuery for next pagination
                        nextQuery = nextQuery.startAfter(lastVisible).limit(limit);
                    } else {
                        lastVisible = null;
                        nextQuery = null;
                        isLastItemReached = true;
                    }
                } else {
                    lastVisible = null;
                    nextQuery = null;
                    isLastItemReached = true;
                }
                progressBar.setVisibility(View.GONE);
                isLoading = false;
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onFailure: " + e.getLocalizedMessage());
                progressBar.setVisibility(View.GONE);
                isLoading = false;
            }
        });
    }



/*    private void getNextData(Query nextQuery) {


        if (lastVisible == null) {
            // No more data to load
            progressBar.setVisibility(View.GONE);
            isLoading = false;
            return;
        }




        if (nextQuery != null) {
            nextQuery.startAfter(lastVisible).limit(limit).get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot value) {
                            if (value.getDocuments() != null && !value.isEmpty()) {
                                List<ProductHolder> nextDataTempList = new ArrayList<>();
                                for (DocumentSnapshot document : value.getDocuments()) {
                                    ProductHolder productModel = document.toObject(ProductHolder.class);
                                    productModel.setDocId(document.getId());
                                    productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude), Double.parseDouble(longitude), Double.parseDouble(productModel.getLatitude()), Double.parseDouble(productModel.getLongitude())));
                                    nextDataTempList.add(productModel);
                                }

                                Collections.sort(nextDataTempList, new Comparator<ProductHolder>() {
                                    public int compare(ProductHolder o1, ProductHolder o2) {
                                        if (o1.getNearDis() == o2.getNearDis())
                                            return 0;
                                        return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                                    }
                                });

                                productsList.addAll(nextDataTempList);
                                adapter.notifyDataSetChanged();

                                if (value.getDocuments().size() > 0) {
                                    lastVisible = value.getDocuments().get(value.size() - 1);
                                }

                                if (value.size() < limit) {
                                    isLastItemReached = true;
                                }
                            } else {
                                isLastItemReached = true;
                            }
                            progressBar.setVisibility(View.GONE);
                            isLoading = false;
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d(TAG, "onFailure: " + e.getLocalizedMessage());
                            progressBar.setVisibility(View.GONE);
                            isLoading = false;
                        }
                    });
        }
    }*/



/*    private void getNextData(Query nextQuery) {
        if (nextQuery != null) {
            nextQuery.startAfter(lastVisible).limit(limit).get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot value) {
                            if (value.getDocuments() != null && !value.isEmpty()) {
                                List<ProductHolder> nextDataTempList = new ArrayList<>();
                                for (DocumentSnapshot document : value.getDocuments()) {
                                    ProductHolder productModel = document.toObject(ProductHolder.class);
                                    productModel.setDocId(document.getId());
                                    productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude), Double.parseDouble(longitude), Double.parseDouble(productModel.getLatitude()), Double.parseDouble(productModel.getLongitude())));
                                    nextDataTempList.add(productModel);
                                }

                                Collections.sort(nextDataTempList, new Comparator<ProductHolder>() {
                                    public int compare(ProductHolder o1, ProductHolder o2) {
                                        if (o1.getNearDis() == o2.getNearDis())
                                            return 0;
                                        return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                                    }
                                });

                                productsList.addAll(nextDataTempList);
                                adapter.notifyDataSetChanged();

                                if (value.getDocuments().size() > 0) {
                                    lastVisible = value.getDocuments().get(value.size() - 1);
                                }

                                if (value.size() < limit) {
                                    isLastItemReached = true;
                                }
                            } else {
                                isLastItemReached = true;
                            }
                            progressBar.setVisibility(View.GONE);
                            isLoading = false;
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d(TAG, "onFailure: " + e.getLocalizedMessage());
                            progressBar.setVisibility(View.GONE);
                            isLoading = false;
                        }
                    });
        }
    }*/


/*    public void getNextData(Query nextQuery){

        Log.d(TAG, "getNextData: executedFromFilter : "+executedFromFilter+" executedFromSearch:"+executedFromSearch);

        List<ProductHolder> nextDataTempList = new ArrayList<>();
        nextDataTempList.clear();
        if (nextQuery != null){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    Log.d(TAG, "testingCalling out");
                    nextQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot value) {
                            if (value.getDocuments() != null){

                                Log.d(TAG, "testingCalling in");

                                for (DocumentSnapshot document : value.getDocuments()) {
                                    ProductHolder productModel = document.toObject(ProductHolder.class);
                                    productModel.setDocId(document.getId());

                                    productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(productModel.getLatitude()),Double.parseDouble(productModel.getLongitude())));
                                //    productsList.add(productModel);
                                    nextDataTempList.add(productModel);
                                }

                                Collections.sort(nextDataTempList, new Comparator<ProductHolder>(){
                                    public int compare(ProductHolder o1, ProductHolder o2){
                                        if(o1.getNearDis() == o2.getNearDis())
                                            return 0;
                                        return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                                    }
                                });

                                productsList.addAll(nextDataTempList);


                                if (value.getDocuments().size() != 0){

                                    lastVisible = value.getDocuments().get(value.getDocuments().size() - 1);
                                    if (value.getDocuments().size() < limit) {
                                        isLastItemReached = true;
                                    }
                                }else {
                                    Log.d("lastvisible", "onComplete: post samplya "+value.getDocuments().size());
                                }

                                adapter.notifyDataSetChanged();
                                progressBar.setVisibility(View.GONE);
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d(TAG, "testingCalling: "+e.getLocalizedMessage());
                        }
                    });


                }
            },1000);
        }

    }*/


    /*private void getNextData(Query nextQuery) {
        if (nextQuery != null) {
            nextQuery.startAfter(lastVisible).limit(limit).get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot value) {
                            if (value.getDocuments() != null && !value.isEmpty()) {
                                List<ProductHolder> nextDataTempList = new ArrayList<>();
                                for (DocumentSnapshot document : value.getDocuments()) {
                                    ProductHolder productModel = document.toObject(ProductHolder.class);
                                    productModel.setDocId(document.getId());
                                    productModel.setNearDis(calculateDistanceInKilometer(Double.parseDouble(latitude), Double.parseDouble(longitude), Double.parseDouble(productModel.getLatitude()), Double.parseDouble(productModel.getLongitude())));
                                    nextDataTempList.add(productModel);
                                }

                                Collections.sort(nextDataTempList, new Comparator<ProductHolder>() {
                                    public int compare(ProductHolder o1, ProductHolder o2) {
                                        if (o1.getNearDis() == o2.getNearDis())
                                            return 0;
                                        return o1.getNearDis() < o2.getNearDis() ? -1 : 1;
                                    }
                                });

                                productsList.addAll(nextDataTempList);
                                adapter.notifyDataSetChanged();

                                if (value.getDocuments().size() > 0) {
                                    lastVisible = value.getDocuments().get(value.size() - 1);
                                }

                                if (value.size() < limit) {
                                    isLastItemReached = true;
                                }
                            } else {
                                isLastItemReached = true;
                            }
                            progressBar.setVisibility(View.GONE);
                            isLoading = false;
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.d(TAG, "onFailure: " + e.getLocalizedMessage());
                            progressBar.setVisibility(View.GONE);
                            isLoading = false;
                        }
                    });
        }
    }*/


    private void getSearchHistory(RecyclerView recyclerView) {

        Thread  thread  = new Thread(new Runnable() {
            @Override
            public void run() {
                List<SearchQueryRoomHolder> RoomHolders = UserPostsRoomDatabase.getInstance(ProductList.this)
                        .postsDao()
                        .getAllSearchHistory();
                Collections.reverse(RoomHolders);

                searchQueryRoomHolders.clear();

                searchQueryRoomHolders.addAll(RoomHolders);

                runOnUiThread(new Runnable() {

                    @Override
                    public void run() {
                        recyclerView.setAdapter(searchListAdepter);

                        if (searchQueryRoomHolders.size()==0){
                          //  noSearchHistory.setVisibility(View.VISIBLE);
                        }else {
                          //  noSearchHistory.setVisibility(View.GONE);
                        }
                    }
                });

                searchListAdepter.notifyDataSetChanged();
            }
        });
        thread.start();
    }

    public void getSpeechInput() {


        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN");
        if (intent.resolveActivity(ProductList.this.getPackageManager()) != null) {
            someActivityResultLauncher.launch(intent);
        } else {
            Toast.makeText(ProductList.this, "Your Device Don't Support Speech Input", Toast.LENGTH_SHORT).show();
        }
    }

    private void performActionForSearch(String query) {

        SearchQueryRoomHolder searchHolder = new SearchQueryRoomHolder();
        searchHolder.setQuery(query);

        InsertTask insertTask = new InsertTask();
        insertTask.execute(searchHolder);
        alertDialog.dismiss();

        gettingDataFromSearch(query);

    }


    public class InsertTask extends AsyncTask<SearchQueryRoomHolder,Void,Void> {
        @Override
        protected Void doInBackground(SearchQueryRoomHolder... search) {
            UserPostsRoomDatabase.getInstance(ProductList.this)
                    .postsDao()
                    .insertSearch(search[0]);

            return null;
        }
    }

    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(ProductList.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            if(searchTitle.getVisibility() == View.VISIBLE){

                executedFromSearch = false;
                executedFromFilter = false;
                previoustotal = 0;
                getProductWithNearByLocation(category);
                searchTitle.setVisibility(View.GONE);
                clearButton.setVisibility(View.GONE);
                noDataFound.setVisibility(View.GONE);
            }else {
                super.onBackPressed();
            }
        }

    }

}