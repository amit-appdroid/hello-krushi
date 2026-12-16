package com.appdroid.hellokrushi.LandReportAll;

import static android.content.Context.DOWNLOAD_SERVICE;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.DetailedNews;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.AppUtils;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class ReportAdepter extends RecyclerView.Adapter<ReportAdepter.ViewHolder> {
    private static final String TAG = "appdroidTech";
    List<ReportHolder> list;
    Context context;

    public ReportAdepter(List<ReportHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ReportAdepter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.report_item,parent,false);

        return new ReportAdepter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportAdepter.ViewHolder holder, int position) {
            ReportHolder reportHolder = list.get(position);
            holder.headLine.setText(reportHolder.getTaluka());

            holder.download.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(reportHolder.getReportLink()+""));
                    request.setTitle(reportHolder.getSno());
                    request.setMimeType("applcation/pdf");
                    request.allowScanningByMediaScanner();
                    request.setAllowedOverMetered(true);
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, reportHolder.getSno()+".pdf");
                    DownloadManager dm = (DownloadManager) context.getSystemService(DOWNLOAD_SERVICE);
                    dm.enqueue(request);
                }
            });

            holder.viewPDF.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    File file=new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)+"/"+reportHolder.getSno()+".pdf");
                    Uri uri= FileProvider.getUriForFile(context,"com.appdroid.hellokrushi"+".provider",file);
                    Intent i=new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(uri,"application/pdf");
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    context.startActivity(i);
                }
            });

    }

    @Override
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

        RelativeLayout relativeLayout;
        TextView headLine;
        Button download,viewPDF;
        public ViewHolder(@NonNull View view) {
            super(view);

            relativeLayout = view.findViewById(R.id.relativeLayout);
            headLine = view.findViewById(R.id.headLine);
            download = view.findViewById(R.id.download);
            viewPDF =  view.findViewById(R.id.view);
        }

    }
}
