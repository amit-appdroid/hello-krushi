package com.appdroid.hellokrushi.Notification;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.legacy.content.WakefulBroadcastReceiver;

import com.appdroid.hellokrushi.Activities.DetailedNews;

public class FirebaseBackgroundService extends WakefulBroadcastReceiver {

    private static final String TAG = "FirebaseService";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "I'm in!!!");

        if (intent.getExtras() != null) {
            for (String key : intent.getExtras().keySet()) {
                Object value = intent.getExtras().get(key);
                Toast.makeText(context, ""+value, Toast.LENGTH_SHORT).show();
                Log.e("FirebaseDataReceiver", "Key: " + key + " Value: " + value);
                if(key.equalsIgnoreCase("newslink") && value != null) {

                    Intent resultIntent = new Intent(context, DetailedNews.class);
                    resultIntent.setAction(String.valueOf(value));
                    context.startService(resultIntent);

                  /*  Intent backgroundIntent = new Intent(context, BackgroundSyncJobService.class);
                    bundle.putString("push_message", value + "");
                    backgroundIntent.putExtras(bundle);
                    context.startService(backgroundIntent);*/
                }
            }
        }
    }
}
