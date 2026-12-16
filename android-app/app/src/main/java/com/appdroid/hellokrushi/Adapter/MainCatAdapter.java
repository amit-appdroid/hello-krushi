package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.FarmDetails;
import com.appdroid.hellokrushi.Holder.MainCatHolder;
import com.appdroid.hellokrushi.Holder.PikHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainCatAdapter extends RecyclerView.Adapter<MainCatAdapter.ViewHolder> {

    Context context;
    List<MainCatHolder> list;

    public MainCatAdapter(Context context, List<MainCatHolder> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MainCatAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.main_category_item,parent,false);

        return new MainCatAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MainCatAdapter.ViewHolder holder, int position) {
        MainCatHolder catHolder = list.get(position);
        Glide.with(holder.catImage.getContext()).load(catHolder.getCatImg()).into(holder.catImage);
        holder.name.setText(catHolder.getMainCatName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((FarmDetails)context).getPik(catHolder.getMainCatName());
            }
        });

    }

    @Override
    public int getItemViewType(int position) {
        return  position;
    }

    @Override
    public long getItemId(int position) {
        return  position;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout layout;
        TextView name;
        CircleImageView catImage;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            layout = itemView.findViewById(R.id.layout);
            catImage = itemView.findViewById(R.id.catImage);
            name = itemView.findViewById(R.id.catName);
        }
    }
}
