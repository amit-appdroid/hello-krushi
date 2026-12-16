package com.appdroid.hellokrushi.BajarbhavDataPack;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Activities.DetailedNews;
import com.appdroid.hellokrushi.Activities.SplashActivity;
import com.appdroid.hellokrushi.Holder.PikeHolderForBajarBhav;
import com.appdroid.hellokrushi.R;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BajarBhavData extends AppCompatActivity {

    private static final String TAG = "BajarBhavDataA";
    PikeHolderForBajarBhav holder;
    List<String[]> dataList;

    WebView webView;

    TableLayout tableLayout;
    String flag;
    ImageView back;

    TextView txtMassage,txtValue;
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

    String localeName;

    SwitchCompat langSwitch;
    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_bajar_bhav_data);
/*
        langSwitch = findViewById(R.id.langSwitch);

        if (localeName.equals("mr")){
            langSwitch.setChecked(true);
        }else {
            langSwitch.setChecked(false);
        }*/

        back = findViewById(R.id.back);
        webView = (WebView) findViewById(R.id.webView);
        tableLayout = findViewById(R.id.tableLayout);
        flag = getIntent().getStringExtra("flag");

        txtMassage = findViewById(R.id.txtMassage);
        txtValue = findViewById(R.id.txtValue);

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();

        holder = (PikeHolderForBajarBhav) getIntent().getSerializableExtra("all");
        dataList = new ArrayList<>();

