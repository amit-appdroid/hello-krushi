package com.appdroid.hellokrushi.Bajarbhav;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Adapter.PikAdapter;
import com.appdroid.hellokrushi.Adapter.PikeAdepterForBajarbhav;
import com.appdroid.hellokrushi.Holder.PikeHolderForBajarBhav;
import com.appdroid.hellokrushi.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SelectBajarBhavPik extends AppCompatActivity {

    RecyclerView recyclerView;
    ImageView back;
    ArrayList<String> mylist;

    private String TAG = "SelectBajarBhavPikAAAAAA";
    List<PikeHolderForBajarBhav> list;
    PikeAdepterForBajarbhav pikAdapter;
    String flag,text;

    TextView txt;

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

        setContentView(R.layout.activity_select_bajar_bhav_pik);

        back = findViewById(R.id.back);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();

        flag = getIntent().getStringExtra("cat");
        text = getIntent().getStringExtra("text");
        txt = findViewById(R.id.txt);

        txt.setText(text);

        try {

            JSONArray jsonArray = new JSONArray(loadJsonFromAsset());

            for (int i = 0;i<jsonArray.length();i++){

                JSONObject jsonObject = jsonArray.getJSONObject(i);
                PikeHolderForBajarBhav pikeHolderForBajarBhav = new PikeHolderForBajarBhav();
                pikeHolderForBajarBhav.setPikeName(jsonObject.getString("name"));
                pikeHolderForBajarBhav.setValue(jsonObject.getString("value"));
                list.add(pikeHolderForBajarBhav);

            }
            pikAdapter = new PikeAdepterForBajarbhav(list,SelectBajarBhavPik.this,flag);
            recyclerView.setAdapter(pikAdapter);
            pikAdapter.notifyDataSetChanged();
        }catch (Exception e){

        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

    }

    private String  loadJsonFromAsset() {
        String json = null;
        try {
            InputStream inputStream = null;
            if (flag.equals("bajarSamitiNihay")){

                inputStream = getAssets().open("bajar_samiti_list.json");

            }else if (flag.equals("shetmaalNihayBajar") || flag.equals("shetmalJilhaNihay")){
                 inputStream = getAssets().open("PikNameList.json");
            }else if (flag.equals("JilhaShetmalNihay")){
                inputStream = getAssets().open("jilha_shetmal_nihay_list.json");
            }else if (flag.equals("shetmaalNihayKhasgi")){
                inputStream = getAssets().open("khajgi_bajar_shetmal_nihay.json");
            }else if (flag.equals("khasgiBajarSamitiNihay")){
                inputStream = getAssets().open("khajgi_bajar_list.json");
            }else if (flag.equals("shetmaalNihayThetKharedi")){
                inputStream = getAssets().open("thet_kharedi_shetmal_nihay.json");
            }else if (flag.equals("ThetKharediThetBajarNihay")){
                inputStream = getAssets().open("thet_shetkari_shet_bajar_nihay.json");
            }

            int size = inputStream.available();
            byte[] buBytes = new byte[size];
            inputStream.read(buBytes);
            inputStream.close();
            json = new String(buBytes,"UTF-8");
        }catch (Exception e){
            Log.d(TAG, "loadJsonFromAsset: "+e.getLocalizedMessage());
            return null;
        }
        return json;

    }

}