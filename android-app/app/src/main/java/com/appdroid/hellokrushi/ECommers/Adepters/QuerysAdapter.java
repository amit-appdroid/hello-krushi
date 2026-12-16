package com.appdroid.hellokrushi.ECommers.Adepters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.ProductServiceDetails;
import com.appdroid.hellokrushi.ECommers.Holders.LeadHolder;
import com.appdroid.hellokrushi.ECommers.Holders.QueryHolder;
import com.appdroid.hellokrushi.ECommers.QueryActivity;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class QuerysAdapter extends  RecyclerView.Adapter<QuerysAdapter.ViewHolder>{

    private Context context;
    private List<QueryHolder> queryHolders;

    public QuerysAdapter(Context context, List<QueryHolder> leads) {
        this.context = context;
        this.queryHolders = leads;
    }

    @NonNull
    @Override
    public QuerysAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
      View view  = LayoutInflater.from(context).inflate(R.layout.enquiry_item,parent,false);
      return new QuerysAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuerysAdapter.ViewHolder holder, int position) {
        QueryHolder queryHolder = queryHolders.get(position);

        holder.userName.setText(queryHolder.getFullname());
        holder.message.setText(queryHolder.getMessage());
        holder.email.setText(queryHolder.getEmail());

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy hh:mm:a", Locale.getDefault());
        String formattedDate = dateFormat.format(queryHolder.getDate());
        holder.date.setText(formattedDate);

    }

    @Override
    public int getItemCount() {
        return queryHolders.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView userName,email,message,date;
        public ViewHolder(@NonNull View view) {
            super(view);
            userName = view.findViewById(R.id.userName);
            email = view.findViewById(R.id.email);
            message = view.findViewById(R.id.message);
            date = view.findViewById(R.id.date);

        }
    }
}
