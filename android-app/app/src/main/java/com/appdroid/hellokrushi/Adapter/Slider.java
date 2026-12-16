package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
import android.text.Html;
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
import com.bumptech.glide.Glide;

import java.util.List;

public class Slider extends RecyclerView.Adapter<Slider.ViewHolder> {

    Context context;
    List<NewsHolder> list;

    public Slider(Context context, List<NewsHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public Slider.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.slider_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Slider.ViewHolder holder, int position) {
        NewsHolder newsHolder = list.get(position);
        Glide.with(context).load(newsHolder.getFeature_image()).into(holder.slide);
        holder.headline.setText(Html.fromHtml("<b>"+newsHolder.getTitle()+"</b>"));
        holder.headlineLayout.setVisibility(View.VISIBLE);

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
        ImageView slide;
        TextView headline;
        RelativeLayout layout, headlineLayout;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            layout = itemView.findViewById(R.id.layout);
            headlineLayout = itemView.findViewById(R.id.headlineLayout);
            slide = itemView.findViewById(R.id.slideImage);
            headline = itemView.findViewById(R.id.headlines);
        }
    }
}
