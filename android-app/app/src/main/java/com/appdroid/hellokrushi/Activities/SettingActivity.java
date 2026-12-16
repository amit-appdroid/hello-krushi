package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;

import java.io.File;
import java.util.Locale;

public class SettingActivity extends AppCompatActivity {

    private static final String TAG = "SettingActivity";
    ImageView back;
    TextView yes, no;
    Dialog exitDialog;
    RelativeLayout policyLayout, languageLayout, contactUsLayout, aboutUsLayout, logoutLayout,shareLayout, appInfo;
    Dialog dialog;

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

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);


        setContentView(R.layout.activity_setting);
        shareLayout = findViewById(R.id.shareLayout);
        policyLayout = findViewById(R.id.policyLayout);
        contactUsLayout = findViewById(R.id.contactUsLayout);
        aboutUsLayout = findViewById(R.id.aboutUsLayout);
        languageLayout = findViewById(R.id.languageLayout);
        appInfo = findViewById(R.id.infoLayout);
        logoutLayout = findViewById(R.id.logoutLayout);

        back =findViewById(R.id.back);
        dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.progress_dialog);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        shareLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.show();
                ganerateShareLinkForWhatsApp();
            }
        });

        policyLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SettingActivity.this,PrivacyPolicy.class));
            }
        });

        languageLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SettingActivity.this,ChangeLanguage.class));
            }
        });

        contactUsLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SettingActivity.this,ContactUs.class));
            }
        });

        aboutUsLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SettingActivity.this,AboutUs.class));
            }
        });

        appInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SettingActivity.this,AppInfo.class));
            }
        });

        logoutLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                BottomSheetDialog dialog  = new BottomSheetDialog(SettingActivity.this);
                dialog.setContentView(R.layout.quit_dialog);
                TextView txt = dialog.findViewById(R.id.txt);
                Button yes = dialog.findViewById(R.id.yes);
                Button no  = dialog.findViewById(R.id.no);
                txt.setText("तुम्हाला लॉगआउट करायचं आहे का?");
                yes.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        FirebaseAuth.getInstance().signOut();

                        clearApplicationData();

                        dialog.dismiss();
                        Intent  intent= new Intent(SettingActivity.this,SplashActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        SettingActivity.this.finish();
                    }
                });

                no.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });

                dialog.show();

            }
        });
    }

    public void ganerateShareLinkForWhatsApp() {

        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        String userName = sharedPreferences.getString("userName","");



        DynamicLink dynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse("https://hellokrushi.page.link"))
                .setDomainUriPrefix("https://hellokrushi.page.link")

                .setAndroidParameters(new DynamicLink.AndroidParameters.Builder("com.appdroid.hellokrushi").setFallbackUrl(Uri.parse("https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi")).build())

                .setSocialMetaTagParameters(
                        new DynamicLink.SocialMetaTagParameters.Builder()
                                .setTitle("डाउनलोड हॅलो कृषी ऍप")
                                .setImageUrl(Uri.parse("https://firebasestorage.googleapis.com/v0/b/hello-krushi.appspot.com/o/Hello%20Krushi%20Banner.png?alt=media&token=a8696450-461b-4400-8201-5f3375895340"))

                                .build())


                .buildDynamicLink();

        Uri dynamicLinkUri = dynamicLink.getUri();



        Task<ShortDynamicLink> shortLinkTask = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLongLink(dynamicLinkUri)
                .buildShortDynamicLink();


        shortLinkTask.addOnCompleteListener(new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                if (task.isSuccessful()){
                    Uri shortLink = task.getResult().getShortLink();

                    dialog.dismiss();

                    //String shareBody = String.valueOf(shortLink);
                    String shareBody = "shorturl.at/twzN6";

                    String shareNews =  "*"+userName+"*"+" यांनी आपल्यासाठी अतिशय उपयुक्त शेती ॲप पाठवले आहे. आत्ताच क्लिक करुन याचा मोफत लाभ घ्या.\n\n*बातम्या, शेती सल्ला, जमिन मोजणी, सातबारा, शेतकरी दुकान, बाजारभाव, हवामान आता एकाच मोबाईल ऍपवर उपलब्ध. Download Now*\uD83D\uDC47\uD83C\uDFFC \n\n"+shareBody;

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                    intent.putExtra(Intent.EXTRA_TEXT, shareNews);
                    startActivity(Intent.createChooser(intent, "Share"));
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
                Log.d(TAG, "onFailure: "+e.getLocalizedMessage());
            }
        });
    }

    public void clearApplicationData() {
        File cache = SettingActivity.this.getCacheDir();
        File appDir = new File(cache.getParent());
        if (appDir.exists()) {
            String[] children = appDir.list();
            for (String s : children) {
                if (!s.equals("lib")) {
                    deleteDir(new File(appDir, s));
                    Log.i("EEEEEERRRRRROOOOOOORRRR", "**************** File /data/data/APP_PACKAGE/" + s + " DELETED *******************");
                }
            }
        }
    }

    public static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            int i = 0;
            while (i < children.length) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
                i++;
            }
        }

        assert dir != null;
        return dir.delete();
    }
}