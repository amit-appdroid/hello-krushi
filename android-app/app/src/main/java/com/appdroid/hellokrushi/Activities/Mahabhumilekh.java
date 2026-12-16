package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.BhuNaksha.DistrictList;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.VibhagList;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.mahabhumi.MahabhumiActivity;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import java.util.List;
import java.util.Locale;

public class Mahabhumilekh extends AppCompatActivity {

    ImageView back;
    RelativeLayout satBara, digitalSatBara, bhunaksha,eightAUtara;
    TextView ferfarPrat,malmattaUtara, satbaraEApplication, milkatFerfarArj, ferfarSthiti, adhikarKshetra, pralambitDiwani,
            abhilekhPadtalani, eMojni, eChavdi, bhumiabhilekh, cropInspection, mahabhumiAPI, mahsulBarna, bajarmulya;
    PermissionListener permissionlistener;

    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        editor = getSharedPreferences("SaatBara",MODE_PRIVATE).edit();


        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);

        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_mahabhumilekh);

        back = findViewById(R.id.back);
        satBara = findViewById(R.id.satBara);
        digitalSatBara = findViewById(R.id.digitalSatBara);
        eightAUtara = findViewById(R.id.eightAUtara);
        ferfarPrat = findViewById(R.id.ferfarPrat);
        malmattaUtara = findViewById(R.id.malmattaUtara);
        satbaraEApplication = findViewById(R.id.satbaraEApplication);
        milkatFerfarArj = findViewById(R.id.milkatFerfarArj);
        ferfarSthiti = findViewById(R.id.ferfarSthiti);
        adhikarKshetra = findViewById(R.id.adhikarKshetra);
        pralambitDiwani = findViewById(R.id.pralambitDiwani);
        abhilekhPadtalani = findViewById(R.id.abhilekhPadtalani);
        eMojni = findViewById(R.id.eMojni);
        cropInspection = findViewById(R.id.cropInspection);
        mahabhumiAPI = findViewById(R.id.mahabhumiAPI);
        mahsulBarna = findViewById(R.id.mahsulBarna);
        bhunaksha = findViewById(R.id.bhunaksha);
        eChavdi = findViewById(R.id.eChavdi);
        bhumiabhilekh = findViewById(R.id.bhumiabhilekh);
        //bajarmulya = findViewById(R.id.bajarmulya);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        satBara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               Intent i = new Intent(Mahabhumilekh.this, MahabhumiActivity.class);
                startActivity(i);
                editor.putString("flag","7/12");
                editor.apply();
            }
        });

        digitalSatBara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://digitalsatbara.mahabhumi.gov.in/dslr"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://digitalsatbara.mahabhumi.gov.in/dslr")));
                }
            }
        });

        eightAUtara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://bhulekh.mahabhumi.gov.in/"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://bhulekh.mahabhumi.gov.in/")));
                }

              /*  editor.putString("flag","8a");
                editor.apply();

                Intent i = new Intent(Mahabhumilekh.this, VibhagList.class);
                startActivity(i);*/

            }
        });

        ferfarPrat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Services/ViewFerfarCopy"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Services/ViewFerfarCopy")));
                }
            }
        });

        malmattaUtara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Services/PropertyCardDownload"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Services/PropertyCardDownload")));
                }
            }
        });

        satbaraEApplication.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Account/InternalLogin?ReturnUrl=%2FServices%2FeHakk"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Account/InternalLogin?ReturnUrl=%2FServices%2FeHakk")));
                }
            }
        });

        milkatFerfarArj.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Account/InternalLogin?ReturnUrl=%2FMutationServices%2FPCDemo"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://www.bhumiabhilekh.maharashtra.gov.in/Account/InternalLogin?ReturnUrl=%2FMutationServices%2FPCDemo")));
                }
            }
        });

        ferfarSthiti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://digitalsatbara.mahabhumi.gov.in/pc_status"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://digitalsatbara.mahabhumi.gov.in/pc_status")));
                }
            }
        });

        adhikarKshetra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://mahavillages.mahabhumi.gov.in"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://mahavillages.mahabhumi.gov.in")));
                }
            }
        });

        pralambitDiwani.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://mahabhumi.gov.in/mahabhumilink/eCourt/eCourt"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://mahabhumi.gov.in/mahabhumilink/eCourt/eCourt")));
                }
            }
        });

        abhilekhPadtalani.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://digitalsatbara.mahabhumi.gov.in/dslr"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://digitalsatbara.mahabhumi.gov.in/dslr")));
                }
            }
        });

        eMojni.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://emojni.mahabhumi.gov.in/emojni/mojani/pgLogin.aspx"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://emojni.mahabhumi.gov.in/emojni/mojani/pgLogin.aspx")));
                }
            }
        });

        cropInspection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://epeek.mahabhumi.gov.in/misv2/"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://epeek.mahabhumi.gov.in/misv2/")));
                }
            }
        });

        mahabhumiAPI.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://api.mahabhumi.gov.in"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://api.mahabhumi.gov.in")));
                }
            }
        });

        mahsulBarna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://echawadicitizen.mahabhumi.gov.in"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://echawadicitizen.mahabhumi.gov.in")));
                }
            }
        });

        bhunaksha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
     /*           CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://mahabhunakasha.mahabhumi.gov.in/"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://mahabhunakasha.mahabhumi.gov.in/")));
                }*/

                Intent i = new Intent(Mahabhumilekh.this, DistrictList.class);
                startActivity(i);

            }
        });

        eChavdi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://digitalsatbara.mahabhumi.gov.in/aaplichawdi"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://digitalsatbara.mahabhumi.gov.in/aaplichawdi")));
                }
            }
        });

        bhumiabhilekh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://mahabhumi.gov.in/mahabhumilink"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://mahabhumi.gov.in/mahabhumilink")));
                }
            }
        });

        /*bajarmulya.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(Mahabhumilekh.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(Mahabhumilekh.this, Uri.parse("https://igrmaharashtra.gov.in/eASR/frmMap.aspx"));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse("https://igrmaharashtra.gov.in/eASR/frmMap.aspx")));
                }
            }
        });*/


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){

        }else{

            permissionlistener = new PermissionListener() {
                @Override
                public void onPermissionGranted() {

                }

                @Override
                public void onPermissionDenied(List<String> deniedPermissions) {
                    Toast.makeText(Mahabhumilekh.this, "Permission Denied\n" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                }

            };

            TedPermission.create()
                    .setPermissionListener(permissionlistener)
                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                    .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE,Manifest.permission.READ_EXTERNAL_STORAGE)
                    .check();
        }

       // changeLang();
    }

    @Override
    protected void onResume() {
        super.onResume();
       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            try {
                if (!checkPermissions()){
                    accessStorageDialog.show();
                }else {
                    accessStorageDialog.dismiss();
                }
            }catch (Exception e){

            }
        }else{

        }
*/

    }

    Dialog accessStorageDialog;
    private void setUpAccessStorageDialog() {

        accessStorageDialog = new Dialog(Mahabhumilekh.this);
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

    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            return Environment.isExternalStorageManager();
        }
        return false;
    }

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

}