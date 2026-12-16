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
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.SearchQueryRoomHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SearchListAdepter extends RecyclerView.Adapter<SearchListAdepter.ViewHolder> implements Filterable {
    Context context;
    List<SearchQueryRoomHolder> list;
    public static  List<SearchQueryRoomHolder> searchListAll;
    String fromFlag;

    public SearchListAdepter(Context context, List<SearchQueryRoomHolder> lists, String fromYojna) {
        this.context = context;
        this.list = lists;
        this.fromFlag = fromYojna;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.rrecent_search_item,parent,false);
        this.searchListAll = new ArrayList<>();
        this.searchListAll.addAll(list);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.searchQuery.setText(list.get(position).getQuery());
        holder.searchQuery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (fromFlag.equals("fromYojna")){
                    YojnaActivity.gettingDataFromSearch(list.get(position).getQuery());
                    YojnaActivity.alertDialog.dismiss();
                }else {
                    ProductList.gettingDataFromSearch(list.get(position).getQuery());
                    ProductList.alertDialog.dismiss();
                }

            }
        });

    }

    Filter filter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence charSequence) {
            List<SearchQueryRoomHolder> filterFils = new ArrayList<>();

            if (list != null && searchListAll != null){
                Log.d("HHHHHH", "performFiltering: "+searchListAll.size()+" "+list.size());
                if (charSequence.toString().isEmpty()){
                    filterFils.addAll(searchListAll);
                }else {
                    for (SearchQueryRoomHolder query : searchListAll){
                        if (query.getQuery().toLowerCase().contains(charSequence.toString().toLowerCase())){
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
                list.addAll((Collection<? extends SearchQueryRoomHolder>) filterResults.values);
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
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            searchQuery = itemView.findViewById(R.id.recentSearch);
        }
    }
}
