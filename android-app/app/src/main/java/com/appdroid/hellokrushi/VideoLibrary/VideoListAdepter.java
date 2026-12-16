package com.appdroid.hellokrushi.VideoLibrary;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.VideoLibrary.DetailVideo;
import com.bumptech.glide.Glide;
//import com.itextpdf.text.pdf.parser.Line;

import org.apache.commons.lang3.StringUtils;

import java.util.List;


public class VideoListAdepter extends RecyclerView.Adapter<VideoListAdepter.ViewHolder> {

    Context context;
    List<VideoHolder> list;

    public VideoListAdepter(Context context, List<VideoHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.video_chapter_item,parent,false);
        return new VideoListAdepter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        VideoHolder courseContentHolder  = list.get(position);
        holder.videoName.setText(courseContentHolder.getTitle());

        String imgeLink = StringUtils.substringAfter(courseContentHolder.getLink(),"watch?v=");
        Glide.with(context).load("https://img.youtube.com/vi/"+imgeLink+"/mqdefault.jpg").into(holder.videoImg);

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, DetailVideo.class);
                intent.putExtra("all",courseContentHolder);
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView videoImg;
        TextView courseName,videoName;
        LinearLayout layout;
        public ViewHolder(@NonNull View view) {
            super(view);
            videoImg = view.findViewById(R.id.videoImg);
            videoName = view.findViewById(R.id.videoName);
            layout = view.findViewById(R.id.layout);
        }
    }
}
