package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
import android.media.Image;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.KidDetails;
import com.appdroid.hellokrushi.Holder.CropHolder;
import com.appdroid.hellokrushi.Holder.KidHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.vision.text.Text;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class KidAdapter extends RecyclerView.Adapter<KidAdapter.ViewHolder> {

    Context context;
    List<KidHolder> list;

    public KidAdapter(Context context, List<KidHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.kid_item,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        KidHolder kidHolder = list.get(position);
        Glide.with(context).load(kidHolder.getPestImage()).into(holder.pestImage);
        holder.pestName.setText(kidHolder.getPestName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, KidDetails.class);
                i.putExtra("kid", kidHolder);
                context.startActivity(i);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        RoundedImageView pestImage;
        TextView pestName;
        LinearLayout layout;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            pestImage = itemView.findViewById(R.id.pestImage);
            pestName = itemView.findViewById(R.id.pestName);
            layout = itemView.findViewById(R.id.layout);
        }
    }
}
