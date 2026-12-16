package com.appdroid.hellokrushi.BhuNaksha.Adepters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.BhuNaksha.GaavList;
import com.appdroid.hellokrushi.BhuNaksha.Holders.DistrictHolder;
import com.appdroid.hellokrushi.BhuNaksha.Holders.TalukaHolder;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class TahsilAdepterForBhuNaksha extends RecyclerView.Adapter<TahsilAdepterForBhuNaksha.ViewHolder> {

    List<TalukaHolder> list;
    Context context;

    String flag;
    DistrictHolder districtHolder;

    String websiteCookie;

    public TahsilAdepterForBhuNaksha(List<TalukaHolder> list, Context context, String flag, DistrictHolder districtHolder, String websiteCookie) {
        this.list = list;
        this.context = context;
        this.flag = flag;
        this.districtHolder =districtHolder;
        this.websiteCookie = websiteCookie;
    }

    @NonNull
    @Override
    public TahsilAdepterForBhuNaksha.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.district_item,parent,false);
        return new TahsilAdepterForBhuNaksha.ViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull TahsilAdepterForBhuNaksha.ViewHolder holder, int position) {

        TalukaHolder talukaHolder  = list.get(position);
        holder.pikeName.setText(talukaHolder.getValue());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, GaavList.class);
                intent.putExtra("districtHolder",districtHolder);
                intent.putExtra("talukaHolder",talukaHolder);
                intent.putExtra("flag",flag);
                intent.putExtra("websiteCookie",websiteCookie);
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
