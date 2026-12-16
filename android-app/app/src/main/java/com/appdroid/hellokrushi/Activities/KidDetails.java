package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.appdroid.hellokrushi.Holder.KidHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
import com.bumptech.glide.Glide;

import java.util.Locale;

public class KidDetails extends AppCompatActivity {

    LinearLayout redirectLayout;
    TextView pestName, pesticide, prevention;
    ImageView pestImage, back;
    KidHolder kidHolder;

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
        setContentView(R.layout.activity_kid_details);

        kidHolder = (KidHolder) getIntent().getSerializableExtra("kid");

        back = findViewById(R.id.back);
        redirectLayout = findViewById(R.id.redirectLayout);
        pesticide = findViewById(R.id.pesticides);
        pestName = findViewById(R.id.pestName);
        prevention = findViewById(R.id.prevention);
        pestImage = findViewById(R.id.pestImage);

        pestName.setText(kidHolder.getPestName());
        pesticide.setText(Html.fromHtml(kidHolder.getPesticides()));
        prevention.setText(Html.fromHtml(kidHolder.getPrevention()));

        Glide.with(KidDetails.this).load(kidHolder.getPestImage()).into(pestImage);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        redirectLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(KidDetails.this, NewSatelliteService.class));
            }
        });
    }
}