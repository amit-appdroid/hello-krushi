package com.appdroid.hellokrushi.Notification;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.util.Log;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.appdroid.hellokrushi.Activities.BajarBhav;
import com.appdroid.hellokrushi.Activities.DetailedNews;
import com.appdroid.hellokrushi.Activities.FarmDetails;
import com.appdroid.hellokrushi.Activities.ProductList;
import com.appdroid.hellokrushi.Activities.SaatBaara;
import com.appdroid.hellokrushi.Activities.SoloPostActivity;
import com.appdroid.hellokrushi.Activities.SplashActivity;
import com.appdroid.hellokrushi.Activities.UploadProductServiceActivity;
import com.appdroid.hellokrushi.Activities.YojnaActivity;
import com.appdroid.hellokrushi.BajarbhavDataPack.BajarBhavData;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.VibhagList;
import com.appdroid.hellokrushi.Holder.PikeHolderForBajarBhav;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

public class FirebaseMassaging extends FirebaseMessagingService {

    private static final String TAG ="FirebaseMassaging" ;
    NotificationManager mNotificationManager;

    String newsLink = null;
    String tag = "FirebaseMassaging";


    @Override
    public void onNewToken(String mToken) {
        super.onNewToken(mToken);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null){
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Tokens");
            Token token = new Token(mToken);
            ref.child(user.getUid()).setValue(token);
        }

    }

    @Override
    public void handleIntent(Intent intent) {
        try {
            if (intent.getExtras() != null) {
                RemoteMessage.Builder builder = new RemoteMessage.Builder("MyFirebaseMessagingService");

                for (String key : intent.getExtras().keySet()) {
                  //  Log.d(TAG, "handleIntent: "+key);
                    builder.addData(key, intent.getExtras().get(key).toString());
                }
                onMessageReceived(builder.build());

             /*   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    onMessageReceived(builder.build());
                }else{
                    Log.d(TAG, "handleIntent: less Than Condition.");
                }*/
            } else {
                super.handleIntent(intent);
            }
        }
        catch (Exception e) {
            Log.d(TAG, "handleIntentEROOR: "+e.getLocalizedMessage());
           super.handleIntent(intent);
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        String notificationChannelID = null;
        try {
            notificationChannelID  = remoteMessage.getNotification().getChannelId();
        }catch (Exception e){

        }


        Log.d(TAG, "onMessageReceivedAAAAAAAAAA: "+notificationChannelID);

       /* Log.d(TAG, "onMessageReceived: call: "+remoteMessage.getData());
        Log.d(TAG, "onMessageReceivedAAAAAAAAAA: "+remoteMessage.getData().get("ap"));

        if (remoteMessage.getData().get("ap") != null){
            try {
                JSONObject json= new JSONObject(remoteMessage.getData().get("ap"));
                newsLink = json.getString("newslink");
            } catch (JSONException e) {
                e.printStackTrace();

            }
        }else {
            newsLink = null;
        }*/

        if (notificationChannelID == null){
            Uri sound = Uri. parse (ContentResolver. SCHEME_ANDROID_RESOURCE + "://" + getPackageName() + "/raw/notification_sound.mp3" ) ;

            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            long[] pattern = {100, 300, 300, 300};
            v.vibrate(pattern, -1);

            int resourceImage = getResources().getIdentifier(remoteMessage.getData().get("icon"), "drawable", getPackageName());


            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CHANNEL_ID");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                builder.setSmallIcon(resourceImage);
            } else {
                builder.setSmallIcon(resourceImage);
            }

            Intent resultIntent = new Intent(this, SoloPostActivity.class);
            resultIntent.putExtra("postId",remoteMessage.getData().get("postId"));
            resultIntent.putExtra("postUserId",remoteMessage.getData().get("senderProfile"));


            PendingIntent pendingIntent = PendingIntent.getActivity(this, 1, resultIntent, PendingIntent.FLAG_IMMUTABLE);

            builder.setContentTitle(remoteMessage.getData().get("title"));
            builder.setContentText(remoteMessage.getData().get("body"));
            builder.setSound(sound);

            builder.setContentIntent(pendingIntent);

            builder.setStyle(new NotificationCompat.BigTextStyle().bigText(remoteMessage.getData().get("body")));

            Bitmap bigImageBitmap = getBitmapFromUrl(remoteMessage.getData().get("bigImage"));

            builder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(bigImageBitmap));


            builder.setAutoCancel(true);
            builder.setPriority(Notification.PRIORITY_MAX);

            mNotificationManager =
                    (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes. CONTENT_TYPE_SONIFICATION )
                        .setUsage(AudioAttributes. USAGE_ALARM )

                        .build() ;

                String channelId = "Your_channel_id";
                NotificationChannel channel = new NotificationChannel(
                        channelId,
                        "Channel human readable title",
                        NotificationManager.IMPORTANCE_HIGH);

                channel.setVibrationPattern( new long []{ 100 , 200 , 300 , 400 , 500 , 400 , 300 , 200 , 400 }) ;
                channel.setSound(sound , audioAttributes) ;


                mNotificationManager.createNotificationChannel(channel);
                builder.setChannelId(channelId);
            }

            mNotificationManager.notify(100, builder.build());
        }else {




            Uri sound = Uri. parse (ContentResolver. SCHEME_ANDROID_RESOURCE + "://" + getPackageName() + "/raw/notification_sound.mp3" ) ;

            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            long[] pattern = {100, 300, 300, 300};
            v.vibrate(pattern, -1);



            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CHANNEL_ID");

            builder.setContentTitle(remoteMessage.getNotification().getTitle());
            builder.setContentText(remoteMessage.getNotification().getBody());

          /*  builder.setContentTitle(remoteMessage.getData().get("t"));
            builder.setContentText(remoteMessage.getData().get("m"));*/

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                builder.setSmallIcon(R.mipmap.ic_launcher_round);
            } else {

                builder.setSmallIcon(R.mipmap.ic_launcher_round);
            }

            Intent resultIntent = null;

            if (notificationChannelID.equals("news")){

                newsLink = remoteMessage.getData().get("newslink");
                resultIntent = new Intent(this, DetailedNews.class);
                resultIntent.putExtra("postID",newsLink);
                resultIntent.setAction(newsLink);

            }else if (notificationChannelID.equals("add_farm")){

                resultIntent = new Intent(this, FarmDetails.class);
                resultIntent.setAction("fromFragment");
                resultIntent.putExtra("postID",newsLink);

            }else if (notificationChannelID.equals("ecom")){


                String categoryName = remoteMessage.getData().get("category");
                resultIntent = new Intent(this, ProductList.class);
                resultIntent.putExtra("category",categoryName);

            }else if (notificationChannelID.equals("sell_products_on_ecom")){

                resultIntent = new Intent(this, UploadProductServiceActivity.class);

            }else if (notificationChannelID.equals("market_price")){

                resultIntent = new Intent(this, BajarBhavData.class);

                PikeHolderForBajarBhav holder = new PikeHolderForBajarBhav();
                holder.setPikeName(remoteMessage.getData().get("pikeName"));
                holder.setValue(remoteMessage.getData().get("value"));
                String flag = remoteMessage.getData().get("flag");

                resultIntent.putExtra("all",holder);
                resultIntent.putExtra("flag",flag);

            }else if (notificationChannelID.equals("social_media")){

                resultIntent = new Intent(this, MainActivity.class);
                resultIntent.setAction("fromNotification");
                resultIntent.putExtra("flag","social_media");

            }else if (notificationChannelID.equals("ecom_home_screen")){

                resultIntent = new Intent(this, MainActivity.class);
                resultIntent.setAction("fromNotificationEcom_home_screen");

            }else if (notificationChannelID.equals("sent_to_saat_bara")){

                resultIntent = new Intent(this, VibhagList.class);

            }else if (notificationChannelID.equals("sarkari_yojna")){

                resultIntent = new Intent(this, YojnaActivity.class);

            }else if (notificationChannelID.equals("weather")){

                resultIntent = new Intent(this, MainActivity.class);


            }else if (notificationChannelID.equals("link")){




                resultIntent = new Intent(Intent.ACTION_VIEW,Uri.parse(remoteMessage.getData().get("url")));
                resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                resultIntent.setPackage("com.android.chrome");




            }

            PendingIntent pendingIntent = PendingIntent.getActivity(this, 1, resultIntent, PendingIntent.FLAG_IMMUTABLE);

            builder.setSound(sound);

            builder.setContentIntent(pendingIntent);

            Bitmap bigImageBitmap = getBitmapFromUrl(String.valueOf(remoteMessage.getNotification().getImageUrl()));
            //Bitmap bigImageBitmap = getBitmapFromUrl(String.valueOf(remoteMessage.getData().get("bi")));

            builder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(bigImageBitmap));


            builder.setAutoCancel(true);
            builder.setPriority(Notification.PRIORITY_MAX);

            mNotificationManager =
                    (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes. CONTENT_TYPE_SONIFICATION )
                        .setUsage(AudioAttributes. USAGE_ALARM )

                        .build() ;

                String channelId = "Your_channel_id";
                NotificationChannel channel = new NotificationChannel(
                        channelId,
                        "Channel human readable title",
                        NotificationManager.IMPORTANCE_HIGH);

                channel.setVibrationPattern( new long []{ 100 , 200 , 300 , 400 , 500 , 400 , 300 , 200 , 400 }) ;
                channel.setSound(sound , audioAttributes) ;


                mNotificationManager.createNotificationChannel(channel);
                builder.setChannelId(channelId);
            }

            mNotificationManager.notify(100, builder.build());

        }




    }


    private Bitmap getBitmapFromUrl(String downloadUrl) {
            try {
                URL url = new URL(downloadUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                InputStream input = connection.getInputStream();
                Bitmap myBitmap = BitmapFactory.decodeStream(input);
                return myBitmap;
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

}
