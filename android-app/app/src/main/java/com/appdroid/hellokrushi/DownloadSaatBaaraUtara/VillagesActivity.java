package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.VillagesAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VillagesActivity extends AppCompatActivity {
    private static final String TAG = "VillagesActivityAAA";
    RecyclerView recyclerView;
    List<VillageHolder> list;
    VillagesAdepter villagesAdepter;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;

    TextView vibaag,jilha,taluka;
    Dialog progressDialog;
    List<VillageHolder> listToUpload;
    ImageView back;
    Button uploadBTN;

    public static Boolean isScrollingForNew = true;
    public static int previoustotal= 0;
    int page =1;
    int currentItems, totalItems,scrollOutItems;
    boolean nowFistTimeScrolling = true;

    LottieAnimationView progressBarBottom;
    Query nextQuery;
    DocumentSnapshot lastVisible;
    int limit = 15;
    private boolean isLastItemReached = false;

    LinearLayoutManager manager;
    NestedScrollView nestedScrollView;
    public static Boolean isScrolling = true;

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

        setContentView(R.layout.activity_villages);
        back = findViewById(R.id.back);
        nestedScrollView = findViewById(R.id.scrollView);
        progressBarBottom = findViewById(R.id.progressBarBottom);

        previoustotal = 0;
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);

        vibaag = findViewById(R.id.vibaag);
        jilha = findViewById(R.id.jilha);
        taluka = findViewById(R.id.taluka);
        uploadBTN = findViewById(R.id.uploadBTN);
        vibhagHolder = (VibhagHolder) getIntent().getSerializableExtra("vibhagHolder");
        talukaHolder = (TalukaHolder) getIntent().getSerializableExtra("talukaHolder");
        districtHolder= (DistrictHolder) getIntent().getSerializableExtra("districtHolder");

        vibaag.setText(vibhagHolder.getName());
        jilha.setText(districtHolder.getName());
        taluka.setText(talukaHolder.getDtname());

        manager = new LinearLayoutManager(this);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(manager);
        list = new ArrayList<>();
        listToUpload = new ArrayList<>();



        progressDialog.show();


        villagesAdepter = new VillagesAdepter(VillagesActivity.this,list,districtHolder,vibhagHolder,talukaHolder);
        recyclerView.setAdapter(villagesAdepter);
        getList();

       // getVillagesFromAPI();

        uploadBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                uploadListToFirebase(listToUpload);
            }
        });



        nestedScrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                View view = (View) nestedScrollView.getChildAt(nestedScrollView.getChildCount() - 1);
                int diff = (view.getBottom() - (nestedScrollView.getHeight() + nestedScrollView.getScrollY()));
                if (diff == 0) {

                    currentItems = manager.getChildCount();
                    totalItems = manager.getItemCount();
                    scrollOutItems = manager.findFirstVisibleItemPosition();

                    if (isScrolling) {
                        if (totalItems > previoustotal) {
                            previoustotal = totalItems;
                            page++;
                            isScrolling = false;
                        }
                    }

                    if (!isScrolling && (currentItems+scrollOutItems) == totalItems){

                        progressBarBottom.setVisibility(View.VISIBLE);

                        isScrolling = true;

                        nextQuery =  FirebaseFirestore.getInstance().collection("SaatBara").document(vibhagHolder.getDocID())
                                .collection("District").document(districtHolder.getDocID()).collection("Talukas").document(talukaHolder.getDocID())
                                .collection("Villages").orderBy("village_name").startAfter(lastVisible).limit(limit);;

                        featchData(nextQuery);

                    }
                }
            }
        });

    }

    private void featchData(Query nextQuery) {


        nextQuery.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    VillageHolder villageHolder =   documentSnapshot.toObject(VillageHolder.class);
                    villageHolder.setDocId(documentSnapshot.getId());
                    list.add(villageHolder);
                }

                if (queryDocumentSnapshots.getDocuments().size() != 0){
                    lastVisible =queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.getDocuments().size() - 1);
                    if (queryDocumentSnapshots.getDocuments().size() < limit) {
                        isLastItemReached = true;
                    }
                }else {

                }

                villagesAdepter.notifyDataSetChanged();
                progressBarBottom.setVisibility(View.GONE);

            }
        });


    }

    private void getVillagesFromAPI() {
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("did", districtHolder.getId());
            jsonBody.put("tid", talukaHolder.getTalukacode());
        } catch (JSONException e) {
            e.printStackTrace();
        }



        String link = "https://bhulekh.mahabhumi.gov.in/Konkan/Home.aspx/getVillages";
        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {

                try {
                    String c = json.getString("d");
                    JSONArray jArray = new JSONArray(c);

                    for (int i = 0;i<jArray.length();i++){
                        JSONObject  jsonObject = jArray.getJSONObject(i);
                        VillageHolder villageHolder = new VillageHolder();
                        villageHolder.setVillage_name(jsonObject.getString("village_name"));
                        villageHolder.setCcode(jsonObject.getString("ccode"));
                        listToUpload.add(villageHolder);
                        Log.d(TAG, "onResponse: "+jsonObject);
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            uploadBTN.setVisibility(View.VISIBLE);
                        }
                    });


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


        RequestQueue queue = Volley.newRequestQueue(VillagesActivity.this);
        queue.add(jsonObjectRequest);

    }

    private void getList() {

        Query query =  FirebaseFirestore.getInstance().collection("SaatBara").document(vibhagHolder.getDocID())
                .collection("District").document(districtHolder.getDocID()).collection("Talukas").document(talukaHolder.getDocID())
                        .collection("Villages").orderBy("village_name").limit(limit);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    VillageHolder villageHolder =   documentSnapshot.toObject(VillageHolder.class);
                    villageHolder.setDocId(documentSnapshot.getId());
                    list.add(villageHolder);
                }

                villagesAdepter = new VillagesAdepter(VillagesActivity.this,list,districtHolder,vibhagHolder,talukaHolder);
                recyclerView.setAdapter(villagesAdepter);
                villagesAdepter.notifyDataSetChanged();


                if (queryDocumentSnapshots.getDocuments().size()>0){
                    lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                }

                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        recyclerView.setVisibility(View.VISIBLE);
                        progressDialog.dismiss();
                    }
                }, 2000);

            }
        });
    }

    private void uploadListToFirebase(List<VillageHolder> list) {
        CollectionReference firebaseFirestore =  FirebaseFirestore.getInstance().collection("SaatBara").document(vibhagHolder.getDocID())
                .collection("District").document(districtHolder.getDocID()).collection("Talukas").document(talukaHolder.getDocID())
                .collection("Villages");

        for (VillageHolder villageHolder : list){
            firebaseFirestore.add(villageHolder).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                @SuppressLint("LongLogTag")
                @Override
                public void onComplete(@NonNull Task<DocumentReference> task) {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "uploadListToFirebase: "+talukaHolder.getDtname());
                    }
                }
            });
        }

       // onBackPressed();
    }



}