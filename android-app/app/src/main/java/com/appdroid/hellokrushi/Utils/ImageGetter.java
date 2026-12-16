package com.appdroid.hellokrushi.Utils;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.text.Html;

import com.airbnb.lottie.animation.content.Content;
import com.appdroid.hellokrushi.Activities.DetailedNews;

public class ImageGetter implements Html.ImageGetter {

    Activity content;

    public ImageGetter(Activity content) {
        this.content = content;
    }

    public Drawable getDrawable(String source) {
        int id;

        id = content.getResources().getIdentifier(source, "drawable", content.getPackageName());

        if (id == 0) {
            // the drawable resource wasn't found in our package, maybe it is a stock android drawable?
            id =content. getResources().getIdentifier(source, "drawable", "android");
        }

        if (id == 0) {
            // prevent a crash if the resource still can't be found
            return null;
        }
        else {
            Drawable d = content.getResources().getDrawable(id);
            d.setBounds(0,0,d.getIntrinsicWidth(),d.getIntrinsicHeight());
            return d;
        }
    }

}
