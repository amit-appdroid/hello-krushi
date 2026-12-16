package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.DetailedNews;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.AppUtils;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NewsAdepter extends RecyclerView.Adapter<NewsAdepter.ViewHolder> {
    private static final String TAG = "appdroidTech";
    List<NewsHolder> list;
    Context context;
    Date today;

    public NewsAdepter(List<NewsHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public NewsAdepter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.news_item,parent,false);
        today = new Date();
        return new NewsAdepter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsAdepter.ViewHolder holder, int position) {
        Log.d("SSSSSS", "onBindViewHolder: "+list.size());
        NewsHolder newsHolder = list.get(position);

            Log.d(TAG, "onBindViewHolder: "+newsHolder.getTitle());
            {
                Glide.with(context).load(newsHolder.getFeature_image()).into(holder.postImg);

                try {

                    Log.d(TAG, "TitleNewTest: "+newsHolder.getTitle());
                    holder.headLine.setText(Html.fromHtml("<b>"+ URLDecoder.decode(newsHolder.getTitle(), "UTF-8")+"</b>"));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }


                //holder.body.setText(Html.fromHtml("<p style=\"font-size: 20px;text-align:justify;\">"+newsHolder.getContent()+"</p>"));
                String oldDate = newsHolder.getDate();
                long postDate = AppUtils.getFormattedDate(oldDate).getTime();
                long todatTime = today.getTime();

                long diff  = todatTime - postDate;

                int numOfday  = (int) (diff/(1000*60*60*24));
                int min = (int) (diff/(1000*60));
                int hours = (int) (diff/(1000*60*60));
                int sec = (int)(diff/(1000));

                String s =    DateFormat.getDateTimeInstance().format(AppUtils.getFormattedDate(oldDate));

                if (min>60){
                    if (hours > 24){
                        if (numOfday>2){
                            holder.date.setText(Html.fromHtml(s));
                        }else {
                            holder.date.setText(numOfday+R.string.day_ago);
                        }
                    }else {
                        holder.date.setText(hours+R.string.hour_ago);
                    }

                }else if (min == 0){
                    holder.date.setText(R.string.a_seconds_ago);
                }else if(min<60){
                    if (min<10){
                        holder.date.setText(min+R.string.minutes_ago);
                    }else {
                        holder.date.setText(min+R.string.minutes_ago);
                    }

                }

                holder.relativeLayout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(context, DetailedNews.class);
                        intent.setAction("insideApp");
                        intent.putExtra("all",newsHolder);
                        context.startActivity(intent);
                    }
                });

            }
    }
    @Override
    public int getItemCount() {
        Log.d("TAG", "getItemCount: "+list.size());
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
        private static final String TAG = "adsssssss";
        RoundedImageView postImg;
        RelativeLayout relativeLayout;
        TextView headLine,date;
        public ViewHolder(@NonNull View view) {
            super(view);

            postImg = view.findViewById(R.id.postImg);
            relativeLayout = view.findViewById(R.id.relativeLayout);
            date = view.findViewById(R.id.date);
            headLine = view.findViewById(R.id.headLine);

        }

    }
}
