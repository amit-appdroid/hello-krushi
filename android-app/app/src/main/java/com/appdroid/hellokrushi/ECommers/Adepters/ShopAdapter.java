package com.appdroid.hellokrushi.ECommers.Adepters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

import io.reactivex.annotations.NonNull;
public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.ShopViewHolder> {
    private List<ShopHolder> shopList;
    private Context context;

    public ShopAdapter(List<ShopHolder> shopList, Context context) {
        this.shopList = shopList;
        this.context = context;
    }

    @NonNull
    @Override
    public ShopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.shop_item, parent, false);
        return new ShopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShopViewHolder holder, int position) {
        ShopHolder shop = shopList.get(position);
        holder.txtTitle.setText(shop.getShopName());
        Glide.with(context).load(shop.getShopLogo()).into(holder.shopLogo);
        Glide.with(context).load(shop.getImageURL()).into(holder.imgShop);
    }

    @Override
    public int getItemCount() {
        return shopList.size();
    }

    public static class ShopViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle;
        ImageView shopLogo;
        RoundedImageView imgShop;

        public ShopViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txt_Title);
            shopLogo = itemView.findViewById(R.id.shopLogo);
            imgShop = itemView.findViewById(R.id.imgShop);
        }
    }
}
