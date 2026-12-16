package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.appdroid.hellokrushi.Adapter.TabsAdepter;
import com.appdroid.hellokrushi.BuildConfig;
import com.appdroid.hellokrushi.Fragment.FragmentAarogya;
import com.appdroid.hellokrushi.Fragment.FragmentGunhe;
import com.appdroid.hellokrushi.Fragment.FragmentHome;
import com.appdroid.hellokrushi.Fragment.FragmentMaharashtra;
import com.appdroid.hellokrushi.Fragment.FragmentMahila;
import com.appdroid.hellokrushi.Fragment.FragmentNews;
import com.appdroid.hellokrushi.Fragment.FragmentRajkiya;
import com.appdroid.hellokrushi.Fragment.FragmentRajya;
import com.appdroid.hellokrushi.Fragment.FragmentRashtriya;
import com.appdroid.hellokrushi.Fragment.FragmentSamajik;
import com.appdroid.hellokrushi.Fragment.FragmentTrending;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import java.util.List;
import java.util.Locale;

public class NewsCatActivity extends AppCompatActivity {

    Toolbar toolbar;
    ImageView back;
    private ActionBarDrawerToggle toggle;

    Dialog dialog,updateAppDialog,underMaintainceDialog;
    Button yes,no,updateAppButton;
    BottomSheetDialog backPressBottomSheat;
    int CurrentAppVersionCode, index = 0;

    TabLayout tabLayout;
    public static ViewPager viewPager;
    TabsAdepter adepter;

    Fragment homeFragment, newsFragment, maharashtraFragment, rajkiyaFragment, rajyaFragment, rashtriyaFragment, trendingFragment,
            aarogyaFragment, gunheFragment, mahilaFragment, samajikFragment;

    PermissionListener permissionlistener;
    SharedPreferences.Editor editor;

