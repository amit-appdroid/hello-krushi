package com.appdroid.hellokrushi.Adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Holder.Review;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;

import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    Context context;

    public ReviewAdapter(List<Review> reviewList, Context context) {
        this.context =context;
        this.reviewList = reviewList;
    }

    @Override
    public ReviewViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.review_item, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        holder.reviewText.setText(review.getReview());
        holder.userName.setText(review.getFarmerName());
        holder.location.setText(review.getLocation());
        Glide.with(context).load(review.getIma()).into(holder.reviewImage);
        holder.rating.setText(review.getRating());
        // Load the image into reviewImage using a library like Picasso or Glide

        /*if (review.getShopLink() != null){
            if (!review.getShopLink().equals("")){
                holder.viewWebsite.setVisibility(View.VISIBLE);
            }
        }*/

        holder.viewWebsite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (review.getShopLink() != null){
                    openCustomTab(review.getShopLink());
                }

            }
        });

    }
    private void openCustomTab(String url) {
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        builder.setToolbarColor(ContextCompat.getColor(context, R.color.primaryDark));
        CustomTabsIntent customTabsIntent = builder.build();
        customTabsIntent.launchUrl(context, Uri.parse(url));
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    private List<Review> reviewList;

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        public TextView reviewText,rating,viewWebsite;
        public TextView userName;
        public TextView location;
        public ImageView reviewImage;

        public ReviewViewHolder(View itemView) {
            super(itemView);
            reviewText = itemView.findViewById(R.id.review);
            userName = itemView.findViewById(R.id.userName);
            location = itemView.findViewById(R.id.location);
            reviewImage = itemView.findViewById(R.id.reviewImage);
            rating = itemView.findViewById(R.id.rating);
            viewWebsite = itemView.findViewById(R.id.viewWebsite);
        }
    }
}
