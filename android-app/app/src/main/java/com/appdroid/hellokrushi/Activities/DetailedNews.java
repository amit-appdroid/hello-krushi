package com.appdroid.hellokrushi.Activities;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.text.Html;
import android.text.format.Formatter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Adapter.HorizontalNewsAdapter;
import com.appdroid.hellokrushi.Holder.AppHolder;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.TtsEngine;
import com.appdroid.hellokrushi.Utils.constant.AppConstant;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.kwabenaberko.openweathermaplib.model.common.Main;
import com.makeramen.roundedimageview.RoundedImageView;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.Branch;
import io.branch.referral.util.LinkProperties;


public class DetailedNews extends AppCompatActivity {

    private static final String TAG = "appdroid";
    RoundedImageView postImg;
    NewsHolder newsHolder;

    TextView headLine,detaildpart1,detaildpart2,detaildpart3,detaildpart4,detaildpart5;
    CircleImageView whatsappJoinUs, telegramContactUs, facebookContactUs, twitterContactUs, instagramContactUs, youtubeContactUs;

    RecyclerView recyclerView;
    LinearLayoutManager manager;
    HorizontalNewsAdapter adepter;
    List<NewsHolder> newsList;

    private boolean isTtsPlaying = false;
    private String ttsText;

    Boolean isScrolling = true;
    int previoustotal;
    int page =1;
    int currentItems, totalItems,scrollOutItems;

    private LinearLayout ladViewPara4;

    ImageView whatsapp, telegram, share, back;
    Dialog dialog, fontDialog, fontSizeDialog;
    RelativeLayout mukta, poppins, kalam, hind, laila, sarpanch, karma, teko;
    RelativeLayout sixteen, eighteen, twenty, twentyTwo, twentyFour, twentySix;
    RelativeLayout videoLayout;
    Date today;
    private TtsEngine ttsEngine;

    SharedPreferences sharedPreferences,fontSharedPref;


    TextView txtAudio;
    ImageView speaker, audioSetting;

    RelativeLayout progress_layout;

    WebView webView;
    private AdView mAdView;


    WebView twiteWebWiew;
    WebSettings webSettings;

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

