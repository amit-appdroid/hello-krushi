package com.appdroid.hellokrushi.Activities;


import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Adapter.CropAdapter;
import com.appdroid.hellokrushi.Holder.CropHolder;
import com.appdroid.hellokrushi.Holder.PikHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Pikvyavasthapan extends AppCompatActivity {

    RecyclerView recyclerView;
    GridLayoutManager manager;
    ImageView back;

    List<CropHolder> list;
    CropAdapter adapter;

    RelativeLayout progress_layout;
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

        setContentView(R.layout.activity_pikvyavasthapan);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        list = new ArrayList<>();
        manager = new GridLayoutManager(Pikvyavasthapan.this, 2);
        recyclerView.setLayoutManager(manager);

        progress_layout = findViewById(R.id.progress_layout);
        back = findViewById(R.id.back);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        getPik();

    }

    private void getPik() {
        progress_layout.setVisibility(View.VISIBLE);
        Query query = FirebaseFirestore.getInstance().collection("CropManagement");
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {

                    CropHolder pikHolder = snapshot.toObject(CropHolder.class);
                    pikHolder.setDocId(snapshot.getId());
//                    Log.d("TAGggggggg", "Yojna ID: " + snapshot.getId());
//                    Log.d("TAGGGGGGGGGGGGGGGG", "title: " + pikHolder.getTitle());
//                    Log.d("TAGGGGGGGGGGGGGGGG", "applyLink: "+  snapshot.getString("applyLink"));
                    list.add(pikHolder);
                }

                Log.d("cvhsadhfjsahdf", "onSuccess: "+list.size());
                progress_layout.setVisibility(View.GONE);
                adapter = new CropAdapter(Pikvyavasthapan.this, list);
                recyclerView.setAdapter(adapter);
                adapter.notifyDataSetChanged();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: " + e);
            }
        });
    }
}