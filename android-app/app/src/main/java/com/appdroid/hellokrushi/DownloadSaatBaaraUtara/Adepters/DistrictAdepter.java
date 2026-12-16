package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Adepters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.TalukasList;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class DistrictAdepter extends RecyclerView.Adapter<DistrictAdepter.ViewHolder> {
    private static final String TAG = "DistrictAdepter";
    Context context;
    List<DistrictHolder> list;
    VibhagHolder vibhagHolder;

    public DistrictAdepter(Context context, List<DistrictHolder> list, VibhagHolder vibhagHolder) {
        this.context = context;
        this.list = list;
        this.vibhagHolder = vibhagHolder;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.district_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistrictHolder newsHolder = list.get(position);
        holder.districtName.setText((position+1)+") "+newsHolder.getName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, TalukasList.class);
                intent.putExtra("all",newsHolder);
                intent.putExtra("vibhag",vibhagHolder);
                context.startActivity(intent);
            }
        });
    }

    public int getItemCount() {
        return list.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView districtName;
        RelativeLayout layout;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            districtName = itemView.findViewById(R.id.districtName);
            layout = itemView.findViewById(R.id.layout);
        }
    }
}
