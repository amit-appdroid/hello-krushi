package com.appdroid.hellokrushi.BhuNaksha;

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
import com.appdroid.hellokrushi.R;

import java.util.List;

public class DistrictAdepterForBhuNaksha extends RecyclerView.Adapter<DistrictAdepterForBhuNaksha.ViewHolder> {

    List<DistrictHolder> list;
    Context context;

    String flag;


    public DistrictAdepterForBhuNaksha(List<DistrictHolder> list, Context context, String flag) {
        this.list = list;
        this.context = context;
        this.flag = flag;
    }

    @NonNull
    @Override
    public DistrictAdepterForBhuNaksha.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.district_item,parent,false);
        return new DistrictAdepterForBhuNaksha.ViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull DistrictAdepterForBhuNaksha.ViewHolder holder, int position) {

        DistrictHolder districtHolder  = list.get(position);
        holder.pikeName.setText(districtHolder.getDistrictName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, TalukaListForBhuNaksha.class);
                intent.putExtra("all",districtHolder);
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
