package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Header;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.EightAAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.KhataNumberAdepterFor8A;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.PersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.ServeNumberPersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.EightAPersonHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.KhataNoHolderFor8A;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.ServeNoResponceHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

public class MainLoginForSaatBaara extends AppCompatActivity {

    private static final String TAG ="MainLoginForSaatBaara" ;
    TextView jilha,taluka,gav;
    RadioGroup radioGroup;
    EditText editText;
    Button submitBTN;
    List<SaatBaaraHolderPerson> list;
    List<EightAPersonHolder> eightAPersonHoldersList;
    List<KhataNoHolderFor8A> khataNoListFor8A;
    String websiteCookie;
    NestedScrollView nestedScrollView;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    VillageHolder villageHolder;

    String link;

    RadioButton sarveNoAndGatNo,firstName,middleName,surname,allNames,saatBaraRadio,eightARadio;
    Dialog progressDialog;

    RadioGroup saatBaraAndAathA;

    RelativeLayout logicLayout,dataLayout;

    PersonsAdepter personsAdepter;
    ServeNumberPersonsAdepter serveNumberPersonsAdepter;
    EightAAdepter eightAAdepter;
    RecyclerView recyclerView;

    List<ServeNoResponceHolder> serveNoResponceHoldersList;
    KhataNumberAdepterFor8A khataNumberAdepterFor8A;

    ImageView back;

    private AdView mAdView;
    
   public static int retryCountForSatBara = 0;


   WebView webView;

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


        setContentView(R.layout.activity_main_login_for_saat_baara);
        Intent intent = getIntent();

