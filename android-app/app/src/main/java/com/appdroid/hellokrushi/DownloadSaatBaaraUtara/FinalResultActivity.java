package com.appdroid.hellokrushi.DownloadSaatBaaraUtara;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.AuthFailureError;
import com.android.volley.Header;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.PersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters.ServeNumberPersonsAdepter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.EightAPersonHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.KhataNoHolderFor8A;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.ServeNoResponceHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.crashlytics.internal.model.CrashlyticsReport;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;
import com.skyhope.textrecognizerlibrary.TextScanner;
import com.skyhope.textrecognizerlibrary.callback.TextExtractCallback;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.OkHttpClient;

public class FinalResultActivity extends AppCompatActivity {
    private static final String ALLOWED_CHARACTERS ="0123456789abcdefghijklmnopqrstuvwxyz";
    private static final String TAG = "FinalResultActivity";
    SaatBaaraHolderPerson saatBaaraHolderPerson;
    EightAPersonHolder eightAPersonHolder;

    ImageView capcha;
    String websiteCookie = "ASP.NET_SessionId=b14hhftr40jn2kjhyiupxp5c; SRVNAME=App5" ;

       Button submit,downloadUtara;
       EditText capchaEd;

   //String websiteCookie;
    WebView webview;
    String VIEWSTATE,__VIEWSTATEGENERATOR,__EVENTVALIDATION;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    VillageHolder villageHolder;

    String saatBaraImageLink;

    Dialog progressDialog;
    RelativeLayout capchaLayout,webviewLayout;

    String itsA;
    TextScanner textScanner;

    // object of print job
    PrintJob printJob;

    // a boolean to check the status of printing
    boolean printBtnPressed = false;

    int countFlag = 1;
    String containsServeNo;
    ServeNoResponceHolder serveNoResponceHolder;
    KhataNoHolderFor8A khataNoHolderFor8A;

    TextView vibaag,jilha,taluka,name;
    ImageView back;
    LottieAnimationView loadingForCapcha;


    public static int retryCountForSatBara = 0;
    String websiteCookieA;
    PermissionListener permissionlistener;
    Bitmap bitmap;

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

        setContentView(R.layout.activity_final_result);

        Intent intent = getIntent();

