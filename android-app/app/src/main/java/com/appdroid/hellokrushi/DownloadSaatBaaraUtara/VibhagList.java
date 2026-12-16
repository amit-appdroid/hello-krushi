package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Activities.SplashActivity;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.VibhagAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Utility.ViewStateFetcher;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VibhagList extends AppCompatActivity {

    RecyclerView recyclerView;
    List<VibhagHolder> list;
    VibhagAdepter vibhagAdepter;
    Dialog progressDialog;
    ImageView back;

    BroadcastReceiver broadcastReceiver;
    PermissionListener permissionlistener;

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

        setContentView(R.layout.activity_vibhag_list);

    /*    ViewStateFetcher fetcher = new ViewStateFetcher();
        fetcher.fetchViewState();*/







        WebView webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Step 1: Select District (Example: अमरावती - value="7")
                view.evaluateJavascript("document.getElementById('ContentPlaceHolder1_ddlMainDist').value='7';" +
                        "__doPostBack('ctl00$ContentPlaceHolder1$ddlMainDist','');", null);

                // Wait for next page load or manually delay then select Taluka
                view.postDelayed(() -> {
                    // Step 2: Select Taluka (Example: अमरावती - value="9")
                    view.evaluateJavascript("document.getElementById('ContentPlaceHolder1_ddlTalForAll').value='9';" +
                            "__doPostBack('ctl00$ContentPlaceHolder1$ddlTalForAll','');", null);

                    // Wait for final update and capture HTML
                    view.postDelayed(() -> {
                        view.evaluateJavascript(
                                "(function() { return document.documentElement.outerHTML; })();",
                                html -> {
                                    Log.d("HTML_RESULT", html);
                                    // Process your HTML here
                                }
                        );
                    }, 5000); // adjust delay as needed
                }, 5000); // adjust delay as needed
            }
        });

// Load the initial URL
        webView.loadUrl("https://bhulekh.mahabhumi.gov.in/");










        broadcastReceiver = new ConnectionReceiver();
        registerNetworkBroadcast();

        permissionlistener = new PermissionListener() {
            @Override
            public void onPermissionGranted() {

            }

            @Override
            public void onPermissionDenied(List<String> deniedPermissions) {
                Toast.makeText(VibhagList.this, "Permission Denied" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
            }


        };


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){


        }else{
            TedPermission.create()
                    .setPermissionListener(permissionlistener)
                    .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                    .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE,Manifest.permission.READ_EXTERNAL_STORAGE)
                    .check();
        }




        back = findViewById(R.id.back);

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        getList();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            return Environment.isExternalStorageManager();
        }
        return false;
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

    private void getList() {
        Query query =  FirebaseFirestore.getInstance().collection("SaatBara").orderBy("no", Query.Direction.ASCENDING);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    VibhagHolder vibhagHolder =   documentSnapshot.toObject(VibhagHolder.class);
                    vibhagHolder.setDocID(documentSnapshot.getId());
                    list.add(vibhagHolder);
                }
                progressDialog.dismiss();
                vibhagAdepter = new VibhagAdepter(VibhagList.this,list);
                recyclerView.setAdapter(vibhagAdepter);
                vibhagAdepter.notifyDataSetChanged();

            }
        });
    }

    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(VibhagList.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            super.onBackPressed();
        }

    }

}