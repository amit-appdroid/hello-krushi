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

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.DistrictActivity;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.FinalResultActivity;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class VibhagAdepter extends RecyclerView.Adapter<VibhagAdepter.ViewHolder> {
    private static final String TAG = "DistrictAdepter";
    Context context;
    List<VibhagHolder> list;

    public VibhagAdepter(Context context, List<VibhagHolder> list) {
        this.context = context;
        this.list = list;

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.vibhag_item,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VibhagHolder vibhagHolder = list.get(position);
        holder.vibhagName.setText(vibhagHolder.getName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, DistrictActivity.class);
                intent.putExtra("all",vibhagHolder);
                context.startActivity(intent);
            }
        });
        holder.district.setText(vibhagHolder.getBaseText());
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
        TextView vibhagName,district;
        RelativeLayout layout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            vibhagName = itemView.findViewById(R.id.vibhagName);
            district = itemView.findViewById(R.id.district);
            layout = itemView.findViewById(R.id.layout);

        }
    }

}
