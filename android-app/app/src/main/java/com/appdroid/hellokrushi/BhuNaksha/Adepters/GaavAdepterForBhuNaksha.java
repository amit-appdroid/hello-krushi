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

import com.appdroid.hellokrushi.BhuNaksha.Holders.DistrictHolder;
import com.appdroid.hellokrushi.BhuNaksha.Holders.GaavHolderForBhuNaksha;
import com.appdroid.hellokrushi.BhuNaksha.Holders.TalukaHolder;
import com.appdroid.hellokrushi.BhuNaksha.SelectPlotNo;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class GaavAdepterForBhuNaksha extends RecyclerView.Adapter<GaavAdepterForBhuNaksha.ViewHolder> {

    List<GaavHolderForBhuNaksha> list;
    Context context;

    String flag;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    String  websiteCookie;
    public GaavAdepterForBhuNaksha(List<GaavHolderForBhuNaksha> list, Context context, String flag, DistrictHolder districtHolder, TalukaHolder talukaHolder, String websiteCookie) {
        this.list = list;
        this.context = context;
        this.flag = flag;
        this.districtHolder =districtHolder;
        this.talukaHolder = talukaHolder;
        this.websiteCookie = websiteCookie;
    }

    @NonNull
    @Override
    public GaavAdepterForBhuNaksha.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.district_item,parent,false);
        return new GaavAdepterForBhuNaksha.ViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull GaavAdepterForBhuNaksha.ViewHolder holder, int position) {

        GaavHolderForBhuNaksha gaavHolderForBhuNaksha  = list.get(position);
        holder.pikeName.setText(gaavHolderForBhuNaksha.getValue());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, SelectPlotNo.class);
                intent.putExtra("districtHolder",districtHolder);
                intent.putExtra("talukaHolder",talukaHolder);
                intent.putExtra("villageHolder",gaavHolderForBhuNaksha);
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