    private void initAdmob() {
        MobileAds.initialize(DetailedNews.this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {


                AdRequest adRequest = new AdRequest.Builder().build();
                mAdView.loadAd(adRequest); // rewmain

            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Branch.getAutoInstance(this);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_detailed_news);
        webView = findViewById(R.id.webView);
        mAdView = findViewById(R.id.adView);

        twiteWebWiew = findViewById(R.id.twiteWebWiew);
        webSettings = twiteWebWiew.getSettings();
        twiteWebWiew.setWebChromeClient(new WebChromeClient());

        twiteWebWiew.setHorizontalScrollBarEnabled(false);
        twiteWebWiew.setVerticalScrollBarEnabled(false);
        twiteWebWiew.setScrollContainer(false);



        webSettings.setDefaultFixedFontSize(18);
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setDefaultTextEncodingName("UTF-8");

        webSettings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
        webSettings.setUseWideViewPort(false);


        twiteWebWiew.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Handle the URL here
                // Return true to indicate that the URL has been handled, or false to let the WebView handle it


                return true;
            }
        });

        initAdmob();
        ttsEngine = new TtsEngine(this);

        progress_layout = findViewById(R.id.progress_layout);

        videoLayout = findViewById(R.id.videoLayout);

        videoLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://youtu.be/"+newsHolder.getVideo()));
                startActivity(intent);
            }
        });

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());



        whatsappJoinUs = findViewById(R.id.contactUsWhatsapp);
        telegramContactUs = findViewById(R.id.contactUsTelegram);
        facebookContactUs = findViewById(R.id.facebookContactUs);
        twitterContactUs = findViewById(R.id.twitterContactUs);
        youtubeContactUs = findViewById(R.id.youtubeContactUs);
        instagramContactUs = findViewById(R.id.instagramContactUs);

        txtAudio = findViewById(R.id.txtAudio);
        speaker = findViewById(R.id.speaker);
        audioSetting = findViewById(R.id.audioSetting);

        today = new Date();

        sharedPreferences  = getSharedPreferences("info",MODE_PRIVATE);
        fontSharedPref = getSharedPreferences("font",MODE_PRIVATE);

        FirebaseDynamicLinks.getInstance()
                .getDynamicLink(getIntent())
                .addOnSuccessListener(this, new OnSuccessListener<PendingDynamicLinkData>() {
                    @Override
                    public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                        // Get deep link from result (may be null if no link is found)
                   /*     Uri deepLink = null;
                        if (pendingDynamicLinkData != null) {
                            deepLink = pendingDynamicLinkData.getLink();

                            String s = String.valueOf(deepLink);

                            Log.d(TAG, "onSuccess: "+s);
                            String numberOnly = s.replaceAll("[^0-9]", "");
                            Log.d(TAG, "onSuccess: "+numberOnly);

                            getSinglePost(numberOnly);

                        }*/

                        Intent intent = getIntent();
                        String action = intent.getAction();


                        if (action.equals("fromLink")){

                            String numberOnly =   getIntent().getStringExtra("postId");
                            getSinglePost(numberOnly);

                        } else {


                            if (action.equals("insideApp")){
                                newsHolder = (NewsHolder) intent.getSerializableExtra("all");

                                ttsText = new StringBuilder(Html.fromHtml(newsHolder.getTitle()))
                                        .append(AppConstant.DOT).append(Html.fromHtml(newsHolder.getContent())).toString();

                                headLine.setText(Html.fromHtml("<b>"+newsHolder.getTitle()+"</b>"));

                                Log.d("chetanGirnare", "onSuccess: "+newsHolder.getContent());

                                String onlyVideoID = StringUtils
                                        .substringBetween(newsHolder.getContent(),"https://www.youtube.com/embed/","?");
                                Log.d("chetanGirnare", "onSuccess: "+onlyVideoID);

                                newsHolder.setVideo(onlyVideoID);

                                if (newsHolder.getVideo()!= null){
                                    if (newsHolder.getVideo().equals("")){
                                        videoLayout.setVisibility(View.GONE);

                                    }else {
                                        videoLayout.setVisibility(View.VISIBLE);
                                    }
                                }

                                Glide.with(DetailedNews.this).load(newsHolder.getFeature_image()).into(postImg);

                                String para1 = "";
                                String para2 = "";
                                String para3 = "";
                                String para4 = "";
                                String para5 = "";


                                String tableText = StringUtils.substringBetween(newsHolder.getContent(),"<table class=\"table custom-table\">","</table>");
                                if (tableText == null){
                                    webView.setVisibility(View.GONE);
                                }
                                tableText = "<table class=\"table custom-table\">"+tableText+"</table>";

                                webView.setWebViewClient(new WebViewClient());
                                webView.loadDataWithBaseURL(null, tableText, "text/html", "UTF-8", null);

                                newsHolder.setContent(StringUtils.remove(newsHolder.getContent(),tableText));

                                if (newsHolder.getContent().contains("<blockquote")){

                                    String s = StringUtils.substringBetween(newsHolder.getContent(),"<blockquote","</script>");

                                    String finalAfterRemove = StringUtils.remove(newsHolder.getContent(),s);

                                    newsHolder.setContent(finalAfterRemove);
                                    newsHolder.setTweet("<blockquote"+s+"</script></p>");

                                    twiteWebWiew.loadDataWithBaseURL("https://twitter.com", newsHolder.getTweet(), "text/html", "utf-8", null);

                                }else {
                                    twiteWebWiew.setVisibility(View.GONE);
                                }

                                String[] arr = newsHolder.getContent().split("\n");

                                Log.d(TAG, "onSuccess:AAAAAAA "+newsHolder.getId());

                                for (int i = 0 ;i<arr.length;i++){
                                    if (i==0){
                                        para1 = arr[i];
                                        //loadNativeAd1();
                                        String s = StringUtils.remove(para1,"\n");
                                        detaildpart1.setText(Html.fromHtml(s));
                                    }else if (i==1){
                                        para2 = arr[i];
                                        String s = StringUtils.remove(para2,"\n");
                                        detaildpart2.setText(Html.fromHtml(s));
                                        //getLocalAdforInsideArticlesPara2();
                                        //adcLoad();
                                        // loadNativeAd2();
                                    }else if (i==2){
                                        Log.d(TAG, "onSuccess: para 3 loaded");
                                        //loadNativeAdForPara3();
                                        para3 = arr[i];
                                        String s = StringUtils.remove(para3,"\n");
                                        detaildpart3.setText(Html.fromHtml(s));
                                        //getLocalAdforInsideArticlesPara3();
                                        //loadNativeAd3();
                                    }else if (i==3){
                                        //loadNativeAdForPara4();
                                        para4 = arr[i];
                                        //loadNativeAd4();
                                        String s = StringUtils.remove(para4,"\n");
                                        detaildpart4.setText(Html.fromHtml(s));
                                        //getLocalAdforInsideArticlesPara4();
                                    }else {
                                        para5 = para5+" "+arr[i];
                                        detaildpart5.setText(Html.fromHtml(para5));
                                    }

                                    allAboutWebView();


                                }

                                //    Log.d(TAG+"chetan", "onSuccess: "+arr.length);


                            }else{
                                //   String link = getIntent().getStringExtra("postID");
                                getSinglePost(getIntent().getAction());
                                Log.d("FirebaseMassaging", "getSinglePost: fromIzoto");
                            }
                        }
                    }
                })
                .addOnFailureListener(this, new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d("SSSSSSSSS", "getDynamicLink:onFailure", e);
                    }
                });

        {
            whatsapp = findViewById(R.id.whatsapp);
            telegram = findViewById(R.id.telegram);
            share = findViewById(R.id.share);
            back = findViewById(R.id.back);
            /*font = findViewById(R.id.font);
            fontSize = findViewById(R.id.fontSize);*/

            detaildpart1 = findViewById(R.id.detaildpart1);
            detaildpart2 = findViewById(R.id.detaildpart2);
            detaildpart3 = findViewById(R.id.detaildpart3);
            detaildpart4 = findViewById(R.id.detaildpart4);
            detaildpart5 = findViewById(R.id.detaildpart5);

            postImg = findViewById(R.id.newsImg);
            headLine = findViewById(R.id.newsHeadline);

            recyclerView = findViewById(R.id.recyclerView);
            recyclerView.hasFixedSize();
            manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            recyclerView.setLayoutManager(manager);

            newsList = new ArrayList<>();
            extractPost(getString(R.string.brecking_cat));

            adepter = new HorizontalNewsAdapter(newsList, this);
            recyclerView.setAdapter(adepter);

            dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setContentView(R.layout.progress_dialog);


        }



        txtAudio.setText(Html.fromHtml("हि बातमी ऐकण्याकरिता <b><u>येथे क्लिक</u></b> करा."));
        txtAudio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isTtsPlaying) {
                    ttsEngine.releaseEngine();
                    isTtsPlaying = false;
                    speaker.setImageResource(R.drawable.ic_speaker);
                }else{
                    toggleTtsPlay();
                    speaker.setImageResource(R.drawable.ic_mute_speaker);
                }
               /* Intent intent1 = new Intent(Intent.ACTION_VIEW);
                intent1.setData(Uri.parse("https://www.google.com/readit?url="+newsHolder.getLink()));
                startActivity(intent1);*/


            }
        });
        speaker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isTtsPlaying) {
                    ttsEngine.releaseEngine();
                    isTtsPlaying = false;
                    speaker.setImageResource(R.drawable.ic_speaker);
                }else{
                    toggleTtsPlay();
                    speaker.setImageResource(R.drawable.ic_mute_speaker);
                }
               /* Intent intent1 = new Intent(Intent.ACTION_VIEW);
                intent1.setData(Uri.parse("https://www.google.com/readit?url="+newsHolder.getLink()));
                startActivity(intent1);*/
            }
        });

        audioSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setAction("com.android.settings.TTS_SETTINGS");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });


        {


            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onBackPressed();
                }
            });


            whatsapp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.show();
                    ganerateShareLinkForWhatsApp(newsHolder, "w");
                }
            });

            telegram.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    dialog.show();
                    ganerateShareLinkForWhatsApp(newsHolder, "t");
                }
            });

            share.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.show();
                    ganerateShareLinkForWhatsApp(newsHolder, "all");
                }
            });
        }


        telegramContactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://t.me/hellokrushi";
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            }
        });

        facebookContactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://www.facebook.com/hellokrushi/";
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            }
        });

        twitterContactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://twitter.com/HelloKrushi?s=09";
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            }
        });

        instagramContactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://www.instagram.com/hellokrushi/";
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            }
        });

        youtubeContactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = "https://youtube.com/channel/UC-Qhff5UIrJ2zNhJjZZSfbw";
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            }
        });

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try  {
                    // getMobileIPAddress();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        thread.start();
        //  getLocal    IpAddress();
    }

    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(DetailedNews.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            super.onBackPressed();
        }

    }

    private void allAboutWebView() {

        SharedPreferences editor = getSharedPreferences("Links",MODE_PRIVATE);



        webView = findViewById(R.id.webView1);
        webView.setWebViewClient(new WebViewClient());

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        // Load a website
        String url = editor.getString("link2","");
        webView.loadUrl(url);

    }





    private void getSinglePost(String URL) {
        Log.d("FirebaseMassaging", "getSinglePost: "+URL);
        String url = "https://hellokrushi.com/wp-json/wp/v2/posts/"+URL;
        RequestQueue queue = Volley.newRequestQueue(DetailedNews.this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    NewsHolder p = new NewsHolder();
                    JSONObject jsonObjectdata = response;
                    //Log.d("date", "onResponse: " + jsonObjectdata.getString("date"));

                    p.setDate(jsonObjectdata.getString("date"));

                    p.setId(jsonObjectdata.getLong("id"));

                    JSONObject titleObject = jsonObjectdata.getJSONObject("title");
                    p.setTitle(titleObject.getString("rendered"));

                    JSONObject shareLinkObj = jsonObjectdata.getJSONObject("guid");
                    p.setLink(shareLinkObj.getString("rendered"));

                    JSONObject contentObject = jsonObjectdata.getJSONObject("content");
                    p.setContent(contentObject.getString("rendered"));

                    JSONObject excerptObject = jsonObjectdata.getJSONObject("excerpt");
                    p.setExcerpt(excerptObject.getString("rendered"));
                    // p.setVideo(jsonObjectdata.getString("video"));
                    p.setFeature_image(jsonObjectdata.getString("jetpack_featured_media_url"));

                    newsHolder = p;

                    String onlyVideoID = StringUtils
                            .substringBetween(newsHolder.getContent(),"https://www.youtube.com/embed/","?");


                    Log.d("chetanGirnare", "onSuccess: "+onlyVideoID);


                    String newsData = newsHolder.getContent();



                    Log.d(TAG+"twittResult", "befor remove : "+newsHolder.getContent()+"\n\n\n\n");

                    if (newsHolder.getContent().contains("<blockquote")){

                        String s = StringUtils.substringBetween(newsHolder.getContent(),"<blockquote","</script>");

                        String finalAfterRemove = StringUtils.remove(newsHolder.getContent(),s);

                        newsHolder.setContent(finalAfterRemove);
                        newsHolder.setTweet("<blockquote"+s+"</script></p>");
                        Log.d(TAG+"twittResult", newsHolder.getTweet());



                        twiteWebWiew.loadDataWithBaseURL("https://twitter.com", newsHolder.getTweet(), "text/html", "utf-8", null);
                    }else {
                        twiteWebWiew.setVisibility(View.GONE);
                    }


                    newsHolder.setVideo(onlyVideoID);
                    if (newsHolder.getVideo()!= null){
                        if (newsHolder.getVideo().equals("")){
                            videoLayout.setVisibility(View.GONE);
                        }else {
                            videoLayout.setVisibility(View.VISIBLE);
                        }
                    }

                    ttsText = new StringBuilder(Html.fromHtml(newsHolder.getTitle()))
                            .append(AppConstant.DOT).append(Html.fromHtml(newsHolder.getContent())).toString();

                    headLine.setText(Html.fromHtml("<b>"+newsHolder.getTitle()+"</b>"));

                    Glide.with(DetailedNews.this).load(newsHolder.getFeature_image()).into(postImg);

                    String para1 = "";
                    String para2 = "";
                    String para3 = "";
                    String para4 = "";
                    String para5 = "";



                    String tableText = StringUtils.substringBetween(newsHolder.getContent(),"<table class=\"table custom-table\">","</table>");
                    if (tableText == null){
                        webView.setVisibility(View.GONE);
                    }
                    tableText = "<table class=\"table custom-table\">"+tableText+"</table>";

                    webView.setWebViewClient(new WebViewClient());
                    webView.loadDataWithBaseURL(null, tableText, "text/html", "UTF-8", null);

                    newsHolder.setContent(StringUtils.remove(newsHolder.getContent(),tableText));


                    String[] arr = newsHolder.getContent().split("\n");

                    for (int i = 0 ;i<arr.length;i++){
                        if (i==0){
                            para1 = arr[i];
                            //loadNativeAd1();
                            detaildpart1.setText(Html.fromHtml(para1));
                        }else if (i==1){
                            para2 = arr[i];
                            detaildpart2.setText(Html.fromHtml(para2));
                            //loadBannerAds2();
                            //loadNetivAdsForPara2();
                            //adcLoad();
                            // loadNativeAd2();
                        }else if (i==2){
                            Log.d(TAG, "onSuccess: para 3 loaded");
                            //loadBannerAds3();
                            //loadNativeAdForPara3();
                            //loadNativeAd3();
                            para3 = arr[i];
                            detaildpart3.setText(Html.fromHtml(para3));
                        }else if (i==3){
                            //loadNativeAdForPara4();
                            para4 = arr[i];
                            //loadNativeAd4();
                            detaildpart4.setText(Html.fromHtml(para4));
                            //loadBannerAds4();
                        }else {
                            para5 = para5+" "+arr[i];
                            detaildpart5.setText(Html.fromHtml(para5));
                        }

                        allAboutWebView();

                    }

                    Log.d("SSSSSSSSAAAAA@@@@@", "onResponse: "+p.getTitle());
                }catch (Exception e){

                }

            }
        },new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

            }
        });

        queue.add(request);
    }



    private void toggleTtsPlay() {
        if (isTtsPlaying) {
            ttsEngine.releaseEngine();
            isTtsPlaying = false;
        }else {
            ttsEngine.startEngine(ttsText);
            isTtsPlaying = true;
        }
        toggleTtsView();
    }

    public void ganerateShareLinkForWhatsApp(NewsHolder model, String platform) {
        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("news/" + model.getId())
                .setTitle(model.getTitle())
                .setContentDescription(model.getExcerpt())
                .setContentImageUrl(model.getFeature_image())
                .addContentMetadata("post_id", String.valueOf(model.getId()))
                .addContentMetadata("userId", "admin")
                .addContentMetadata("title", model.getTitle());

        ;

        LinkProperties lp = new LinkProperties()
                .setFeature("sharing")
                .setCampaign("news_share")
                .addControlParameter("$fallback_url", model.getLink()); // fallback to web post

        buo.generateShortUrl(this, lp, (url, error) -> {
            dialog.dismiss();
            if (error == null) {
                String shareLink = url;
                String shareNews = "*" + headLine.getText().toString() + "*" + "\n\n" +
                        "*वाचा संपूर्ण बातमी* :\n " + shareLink + "\n\n" +
                        "*बातम्या, शेती सल्ला, जमिन मोजणी, सातबारा, शेतकरी दुकान, बाजारभाव, हवामान आता एकाच मोबाईल ऍपवर उपलब्ध. Download Now*\uD83D\uDC47\uD83C\uDFFC \n\nhttps://bit.ly/HelloKrushiApp";

                Intent intent;
                if (platform.equals("all")) {
                    intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "Hello Krushi");
                    intent.putExtra(Intent.EXTRA_TEXT, shareNews);
                    startActivity(Intent.createChooser(intent, "Share"));
                } else if (platform.equals("w")) {
                    intent = new Intent(Intent.ACTION_SEND);
                    intent.setPackage("com.whatsapp");
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_TEXT, shareNews);
                    startActivity(intent);
                } else if (platform.equals("t")) {
                    String telegramUrl = "https://telegram.me/share/url?url=" + Uri.encode(shareNews);
                    intent = new Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl));
                    startActivity(intent);
                }
            } else {
                Log.e("BranchError", "Link generation failed: " + error.getMessage());
                Toast.makeText(this, "Failed to generate link", Toast.LENGTH_SHORT).show();
            }
        });
    }




