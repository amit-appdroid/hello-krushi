package com.appdroid.hellokrushi.satelliteFunctions.fragments;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.DiseaseAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.DiseaseModel;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.annotations.NonNull;


public class DiseaseFragment extends Fragment {

    private RecyclerView recyclerView;
    private DiseaseAdapter adapter;
    private List<DiseaseModel>  diseaseList = new ArrayList<>();

    public DiseaseFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_disease, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.rvDiseases);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DiseaseAdapter(diseaseList,getContext());
        recyclerView.setAdapter(adapter);
    }



    public void updateDiseases(List<DiseaseModel> diseases) {
        if (diseaseList != null) {
            diseaseList.clear(); // Clear existing data
            diseaseList.addAll(diseases); // Add all the new data
            adapter.notifyDataSetChanged(); // Notify the adapter of the data change
        } else {
            Log.e("PestFragment", "pestList is null when trying to update pests.");
        }
    }


}