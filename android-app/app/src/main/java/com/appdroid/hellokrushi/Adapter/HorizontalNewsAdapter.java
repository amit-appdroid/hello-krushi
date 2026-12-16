package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.DetailedNews;
import com.appdroid.hellokrushi.Holder.NewsHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HorizontalNewsAdapter extends RecyclerView.Adapter<HorizontalNewsAdapter.ViewHolder>{
    private static final String TAG = "appdroidTech";
    List<NewsHolder> list;
    Context context;
    Date today;

    public HorizontalNewsAdapter(List<NewsHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.new_news_item,parent,false);
        today = new Date();
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Log.d("SSSSSS", "onBindViewHolder: "+list.size());
        NewsHolder newsHolder = list.get(position);

        Log.d(TAG, "onBindViewHolder: "+newsHolder.getTitle());
        {
            Glide.with(context).load(newsHolder.getFeature_image()).into(holder.newsImg);
            holder.headline.setText(Html.fromHtml(newsHolder.getTitle()));
            holder.description.setText(Html.fromHtml(newsHolder.getExcerpt()));
            //holder.body.setText(Html.fromHtml("<p style=\"font-size: 20px;text-align:justify;\">"+newsHolder.getContent()+"</p>"));
            String oldDate = newsHolder.getDate();
            long postDate = getFormattedDate(oldDate).getTime();
            long todatTime = today.getTime();

            long diff  = todatTime - postDate;

            int numOfday  = (int) (diff/(1000*60*60*24));
            int min = (int) (diff/(1000*60));
            int hours = (int) (diff/(1000*60*60));
            int sec = (int)(diff/(1000));

            String s =    DateFormat.getDateTimeInstance().format(getFormattedDate(oldDate));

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

            holder.layout.setOnClickListener(new View.OnClickListener() {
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

    public static Date getFormattedDate(String oldDate) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(oldDate);


            SimpleDateFormat dt1 = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
            return date;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        RelativeLayout layout;
        RoundedImageView newsImg;
        TextView headline, date, description;
        //ImageView share, whatsapp, telegram;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            layout = itemView.findViewById(R.id.layout);
            newsImg = itemView.findViewById(R.id.newsImg);
            headline = itemView.findViewById(R.id.newsHeadline);
            description = itemView.findViewById(R.id.description);
            date = itemView.findViewById(R.id.time);
            /*share = itemView.findViewById(R.id.share);
            whatsapp = itemView.findViewById(R.id.whatsapp);
            telegram = itemView.findViewById(R.id.telegram);*/
        }
    }
}
