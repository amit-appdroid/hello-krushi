package com.appdroid.hellokrushi.satelliteFunctions;

import static android.service.controls.ControlsProviderService.TAG;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.FarmAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FarmsListFromSat extends AppCompatActivity {
    FirebaseFirestore db;
    LinearLayout firstLayout;
    RecyclerView recyclerView;
    List<Farm> farmList;
    FarmAdapter adapter;
    String  docId;
    Button addFarm, firstAdd;
    ImageView back;
    Dialog progressDialog;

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

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences1 = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences1.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_farms_list_from_sat);

        back = findViewById(R.id.back);
        db = FirebaseFirestore.getInstance();
        firstAdd = findViewById(R.id.firstAdd);
        firstLayout = findViewById(R.id.firstLayout);
        recyclerView = findViewById(R.id.recyclerView);
        farmList = new ArrayList<>();
        adapter = new FarmAdapter(farmList,FarmsListFromSat.this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        addFarm = findViewById(R.id.addFarm);

        progressDialog = new Dialog(FarmsListFromSat.this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCancelable(false);
        progressDialog.show();

        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        docId =  sharedPreferences.getString("docID","");


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        firstAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FarmsListFromSat.this, AddFarmToSat.class));
            }
        });

        addFarm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FarmsListFromSat.this, AddFarmToSat.class));
            }
        });
        getDemoFarm();


    }
    private void getDemoFarm() {
        DocumentReference documentReference = FirebaseFirestore.getInstance().collection("SatToFarmDemo")
                .document("u2jvwPrfSSX4qTJdoBeU");
        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                Farm farm = documentSnapshot.toObject(Farm.class);
                farm.setDocID(documentSnapshot.getId());
                farm.setDemo("YES");
                farmList.add(farm);
                progressDialog.dismiss();
                getFarms();
            }
        });
    }
    private void getFarms() {
        db.collection("SatToFarm").whereEqualTo("firebaseUserId", FirebaseAuth.getInstance().getCurrentUser().getUid()).get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Farm farm = document.toObject(Farm.class);
                            farm.setDocID(document.getId());
                            farmList.add(farm);
                        }
                        adapter.notifyDataSetChanged();
                        recyclerView.setVisibility(View.VISIBLE);
                        addFarm.setVisibility(View.VISIBLE);
                        firstLayout.setVisibility(View.GONE);
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });

    }

    @Override
    public void onBackPressed() {
        if (isTaskRoot()) {
            // If this is the root activity in the task, there's no activity to go back to
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finishAffinity();
        } else {
            // This will call the default behavior, which navigates up the activity stack
            super.onBackPressed();
        }
    }

}