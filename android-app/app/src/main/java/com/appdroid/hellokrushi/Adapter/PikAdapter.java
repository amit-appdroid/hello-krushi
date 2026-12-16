package com.appdroid.hellokrushi.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Holder.PikHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class PikAdapter extends RecyclerView.Adapter<PikAdapter.ViewHolder> {

    Context context;
    List<PikHolder> list;
    public static int currentPosition;
    public PikAdapter(Context context, List<PikHolder> list) {
        this.context = context;
        this.list = list;
        currentPosition = -1;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.pik_item,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        PikHolder pikHolder = list.get(position);
        Glide.with(holder.pikImage.getContext()).load(pikHolder.getImg()).into(holder.pikImage);
        holder.name.setText(pikHolder.getPikName());

        holder.layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
             /*   holder.layout.setBackgroundResource(R.drawable.border);
                holder.check.setImageResource(R.drawable.ic_color_check);
                holder.check.setBackgroundResource(R.drawable.circle);*/
                currentPosition = position;
                notifyDataSetChanged();

            }
        });

        if (currentPosition  != -1){
            if (currentPosition==position){
                holder.layout.setBackgroundResource(R.drawable.border);
                holder.check.setImageResource(R.drawable.ic_color_check);
                holder.check.setBackgroundResource(R.drawable.circle);
            }else {
                holder.layout.setBackgroundResource(R.drawable.transparant_bg);
                holder.check.setImageResource(R.drawable.ic_check);
                holder.check.setBackgroundResource(R.drawable.less_primary_circle);
            }
        }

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
        ImageView check;
        TextView name;
        CircleImageView pikImage;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            layout = itemView.findViewById(R.id.layout);
            check = itemView.findViewById(R.id.check);
            pikImage = itemView.findViewById(R.id.pikImage);
            name = itemView.findViewById(R.id.pikName);
        }
    }
}
