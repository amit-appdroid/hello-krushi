package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.TalukaAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TalukasList extends AppCompatActivity {

    List<TalukaHolder> talukaHolders;
    RecyclerView recyclerView;

    TalukaAdepter adepter;
    DistrictHolder districtHolder ;
    VibhagHolder vibhagHolder;

    TextView vibaag,jilha;
    Dialog progressDialog;
    ImageView back;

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

        setContentView(R.layout.activity_talukas_list);

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();

        back = findViewById(R.id.back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        vibaag = findViewById(R.id.vibaag);
        jilha = findViewById(R.id.jilha);
        districtHolder = (DistrictHolder) getIntent().getSerializableExtra("all");
        vibhagHolder = (VibhagHolder) getIntent().getSerializableExtra("vibhag");

        vibaag.setText(vibhagHolder.getName());
        jilha.setText(districtHolder.getName());

        talukaHolders = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        getListOfTalukas();

    }

    private void getListOfTalukas() {
        CollectionReference firebaseFirestore = FirebaseFirestore.getInstance().collection("SaatBara").document(vibhagHolder.getDocID())
                .collection("District").document(districtHolder.getDocID()).collection("Talukas");
        firebaseFirestore.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot: queryDocumentSnapshots.getDocuments()){
                    TalukaHolder talukaHolder= documentSnapshot.toObject(TalukaHolder.class);
                    talukaHolder.setDocID(documentSnapshot.getId());
                    talukaHolders.add(talukaHolder);
                }
                progressDialog.dismiss();
                adepter = new TalukaAdepter(TalukasList.this,talukaHolders,districtHolder,vibhagHolder);
                recyclerView.setAdapter(adepter);
            }
        });
    }
}