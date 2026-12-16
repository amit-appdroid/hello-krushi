    package com.appdroid.hellokrushi;

    import androidx.annotation.NonNull;
    import androidx.annotation.Nullable;
    import androidx.annotation.RequiresApi;
    import androidx.appcompat.app.ActionBarDrawerToggle;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.appcompat.widget.Toolbar;
    import androidx.browser.customtabs.CustomTabsIntent;
    import androidx.core.content.ContextCompat;
    import androidx.core.view.GravityCompat;
    import androidx.drawerlayout.widget.DrawerLayout;

    //import com.appdroid.hellokrushi.BuildConfig;
    import android.Manifest;
    import android.annotation.SuppressLint;
    import android.app.Dialog;
    import android.content.BroadcastReceiver;
    import android.content.Intent;
    import android.content.IntentFilter;
    import android.content.SharedPreferences;
    import android.content.res.Configuration;
    import android.content.res.Resources;
    import android.net.ConnectivityManager;
    import android.net.Uri;
    import android.os.Build;
    import android.os.Bundle;
    import android.util.DisplayMetrics;
    import android.util.Log;
    import android.view.View;
    import android.view.Window;
    import android.view.WindowManager;
    import android.webkit.WebSettings;
    import android.webkit.WebView;
    import android.webkit.WebViewClient;
    import android.widget.Button;
    import android.widget.ImageView;
    import android.widget.LinearLayout;
    import android.widget.RelativeLayout;
    import android.widget.TextView;
    import android.widget.Toast;

    import com.appdroid.hellokrushi.Activities.ChangeLanguage;
    import com.appdroid.hellokrushi.Activities.LandMesurement;
    import com.appdroid.hellokrushi.Activities.Mahabhumilekh;
    import com.appdroid.hellokrushi.Activities.NewsCatActivity;
    import com.appdroid.hellokrushi.Activities.NewsListActivity;
    import com.appdroid.hellokrushi.Activities.NotificationsList;
    import com.appdroid.hellokrushi.Activities.OfflineSavedProducts;
    import com.appdroid.hellokrushi.Activities.PashupalanActivity;
    import com.appdroid.hellokrushi.Activities.Pikvyavasthapan;
    import com.appdroid.hellokrushi.Activities.PrivacyPolicy;
    import com.appdroid.hellokrushi.Activities.ProductList;
    import com.appdroid.hellokrushi.Activities.SettingActivity;
    import com.appdroid.hellokrushi.Activities.UserProfile;
    import com.appdroid.hellokrushi.Activities.WeatherForecast;
    import com.appdroid.hellokrushi.Activities.YojnaActivity;
    import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.VibhagList;
    import com.appdroid.hellokrushi.DroneBooking.DroneBooking;
    import com.appdroid.hellokrushi.DroneBooking.DroneOrders;
    import com.appdroid.hellokrushi.DroneBooking.Holders.DroneOrder;
    import com.appdroid.hellokrushi.ECommers.LeadsList;
    import com.appdroid.hellokrushi.Fragment.BajarbhavFragment;
    import com.appdroid.hellokrushi.Fragment.ECommerceFragment;
    import com.appdroid.hellokrushi.Fragment.MainFragment;
    import com.appdroid.hellokrushi.Fragment.NotificationFragment;
    import com.appdroid.hellokrushi.Fragment.SocialFragment;
    import com.appdroid.hellokrushi.GraphicBanner.BannerFragment;
    import com.appdroid.hellokrushi.GraphicBanner.BannersActivity;
    import com.appdroid.hellokrushi.GraphicBanner.GraphicList;
    import com.appdroid.hellokrushi.GraphicBanner.MainGraphicActivity;
    import com.appdroid.hellokrushi.Holder.AppHolder;
    import com.appdroid.hellokrushi.Holder.UserInfo;
    import com.appdroid.hellokrushi.Notification.Token;
    import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
    import com.appdroid.hellokrushi.VideoLibrary.VideosList;
    import com.appdroid.hellokrushi.mahabhumi.MahabhumiActivity;
    import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
    import com.bumptech.glide.Glide;
    import com.google.android.gms.tasks.OnCompleteListener;
    import com.google.android.gms.tasks.OnSuccessListener;
    import com.google.android.gms.tasks.Task;
    import com.google.android.material.bottomsheet.BottomSheetDialog;
    import com.google.android.material.navigation.NavigationView;
    import com.google.firebase.auth.FirebaseAuth;
    import com.google.firebase.auth.FirebaseUser;
    import com.google.firebase.database.DatabaseReference;
    import com.google.firebase.database.FirebaseDatabase;
    import com.google.firebase.firestore.DocumentReference;
    import com.google.firebase.firestore.DocumentSnapshot;
    import com.google.firebase.firestore.EventListener;
    import com.google.firebase.firestore.FirebaseFirestore;
    import com.google.firebase.firestore.FirebaseFirestoreException;
    import com.google.firebase.firestore.Query;
    import com.google.firebase.firestore.QuerySnapshot;

    import com.google.firebase.messaging.FirebaseMessaging;

    import com.gun0912.tedpermission.PermissionListener;
    import com.gun0912.tedpermission.normal.TedPermission;
    import com.kwabenaberko.openweathermaplib.model.common.Main;

    import org.jetbrains.annotations.NotNull;

    import java.io.Serializable;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Locale;

    import de.hdodenhof.circleimageview.CircleImageView;
    import nl.joery.animatedbottombar.AnimatedBottomBar;

    public class MainActivity extends AppCompatActivity implements View.OnClickListener {

        public static LinearLayout li_home, li_shop, li_rate, li_community, li_notification;
        public static ImageView img_home, img_shop, img_rate, img_community, img_notification;
        public static TextView txt_home, txt_shop, txt_rate, txt_community, txt_notification;
        private int darkGrey, primary;

        private static final String TAG = "MainActivityTAGGGG";
        Toolbar toolbar;
        private ActionBarDrawerToggle toggle;
        //public static AnimatedBottomBar bottomBar;
        RelativeLayout container;

        Dialog dialog,updateAppDialog,underMaintainceDialog;
        Button yes,no,updateAppButton;
        BottomSheetDialog backPressBottomSheat;
        int  index = 0;
        Intent i;
        LinearLayout news, home, weather, marketRate, plans, business, settings, paidLayout;

        private TextView nav_library;

        ImageView notificationIcon, saveIcon, graphicsIcon;
        CircleImageView profile;


        BroadcastReceiver broadcastReceiver;

        SharedPreferences sharedPreferencesForIzotoFlag;
        String isPropertySave;

        TextView navHome, navShop, navMarketRate, navSave, navNotification, navServices, navLibrary, navEPaper, navOrders,navWeather, navNews, navSchemes, navLand, navCommunity, navLeads;
        TextView navRefer, navGraphics, navSatellite, navDrone, navSatbara, navCropManagement, navHusbandry, navFeedback, navLanguage, navTerms, navPrivacy, navRefund;
        NavigationView nav_view;

        private void changeLocale(String lang) {
            Locale myLocale = new Locale(lang);
            Locale.setDefault(myLocale);
            Configuration config = new Configuration();
            config.setLocale(myLocale);

            getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
            getApplicationContext().getResources().updateConfiguration(config, getApplicationContext().getResources().getDisplayMetrics());

            updateTexts();
        }
        private void updateTexts() {
            // Bottom Navigation Bar Texts
            txt_home.setText(R.string.home);
            txt_shop.setText(R.string.shop);
             txt_rate.setText(R.string.bajar_bhav);
            txt_community.setText(R.string.community);
            txt_notification.setText(R.string.notification);

            // Navigation Drawer Items
            navHome.setText(R.string.home);
            navShop.setText(R.string.e_shop);
            navMarketRate.setText(R.string.bajar_bhav);
            navSave.setText(R.string.saved_products);
            navNotification.setText(R.string.notification);
            navServices.setText(R.string.our_services);
            navLibrary.setText(R.string.youtube_channel);
            navEPaper.setText(R.string.e_paper);
            navOrders.setText(R.string.orders);
            navWeather.setText(R.string.weather);
            navNews.setText(R.string.news);
            navSchemes.setText(R.string.government_schemes);
            navLand.setText(R.string.land_measurement);
            navCommunity.setText(R.string.community);
            navLeads.setText(R.string.view_leads);
            navRefer.setText(R.string.refer_a_friend);
            navGraphics.setText(R.string.graphics);
            navSatellite.setText(R.string.satellite_service_normal);
            navDrone.setText(R.string.drone_service);
            navSatbara.setText(R.string.satbara_utara);
            navCropManagement.setText(R.string.pik_vyavasthapan);
            navHusbandry.setText(R.string.animal_husbandry);
            navFeedback.setText(R.string.give_feedback);
            navLanguage.setText(R.string.change_language);
            navTerms.setText(R.string.terms);
            navPrivacy.setText(R.string.privacy_policy);
            navRefund.setText(R.string.refund_policy);

            yes.setText(R.string.yes);
            no.setText(R.string.no);

            updateAppButton.setText(R.string.update);

        }

        private WebView webView;
        @SuppressLint("MissingInflatedId")
        @RequiresApi(api = Build.VERSION_CODES.M)
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);

            SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
            String localeName = sharedPreferences.getString("lang","mr");

            setContentView(R.layout.activity_main);


            String currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            toolbar = findViewById(R.id.toolbar);
            DrawerLayout drawer = findViewById(R.id.drawer_layout);
            toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
            toggle.getDrawerArrowDrawable().setColor(getColor(R.color.accent));
            drawer.addDrawerListener(toggle);
            toggle.syncState();

            paidLayout = findViewById(R.id.paidLayout);
            nav_library = findViewById(R.id.nav_library);
            graphicsIcon = findViewById(R.id.graphicsIcon);
            nav_view  = findViewById(R.id.nav_view);

            if (Build.VERSION.SDK_INT >= 21) {
                Window window = this.getWindow();
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                window.setStatusBarColor(this.getResources().getColor(R.color.white));
            }

            li_home = findViewById(R.id.li_home);
            li_shop = findViewById(R.id.li_shop);
            li_rate = findViewById(R.id.li_rate);
            li_community = findViewById(R.id.li_community);
            li_notification = findViewById(R.id.li_notification);

            img_home = findViewById(R.id.img_home);
            img_shop = findViewById(R.id.img_shop);
            img_rate = findViewById(R.id.img_rate);
            img_community = findViewById(R.id.img_community);
            img_notification = findViewById(R.id.img_notification);

            txt_home = findViewById(R.id.txt_home);
            txt_shop = findViewById(R.id.txt_shop);
            txt_rate = findViewById(R.id.txt_rate);
            txt_community = findViewById(R.id.txt_community);
            txt_notification = findViewById(R.id.txt_notification);

            li_home.setOnClickListener(this);
            li_shop.setOnClickListener(this);
            li_rate.setOnClickListener(this);
            li_community.setOnClickListener(this);
            li_notification.setOnClickListener(this);

            Resources res = getResources();
            darkGrey = res.getColor(R.color.dark);
            primary = res.getColor(R.color.primaryDark);

            navHome = findViewById(R.id.nav_home);
            navShop = findViewById(R.id.nav_shop);
            navMarketRate = findViewById(R.id.nav_market_rate);
            navSave = findViewById(R.id.nav_save);
            navNotification = findViewById(R.id.nav_notification);
            navServices = findViewById(R.id.nav_services);
            navLibrary = findViewById(R.id.nav_library);
            navEPaper = findViewById(R.id.nav_epaper);
            navOrders = findViewById(R.id.nav_orders);
            navWeather = findViewById(R.id.nav_weather);
            navNews = findViewById(R.id.nav_news);
            navSchemes = findViewById(R.id.nav_schemes);
            navLand = findViewById(R.id.nav_land);
            navCommunity = findViewById(R.id.nav_community);
            navLeads = findViewById(R.id.nav_leads);
            navRefer = findViewById(R.id.nav_refer);
            navGraphics = findViewById(R.id.nav_graphics);
            navSatellite = findViewById(R.id.nav_satellite);
            navDrone = findViewById(R.id.nav_drone);
            navSatbara = findViewById(R.id.nav_satbara);
            navCropManagement = findViewById(R.id.nav_crop_management);
            navHusbandry = findViewById(R.id.nav_animal_husbandry);
            navFeedback = findViewById(R.id.nav_feedback);
            navLanguage = findViewById(R.id.nav_language);
            navTerms = findViewById(R.id.nav_terms);
            navPrivacy = findViewById(R.id.nav_policy);
            navRefund = findViewById(R.id.nav_refund);

            sharedPreferencesForIzotoFlag = getSharedPreferences("izootoFlags",MODE_PRIVATE);
            isPropertySave = sharedPreferencesForIzotoFlag.getString("isPropertySave","false");

            broadcastReceiver = new ConnectionReceiver();
            registerNetworkBroadcast();

            index = getIntent().getIntExtra("index",0);
            profile = findViewById(R.id.profile);
            saveIcon = findViewById(R.id.saveIcon);
            notificationIcon = findViewById(R.id.notificationIcon);

            backPressBottomSheat = new BottomSheetDialog(MainActivity.this);
            backPressBottomSheat.setContentView(R.layout.quit_dialog);
            backPressBottomSheat.setCanceledOnTouchOutside(true);

            yes = backPressBottomSheat.findViewById(R.id.yes);
            no = backPressBottomSheat.findViewById(R.id.no);

            //bottomBar = findViewById(R.id.bottom_bar);
            container = findViewById(R.id.container);

            updateAppDialog = new Dialog(this);
            updateAppDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            updateAppDialog.setCancelable(false);
            updateAppDialog.setContentView(R.layout.out_of_date_dialog);
            updateAppButton = updateAppDialog.findViewById(R.id.updateAppButton);

            underMaintainceDialog = new Dialog(this);
            underMaintainceDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            underMaintainceDialog.setCancelable(false);
            underMaintainceDialog.setContentView(R.layout.under_maintenance_dialog);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ){
                getNotificationPer();
            }
            changeLocale(localeName);

            if (getIntent().getAction() != null && getIntent().getAction().equals("fromUploadPost")){
                toCommunityFragment();
            }else if (getIntent().getAction() != null && getIntent().getAction().equals("fromNotification")){

                String flag = getIntent().getStringExtra("flag");

                if (flag.equals("social_media")){
                    Log.d(TAG, "onMessageReceived: Recied in social_media");
                    toCommunityFragment();
                }
            }else if (getIntent().getAction() != null && getIntent().getAction().equals("fromNotificationEcom_home_screen")){
                toShopFragment();
            } else if (getIntent().getAction() != null && getIntent().getAction().equals("fromGraphics")){
                toShopFragment();
            }else {
                toMainFragment();
            }

            if (FirebaseAuth.getInstance().getCurrentUser() != null){
                getToken();

           /*     FirebaseMessaging.getInstance().subscribeToTopic("Test1").addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()){

                        }
                    }
                });*/
            }

            graphicsIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(MainActivity.this, BannersActivity.class);
                    startActivity(i);
                }
            });
            nav_library.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    Intent i = new Intent(MainActivity.this, VideosList.class);
                    startActivity(i);

                }
            });

            profile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent i = new Intent(MainActivity.this, UserProfile.class);
                    i.putExtra("UserId",currentId);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }
            });

            notificationIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(MainActivity.this, NotificationsList.class));

                }
            });

            saveIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(MainActivity.this, OfflineSavedProducts.class));
                }
            });

            navHome.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toMainFragment();
                    drawer.closeDrawer(GravityCompat.START);
                }
            });
            navShop.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toShopFragment();
                    drawer.closeDrawer(GravityCompat.START);
                }
            });

            navMarketRate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toRateFragment();
                    drawer.closeDrawer(GravityCompat.START);
                }
            });

            navSave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, OfflineSavedProducts.class));
                }
            });


            navNotification.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toNotificationFragment();

                    drawer.closeDrawer(GravityCompat.START);
                }
            });

            navEPaper.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                    customIntent.setToolbarColor(ContextCompat.getColor(MainActivity.this, R.color.primaryDark));
                    String packageName = "com.android.chrome";
                    if (packageName != null) {
                        customIntent.build().intent.setPackage(packageName);
                        customIntent.build().launchUrl(MainActivity.this,
                                Uri.parse("http://epaper.hellokrushi.com"));
                    } else {
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("http://epaper.hellokrushi.com")));
                    }
                }
            });

            navOrders.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, DroneOrders.class));
                }
            });

            navWeather.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    Intent i = new Intent(MainActivity.this, WeatherForecast.class);
                    i.putExtra("dayWeatherData1", (Serializable) MainFragment.dayWeatherList1);
                    i.putExtra("dayWeatherData2", (Serializable) MainFragment.dayWeatherList2);
                    i.putExtra("dayWeatherData3", (Serializable) MainFragment.dayWeatherList3);
                    i.putExtra("dayWeatherData4", (Serializable) MainFragment.dayWeatherList4);
                    i.putExtra("dayWeatherLists", (Serializable) MainFragment.dayWeatherLists);
                    startActivity(i);
                }
            });
            navNews.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    Intent i = new Intent(MainActivity.this, NewsCatActivity.class);
                    startActivity(i);
                }
            });

            navSchemes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    Intent i = new Intent(MainActivity.this, YojnaActivity.class);
                    startActivity(i);
                }
            });


            navLand.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    Intent i = new Intent(MainActivity.this, LandMesurement.class);
                    startActivity(i);
                }
            });

            navCommunity.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toCommunityFragment();
                    drawer.closeDrawer(GravityCompat.START);
                }
            });

            navLeads.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, LeadsList.class));
                }
            });

            navDrone.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, DroneBooking.class));
                }
            });

            navCropManagement.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, Pikvyavasthapan.class));
                }
            });

            navFeedback.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });

            navGraphics.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, BannersActivity.class));
                }
            });

            navHusbandry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, PashupalanActivity.class));
                }
            });

            navLanguage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, ChangeLanguage.class));
                }
            });

            navPrivacy.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, PrivacyPolicy.class));
                }
            });
            navTerms.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String url = "https://shop.hellokrushi.com/pages/terms-and-conditions";
                    CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
                    CustomTabsIntent customTabsIntent = builder.build();
                    customTabsIntent.launchUrl(MainActivity.this, Uri.parse(url));
                }
            });

            navSatbara.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, MahabhumiActivity.class));
                }
            });

            navSatellite.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    drawer.closeDrawer(GravityCompat.START);
                    startActivity(new Intent(MainActivity.this, NewSatelliteService.class));
                }
            });
            navRefund.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String url = "https://shop.hellokrushi.com/pages/return-and-refund-policy";
                    CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
                    CustomTabsIntent customTabsIntent = builder.build();
                    customTabsIntent.launchUrl(MainActivity.this, Uri.parse(url));
                }
            });

            navRefer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });

            yes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                    System.exit(0);
                }
            });

            no.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    backPressBottomSheat.dismiss();
                }
            });

            updateAppButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("market://details?id="+getPackageName()));
                    startActivity(intent);
                }
            });
           // isShetiRegisterAllready();
            getCurrentUserInfo();


            if (isPropertySave.equals("false")){

                if (FirebaseAuth.getInstance().getCurrentUser() != null){
                    putIzotoSubscriptionID(FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber());
                }

            }
        }

        public void onClick(View view) {
            switch (view.getId()) {

                case R.id.li_home:

                    toMainFragment();
                    break;

                case R.id.li_shop:

                    toShopFragment();
                    break;

                case R.id.li_rate:

                    toRateFragment();
                    break;

                case R.id.li_community:
                    toCommunityFragment();
                    break;

                case R.id.li_notification:

                    toNotificationFragment();
                    break;
            }
        }

        private void toMainFragment() {
            img_home.setImageResource(R.drawable.ic_color_home);
            img_shop.setImageResource(R.drawable.ic_shop);
            img_rate.setImageResource(R.drawable.ic_market_rate);
            img_community.setImageResource(R.drawable.ic_community);
            img_notification.setImageResource(R.drawable.ic_notification);

            txt_home.setTextColor(primary);
            txt_shop.setTextColor(darkGrey);
            txt_rate.setTextColor(darkGrey);
            txt_community.setTextColor(darkGrey);
            txt_notification.setTextColor(darkGrey);

            MainFragment fragmentHome = new MainFragment(MainActivity.this);
            fragmentHome.setRetainInstance(true);
            getSupportFragmentManager().beginTransaction().replace(R.id.container, fragmentHome).commit();
        }

        private void toShopFragment() {
            img_home.setImageResource(R.drawable.ic_home);
            img_shop.setImageResource(R.drawable.ic_color_shop);
            img_rate.setImageResource(R.drawable.ic_market_rate);
            img_community.setImageResource(R.drawable.ic_community);
            img_notification.setImageResource(R.drawable.ic_notification);

            txt_home.setTextColor(darkGrey);
            txt_shop.setTextColor(primary);
            txt_rate.setTextColor(darkGrey);
            txt_community.setTextColor(darkGrey);
            txt_notification.setTextColor(darkGrey);

            ECommerceFragment fragmentMenu = new ECommerceFragment();
            fragmentMenu.setRetainInstance(true);
            getSupportFragmentManager().beginTransaction().replace(R.id.container, fragmentMenu).commit();
        }

        private void toRateFragment() {
            img_home.setImageResource(R.drawable.ic_home);
            img_shop.setImageResource(R.drawable.ic_shop);
            img_rate.setImageResource(R.drawable.ic_color_market_rate);
            img_community.setImageResource(R.drawable.ic_community);
            img_notification.setImageResource(R.drawable.ic_notification);

            txt_home.setTextColor(darkGrey);
            txt_shop.setTextColor(darkGrey);
            txt_rate.setTextColor(primary);
            txt_community.setTextColor(darkGrey);
            txt_notification.setTextColor(darkGrey);

            BajarbhavFragment bajarbhavFragment = new BajarbhavFragment();
            bajarbhavFragment.setRetainInstance(true);
            getSupportFragmentManager().beginTransaction().replace(R.id.container, bajarbhavFragment).commit();
        }

        private void toCommunityFragment() {
            img_home.setImageResource(R.drawable.ic_home);
            img_shop.setImageResource(R.drawable.ic_shop);
            img_rate.setImageResource(R.drawable.ic_market_rate);
            img_community.setImageResource(R.drawable.ic_color_community);
            img_notification.setImageResource(R.drawable.ic_notification);

            txt_home.setTextColor(darkGrey);
            txt_shop.setTextColor(darkGrey);
            txt_rate.setTextColor(darkGrey);
            txt_community.setTextColor(primary);
            txt_notification.setTextColor(darkGrey);

            SocialFragment fragmentSocial = new SocialFragment();
            fragmentSocial.setRetainInstance(true);
            getSupportFragmentManager().beginTransaction().replace(R.id.container, fragmentSocial).commit();
        }

        private void toNotificationFragment() {
            img_home.setImageResource(R.drawable.ic_home);
            img_shop.setImageResource(R.drawable.ic_shop);
            img_rate.setImageResource(R.drawable.ic_market_rate);
            img_community.setImageResource(R.drawable.ic_community);
            img_notification.setImageResource(R.drawable.ic_color_notification);

            txt_home.setTextColor(darkGrey);
            txt_shop.setTextColor(darkGrey);
            txt_rate.setTextColor(darkGrey);
            txt_community.setTextColor(darkGrey);
            txt_notification.setTextColor(primary);

            NotificationFragment notificationFragment = new NotificationFragment();
            notificationFragment.setRetainInstance(true);
            getSupportFragmentManager().beginTransaction().replace(R.id.container, notificationFragment).commit();
        }

        private void allAboutWebView( AppHolder appHolder) {
            Log.d(TAG, "allAboutWebView: "+appHolder.getLink1());
            webView = findViewById(R.id.webView);
            webView.setWebViewClient(new WebViewClient());

            WebSettings webSettings = webView.getSettings();
            webSettings.setJavaScriptEnabled(true);

            // Load a website
            String url = appHolder.getLink1();
            webView.loadUrl(url);
        }

        PermissionListener permissionlistener;
        private void getNotificationPer() {

            permissionlistener = new PermissionListener() {
                @Override
                public void onPermissionGranted() {

                }

                @Override
                public void onPermissionDenied(List<String> deniedPermissions) {

                }

            };

            TedPermission.create()
                    .setPermissionListener(permissionlistener)
                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                    .setPermissions(Manifest.permission.POST_NOTIFICATIONS)
                    .check();
        }

        public void changeTab(){
            getSupportFragmentManager().beginTransaction().replace(R.id.container, new SocialFragment()).commit();

            //bottomBar.selectTabAt(1,true);
        }

        @Override
        protected void onStart() {

            super.onStart();
            SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
            String localeName = sharedPreferences.getString("lang","mr");
            changeLocale(localeName);
        }

        private void getToken() {


            FirebaseMessaging.getInstance().getToken().addOnSuccessListener(new OnSuccessListener<String>() {
                @Override
                public void onSuccess(String s) {

                    updateToken(s);
                }
            });

        }

        private void putIzotoSubscriptionID(String userContact) {
            HashMap<String,Object> hashMap = new HashMap<>();
            hashMap.put("subscriber_id",userContact);

            //iZooto.addUserProperty(hashMap);

            SharedPreferences.Editor editorForIzootoFlags = getSharedPreferences("izootoFlags",MODE_PRIVATE).edit();
            editorForIzootoFlags.putString("izootoFlags","true");
            editorForIzootoFlags.apply();
        }


        private void updateToken(String tokenRefresh) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Tokens");

            Token token = new Token(tokenRefresh);
            ref.child(user.getUid()).setValue(token);
        }

        protected void registerNetworkBroadcast(){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N){
                registerReceiver(broadcastReceiver,new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
            }
        }

        protected void unregisterNetwork(){
            try {
                unregisterReceiver(broadcastReceiver);
            }catch (Exception e){

            }
        }


        @Override
        protected void onPause() {
            super.onPause();
            unregisterNetwork();

        }

        @SuppressLint("MissingSuperCall")
        @Override
        public void onBackPressed() {
            if (backPressBottomSheat.isShowing()){
                backPressBottomSheat.dismiss();
            }else {
                backPressBottomSheat.show();
            }
        }

        String isPaidUser;

        private void getCurrentUserInfo() {

            //        Log.d(TAG, "getCurrentUserInfo: "+FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber());

            Query query  = FirebaseFirestore.getInstance().collection("Userinfo")
                    .whereEqualTo("userID",FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);

            query.addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                    for (DocumentSnapshot documentSnapshot : value.getDocuments()){
                        UserInfo userInfo = documentSnapshot.toObject(UserInfo.class);
                        userInfo.setDocID(documentSnapshot.getId());

                        Log.d(TAG, "addSnapshotListener: "+userInfo.getIsPaidUser());

                        SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                        editor.putString("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
                        editor.putString("userName", userInfo.getUserName());
                        editor.putString("userContact", userInfo.getUserContact());
                        editor.putString("userProfilePic", userInfo.getUserProfilePic());

                        Log.d(TAG, "addSnapshotListener: "+userInfo.getState());
                        try {
                            editor.putString("state", userInfo.getState());
                        }catch (Exception e){
                            editor.putString("state", "");
                        }

                        editor.putString("district",userInfo.getDistrict());
                        editor.putString("tahsil",userInfo.getTahsil());
                        editor.putString("village",userInfo.getVillage());

                        editor.putString("docID",documentSnapshot.getId());

                        editor.putString("isPaidUser", userInfo.getIsPaidUser());
                        editor.putString("isPaidUserForSatToFarm",userInfo.getIsPaidUserForSatToFarm());
                        isPaidUser = userInfo.getIsPaidUser();

                        try {
                            editor.putInt("farmCount",userInfo.getShetiCount());
                        }catch (Exception e){
                            editor.putInt("farmCount",0);
                        }

                        try {
                            if (isPaidUser.equals("true")){
                                navLeads.setVisibility(View.VISIBLE);
                                // graphicsIcon.setVisibility(View.VISIBLE);
                            }else{
                                navLeads.setVisibility(View.GONE);
                                // graphicsIcon.setVisibility(View.GONE);
                            }
                        }catch (Exception e){
                            navLeads.setVisibility(View.GONE);
                            //  graphicsIcon.setVisibility(View.GONE);
                        }



                        editor.apply();

                        Log.d(TAG, "onEvent: "+userInfo.getUserProfilePic());
                        try {
                            //     isCompletedShetiInfo(userInfo);
                            if (!userInfo.getUserProfilePic().equals("")){
                                Glide.with(MainActivity.this).load(userInfo.getUserProfilePic()).into(profile);
                            }else {
                                loadProfilePic(userInfo.getUserName());
                            }

                            getAppVertionCode();
                        }catch (Exception e){

                        }
                    }
                }
            });
        }

        private void getAppVertionCode() {
                DocumentReference document = FirebaseFirestore.getInstance().collection("AppVersion").document("info");

            document.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                @Override
                public void onSuccess(DocumentSnapshot documentSnapshot) {

                    AppHolder appHolder = documentSnapshot.toObject(AppHolder.class);

                    SharedPreferences.Editor editor = getSharedPreferences("Links",MODE_PRIVATE).edit();
                    editor.putString("link1",appHolder.getLink1());
                    editor.putString("link2",appHolder.getLink2());
                    editor.putString("link3",appHolder.getLink3());
                    editor.putString("link4",appHolder.getLink4());
                    editor.apply();

                    try {
                        int versionCode = BuildConfig.VERSION_CODE;
                        Log.d(TAG, "getAppVertionCode: "+versionCode+" appV: "+appHolder.getCode());
                        if (Integer.parseInt(appHolder.getCode()) > versionCode){
                            updateAppDialog.show();
                        }

                        allAboutWebView(appHolder);

                    }catch (Exception e){
                        Log.d(TAG, "getAppVertionCode: "+e.getLocalizedMessage());
                    }


                }
            });
        }

        private void isShetiRegisterAllready() {
            Query firQuery = FirebaseFirestore.getInstance().collection("Sheti")
                    .whereEqualTo("userId",FirebaseAuth.getInstance().getCurrentUser().getUid());


            firQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                @Override
                public void onSuccess(QuerySnapshot value) {
                    if (value != null) {
                        if (value.getDocuments().size()>0){
                         //   MainFragment.shetiRegiCard.setVisibility(View.GONE);
                        }else {
                           // MainFragment.shetiRegiCard.setVisibility(View.VISIBLE);
                        }

                    }
                }
            });
        }


        private void loadProfilePic(String userName) {

            Log.d(TAG, "loadProfilePic: "+userName.charAt(0));

            char first = userName.charAt(0);

            switch (first){
                case 'A' :
                case 'a' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_a).into(profile);
                    break;
                case 'B' :
                case 'b' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_b).into(profile);
                    break;
                case 'C' :
                case 'c' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_c).into(profile);
                    break;
                case 'D' :
                case 'd' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_d).into(profile);
                    break;
                case 'E' :
                case 'e' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_e).into(profile);
                    break;
                case 'F' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_f).into(profile);
                    break;
                case 'f' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_f).into(profile);
                    break;
                case 'G' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_g).into(profile);
                    break;
                case 'g' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_g).into(profile);
                    break;
                case 'H' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_h).into(profile);
                    break;
                case 'h' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_h).into(profile);
                    break;
                case 'I' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_i).into(profile);
                    break;
                case 'i' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_i).into(profile);
                    break;
                case 'J' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_j).into(profile);
                    break;
                case 'j' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_j).into(profile);
                    break;

                case 'K' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_k).into(profile);
                    break;
                case 'k' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_k).into(profile);
                    break;
                case 'L' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_l).into(profile);
                    break;
                case 'l' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_l).into(profile);
                    break;
                case 'M' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_m).into(profile);
                    break;
                case 'm' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_m).into(profile);
                    break;
                case 'N' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_n).into(profile);
                    break;
                case 'n' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_n).into(profile);
                    break;
                case 'O' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_o).into(profile);
                    break;
                case 'o' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_o).into(profile);
                    break;
                case 'P' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_p).into(profile);
                    break;
                case 'p' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_p).into(profile);
                    break;
                case 'Q' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_q).into(profile);
                    break;
                case 'q' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_q).into(profile);
                    break;
                case 'R' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_r).into(profile);
                    break;
                case 'r' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_r).into(profile);
                    break;
                case 'S' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_s).into(profile);
                    break;
                case 's' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_s).into(profile);
                    break;
                case 'T' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_t).into(profile);
                    break;
                case 't' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_t).into(profile);
                    break;
                case 'U' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_u).into(profile);
                    break;
                case 'u' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_u).into(profile);
                    break;
                case 'V' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_v).into(profile);
                    break;
                case 'v' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_v).into(profile);
                    break;
                case 'W' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_w).into(profile);
                    break;
                case 'w' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_w).into(profile);
                    break;
                case 'X' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_x).into(profile);
                    break;
                case 'x' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_x).into(profile);
                    break;
                case 'Y' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_y).into(profile);
                    break;
                case 'y' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_y).into(profile);
                    break;
                case 'Z' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_z).into(profile);
                    break;
                case 'z' :
                    Glide.with(MainActivity.this).load(R.drawable.ic_z).into(profile);
                    break;
                default:
                    Glide.with(MainActivity.this).load(R.drawable.profile_1).into(profile);

                    break;
            }

        }


        private void isCompletedShetiInfo(UserInfo userInfo) {
            Query query  = FirebaseFirestore.getInstance().collection("Userinfo")
                    .document(userInfo.getDocID()).collection("Sheti");

            query.addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                    if (value.getDocuments().size()<=0){
                   //     MainFragment.shetiRegiCard.setVisibility(View.VISIBLE);
                    }else {
                     //   MainFragment.shetiRegiCard.setVisibility(View.GONE);
                    }
                }
            });

        }



    }