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
import com.appdroid.hellokrushi.BhuNaksha.Holders.TalukaHolder;
import com.appdroid.hellokrushi.BhuNaksha.SaveBhuNaksha;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class PlotNoAdepterForBhuNaksha extends RecyclerView.Adapter<PlotNoAdepterForBhuNaksha.ViewHolder> {

    List<String> list;
    Context context;

    String flag;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    String gisCode;
    String  websiteCookie;
    public PlotNoAdepterForBhuNaksha(List<String> list, Context context, String flag, DistrictHolder districtHolder, TalukaHolder talukaHolder, String gisCode, String websiteCookie) {
        this.list = list;
        this.context = context;
        this.flag = flag;
        this.districtHolder =districtHolder;
        this.talukaHolder = talukaHolder;
        this.gisCode =gisCode;
        this.websiteCookie = websiteCookie;
    }

    @NonNull
    @Override
    public PlotNoAdepterForBhuNaksha.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.district_item,parent,false);
        return new PlotNoAdepterForBhuNaksha.ViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull PlotNoAdepterForBhuNaksha.ViewHolder holder, int position) {

        String plotNo  = list.get(position);
        holder.pikeName.setText(plotNo);

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

           //     SelectPlotNo.getFinalResult(plotNo,context);
                Intent intent = new Intent(context, SaveBhuNaksha.class);
                intent.putExtra("giscode",gisCode);
                intent.putExtra("plotNo",plotNo);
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
