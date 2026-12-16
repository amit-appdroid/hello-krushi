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
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.EightAPersonHolder;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.SaatBaaraHolderPerson;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class EightAAdepter extends RecyclerView.Adapter<EightAAdepter.ViewHolder> {
    private static final String TAG = "DistrictAdepter";
    Context context;
    List<EightAPersonHolder> list;

    String websiteCookie;

    VibhagHolder vibhagHolder;
    DistrictHolder districtHolder;
    TalukaHolder talukaHolder;
    VillageHolder villageHolder;

    public EightAAdepter(Context context, List<EightAPersonHolder> list, String websiteCookie, VibhagHolder vibhagHolder, DistrictHolder districtHolder, TalukaHolder talukaHolder, VillageHolder villageHolder) {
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
        EightAPersonHolder eightAPersonHolder = list.get(position);
        holder.personName.setText((position+1)+") "+eightAPersonHolder.getFull_name());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                eightAPersonHolder.setCookie(websiteCookie);
                Intent intent = new Intent(context, FinalResultActivity.class);
                intent.putExtra("itsA","8A");
                intent.putExtra("all",eightAPersonHolder);

                intent.putExtra("vibhagHolder",vibhagHolder);
                intent.putExtra("districtHolder",districtHolder);
                intent.putExtra("talukaHolder",talukaHolder);
                intent.putExtra("villageHolder",villageHolder);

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
        TextView personName;
        RelativeLayout layout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            personName = itemView.findViewById(R.id.personName);
            layout = itemView.findViewById(R.id.layout);

        }
    }

}
