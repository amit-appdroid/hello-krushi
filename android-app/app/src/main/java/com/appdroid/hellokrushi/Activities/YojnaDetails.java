package com.appdroid.hellokrushi.Activities;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;

import com.appdroid.hellokrushi.Holder.YojnaHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.util.LinkProperties;

public class YojnaDetails extends AppCompatActivity {

    ImageView img;
    TextView title, description, applyNow;
    YojnaHolder holder;

    ImageView whatsapp, telegram, share, back;
    Dialog dialog;
    SharedPreferences sharedPreferences,fontSharedPref;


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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_yojna_details);

        String action = getIntent().getAction();

        dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.progress_dialog);




        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());

        img = findViewById(R.id.img);
        title = findViewById(R.id.title);
        description = findViewById(R.id.description);
        applyNow = findViewById(R.id.applyNow);

        whatsapp = findViewById(R.id.whatsapp);
        telegram = findViewById(R.id.telegram);
        share = findViewById(R.id.share);
        back = findViewById(R.id.back);





        if (action.equals("fromAdepter")){
            holder = (YojnaHolder) getIntent().getSerializableExtra("yojna");
            setUpData();
        }else {
            String yojnaId = getIntent().getStringExtra("yojnaId");
            dialog.show();
            getYojnaData(yojnaId);
        }



        {


            applyNow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                    customIntent.setToolbarColor(ContextCompat.getColor(YojnaDetails.this, R.color.primaryDark));

                    openCustomTab(YojnaDetails.this, customIntent.build(), Uri.parse(holder.getApplyLink()));

                    /*String packageName = "com.android.chrome";
                    if (packageName != null) {
                        customIntent.build().intent.setPackage(packageName).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        customIntent.build().launchUrl(getApplicationContext(), Uri.parse(holder.getApplyLink()));
                    } else {
                        startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse(holder.getApplyLink())));
                    }*/
                }
            });

            whatsapp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ganerateShareLinkForWhatsApp("w");
                    dialog.show();
                }
            });

            telegram.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ganerateShareLinkForWhatsApp("t");
                    dialog.show();
                }
            });

            share.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
//                    shareYojna("all");
                    ganerateShareLinkForWhatsApp("all");
                    dialog.show();
                }
            });

            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onBackPressed();
                }
            });
        }

    }

    private void setUpData() {

        title.setText(holder.getTitle());
        description.setText(Html.fromHtml(holder.getDescription()));
        Glide.with(img.getContext()).load(holder.getImg()).into(img);


        if (holder.getApplyLink().equals("")){
            applyNow.setVisibility(View.GONE);
        }else {
            applyNow.setVisibility(View.VISIBLE);
        }

        dialog.dismiss();

    }

    private void getYojnaData(String yojnaId) {
        DocumentReference documentReference =  FirebaseFirestore.getInstance().collection("Yojna").document(yojnaId);
        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                holder = documentSnapshot.toObject(YojnaHolder.class);
                setUpData();
            }
        });
    }


    public void ganerateShareLinkForWhatsApp(String key) {
        dialog.show();

        String docId = holder.getDocID();
        String title = holder.getTitle();
        String description = holder.getDescription();
        String imageUrl = holder.getImg();

        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("yojna/" + docId)
                .setTitle(title)
                .setContentDescription(description)
                .setContentImageUrl(imageUrl)
                .addContentMetadata("yojnaDocId", docId)
                .addContentMetadata("$og_title", title)
                .addContentMetadata("$og_description", description.length() > 100 ? description.substring(0, 100) : description)
                .addContentMetadata("$og_image_url", imageUrl);

        LinkProperties lp = new LinkProperties()
                .setFeature("sharing")
                .setCampaign("yojna_share")
                .addControlParameter("$fallback_url", "https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi");

        buo.generateShortUrl(YojnaDetails.this, lp, (url, error) -> {
            dialog.dismiss();
            if (error == null) {
                SharedPreferences userInfo = getSharedPreferences("userData", MODE_PRIVATE);
                String userName = userInfo.getString("userName", "userName");

                String shareText = "*" + title + "*" + "\n\n" +
                        "*" + userName + "* यांनी तुमच्यासाठी वरील योजना पाठवली आहे. योजनेविषयी माहिती मिळवण्यासाठी खाली दिलेल्या लिंक वर क्लिक करा \n\n" +
                        url;

                if (key.equals("all")) {
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "Hello Krushi");
                    intent.putExtra(Intent.EXTRA_TEXT, shareText);
                    startActivity(Intent.createChooser(intent, "Share"));
                } else if (key.equals("w")) {
                    Intent sendIntent = new Intent();
                    sendIntent.setAction(Intent.ACTION_SEND);
                    sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                    sendIntent.setType("text/plain");
                    sendIntent.setPackage("com.whatsapp");
                    startActivity(sendIntent);
                } else if (key.equals("t")) {
                    Intent intentForTelegram = new Intent(Intent.ACTION_VIEW, Uri.parse("https://telegram.me/share/url?url=" + Uri.encode(shareText)));
                    startActivity(intentForTelegram);
                }
            } else {
                Log.e("BranchError", "Error creating Branch link: ");
                Toast.makeText(YojnaDetails.this, "Link generation failed", Toast.LENGTH_SHORT).show();
            }
        });
    }


