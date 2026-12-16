package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.appdroid.hellokrushi.Bajarbhav.BajarbhavCatList;
import com.appdroid.hellokrushi.R;

import java.util.Locale;

public class BajarBhavActivity extends AppCompatActivity {

    RelativeLayout bajarSamiti, khajgiSamiti, thetVikri;
    ImageView back;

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
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);



        setContentView(R.layout.activity_bajar_bhav2);

        bajarSamiti = findViewById(R.id.bajarSamiti);
        khajgiSamiti = findViewById(R.id.khajgiSamiti);
        thetVikri = findViewById(R.id.thetVikri);
        back = findViewById(R.id.back);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        bajarSamiti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarBhavActivity.this, BajarbhavCatList.class);
                i.putExtra("cat","bajarsamiti");
                startActivity(i);
            }
        });

        khajgiSamiti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarBhavActivity.this, BajarbhavCatList.class);
                i.putExtra("cat","khasgisamiti");
                startActivity(i);
            }
        });

        thetVikri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarBhavActivity.this, BajarbhavCatList.class);
                i.putExtra("cat","thetVikri");
                startActivity(i);
            }
        });


    }
}