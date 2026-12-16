package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.DistrictAdepter;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SaatBaara extends AppCompatActivity {

    private static final String TAG = "SaatBaarAppCompatActivitya";

    Button btn;
    List<TalukaHolder> talukaHolders;

    RecyclerView recyclerView;
    List<DistrictHolder> listOfDistricts;
    DistrictAdepter adepter;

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

        setContentView(R.layout.activity_saat_baara);
        btn = findViewById(R.id.btn);
        talukaHolders = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listOfDistricts = new ArrayList<>();
     //   getDisrictsList();



        btn.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {

            talukaHolders.clear();
            JSONObject jsonBody = new JSONObject();
            try {
                jsonBody.put("id", "35");
            } catch (JSONException e) {
                e.printStackTrace();
            }



            String link = "https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx/getTalukas";
            JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
                @SuppressLint("LongLogTag")
                @Override
                public void onResponse(JSONObject json) {




                    try {
                        String c = json.getString("d");
                        JSONArray jArray = new JSONArray(c);

                        for (int i = 0;i<jArray.length();i++){
                            JSONObject  jsonObject = jArray.getJSONObject(i);

                            String dtName = jsonObject.getString("dtname");
                            int talukaCode =  jsonObject.getInt("talukacode");
                            TalukaHolder talukaHolder = new TalukaHolder();
                            talukaHolder.setTalukacode(talukaCode);
                            talukaHolder.setDtname(dtName);
                            talukaHolders.add(talukaHolder);
                        }
                        Toast.makeText(SaatBaara.this, ""+talukaHolders.size(), Toast.LENGTH_SHORT).show();

                        uploadListToFirebase(talukaHolders);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.d(TAG, "onResponse: error "+e.getLocalizedMessage());
                    }


                    // Log.d(TAG, "JsonObjectRequest: "+response.toString());
                }
            }, new Response.ErrorListener() {
                @SuppressLint("LongLogTag")
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                }


            }){
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String,String> params = new HashMap<String, String>();
                    params.put("Content-Type","application/json; charset=utf-8");
                    return params;
                }
            };


            RequestQueue queue = Volley.newRequestQueue(SaatBaara.this);
            queue.add(jsonObjectRequest);

        }
    });


    }

   /* private void getDisrictsList() {
        CollectionReference firebaseFirestore = FirebaseFirestore.getInstance().collection("SaatBara").document("nashik")
                .collection("District");
        firebaseFirestore.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot: queryDocumentSnapshots.getDocuments()){
                    DistrictHolder districtHolder= documentSnapshot.toObject(DistrictHolder.class);
                    districtHolder.setDocID(documentSnapshot.getId());
                    listOfDistricts.add(districtHolder);
                }
                adepter = new DistrictAdepter(SaatBaara.this,listOfDistricts);
                recyclerView.setAdapter(adepter);
            }
        });
    }*/

     /*btn.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {

            talukaHolders.clear();
            JSONObject jsonBody = new JSONObject();
            try {
                jsonBody.put("id", "14");
            } catch (JSONException e) {
                e.printStackTrace();
            }



            String link = "https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx/getTalukas";
            JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
                @SuppressLint("LongLogTag")
                @Override
                public void onResponse(JSONObject json) {




                    try {
                        String c = json.getString("d");
                        JSONArray jArray = new JSONArray(c);

                        for (int i = 0;i<jArray.length();i++){
                            JSONObject  jsonObject = jArray.getJSONObject(i);

                            String dtName = jsonObject.getString("dtname");
                            int talukaCode =  jsonObject.getInt("talukacode");
                            TalukaHolder talukaHolder = new TalukaHolder();
                            talukaHolder.setTalukacode(talukaCode);
                            talukaHolder.setDtname(dtName);
                            talukaHolders.add(talukaHolder);
                        }
                        Toast.makeText(SaatBaara.this, ""+talukaHolders.size(), Toast.LENGTH_SHORT).show();

                        uploadListToFirebase(talukaHolders);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.d(TAG, "onResponse: error "+e.getLocalizedMessage());
                    }


                    // Log.d(TAG, "JsonObjectRequest: "+response.toString());
                }
            }, new Response.ErrorListener() {
                @SuppressLint("LongLogTag")
                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                }


            }){
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String,String> params = new HashMap<String, String>();
                    params.put("Content-Type","application/json; charset=utf-8");
                    return params;
                }
            };


            RequestQueue queue = Volley.newRequestQueue(SaatBaara.this);
            queue.add(jsonObjectRequest);

        }
    });*/  /// upload talukas


    private void uploadListToFirebase(List<TalukaHolder> list) {
        CollectionReference firebaseFirestore =  FirebaseFirestore.getInstance().collection("SaatBara").document("pune")
                .collection("District").document("sangli").collection("Talukas");

        for (TalukaHolder talukaHolder : list){
            firebaseFirestore.add(talukaHolder).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                @SuppressLint("LongLogTag")
                @Override
                public void onComplete(@NonNull Task<DocumentReference> task) {
                    if (task.isSuccessful()) {
                       Log.d(TAG, "uploadListToFirebase: "+talukaHolder.getDtname());
                    }
                }
            });
        }
    }
}