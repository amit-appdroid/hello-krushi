package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ProgressBar;

import com.appdroid.hellokrushi.R;

import java.util.Locale;

public class PrivacyPolicy extends AppCompatActivity {

    private WebView policyWebView;
    ProgressBar pd;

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

        setContentView(R.layout.activity_privacy_policy);
        policyWebView = (WebView)findViewById(R.id.policyWebView);
        pd = findViewById(R.id.pro);

        policyWebView.setVisibility(View.GONE);
        pd.setVisibility(View.VISIBLE);
        WebSettings webSettings=policyWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        policyWebView.loadUrl("https://app.hellokrushi.com/privacy-policy/");

        Handler handler=new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                policyWebView.setVisibility(View.VISIBLE);
                pd.setVisibility(View.GONE);
            }
        },1500);
    }
}