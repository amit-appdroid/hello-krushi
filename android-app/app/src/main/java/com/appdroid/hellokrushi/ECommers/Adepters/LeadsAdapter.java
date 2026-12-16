package com.appdroid.hellokrushi.ECommers.Adepters;
import android.content.Context;
import android.content.Intent;
import android.media.Image;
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

public class LeadsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>  {

    private Context context;
    private List<LeadHolder> leads;
    private static final int VIEW_TYPE_LEAD = 0;
    private static final int VIEW_TYPE_DATE_LABEL = 1;

    public LeadsAdapter(Context context, List<LeadHolder> leads) {
        this.context = context;
        this.leads = leads;
    }
    @Override
    public int getItemViewType(int position) {
        // Assume the first item and items with different dates need a label
        if (position == 0 || !isSameDay(leads.get(position - 1).getDate(), leads.get(position).getDate())) {
            return VIEW_TYPE_DATE_LABEL;
        }
        return VIEW_TYPE_LEAD;
    }

    private boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(date1);
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_DATE_LABEL) {
            View view = LayoutInflater.from(context).inflate(R.layout.lead_item_top, parent, false);
            return new DateLabelViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.lead_item, parent, false);
            return new LeadViewHolder(view);
        }
    }
    private String getFormattedTime(Date date) {
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return timeFormat.format(date);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder leadViewHolderholder, int position) {

        LeadHolder lead = leads.get(position);
        String formattedTime = getFormattedTime(lead.getDate());
        if (getItemViewType(position) == VIEW_TYPE_DATE_LABEL) {
            DateLabelViewHolder dateLabelViewHolder = (DateLabelViewHolder) leadViewHolderholder;
            dateLabelViewHolder.dateLabel.setText(getFormattedDate(leads.get(position).getDate()));

            dateLabelViewHolder.productTitle.setText(lead.getProductName());
            dateLabelViewHolder.leadName.setText(lead.getUserName());
            dateLabelViewHolder.leadContact.setText(lead.getUserContact());

            Glide.with(context).load(lead.getProductImage()).into(dateLabelViewHolder.productImage);

            dateLabelViewHolder.productImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    getProductInfoFromDocID(lead.getProductDocId());

                    Log.d("getProductDocId()", "onClick: "+lead.getProductDocId());

                }
            });
            dateLabelViewHolder.call.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + lead.getUserContact()));
                    context.startActivity(intent);
                }
            });

            dateLabelViewHolder.whatsapp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String url = "https://api.whatsapp.com/send?phone=" + lead.getUserContact();
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setData(Uri.parse(url));
                    if (i.resolveActivity(context.getPackageManager()) != null) {
                        context.startActivity(i);
                    } else {
                        Toast.makeText(context, "WhatsApp not installed.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            dateLabelViewHolder.time.setText(formattedTime);

        } else {
            LeadViewHolder leadViewHolder = (LeadViewHolder) leadViewHolderholder;

            // Bind lead data here

            leadViewHolder.productTitle.setText(lead.getProductName());
            leadViewHolder.leadName.setText(lead.getUserName());
            leadViewHolder.leadContact.setText(lead.getUserContact());

            Glide.with(context).load(lead.getProductImage()).into(leadViewHolder.productImage);

            leadViewHolder.productImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    getProductInfoFromDocID(lead.getProductDocId());

                    Log.d("getProductDocId()", "onClick: "+lead.getProductDocId());

                }
            });
            leadViewHolder.call.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + lead.getUserContact()));
                    context.startActivity(intent);
                }
            });

            leadViewHolder.whatsapp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String url = "https://api.whatsapp.com/send?phone=" + "91"+lead.getUserContact();
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setData(Uri.parse(url));
                    if (i.resolveActivity(context.getPackageManager()) != null) {
                        context.startActivity(i);
                    } else {
                        Toast.makeText(context, "WhatsApp not installed.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            leadViewHolder.time.setText(formattedTime);

        }
    }
    private String getFormattedDate(Date date) {
        Calendar leadCal = Calendar.getInstance();
        leadCal.setTime(date);

        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DATE, -1);

        if (leadCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                leadCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            return "Today";
        } else if (leadCal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                leadCal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) {
            return "Yesterday";
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            return dateFormat.format(date);
        }
    }




    @Override
    public int getItemCount() {
        return leads.size();
    }
    private void getProductInfoFromDocID(String productDocId) {



        DocumentReference documentReference = FirebaseFirestore.getInstance()
                .collection("ECommerce").document(productDocId);

        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                ProductHolder productHolder = documentSnapshot.toObject(ProductHolder.class);
                productHolder.setDocId(documentReference.getId());

                Intent intent = new Intent(context, ProductServiceDetails.class);
                intent.putExtra("all",productHolder);
                context.startActivity(intent);

            }
        });


    }
    public static class LeadViewHolder extends RecyclerView.ViewHolder {
        public TextView productTitle, leadName, leadContact;
            ImageView productImage;
        public TextView time; // Declare the TextView

        LinearLayout call,whatsapp;
        public LeadViewHolder(View itemView) {
            super(itemView);
            productTitle = itemView.findViewById(R.id.productTitle);
            leadName = itemView.findViewById(R.id.leadName);
            leadContact = itemView.findViewById(R.id.leadContact);
            productImage = itemView.findViewById(R.id.productImage);
            call = itemView.findViewById(R.id.call);
            whatsapp = itemView.findViewById(R.id.whatsapp);
            time = itemView.findViewById(R.id.time); // Initialize the TextView
        }
    }

    public static class DateLabelViewHolder extends RecyclerView.ViewHolder {
        TextView dateLabel;
        public TextView productTitle, leadName, leadContact;
        ImageView productImage;
        public TextView time; // Declare the TextView

        LinearLayout call,whatsapp;
        public DateLabelViewHolder(View itemView) {
            super(itemView);
            dateLabel = itemView.findViewById(R.id.dayTag); // Adjust this ID based on your layout
            productTitle = itemView.findViewById(R.id.productTitle);
            leadName = itemView.findViewById(R.id.leadName);
            leadContact = itemView.findViewById(R.id.leadContact);
            productImage = itemView.findViewById(R.id.productImage);
            call = itemView.findViewById(R.id.call);
            whatsapp = itemView.findViewById(R.id.whatsapp);
            time = itemView.findViewById(R.id.time); // Initialize the TextView

        }
    }

}
