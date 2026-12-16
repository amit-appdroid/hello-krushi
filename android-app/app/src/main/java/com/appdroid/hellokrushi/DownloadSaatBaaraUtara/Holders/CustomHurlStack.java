package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import com.android.volley.toolbox.HurlStack;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;

public class CustomHurlStack extends HurlStack {

    private SSLSocketFactory sslSocketFactory;

    public CustomHurlStack(SSLSocketFactory sslSocketFactory) {
        this.sslSocketFactory = sslSocketFactory;
    }

    @Override
    protected HttpURLConnection createConnection(URL url) throws IOException {
        HttpURLConnection connection = super.createConnection(url);

        // If the connection is HTTPS, set the custom SSLSocketFactory
        if (connection instanceof HttpsURLConnection) {
            HttpsURLConnection httpsURLConnection = (HttpsURLConnection) connection;
            httpsURLConnection.setSSLSocketFactory(sslSocketFactory);
        }
        return connection;
    }
}
