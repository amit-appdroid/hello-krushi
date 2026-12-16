package com.appdroid.hellokrushi.satelliteFunctions;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Activities.FarmDetails;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.CropAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.CropHolderSat;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SelectFarmDetails extends AppCompatActivity implements CropAdapter.OnCropClickListener {

    private static final String TAG = "SelectFarmDetails";

    private TextInputEditText nameEditText, varietyEditText;
    private TextView cropNameEditText, sowingDateEditText;
    private Spinner farmsTypeSpinner;
    private Button nextButton;

    AlertDialog.Builder builder;
    public static AlertDialog alertDialog;
    private String selectedType;
    private SharedPreferences sharedPreferences;
    private String userName;
    private CropHolderSat selectedCrop;

    private static final int REQUEST_CODE_ADD_FARM = 1;

    LinearLayout selectFarmArea;
    private ProgressDialog progressDialog;

    private void changeLocale(String lang) {
        if (lang.equalsIgnoreCase(""))
            return;
        Locale myLocale = new Locale(lang);
        // saveLocale(lang);
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferencesA = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferencesA.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_select_farm_details);


        sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        userName = sharedPreferences.getString("userName", "");

        nameEditText = findViewById(R.id.name);
        varietyEditText = findViewById(R.id.varietyEditText);
        cropNameEditText = findViewById(R.id.cropNameEditText);
        sowingDateEditText = findViewById(R.id.sowingDateEditText);
        farmsTypeSpinner = findViewById(R.id.farmsType);
        nextButton = findViewById(R.id.next);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.farm_type, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        farmsTypeSpinner.setAdapter(adapter);

        cropNameEditText.setOnClickListener(v -> showCropSelectionDialog());

        sowingDateEditText.setOnClickListener(v -> showDatePickerDialog());

        nextButton.setOnClickListener(v -> onSubmit());
        selectFarmArea = findViewById(R.id.selectFarmArea);


        selectFarmArea.setOnClickListener(v -> {
            Intent intent = new Intent(SelectFarmDetails.this, NewAddToFarm.class);
            startActivityForResult(intent, REQUEST_CODE_ADD_FARM);
        });

        farmsTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0){
                    selectedType = null;
                }else {
                    selectedType = parent.getItemAtPosition(position).toString();
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedType = null;
            }
        });
    }
    String encodedCoords;
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ADD_FARM && resultCode == RESULT_OK && data != null) {
            encodedCoords = data.getStringExtra("encodedCoords");
            if (encodedCoords != null) {
                // Handle the encoded coordinates
                Log.d("CHETANASHOK", "onActivityResult: "+encodedCoords);

            }
        }
    }

    private void showLoadingDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting... Please wait.");
        progressDialog.setCancelable(false);  // Optional: make the dialog non-cancelable
        progressDialog.show();
    }

    private void dismissLoadingDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void submitFarmDetails(String cropType, String encodedCoords, String sowingDate, String cropVariety, String farmName) {
        try {
            // Base URL
            String baseUrl = "https://micro.satyukt.com/postjson2";


            if (selectedType.equals("शेत")){
                selectedType = "Farm";
            }else if (selectedType.equals("पॉलीहाऊस")){
                selectedType = "Polyhouse";
            }else if (selectedType.equals("टेरेस गार्डन")){
                selectedType = "Terrace Garden";
            }else if (selectedType.equals("पाणवठे शेत")){
                selectedType = "Water Body";
            }


            // Prepare other parameters
            String encodedName = URLEncoder.encode(farmName, "UTF-8");
            String encodedCropType = URLEncoder.encode(cropType, "UTF-8");
            String encodedCategory = URLEncoder.encode(selectedType.toLowerCase(), "UTF-8");
            String encodedSowingDate = URLEncoder.encode(sowingDate, "UTF-8");
            String encodedCropVariety = URLEncoder.encode(cropVariety, "UTF-8");
            String encodedKey = URLEncoder.encode("7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=", "UTF-8");

            // Concatenate all parameters to the base URL
            String fullUrl = baseUrl + "?name=" + encodedName + "&coordinates=" + encodedCoords + "&croptype=" + encodedCropType
                    + "&category=" + encodedCategory + "&sowingdate=" + encodedSowingDate + "&crop_variety=" + encodedCropVariety
                    + "&key=" + encodedKey;

            Log.d(TAG, "submitFarmDetails: " + fullUrl);

            // Send GET request
            RequestQueue queue = Volley.newRequestQueue(this);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, fullUrl,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d("CHETANASHOK", "StringRequest: " + response);
                            saveToFirebase(response, cropType);
                            Toast.makeText(SelectFarmDetails.this, "Farm submitted successfully!", Toast.LENGTH_SHORT).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            dismissLoadingDialog();

                            if (error instanceof TimeoutError) {
                                Log.e("CHETANASHOK", "onErrorResponse: " + error.toString());
                                Toast.makeText(SelectFarmDetails.this, "Error submitting farm details", Toast.LENGTH_SHORT).show();
                            } else {
                                Log.e("CHETANASHOK", "onErrorResponse: " + error.toString());
                                Toast.makeText(SelectFarmDetails.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        }
                    });
            int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
            RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            stringRequest.setRetryPolicy(policy);
            queue.add(stringRequest);
        } catch (UnsupportedEncodingException e) {
            Log.e("CHETANASHOK", "Encoding Error: " + e.getMessage());
        }
    }

    private void saveToFirebase(String response, String cropType) {
        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        String docId = sharedPreferences.getString("docID", "");
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray coordinatesArray = jsonObject.getJSONObject("geo_json")
                    .getJSONObject("geometry")
                    .getJSONArray("coordinates")
                    .getJSONArray(0);  // Get the first polygon (outer boundary)

            List<GeoPoint> geoPoints = new ArrayList<>();
            for (int i = 0; i < coordinatesArray.length(); i++) {
                JSONArray coord = coordinatesArray.getJSONArray(i);
                double lat = coord.getDouble(1);
                double lon = coord.getDouble(0);
                geoPoints.add(new GeoPoint(lat, lon));  // Create a GeoPoint for each coordinate
            }

            Map<String, Object> farmData = new HashMap<>();
            farmData.put("name", jsonObject.getString("name"));
            farmData.put("area", jsonObject.getDouble("Area"));
            farmData.put("center", new GeoPoint(jsonObject.getJSONArray("Center").getDouble(1),
                    jsonObject.getJSONArray("Center").getDouble(0)));
            farmData.put("district", jsonObject.getString("District"));
            farmData.put("state", jsonObject.getString("State"));
            farmData.put("crop_type", cropType);
            farmData.put("coordinates", geoPoints);  // Save the list of GeoPoints
            farmData.put("farmID", jsonObject.getString("ID"));
            farmData.put("user_id", jsonObject.getString("user_id"));



            farmData.put("farmType", selectedType);

            farmData.put("status", "unpaid");
            farmData.put("firebaseUserId", FirebaseAuth.getInstance().getCurrentUser().getUid());
            farmData.put("cropImage",selectedCrop.getImage());
            farmData.put("date",new Timestamp(new Date()));
            // Add a new document with a generated ID in collection "farms"
         /*   db.collection("Userinfo")
                    .document(docId)
                    .collection("SatToFarm")
                    .add(farmData)*/

            db.collection("SatToFarm")
                    .add(farmData)
                    .addOnSuccessListener(documentReference -> {



                        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                dismissLoadingDialog();
                                Farm farm = documentSnapshot.toObject(Farm.class);
                                farm.setCrop_type(cropType);
                                farm.setDocID(documentSnapshot.getId());
                                Intent i = new Intent(SelectFarmDetails.this,SatellitePayment.class);
                                i.putExtra("all",farm);
                                startActivity(i);
                                finish();
                            }
                        });

                   /*     Intent i = new Intent(SelectFarmDetails.this, FarmsListFromSat.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finishAffinity();*/
                        Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                        // Toast.makeText(getApplicationContext(), "Farm saved to Firestore!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error adding document", e);
                        Toast.makeText(getApplicationContext(), "Error saving farm to Firestore", Toast.LENGTH_SHORT).show();
                    });
        } catch (JSONException e) {
            Log.e(TAG, "Json parsing error: " + e.getMessage());
            Toast.makeText(getApplicationContext(), "Parsing error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }




    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> sowingDateEditText.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year1),
                year, month, day);
        datePickerDialog.show();
    }
    RecyclerView recyclerViewMainCategory;
    private void showCropSelectionDialog() {
        Rect displayRectangle = new Rect();
        Window window = SelectFarmDetails.this.getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(SelectFarmDetails.this).inflate(R.layout.activity_select_crop, viewGroup, false);
        dialogView.setMinimumWidth((int)(displayRectangle.width() * 1f));
        dialogView.setMinimumHeight((int)(displayRectangle.height() * 1f));

        recyclerViewMainCategory = dialogView.findViewById(R.id.recyclerViewMainCategory);
        Button nextButton = dialogView.findViewById(R.id.next);

        ImageView back = dialogView.findViewById(R.id.back);

        recyclerViewMainCategory.setLayoutManager(new GridLayoutManager(this, 3));
        List<CropHolderSat> cropList = new ArrayList<>();
        CropAdapter cropAdapter = new CropAdapter(cropList, this);
        recyclerViewMainCategory.setAdapter(cropAdapter);
        recyclerViewMainCategory.setHasFixedSize(true);
        loadCropsFromFirestore(cropList, cropAdapter);

        dialogBuilder.setView(dialogView);

        alertDialog = dialogBuilder.create();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        nextButton.setOnClickListener(v -> {
            if (selectedCrop != null) {
                cropNameEditText.setText(selectedCrop.getEnglish());
                alertDialog.dismiss();
            } else {
                Toast.makeText(SelectFarmDetails.this, "Please select a crop", Toast.LENGTH_SHORT).show();
            }
        });

        alertDialog.show();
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

    private void onSubmit() {



        String farmName = nameEditText.getText().toString();
        String variety = varietyEditText.getText().toString();
        String sowingDate = sowingDateEditText.getText().toString();

        if (farmName.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_enter_a_farm_name), Toast.LENGTH_SHORT).show();
            nameEditText.setError(getString(R.string.please_enter_a_farm_name));
            return;
        }

        if (selectedCrop == null) {
            Toast.makeText(this,getString( R.string.please_select_a_crop), Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedType == null) {
            Toast.makeText(this,getString(R.string.please_select_a_farm_type), Toast.LENGTH_SHORT).show();
            return;
        }

        if (sowingDate.isEmpty()) {
            Toast.makeText(this,getString(R.string.please_enter_a_sowing_date), Toast.LENGTH_SHORT).show();
            return;
        }

        if (encodedCoords == null || encodedCoords.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_locate_your_farm_on_the_map), Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading dialog and submit farm details
        showLoadingDialog();
        submitFarmDetails(selectedCrop.getEnglish(), encodedCoords, sowingDate, variety, farmName);
    }

}
