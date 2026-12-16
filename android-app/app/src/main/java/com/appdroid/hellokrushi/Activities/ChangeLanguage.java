package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.SignInWithGoogle.LoginWIthGoogle;
import com.appdroid.hellokrushi.Walkthrough.Walkthrough1;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

public class ChangeLanguage extends AppCompatActivity {

    RelativeLayout marathi, english;

    Locale myLocale;
    String currentLanguage = "en", currentLang;

    ImageView back, marathiCheck, englishCheck;

    SharedPreferences.Editor editor;
    String localeName;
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


    @Override
    protected void onCreate(Bundle savedInstanceState) {


        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_language);
        back = findViewById(R.id.back);

        marathi = findViewById(R.id.marathi);
        english = findViewById(R.id.english);
        marathiCheck = findViewById(R.id.marathiCheck);
        englishCheck = findViewById(R.id.englishCheck);

        marathi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setLocale("mr");
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        english.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setLocale("en");
            }
        });

        editor = getSharedPreferences("Lang",MODE_PRIVATE).edit();


        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang","null");


        if (localeName.equals("mr")){
            marathi.setBackgroundResource(R.drawable.selected_border);
            marathiCheck.setImageResource(R.drawable.ic_color_check);
        }else if (localeName.equals("en")){
            english.setBackgroundResource(R.drawable.selected_border);
            englishCheck.setImageResource(R.drawable.ic_color_check);
        }
    }

    public void setLocale(String localeName) {

            myLocale = new Locale(localeName);
            Resources res = getResources();
            DisplayMetrics dm = res.getDisplayMetrics();
            Configuration conf = res.getConfiguration();
            conf.locale = myLocale;
            res.updateConfiguration(conf, dm);

        editor.putString("lang",localeName);
        editor.apply();

        Intent refresh = new Intent(this, Walkthrough1.class);
        startActivity(refresh);
        finishAffinity();


/*        if (FirebaseAuth.getInstance().getCurrentUser() != null){
            Intent refresh = new Intent(this, MainActivity.class);
            refresh.putExtra(currentLang, localeName);
            startActivity(refresh);
            finishAffinity();
        }else{
            Intent intent = new Intent(ChangeLanguage.this, LoginActivity.class);
            intent.putExtra("key","");
            intent.putExtra(currentLang, localeName);
            startActivity(intent);
        }*/




    }

    public void onBackPressed() {
       /* Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
        System.exit(0);*/
        super.onBackPressed();
    }
}