package com.appdroid.hellokrushi.satelliteFunctions.fragments;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.PestAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.PestModel;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.annotations.NonNull;


public class PestFragment extends Fragment {
    private RecyclerView recyclerView;
    private PestAdapter adapter;
    private List<PestModel> pestList;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_pest, container, false);


        return view;
    }

    public PestFragment() {
        // Required empty public constructor
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.rvPests);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        pestList = new ArrayList<>();
        adapter = new PestAdapter(pestList,getContext());
        recyclerView.setAdapter(adapter);
    }

    public void updatePests(List<PestModel> pests) {
        this.pestList.clear();
        this.pestList.addAll(pests);
        adapter.notifyDataSetChanged();
    }

}