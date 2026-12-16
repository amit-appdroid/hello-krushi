package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;
import android.content.Context;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.android.volley.Request;

import javax.net.ssl.SSLSocketFactory;

public class CustomVolleyRequest {

    public static RequestQueue getRequestQueue(Context context) {
        SSLSocketFactory sslSocketFactory = CustomSSLSocketFactory.createSSLSocketFactory(context);

        // Use the CustomHurlStack with the custom SSLSocketFactory
        return Volley.newRequestQueue(context, new CustomHurlStack(sslSocketFactory));
    }
}
