package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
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

import com.appdroid.hellokrushi.Activities.YojnaDetails;
import com.appdroid.hellokrushi.Holder.YojnaHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class YojnaAdapter extends RecyclerView.Adapter<YojnaAdapter.ViewHolder> {

    Context context;
    List<YojnaHolder> list;

    public YojnaAdapter(Context context, List<YojnaHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.horizontal_news_item,parent,false);

        return new YojnaAdapter.ViewHolder(view,context);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        YojnaHolder yojnaHolder = list.get(position);

        holder.title.setText(yojnaHolder.getTitle());
        holder.intro.setText(yojnaHolder.getIntro());
        Glide.with(holder.img.getContext()).load(yojnaHolder.getImg()).into(holder.img);

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, YojnaDetails.class);
                i.putExtra("yojna", yojnaHolder);
                i.setAction("fromAdepter");
                context.startActivity(i);
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }

    @Override
    public long getItemId(int position) {
        return super.getItemId(position);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        RoundedImageView img;
        TextView title, intro;
        LinearLayout layout;
        public ViewHolder(@NonNull View itemView, Context context) {
            super(itemView);

            img = itemView.findViewById(R.id.newsImg);
            title = itemView.findViewById(R.id.newsHeadline);
            intro = itemView.findViewById(R.id.time);
            layout = itemView.findViewById(R.id.layout);
        }
    }
}