/*    public void ganerateShareLinkForWhatsApp(String key) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dialog.show();
            }
        });


        DynamicLink dynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse("https://hellokrushipost.page.link"+"/yojna="+holder.getDocID()+"/"))
                .setDomainUriPrefix("https://hellokrushipost.page.link")

                // Open links with this app on Android
                .setAndroidParameters(new DynamicLink.AndroidParameters.Builder("com.appdroid.hellokrushi")
                        .setMinimumVersion(1)
                        .setFallbackUrl(Uri.parse("https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi"))
                        .build())

                .setIosParameters(new DynamicLink.IosParameters.Builder(YojnaDetails.this.getPackageName())
                        .setFallbackUrl(Uri.parse("https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi"))
                        .build())

                .setNavigationInfoParameters(new DynamicLink.NavigationInfoParameters.Builder()
                        .setForcedRedirectEnabled(true)
                        .build())

                .setSocialMetaTagParameters(
                        new DynamicLink.SocialMetaTagParameters.Builder()
                                .setTitle(holder.getTitle())
                                .setImageUrl(Uri.parse(holder.getImg()))
                                .setDescription(holder.getDescription().substring(0,40))
                                .build())


                .buildDynamicLink();

        Uri dynamicLinkUri = dynamicLink.getUri();

        Task<ShortDynamicLink> shortLinkTask = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLongLink(dynamicLinkUri)
                .buildShortDynamicLink();



        shortLinkTask.addOnCompleteListener(new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                if (task.isSuccessful()){
                    Uri shortLink = task.getResult().getShortLink();


                    dialog.dismiss();


                    SharedPreferences userInfo = getSharedPreferences("userData",MODE_PRIVATE);
                    String userName = userInfo.getString("userName","userName");

                    String shareText = "*"+holder.getTitle()+"*"+"\n\n*"+userName+"* यांनी तुमच्यासाठी वरील योजना पाठवली आहे. " +
                            "योजनेविषयी माहिती मिळवण्यासाठी खाली दिलेल्या लिंक वर क्लिक करा \n\n "+shortLink;


                  *//*  Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                    intent.putExtra(Intent.EXTRA_TEXT, shareText);
                    startActivity(Intent.createChooser(intent, "Share"));*//*


                    if (key.equals("all")){
                        Intent intent = new Intent(Intent.ACTION_SEND);

                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                        intent.putExtra(Intent.EXTRA_TEXT, shareText);
                        startActivity(Intent.createChooser(intent, "Share"));


                    }else if (key.equals("w")){
                        Intent sendIntent = new Intent();
                        sendIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        sendIntent.setType("text/plain");
                        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);

                        sendIntent.setPackage("com.whatsapp");
                        startActivity(sendIntent);
                    }else if (key.equals("t")){
                        Intent intentForTelegram = new Intent(Intent.ACTION_VIEW, Uri.parse("https://telegram.me/share/url?url="+shareText));
                        startActivity(intentForTelegram);
                    }

                    dialog.dismiss();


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




    public static void openCustomTab(Activity activity, CustomTabsIntent customTabsIntent, Uri uri) {
        // package name is the default package
        // for our custom chrome tab
        String packageName = "com.android.chrome";
        if (packageName != null) {

            // we are checking if the package name is not null
            // if package name is not null then we are calling
            // that custom chrome tab with intent by passing its
            // package name.
            customTabsIntent.intent.setPackage(packageName);

            // in that custom tab intent we are passing
            // our url which we have to browse.
            customTabsIntent.launchUrl(activity, uri);
        } else {
            // if the custom tabs fails to load then we are simply
            // redirecting our user to users device default browser.
            activity.startActivity(new Intent(Intent.ACTION_VIEW, uri));
        }
    }
    private void shareYojna(String key) {
        SharedPreferences userInfo = getSharedPreferences("userData",MODE_PRIVATE);
        String userName = userInfo.getString("userName","userName");
        String shareText = "*"+holder.getTitle()+"*"+"\n\n"+userName+" यांनी तुमच्यासाठी वरील योजना पाठवली आहे. " +
                "योजनेविषयी माहिती मिळवण्यासाठी खाली दिलेल्या लिंक वर क्लिक करा आणि Hello Krushi App आजच डाउनलोड करा.\n\n "+"https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi";

        if (key.equals("all")){
            Intent intent = new Intent(Intent.ACTION_SEND);

            intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
            intent.putExtra(Intent.EXTRA_TEXT, shareText);

            intent.putExtra(Intent.EXTRA_STREAM, Uri.parse(holder.getImg()));
            intent.setType("image/jpeg");

            startActivity(Intent.createChooser(intent, "Share"));
        }else if (key.equals("w")){
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            sendIntent.setType("image/jpeg");
            sendIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(holder.getImg()));
            sendIntent.setPackage("com.whatsapp");
            startActivity(sendIntent);
        }else if (key.equals("t")){
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://telegram.me/share/url?url="+shareText));
            startActivity(intent);
        }

        dialog.dismiss();
    }
}