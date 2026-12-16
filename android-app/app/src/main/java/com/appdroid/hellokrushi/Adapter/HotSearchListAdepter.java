package com.appdroid.hellokrushi.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appdroid.hellokrushi.Activities.ProductList;
import com.appdroid.hellokrushi.Activities.YojnaActivity;
import com.appdroid.hellokrushi.Holder.HotSearchHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.SearchQueryRoomHolder;
import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class HotSearchListAdepter extends RecyclerView.Adapter<HotSearchListAdepter.ViewHolder> implements Filterable {
    Context context;
    List<HotSearchHolder> list;
    public static  List<HotSearchHolder> searchListAll;

    public HotSearchListAdepter(Context context, List<HotSearchHolder> lists) {
        this.context = context;
        this.list = lists;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.hot_search_item,parent,false);
        this.searchListAll = new ArrayList<>();
        this.searchListAll.addAll(list);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        HotSearchHolder hotSearchHolder = list.get(position);

        if (hotSearchHolder.getImage() != null){
            Glide.with(context).load(hotSearchHolder.getImage()).into(holder.thumb);
        }else {
            holder.thumb.setVisibility(View.GONE);
        }

        holder.searchQuery.setText(list.get(position).getSearchText());
        holder.searchQuery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (context instanceof ProductList){

                    ProductList.gettingDataFromSearch(list.get(position).getSearchText());
                    ProductList.alertDialog.dismiss();

                }else if (context instanceof YojnaActivity){

                    YojnaActivity.gettingDataFromSearch(list.get(position).getSearchText());
                    YojnaActivity.alertDialog.dismiss();

                }

            }
        });

    }

    Filter filter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence charSequence) {
            List<HotSearchHolder> filterFils = new ArrayList<>();

            if (list != null && searchListAll != null){
                Log.d("HHHHHH", "performFiltering: "+searchListAll.size()+" "+list.size());
                if (charSequence.toString().isEmpty()){
                    filterFils.addAll(searchListAll);
                }else {
                    for (HotSearchHolder query : searchListAll){
                        if (query.getSearchText().toLowerCase().contains(charSequence.toString().toLowerCase())){
                            filterFils.add(query);
                        }
                    }
                }
            }

            FilterResults  filterResults = new FilterResults();
            filterResults.values = filterFils;

            return filterResults;
        }

        @Override
        protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
            if (list != null){
                list.clear();
                list.addAll((Collection<? extends HotSearchHolder>) filterResults.values);
                notifyDataSetChanged();
            }

            Log.d("DDDDDDDAAAAAAA", "publishResults: "+list.size());
        }
    };

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public Filter getFilter() {
        return filter;
    }





    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView searchQuery;
        RoundedImageView thumb;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            searchQuery = itemView.findViewById(R.id.recentSearch);
            thumb = itemView.findViewById(R.id.thumb);
        }
    }
}
