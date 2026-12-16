package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Header;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.EightAAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.PersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.EightAPersonHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ListOfPersonsOfVillage extends AppCompatActivity {

    private static final String TAG = "ListOfPersonsOfVillage";
    RecyclerView recyclerView;

    List<SaatBaaraHolderPerson> list;
    List<EightAPersonHolder> eightAPersonHoldersList;

    PersonsAdepter personsAdepter;
    EightAAdepter eightAAdepter;
    String websiteCookie;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    VillageHolder villageHolder;

    String itsA;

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

        setContentView(R.layout.activity_list_of_persons_of_village);

        Intent intent = getIntent();

        itsA = getIntent().getStringExtra("itsA");

        if (itsA.equals("7/12List")){
            list = (List<SaatBaaraHolderPerson>) getIntent().getSerializableExtra("list");
        }else {
            eightAPersonHoldersList =  (List<EightAPersonHolder>) getIntent().getSerializableExtra("list");
        }


        websiteCookie = getIntent().getStringExtra("cookie");
        vibhagHolder = (VibhagHolder) intent.getSerializableExtra("vibhagHolder");
        districtHolder = (DistrictHolder) intent.getSerializableExtra("districtHolder");
        talukaHolder = (TalukaHolder) intent.getSerializableExtra("talukaHolder");
        villageHolder = (VillageHolder) intent.getSerializableExtra("villageHolder");




        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        if (itsA.equals("7/12List")){
            personsAdepter = new PersonsAdepter(ListOfPersonsOfVillage.this,list,websiteCookie,vibhagHolder,districtHolder,talukaHolder,villageHolder);
            recyclerView.setAdapter(personsAdepter);
        }else {
            eightAAdepter = new EightAAdepter(ListOfPersonsOfVillage.this,eightAPersonHoldersList,websiteCookie,vibhagHolder,districtHolder,talukaHolder,villageHolder);
            recyclerView.setAdapter(eightAAdepter);
        }





        //    list  = new ArrayList<>();
        //getListOfUtaraHolders(villageHolder);
    }

/*    public void getListOfUtaraHolders(VillageHolder villageHolder) {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("ptxt","patil");
            jsonBody.put("vid","270300070022150000");
            jsonBody.put("opt","712ln");
            jsonBody.put("did","3");
            jsonBody.put("tid","7");
        } catch (JSONException e) {
            e.printStackTrace();
        }



        String link = "https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx/getSnames";
        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {

                try {
                    String c = json.getString("d");
                    JSONArray jArray = new JSONArray(c);

                    for (int i = 0;i<jArray.length();i++){
                        JSONObject  jsonObject = jArray.getJSONObject(i);
                        String fullname = jsonObject.getString("fullname");
                        String khata_no = jsonObject.getString("khata_no");
                        String surveypins = jsonObject.getString("surveypins");

                        Log.d(TAG, "onResponse: "+fullname);


                        SaatBaaraHolderPerson saatBaaraHolderPerson = new SaatBaaraHolderPerson();
                        saatBaaraHolderPerson.setFullname(fullname);
                        saatBaaraHolderPerson.setKhata_no(khata_no);
                        saatBaaraHolderPerson.setSurveypins(surveypins);

                        list.add(saatBaaraHolderPerson);
                    }
                    personsAdepter = new PersonsAdepter(ListOfPersonsOfVillage.this,list,websiteCookie);
                    recyclerView.setAdapter(personsAdepter);

                    Log.d(TAG, "onResponseJsonObjectRequest: "+list.size());


                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.d(TAG, "JSONException: "+e.getLocalizedMessage());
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
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                List<String> list = new ArrayList<>();
                for (Header header : response.allHeaders){
                    //  Log.d(TAG, "parseNetworkResponse: "+header.getValue());
                    if (header.getName().equals("Set-Cookie")){
                        Log.d(TAG, "parseNetworkResponse: "+header.getValue());
                        String  s = header.getValue().replaceAll(" path=/;","");
                        s = s.replace("path=/","");
                        s= s.replace("secure; HttpOnly; SameSite=Lax","");

                        list.add(s);
                    }

                }
                 websiteCookie = list.get(0)+""+list.get(1).replace(";","").replace(" ","");
                Log.d("parseNetworkResponse", "parseNetworkResponse: "+websiteCookie);

                return super.parseNetworkResponse(response);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();
                params.put("Content-Type","application/json; charset=utf-8");
                return params;
            }
        };


        RequestQueue queue = Volley.newRequestQueue(ListOfPersonsOfVillage.this);
        queue.add(jsonObjectRequest);

    }*/
}