        webView = findViewById(R.id.webview);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setSupportZoom(true);
        webView.setWebViewClient(new WebViewClient(){
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                Log.d("onPageFinished", "onPageStarted: "+url);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url.equals("https://bhulekh.mahabhumi.gov.in/")){
                    String myCookies = CookieManager.getInstance().getCookie(url);
                    String[] splited = myCookies.split("\\s+");
                    Log.d("onPageFinished", "onPageFinished: 1: "+splited[0]+" 2: "+splited[1]);

                 //  websiteCookie = splited[1]+"; "+splited[0].replace(";","");
                  //  websiteCookie = "ASP.NET_SessionId=po5loya0eybp2vmfoyevogth; SRVNAME=App4";
                    submitBTN.setVisibility(View.VISIBLE);
                    Log.d("onPageFinished", "final output: "+websiteCookie);
                }

                super.onPageFinished(view, url);
            }
        });
     //   webView.loadUrl("https://bhulekh.mahabhumi.gov.in/");



        vibhagHolder = (VibhagHolder) intent.getSerializableExtra("vibhagHolder");
        districtHolder = (DistrictHolder) intent.getSerializableExtra("districtHolder");
        talukaHolder = (TalukaHolder) intent.getSerializableExtra("talukaHolder");
        villageHolder = (VillageHolder) intent.getSerializableExtra("villageHolder");

       /* try {
            getTEST();
        } catch (KeyStoreException e) {
            throw new RuntimeException(e);
        } catch (CertificateException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (KeyManagementException e) {
            throw new RuntimeException(e);
        }*/

        //  getDataTest();


        back = findViewById(R.id.back);
        jilha = findViewById(R.id.jilha);
        taluka = findViewById(R.id.taluka);
        gav = findViewById(R.id.gav);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        recyclerView = findViewById(R.id.recyclerView);
        nestedScrollView = findViewById(R.id.nestedScrollView);
        recyclerView.hasFixedSize();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        logicLayout = findViewById(R.id.logicLayout);
        dataLayout = findViewById(R.id.dataLayout);

        radioGroup = findViewById(R.id.radioGroup);
        editText = findViewById(R.id.editText);
        submitBTN  = findViewById(R.id.submitBTN);
    //    submitBTN.setVisibility(View.GONE);
        list  = new ArrayList<>();
        serveNoResponceHoldersList = new ArrayList<>();

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);

        sarveNoAndGatNo = findViewById(R.id.sarveNoAndGatNo);
        firstName = findViewById(R.id.firstName);
        middleName = findViewById(R.id.middleName);
        surname = findViewById(R.id.surname);
        allNames = findViewById(R.id.allNames);

        eightARadio = findViewById(R.id.eightARadio);
        saatBaraRadio = findViewById(R.id.saatBaraRadio);



        SharedPreferences saatBaraPref = getSharedPreferences("SaatBara",MODE_PRIVATE);

       String  saatBaraFlag =  saatBaraPref.getString("flag","7/12");

        initAdmob();
        setUpAd();
        saatBaraAndAathA = findViewById(R.id.saatBaraAndAathA);
        eightAPersonHoldersList = new ArrayList<>();
        khataNoListFor8A = new ArrayList<>();
        jilha.setText("जिल्हा : "+districtHolder.getName());
        taluka.setText("तालुका : "+talukaHolder.getDtname());
        gav.setText("गांव : "+villageHolder.getVillage_name());



        if (saatBaraFlag.equals("7/12")){
            saatBaraRadio.setChecked(true);
        }else if (saatBaraFlag.equals("8a")){
            eightARadio.setChecked(true);
        }


        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.sarveNoAndGatNo:
                        editText.setHint("नंबर टाइप करा");
                        editText.setVisibility(View.VISIBLE);
                        editText.setInputType(InputType.TYPE_CLASS_NUMBER);
                        break;
                    case R.id.firstName:
                        editText.setHint("पहिले नाव टाइप करा");
                        editText.setVisibility(View.VISIBLE);
                        editText.setInputType(InputType.TYPE_CLASS_TEXT);

                        break;
                    case R.id.middleName:
                        editText.setHint("मधले नाव टाइप करा");
                        editText.setVisibility(View.VISIBLE);
                        editText.setInputType(InputType.TYPE_CLASS_TEXT);
                        break;
                    case R.id.surname:
                        editText.setHint("आडनाव टाइप करा");
                        editText.setVisibility(View.VISIBLE);
                        editText.setInputType(InputType.TYPE_CLASS_TEXT);
                        break;
                    case R.id.allNames:
                        editText.setVisibility(View.GONE);
                        break;

                }
            }
        });

        submitBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (saatBaraRadio.isChecked()){
                    if (!editText.getText().toString().isEmpty() || allNames.isChecked()){
                        callFunction();
                    }else {
                        Toast.makeText(MainLoginForSaatBaara.this, "Please Enter Value..!", Toast.LENGTH_SHORT).show();
                    }
                }else {

                    if (!editText.getText().toString().isEmpty() || allNames.isChecked()){
                        callFunctionFor8A();
                    }else {
                        Toast.makeText(MainLoginForSaatBaara.this, "Please Enter Value..!", Toast.LENGTH_SHORT).show();
                    }

                }

            }
        });
    }

    private void getTEST() throws KeyStoreException, CertificateException, IOException, NoSuchAlgorithmException, KeyManagementException {


        // Assuming you have the server certificate as a raw resource file (e.g. "server_cert.cer")
        InputStream certInputStream = getResources().openRawResource(R.raw.mahabhumi);

// Create a KeyStore and load the server certificate
        KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        keyStore.load(null, null); // Initialize empty KeyStore
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        Certificate cert = certFactory.generateCertificate(certInputStream);
        keyStore.setCertificateEntry("server_cert", cert);

// Initialize TrustManager with the KeyStore
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(keyStore);




        try {
            // Trust all certificates
            TrustManager[] trustAllCertificates = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() {
                            // Return an empty array, not null
                            return new X509Certificate[0];
                        }

                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
                            // No validation for client certificates
                        }

                        public void checkServerTrusted(X509Certificate[] certs, String authType) {
                            // No validation for server certificates
                        }
                    }
            };

            // Install the all-trusting manager
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllCertificates, new java.security.SecureRandom());

            // Create OkHttpClient with custom SSLSocketFactory
            OkHttpClient client = new OkHttpClient.Builder()
                    .sslSocketFactory(sslContext.getSocketFactory(), (X509TrustManager) trustAllCertificates[0])
                    .hostnameVerifier((hostname, session) -> true)  // Allow all hostnames (disable hostname verification)
                    .build();







            MediaType mediaType = MediaType.parse("application/json;charset=UTF-8");
            RequestBody body = RequestBody.create(mediaType, "{'ptxt':'1','vid':'270300070021780000','did':'3','tid':'7'}");

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url("https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx/getSnos")
                    .method("POST", body)
                    .addHeader("Accept", "application/json, text/plain, */*")
                    .addHeader("Accept-Language", "en-US,en;q=0.9,hi;q=0.8,mr;q=0.7")
                    .addHeader("Connection", "keep-alive")
                    .addHeader("Content-Type", "application/json;charset=UTF-8")
                    .addHeader("Cookie", "ASP.NET_SessionId=mc2t4siem0amkw3fn0hsgx5b; SRVNAME=App3")
                    .addHeader("Origin", "https://bhulekh.mahabhumi.gov.in")
                    .addHeader("Referer", "https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx")
                    .addHeader("Sec-Fetch-Dest", "empty")
                    .addHeader("Sec-Fetch-Mode", "cors")
                    .addHeader("Sec-Fetch-Site", "same-origin")
                    .addHeader("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36")
                    .addHeader("sec-ch-ua", "\"Not A(Brand\";v=\"8\", \"Chromium\";v=\"132\", \"Google Chrome\";v=\"132\"")
                    .addHeader("sec-ch-ua-mobile", "?0")
                    .addHeader("sec-ch-ua-platform", "\"macOS\"")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    e.printStackTrace();
                    Log.d("CHETANNNNNNNNN", "onFailure: "+e.getLocalizedMessage());
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull okhttp3.Response response) throws IOException {
                    if (response.isSuccessful()) {
                        // Handle the response here
                        String responseBody = response.body().string();
                        Log.d("CHETANNNNNNNNN", "onResponse: "+responseBody);
                        // Log or process the response body as needed
                        System.out.println("Response: " + responseBody);
                    } else {
                        // Handle the unsuccessful response
                        Log.d("CHETANNNNNNNNN", "onResponse: error");
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Log.d("CHETANNNNNNNNN", "getTEST: "+e.getMessage());
        }

    }


    private void getDataTest() {

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("ptxt", "1");
            jsonBody.put("vid", "270300070021780000");
            jsonBody.put("did", "3");
            jsonBody.put("tid", "7");
        } catch (Exception e) {
            e.printStackTrace();
        }

        String url = "https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx/getSnos";

        // Create JsonObjectRequest
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.d("CHETASNASAS", "Response: " + response.toString());
                            // Handle the response from the API here
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(MainLoginForSaatBaara.this, "Error in response", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("CHETASNASAS", "Error: " + error.getLocalizedMessage());
                        Toast.makeText(MainLoginForSaatBaara.this, "Error connecting to server", Toast.LENGTH_SHORT).show();
                    }
                }) {

            // Manually setting headers without overriding super.getHeaders()
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Accept", "application/json, text/plain, */*");
                headers.put("Accept-Language", "en-US,en;q=0.9,hi;q=0.8,mr;q=0.7");
                headers.put("Connection", "keep-alive");
                headers.put("Content-Type", "application/json;charset=UTF-8");
                headers.put("Cookie", "ASP.NET_SessionId=mc2t4siem0amkw3fn0hsgx5b; SRVNAME=App3");
                headers.put("Origin", "https://bhulekh.mahabhumi.gov.in");
                headers.put("Referer", "https://bhulekh.mahabhumi.gov.in/Nashik/Home.aspx");
                headers.put("Sec-Fetch-Dest", "empty");
                headers.put("Sec-Fetch-Mode", "cors");
                headers.put("Sec-Fetch-Site", "same-origin");
                headers.put("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36");
                headers.put("sec-ch-ua", "\"Not A(Brand\";v=\"8\", \"Chromium\";v=\"132\", \"Google Chrome\";v=\"132\"");
                headers.put("sec-ch-ua-mobile", "?0");
                headers.put("sec-ch-ua-platform", "\"macOS\"");
                return headers;
            }
        };

        // Instantiate the RequestQueue
        com.android.volley.RequestQueue queue = Volley.newRequestQueue(this );
        queue.add(jsonObjectRequest);
    }

    private void initAdmob() {

        try {
            MobileAds.initialize(this, new OnInitializationCompleteListener() {
                @Override
                public void onInitializationComplete(InitializationStatus initializationStatus) {

                    mAdView = findViewById(R.id.adView);
                    AdRequest adRequest = new AdRequest.Builder().build();
                    mAdView.loadAd(adRequest);

                }
            });
        }catch (Exception e){

        }

    }

    private void callFunctionFor8A() {

        JSONObject jsonBody = new JSONObject();
        try {

            if (sarveNoAndGatNo.isChecked()){
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getKnos";
            }else if (firstName.isChecked()){
                jsonBody.put("opt","8afn");
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getKnames";
            }else if (middleName.isChecked()){
                jsonBody.put("opt","8amn");
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getKnames";
            }else if (surname.isChecked()){
                jsonBody.put("opt","8aln");
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getKnames";

            }else if (allNames.isChecked()){
                jsonBody.put("opt","8aan");
                jsonBody.put("ptxt","null");
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getKnames";
            }

            jsonBody.put("vid",villageHolder.getCcode());
            jsonBody.put("did",districtHolder.getId());
            jsonBody.put("tid",talukaHolder.getTalukacode());

            getListOf8AHolders(jsonBody);
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void getListOf8AHolders(JSONObject jsonBody) {

        progressDialog.show();

        eightAPersonHoldersList.clear();
        khataNoListFor8A.clear();

        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {

                try {
                    String c = json.getString("d");
                    JSONArray jArray = new JSONArray(c);

                    for (int i = 0;i<jArray.length();i++){
                        JSONObject  jsonObject = jArray.getJSONObject(i);


                        if (sarveNoAndGatNo.isChecked()){

                            String khata_no = jsonObject.getString("khata_no");

                            KhataNoHolderFor8A khataNoHolderFor8A = new KhataNoHolderFor8A();
                            khataNoHolderFor8A.setKhata_no(khata_no);

                            khataNoListFor8A.add(khataNoHolderFor8A);

                        }else {
                            String fullname = jsonObject.getString("full_name");
                            String khata_no = jsonObject.getString("khata_no");
                            EightAPersonHolder saatBaaraHolderPerson  = new EightAPersonHolder();
                            saatBaaraHolderPerson.setFull_name(fullname);
                            saatBaaraHolderPerson.setKhata_no(khata_no);
                            eightAPersonHoldersList.add(saatBaaraHolderPerson);

                        }


                    }
                    progressDialog.dismiss();

                    nestedScrollView.setVisibility(View.GONE);
                    dataLayout.setVisibility(View.VISIBLE);

                    if (sarveNoAndGatNo.isChecked()){
                        khataNumberAdepterFor8A = new KhataNumberAdepterFor8A(MainLoginForSaatBaara.this,khataNoListFor8A,websiteCookie,vibhagHolder,districtHolder,talukaHolder,villageHolder);
                        recyclerView.setAdapter(khataNumberAdepterFor8A);
                    }else {
                        eightAAdepter = new EightAAdepter(MainLoginForSaatBaara.this,eightAPersonHoldersList,websiteCookie,vibhagHolder,districtHolder,talukaHolder,villageHolder);
                        recyclerView.setAdapter(eightAAdepter);
                    }



                    Log.d(TAG, "onResponseJsonObjectRequest: "+khataNoListFor8A.size());

                } catch (JSONException e) {
                    e.printStackTrace();
                    progressDialog.dismiss();
                    Log.d("888888", "onResponse:catch "+e.getMessage());
                    Toast.makeText(MainLoginForSaatBaara.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();

                }

            }
        }, new Response.ErrorListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("888888", "onErrorResponse "+error);
                Toast.makeText(MainLoginForSaatBaara.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();

                progressDialog.dismiss();
            }
        }){
            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                List<String> list = new ArrayList<>();
                for (Header header : response.allHeaders){
                    if (header.getName().equals("Set-Cookie")){
                        Log.d(TAG, "parseNetworkResponse: "+header.getValue());
                        String  s = header.getValue().replaceAll(" path=/;","");
                        s = s.replace("path=/","");
                        s= s.replace("secure; HttpOnly; SameSite=Lax","");
                        list.add(s);
                    }

                }
                websiteCookie = list.get(0)+""+list.get(1).replace(";","").replace(" ","");
                return super.parseNetworkResponse(response);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();
                params.put("Content-Type","application/json; charset=utf-8");

                params.put("User-Agent","Mozilla/5.0");
                params.put("Cookie",websiteCookie);
                return params;
            }
        };


        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);



        //RequestQueue queue = Volley.newRequestQueue(MainLoginForSaatBaara.this);
        queue.add(jsonObjectRequest);

    }

    private void callFunction() {

        JSONObject   jsonBody = new JSONObject();
        try {

            if (sarveNoAndGatNo.isChecked()){

                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getSnos";

            }else if (firstName.isChecked()){
                jsonBody.put("opt","712fn");
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getSnames";
            }else if (middleName.isChecked()){
                jsonBody.put("opt","712mn");
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getSnames";
            }else if (surname.isChecked()){
                jsonBody.put("opt","712ln");
                jsonBody.put("ptxt",editText.getText().toString());
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getSnames";

            }else if (allNames.isChecked()){
                jsonBody.put("opt","712an");
                jsonBody.put("ptxt","null");
                link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getSnames";
            }

            jsonBody.put("vid",villageHolder.getCcode());
            jsonBody.put("did",districtHolder.getId());
            jsonBody.put("tid",talukaHolder.getTalukacode());

            getListOfUtaraHolders(jsonBody);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    InterstitialAd interstitial;

    private void setUpAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,getString(R.string.saatBaraFullScreenAd), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        interstitial = interstitialAd;
                        Log.i(TAG, "onAdLoaded");

                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.d(TAG, loadAdError.toString());
                        interstitial = null;
                    }
                });
    }

    private OkHttpClient getUnsafeOkHttpClient() {
        try {
            // Create a trust manager that does not validate certificate chains
            final TrustManager[] trustAllCertificates = new TrustManager[]{
                    new X509TrustManager() {
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                        public X509Certificate[] getAcceptedIssuers() {
                            return new X509Certificate[0];
                        }
                    }
            };

            // Install the all-trusting trust manager
            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCertificates, new java.security.SecureRandom());

            // Create an ssl socket factory with our all-trusting manager
            final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            return new OkHttpClient.Builder()
                    .sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCertificates[0])
                    .hostnameVerifier((hostname, session) -> true)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void getListOfUtaraHolders(JSONObject jsonBody) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                progressDialog.show();
            }
        });

        list.clear();
        serveNoResponceHoldersList.clear();

        // Create a custom OkHttpClient with SSL support
        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);

        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {

                Log.d("22222", "onResponse: "+json);
                try {
                    String c = json.getString("d");
                    JSONArray jArray = new JSONArray(c);

                    for (int i = 0;i<jArray.length();i++){

                        JSONObject  jsonObject = jArray.getJSONObject(i);

                        if (sarveNoAndGatNo.isChecked()){
                            Log.d(TAG, "onResponse:FromChetan "+jsonObject);
                            String sno = jsonObject.getString("sno");
                            String snov = jsonObject.getString("snov");

                            ServeNoResponceHolder serveNoResponceHolder = new ServeNoResponceHolder();
                            serveNoResponceHolder.setSno(sno);
                            serveNoResponceHolder.setSnov(snov);
                            serveNoResponceHoldersList.add(serveNoResponceHolder);

                        }else {

                            String fullname = jsonObject.getString("fullname");
                            String khata_no = jsonObject.getString("khata_no");
                            String surveypins = jsonObject.getString("surveypins");

                            SaatBaaraHolderPerson saatBaaraHolderPerson = new SaatBaaraHolderPerson();
                            saatBaaraHolderPerson.setFullname(fullname);
                            saatBaaraHolderPerson.setKhata_no(khata_no);
                            saatBaaraHolderPerson.setSurveypins(surveypins);

                            list.add(saatBaaraHolderPerson);

                        }

                    }
                    progressDialog.dismiss();

                    nestedScrollView.setVisibility(View.GONE);
                    dataLayout.setVisibility(View.VISIBLE);

                    if (sarveNoAndGatNo.isChecked()){
                        serveNumberPersonsAdepter = new ServeNumberPersonsAdepter(MainLoginForSaatBaara.this,serveNoResponceHoldersList,websiteCookie,vibhagHolder,districtHolder,talukaHolder,villageHolder);
                        recyclerView.setAdapter(serveNumberPersonsAdepter);
                    }else {
                        personsAdepter = new PersonsAdepter(MainLoginForSaatBaara.this,list,websiteCookie,vibhagHolder,districtHolder,talukaHolder,villageHolder);
                        recyclerView.setAdapter(personsAdepter);
                    } // place here

                    showAd();

                } catch (JSONException e) {
                    e.printStackTrace();
                    progressDialog.dismiss();
                    Log.d("22222", "onResponse:FromCatch "+e.getLocalizedMessage());
                    Toast.makeText(MainLoginForSaatBaara.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();

                }

            }
        }, new Response.ErrorListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("22222", "onErrorResponse: "+error+" Count: "+retryCountForSatBara);


                if (retryCountForSatBara<3){
                    getListOfUtaraHolders(jsonBody);
                    retryCountForSatBara++;
                }else {
                    progressDialog.dismiss();
                    Toast.makeText(MainLoginForSaatBaara.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();
                    retryCountForSatBara=0;
                }
                
            }
        }){



            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                List<String> list = new ArrayList<>();
                for (Header header : response.allHeaders){
                    if (header.getName().equals("Set-Cookie")){
                        Log.d(TAG, "parseNetworkResponse:AAAAA "+header.getValue());
                        String  s = header.getValue().replaceAll(" path=/;","");
                        s = s.replace("path=/","");
                        s= s.replace("secure; HttpOnly; SameSite=Lax","");
                        list.add(s);
                    }

                }
                websiteCookie = list.get(0)+""+list.get(1).replace(";","").replace(" ","");
                return super.parseNetworkResponse(response);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();
                params.put("Content-Type","application/json; charset=utf-8");
                return params;
            }
        };
      /*  RequestQueue queue = Volley.newRequestQueue(MainLoginForSaatBaara.this);
        queue.add(jsonObjectRequest);*/

        queue.add(jsonObjectRequest);

    }

    private void showAd() {
        if (interstitial != null) {
        //    interstitial.show(MainLoginForSaatBaara.this);
        } else {
            Log.d("TAG", "The interstitial ad wasn't ready yet.");
        }
    }

    @Override
    public void onBackPressed() {

        if (dataLayout.getVisibility() == View.VISIBLE){
            list.clear();
            eightAPersonHoldersList.clear();
            dataLayout.setVisibility(View.GONE);
            nestedScrollView.setVisibility(View.VISIBLE);
        }else {
            super.onBackPressed();
        }

    }
}