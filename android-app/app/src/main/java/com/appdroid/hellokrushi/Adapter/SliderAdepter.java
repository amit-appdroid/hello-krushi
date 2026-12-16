package com.appdroid.hellokrushi.Adapter;

import static android.content.Context.MODE_PRIVATE;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.appdroid.hellokrushi.Activities.DetailedNews;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.Holder.SliderHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class SliderAdepter extends RecyclerView.Adapter<SliderAdepter.ViewHolder> {
    Context context;
    List<SliderHolder> list;
    ViewPager2 viewPager2;
    public SliderAdepter(Context context, List<SliderHolder> list, ViewPager2 viewPager2) {
        this.context = context;
        this.list = list;
        this.viewPager2 = viewPager2;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.slider_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SliderHolder sliderHolder = list.get(position);

        if (position == list.size()-2){
            viewPager2.post(runnable);
        }

        Glide.with(context).load(sliderHolder.getImage()).into(holder.slide);

        holder.slide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(sliderHolder.getFlag().equals("share")){

                    holder.dialog.show();
                    holder.ganerateShareLinkForWhatsApp();

                }else {
                    CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                    customIntent.setToolbarColor(ContextCompat.getColor(context, R.color.primaryDark));
                    String packageName = "com.android.chrome";
                    if (packageName != null) {
                        customIntent.build().intent.setPackage(packageName);
                        customIntent.build().launchUrl(context, Uri.parse(sliderHolder.getLink()));
                    } else {
                        context.startActivity(new Intent(Intent.ACTION_VIEW,  Uri.parse(sliderHolder.getLink())));
                    }
                }


            }
        });
    }

    public int getItemCount() {
        return list.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        RoundedImageView slide;
        TextView headline;
        Dialog dialog;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            slide = itemView.findViewById(R.id.slideImage);
            headline = itemView.findViewById(R.id.headlines);
            dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setContentView(R.layout.progress_dialog);

        }

        public void ganerateShareLinkForWhatsApp() {

            SharedPreferences sharedPreferences = context.getSharedPreferences("userData", MODE_PRIVATE);
            String userName = sharedPreferences.getString("userName","");

            DynamicLink dynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
                    .setLink(Uri.parse("https://hellokrushi.page.link"))
                    .setDomainUriPrefix("https://hellokrushi.page.link")

                    .setAndroidParameters(new DynamicLink.AndroidParameters.Builder("com.appdroid.hellokrushi").setFallbackUrl(Uri.parse("https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi")).build())

                    .setSocialMetaTagParameters(
                            new DynamicLink.SocialMetaTagParameters.Builder()
                                    .setTitle("डाउनलोड हॅलो कृषी ऍप")
                                    .setImageUrl(Uri.parse("https://firebasestorage.googleapis.com/v0/b/hello-krushi.appspot.com/o/Hello%20Krushi%20Banner.png?alt=media&token=a8696450-461b-4400-8201-5f3375895340"))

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


                        String shareBody = String.valueOf(shortLink);

                        String shareNews = "*"+userName+"*"+" यांनी आपल्यासाठी अतिशय उपयुक्त शेती ॲप पाठवले आहे. आत्ताच क्लिक करुन याचा मोफत लाभ घ्या.\n\n*बातम्या, शेती सल्ला, जमिन मोजणी, सातबारा, शेतकरी दुकान, बाजारभाव, हवामान आता एकाच मोबाईल ऍपवर उपलब्ध. Download Now*\uD83D\uDC47\uD83C\uDFFC \n\n"+shareBody;


                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_SUBJECT, "SS");
                        intent.putExtra(Intent.EXTRA_TEXT, shareNews);
                        context.startActivity(Intent.createChooser(intent, "Share"));
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    dialog.dismiss();
                }
            });
        }

    }

    private  Runnable  runnable = new Runnable() {
        @Override
        public void run() {
            list.addAll(list);
        }
    };

}
