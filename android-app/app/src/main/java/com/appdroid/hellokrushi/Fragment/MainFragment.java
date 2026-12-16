package com.appdroid.hellokrushi.Fragment;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;
import static android.content.Context.CONNECTIVITY_SERVICE;
import static android.content.Context.MODE_PRIVATE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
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
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Handler;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Activities.BajarBhavActivity;
import com.appdroid.hellokrushi.Activities.FarmDetails;
import com.appdroid.hellokrushi.Activities.LandMesurement;
import com.appdroid.hellokrushi.Activities.NewsCatActivity;
import com.appdroid.hellokrushi.Adapter.PackageAdapter;
import com.appdroid.hellokrushi.Adapter.SliderAdepter;
import com.appdroid.hellokrushi.DroneBooking.DroneBooking;
import com.appdroid.hellokrushi.Holder.PackageHolder;
import com.appdroid.hellokrushi.Holder.SliderHolder;
import com.appdroid.hellokrushi.LandReportAll.LandReport;
import com.appdroid.hellokrushi.Activities.Mahabhumilekh;
import com.appdroid.hellokrushi.Activities.PashupalanActivity;
import com.appdroid.hellokrushi.Activities.Pikvyavasthapan;
import com.appdroid.hellokrushi.Activities.WeatherForecast;
import com.appdroid.hellokrushi.Activities.YojnaActivity;
import com.appdroid.hellokrushi.Adapter.HorizontalNewsAdapter;
import com.appdroid.hellokrushi.Adapter.LocationAdepter;
import com.appdroid.hellokrushi.Holder.LocationHolder;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.Holder.WeatherHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.AppUtils;
import com.appdroid.hellokrushi.ViewPlans;
import com.appdroid.hellokrushi.mahabhumi.MahabhumiActivity;
import com.appdroid.hellokrushi.mahabhumi.SaatBaara2;
import com.appdroid.hellokrushi.mahabhumi.TestWebView;
import com.appdroid.hellokrushi.satelliteFunctions.AddFarmToSat;
import com.appdroid.hellokrushi.satelliteFunctions.FarmsListFromSat;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
import com.appdroid.hellokrushi.satelliteFunctions.ViewFarmDetails;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;
import com.kwabenaberko.openweathermaplib.constant.Languages;
import com.kwabenaberko.openweathermaplib.constant.Units;
import com.kwabenaberko.openweathermaplib.implementation.OpenWeatherMapHelper;
import com.kwabenaberko.openweathermaplib.implementation.callback.CurrentWeatherCallback;
import com.kwabenaberko.openweathermaplib.implementation.callback.ThreeHourForecastCallback;
import com.kwabenaberko.openweathermaplib.model.currentweather.CurrentWeather;
import com.kwabenaberko.openweathermaplib.model.threehourforecast.ThreeHourForecast;
import com.makeramen.roundedimageview.RoundedImageView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class MainFragment extends Fragment implements LocationListener {

    ViewPager2 viewPager2;
    Handler sliderHandler = new Handler();
    ArrayList<SliderHolder> sliderList;
    SliderAdepter sliderAdepter;
    private static final String TAG = "LocationSathi";
    RecyclerView recyclerView;

    NestedScrollView nestedScrollView;
    String link,flag;
    public static Boolean isScrolling = true;
    public static  int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    List<NewsHolder> newsList;
    public  static HorizontalNewsAdapter adepter;
    LinearLayoutManager manager;

    //private static WebView wetherWiget;

    /*ViewPager2 viewPager2;
    List<SliderHolder> sliderList;
    DashboardSliderAdapter sliderAdepter;
    Handler handler;*/

    Button retryBTN;
    Dialog internetConnectionDialog;
    RelativeLayout progress_layout, drone, satFarm;

    TextView currentLocation, forecast, temperature, minTemp, maxtemp, wind, humidity, weatherTitle, city;
  public static   List<WeatherHolder> dayWeatherList1, dayWeatherList2, dayWeatherList3, dayWeatherList4;
    ImageView weatherIcon;
    LinearLayout weatherForecast;

    FusedLocationProviderClient fusedLocationProviderClient;
    private LocationManager locationManager;
    private boolean isGPSEnabled, isNetworkEnabled;
    private Location location;
    OpenWeatherMapHelper helper;
    TextView refresh;
    CardView cv;
    RelativeLayout batmya, yojna, bajarbhav, havaman, vyavasthapan, pashupalan, landMeasurement, vyapar, bhulekh;

    Date todayDate;
    ProgressDialog progressDialog;
    int REQUEST_LOCATION = 88;
    private String imageDrawable, imageDrawable1;
    Intent i;

    EditText edCity;
    //RecyclerView  recyclerView;
    List<LocationHolder> locationHolderList;
    public static Dialog dialog;
    LocationAdepter locationAdepter;

    int weatherFlag = 0;

    LocationRequest mLocationRequest;
    LocationCallback mLocationCallback;

    LatLng nowLocation;

    RelativeLayout registerSheti, aaplaDukanCard;

    private int checkCode = 0x1;
    public  CardView shetiRegiCard;

    Context context;

    private AdView mAdView;



    RoundedImageView shetkariDukanImage;
    public MainFragment(MainActivity mainActivity) {
        this.context = mainActivity;
    }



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

  public static   List<List<WeatherHolder>> dayWeatherLists;
    private void initAdmob() {
        MobileAds.initialize(context, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {


                AdRequest adRequest = new AdRequest.Builder().build();
                mAdView.loadAd(adRequest);

            }
        });
    }

    SharedPreferences sharedPreferences;
    CardView plansImage;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {



        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_main, container, false);
        plansImage = view.findViewById(R.id.plansImage);


        dayWeatherLists = new ArrayList<>();

        isScrolling = true;
        previoustotal = 0;
        shetkariDukanImage = view.findViewById(R.id.shetkariDukanImage);
        mAdView = view.findViewById(R.id.adView);

        progress_layout = view.findViewById(R.id.progress_layout);
        internetConnectionDialog = new Dialog(getContext());
        internetConnectionDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        internetConnectionDialog.setCancelable(false);
        internetConnectionDialog.setContentView(R.layout.no_internet_dialog);
        shetiRegiCard = view.findViewById(R.id.shetiRegiCard);
        retryBTN = internetConnectionDialog.findViewById(R.id.retryBTN);
        refresh = view.findViewById(R.id.refresh);
        cv = view.findViewById(R.id.cv);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(getContext());
        helper = new OpenWeatherMapHelper(getString(R.string.OPEN_WEATHER_MAP_API_KEY));
        helper.setUnits(Units.METRIC);
        helper.setLanguage(Languages.ENGLISH);

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setTitle("Loading...");
        progressDialog.setCancelable(false);
        //progressDialog.show();

        dayWeatherList1 = new ArrayList<>();
        dayWeatherList2 = new ArrayList<>();
        dayWeatherList3 = new ArrayList<>();
        dayWeatherList4 = new ArrayList<>();

        forecast = view.findViewById(R.id.forecast);
        registerSheti = view.findViewById(R.id.registerSheti);
        temperature = view.findViewById(R.id.temprature);
        minTemp = view.findViewById(R.id.minTemperature);
        maxtemp = view.findViewById(R.id.maxTemperature);
        wind = view.findViewById(R.id.wind);
        humidity = view.findViewById(R.id.humidity);
        city = view.findViewById(R.id.city);
        weatherIcon = view.findViewById(R.id.weatherIcon);

        satFarm = view.findViewById(R.id.satFarm);
        drone = view.findViewById(R.id.drone);
        batmya = view.findViewById(R.id.batmya);
        yojna = view.findViewById(R.id.yojna);
        bajarbhav = view.findViewById(R.id.bajarbhav);
        havaman = view.findViewById(R.id.havaman);
        vyavasthapan = view.findViewById(R.id.vyavasthapan);
        pashupalan = view.findViewById(R.id.pashupalan);
        landMeasurement = view.findViewById(R.id.landMeasurement);
        bhulekh = view.findViewById(R.id.bhulekh);
        aaplaDukanCard = view.findViewById(R.id.aaplaDukanCard);

        progress_layout.setVisibility(View.GONE);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();

        manager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(manager);

        sliderList = new ArrayList<>();
        viewPager2 = view.findViewById(R.id.viewPager2);

        getSliderData();

        ViewCompat.setNestedScrollingEnabled(recyclerView, false);

        newsList = new ArrayList<>();

        adepter = new HorizontalNewsAdapter(newsList,getContext());
        recyclerView.setAdapter(adepter);

        nestedScrollView = view.findViewById(R.id.nested);

        /*plansImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(context, ViewPlans.class));
            }
        });*/

        SharedPreferences locationSharedPreferences  = getContext().getSharedPreferences("Location", MODE_PRIVATE);
        String longitude = locationSharedPreferences.getString("longitude", "");
        String latitude = locationSharedPreferences.getString("latitude", "");

        if (!longitude.equals("") && !latitude.equals("")){
            LatLng latLng = new LatLng(Double. parseDouble(latitude), Double.parseDouble(longitude));
            refresh.setVisibility(View.GONE);
            cv.setVisibility(View.VISIBLE);
            getWeather(latLng.latitude,latLng.longitude);
            getUpcomingWeather(latLng.latitude,latLng.longitude);
            weatherFlag = 1;
        }

        aaplaDukanCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                assert getFragmentManager() != null;
                if (getFragmentManager() != null) {
                    getFragmentManager().beginTransaction().replace(R.id.container, new ECommerceFragment()).commit();
                }
                //MainActivity.bottomBar.selectTabAt(2,true);
            }
        });

        drone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), DroneBooking.class));
            }
        });

        nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                View view = (View) nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                int diff = (view.getBottom() - (nestedScrollView.getHeight() + nestedScrollView.getScrollY()));
                if (diff == 0) {
                    //code to fetch more data for endless scrolling
                    currentItems = manager.getChildCount();
                    totalItems = manager.getItemCount();
                    scrollOutItems = manager.findFirstVisibleItemPosition();

                    Log.d("appdroid ", "current itek "+currentItems+" total Item "+totalItems+" scrollout "+scrollOutItems);
                    if (isScrolling) {
                        if (totalItems > previoustotal) {
                            previoustotal = totalItems;
                            page++;
                            isScrolling = false;
                        }
                    }

                    if (!isScrolling && (currentItems+scrollOutItems) == totalItems){

                        Log.d("currentItem", "onScrolled: "+currentItems);

                        Log.d("scrollOutItems", "onScrolled: "+scrollOutItems);
                        Log.d("totalItems", "onScrolled: "+totalItems);

                        isScrolling = true;
                        progress_layout.setVisibility(View.VISIBLE);

                        try {
                            fetchData(totalItems);
                        }catch (Exception e){
                            Log.d(TAG, "onScrollChanged: "+e.getLocalizedMessage());
                        }


                    }
                }
            }


        });

        weatherForecast = view.findViewById(R.id.weatherForecast);

        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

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

        retryBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isNetworkAvailable()){
                    //getSliders();
                    extractPost(getString(R.string.fistTenPostForAllCategories));
                    internetConnectionDialog.dismiss();
                }
            }
        });

        batmya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                i = new Intent(getContext(), NewsCatActivity.class);
               // i = new Intent(getContext(), LandReport .class);
                startActivity(i);

            }
        });

        yojna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                i = new Intent(getContext(), YojnaActivity.class);
                startActivity(i);
            }
        });


        cv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), WeatherForecast.class);
                i.putExtra("dayWeatherData1", (Serializable) dayWeatherList1);
                i.putExtra("dayWeatherData2", (Serializable) dayWeatherList2);
                i.putExtra("dayWeatherData3", (Serializable) dayWeatherList3);
                i.putExtra("dayWeatherData4", (Serializable) dayWeatherList4);
                i.putExtra("dayWeatherLists", (Serializable) dayWeatherLists);
                startActivity(i);
            }
        });

        satFarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //startActivity(new Intent(getContext(), FarmsListFromSat.class));
                // startActivity(new Intent(getContext(), AddFarmToSat.class));

                // startActivity(new Intent(getContext(), NewSatelliteService.class));

                String satToFarmFirstUserFlag = sharedPreferences.getString("satToFarmFirstUser","true");

              //  startActivity(new Intent(getContext(), NewSatelliteService.class));

                if (satToFarmFirstUserFlag.equals("true")){
                    startActivity(new Intent(getContext(), NewSatelliteService.class));
                }else {

                    if (farm != null){
                        Intent intent = new Intent(v.getContext(), ViewFarmDetails.class);
                        intent.putExtra("FARM_DETAILS", farm);
                        intent.putExtra("farmFirebaseDocID",farm.getDocID());
                        intent.putExtra("DEMO",farm.getDemo());
                        startActivity(intent);
                    }else {
                        Toast.makeText(getContext(),getContext().getResources().getString(R.string.please_waitab),Toast.LENGTH_SHORT).show();
                    }


                }

            }
        });


        landMeasurement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtils.deleteCache(getContext());
                i = new Intent(getContext(), LandMesurement.class);
                startActivity(i);
                //startActivity(new Intent(getContext(), FarmsListFromSat.class));
               // startActivity(new Intent(getContext(), AddFarmToSat.class));

            }
        });

        bajarbhav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
       /*         CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(getContext(), R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(getContext(), Uri.parse("https://msamb.com/ApmcDetail/APMCPriceInformation"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://msamb.com/ApmcDetail/APMCPriceInformation")));
                }*/
                i = new Intent(getContext(), BajarBhavActivity.class);
                startActivity(i);


            }
        });

        bhulekh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                i = new Intent(getContext(), Mahabhumilekh.class);
                startActivity(i);

                /*Intent intent = new Intent(context, SaveBhuNaksha.class);
                intent.putExtra("giscode","RVM0705270700050070160000");
                intent.putExtra("plotNo","12");
                context.startActivity(intent);*/
            }
        });

        havaman.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (weatherFlag == 1) {
                    Intent i = new Intent(getContext(), WeatherForecast.class);
                    i.putExtra("dayWeatherData1", (Serializable) dayWeatherList1);
                    i.putExtra("dayWeatherData2", (Serializable) dayWeatherList2);
                    i.putExtra("dayWeatherData3", (Serializable) dayWeatherList3);
                    i.putExtra("dayWeatherData4", (Serializable) dayWeatherList4);
                    i.putExtra("dayWeatherLists", (Serializable) dayWeatherLists);
                    startActivity(i);
                }else{
                    Toast.makeText(getContext(), R.string.to_know_the_current_weather_please_turn_on_location_service_and_then_click_on_refresh_weather_button, Toast.LENGTH_LONG).show();
                }
            }
        });

        vyavasthapan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                i = new Intent(getContext(), Pikvyavasthapan.class);
                startActivity(i);
            }
        });

        pashupalan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                i = new Intent(getContext(), PashupalanActivity.class);
                startActivity(i);
            }
        });

        registerSheti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                  Intent  i = new Intent(getContext(), FarmDetails.class);
                  i.setAction("fromFragment");
                  startActivity(i);
            }
        });

        weatherForecast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (weatherFlag == 1) {
                    Intent i = new Intent(getContext(), WeatherForecast.class);
                    i.putExtra("dayWeatherData1", (Serializable) dayWeatherList1);
                    i.putExtra("dayWeatherData2", (Serializable) dayWeatherList2);
                    i.putExtra("dayWeatherData3", (Serializable) dayWeatherList3);
                    i.putExtra("dayWeatherData4", (Serializable) dayWeatherList4);
                    i.putExtra("dayWeatherLists", (Serializable) dayWeatherLists);
                    startActivity(i);
                }else{
                    Toast.makeText(getContext(), R.string.to_know_the_current_weather_please_turn_on_location_service_and_then_click_on_refresh_weather_button, Toast.LENGTH_LONG).show();
                }
            }
        });

        if (!isNetworkAvailable()){
            internetConnectionDialog.show();
        }else {
            internetConnectionDialog.dismiss();
            extractPost(getString(R.string.sliderCat));
            //getSliders();
        }


        isShetiRegisterAllready();

        getSatFarms();
        initAdmob();
        return view;
    }

    private void getSliderData() {

        Query query = FirebaseFirestore.getInstance().collection("Slider").orderBy("date", Query.Direction.ASCENDING);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    SliderHolder sliderHolder = documentSnapshot.toObject(SliderHolder.class);
                    sliderList.add(sliderHolder);
                }
                sliderRelentedStuff();
            }
        });
    }


    private HashMap<String, Object> createMap(String english, String marathi, int sr) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("english", english);
        map.put("marathi", marathi);
        map.put("sr", sr);
        return map;
    }



    private void sliderRelentedStuff() {
        sliderAdepter = new SliderAdepter(getContext(),sliderList,viewPager2);
        viewPager2.setAdapter(sliderAdepter);

        viewPager2.setOffscreenPageLimit(3);
        viewPager2.setClipChildren(false);
        viewPager2.setClipToPadding(false);

        viewPager2.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

        /*CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(40));
        compositePageTransformer.addTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(@NonNull View page, float position) {
                float r = 1-Math.abs(position);
                page.setScaleY(0.85f + r * 0.14f);
            }
        });*/

        //viewPager2.setPageTransformer(compositePageTransformer);
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable,4000);
            }

        });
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

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            viewPager2.setCurrentItem(viewPager2.getCurrentItem()+1);
        }
    };

    private void isShetiRegisterAllready() {
        Query firQuery = FirebaseFirestore.getInstance().collection("Sheti")
                .whereEqualTo("userId",FirebaseAuth.getInstance().getCurrentUser().getUid());

        /*firQuery.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (value != null) {
                    if (value.getDocuments().size()>0){
                        shetiRegiCard.setVisibility(View.GONE);
                    }else {
                        shetiRegiCard.setVisibility(View.VISIBLE);
                    }

                }
            }
        });*/

        firQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot value) {
                if (value != null) {
                     if (value.getDocuments().size()>0){
                        shetiRegiCard.setVisibility(View.GONE);
                    }else {
                        shetiRegiCard.setVisibility(View.VISIBLE);
                    }

                }

            //    getShetkariImage();
            }
        });
    }




    private void getShetkariImage() {
        DocumentReference documentReference = FirebaseFirestore.getInstance().collection("Images").document("ecomflag");
        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {

                if (documentSnapshot.getString("img")!= null){
                    String img = documentSnapshot.getString("img");
                    Glide.with(context).load(img).into(shetkariDukanImage);
                }

            }
        });
    }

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

        SettingsClient client = LocationServices.getSettingsClient(context);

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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==checkCode){
            if(resultCode==RESULT_OK){

                checkLocationAndTurnOn();
            }else if(resultCode==RESULT_CANCELED){
                Toast.makeText(context, "refused to open gps",
                        Toast.LENGTH_SHORT).show();
            }
        }


    }

    private void getCurentLocation() {

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

        LocationServices.getFusedLocationProviderClient(context).requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        LocationServices.getFusedLocationProviderClient(context).getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @SuppressLint("MissingPermission")
            @Override
            public void onSuccess(Location location) {
                if (location != null) {

                    LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                    refresh.setVisibility(View.GONE);
                    cv.setVisibility(View.VISIBLE);
                    getWeather(location.getLatitude(), location.getLongitude());
                    getUpcomingWeather(location.getLatitude(), location.getLongitude());
                    weatherFlag = 1;
                    Log.d(TAG, "onSuccess: Longitude : "+latLng.longitude+" Latitude : "+latLng.latitude);


                    try {
                        getAddress(context,latLng.latitude,latLng.longitude);
                    }catch (Exception e){

                    }


                }else {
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



                String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                String city = addresses.get(0).getLocality();
                String state = addresses.get(0).getAdminArea();
                String country = addresses.get(0).getCountryName();
                String postalCode = addresses.get(0).getPostalCode();
                String knownName = addresses.get(0).getFeatureName(); // Only if available else return NULL

                Log.d(TAG, "getAddress:  address" + address);
                Log.d(TAG, "getAddress:  city" + city);
                Log.d(TAG, "getAddress:  state" + state);
                Log.d(TAG, "getAddress:  postalCode" + postalCode);
                Log.d(TAG, "getAddress:  knownName" + knownName);


                SharedPreferences.Editor editor  = context.getSharedPreferences("Location", MODE_PRIVATE).edit();
                editor.putString("longitude", String.valueOf(LONGITUDE));
                editor.putString("latitude", String.valueOf(LATITUDE));
                editor.putString("pinCode", postalCode.toString());
                editor.putString("pinCodeForSearch", postalCode);
                editor.apply();


            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return;
    }



    public void extractPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(getContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response);
                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }
                for (int i=0; i < response.length(); i++){
                    try {
                        NewsHolder p = new NewsHolder();
                        {
                            JSONObject jsonObjectdata = response.getJSONObject(i);
                            //Log.d("date", "onResponse: " + jsonObjectdata.getString("date"));

                            p.setDate(jsonObjectdata.getString("date"));

                            p.setId(jsonObjectdata.getLong("id"));

                            JSONObject titleObject = jsonObjectdata.getJSONObject("title");
                            p.setTitle(titleObject.getString("rendered"));

                            JSONObject shareLinkObj = jsonObjectdata.getJSONObject("guid");
                            p.setLink(shareLinkObj.getString("rendered"));

                            JSONObject contentObject = jsonObjectdata.getJSONObject("content");
                            p.setContent(contentObject.getString("rendered"));

                            JSONObject excerptObject = jsonObjectdata.getJSONObject("excerpt");
                            p.setExcerpt(excerptObject.getString("rendered"));

                            //       p.setVideo(jsonObjectdata.getString("video"));

                           p.setFeature_image(jsonObjectdata.getString("jetpack_featured_media_url"));

                            Log.d("SSSSSSSSAAAAA", "onResponse: "+p.getId());
                            adepter.notifyDataSetChanged();
                        }

                        newsList.add(p);
                        progress_layout.setVisibility(View.GONE);
                        //coronaDetail.setVisibility(View.VISIBLE);
                    }catch (JSONException e){
                        e.printStackTrace();
                        Log.d(TAG, "onErrorResponse: "+e.getLocalizedMessage());
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                //  Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        queue.add(request);
    }

    private void fetchData(int totalItems) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    extractPost(getString(R.string.sliderCat)+"?offset="+totalItems);
                }catch (Exception e) {
                    Log.d(TAG, "run: "+e.getLocalizedMessage());
                }

            }
        },1000);
    }


    private void getUpcomingWeather(double latitude, double longitude) {



        helper.getThreeHourForecastByGeoCoordinates(latitude,longitude, new ThreeHourForecastCallback() {
            @Override
            public void onSuccess(ThreeHourForecast threeHourForecast) {

                WeatherHolder weatherHolder;
                boolean flag = false;




                List<WeatherHolder> currentList = new ArrayList<>();

                for (int i =0; i<threeHourForecast.getList().size(); i++){

                    try {
                        Date day=new Date(threeHourForecast.getList().get(i).getDt()*1000);

                        SimpleDateFormat formatter1=new SimpleDateFormat("dd");
                        int d1 = Integer.parseInt(formatter1.format(day));

                        Date day2=new Date(threeHourForecast.getList().get(i-1).getDt()*1000);

                        SimpleDateFormat formatter2=new SimpleDateFormat("dd");
                        int d2 = Integer.parseInt(formatter2.format(day2));



                        if (i == 0 || d1 != d2) {
                            currentList = new ArrayList<>();
                            dayWeatherLists.add(currentList);
                        }

                        weatherHolder = new WeatherHolder(threeHourForecast.getCity().getName(), threeHourForecast.getCity().getCountry(), getDate(threeHourForecast.getList().get(i).getDt()),
                                getTime(threeHourForecast.getList().get(i).getDt()), threeHourForecast.getList().get(i).getWeather().get(0).getDescription(), String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMax()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMin()), String.valueOf(threeHourForecast.getList().get(i).getMain().getTemp()), String.valueOf(threeHourForecast.getList().get(i).getWind().getSpeed()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getHumidity()));

                        currentList.add(weatherHolder);
                    }catch (Exception e){

                    }



                }

                Log.d(TAG, "getUpcomingWeather: "+dayWeatherLists.size());



            }

            @Override
            public void onFailure(Throwable throwable) {
                Log.d("TAG", "getUpcomingWeather Error"+throwable.getMessage());
            }
        });


        /*helper.getThreeHourForecastByGeoCoordinates(latitude,longitude, new ThreeHourForecastCallback() {
            @Override
            public void onSuccess(ThreeHourForecast threeHourForecast) {

                WeatherHolder weatherHolder, dayWeatherHolder1, dayWeatherHolder2, dayWeatherHolder3, dayWeatherHolder4;
                boolean flag = false;

                Date  todayDate = new Date();

               // Log.d(TAG, "getUpcomingWeather: "+threeHourForecast.getList().size());

                for (int i =0; i<threeHourForecast.getList().size(); i++){

                  //  Log.d(TAG, "getUpcomingWeather: "+threeHourForecast.getList().get(i).getDtTxt());


                    Date d=new Date(threeHourForecast.getList().get(i).getDt()*1000);

                    SimpleDateFormat formatter=new SimpleDateFormat("dd");
                    int date = Integer.parseInt(formatter.format(d));

                    Log.d(TAG, "getUpcomingWeather: "+date  +" Current Date : "+Integer.parseInt(String.valueOf(todayDate.getDate()+1)));


                    if (date == Integer.parseInt(String.valueOf(todayDate.getDate()+1)) ){


                        dayWeatherHolder1 = new WeatherHolder(threeHourForecast.getCity().getName(), threeHourForecast.getCity().getCountry(), getDate(threeHourForecast.getList().get(i).getDt()),
                                getTime(threeHourForecast.getList().get(i).getDt()), threeHourForecast.getList().get(i).getWeather().get(0).getDescription(), String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMax()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMin()), String.valueOf(threeHourForecast.getList().get(i).getMain().getTemp()), String.valueOf(threeHourForecast.getList().get(i).getWind().getSpeed()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getHumidity()));

                        dayWeatherList1.add(dayWeatherHolder1);


                    }
                    if (date == Integer.parseInt(String.valueOf(todayDate.getDate()+2))){


                        dayWeatherHolder2 = new WeatherHolder(threeHourForecast.getCity().getName(), threeHourForecast.getCity().getCountry(), getDate(threeHourForecast.getList().get(i).getDt()),
                                getTime(threeHourForecast.getList().get(i).getDt()), threeHourForecast.getList().get(i).getWeather().get(0).getDescription(), String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMax()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMin()), String.valueOf(threeHourForecast.getList().get(i).getMain().getTemp()), String.valueOf(threeHourForecast.getList().get(i).getWind().getSpeed()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getHumidity()));

                        dayWeatherList2.add(dayWeatherHolder2);


                    }
                    if (date == Integer.parseInt(String.valueOf(todayDate.getDate()+3))){


                        dayWeatherHolder3 = new WeatherHolder(threeHourForecast.getCity().getName(), threeHourForecast.getCity().getCountry(), getDate(threeHourForecast.getList().get(i).getDt()),
                                getTime(threeHourForecast.getList().get(i).getDt()), threeHourForecast.getList().get(i).getWeather().get(0).getDescription(), String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMax()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMin()), String.valueOf(threeHourForecast.getList().get(i).getMain().getTemp()), String.valueOf(threeHourForecast.getList().get(i).getWind().getSpeed()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getHumidity()));

                        dayWeatherList3.add(dayWeatherHolder3);


                    }
                    if (date == Integer.parseInt(String.valueOf(todayDate.getDate()+4))){


                        dayWeatherHolder4 = new WeatherHolder(threeHourForecast.getCity().getName(), threeHourForecast.getCity().getCountry(), getDate(threeHourForecast.getList().get(i).getDt()),
                                getTime(threeHourForecast.getList().get(i).getDt()), threeHourForecast.getList().get(i).getWeather().get(0).getDescription(), String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMax()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getTempMin()), String.valueOf(threeHourForecast.getList().get(i).getMain().getTemp()), String.valueOf(threeHourForecast.getList().get(i).getWind().getSpeed()),
                                String.valueOf(threeHourForecast.getList().get(i).getMain().getHumidity()));

                        dayWeatherList4.add(dayWeatherHolder4);


                    }


                }


            }

            @Override
            public void onFailure(Throwable throwable) {
                Log.d("TAG", "getUpcomingWeather Error"+throwable.getMessage());
            }
        });*/
    }

    private String getDate(Long dt){
        Date d=new Date(dt*1000);
        SimpleDateFormat formatter=new SimpleDateFormat("dd-MM-yyyy");
        return formatter.format(d);
    }

    private String getTime(Long dt){
        Date d=new Date(dt*1000);
        SimpleDateFormat formatter=new SimpleDateFormat("hh:mm");
        return formatter.format(d);
    }
    private void getWeather(Double latit, Double longit) {
        helper.getCurrentWeatherByGeoCoordinates(latit, longit, new CurrentWeatherCallback() {
            @Override
            public void onSuccess(CurrentWeather currentWeather) {
                // Check if the fragment is still attached before updating UI
                if (!isAdded()) {
                    return;
                }

                Log.d("TAG", "Location: " + currentWeather.getCoord().getLat() + ", " + currentWeather.getCoord().getLon());

                int temp = (int) currentWeather.getMain().getTemp();
                String weather = currentWeather.getWeather().get(0).getDescription();
                String min = String.valueOf(currentWeather.getMain().getTempMin());
                String max = String.valueOf(currentWeather.getMain().getTempMax());
                String humid = String.valueOf(currentWeather.getMain().getHumidity());
                String wara = String.valueOf(currentWeather.getWind().getSpeed());
                String cityName = String.valueOf(currentWeather.getName());

                temperature.setText(Html.fromHtml("<b>" + temp + "°C</b> | " +
                        getString(R.string.min) + min.substring(0, 2) + " °C | " +
                        getString(R.string.max) + max.substring(0, 2) + " °C | " +
                        getString(R.string.humidity_per) + humid.substring(0, 2) + " % | " +
                        getString(R.string.weather_city) + cityName));

                minTemp.setText(getString(R.string.min) + min.substring(0, 2) + " °C");
                maxtemp.setText(getString(R.string.max) + max.substring(0, 2) + " °C");
                wind.setText(getString(R.string.wind_speed) + wara + " कि.मी./तास");
                humidity.setText(getString(R.string.humidity_per) + humid.substring(0, 2) + " %");
                city.setText(getString(R.string.weather_city) + cityName);


                temperature.setSelected(true);

                if (weather.contains("cloud")) {
                    Glide.with(weatherIcon.getContext()).load(R.drawable.weather).into(weatherIcon);
                    forecast.setText(R.string.cloudy);
                } else if (weather.contains("clear") || weather.contains("sunny")) {
                    Glide.with(weatherIcon.getContext()).load(R.drawable.sunny).into(weatherIcon);
                    forecast.setText(R.string.mostly_sunny);
                } else if (weather.contains("heavy")) {
                    Glide.with(weatherIcon.getContext()).load(R.drawable.thunderstorm).into(weatherIcon);
                    forecast.setText(R.string.heavy_rain);
                } else if (weather.contains("rain")) {
                    Glide.with(weatherIcon.getContext()).load(R.drawable.drizzeling).into(weatherIcon);
                    forecast.setText(R.string.light_sprinkles);
                }
            }

            @Override
            public void onFailure(Throwable throwable) {
                Log.d("TAG", "Weather API Error: " + throwable.getMessage());
            }
        });
    }

    /*private void getWeather(Double latit, Double longit) {

        helper.getCurrentWeatherByGeoCoordinates(latit, longit, new CurrentWeatherCallback() {
            @Override
            public void onSuccess(CurrentWeather currentWeather) {
                Log.d("TAG", "llllllocation" +
                        "" + ": " + currentWeather.getCoord().getLat() + ", "+currentWeather.getCoord().getLon() +"\n"
                        +"Weather Description: " + currentWeather.getWeather().get(0).getDescription() + "\n"
                        +"Temperature: " + currentWeather.getMain().getTemp()+"\n"
                        +"Wind Speed: " + currentWeather.getWind().getSpeed() + "\n"
                        +"City, Country: " + currentWeather.getName() + ", " + currentWeather.getSys().getCountry()
                );
                int temp = (int) currentWeather.getMain().getTemp();
                String weather = currentWeather.getWeather().get(0).getDescription();
                String min = String.valueOf(currentWeather.getMain().getTempMin());
                String max = String.valueOf(currentWeather.getMain().getTempMax());
                String humid = String.valueOf(currentWeather.getMain().getHumidity());
                String wara = String.valueOf(currentWeather.getWind().getSpeed());
                String cityName = String.valueOf(currentWeather.getName());

                temperature.setText(Html.fromHtml("<b>"+temp + "°C</b> | " + getString(R.string.min) + min.substring(0, 2) + " °C | "
                        + getString(R.string.max) + max.substring(0, 2) + " °C | " + getString(R.string.humidity_per) + humid.substring(0, 2) + " % | "
                        + getString(R.string.weather_city) + cityName));
                temperature.setSelected(true);

                minTemp.setText(getString(R.string.min)+min.substring(0,2)+" °C");
                maxtemp.setText(getString(R.string.max)+max.substring(0,2)+" °C");
                wind.setText(getString(R.string.wind_speed)+wara+" कि.मी./तास");
                humidity.setText(getString(R.string.humidity_per)+humid.substring(0,2)+" %");
                city.setText(getString(R.string.weather_city)+cityName);
                if (weather.contains("cloud")){
                    Glide.with(weatherIcon.getContext()).load(R.drawable.weather).into(weatherIcon);
                    forecast.setText(R.string.cloudy);
                }else if (weather.contains("clear") || weather.contains("sunny")){
                    Glide.with(weatherIcon.getContext()).load(R.drawable.sunny).into(weatherIcon);
                    forecast.setText(R.string.mostly_sunny);
                }else if (weather.contains("heavy")){
                    Glide.with(weatherIcon.getContext()).load(R.drawable.thunderstorm).into(weatherIcon);
                    forecast.setText(R.string.heavy_rain);
                }else if (weather.contains("rain")){
                    Glide.with(weatherIcon.getContext()).load(R.drawable.drizzeling).into(weatherIcon);
                    forecast.setText(R.string.light_sprinkles);
                }
                //currentLocation.setText(currentWeather.getName() + ", " + currentWeather.getSys().getCountry());
            }

            @Override
            public void onFailure(Throwable throwable) {
                Log.d("TAG","llllllocationCoordinates: "+ throwable.getMessage());
            }
        });

    }*/

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService( CONNECTIVITY_SERVICE );
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {

    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {

    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {

    }



    boolean satToFarmFirstUser;
    Farm farm;
    private void getSatFarms() {
        Query q = FirebaseFirestore.getInstance().collection("SatToFarm")
                .whereEqualTo("firebaseUserId",FirebaseAuth.getInstance().getCurrentUser().getUid())
                .orderBy("date", Query.Direction.DESCENDING);

        q.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                Log.d(TAG, "addOnSuccessListener: "+queryDocumentSnapshots.getDocuments().size());
                if (queryDocumentSnapshots.getDocuments().size()>0){
                    satToFarmFirstUser = false;

                    farm = queryDocumentSnapshots.getDocuments().get(0).toObject(Farm.class);
                    farm.setDocID(queryDocumentSnapshots.getDocuments().get(0).getId());
                    farm.setCrop_type(queryDocumentSnapshots.getDocuments().get(0).getString("crop_type"));
                    sharedPreferences.edit().putString("satToFarmFirstUser","false").apply();
                }else {
                    satToFarmFirstUser = true;
                    sharedPreferences.edit().putString("satToFarmFirstUser","true").apply();
                }

                satFarm.setEnabled(true);
            }
        });



    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        helper = null; // This prevents further API callbacks
    }



}