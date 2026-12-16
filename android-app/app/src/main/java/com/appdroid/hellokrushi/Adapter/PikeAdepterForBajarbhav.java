package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.BajarbhavDataPack.BajarBhavData;
import com.appdroid.hellokrushi.Holder.PikeHolderForBajarBhav;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class PikeAdepterForBajarbhav extends RecyclerView.Adapter<PikeAdepterForBajarbhav.ViewHolder> {

    List<PikeHolderForBajarBhav> list;
    Context context;
    String flag;

    public PikeAdepterForBajarbhav(List<PikeHolderForBajarBhav> list, Context context, String flag) {
        this.list = list;
        this.context = context;
        this.flag =flag;
    }

    @NonNull
    @Override
    public PikeAdepterForBajarbhav.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.district_item,parent,false);
        return new PikeAdepterForBajarbhav.ViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull PikeAdepterForBajarbhav.ViewHolder holder, int position) {

        PikeHolderForBajarBhav pikeHolderForBajarBhav  = list.get(position);
        holder.pikeName.setText(pikeHolderForBajarBhav.getPikeName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, BajarBhavData.class);
                intent.putExtra("all",pikeHolderForBajarBhav);
                intent.putExtra("flag",flag);
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView pikeName;
        RelativeLayout layout;
        public ViewHolder(@NonNull View view) {
            super(view);
            pikeName = view.findViewById(R.id.districtName);
            layout = view.findViewById(R.id.layout);
        }
    }
}