        vibaag = findViewById(R.id.vibaag);
        jilha = findViewById(R.id.jilha);
        taluka = findViewById(R.id.taluka);
        back  = findViewById(R.id.back);
        loadingForCapcha =  findViewById(R.id.loadingForCapcha);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });



        permissionlistener = new PermissionListener() {
            @Override
            public void onPermissionGranted() {

            }

            @Override
            public void onPermissionDenied(List<String> deniedPermissions) {
                Toast.makeText(FinalResultActivity.this, "Permission Denied" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
            }


        };




        itsA = intent.getStringExtra("itsA");
        String randomString = getRandomString(6);
        containsServeNo = intent.getStringExtra("containsServeNo");
        if (itsA.equals("7/12")){

            if (containsServeNo.equals("yes")){
                serveNoResponceHolder = (ServeNoResponceHolder) getIntent().getSerializableExtra("all");
                websiteCookie = serveNoResponceHolder.getCookies();
                Log.d("CookiesAAA", "1 "+websiteCookie);
            }else {
                saatBaaraHolderPerson = (SaatBaaraHolderPerson) getIntent().getSerializableExtra("all");
                websiteCookie = saatBaaraHolderPerson.getWebsiteCookie();

            }


        }else {


            if (containsServeNo != null){
                if (containsServeNo.equals("yes")){
                    khataNoHolderFor8A = (KhataNoHolderFor8A) getIntent().getSerializableExtra("all");
                    websiteCookie = khataNoHolderFor8A.getCookies();
                }else {
                    eightAPersonHolder = (EightAPersonHolder) getIntent().getSerializableExtra("all");
                    websiteCookie = eightAPersonHolder.getCookie();
                }
            }else {
                eightAPersonHolder = (EightAPersonHolder) getIntent().getSerializableExtra("all");
                websiteCookie = eightAPersonHolder.getCookie();
            }


        }



        textScanner =  TextScanner.getInstance(FinalResultActivity.this)
                .init();

        textScanner.load(Uri.parse("https://www.moderatecontent.com/img/sample_text.png")).getCallback(new TextExtractCallback() {
            @Override
            public void onGetExtractText(List<String> list) {

            }
        });

        webviewLayout = findViewById(R.id.webviewLayout);
        capchaLayout = findViewById(R.id.capchaLayout);

        progressDialog = new Dialog(FinalResultActivity.this);
        progressDialog.setContentView(R.layout.progress_dialog);

        vibhagHolder = (VibhagHolder) intent.getSerializableExtra("vibhagHolder");
        districtHolder = (DistrictHolder) intent.getSerializableExtra("districtHolder");
        talukaHolder = (TalukaHolder) intent.getSerializableExtra("talukaHolder");
        villageHolder = (VillageHolder) intent.getSerializableExtra("villageHolder");



        vibaag.setText(vibhagHolder.getName());

        jilha.setText(districtHolder.getName());

        taluka.setText(talukaHolder.getDtname());




        capchaEd = findViewById(R.id.capchaEd);
        submit = findViewById(R.id.submit);
        downloadUtara = findViewById(R.id.downloadUtara);


        Log.d("callCapchaCallCCCCCCC", "onCreate: "+websiteCookie);
        callToFirstServer(randomString);

        capcha = findViewById(R.id.capcha);

        webview = findViewById(R.id.webview);
        webview.getSettings().setJavaScriptEnabled(true);
        webview.getSettings().setSupportZoom(true);
        webview.setWebViewClient(new WebViewClient());

        webview.getSettings().setDomStorageEnabled(true);
        webview.getSettings().setAllowFileAccessFromFileURLs(true);
        webview.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webview.setWebChromeClient(new WebChromeClient());

        webview.setInitialScale(1);
        webview.getSettings().setLoadWithOverviewMode(true);
        webview.getSettings().setUseWideViewPort(true);

        webview.requestFocus();
        webview.getSettings().setLightTouchEnabled(true);
        webview.getSettings().setBuiltInZoomControls(true);
     //   webview.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);


        capchaLayout.setVisibility(View.VISIBLE);
        webviewLayout.setVisibility(View.GONE);


        webview.setWebViewClient(new WebViewClient(){

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                Log.d("onPageFinished", "onPageStarted: "+url);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                Log.d("onPageFinished", "NotLoading");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url.equals("https://bhulekh.mahabhumi.gov.in/")){
                    String myCookies = CookieManager.getInstance().getCookie(url);
                    String[] splited = myCookies.split("\\s+");
//                    Log.d("onPageFinished", "onPageFinished: 1: "+splited[0]+" 2: "+splited[1]);

                    websiteCookie = splited[1]+"; "+splited[0].replace(";","");
                    callToFirstServer(getRandomString(6));
                 //   Log.d("onPageFinished", "final output: "+websiteCookie);
                }

                super.onPageFinished(view, url);
            }
        });



        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (capchaEd.getText().toString().length()==5){

                    progressDialog.show();

                    if (itsA.equals("7/12")){
                        final Handler handler = new Handler(Looper.getMainLooper());
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                Log.d(TAG, "Exicuted>>>>>>");
                                getSaatBaaraFinally("fromSubmit");
                            }
                        }, 1000);

                    }else {
                        getEightAFinally("fromSubmit");
                    }

                }

            }
        });

        downloadUtara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                    PrintTheWebPage(webview);
                }else {
                    permissionlistener = new PermissionListener() {
                        @Override
                        public void onPermissionGranted() {
                            try {

                                PrintTheWebPage(webview);


                                //   bitmap = loadBitmapFromView(webview.getRootView(), webview.getWidth(), webview.getHeight());

                                //  newWayToPDF();

                            }catch (Exception e) {
                                Log.d(TAG, "onPermissionGranted: "+e.getLocalizedMessage());
                                Toast.makeText(FinalResultActivity.this, "Not supported for your device.", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onPermissionDenied(List<String> deniedPermissions) {
                            Toast.makeText(FinalResultActivity.this, "Permission Denied" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                        }


                    };

                    TedPermission.create()
                            .setPermissionListener(permissionlistener)
                            .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                            .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE,Manifest.permission.READ_EXTERNAL_STORAGE)
                            .check();
                }





            }
        });

    }

    private void getNewCookies() {

        Log.d("callCapchaCallCCCCCCC", "getNewCookies: Call");

        String url = "https://bhulekh.mahabhumi.gov.in/";
        StringRequest req = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                       // Log.d("getNewCookies", "onResponse: "+response);

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.d("callCapchaCallCCCCCCC", "onErrorResponse: "+error.getLocalizedMessage());
                        getNewCookies();
                    }
                }){

            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                // since we don't know which of the two underlying network vehicles
                // will Volley use, we have to handle and store session cookies manually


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

                Log.d("callCapchaCallCCCCCCC", "new cookies please work "+websiteCookie);
               callToFirstServer(getRandomString(6));





                return super.parseNetworkResponse(response);
            }

        };

        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);


        //RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(req);

    }


    public static Bitmap loadBitmapFromView(View v, int width, int height) {
        Bitmap b = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        v.draw(c);

        return b;
    }


    private void newWayToPDF() {

        String jobName;
        if (itsA.equals("7/12")){

            jobName =saatBaaraHolderPerson.getFullname()+" 7/12 "+"From Hello Krushi App.pdf";

        }else {

            jobName =eightAPersonHolder.getFull_name()+" 8A "+"From Hello Krushi App.pdf";
        }


     //   File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + "/Hello Krushi App/Test.pdf");



        WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        DisplayMetrics displaymetrics = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(displaymetrics);
        float hight = displaymetrics.heightPixels ;
        float width = displaymetrics.widthPixels ;

        int convertHighet = (int) hight, convertWidth = (int) width;


        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(convertWidth, convertHighet, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();


        Paint paint = new Paint();
        canvas.drawPaint(paint);


        bitmap = Bitmap.createScaledBitmap(bitmap, convertWidth, convertHighet, true);

        paint.setColor(Color.BLUE);
        canvas.drawBitmap(bitmap, 0, 0 , null);
        document.finishPage(page);

        File file = new File(Environment.getExternalStorageDirectory(),jobName);
        try {
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
                 try {
                    document.writeTo(new FileOutputStream(file));
                }catch (Exception e){
                    Log.d(TAG, "newWayToPDF: "+e.getLocalizedMessage());
                }







       /* try {
            File.createTempFile(jobName+".pdf",path);
            document.writeTo(new FileOutputStream(filePath));
            Toast.makeText(this, "Save", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Log.d(TAG, "newWayToPDF: "+e.getLocalizedMessage());
            Toast.makeText(this, "Something wrong: " + e.toString(), Toast.LENGTH_LONG).show();
        }*/

        // close the document
        document.close();


    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void PrintTheWebPage(WebView webView) {

        // set printBtnPressed true
        printBtnPressed = true;

        // Creating  PrintManager instance
        PrintManager printManager = (PrintManager) this
                .getSystemService(Context.PRINT_SERVICE);

        // setting the name of job
        String jobName;
        if (itsA.equals("7/12")){

            if (containsServeNo.equals("no")){
                jobName =saatBaaraHolderPerson.getFullname()+" || ७/१२ "+"हॅलो कृषी अॅप";
            }else {
                jobName ="गट क्र : "+serveNoResponceHolder.getSno()+" || ७/१२ "+"हॅलो कृषी अॅप";
            }


        }else {

            if (containsServeNo != null){
                if (containsServeNo.equals("no")){
                    jobName =eightAPersonHolder.getFull_name()+" || ८अ "+"हॅलो कृषी अॅप";
                }else {
                    jobName ="खते क्र : "+khataNoHolderFor8A.getKhata_no()+" || ८अ "+"हॅलो कृषी अॅप";
                }
            }else {
                jobName =eightAPersonHolder.getFull_name()+" || ८अ "+"हॅलो कृषी अॅप";
            }




        }

        // Creating  PrintDocumentAdapter instance
        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter(jobName);

        // Create a print job with name and adapter instance
        assert printManager != null;
        printJob = printManager.print(jobName, printAdapter,
                new PrintAttributes.Builder().build());
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (printJob != null && printBtnPressed) {
            printBtnPressed = false;
        }
    }

    private void getEightAFinally(String fromFlag ) {

        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/8a.aspx";
        StringRequest  stringRequest = new StringRequest(Request.Method.POST, link, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.d(TAG, "getEightAFinally: "+response);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {


                        getImageOFSaatBaara(response,fromFlag);

                    }
                });
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("callCapchaCall", "VolleyError: "+error.getMessage());
                Toast.makeText(FinalResultActivity.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();

            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();

                Log.d("callCapchaCallCCCCCCC", "getHeaders:nextCallToServer "+websiteCookie);


                params.put("Content-Type","application/x-www-form-urlencoded");
                params.put("User-Agent","Mozilla/5.0");
                params.put("Cookie",websiteCookie);
                params.put("Host","bhulekh.mahabhumi.gov.in");
                params.put("Referer","https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/8a.aspx");
                params.put("Accept","text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");
                return params;
            }

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String,String> hashMap = new HashMap<>();

                hashMap.put("__LASTFOCUS","");
                hashMap.put("__VIEWSTATE", VIEWSTATE);
                hashMap.put("__VIEWSTATEGENERATOR",__VIEWSTATEGENERATOR);
                hashMap.put("__EVENTTARGET","");
                hashMap.put("__EVENTARGUMENT","");
                hashMap.put("__EVENTVALIDATION",__EVENTVALIDATION);
                hashMap.put("ctl00$ContentPlaceHolder1$txtCaptcha",capchaEd.getText().toString());
                hashMap.put("ctl00$ContentPlaceHolder1$txtOTP","");
                hashMap.put("ctl00$ContentPlaceHolder1$Button1", "Verify Captcha to view 8a");

                return hashMap;
            }
        };

        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);


        //RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(stringRequest);

    }

    void downloadImage(){

        Query firebaseFirestore = FirebaseFirestore.getInstance().collection("Userinfo")
                .whereEqualTo("userID",FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);

        firebaseFirestore.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    UserInfo userInfo = documentSnapshot.toObject(UserInfo.class);
                    userInfo.setDocID(documentSnapshot.getId());
                    uploadSatBara(userInfo);
                }
            }
        });

    }

    private void uploadSatBara(UserInfo userInfo) {
        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("imageUrl",saatBaraImageLink);
        hashMap.put("villageName",villageHolder.getVillage_name());
        hashMap.put("talukName",talukaHolder.getDtname());
        hashMap.put("jilhaName",districtHolder.getName());

        if (itsA.equals("7/12")){
            hashMap.put("personeName",saatBaaraHolderPerson.getFullname());
        }else {
            hashMap.put("personeName",eightAPersonHolder.getFull_name());
        }


        CollectionReference firebaseFirestore = FirebaseFirestore.getInstance().collection("Userinfo").document(userInfo.getDocID())
                .collection("SaatBaara");

        firebaseFirestore.add(hashMap).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                    if (task.isSuccessful()){
                        Toast.makeText(FinalResultActivity.this, "Save..", Toast.LENGTH_SHORT).show();
                    }
             }
        });
    }

    private void getImageOFSaatBaara(String responce, String fromFlag) {

        if (responce.contains("alert('Invalid / चुकीचा Captcha ');")){
            Log.d(TAG, "getImageOFSaatBaara: inside");
            if (!fromFlag.equals("fromAuto")){
                Toast.makeText(FinalResultActivity.this, "Invalid / चुकीचा  Captcha", Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }

            callCapchaCall();


        }else{

            capchaLayout.setVisibility(View.GONE);
            webviewLayout.setVisibility(View.VISIBLE);
            webview.loadDataWithBaseURL("https://bhulekh.mahabhumi.gov.in/",responce,"text/html",null,"https://bhulekh.mahabhumi.gov.in/");
            progressDialog.dismiss();


            Log.d(TAG, "getImageOFSaatBaara: "+responce);


            Log.d(TAG, "getImageOFSaatBaara: outside");
        }


        /*Document document = Jsoup.parse(responce);
        String style = document.getElementById("ctl00_ContentPlaceHolder1_captchaOTP_test").attr("style");
        Log.d(TAG, "generatePDF: "+style);

        if (style.equals("visibility:visible")){


            if (!fromFlag.equals("fromAuto")){
                Toast.makeText(FinalResultActivity.this, "Invalid / चुकीचा  Captcha", Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }

            callCapchaCall();
        }else {
            capchaLayout.setVisibility(View.GONE);
            webviewLayout.setVisibility(View.VISIBLE);
            webview.loadDataWithBaseURL("https://bhulekh.mahabhumi.gov.in/",responce,"text/html",null,"https://bhulekh.mahabhumi.gov.in/");
            progressDialog.dismiss();

        }*/

    }

    List<Integer> excludingNumbers;


    public int getRandomNumber(int start, int end, List<Integer> excludingNumbers) {

        int[] range = new int[0];
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            range = IntStream.rangeClosed(start, end).toArray();
        }
        List<Integer> rangeExcluding = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            rangeExcluding = Arrays.stream( range ).boxed().collect( Collectors.toList() );
        }

        rangeExcluding.removeAll(excludingNumbers);
        int newRandomInt = new Random().nextInt(rangeExcluding.size());

        return rangeExcluding.get(newRandomInt);
    }


    private void  getSaatBaaraFinally(String fromFlag) {

        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/pg712_changes.aspx";
        StringRequest  stringRequest = new StringRequest(Request.Method.POST, link, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        Log.d(TAG, "NewTypeResoponce: "+response);

                        if (response.contains("Invalid / चुकीचा  Captcha")){

                            Log.d("CHETANH", "NewTypeResoponce"+" inside");

                            if (!fromFlag.equals("fromAuto")){
                                Toast.makeText(FinalResultActivity.this, "Invalid / चुकीचा  Captcha", Toast.LENGTH_SHORT).show();
                                progressDialog.dismiss();
                            }


                            callCapchaCall();

                        }else if (response.contains("alert('Counters could not be fetched due to too many users connected.(B) Object reference not set to an instance of an object.')")){

                            //progressDialog.dismiss();
                            Log.d("Lalalala", " 1 "+retryCountForSatBara);
                          //  Toast.makeText(FinalResultActivity.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();
                            /* onBackPressed();*/

                            if (retryCountForSatBara<3){

                                if (retryCountForSatBara == 0){

                                    getNewCookies();


                                  //  Log.d("callCapchaCallCCCCCCC", " calling From Me "+websiteCookie);

                                }else if(retryCountForSatBara == 1){
                                    getNewCookies();

                                }else if (retryCountForSatBara == 2){
                                    getNewCookies();

                                }
                             //   callToFirstServer(getRandomString(6));

                                try {
                                    getListOfUtaraHolders();
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                retryCountForSatBara++;
                            }else {
                                 retryCountForSatBara=0;
                            }




                        } else {



                            Document document = Jsoup.parse((String)response);
                            //   String image3 = document.getElementById("Image3").attr("src");
                            String image3 = document.getElementById("ctl00_ContentPlaceHolder1_Img712").attr("src");
                            Log.d("CHETANH", "NewTypeResoponce: "+image3);

                            capchaLayout.setVisibility(View.GONE);
                            webviewLayout.setVisibility(View.VISIBLE);
                            //webview.loadDataWithBaseURL("https://bhulekh.mahabhumi.gov.in/",response,"text/html",null,"https://bhulekh.mahabhumi.gov.in/");


                         //   loadWebView(image3.replace("data:image/gif;base64,",""));
                            loadWebView(image3);


                            progressDialog.dismiss();
                        }

                    }
                });
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                getSaatBaaraFinally(fromFlag);
            //    Toast.makeText(FinalResultActivity.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();
                Log.d("Lalalala", " 2 "+retryCountForSatBara);
                if (retryCountForSatBara<3){
                    getSaatBaaraFinally(fromFlag);
                    retryCountForSatBara++;
                }else {
                    progressDialog.dismiss();
                    Toast.makeText(FinalResultActivity.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();
                    retryCountForSatBara=0;
                }


                Log.d("onErrorResponse", "VolleyError: "+error.getMessage());
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();

                Log.d("callCapchaCallCCCCCCC", "getHeaders:nextCallToServer "+websiteCookie);
                Log.d("CookiesAAA", "7 "+websiteCookie);

                params.put("Content-Type","application/x-www-form-urlencoded");
                params.put("User-Agent","Mozilla/5.0");
                params.put("Cookie",websiteCookie);
                params.put("Host","bhulekh.mahabhumi.gov.in");
                params.put("Referer","https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/pg712_changes.aspx");
           //        params.put("Accept","text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");
                return params;
            }

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String,String> hashMap = new HashMap<>();
                hashMap.put("__LASTFOCUS","");
                hashMap.put("__EVENTTARGET","");
                hashMap.put("__EVENTARGUMENT","");
                hashMap.put("__VIEWSTATE", VIEWSTATE);
                hashMap.put("__VIEWSTATEGENERATOR",__VIEWSTATEGENERATOR);
                hashMap.put("__EVENTVALIDATION",__EVENTVALIDATION);
              //  hashMap.put("txtCaptcha",capchaEd.getText().toString().toLowerCase(Locale.ROOT));

                hashMap.put("ctl00$ContentPlaceHolder1$txtCaptcha",capchaEd.getText().toString().toLowerCase(Locale.ROOT));
                hashMap.put("ctl00$ContentPlaceHolder1$txtOTP","");
                hashMap.put("ctl00$ContentPlaceHolder1$Button1", "Verify Captcha to view 7/12");
                return hashMap;
            }
        };

        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);


     //   RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(stringRequest);

    }



    public void getListOfUtaraHolders() throws JSONException {

        JSONObject   jsonBodyA = new JSONObject();
        jsonBodyA.put("ptxt","1");
        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/getSnos";

        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBodyA, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {
                Log.d(TAG, "parseNetworkResponseCHETAN: call Method");
                callToFirstServer(getRandomString(6));
            }
        }, new Response.ErrorListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("parseNetworkResponseCHETAN", "onErrorResponse: "+error);
                try {
                    getListOfUtaraHolders();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }){
            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                List<String> list = new ArrayList<>();
                for (Header header : response.allHeaders){
                    if (header.getName().equals("Set-Cookie")){
                        String  s = header.getValue().replaceAll(" path=/;","");
                        s = s.replace("path=/","");
                        s= s.replace("secure; HttpOnly; SameSite=Lax","");
                        list.add(s);
                    }

                }
                websiteCookie = list.get(0)+""+list.get(1).replace(";","").replace(" ","");
                Log.d(TAG, "parseNetworkResponseCHETAN: "+websiteCookie);
                return super.parseNetworkResponse(response);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();
                params.put("Content-Type","application/json; charset=utf-8");
                return params;
            }
        };

        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);


     //   RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(jsonObjectRequest);

    }




    private void loadWebView(String finalPDFlink) {

        Log.d(TAG, "loadWebView: "+finalPDFlink);

        webview.post(new Runnable() {
            public void run() {
                webview.loadData("<!DOCTYPE html>\n" +
                                "<html>\n" +
                                "  <head>\n" +
                                "     <meta charset=UTF-8>\n" +
                                "    <title>'Hello, world!' base64 example</title>\n" +
                                "   </head>\n" +
                                "  <body>\n" +
                                "   <canvas id=the-canvas style=border:1px  solid black></canvas>\n" +
                                "   <img src=\""+finalPDFlink+"\">\n" +
                                "</body>\n" +
                                "</html>",
                        "text/html", "UTF-8");
            }
        });
    }


    public void callToFirstServer(String randomString) {
        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);



        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/getR1.aspx?r1="+randomString;
        Log.d(TAG, "callToServer: "+link);
        StringRequest  stringRequest = new StringRequest(Request.Method.POST, link, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                Log.d("callToServerR1", "randomStringResponse: "+response);
                callToServer(getRandomString(6));

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("callToServer", "onErrorResponse: "+error.getLocalizedMessage());
            }
        }){
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {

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
                return super.parseNetworkResponse(response);
            }
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                //Log.d("parseNetworkResponse", "getHeaders: "+websiteCookie);
                Log.d("CookiesAAA", "2 "+websiteCookie);

                Map<String,String> params = new HashMap<String, String>();
                params.put("Content-Type","application/json; charset=utf-8");
                params.put("User-Agent","Mozilla/5.0");
                params.put("Cookie",websiteCookie);
                return params;
            }
        };
     //   RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(stringRequest);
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




    public static String getRandomString(final int sizeOfRandomString) {
        final Random random=new Random();
        final StringBuilder sb=new StringBuilder(sizeOfRandomString);
        for(int i=0;i<sizeOfRandomString;++i)
            sb.append(ALLOWED_CHARACTERS.charAt(random.nextInt(ALLOWED_CHARACTERS.length())));
        return sb.toString();

     /*   String generatedString = RandomStringUtils.randomAlphabetic(sizeOfRandomString);
        return generatedString.toLowerCase(Locale.ROOT);*/

    }

    public void callToServer(String randomString) {


        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);


        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/getR1.aspx?r2="+randomString;
        Log.d(TAG, "callToServer: "+link);
        StringRequest  stringRequest = new StringRequest(Request.Method.POST, link, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {

                if (itsA.equals("8A")){
                    nextCallToServerFor8A();
                }else {
                    nextCallToServer();
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("callToServer", "onErrorResponse: "+error.getLocalizedMessage());
            }
        }){
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {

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

                Log.d("parseNetworkResponse", "onCreate: "+websiteCookie);
                return super.parseNetworkResponse(response);
            }
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Log.d("parseNetworkResponse", "getHeaders: "+websiteCookie);
                Log.d("CookiesAAA", "3 "+websiteCookie);
                Map<String,String> params = new HashMap<String, String>();
                params.put("Content-Type","application/json; charset=utf-8");
                params.put("User-Agent","Mozilla/5.0");
                params.put("Cookie",websiteCookie);
                return params;
            }
        };
      //  RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(stringRequest);
    }

    private void nextCallToServerFor8A() {
        JSONObject jsonBody = new JSONObject();
        try {

            if (containsServeNo != null){
                if (containsServeNo.equals("yes")){
                    jsonBody.put("kno",khataNoHolderFor8A.getKhata_no());
                }else {
                    jsonBody.put("kno",eightAPersonHolder.getKhata_no());
                }
            }else {
                jsonBody.put("kno",eightAPersonHolder.getKhata_no());
            }


            String number = String.valueOf((long) Math.floor(Math.random() * 9_000_000_000L) + 1_000_000_000L);

            number = number.substring(1);
            String firstDigit = String.valueOf(getRandomNumber(7,9));
            number = firstDigit+number;


            jsonBody.put("vid",villageHolder.getCcode());
            jsonBody.put("dn",districtHolder.getName());
            jsonBody.put("tn",talukaHolder.getDtname());
            jsonBody.put("vn",villageHolder.getVillage_name());

         /*   jsonBody.put("tc",talukaHolder.getTalukacode());
            jsonBody.put("dc",districtHolder.getId());*/

            jsonBody.put("did",districtHolder.getId());
            jsonBody.put("tid",talukaHolder.getTalukacode());
            jsonBody.put("mno",number);
          //  jsonBody.put("mno", "9860856524");    //   ही बाकी आहे लिहायचे याचा मुले एरर आले होते.
            jsonBody.put("divisionName", vibhagHolder.getName()+" विभाग");


        } catch (JSONException e) {
            e.printStackTrace();
        }

        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/call8a";

        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {
                Log.d("nextCallToServer", "JsonObjectRequest: "+json);

                callCapchaCall();

            }
        }, new Response.ErrorListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onErrorResponse(VolleyError error) {
                 Log.d("nextCallToServer", "onErrorResponse: "+error.getLocalizedMessage());
            }


        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();

                Log.d(TAG, "getHeaders:callCapchaCall "+websiteCookie);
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



       // RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(jsonObjectRequest);
    }

    public int getRandomNumber(int min, int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }

    private void nextCallToServer() {
        JSONObject jsonBody = new JSONObject();
        try {

            if (containsServeNo.equals("yes")){
                jsonBody.put("sno",serveNoResponceHolder.getSnov());
            }else {
                jsonBody.put("sno",saatBaaraHolderPerson.getSurveypins());
            }



            String number = String.valueOf((long) Math.floor(Math.random() * 9_000_000_000L) + 1_000_000_000L);

            number = number.substring(2);
            String firstDigit = String.valueOf(getRandomNumber(7,9));


            number = "91"+number;

            Log.d("myContact", "nextCallToServer: "+number);

            Log.d("myContact", "nextCallToServer: "+websiteCookie);

            jsonBody.put("vid",villageHolder.getCcode());
            jsonBody.put("dn",districtHolder.getName());
            jsonBody.put("tn",talukaHolder.getDtname());
            jsonBody.put("vn",villageHolder.getVillage_name());
            jsonBody.put("tc",talukaHolder.getTalukacode());
            jsonBody.put("dc",districtHolder.getId());
            jsonBody.put("did",districtHolder.getId());
            jsonBody.put("tid",talukaHolder.getTalukacode());
            jsonBody.put("mno",number);
            jsonBody.put("Language","mr_in");
            jsonBody.put("divisionName",vibhagHolder.getName()+" विभाग");
            jsonBody.put("LanguageName","Marathi");




        } catch (JSONException e) {
            e.printStackTrace();
        }

        String link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx/call712";

        JsonObjectRequest jsonObjectRequest  = new JsonObjectRequest(Request.Method.POST, link, jsonBody, new Response.Listener<JSONObject>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(JSONObject json) {
                 Log.d("nextCallToServer", "JsonObjectRequest: "+json);

               callCapchaCall();

            }
        }, new Response.ErrorListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onErrorResponse(VolleyError error) {
             //   nextCallToServer();
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                Toast.makeText(FinalResultActivity.this, "क्षमस्व! सरकारी सर्वर डाऊन असल्याने आपल्याला सेवा देण्यास आम्हाला व्यत्यय येत आहे. कृपया पुन्हा प्रयत्न करा.", Toast.LENGTH_LONG).show();
            }


        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();
                Log.d("CookiesAAA", "5 "+websiteCookie);
                Log.d(TAG, "getHeaders:callCapchaCall "+websiteCookie);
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




        //RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(jsonObjectRequest);
    }

    private void callCapchaCall() {

        String link;
        if (itsA.equals("7/12")){
            link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/pg712_changes.aspx";
        }else {
            link = "https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/8a.aspx";
        }

        StringRequest  stringRequest = new StringRequest(Request.Method.GET, link, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                getCapcha(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(FinalResultActivity.this, "Error", Toast.LENGTH_SHORT).show();

                Log.d("callCapchaCall", "VolleyError: "+error.getLocalizedMessage());
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();

                Log.d("callCapchaCallCCCCCCC", "getHeaders:nextCallToServer "+websiteCookie);
                Log.d("CookiesAAA", "6 "+websiteCookie);
                params.put("Content-Type","application/json; charset=utf-8");
                params.put("User-Agent","Mozilla/5.0");
                params.put("Cookie",websiteCookie);
                params.put("Host","bhulekh.mahabhumi.gov.in");
                params.put("Referer","https://bhulekh.mahabhumi.gov.in/"+vibhagHolder.getCall()+"/Home.aspx");
                params.put("Accept","text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");
                return params;
            }
        };

        OkHttpClient okHttpClient = getUnsafeOkHttpClient();

        // Create a custom HurlStack
        HurlStack hurlStack = new HurlStack(null, okHttpClient.sslSocketFactory());

        // Create a custom Volley RequestQueue
        RequestQueue queue = Volley.newRequestQueue(this, hurlStack);


     //   RequestQueue queue = Volley.newRequestQueue(FinalResultActivity.this);
        queue.add(stringRequest);
    }

    private void getCapcha(String response) {

        Log.d(TAG, "getCapcha: "+response);

        Document document = Jsoup.parse((String)response);
     //   String image3 = document.getElementById("Image3").attr("src");
        String image3 = document.getElementById("ctl00_ContentPlaceHolder1_Image3").attr("src");
        Glide.with(FinalResultActivity.this).load(image3).into(capcha);
        loadingForCapcha.setVisibility(View.GONE);



        VIEWSTATE =    document.getElementsByAttributeValue("name","__VIEWSTATE").attr("value");
        __VIEWSTATEGENERATOR =    document.getElementsByAttributeValue("name","__VIEWSTATEGENERATOR").attr("value");
        __EVENTVALIDATION =    document.getElementsByAttributeValue("name","__EVENTVALIDATION").attr("value");


        detect(image3);

    }

