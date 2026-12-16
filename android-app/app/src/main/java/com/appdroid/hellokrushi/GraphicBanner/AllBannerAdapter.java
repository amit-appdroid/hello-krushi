package com.appdroid.hellokrushi.GraphicBanner;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class AllBannerAdapter extends RecyclerView.Adapter<AllBannerAdapter.ViewHolder> {
    private List<BannerHolder> list;
    private Context context;

    public AllBannerAdapter(List<BannerHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public AllBannerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.banner_item_two, parent,false);

        return new AllBannerAdapter.ViewHolder(view);
    }
    public interface OnImageClickListener {
        void onImageClicked(String imageUrl);
    }

    private OnImageClickListener onImageClickListener;

    public void setOnImageClickListener(OnImageClickListener listener) {
        this.onImageClickListener = listener;
    }

    @Override
    public void onBindViewHolder(@NonNull AllBannerAdapter.ViewHolder holder, int position) {
        BannerHolder bannerHolder = list.get(position);
        Glide.with(context).load(bannerHolder.getImage()).into(holder.bannerImage);

        holder.bannerImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            /*    Intent i = new Intent(context, MainGraphicActivity.class);
                i.putExtra("graphic", bannerHolder);
                context.startActivity(i);
                if (context instanceof Activity) {
                    ((Activity) context).overridePendingTransition(0, 0);
                }*/

                if (onImageClickListener != null) {
                    onImageClickListener.onImageClicked(bannerHolder.getImage());
                }else {
                    Intent i = new Intent(context, MainGraphicActivity.class);
                    i.putExtra("graphic", bannerHolder);
                    context.startActivity(i);
                }


            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        RoundedImageView bannerImage;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            bannerImage = itemView.findViewById(R.id.bannerItem);
        }
    }
}