/*        langSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    localeName = "mr";
                    tableLayout.removeAllViews();
                    getData();
                }else {
                    localeName = "en";
                    tableLayout.removeAllViews();
                    getData();
                }
            }
        });*/

        Log.d(TAG, "onCreateAAAAAAA: pik name : "+holder.getPikeName() +"Flag : "+flag+" value: "+holder.getValue());

        if (flag.equals("shetmaalNihayBajar") || flag.equals("bajarSamitiNihay") || flag.equals("shetmalJilhaNihay")
                || flag.equals("JilhaShetmalNihay")){

            setHeaders();

            if (flag.equals("shetmaalNihayBajar")){

                    txtMassage.setText(R.string.information_about_market_inflows_and_market_prices_in_terms_of_agricultural_commodities);
                    txtValue.setText(getString(R.string.agri_goods)+holder.getPikeName());

            }else if (flag.equals("bajarSamitiNihay")){
                txtMassage.setText(R.string.information_about_the_arrivals_and_market_prices_in_the_wholesale_market_according_to_the_market_committee);
                txtValue.setText(getString(R.string.market_committee)+holder.getPikeName());
            }else if (flag.equals("shetmalJilhaNihay")){
                txtMassage.setText(R.string.information_about_arrivals_and_market_prices_of_agricultural_products_district_wise_in_the_wholesale_market);
                txtValue.setText(getString(R.string.agri_goods)+holder.getPikeName());
            }else if (flag.equals("JilhaShetmalNihay")){
                txtMassage.setText(R.string.information_about_the_arrivals_and_market_prices_in_the_wholesale_market_district_wise);
                txtValue.setText(getString(R.string.district)+holder.getPikeName());
            }

        }else if (flag.equals("shetmaalNihayThetKharedi")){

            txtMassage.setText(R.string.purchases_made_by_direct_license_holders_and_rates_commodity_wise);
            txtValue.setText(getString(R.string.agri_goods)+holder.getPikeName());
            setHeadersForShetmaalNihayThetKharedi();

        }else if (flag.equals("ThetKharediThetBajarNihay")){

            txtMassage.setText(R.string.purchases_made_directly_by_license_holders_and_rates_license_holder_wise);
            txtValue.setText(getString(R.string.permit_holder)+holder.getPikeName());
            setHeadersForThetKharediBajarNihay();

        }else{
            setHeadersForKhajgiSamiti();

            if (flag.equals("shetmaalNihayKhasgi")){
                txtMassage.setText(R.string.inflows_and_market_prices_in_private_market_in_terms_of_agricultural_commodities);
                txtValue.setText(getString(R.string.agri_goods)+holder.getPikeName());
            }else if (flag.equals("khasgiBajarSamitiNihay")){
                txtValue.setText(getString(R.string.private_market_comitee)+holder.getPikeName());
                txtMassage.setText(R.string.information_about_private_market_wise_income_and_market_price);
            }
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        getData();
       // loadChangeLanguage();

    }


    public void loadChangeLanguage() {
        String url = "https://www.msamb.com/Home/ChangeLanguage";

        RequestQueue queue = Volley.newRequestQueue(BajarBhavData.this);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Toast.makeText(BajarBhavData.this, "Response: " + response, Toast.LENGTH_LONG).show();
                        Log.d("loadChangeLanguage", "onResponse: "+response);
                        getData();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(BajarBhavData.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                Log.d("loadChangeLanguage", "onErrorResponse: "+error.getLocalizedMessage());
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {

                Map<String,String> params = new HashMap<String, String>();
                params.put("Referer","https://www.msamb.com/ApmcDetail/APMCPriceInformation");

                return params;
            }
        };

        queue.add(stringRequest);
    }



    InterstitialAd interstitial;


    private void allAboutWebView() {

        SharedPreferences editor = getSharedPreferences("Links",MODE_PRIVATE);

        webView = findViewById(R.id.webView1);
        webView.setWebViewClient(new WebViewClient());

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        // Load a website
        String url = editor.getString("link3","");
        Log.d(TAG, "allAboutWebView: "+url);
        webView.loadUrl(url);

    }



    private void setUpAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,getString(R.string.bajarBhavFullScreenAd), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        interstitial = interstitialAd;
                        Log.i(TAG, "onAdLoaded");
                        if (interstitial != null) {
                           // interstitial.show(BajarBhavData.this);

                            allAboutWebView();
                        } else {
                            Log.d("TAG", "The interstitial ad wasn't ready yet.");
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.d(TAG, loadAdError.toString());
                        interstitial = null;
                        allAboutWebView();
                    }
                });
    }
    private void setHeadersForThetKharediBajarNihay() {
        try {
            tableLayout.removeAllViewsInLayout();

            TableRow tr=new TableRow(BajarBhavData.this);
            tr.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tr.setGravity(View.TEXT_ALIGNMENT_CENTER);
            tr.setBackgroundColor(getResources().getColor(R.color.darkGrey));


            TextView b1=new TextView(BajarBhavData.this);
            b1.setText(R.string.date);
            b1.setTextColor(Color.WHITE);
            b1.setPadding(25,25,25,25);
            b1.setTextSize(20);
            tr.addView(b1);

            TextView b3=new TextView(BajarBhavData.this);
            b3.setText(R.string.shetmaal);
            b3.setTextColor(Color.WHITE);
            b3.setTextSize(20);

            b3.setPadding(25,25,25,25);
            tr.addView(b3);

            TextView b4=new TextView(BajarBhavData.this);
            b4.setText(R.string.scale);
            b4.setTextColor(Color.WHITE);
            b4.setTextSize(20);

            b4.setPadding(25,25,25,25);
            tr.addView(b4);

            TextView b5=new TextView(BajarBhavData.this);
            b5.setText(R.string.inflow);
            b5.setTextColor(Color.WHITE);
            b5.setTextSize(20);

            b5.setPadding(25,25,25,25);
            tr.addView(b5);

            TextView b6=new TextView(BajarBhavData.this);
            b6.setText(R.string.rate);
            b6.setTextColor(Color.WHITE);
            b6.setTextSize(20);
            b6.setPadding(25,25,25,25);
            tr.addView(b6);



            tableLayout.addView(tr);
        }catch (Exception e){
            Log.d(TAG, "onCreate: "+e.getLocalizedMessage());
        }
    }

    private void setHeadersForShetmaalNihayThetKharedi() {
        try {
            tableLayout.removeAllViewsInLayout();

            TableRow tr=new TableRow(BajarBhavData.this);
            tr.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tr.setGravity(View.TEXT_ALIGNMENT_CENTER);
            tr.setBackgroundColor(getResources().getColor(R.color.darkGrey));


            TextView b1=new TextView(BajarBhavData.this);
            b1.setText(R.string.date);
            b1.setTextColor(Color.WHITE);
            b1.setPadding(25,25,25,25);
            b1.setTextSize(20);
            tr.addView(b1);

            TextView b3=new TextView(BajarBhavData.this);
            b3.setText(R.string.company);
            b3.setTextColor(Color.WHITE);
            b3.setTextSize(20);

            b3.setPadding(25,25,25,25);
            tr.addView(b3);

            TextView b4=new TextView(BajarBhavData.this);
            b4.setText(R.string.scale);
            b4.setTextColor(Color.WHITE);
            b4.setTextSize(20);

            b4.setPadding(25,25,25,25);
            tr.addView(b4);

            TextView b5=new TextView(BajarBhavData.this);
            b5.setText(R.string.inflow);
            b5.setTextColor(Color.WHITE);
            b5.setTextSize(20);

            b5.setPadding(25,25,25,25);
            tr.addView(b5);

            TextView b6=new TextView(BajarBhavData.this);
            b6.setText(R.string.rate);
            b6.setTextColor(Color.WHITE);
            b6.setTextSize(20);
            b6.setPadding(25,25,25,25);
            tr.addView(b6);



            tableLayout.addView(tr);
        }catch (Exception e){
            Log.d(TAG, "onCreate: "+e.getLocalizedMessage());
        }
    }

    private void setHeadersForKhajgiSamiti() {

        try {
            tableLayout.removeAllViewsInLayout();

            TableRow tr=new TableRow(BajarBhavData.this);
            tr.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tr.setGravity(View.TEXT_ALIGNMENT_CENTER);
            tr.setBackgroundColor(getResources().getColor(R.color.darkGrey));


            TextView b1=new TextView(BajarBhavData.this);
            if (flag.equals("khasgiBajarSamitiNihay")){
                b1.setText(R.string.shetmaal);
            }else {
                b1.setText(R.string.private_market_comitee);
            }
            b1.setTextColor(Color.WHITE);
            b1.setPadding(25,25,25,25);
            b1.setTextSize(20);
            tr.addView(b1);




            TextView b3=new TextView(BajarBhavData.this);
            b3.setText(R.string.scale);
            b3.setTextColor(Color.WHITE);
            b3.setTextSize(20);
            b3.setPadding(25,25,25,25);
            tr.addView(b3);

            TextView b4=new TextView(BajarBhavData.this);
            b4.setText(R.string.inflow);
            b4.setTextColor(Color.WHITE);
            b4.setTextSize(20);
            b4.setPadding(25,25,25,25);
            tr.addView(b4);

            TextView b5=new TextView(BajarBhavData.this);
            b5.setText(R.string.min_rate);
            b5.setTextColor(Color.WHITE);
            b5.setTextSize(20);
            b5.setPadding(25,25,25,25);
            tr.addView(b5);

            TextView b6=new TextView(BajarBhavData.this);
            b6.setText(R.string.max_rate);
            b6.setTextColor(Color.WHITE);
            b6.setTextSize(20);
            b6.setPadding(25,25,25,25);
            tr.addView(b6);

            TextView b7=new TextView(BajarBhavData.this);
            b7.setText(R.string.avg_rate);
            b7.setTextColor(Color.WHITE);
            b7.setTextSize(20);
            b7.setPadding(25,25,25,25);
            tr.addView(b7);

            tableLayout.addView(tr);
        }catch (Exception e){
            Log.d(TAG, "onCreate: "+e.getLocalizedMessage());
        }

    }

    private void setHeaders() {
        try {
            tableLayout.removeAllViewsInLayout();

            TableRow tr=new TableRow(BajarBhavData.this);
            tr.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tr.setGravity(View.TEXT_ALIGNMENT_CENTER);
            tr.setBackgroundColor(getResources().getColor(R.color.darkGrey));


            if (flag.equals("shetmaalNihayBajar")){

                TextView b1=new TextView(BajarBhavData.this);
                b1.setText(R.string.market_committee);
                b1.setTextColor(Color.WHITE);
                b1.setPadding(25,25,25,25);
                b1.setTextSize(20);
                tr.addView(b1);

            }else if (flag.equals("bajarSamitiNihay")){

                TextView b1=new TextView(BajarBhavData.this);
                b1.setText(R.string.shetmaal);
                b1.setTextColor(Color.WHITE);
                b1.setPadding(25,25,25,25);
                b1.setTextSize(20);
                tr.addView(b1);

            }else if (flag.equals("shetmalJilhaNihay")){

                TextView b1=new TextView(BajarBhavData.this);
                b1.setText(R.string.district);
                b1.setTextColor(Color.WHITE);
                b1.setPadding(25,25,25,25);
                b1.setTextSize(20);
                tr.addView(b1);

            }else if (flag.equals("JilhaShetmalNihay")){

                TextView b1=new TextView(BajarBhavData.this);
                b1.setText(R.string.shetmaal);
                b1.setTextColor(Color.WHITE);
                b1.setPadding(25,25,25,25);
                b1.setTextSize(20);
                tr.addView(b1);

            }

            TextView b2=new TextView(BajarBhavData.this);
            b2.setText(R.string.type);
            b2.setTextColor(Color.WHITE);
            b2.setTextSize(20);
            b2.setPadding(25,25,25,25);
            tr.addView(b2);

            TextView b3=new TextView(BajarBhavData.this);
            b3.setText(R.string.scale);
            b3.setTextColor(Color.WHITE);
            b3.setTextSize(20);
            b3.setPadding(25,25,25,25);

            tr.addView(b3);

            TextView b4=new TextView(BajarBhavData.this);
            b4.setText(R.string.inflow);
            b4.setTextColor(Color.WHITE);
            b4.setTextSize(20);

            b4.setPadding(25,25,25,25);
            tr.addView(b4);

            TextView b5=new TextView(BajarBhavData.this);
            b5.setText(R.string.min_rate);
            b5.setTextColor(Color.WHITE);
            b5.setTextSize(20);
            b5.setPadding(25,25,25,25);
            tr.addView(b5);

            TextView b6=new TextView(BajarBhavData.this);
            b6.setText(R.string.max_rate);
            b6.setTextColor(Color.WHITE);
            b6.setTextSize(20);
            b6.setPadding(25,25,25,25);
            tr.addView(b6);

            TextView b7=new TextView(BajarBhavData.this);
            b7.setText(R.string.avg_rate);
            b7.setTextColor(Color.WHITE);
            b7.setTextSize(20);
            b7.setPadding(25,25,25,25);
            tr.addView(b7);

            tableLayout.addView(tr);
        }catch (Exception e){
            Log.d(TAG, "onCreate: "+e.getLocalizedMessage());
        }
    }




    private void getData() {

        String code = holder.getValue().replace("A","");
        String link = null;
        if (flag.equals("shetmaalNihayBajar")){
             link = "https://www.msamb.com/ApmcDetail/DataGridBind?commodityCode="+code+"&apmcCode=null";
        }else if (flag.equals("bajarSamitiNihay")){
            link = "https://www.msamb.com/ApmcDetail/DataGridBind?commodityCode=null&apmcCode="+code;
        }else if (flag.equals("shetmalJilhaNihay")){
            link = "https://www.msamb.com/ApmcDetail/GetArrivalPriceInfoByDistrictWise?commodityCode="+code+"&apmcCode=null";
        }else if (flag.equals("JilhaShetmalNihay")){
            link = "https://www.msamb.com/ApmcDetail/GetArrivalPriceInfoByCommodityWise?commodityCode=null&apmcCode="+code;
        }else if (flag.equals("shetmaalNihayKhasgi")){
            link = "https://www.msamb.com/ApmcDetail/GetArrivalPriceInfoByPrivateCommodityWise?commodityCode="+code+"&apmcCode=null";
        }else if (flag.equals("khasgiBajarSamitiNihay")){
            link = "https://www.msamb.com/ApmcDetail/GetArrivalPriceInfoByPrivateMarketWise?commodityCode=null&apmcCode="+code;
        }else if (flag.equals("shetmaalNihayThetKharedi")){
            link = "https://www.msamb.com/ApmcDetail/GetArrivalPriceInfoByDirectCommodityWise?commodityCode="+code+"&apmcCode=null";
        }else if (flag.equals("ThetKharediThetBajarNihay")){

            link = "https://www.msamb.com/ApmcDetail/GetArrivalPriceInfoByDirectMarketWise?commodityCode=null&apmcCode="+code;
        }


        StringRequest stringRequest = new StringRequest(Request.Method.GET, link.trim(), new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                extractDataWithDoc(response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                progressDialog.dismiss();
                Toast.makeText(BajarBhavData.this, "Error", Toast.LENGTH_SHORT).show();
            }
        }

        ){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {

                Map<String,String> params = new HashMap<String, String>();
                params.put("Referer","https://www.msamb.com/ApmcDetail/APMCPriceInformation");
                if (localeName.equals("mr")){
                    params.put("Cookie","kcsremuser=Language=M&username=Administrator&password=&userid=0&fullname=&rememberme=&roleid=0");
                }else {
                    params.put("Cookie","kcsremuser=Language=E&username=Administrator&password=&userid=0&fullname=&rememberme=&roleid=0");
                }

                return params;
            }
        };


        RequestQueue queue = Volley.newRequestQueue(BajarBhavData.this);
        queue.add(stringRequest);

    }

    private void extractDataWithDoc(String response) {

        Document document = Jsoup.parse("<table "+response+"</table>");
        Elements ttls = document.select("table");


        int TrSize = ttls.select("tr").size();

        if (TrSize == 0){
            Toast.makeText(this, "No Data Found.", Toast.LENGTH_SHORT).show();
        }

       for (int j=0;j<ttls.select("tr").size();j++){

            TableRow tr =new TableRow(BajarBhavData.this);

            tr.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            if (j%2==0){
                tr.setBackgroundColor(getResources().getColor(R.color.backgroundHome));
            }else {
                tr.setBackgroundColor(getResources().getColor(R.color.white));
            }


           boolean dateFlag = ttls.select("tr").eq(j).select("td").attr("colspan").isEmpty();


           String data = ttls.select("tr").eq(j).text();
           if(!dateFlag){

               TextView textView =new TextView(BajarBhavData.this);

               textView.setText(data);
               textView.setTextColor(Color.BLACK);
               textView.setTextSize(20);
               textView.setPadding(25,25,25,25);
               textView.setGravity(Gravity.CENTER_HORIZONTAL);
               tr.addView(textView);


               Log.d(TAG, "extractDataWithDoc: InLoop "+j +" "+data+" "+ttls.select("tr").eq(j).select("td").attr("colspan").isEmpty());

               tableLayout.addView(tr);
           }else {

               Elements valuesElements  = ttls.select("tr").eq(j).select("td");
               Log.d(TAG, "extractDataWithDoc: "+valuesElements.size());

               for (int k = 0;k<valuesElements.size();k++){

                   String actualValue = valuesElements.eq(k).text();

                   TextView textView =new TextView(BajarBhavData.this);
                   textView.setText(actualValue);
                   textView.setTextColor(Color.BLACK);
                   textView.setTextSize(20);
                   textView.setGravity(Gravity.CENTER_HORIZONTAL);
                   textView.setPadding(25,25,25,25);

                   tr.addView(textView);
               }
               tableLayout.addView(tr);
           }

        }

        progressDialog.dismiss();

        setUpAd();

    }


    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(BajarBhavData.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            super.onBackPressed();
        }

    }

}