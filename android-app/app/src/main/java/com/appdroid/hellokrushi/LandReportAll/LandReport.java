package com.appdroid.hellokrushi.LandReportAll;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LandReport extends AppCompatActivity implements PaymentResultListener {

    private Spinner mSpinner,spinner_for_talukas,spinner_for_villages,spinner_for_Get_SurveyNo;
    String selectedDistrict,selectedTaluka,selectedVillage,selectedSurveyNo,V_survey_Centroid;
    Button showMap,viewReport;
    private RequestQueue mRequestQueue;

    Checkout checkout;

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

        setContentView(R.layout.activity_land_report);

        checkout = new Checkout();
        mRequestQueue = Volley.newRequestQueue(this);
        mSpinner = findViewById(R.id.spinner_options);

        spinner_for_talukas = findViewById(R.id.spinner_for_talukas);
        spinner_for_villages = findViewById(R.id.spinner_for_villages);
        spinner_for_Get_SurveyNo = findViewById(R.id.spinner_for_Get_SurveyNo);

        showMap = findViewById(R.id.showMap);
        viewReport = findViewById(R.id.viewReport);

        getDistrictData();


        mSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedDistrict = adapterView.getItemAtPosition(i).toString();

                if (!selectedDistrict.equals("Select")){
                    getTaluasList(selectedDistrict);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spinner_for_talukas.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedTaluka = adapterView.getItemAtPosition(i).toString();
                if (!selectedTaluka.equals("Select")){
                    getVillagesList(selectedTaluka);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        spinner_for_villages.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedVillage = adapterView.getItemAtPosition(i).toString();
                if (!selectedVillage.equals("Select")){
                    getSurveyNo(selectedVillage);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        spinner_for_Get_SurveyNo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedSurveyNo = adapterView.getItemAtPosition(i).toString();
                if (!selectedSurveyNo.equals("Select")){
                    showMap.setEnabled(true);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        showMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Checkout.preload(LandReport.this);
                checkout.setKeyID("rzp_test_EMgsLUq2SffIBN");

                try {
                    JSONObject options = new JSONObject();

                    options.put("name","मी चित्रकार");
                    options.put("description", "Payment For by ");
                    options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.jpg");

                    options.put("theme.color", "#3399cc");
                    options.put("currency", "INR");
                    options.put("amount", 10*100);//pass amount in currency subunits

                    JSONObject preFill = new JSONObject();
                    preFill.put("email","");
                    preFill.put("contact","8788343984");

                    options.put("prefill", preFill);

                    checkout.open( LandReport.this, options);

                } catch(Exception e) {
                    Log.e("TAG", "Error in starting Razorpay Checkout", e);
                }


            }
        });


        viewReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LandReport.this,MyReports.class));
            }
        });
    }




    private void getDistrictData() {
        String url = "https://www.realmaps.co.in/Retail/Home/Get_District";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        String modifiedString = StringUtils.substringBetween(response.trim(),"[","]");
                        setDataToSpinner(modifiedString);
                    }
                },
                new Response.ErrorListener() {
                    @SuppressLint("LongLogTag")
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle the error here

                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("state", "Maharashtra");
                return params;
            }
        };

        mRequestQueue.add(stringRequest);

    }

    @SuppressLint("LongLogTag")
    private void setDataToSpinner(String response) {
        List<String> dataList = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray("["+response+"]");
            dataList.add("Select");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject data = jsonArray.getJSONObject(i);
                dataList.add(data.getString("Text"));
            }

            //saveDistrictsList(dataList);


            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dataList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            mSpinner.setAdapter(adapter);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void getTaluasList(String selectedDistrict) {
        String url = "https://www.realmaps.co.in/Retail/Home/Get_Taluka?";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        String modifiedString = StringUtils.substringBetween(response.trim(),"[","]");
                        setDataToTalukaSpinner(modifiedString);
                    }
                },
                new Response.ErrorListener() {
                    @SuppressLint("LongLogTag")
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle the error here

                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("district",selectedDistrict );
                return params;
            }
        };

        mRequestQueue.add(stringRequest);
    }

    @SuppressLint("LongLogTag")
    private void setDataToTalukaSpinner(String modifiedString) {
        List<String> dataList = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray("["+modifiedString+"]");

            dataList.add("Select");
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject data = jsonArray.getJSONObject(i);
                dataList.add(data.getString("Text"));
            }



            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dataList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner_for_talukas.setAdapter(adapter);

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    private void getVillagesList(String selectedTaluka) {
        String url = "https://www.realmaps.co.in/Retail/Home/Get_Village?";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        String modifiedString = StringUtils.substringBetween(response.trim(),"[","]");
                        setDataToVillageSpinner(modifiedString);
                    }
                },
                new Response.ErrorListener() {
                    @SuppressLint("LongLogTag")
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("district",selectedDistrict );
                params.put("taluka",selectedTaluka);
                return params;
            }
        };

        mRequestQueue.add(stringRequest);
    }


    @SuppressLint("LongLogTag")
    private void setDataToVillageSpinner(String modifiedString) {
        List<String> dataList = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray("["+modifiedString+"]");
            dataList.add("Select");
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject data = jsonArray.getJSONObject(i);
                dataList.add(data.getString("Text"));
            }

            //   saveList(dataList);

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dataList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner_for_villages.setAdapter(adapter);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void getSurveyNo(String selectedVillage) {
        String url = "https://www.realmaps.co.in/Retail/Home/Get_SurveyNo?";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        String modifiedString = StringUtils.substringBetween(response.trim(),"[","]");
                        setDataToSurveyNoSpinner(modifiedString);
                    }
                },
                new Response.ErrorListener() {
                    @SuppressLint("LongLogTag")
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("district",selectedDistrict );
                params.put("taluka",selectedTaluka);
                params.put("village",selectedVillage);
                return params;
            }
        };

        mRequestQueue.add(stringRequest);
    }


    @SuppressLint("LongLogTag")
    private void setDataToSurveyNoSpinner(String modifiedString) {

        List<String> dataList = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray("["+modifiedString+"]");
            dataList.add("Select");
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject data = jsonArray.getJSONObject(i);
                dataList.add(data.getString("Text"));
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dataList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner_for_Get_SurveyNo.setAdapter(adapter);


        } catch (JSONException e) {
            e.printStackTrace();
        }

    }


    @Override
    public void onPaymentSuccess(String s) {
        Toast.makeText(this, "Payment Success..!", Toast.LENGTH_SHORT).show();

        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        hashMap.put("district",selectedDistrict);
        hashMap.put("taluka",selectedTaluka);
        hashMap.put("village",selectedVillage);
        hashMap.put("sno",selectedSurveyNo);
        hashMap.put("date",new Timestamp(new Date()));
        hashMap.put("completion",false);

        CollectionReference firebaseFirestore = FirebaseFirestore.getInstance().collection("ReportData");

        firebaseFirestore.add(hashMap).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                    if (task.isSuccessful()){
                        Toast.makeText(LandReport.this, "Your report will be available within 15 min.!", Toast.LENGTH_SHORT).show();
                    }
            }
        });



    }

    @Override
    public void onPaymentError(int i, String s) {
        Toast.makeText(this, "Payment Failed..!", Toast.LENGTH_SHORT).show();
    }
}