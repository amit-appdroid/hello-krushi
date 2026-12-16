package com.appdroid.hellokrushi.Walkthrough;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.appdroid.hellokrushi.Activities.LoginActivity;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.google.firebase.auth.FirebaseAuth;
import com.kwabenaberko.openweathermaplib.model.common.Main;

import java.util.Locale;

public class Walkthrough3 extends AppCompatActivity {

    private Button next;
    private TextView back;
    String currentLanguage = "en", currentLang;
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
    String localeName;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_walkthrough3);

        next = findViewById(R.id.next);
        back = findViewById(R.id.back);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang","null");


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (FirebaseAuth.getInstance().getCurrentUser() != null){
                    Intent refresh = new Intent(Walkthrough3.this, MainActivity.class);
                    refresh.putExtra(currentLang, localeName);
                    startActivity(refresh);
                    finishAffinity();
                }else{
                    Intent intent = new Intent(Walkthrough3.this, LoginActivity.class);
                    intent.putExtra("key","");
                    intent.putExtra(currentLang, localeName);
                    startActivity(intent);
                }
            }
        });
    }
}