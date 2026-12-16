package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders;

import android.content.Context;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.io.InputStream;
import javax.net.ssl.X509TrustManager;
import java.security.cert.X509Certificate;

public class CustomSSLSocketFactory {

    public static SSLSocketFactory createSSLSocketFactory(Context context) {
        try {
            // Load certificate from assets (replace with your actual certificate path)
            InputStream certificate = context.getAssets().open("test.pem");

            // Create a CertificateFactory for X.509 certificates
            CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) certificateFactory.generateCertificate(certificate);

            // Create a KeyStore and load the certificate into it
            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(null, null); // Using null to initialize the keystore
            keyStore.setCertificateEntry("your-cert", cert);

            // Initialize TrustManagerFactory with the KeyStore containing the certificate
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init(keyStore);

            // Initialize SSLContext with TrustManagerFactory
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustManagerFactory.getTrustManagers(), new java.security.SecureRandom());

            // Return the SSLSocketFactory created with the custom SSLContext
            return sslContext.getSocketFactory();

        } catch (Exception e) {
            e.printStackTrace();
            return null;  // Return null if any error occurs
        }
    }
}
