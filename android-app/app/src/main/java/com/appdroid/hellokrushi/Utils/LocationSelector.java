package com.appdroid.hellokrushi.Utils;


import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.appdroid.hellokrushi.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class LocationSelector {

    public static String TAG= "LocationSelectorTAG";

    public static void setup(
            Context context,
            Spinner stateSpinner,
            Spinner districtSpinner,
            Spinner talukaSpinner,
            Spinner villageSpinner,
            View districtLayout,
            View talukaLayout,
            View villageLayout,
            String prefillState,
            String prefillDistrict,
            String prefillTaluka,
            String prefillVillage
    ) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        List<String> stateList = new ArrayList<>();
        List<String> districtList = new ArrayList<>();
        List<String> talukaList = new ArrayList<>();
        List<String> villageList = new ArrayList<>();

        ArrayAdapter<String> stateAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, stateList);
        ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, districtList);
        ArrayAdapter<String> talukaAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, talukaList);
        ArrayAdapter<String> villageAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, villageList);

        stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        talukaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        villageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        stateSpinner.setAdapter(stateAdapter);
        districtSpinner.setAdapter(districtAdapter);
        talukaSpinner.setAdapter(talukaAdapter);
        villageSpinner.setAdapter(villageAdapter);

        // Load States
        db.collection("Locations").get().addOnSuccessListener(query -> {
            stateList.clear();
            stateList.add(context.getResources().getString(R.string.please_select_state));
            for (DocumentSnapshot doc : query) {
                String state = capitalizeWords(doc.getId().replace("_", " "));
                stateList.add(state);
            }
            stateAdapter.notifyDataSetChanged();
            Log.d("LocationSelectorTAG", "onItemSelected: "+prefillState);
            // Pre-select saved state if available
            if (prefillState != null) {
                selectSpinnerItem(stateSpinner, capitalizeWords(prefillState));
            }

        });

        // On State Selected
        stateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (pos == 0) {
                    districtLayout.setVisibility(View.GONE);
                    return;
                }

                districtList.clear();
                talukaList.clear();
                villageList.clear();
                districtAdapter.notifyDataSetChanged();
                talukaAdapter.notifyDataSetChanged();
                villageAdapter.notifyDataSetChanged();

                talukaLayout.setVisibility(View.GONE);
                villageLayout.setVisibility(View.GONE);


                String selectedState = parent.getItemAtPosition(pos).toString().toLowerCase().replace(" ", "_");
                db.collection("Locations").document(selectedState).collection("Districts").get().addOnSuccessListener(districts -> {
                    districtList.clear();
                    districtList.add(context.getResources().getString(R.string.choose_district));



                    for (DocumentSnapshot d : districts) districtList.add(d.getString("name"));
                    districtAdapter.notifyDataSetChanged();
                    districtLayout.setVisibility(View.VISIBLE);

                    Log.d(TAG, "prefillDistrict: "+prefillDistrict);
                    if (prefillDistrict != null) {
                        selectSpinnerItem(districtSpinner, capitalizeWords(prefillDistrict));
                    }

                });
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // On District Selected
        districtSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (pos == 0) {
                    talukaLayout.setVisibility(View.GONE);
                    return;
                }

                // Reset taluka and village when district changes
                talukaList.clear();
                villageList.clear();
                talukaAdapter.notifyDataSetChanged();
                villageAdapter.notifyDataSetChanged();

                villageLayout.setVisibility(View.GONE);


                String selectedState = stateSpinner.getSelectedItem().toString().toLowerCase().replace(" ", "_");
                String selectedDistrict = parent.getItemAtPosition(pos).toString().toLowerCase().replace(" ", "_");
                db.collection("Locations").document(selectedState)
                        .collection("Districts").document(selectedDistrict)
                        .collection("SubDistricts").get().addOnSuccessListener(talukas -> {
                            talukaList.clear();
                            talukaList.add(context.getResources().getString(R.string.choose_taluka));
                            for (DocumentSnapshot t : talukas) talukaList.add(t.getString("name"));
                            talukaAdapter.notifyDataSetChanged();
                            talukaLayout.setVisibility(View.VISIBLE);

                            if (prefillTaluka != null) {
                                selectSpinnerItem(talukaSpinner, capitalizeWords(prefillTaluka));
                            }

                        });


                      Log.d(TAG, "prefillTaluka: "+prefillTaluka);

            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // On Taluka Selected
        talukaSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (pos == 0) {
                    villageLayout.setVisibility(View.GONE);
                    return;
                }
                // Reset village when taluka changes
                villageList.clear();
                villageAdapter.notifyDataSetChanged();



                String selectedState = stateSpinner.getSelectedItem().toString().toLowerCase().replace(" ", "_");
                String selectedTaluka = parent.getItemAtPosition(pos).toString().toLowerCase().replace(" ", "_");
                String selectedDistrict = districtSpinner.getSelectedItem().toString().toLowerCase().replace(" ", "_");

                db.collection("Locations").document(selectedState)
                        .collection("Districts").document(selectedDistrict)
                        .collection("SubDistricts").document(selectedTaluka)
                        .collection("Villages").get().addOnSuccessListener(villages -> {
                            villageList.clear();

                            villageList.add(context.getResources().getString(R.string.choose_village));
                            for (DocumentSnapshot v : villages) villageList.add(v.getString("name"));
                            villageAdapter.notifyDataSetChanged();
                            villageLayout.setVisibility(View.VISIBLE);

                            if (prefillVillage != null) {
                                selectSpinnerItem(villageSpinner, capitalizeWords(prefillVillage));
                            }

                        });
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private static String capitalizeWords(String input) {
        StringBuilder sb = new StringBuilder();
        for (String word : input.split(" ")) {
            if (word.length() > 0)
                sb.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase()).append(" ");
        }
        return sb.toString().trim();
    }


    // Helper to pre-select a value in spinner
    private static void selectSpinnerItem(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }


}
