package com.appdroid.hellokrushi.DroneBooking.Adepter;

import android.app.Dialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.DroneBooking.Holders.DroneOrder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class DroneOrderAdapter extends RecyclerView.Adapter<DroneOrderAdapter.OrderViewHolder> {

    private List<DroneOrder> orderList;

    public DroneOrderAdapter(List<DroneOrder> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.drone_order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        DroneOrder order = orderList.get(position);
        holder.orderName.setText(order.getName());

        // Format the date
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        holder.orderDate.setText(dateFormat.format(order.getDate().toDate()));

        // Load the image (if you have an image URL)
        Glide.with(holder.itemView.getContext())
                .load(order.getCrop())  // Add this method to the DroneOrder class if you have an image URL
                .placeholder(R.drawable.img_drone)
                .into(holder.orderImage);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.showDialog(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {

        ImageView orderImage;
        TextView orderName, orderDate;
        Dialog orderDetail;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderImage = itemView.findViewById(R.id.orderImage);
            orderName = itemView.findViewById(R.id.orderName);
            orderDate = itemView.findViewById(R.id.orderDate);
            orderDetail = new Dialog(itemView.getContext());
            orderDetail.setContentView(R.layout.order_info_dialog);
        }

        public void showDialog(DroneOrder order) {
            TextView userName = orderDetail.findViewById(R.id.userName);
            TextView area = orderDetail.findViewById(R.id.area);
            TextView price = orderDetail.findViewById(R.id.price);
            TextView orderAddress = orderDetail.findViewById(R.id.orderAddress);
            TextView date = orderDetail.findViewById(R.id.date);
            ImageView closeBtn = orderDetail.findViewById(R.id.close);

            userName.setText(order.getUserName());
            area.setText(order.getArea());
            price.setText(order.getPricing());
            orderAddress.setText(order.getCrop());
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            date.setText(dateFormat.format(order.getDate().toDate()));

            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    orderDetail.dismiss();
                }
            });

            orderDetail.show();
        }
    }
}
