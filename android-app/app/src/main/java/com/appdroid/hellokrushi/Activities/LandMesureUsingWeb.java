package com.appdroid.hellokrushi.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.appdroid.hellokrushi.R;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class LandMesureUsingWeb extends AppCompatActivity {
    WebView webView;
    String mUrl = "https://www.daftlogic.com/projects-google-maps-area-calculator-tool.htm";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_land_mesure_using_web);
        webView = findViewById(R.id.webView);

        webView.setVisibility(View.GONE);

        WebSettings webSettings=webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        new MyAsynTask().execute();
    }

    private class MyAsynTask extends AsyncTask<Void, Void, Document> {
        @Override
        protected Document doInBackground(Void... voids) {

            Document document = null;
            try {
                document= Jsoup.connect(mUrl).get();
                document.getElementById("contenttext").remove();
                document.getElementById("div_comments").remove();
                document.getElementById("footer").remove();
                document.getElementById("div_mpa").remove();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return document;
        }

        @Override
        protected void onPostExecute(Document document) {
            super.onPostExecute(document);

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    webView.setVisibility(View.VISIBLE);
                }
            });

            webView.loadDataWithBaseURL(mUrl,document.toString(),"text/html","utf-8","");
            webView.getSettings().setCacheMode( WebSettings.LOAD_CACHE_ELSE_NETWORK );

            webView.setWebViewClient(new WebViewClient(){
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    view.loadUrl(mUrl);
                    return super.shouldOverrideUrlLoading(view, request);
                }
            });
        }
    }


}