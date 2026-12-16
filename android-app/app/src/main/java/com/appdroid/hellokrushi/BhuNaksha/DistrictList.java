package com.appdroid.hellokrushi.BhuNaksha;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.appdroid.hellokrushi.Adapter.PikeAdepterForBajarbhav;
import com.appdroid.hellokrushi.Bajarbhav.SelectBajarBhavPik;

import com.appdroid.hellokrushi.BhuNaksha.Holders.DistrictHolder;
import com.appdroid.hellokrushi.Holder.PikeHolderForBajarBhav;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.ml.vision.FirebaseVision;
import com.google.firebase.ml.vision.common.FirebaseVisionImage;
import com.google.firebase.ml.vision.common.FirebaseVisionImageMetadata;
import com.google.firebase.ml.vision.text.FirebaseVisionText;
import com.google.firebase.ml.vision.text.FirebaseVisionTextRecognizer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DistrictList extends AppCompatActivity {
    private String TAG = "DistrictListAAAA";
    RecyclerView recyclerView;
    List<DistrictHolder> list;
    DistrictAdepterForBhuNaksha districtAdepterForBhuNaksha;

    DistrictAdepterForUrbanInBhuNaksha districtAdepterForUrbanInBhuNaksha;

    RadioButton gramin,shahri;
    RadioGroup radioGroup;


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

        setContentView(R.layout.activity_district_list);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();

        gramin = findViewById(R.id.gramin);
        shahri = findViewById(R.id.shahri);
        radioGroup = findViewById(R.id.radioGroup);


        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.gramin:
                        getDistrictListForRular();
                        break;
                    case R.id.shahri:
                        getDistrictListForUrban();
                         break;

                }
            }
        });

        getDistrictListForRular();


    }





    private void getDistrictListForUrban() {
        list.clear();
        try {

            JSONArray jsonArray = new JSONArray(loadJsonFromAsset("urban"));

            for (int i = 0;i<jsonArray.length();i++){

                JSONObject jsonObject = jsonArray.getJSONObject(i);
                DistrictHolder districtHolder = new DistrictHolder();
                districtHolder.setDistrictName(jsonObject.getString("name"));
                districtHolder.setValue(jsonObject.getString("value"));
                list.add(districtHolder);

            }
            districtAdepterForUrbanInBhuNaksha = new DistrictAdepterForUrbanInBhuNaksha(list, DistrictList.this,"U");
            recyclerView.setAdapter(districtAdepterForUrbanInBhuNaksha);
            districtAdepterForUrbanInBhuNaksha.notifyDataSetChanged();
        }catch (Exception e){

        }
    }

    private void getDistrictListForRular() {
        list.clear();
        try {

            JSONArray jsonArray = new JSONArray(loadJsonFromAsset("rural"));

            for (int i = 0;i<jsonArray.length();i++){

                JSONObject jsonObject = jsonArray.getJSONObject(i);
                DistrictHolder districtHolder = new DistrictHolder();
                districtHolder.setDistrictName(jsonObject.getString("name"));
                districtHolder.setValue(jsonObject.getString("value"));
                list.add(districtHolder);

            }
            districtAdepterForBhuNaksha = new DistrictAdepterForBhuNaksha(list, DistrictList.this,"R");
            recyclerView.setAdapter(districtAdepterForBhuNaksha);
            districtAdepterForBhuNaksha.notifyDataSetChanged();
        }catch (Exception e){

        }
    }

    private String  loadJsonFromAsset(String flag) {
        String json = null;
        try {
            InputStream inputStream = null;

            if (flag.equals("rural")){
                inputStream = getAssets().open("district_list_for_bhunaksha.json");
            }else {
                inputStream = getAssets().open("urben_district_list_for_bhunaksha.json");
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