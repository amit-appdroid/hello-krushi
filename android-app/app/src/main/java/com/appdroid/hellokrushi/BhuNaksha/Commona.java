package com.appdroid.hellokrushi.BhuNaksha;

import android.content.Context;

import java.io.File;

public class Commona {

    public static String getAppPath(Context context) {
        File dir = new File(android.os.Environment.getExternalStorageDirectory()
                +File.separator
                +context.getResources().getString(androidx.loader.R.string.status_bar_notification_info_overflow)
        +File.separator);

        if (!dir.exists()){
            dir.mkdirs();
        }
        return dir.getPath()+File.separator;

    }
}
