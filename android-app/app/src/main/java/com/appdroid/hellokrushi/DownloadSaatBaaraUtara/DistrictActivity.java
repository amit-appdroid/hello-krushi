package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.DistrictAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.VibhagAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.R;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DistrictActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    List<DistrictHolder> list;
    DistrictAdepter districtAdepter;
    VibhagHolder vibhagHolder;
    TextView vibaag;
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

        setContentView(R.layout.activity_district);

        back = findViewById(R.id.back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();

        vibhagHolder = (VibhagHolder) getIntent().getSerializableExtra("all");

        vibaag = findViewById(R.id.vibaag);
        recyclerView = findViewById(R.id.recyclerView);

        vibaag.setText(vibhagHolder.getName());
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        getList();
    }
    private void getList() {
        Query query =  FirebaseFirestore.getInstance().collection("SaatBara").document(vibhagHolder.getDocID())
                .collection("District").orderBy("id");

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    DistrictHolder districtHolder =   documentSnapshot.toObject(DistrictHolder.class);
                    districtHolder.setDocID(documentSnapshot.getId());
                    list.add(districtHolder);
                }
                progressDialog.dismiss();
                districtAdepter = new DistrictAdepter(DistrictActivity.this,list,vibhagHolder);
                recyclerView.setAdapter(districtAdepter);
                districtAdepter.notifyDataSetChanged();

            }
        });
    }
}