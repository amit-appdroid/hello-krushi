package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Holder.LocaleHelper;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.SignInWithGoogle.LoginWIthGoogle;
import com.appdroid.hellokrushi.Utils.constant.AppConstant;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import io.branch.referral.Branch;


public class SplashActivity extends AppCompatActivity {

    Timer timer;
    Animation topani;
    ImageView logo;

    String localeName;
    String userContact;
    SharedPreferences sharedPreferences;
    String TAG = "SplashActivityTAG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }

        topani = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        logo = findViewById(R.id.logo);
        logo.setAnimation(topani);

        sharedPreferences = getSharedPreferences("Lang", MODE_PRIVATE);
        localeName = sharedPreferences.getString("lang", "mr");

        SharedPreferences sharedForUserData = getSharedPreferences("userData", MODE_PRIVATE);
        userContact = sharedForUserData.getString("userContact", "emp");

      //  allEntery();
    }

    private void allEntery() {
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(() -> {

                    if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                        Log.d("testLogin", "run: "+userContact);
                        if (userContact.equals("emp")) {
                            Intent i = new Intent(SplashActivity.this, RegisterActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(i);
                            finish();
                        }else {
                            Intent i = new Intent(SplashActivity.this, MainActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(i);
                            finish();
                        }
                        // Else: do nothing, let Branch handle the redirection in onStart()
                    } else {
                        Intent intent = new Intent(SplashActivity.this, ChangeLanguage.class);
                        intent.putExtra("key", "");
                        intent.putExtra("currentLang", localeName);
                        startActivity(intent);
                        finish();
                    }
                });
            }
        }, 2000);
    }

    @Override
    protected void onStart() {
        super.onStart();

        Branch.sessionBuilder(this).withCallback((referringParams, error) -> {
            if (error == null && referringParams != null) {
                Log.d(TAG, "Branch Referring Params: " + referringParams.toString());

                if (referringParams.optBoolean("+clicked_branch_link", false)) {

                    // Product deep link
                    if (referringParams.has("productDocId")) {
                        String productDocId = referringParams.optString("productDocId");
                        String ownerUid = referringParams.optString("ownerUid", "");

                        Log.d(TAG, "Product Link → docId: " + productDocId + " | ownerUid: " + ownerUid);
                        openProduct(productDocId, ownerUid);

                    }else if (referringParams.has("post_id")) {
                        openNews(referringParams.optString("post_id"), referringParams.optString("userId", ""));
                    } else if (  referringParams.has("yojnaDocId")) {
                        String yojnaId = referringParams.optString("yojnaDocId", "");


                        if (!yojnaId.isEmpty()) {
                            Log.d(TAG, "Branch Link → Yojna ID: " + yojnaId);
                            openYojna(yojnaId);
                        } else {
                            Log.e(TAG, "Branch Link → Missing Yojna ID");
                            goToMain();
                        }
                    }
                    else if (referringParams.has("productDocId")) {
                        openProduct(referringParams.optString("productDocId"), referringParams.optString("ownerUid", ""));
                    } else {
                        goToMain();
                    }

                } else {

                    Log.d("testLogin", "onStart: last all entry sec");
                    allEntery();

                }

            } else {
                Log.e(TAG, "Branch error: " + (error != null ? error.getMessage() : "Unknown"));
                 goToMain();
            }
        }).withData(this.getIntent().getData()).init();
    }

    private void openNews(String postId, String userId) {
        Log.d(TAG, "openNews: "+postId);
        Intent i = new Intent(this, DetailedNews.class);
        i.setAction("fromLink");
        i.putExtra("postId", postId);
        startActivity(i);
        finish();
    }

    private void openPost(String postId, String userId) {
        Intent i = new Intent(this, SoloPostActivity.class);
        i.putExtra("postId", postId);
        i.putExtra("postUserId", userId);
        i.putExtra("key", "fromPost");
        startActivity(i);
        finish();
    }

    private void openYojna(String yojnaId) {

        Log.d(TAG, "openYojna: "+yojnaId);
        Intent i = new Intent(this, YojnaDetails.class);
        i.putExtra("yojnaId", yojnaId);
        i.setAction("fromLink");
        startActivity(i);
        finish();
    }

    private void openProduct(String productId, String ownerUid) {
        Intent i = new Intent(this, ProductServiceDetails.class);
        i.putExtra("productDocId", productId);
        i.putExtra("ownerUid", ownerUid);
        i.setAction("fromLink");
        startActivity(i);
        finish();
    }

    private void goToMain() {
        changeLocale(localeName);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void changeLocale(String lang) {
        if (lang == null || lang.isEmpty()) return;
        Locale myLocale = new Locale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}