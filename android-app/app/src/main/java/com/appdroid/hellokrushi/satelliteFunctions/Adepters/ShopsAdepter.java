package com.appdroid.hellokrushi.satelliteFunctions.Adepters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.ECommers.ShopDetails;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ShopsAdepter extends RecyclerView.Adapter<ShopsAdepter.ViewHolder> {
    List<ShopHolder> list;
    Context context;

    public ShopsAdepter(List<ShopHolder> list, Context context) {
        this.list = list;
        this.context = context;
    }


    @NonNull
    @Override
    public ShopsAdepter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.shop_item,parent,false);
        return new ShopsAdepter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShopsAdepter.ViewHolder holder, int position) {
            ShopHolder shopHolder = list.get(position);
        Glide.with(context).load(shopHolder.getImageURL()).into(holder.imgShop);
        Glide.with(context).load(shopHolder.getShopLogo()).into(holder.shopLogo);
        holder.shopName.setText(shopHolder.getShopName());


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, ShopDetails.class);
                i.setAction("fromDoc");
                i.putExtra("shopDocId",shopHolder.getDocID());
                context.startActivity(i);
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        RoundedImageView imgShop;
        TextView shopName;
        CircleImageView shopLogo;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            shopName = itemView.findViewById(R.id.txt_Title);
            imgShop = itemView.findViewById(R.id.imgShop);
            shopLogo = itemView.findViewById(R.id.shopLogo);

        }
    }
}
