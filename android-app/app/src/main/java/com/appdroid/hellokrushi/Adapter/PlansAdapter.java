package com.appdroid.hellokrushi.Adapter;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.PaymentActivity;
import com.appdroid.hellokrushi.Holder.PlansHolder;
import com.appdroid.hellokrushi.R;

import java.util.List;

public class PlansAdapter extends RecyclerView.Adapter<PlansAdapter.PlanViewHolder> {

    private Context context;
    private List<PlansHolder> plansList;

    public PlansAdapter(Context context, List<PlansHolder> plansList) {
        this.context = context;
        this.plansList = plansList;
    }

    @NonNull
    @Override
    public PlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_plan_item, parent, false);
        return new PlanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlanViewHolder holder, int position) {
        PlansHolder plan = plansList.get(position);
        holder.textViewPlanName.setText(plan.getPlanName());
        holder.textViewPrice.setText(context.getString(R.string.price) + plan.getPrice());
        holder.textViewDiscountedPrice.setText(context.getString(R.string.discounted_price) + plan.getDiscountedPrice());

        StringBuilder bulletPointsString = new StringBuilder();
        for (String bulletPoint : plan.getBulletPoints()) {
            bulletPointsString.append("• ").append(bulletPoint).append("\n");
        }
        holder.textViewBulletPoints.setText(bulletPointsString.toString().trim());

        holder.buttonPurchaseNow.setOnClickListener(view -> {
            Intent intent = new Intent(context, PaymentActivity.class);
            intent.putExtra("planName", plan.getPlanName());
            intent.putExtra("price", plan.getPrice());
            intent.putExtra("discountedPrice", plan.getDiscountedPrice());
            intent.putExtra("validTill", plan.getValidTill()); // Assuming `selectedPlan` is your PlanHolder instance

            // Add any other plan details you need for the payment process
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return plansList.size();
    }

    static class PlanViewHolder extends RecyclerView.ViewHolder {
        TextView textViewPlanName, textViewBulletPoints, textViewPrice, textViewDiscountedPrice;
        Button buttonPurchaseNow;
        public PlanViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewPlanName = itemView.findViewById(R.id.textViewPlanName);
            textViewBulletPoints = itemView.findViewById(R.id.textViewBulletPoints);
            textViewPrice = itemView.findViewById(R.id.textViewPrice);
            textViewDiscountedPrice = itemView.findViewById(R.id.textViewDiscountedPrice);
            buttonPurchaseNow = itemView.findViewById(R.id.buttonPurchaseNow);

        }
    }
}
