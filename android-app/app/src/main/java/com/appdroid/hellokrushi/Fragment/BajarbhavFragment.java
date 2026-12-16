package com.appdroid.hellokrushi.Fragment;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.appdroid.hellokrushi.Activities.Mahabhumilekh;
import com.appdroid.hellokrushi.Bajarbhav.BajarbhavCatList;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.VibhagList;
import com.appdroid.hellokrushi.R;

import java.util.Locale;

public class BajarbhavFragment extends Fragment {

    RelativeLayout bajarSamiti, khajgiSamiti, thetVikri;

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getContext().getResources().updateConfiguration(config, getContext().getResources().getDisplayMetrics());
    }

    SharedPreferences sharedPreferences;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        sharedPreferences = getContext().getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        View view = inflater.inflate(R.layout.fragment_bajarbhav, container, false);

        bajarSamiti = view.findViewById(R.id.bajarSamiti);
        khajgiSamiti = view.findViewById(R.id.khajgiSamiti);
        thetVikri = view.findViewById(R.id.thetVikri);

        bajarSamiti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), BajarbhavCatList.class);
                i.putExtra("cat","bajarsamiti");
                startActivity(i);
            }
        });

        khajgiSamiti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), BajarbhavCatList.class);
                i.putExtra("cat","khasgisamiti");
                startActivity(i);
            }
        });

        thetVikri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getContext(), BajarbhavCatList.class);
                i.putExtra("cat","thetVikri");
                startActivity(i);
            }
        });

        return view;
    }
}