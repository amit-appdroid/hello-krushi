package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.appdroid.hellokrushi.Adapter.ShetiAdapter;
import com.appdroid.hellokrushi.Holder.ShetiHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ViewSheti extends AppCompatActivity {

    RecyclerView recyclerView;
    List<ShetiHolder> shetiHolderList;
    ShetiAdapter shetiAdapter;
    ImageView back, addShet;

    LinearLayout shetiRegisterLayout;
    CardView registerSheti;

    BroadcastReceiver broadcastReceiver;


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
    SharedPreferences sharedPreferences;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);


        setContentView(R.layout.activity_view_sheti);

        broadcastReceiver = new ConnectionReceiver();
        registerNetworkBroadcast();

        back = findViewById(R.id.back);
        addShet = findViewById(R.id.addSheti);

        recyclerView  = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(ViewSheti.this));
        shetiHolderList = new ArrayList<>();

        shetiRegisterLayout = findViewById(R.id.shetiRegisterLayout);
        registerSheti = findViewById(R.id.shetiRegiCard);

        getSheti();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        registerSheti.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ViewSheti.this, FarmDetails.class);
                i.setAction("fromFragment");
                startActivity(i);
            }
        });

        addShet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ViewSheti.this, FarmDetails.class);
                i.setAction("fromFragment");
                startActivity(i);
            }
        });
    }


    protected void registerNetworkBroadcast(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N){
            registerReceiver(broadcastReceiver,new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        }
    }

    protected void unregisterNetwork(){
        try {
            unregisterReceiver(broadcastReceiver);
        }catch (Exception e){

        }
    }


    @Override
    protected void onPause() {
        super.onPause();

        unregisterNetwork();

    }

    private void getSheti() {
        Query firebaseFirestore = FirebaseFirestore.getInstance().collection("Sheti").whereEqualTo("userId", FirebaseAuth.getInstance().getCurrentUser().getUid()).orderBy("date", Query.Direction.DESCENDING);

        firebaseFirestore.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                shetiHolderList.clear();
                for (DocumentSnapshot  documentSnapshot : value.getDocuments()){
                    ShetiHolder shetiHolder  =  documentSnapshot.toObject(ShetiHolder.class);
                    shetiHolder.setDocID(documentSnapshot.getId());
                    shetiHolderList.add(shetiHolder);
                }

                if (value.getDocuments().size() > 0) {
                    shetiRegisterLayout.setVisibility(View.GONE);
                }else {
                    shetiRegisterLayout.setVisibility(View.VISIBLE);
                }
                shetiAdapter = new ShetiAdapter(shetiHolderList,ViewSheti.this);
                recyclerView.setAdapter(shetiAdapter);
            }
        });

    }
}