package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.CropAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropHolderSat;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import in.galaxyofandroid.spinerdialog.OnSpinerItemClick;
import in.galaxyofandroid.spinerdialog.SpinnerDialog;

public class EditFarm extends AppCompatActivity implements CropAdapter.OnCropClickListener{
    private static final String TAG = "EditFarmTAG";
    TextView cropNameEditText;

    FarmDetails farmDetails;

    LayoutInflater inflater;
    View dialogView;
    AlertDialog.Builder dialogBuilder;

    AlertDialog dialog;

    TextInputEditText varietyEditText;
    Button updateBTN;
    TextView sowingDateEditText;
    String   farmFirebaseDocID ;
    ImageView back;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_farm);
        back = findViewById(R.id.back);
        farmFirebaseDocID = getIntent().getStringExtra("farmFirebaseDocID");

        inflater = LayoutInflater.from(this);
        dialogView = inflater.inflate(R.layout.dialog_crop_details, null);
        dialogBuilder = new AlertDialog.Builder(this);
        dialogBuilder.setView(dialogView);
        dialog = dialogBuilder.create();
        cropNameEditText = findViewById(R.id.cropNameEditText);

        sowingDateEditText = findViewById(R.id.sowingDateEditText);
        updateBTN = findViewById(R.id.updateBTN);
        varietyEditText = findViewById(R.id.varietyEditText);


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        dialogBuilder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        cropNameEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //spinnerDialog.showSpinerDialog();
                showCropSelectionDialog();
            }
        });

        // Set up the sowing date picker
        sowingDateEditText.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                            sowingDateEditText.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                        }
                    }, year, month, day);
            datePickerDialog.show();
        });


        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");

        Log.d(TAG, "getFirebaseDocID: "+farmDetails.getFirebaseDocID());

        populateFields(farmDetails);

        // setupCropNameAutoComplete(cropNameEditText);

        updateBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUpdates();
            }
        });
    }


    private ProgressDialog progressDialog;

    private void showLoadingDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        progressDialog.show();
    }

    private void dismissLoadingDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private CropHolderSat selectedCrop;
    RecyclerView recyclerViewMainCategory;
    private void showCropSelectionDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.activity_select_crop, null);
        dialogBuilder.setView(dialogView);
        AlertDialog dialog = dialogBuilder.create();

        recyclerViewMainCategory = dialogView.findViewById(R.id.recyclerViewMainCategory);
        Button nextButton = dialogView.findViewById(R.id.next);

        recyclerViewMainCategory.setLayoutManager(new GridLayoutManager(this, 3));
        List<CropHolderSat> cropList = new ArrayList<>();
        CropAdapter cropAdapter = new CropAdapter(cropList, this);
        recyclerViewMainCategory.setAdapter(cropAdapter);
        recyclerViewMainCategory.setHasFixedSize(true);
        loadCropsFromFirestore(cropList, cropAdapter);

        nextButton.setOnClickListener(v -> {
            if (selectedCrop != null) {
                cropNameEditText.setText(selectedCrop.getEnglish());
                dialog.dismiss();
            } else {
                Toast.makeText(EditFarm.this, "Please select a crop", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void loadCropsFromFirestore(List<CropHolderSat> cropList, CropAdapter cropAdapter) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Crops").orderBy("sr", Query.Direction.ASCENDING).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    CropHolderSat crop = document.toObject(CropHolderSat.class);
                    cropList.add(crop);
                }
                cropAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Failed to load crops", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onCropClick(CropHolderSat crop, int position) {
        selectedCrop = crop;
        ((CropAdapter) recyclerViewMainCategory.getAdapter()).setCurrentPosition(position);
    }

    private String formatDate(String sowingDate) {
        if (sowingDate == null || sowingDate.isEmpty()) return "";
        String[] dateParts = sowingDate.split("-");
        if (dateParts.length != 3) return sowingDate;  // Return original if format is unexpected

        // Ensure each part is correctly formatted to two digits (dd and mm)
        String year = dateParts[0].length() == 1 ? "0" + dateParts[0] : dateParts[0];
        String month = dateParts[1].length() == 1 ? "0" + dateParts[1] : dateParts[1];
        String day = dateParts[2];

        return day + "-" + month + "-" + year;
    }

    private void populateFields(FarmDetails details) {
        if (details != null) {
            varietyEditText.setText(details.getVariety());
            cropNameEditText.setText(details.getCropType());
            Log.d(TAG, "populateFields: "+formatDate(details.getSowingDate()));
            sowingDateEditText.setText(formatDate(details.getSowingDate()));  // Format the date correctly
        }
    }

    private void saveUpdates() {
        String cropType = cropNameEditText.getText().toString();
        String farmId = farmDetails.getFarmId();
        String variety = varietyEditText.getText().toString();
        String sowingDate = sowingDateEditText.getText().toString();

        if (cropType.isEmpty() || sowingDate.isEmpty()) {
            Toast.makeText(this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
            return; // Stop the function from executing further
        }
        showUpdateProgressDialog();  // Show loading dialog when starting update
        updateFarmDetails(cropType, farmId, variety, sowingDate);
    }




    private void updateFarmDetails(String cropType, String farmId, String variety, String sowingDate) {

        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        String url = "https://micro.satyukt.com/update/cropdetails?key="+getString(R.string.apiKey)+"&croptype=" +
                cropType + "&farm_id=" + farmId + "&crop_variety=" + variety + "&sowing_date=" + sowingDate;

        StringRequest request = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.d(TAG, "onResponse: "+response);
                updateToFirebase();
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                dismissUpdateProgressDialog();
                Toast.makeText(EditFarm.this,""+error.getLocalizedMessage(),Toast.LENGTH_SHORT).show();
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
            }
        });

        request.setRetryPolicy(policy);

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void updateToFirebase() {
        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        String  docId =  sharedPreferences.getString("docID","");

        Map<String, Object> hashMap = new HashMap<>();


        hashMap.put("crop_type",cropNameEditText.getText().toString());
        Log.d(TAG, "updateToFirebase: "+docId+"  farmDocID "+farmFirebaseDocID);


        DocumentReference documentReference = FirebaseFirestore.getInstance().collection("SatToFarm")
                .document(farmFirebaseDocID);

        documentReference.update(hashMap).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()){
                    dismissUpdateProgressDialog();
                    Intent i = new Intent(EditFarm.this,FarmsListFromSat.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finishAffinity();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

            }
        });

    }

    private ProgressDialog updateProgressDialog;

    private void showUpdateProgressDialog() {
        updateProgressDialog = new ProgressDialog(this);
        updateProgressDialog.setMessage("Updating...");
        updateProgressDialog.setCancelable(false);
        updateProgressDialog.show();
    }

    private void dismissUpdateProgressDialog() {
        if (updateProgressDialog != null && updateProgressDialog.isShowing()) {
            updateProgressDialog.dismiss();
        }
    }



    private void setupCropNameAutoComplete(TextView cropNameEditText) {
        showLoadingDialog();  // Show loading dialog
        String url = "https://micro.satyukt.com/Crops";

        // Create a request queue
        RequestQueue queue = Volley.newRequestQueue(this);

        // Request a string response from the provided URL.
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        ArrayList<String> crops = new ArrayList<>();
                        for (int i = 0; i < response.length(); i++) {
                            try {
                                crops.add(response.getString(i));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }

                        cropNameEditText.setVisibility(View.VISIBLE);
                        dismissLoadingDialog();
                        setUpSeachAbleCropDialog(crops,cropNameEditText);

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Handle error
                Toast.makeText(EditFarm.this, "Error fetching crop names", Toast.LENGTH_SHORT).show();
            }
        });

        // Add the request to the RequestQueue.
        queue.add(jsonArrayRequest);
    }
    SpinnerDialog spinnerDialog;
    private void setUpSeachAbleCropDialog(ArrayList<String> crops, TextView cropNameEditText) {


        spinnerDialog=new SpinnerDialog(EditFarm.this,crops,"Select or Search City"
                ,R.style.DialogAnimations_SmileWindow,"Submit");// With 	Animation

        spinnerDialog.setCancellable(true); // for cancellable
        spinnerDialog.setShowKeyboard(false);// for open keyboard by default


        spinnerDialog.bindOnSpinerListener(new OnSpinerItemClick() {
            @Override
            public void onClick(String item, int position) {
                //Toast.makeText(EditFarm.this, item + "  " + position+"", Toast.LENGTH_SHORT).show();
                cropNameEditText.setText(item);
            }
        });
    }
}