    Intent i;
    LinearLayout news, home, weather, marketRate, plans, business, settings;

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

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_news_cat);

        index = getIntent().getIntExtra("index",0);

        toolbar = findViewById(R.id.toolbar);
        back = findViewById(R.id.back);

        backPressBottomSheat = new BottomSheetDialog(NewsCatActivity.this);
        backPressBottomSheat.setContentView(R.layout.quit_dialog);
        backPressBottomSheat.setCanceledOnTouchOutside(true);

        yes = backPressBottomSheat.findViewById(R.id.yes);
        no = backPressBottomSheat.findViewById(R.id.no);

        CurrentAppVersionCode = BuildConfig.VERSION_CODE;

        updateAppDialog = new Dialog(this);
        updateAppDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        updateAppDialog.setCancelable(false);
        updateAppDialog.setContentView(R.layout.out_of_date_dialog);
        updateAppButton = updateAppDialog.findViewById(R.id.updateAppButton);

        underMaintainceDialog = new Dialog(this);
        underMaintainceDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        underMaintainceDialog.setCancelable(false);
        underMaintainceDialog.setContentView(R.layout.under_maintenance_dialog);

        getCurrentVersion();

        /*DrawerLayout drawer = findViewById(R.id.drawer_layout);
        toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        toggle.getDrawerArrowDrawable().setColor(getColor(R.color.plainWhite));
        drawer.addDrawerListener(toggle);
        toggle.syncState();*/

        {
            homeFragment = new FragmentHome();
            homeFragment.setRetainInstance(true);

            newsFragment = new FragmentNews();
            newsFragment.setRetainInstance(true);

            maharashtraFragment = new FragmentMaharashtra();
            maharashtraFragment.setRetainInstance(true);

            tabLayout = findViewById(R.id.tabLayout);
            viewPager = findViewById(R.id.pager);

            adepter = new TabsAdepter(getSupportFragmentManager());

            rajkiyaFragment = new FragmentRajkiya();
            rajkiyaFragment.setRetainInstance(true);

            rajyaFragment = new FragmentRajya();
            rajyaFragment.setRetainInstance(true);

            rashtriyaFragment = new FragmentRashtriya();
            rashtriyaFragment.setRetainInstance(true);

            trendingFragment = new FragmentTrending();
            trendingFragment.setRetainInstance(true);

            aarogyaFragment = new FragmentAarogya();
            aarogyaFragment.setRetainInstance(true);

            mahilaFragment = new FragmentMahila();
            mahilaFragment.setRetainInstance(true);

            samajikFragment = new FragmentSamajik();
            samajikFragment.setRetainInstance(true);

            gunheFragment = new FragmentGunhe();
            gunheFragment.setRetainInstance(true);

            adepter.addFragment(homeFragment,getString(R.string.home));
            adepter.addFragment(newsFragment, getString(R.string.news));
            adepter.addFragment(rajkiyaFragment, getString(R.string.politics));
            adepter.addFragment(maharashtraFragment, getString(R.string.government_schemes));
            adepter.addFragment(rajyaFragment, getString(R.string.success_story));
            adepter.addFragment(rashtriyaFragment, getString(R.string.economic));
            adepter.addFragment(trendingFragment, getString(R.string.technology));
            adepter.addFragment(samajikFragment, getString(R.string.crops));
            adepter.addFragment(aarogyaFragment, getString(R.string.animal_farming));
            adepter.addFragment(gunheFragment, getString(R.string.fruits));
            adepter.addFragment(mahilaFragment,getString(R.string.agro_business));

            viewPager.setAdapter(adepter);
            tabLayout.setupWithViewPager(viewPager);
            viewPager.setCurrentItem(0);

            adepter.notifyDataSetChanged();
        }

        changeIndex();


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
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


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){

        }else{

            permissionlistener = new PermissionListener() {
                @Override
                public void onPermissionGranted() {

                }

                @Override
                public void onPermissionDenied(List<String> deniedPermissions) {
                    Toast.makeText(NewsCatActivity.this, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                }

            };

            TedPermission.create()
                    .setPermissionListener(permissionlistener)
                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                    .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE,Manifest.permission.READ_EXTERNAL_STORAGE)
                    .check();
        }

    }
    Dialog accessStorageDialog;
    private void setUpAccessStorageDialog() {

        accessStorageDialog = new Dialog(NewsCatActivity.this);
        accessStorageDialog.setContentView(R.layout.storage_permission_dialog);
        accessStorageDialog.setCanceledOnTouchOutside(false);
        Button allow = accessStorageDialog.findViewById(R.id.allow);
        allow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivity(intent);
            }
        });

        accessStorageDialog.show();

    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            return Environment.isExternalStorageManager();
        }
        return false;
    }

    private void changeIndex() {
        if (index == 1){
            tabLayout.selectTab(tabLayout.getTabAt(1));
        }else if (index == 2){
            tabLayout.selectTab(tabLayout.getTabAt(2));
        }else if (index == 3){
            tabLayout.selectTab(tabLayout.getTabAt(3));
        }else if (index == 4){
            tabLayout.selectTab(tabLayout.getTabAt(4));
        }else if (index == 5){
            tabLayout.selectTab(tabLayout.getTabAt(5));
        }else if (index == 6){
            tabLayout.selectTab(tabLayout.getTabAt(6));
        }else if (index == 7){
            tabLayout.selectTab(tabLayout.getTabAt(7));
        }else if (index == 8){
            tabLayout.selectTab(tabLayout.getTabAt(8));
        }else if (index == 9){
            tabLayout.selectTab(tabLayout.getTabAt(9));
        }else if (index == 10){
            tabLayout.selectTab(tabLayout.getTabAt(10));
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    private void getCurrentVersion() {
        DocumentReference firestore = FirebaseFirestore.getInstance().collection("AppVersion")
                .document("document");
        firestore.addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.w("SSSSSSSS", "Listen failed.", error);
                    return;
                }
                Log.d("JJJJJJFFFF", "onEvent: "+ value.getLong("code"));

                if (value.getLong("code") != null){
                    if (CurrentAppVersionCode < value.getLong("code")){
                        if (updateAppDialog != null){
                            updateAppDialog.show();
                        }

                    }else {
                        if (updateAppDialog != null)
                            updateAppDialog.dismiss();
                    }

                    Log.d("JJJJJJFFFF", "value: "+ value.getBoolean("underMaintenance"));
                    if (value.getBoolean("underMaintenance")){
                        underMaintainceDialog.show();
                    }else {
                        underMaintainceDialog.dismiss();
                    }
                }
            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        try {
            super.onActivityResult(requestCode, resultCode, data);

            if (requestCode == 001  && resultCode  == RESULT_OK) {
                Toast.makeText(this, "call", Toast.LENGTH_SHORT).show();
                if (checkPermissions()){
                    accessStorageDialog.dismiss();
                }
            }
        } catch (Exception ex) {
            Toast.makeText(NewsCatActivity.this, ex.toString(),
                    Toast.LENGTH_SHORT).show();
        }

    }

}