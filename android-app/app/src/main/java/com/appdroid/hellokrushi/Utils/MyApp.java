package com.appdroid.hellokrushi.Utils;

import android.app.Application;
import android.util.Log;

import com.appdroid.hellokrushi.Notification.Token;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;/*
import com.izooto.NotificationHelperListener;
import com.izooto.Payload;
import com.izooto.TokenReceivedListener;
import com.izooto.iZooto;*/

import org.json.JSONException;
import org.json.JSONObject;

public class MyApp extends Application /*implements NotificationHelperListener, TokenReceivedListener */{

    private static final String TAG = "MyApp";

    @Override
    public void onCreate() {
        super.onCreate();

     /*   iZooto.initialize(this)
                .setTokenReceivedListener(this)
                .setNotificationReceiveListener(this).build();*/
    }

 /*   @Override
    public void onNotificationReceived(Payload payload) {
        Log.d(TAG, "onNotificationReceived: "+payload.getTitle());
    }

    @Override
    public void onNotificationOpened(String data) {

    }

    @Override
    public void onTokenReceived(String token) {
        Log.d(TAG, "onNotificationReceived: On Token Received : "+token);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        String fcmToken = null;
        JSONObject json= null;

        try {
            json = new JSONObject(token);
            fcmToken = json.getString("fcmToken");
        } catch (JSONException e) {
            e.printStackTrace();
        }

        Log.d(TAG, "onNotificationReceived: On Token Received : "+fcmToken);

        if (user != null){
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Tokens");
            Token token1 = new Token(fcmToken.trim());
            ref.child(user.getUid()).setValue(token1);
        }
    }*/
}