/*    private void detect(String image3) {
        TextRecognizer textRecognizer = new TextRecognizer.Builder(FinalResultActivity.this).build();
        Glide.with(this)
                .asBitmap()
                .load(image3)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Frame frame = new Frame.Builder().setBitmap(resource).build();
                        SparseArray<TextBlock> sparseArray = textRecognizer.detect(frame);
                        StringBuilder stringBuilder = new StringBuilder();
                        for (int i=0;i<sparseArray.size();i++){
                            TextBlock textBlock = sparseArray.get(i);
                            String  s = textBlock.getValue();
                            Log.d(TAG, "onResourceReady: "+s);
                            stringBuilder.append(s);
                        }

                        capchaEd.setText(stringBuilder);
                        progressDialog.show();

                            if (itsA.equals("7/12")){
                                getSaatBaaraFinally();
                            }else {
                                getEightAFinally();
                            }

                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                    }
                });
    }*/

    private void detect(String image3) {

        Glide.with(FinalResultActivity.this)
                .asBitmap()
                .load(image3)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        Log.d(TAG, "onResourceReady: outside");

                        textScanner.load(resource).getCallback(new TextExtractCallback() {
                            @Override
                            public void onGetExtractText(List<String> list) {
                                Log.d(TAG, "onResourceReady: inside"+list);
                                String readValue = null;
                                for (String s : list){
                                    readValue = s;
                                    countFlag = 2;
                                }
                                String finalReadValue = readValue;
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            capchaEd.setText(finalReadValue);
                                            progressDialog.show();

                                        }catch (Exception e){
                                            Log.d(TAG, "runrunOnUiThread: "+e.getLocalizedMessage());
                                        }

                                    }
                                });
                                if (itsA.equals("7/12")){
                                    getSaatBaaraFinally("fromAuto");
                                }else {
                                    getEightAFinally("fromAuto");
                                }
                            }

                        });

                        if(countFlag == 1){

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        capchaEd.setText(getRandomString(5));
                                        progressDialog.show();
                                    }catch (Exception e){
                                        Log.d(TAG, "runrunOnUiThread: "+e.getLocalizedMessage());
                                    }

                                }
                            });
                            if (itsA.equals("7/12")){
                                getSaatBaaraFinally("fromAuto");
                            }else {
                                getEightAFinally("fromAuto");
                            }


                        }else {
                            Log.d(TAG, "onResourceReady: calling from Flag flase");
                        }

                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        Log.d(TAG, "onLoadCleared: ");
                    }
                });

    }

}