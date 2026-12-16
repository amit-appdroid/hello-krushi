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

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.FinalResultActivity;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.KhataNoHolderFor8A;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.ServeNoResponceHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class KhataNumberAdepterFor8A extends RecyclerView.Adapter<KhataNumberAdepterFor8A.ViewHolder> {
    private static final String TAG = "DistrictAdepter";
    Context context;
    List<KhataNoHolderFor8A> list;

    String websiteCookie;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    VillageHolder villageHolder;

    public KhataNumberAdepterFor8A(Context context, List<KhataNoHolderFor8A> list, String websiteCookie, VibhagHolder vibhagHolder, DistrictHolder districtHolder, TalukaHolder talukaHolder, VillageHolder villageHolder) {
        this.context = context;
        this.list = list;
        this.websiteCookie  = websiteCookie;

        this.vibhagHolder = vibhagHolder;
        this.districtHolder =districtHolder;
        this.talukaHolder = talukaHolder;
        this.villageHolder = villageHolder;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.saat_baara_holder_person,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        KhataNoHolderFor8A khataNoHolderFor8A = list.get(position);
        holder.sNo.setText((position+1)+") "+khataNoHolderFor8A.getKhata_no());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                khataNoHolderFor8A.setCookies(websiteCookie);
                Intent intent = new Intent(context, FinalResultActivity.class);
                intent.putExtra("all",khataNoHolderFor8A);
                intent.putExtra("itsA","8A");
                intent.putExtra("vibhagHolder",vibhagHolder);
                intent.putExtra("districtHolder",districtHolder);
                intent.putExtra("talukaHolder",talukaHolder);
                intent.putExtra("villageHolder",villageHolder);
                intent.putExtra("containsServeNo","yes");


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
        TextView sNo;
        RelativeLayout layout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            sNo = itemView.findViewById(R.id.personName);
            layout = itemView.findViewById(R.id.layout);

        }
    }

}