/*
    public void ganerateShareLinkForWhatsApp(NewsHolder model, String w) {

        DynamicLink dynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse("https://hellokrushi.page.link"+"/"+model.getId()+"/?link="+newsHolder.getLink()))
                .setDomainUriPrefix("https://hellokrushi.page.link")

                .setIosParameters(new DynamicLink.IosParameters.Builder("com.techdrift.ios")
                        .setFallbackUrl(Uri.parse(model.getLink()))
                        .build())

                .setNavigationInfoParameters(new DynamicLink.NavigationInfoParameters.Builder()
                        .setForcedRedirectEnabled(true)
                        .build())

                .setSocialMetaTagParameters(
                        new DynamicLink.SocialMetaTagParameters.Builder()
                                .setTitle(model.getTitle())
                                .setImageUrl(Uri.parse(model.getFeature_image()))
                                .setDescription(model.getTitle())
                                .build())


                .buildDynamicLink();

        Uri dynamicLinkUri = dynamicLink.getUri();

        Log.d(TAG, "ganerateShareLinkForWhatsApp: "+dynamicLinkUri);

        Task<ShortDynamicLink> shortLinkTask = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLongLink(Uri.parse("https://hellokrushi.page.link/?link="+newsHolder.getLink()))
                .buildShortDynamicLink();


        shortLinkTask.addOnCompleteListener(new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                if (task.isSuccessful()){
                    Uri shortLink = task.getResult().getShortLink();
                    Uri flowchartLink = task.getResult().getPreviewLink();

                    dialog.dismiss();

                    String shareBody = String.valueOf(shortLink);
                    Log.d(TAG, "onCompleteeeeeeeeee: "+shareBody);
                    String shareNews = "*"+headLine.getText().toString()+"*"+"\n" +
                            "\n" +
                            "*वाचा संपूर्ण बातमी* :\n "+shareBody+"\n" +
                            "\n"+"*बातम्या, शेती सल्ला, जमिन मोजणी, सातबारा, शेतकरी दुकान, बाजारभाव, हवामान आता एकाच मोबाईल ऍपवर उपलब्ध. Download Now*\uD83D\uDC47\uD83C\uDFFC \n\nhttps://bit.ly/HelloKrushiApp";

                    if (w.equals("all")){
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                        intent.putExtra(Intent.EXTRA_TEXT, shareNews);
                        startActivity(Intent.createChooser(intent, "Share"));
                    }else if (w.equals("w")){
                        Intent sendIntent = new Intent();
                        sendIntent.setAction(Intent.ACTION_SEND);
                        sendIntent.putExtra(Intent.EXTRA_TEXT, shareNews);
                        sendIntent.setType("text/plain");
                        sendIntent.setPackage("com.whatsapp");
                        startActivity(sendIntent);
                    }else if (w.equals("t")){
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://telegram.me/share/url?url="+shareNews));
                        startActivity(intent);
                    }
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
                Log.d("JJJJJJJJJJJ", "error "+e.getLocalizedMessage());
            }
        });
    }*/

    public void extractPost(String URL){

        RequestQueue queue = Volley.newRequestQueue(DetailedNews.this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                Log.d("TAG", "onResponse: "+response.toString());

                if (response.length() == 0){
                    progress_layout.setVisibility(View.GONE);
                }

                for (int i=0; i< response.length(); i++){
                    try {


                        NewsHolder p = new NewsHolder();
                        {
                            JSONObject jsonObjectdata = response.getJSONObject(i);
                            //Log.d("date", "onResponse: " + jsonObjectdata.getString("date"));

                            p.setDate(jsonObjectdata.getString("date"));

                            p.setId(jsonObjectdata.getLong("id"));

                            JSONObject titleObject = jsonObjectdata.getJSONObject("title");
                            p.setTitle(titleObject.getString("rendered"));

                            JSONObject shareLinkObj = jsonObjectdata.getJSONObject("guid");
                            p.setLink(shareLinkObj.getString("rendered"));

                            JSONObject contentObject = jsonObjectdata.getJSONObject("content");
                            p.setContent(contentObject.getString("rendered"));

                            JSONObject excerptObject = jsonObjectdata.getJSONObject("excerpt");
                            p.setExcerpt(excerptObject.getString("rendered"));



                            p.setFeature_image(jsonObjectdata.getString("jetpack_featured_media_url"));

                            Log.d("SSSSSSSSAAAAA", "onResponse: "+p.getId());

                        }
                        newsList.add(p);

                    }catch (JSONException e){
                        e.printStackTrace();
                    }
                }
                adepter.notifyDataSetChanged();
                progress_layout.setVisibility(View.GONE);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                //Toast.makeText(DetailedNews.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        queue.add(request);
    }

    private void fetchData(int totalItems) {

        Log.d(TAG, "fetchData: call"+totalItems);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                extractPost(getString(R.string.brecking_cat)+"?offset="+totalItems);
            }
        },1000);
    }


    @Override
    protected void onStop() {
        super.onStop();
        ttsEngine.releaseEngine();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ttsEngine.releaseEngine();
        newsHolder = null;
    }

    private void toggleTtsView() {
        if (isTtsPlaying) {
            // FloatingActionButton men1u = menu.getSubMenu(0);
            //men1u.setBackground(getResources().getDrawable(R.drawable.ic_unmute));
        } else {
            //FloatingActionButton men1u = menu.getSubMenu(0);
            //men1u.setBackground(getResources().getDrawable(R.drawable.ic_mute));

        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isTtsPlaying) {
            isTtsPlaying = false;
            // menu.getSubMenu(0).setBackgroundDrawable(getResources().getDrawable(R.drawable.ic_mute));
        }
    }
}