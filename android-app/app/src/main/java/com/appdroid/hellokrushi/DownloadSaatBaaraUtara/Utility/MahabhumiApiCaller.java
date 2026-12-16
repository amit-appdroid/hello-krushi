package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Utility;

import android.util.Log;

import com.appdroid.hellokrushi.mahabhumi.HtmlResponseListener;

import java.io.IOException;
import java.util.Map;

import okhttp3.*;

public class MahabhumiApiCaller {

    public HtmlResponseListener listener;

    public MahabhumiApiCaller(HtmlResponseListener listener) {
        this.listener = listener;
    }

    public void makeCall(String viewState, String viewStateGen, String eventValidation, Map<String, String> cookies) {
        OkHttpClient client = new OkHttpClient();

        String cookieHeader = buildCookieHeader(cookies);

        String postData = buildPostData(viewState, viewStateGen, eventValidation);

        RequestBody body = RequestBody.create(postData, MediaType.parse("application/x-www-form-urlencoded; charset=UTF-8"));

        Request request = new Request.Builder()
                .url("https://bhulekh.mahabhumi.gov.in/")
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .addHeader("Origin", "https://bhulekh.mahabhumi.gov.in")
                .addHeader("Referer", "https://bhulekh.mahabhumi.gov.in/")
                .addHeader("Cookie", cookieHeader)
                .build();

        new Thread(() -> {
            try {
                Response response = client.newCall(request).execute();
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();  // Read it once

                    Log.d("POST_RESPONSE", responseBody);

                    if (listener != null) {
                        listener.onHtmlReceived(responseBody);  // Reuse the same body
                    }
                } else {
                    Log.e("POST_ERROR", "Code: " + response.code());
                }
            } catch (IOException e) {
                Log.e("POST_EXCEPTION", "Exception: ", e);
            }
        }).start();

    }

    private String buildPostData(String viewState, String viewStateGen, String eventValidation) {
        return "ctl00%24ContentPlaceHolder1%24ScriptManager1=ctl00%24ContentPlaceHolder1%24UpdatePanel1%7Cctl00%24ContentPlaceHolder1%24ddlMainDist" +
                "&__EVENTTARGET=ctl00%24ContentPlaceHolder1%24ddlMainDist" +
                "&__EVENTARGUMENT=" +
                "&__LASTFOCUS=" +
                "&__VIEWSTATE=" + encode(viewState) +
                "&__VIEWSTATEGENERATOR=" + encode(viewStateGen) +
                "&__EVENTVALIDATION=" + encode(eventValidation) +
                "&ctl00%24ContentPlaceHolder1%24rbtnULPIN=Know-no" +
                "&ctl00%24ContentPlaceHolder1%24rbtnSelectType=SelectSatbara" +
                "&ctl00%24ContentPlaceHolder1%24ddlMainDist=8" +
                "&ctl00%24ContentPlaceHolder1%24rbtnSearchType=17" +
                "&ctl00%24ContentPlaceHolder1%24ddlSelectSearchType=--निवडा--" +
                "&ctl00%24ContentPlaceHolder1%24txtcsno=" +
                "&ctl00%24ContentPlaceHolder1%24txtmobile1=" +
                "&ctl00%24ContentPlaceHolder1%24ddllangforAll=mr_in" +
                "&ctl00%24ContentPlaceHolder1%24txtcaptcha=" +
                "&ctl00%24ContentPlaceHolder1%24hfoption=" +
                "&ctl00%24ContentPlaceHolder1%24hfsaltstr=" +
                "&ctl00%24ContentPlaceHolder1%24hfcaptchacheck=" +
                "&ctl00%24ContentPlaceHolder1%24hfcaptchacheckPOSTING=" +
                "&__ASYNCPOST=true";
    }

    private String buildCookieHeader(Map<String, String> cookies) {
        StringBuilder cookieHeader = new StringBuilder();
        for (Map.Entry<String, String> entry : cookies.entrySet()) {
            cookieHeader.append(entry.getKey()).append("=").append(entry.getValue()).append("; ");
        }
        return cookieHeader.toString();
    }

    private String encode(String value) {
        return value.replace("+", "%2B").replace("=", "%3D");
    }
}
