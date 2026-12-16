package com.appdroid.hellokrushi.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.appdroid.hellokrushi.Activities.PaymentActivity;
import com.appdroid.hellokrushi.Holder.PackageHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.ViewPlans;

import java.util.List;

public class PackageAdapter extends RecyclerView.Adapter<PackageAdapter.ViewHolder> {
    Context context;
    List<PackageHolder> packageList;
    ViewPager2 viewPager2;
    Resources res;
    int purple, yellow, primary;

    public PackageAdapter(Context context, List<PackageHolder> packageList, ViewPager2 viewPager2) {
        this.context = context;
        this.packageList = packageList;
        this.viewPager2 = viewPager2;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.plan_item,parent,false);
        res = context.getResources();
        purple = res.getColor(R.color.purple_700);
        yellow = res.getColor(R.color.yellow);
        primary = res.getColor(R.color.primary);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PackageHolder packageHolder = packageList.get(position);

        Toast.makeText(context,"onPageSelected: M"+position,Toast.LENGTH_SHORT).show();
        holder.planName.setText(packageHolder.getPackageName());
        holder.discountedPrice.setText("₹ "+packageHolder.getDiscountPrice());
        //holder.mainPrice.setText("₹ "+packageHolder.getPackagePrice());
        holder.duration.setText(packageHolder.getValidityInDays()+" days");
        holder.description.setText(packageHolder.getPackageDescription());
        holder.features.setText(packageHolder.getPackageFeatures());

        if (packageHolder.getPackageName().equals("Monthly")){
            holder.planName.setTextColor(purple);
            holder.duration.setTextColor(purple);
            holder.planLayout.setBackgroundColor(purple);
            //holder.buyNow.setBackgroundResource(R.drawable.yellow_btn);
            Toast.makeText(context,"onPageSelected: M"+position,Toast.LENGTH_SHORT).show();
        }else if (packageHolder.getPackageName().equals("Quarterly")){
            holder.planName.setTextColor(yellow);
            holder.duration.setTextColor(yellow);
            holder.planLayout.setBackgroundColor(yellow);
            //holder.buyNow.setBackgroundResource(R.drawable.login_btn);
            Toast.makeText(context,"onPageSelected: Q"+position,Toast.LENGTH_SHORT).show();
        }else if (packageHolder.getPackageName().equals("Yearly")){
            holder.planName.setTextColor(primary);
            holder.duration.setTextColor(primary);
            holder.planLayout.setBackgroundColor(primary);
            Toast.makeText(context,"onPageSelected: Y"+position,Toast.LENGTH_SHORT).show();
            //holder.buyNow.setBackgroundResource(R.drawable.blue_btn);
        }

        holder.planLayout.setOnClickListener(view -> {
            Intent intent = new Intent(context, PaymentActivity.class);
            intent.putExtra("all",packageHolder);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return packageList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView planName, discountedPrice, mainPrice, duration, features, description;
        RelativeLayout planLayout;
        TextView buyNow;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            planLayout = itemView.findViewById(R.id.planLayout);
            planName = itemView.findViewById(R.id.planName);
            discountedPrice = itemView.findViewById(R.id.discountedPrice);
            //mainPrice = itemView.findViewById(R.id.mainPrice);
            duration = itemView.findViewById(R.id.duration);
            features = itemView.findViewById(R.id.features);
            description = itemView.findViewById(R.id.description);
            //buyNow = itemView.findViewById(R.id.buyNow);
        }
    }
}
