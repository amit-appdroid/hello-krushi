package com.appdroid.hellokrushi.Bajarbhav;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.appdroid.hellokrushi.R;

import java.util.Locale;

public class BajarbhavCatList extends AppCompatActivity {

    ImageView back;
    TextView toolbarTitle;
    LinearLayout bajarSamitiCatList, khasgiSamitiCatList, thetKharediCatList;
    RelativeLayout shetmaalNihayBajar, bajarSamitiNihay, sJNihay, jSNihayu;
    RelativeLayout shetmaalNihayKhasgi, khasgiBajarNihay;
    RelativeLayout shetmaalNihayThetKharedi, thetBajarNihay;
    String cat;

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
        setContentView(R.layout.activity_bajarbhav_cat_list);

        cat = getIntent().getStringExtra("cat");

        back = findViewById(R.id.back);
        toolbarTitle = findViewById(R.id.toolbarTitle);
        bajarSamitiCatList = findViewById(R.id.bajarSamitiCatList);
        khasgiSamitiCatList = findViewById(R.id.khasgiSamitiCatList);
        thetKharediCatList = findViewById(R.id.thetKharediCatList);

        shetmaalNihayBajar = findViewById(R.id.shetmaalNihayBajar);
        bajarSamitiNihay = findViewById(R.id.bsNihayBajar);
        sJNihay = findViewById(R.id.sjNihayBajar);
        jSNihayu = findViewById(R.id.jsNihayBajar);
        shetmaalNihayKhasgi = findViewById(R.id.shetmaalNihaykhasgi);
        khasgiBajarNihay = findViewById(R.id.bsNihaykhasgi);
        shetmaalNihayThetKharedi = findViewById(R.id.shetmaalNihayTK);
        thetBajarNihay = findViewById(R.id.tKNihay);

        if (cat.equals("bajarsamiti")){
            toolbarTitle.setText("APMC's");
            bajarSamitiCatList.setVisibility(View.VISIBLE);
            khasgiSamitiCatList.setVisibility(View.GONE);
            thetKharediCatList.setVisibility(View.GONE);
        }else if (cat.equals("khasgisamiti")){
            toolbarTitle.setText("Private Market");
            bajarSamitiCatList.setVisibility(View.GONE);
            khasgiSamitiCatList.setVisibility(View.VISIBLE);
            thetKharediCatList.setVisibility(View.GONE);
        }else if (cat.equals("thetVikri")){
            toolbarTitle.setText("Direct Market");
            bajarSamitiCatList.setVisibility(View.GONE);
            khasgiSamitiCatList.setVisibility(View.GONE);
            thetKharediCatList.setVisibility(View.VISIBLE);
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        shetmaalNihayBajar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","shetmaalNihayBajar");
                i.putExtra("text","कृपया शेतमाल निवडा");
                startActivity(i);
            }
        });

        bajarSamitiNihay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","bajarSamitiNihay");
                i.putExtra("text","कृपया बाजार समिती निवडा");
                startActivity(i);
            }
        });


        sJNihay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","shetmalJilhaNihay");
                i.putExtra("text","कृपया शेतमाल निवडा");
                startActivity(i);
            }
        });

        jSNihayu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","JilhaShetmalNihay");
                i.putExtra("text","कृपया जिल्हा निवडा");
                startActivity(i);
            }
        });

        shetmaalNihayKhasgi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","shetmaalNihayKhasgi");
                i.putExtra("text","कृपया शेतमाल निवडा");
                startActivity(i);
            }
        });

        khasgiBajarNihay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","khasgiBajarSamitiNihay");
                i.putExtra("text","कृपया खाजगी बाजार निवडा");
                startActivity(i);
            }
        });


        shetmaalNihayThetKharedi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","shetmaalNihayThetKharedi");
                i.putExtra("text","कृपया शेतमाल निवडा");
                startActivity(i);
            }
        });

        thetBajarNihay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(BajarbhavCatList.this, SelectBajarBhavPik.class);
                i.putExtra("cat","ThetKharediThetBajarNihay");
                i.putExtra("text","कृपया परवाना धारक निवडा");
                startActivity(i);
            }
        });

    }
}