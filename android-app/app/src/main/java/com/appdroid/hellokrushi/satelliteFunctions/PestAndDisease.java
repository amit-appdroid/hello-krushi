package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.RetryPolicy;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.DiseaseModel;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.PestModel;
import com.appdroid.hellokrushi.satelliteFunctions.fragments.DiseaseFragment;
import com.appdroid.hellokrushi.satelliteFunctions.fragments.PestDiseaseListFragment;
import com.appdroid.hellokrushi.satelliteFunctions.fragments.PestFragment;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PestAndDisease extends AppCompatActivity {
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    FarmDetails farmDetails;

    String TAG = "PestAndDiseaseTAG";

    DiseaseFragment diseaseFragment;
    PestFragment pestFragment;

    Dialog progrssDialog;
    ImageView back;

    String localeName;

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
        localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        Log.d(TAG, "changeLocale: "+localeName);

        setContentView(R.layout.activity_peast_and_disease);
        back = findViewById(R.id.back);
        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tabs);

        progrssDialog = new Dialog(PestAndDisease.this);
        progrssDialog.setContentView(R.layout.progress_dialog);
        progrssDialog.setCancelable(true);
        progrssDialog.show();






        tabLayout = findViewById(R.id.tabs);

        // Setup the ViewPager2 with an adapter
        diseaseFragment = new DiseaseFragment();
        pestFragment = new PestFragment();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @Override
            public Fragment createFragment(int position) {
                if (position == 0) {
                   return diseaseFragment;/// Replace with your DiseaseFragment
                } else {
                  return   pestFragment;
                }
            }

            @Override
            public int getItemCount() {
                return 2; // Since we have two tabs
            }
        });

        // Link the TabLayout and the ViewPager2 together
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText("Disease");
            } else {
                tab.setText("Pest");
            }
        }).attach();

        viewPager.setOffscreenPageLimit(1);  // Load both tabs at start


        fetchData();
    }

    private void fetchData() {

        String url ;

        if (localeName.equals("en")){
             url = "https://micro.satyukt.com/cropadvisory/info?key="+getString(R.string.apiKey)+"&farm_id=" + farmDetails.getFarmId() + "&language=en";
        }else {
            url = "https://micro.satyukt.com/cropadvisory/info?key="+getString(R.string.apiKey)+"&farm_id=" + farmDetails.getFarmId() + "&language=mr";
        }


        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        List<DiseaseModel> diseases = new ArrayList<>();
                        List<PestModel> pests = new ArrayList<>();

                        Log.d(TAG, "fetchData: "+response);


                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);

                            // Check if it is a disease or pest based on available keys
                            if (jsonObject.has("Disease")) {
                                DiseaseModel disease = new DiseaseModel(
                                        jsonObject.optString("Affected_Part"),
                                        jsonObject.optString("Crop_name"),
                                        jsonObject.optString("Date"),
                                        jsonObject.optString("Disease"),
                                        null     ,
                                        jsonObject.optString("Mode_of_Spread"),
                                        jsonObject.optString("Pathogen"),
                                        jsonObject.optString("Solution"),
                                        jsonObject.optString("Stage_of_Infection"),
                                        jsonObject.optString("Symptoms")
                                );

                                if (jsonObject.has("Disease_img_url")){
                                    disease.setDiseaseImgUrl(jsonArrayToList(jsonObject.getJSONArray("Disease_img_url")));
                                }

                                diseases.add(disease);
                            } else if (jsonObject.has("Pest")) {
                                PestModel pest = new PestModel(
                                        jsonObject.optString("Affected_Part"),
                                        jsonObject.optString("Crop_name"),
                                        jsonObject.optString("Date"),
                                        jsonObject.optString("Pest"),
                                        null ,
                                        jsonObject.optString("Mode_of_Spread"),
                                        jsonObject.optString("Pathogen"),
                                        jsonObject.optString("Solution"),
                                        jsonObject.optString("Stage_of_Infection"),
                                        jsonObject.optString("Symptoms")
                                );
                                if (jsonObject.has("Pest_img_url")){
                                    pest.setPestImgUrl(jsonArrayToList(jsonObject.getJSONArray("Pest_img_url")));
                                }

                               // jsonArrayToList(jsonObject.getJSONArray("Pest_img_url"))

                                pests.add(pest);
                            }
                        }

                        // Update UI or notify adapters here with the lists
                        updateDiseaseUI(diseases);
                        updatePestUI(pests);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.d(TAG, "fetchData: "+e.getLocalizedMessage());
                    }
                },
                error -> {
                    Log.e("Volley", "Error: " + error.toString());
                    Log.d(TAG, "Volley:error "+error.getLocalizedMessage());
                }
        );
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }

    private List<String> jsonArrayToList(JSONArray jsonArray) throws JSONException {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            list.add(jsonArray.getString(i));
        }
        return list;
    }
    private void updateDiseaseUI(List<DiseaseModel> diseases) {
        Log.d(TAG, "updateDiseaseUI: "+diseases + " "+diseaseFragment);
        if (diseaseFragment != null && diseases != null) {
            diseaseFragment.updateDiseases(diseases);
            progrssDialog.dismiss();
        }
    }

    private void updatePestUI(List<PestModel> pests) {
        Log.d(TAG, "updateDiseaseUI: "+pests + " "+pestFragment);
        if (pestFragment != null && pests != null) {
            pestFragment.updatePests(pests);
            progrssDialog.dismiss();
        }
    }



}