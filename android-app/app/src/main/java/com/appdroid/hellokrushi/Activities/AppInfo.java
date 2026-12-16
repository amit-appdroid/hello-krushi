package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.TextView;

//import com.appdroid.hellokrushi.BuildConfig;
import com.appdroid.hellokrushi.BuildConfig;
import com.appdroid.hellokrushi.R;

import java.util.Locale;

public class AppInfo extends AppCompatActivity {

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

    TextView title_about;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_app_info);

        title_about = findViewById(R.id.title_about);

        title_about.setText(BuildConfig.VERSION_NAME);
    }
}