package com.appdroid.hellokrushi.Activities;

import static android.view.KeyEvent.KEYCODE_BACK;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.icu.text.SimpleDateFormat;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Adapter.MainCatAdapter;
import com.appdroid.hellokrushi.Adapter.PikAdapter;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictDataSet;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolderForRegistration;
import com.appdroid.hellokrushi.Holder.MainCatHolder;
import com.appdroid.hellokrushi.Holder.PikHolder;
import com.appdroid.hellokrushi.Holder.ShetiHolder;
import com.appdroid.hellokrushi.Holder.ShetiMainCatHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.AppUtils;
import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
import com.appdroid.hellokrushi.Utils.LocationSelector;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;
import com.appdroid.hellokrushi.retrofit.OurRetrofit;
import com.appdroid.hellokrushi.satelliteFunctions.FarmsListFromSat;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.annotations.NotNull;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class FarmDetails extends AppCompatActivity {

    private static final String TAG = "FarmDetailsAppCompatActivity";
    String selectedCropCat;
    Spinner edCropCategory;
    Spinner edFarmArea,landTypesSpinner;
    String  cropDate, docID;
    TextView skip, edCropDate, selectCrop;
    Button submit;
    ImageView back;
    GridLayoutManager manager, mainCatManager;
    List<PikHolder> list;
    List<MainCatHolder> catList;
    MainCatAdapter catAdapter;
    PikAdapter adapter;
    AlertDialog.Builder builder;
    RecyclerView recyclerView, mainCatRecyclerView;
    public static AlertDialog alertDialog;
    private ArrayAdapter<CharSequence> cropAdepter, cropCategoryAdapter;

    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    Calendar myCalendar;

    String action,selectedLandType,selectedFarmArea;

    SharedPreferences sharedPreferences;

    String state,district,tahsil,village;



    RelativeLayout notFound,pikNameLayout;
    LinearLayout recyclerLayout;
    CircleImageView pikImage;
    TextView pikName;

    EditText edSheti;
    PikHolder pikHolder;

    ShetiHolder shetiHolder;
    TextView txtForSelectPik;

    BroadcastReceiver broadcastReceiver;
    Dialog gotoSatellite;
    TextView visit, cancel;


    String selectedDistrict,selectedTaluka,selectedVillage,selectedState;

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

    Spinner stateSpinner, districtSpinner, talukaSpinner, villageSpinner;
    LinearLayout districtLayoutENG,talukaLayout,villageLayout;

    ArrayAdapter<String> shetiKhetraAdepter,landTypeAdepter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_farm_details);

        stateSpinner = findViewById(R.id.stateSpinner);
        districtSpinner = findViewById(R.id.districtSpinnerENG);
        talukaSpinner = findViewById(R.id.talukaSpinner);
        villageSpinner = findViewById(R.id.villageSpinner);


        gotoSatellite = new Dialog(FarmDetails.this);
        gotoSatellite.setContentView(R.layout.goto_satellite_dialog);
        visit = gotoSatellite.findViewById(R.id.visit);
        cancel = gotoSatellite.findViewById(R.id.cancel);



        broadcastReceiver = new ConnectionReceiver();
        registerNetworkBroadcast();

        getCurrentUserInfo();

        sharedPreferences = getSharedPreferences("userData",MODE_PRIVATE);
        state = sharedPreferences.getString("state","");
        district = sharedPreferences.getString("district","");
        tahsil =  sharedPreferences.getString("tahsil","");
        village = sharedPreferences.getString("village","");

        docID = getIntent().getStringExtra("docId");
        action = getIntent().getAction();

        if (action != null){
            if (action.equals("updateSheti")){
                shetiHolder = (ShetiHolder) getIntent().getSerializableExtra("all");
                pikHolder = new PikHolder();
                pikHolder.setImg(shetiHolder.getPikImage());
                pikHolder.setPikName(shetiHolder.getCrop());
            }
        }

        myCalendar = Calendar.getInstance();

        edFarmArea = findViewById(R.id.edFarmArea);


        //edCrop = findViewById(R.id.edCrop);
        edCropDate = findViewById(R.id.edCropDate);
        selectCrop = findViewById(R.id.selectCrop);
        back = findViewById(R.id.back);
        skip = findViewById(R.id.skip);
        submit = findViewById(R.id.submit);

        edSheti = findViewById(R.id.edSheti);
        txtForSelectPik = findViewById(R.id.txt);

        pikNameLayout = findViewById(R.id.pikNameLayout);
        pikImage = findViewById(R.id.pikImage);
        pikName = findViewById(R.id.pikName);

        String[] marathiArray = getResources().getStringArray(R.array.shetiUnits_mr);
        String[] displayArray = getResources().getStringArray(R.array.shetiUnits);



        // Set display values to spinner
        shetiKhetraAdepter= new ArrayAdapter<>(this, R.layout.spinner_layout, displayArray);
        shetiKhetraAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        edFarmArea.setAdapter(shetiKhetraAdepter);


        String[] landTypeDisplay = getResources().getStringArray(R.array.jaminichaPrakar_display);
        String[] landTypeMarathi = getResources().getStringArray(R.array.jaminichaPrakar_marathi);



        landTypesSpinner = findViewById(R.id.edLandType);
        landTypeAdepter = new ArrayAdapter<>(this, R.layout.spinner_layout, landTypeDisplay);
        landTypeAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        landTypesSpinner.setAdapter(landTypeAdepter);

        //edCrop = findViewById(R.id.edCrop);
        cropAdepter = ArrayAdapter.createFromResource(this,R.array.annadhanya,R.layout.spinner_layout);
        cropAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        //edCrop.setAdapter(cropAdepter);

        if (action != null){
            if (action.equals("fromFragment") || action.equals("updateSheti")){
                skip.setVisibility(View.GONE);
            }
        }

        districtLayoutENG = findViewById(R.id.districtLayoutENG);
        talukaLayout = findViewById(R.id.talukaLayout);
        villageLayout = findViewById(R.id.villageLayout);


        DatePickerDialog.OnDateSetListener date =new DatePickerDialog.OnDateSetListener() {
            @RequiresApi(api = Build.VERSION_CODES.N)
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH,month);
                myCalendar.set(Calendar.DAY_OF_MONTH,day);
                updateLabel();
            }
        };

        edCropDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new DatePickerDialog(FarmDetails.this,date,myCalendar.get(Calendar.YEAR),myCalendar.get(Calendar.MONTH),myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        landTypesSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                //selectedLandType = adapterView.getSelectedItem().toString().trim();
                selectedLandType = landTypeMarathi[i];

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        Rect displayRectangle = new Rect();
        Window window = FarmDetails.this.getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(displayRectangle);
        builder = new AlertDialog.Builder(FarmDetails.this,R.style.CustomAlertDialog);
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(FarmDetails.this).inflate(R.layout.choose_crrop_dialog, viewGroup, false);
        dialogView.setMinimumWidth((int)(displayRectangle.width() * 1f));
        dialogView.setMinimumHeight((int)(displayRectangle.height() * 1f));

        catList = new ArrayList<>();
        mainCatRecyclerView = dialogView.findViewById(R.id.recyclerViewMainCategory);
        mainCatRecyclerView.hasFixedSize();
        mainCatRecyclerView.setLayoutManager(new LinearLayoutManager(FarmDetails.this));

        mainCatManager = new GridLayoutManager(FarmDetails.this,3);
        mainCatRecyclerView.setLayoutManager(mainCatManager);

        notFound = dialogView.findViewById(R.id.notFound);
        recyclerLayout  = dialogView.findViewById(R.id.recyclerLayout);

        builder.setView(dialogView);

        TextView done = dialogView.findViewById(R.id.done);

        alertDialog = builder.create();


        Log.d(TAG, "onCreateAAAAAAAA: "+state);

        LocationSelector.setup(
                this,
                findViewById(R.id.stateSpinner),
                findViewById(R.id.districtSpinnerENG),
                findViewById(R.id.talukaSpinner),
                findViewById(R.id.villageSpinner),
                findViewById(R.id.districtLayoutENG),
                findViewById(R.id.talukaLayout),
                findViewById(R.id.villageLayout),
                state,
                district,
                tahsil,
                village
        );




        selectCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                pikHolder = null;
                pikNameLayout.setVisibility(View.GONE);

                ImageView back;
                back = dialogView.findViewById(R.id.back);

                edCropCategory = dialogView.findViewById(R.id.edCropCategory);
                recyclerView = dialogView.findViewById(R.id.recyclerView);
                recyclerView.hasFixedSize();
                recyclerView.setLayoutManager(new LinearLayoutManager(FarmDetails.this));

                list = new ArrayList<>();
                manager = new GridLayoutManager(FarmDetails.this, 3);
                recyclerView.setLayoutManager(manager);

                cropCategoryAdapter = ArrayAdapter.createFromResource(FarmDetails.this,R.array.pikCategory,R.layout.spinner_layout);
                cropCategoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                edCropCategory.setAdapter(cropCategoryAdapter);

                back.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if ((recyclerLayout.getVisibility()==View.VISIBLE) && (alertDialog.isShowing())){
                            recyclerLayout.setVisibility(View.GONE);
                            mainCatRecyclerView.setVisibility(View.VISIBLE);
                        }else {
                            alertDialog.dismiss();
                        }

                    }
                });


                visit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent i = new Intent(FarmDetails.this, FarmsListFromSat.class);
                        startActivity(i);
                        finishAffinity();
                    }
                });

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        gotoSatellite.dismiss();
                        Intent intent = new Intent(FarmDetails.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    }
                });


                edCropCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        selectedCropCat = adapterView.getSelectedItem().toString().trim();
                        getPik(selectedCropCat);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });


                alertDialog.show();
            }
        });

        if(action != null){
            if (action.equals("updateSheti")){
                setDataToAllFields();
            }else if (action.equals("fromFragment")){
                submit.setText(getString(R.string.save));
            }
        }

        alertDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                Log.d(TAG, "onKey: "+keyEvent+" dialogInterface:"+dialogInterface+" i="+i);
                if (keyEvent.getKeyCode() == KEYCODE_BACK && recyclerLayout.getVisibility()==View.VISIBLE){

                    recyclerLayout.setVisibility(View.GONE);
                    mainCatRecyclerView.setVisibility(View.VISIBLE);
                    return true;

                }else {

                    return false;
                }

            }
        });

        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    if (PikAdapter.currentPosition == -1){
                        Toast.makeText(FarmDetails.this, getString(R.string.please_select_crop), Toast.LENGTH_SHORT).show();
                    }else {
                        pikHolder = list.get(PikAdapter.currentPosition);

                        pikName.setText(pikHolder.getPikName());
                        Glide.with(FarmDetails.this).load(pikHolder.getImg()).into(pikImage);
                        pikNameLayout.setVisibility(View.VISIBLE);
                        alertDialog.dismiss();
                        recyclerLayout.setVisibility(View.GONE);
                        mainCatRecyclerView.setVisibility(View.VISIBLE);

                        list.clear();
                        adapter.notifyDataSetChanged();
                    }
                }catch (Exception e){
                    Toast.makeText(FarmDetails.this, getString(R.string.please_select_crop), Toast.LENGTH_SHORT).show();
                }

            }
        });


        edFarmArea.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // selectedFarmArea = adapterView.getSelectedItem().toString().trim();
                selectedFarmArea = marathiArray[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                cropDate = edCropDate.getText().toString();

                selectedDistrict = districtSpinner.getSelectedItem().toString();
                selectedTaluka = talukaSpinner.getSelectedItem().toString();
                selectedVillage = villageSpinner.getSelectedItem().toString();
                selectedState = stateSpinner.getSelectedItem().toString();

                if (!edSheti.getText().toString().isEmpty()
                        && edFarmArea.getSelectedItemPosition() != 0
                        && landTypesSpinner.getSelectedItemPosition() != 0
                        && !cropDate.isEmpty()
                        && stateSpinner.getSelectedItemPosition() !=0
                        && districtSpinner.getSelectedItemPosition() != 0
                        && talukaSpinner.getSelectedItemPosition() != 0
                        && villageSpinner.getSelectedItemPosition() != 0
                        && pikHolder != null) {

                    if (action != null) {
                        if (action.equals("fromFragment") && pikHolder != null) {
                            Log.d(TAG, "tresssss 1 ");
                            uploadDataByQuery();
                        } else if (action.equals("updateSheti")) {
                            Log.d(TAG, "tresssss 2 ");
                            uploadData();
                        } else {
                            Log.d(TAG, "tresssss 3 ");
                            uploadDataWithDocument();
                        }
                    } else {
                        Log.d(TAG, "tresssss 4 ");
                        uploadDataWithDocument();
                    }

                } else {
                    if (edSheti.getText().toString().isEmpty()) {
                        edSheti.setError(edSheti.getHint());
                        edSheti.requestFocus();
                    } else if (edFarmArea.getSelectedItemPosition() == 0) {
                        Toast.makeText(FarmDetails.this, getString(R.string.select_farm_area), Toast.LENGTH_SHORT).show();
                        edFarmArea.requestFocus();
                    } else if (landTypesSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(FarmDetails.this, getString(R.string.select_land_type), Toast.LENGTH_SHORT).show();
                    } else if (pikHolder == null) {
                        Toast.makeText(FarmDetails.this, getString(R.string.select_crop_warning), Toast.LENGTH_SHORT).show();
                    } else if (cropDate.isEmpty()) {
                        Toast.makeText(FarmDetails.this, getString(R.string.enter_crop_date_warning), Toast.LENGTH_SHORT).show();
                    } else if (stateSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(FarmDetails.this, getString(R.string.please_select_state), Toast.LENGTH_SHORT).show();
                    }else if (districtSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(FarmDetails.this, getString(R.string.select_district), Toast.LENGTH_SHORT).show();
                    } else if (talukaSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(FarmDetails.this, getString(R.string.select_taluka), Toast.LENGTH_SHORT).show();
                    } else if (villageSpinner.getSelectedItemPosition() == 0) {
                        Toast.makeText(FarmDetails.this, getString(R.string.select_village), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });




        skip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(FarmDetails.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        getMainCat();
    }





    String currentUserDocId;
    int farmCount;
    private void getCurrentUserInfo() {

        SharedPreferences  sharedPreferences1 = getSharedPreferences("userData",MODE_PRIVATE);
        currentUserDocId = sharedPreferences1.getString("docID","");
        farmCount = sharedPreferences1.getInt("farmCount",0);

    }

    protected void registerNetworkBroadcast(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N){
            registerReceiver(broadcastReceiver,new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        }
    }

    protected void unregisterNetwork(){
        try {
            unregisterReceiver(broadcastReceiver);
        }catch (Exception e){

        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterNetwork();
    }

    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(FarmDetails.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            super.onBackPressed();
        }

    }

    private void getMainCat() {
        catList.clear();

        Query query = FirebaseFirestore.getInstance().collection("ShetiPik").orderBy("catSno", Query.Direction.ASCENDING);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {

                    MainCatHolder shetiMainCatHolder = snapshot.toObject(MainCatHolder.class);
                    //Log.d("TAGGGGGGG", "onSuccess: " + pikHolder.getPikName());
                    catList.add(shetiMainCatHolder);

                    catAdapter = new MainCatAdapter(FarmDetails.this, catList);
                    mainCatRecyclerView.setAdapter(catAdapter);
                    catAdapter.notifyDataSetChanged();
                    recyclerLayout.setVisibility(View.GONE);
                    mainCatRecyclerView.setVisibility(View.VISIBLE);
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: " + e);
            }
        });

    }

    private void setDataToAllFields() {

        Log.d(TAG, "setDataToAllFields: "+shetiHolder.getSelectedFarmAreaUnit());
        pikNameLayout.setVisibility(View.VISIBLE);
        edSheti.setText(""+shetiHolder.getFarmArea());
        edCropDate.setText(shetiHolder.getCropDateString());
        edFarmArea.setSelection(shetiKhetraAdepter.getPosition(shetiHolder.getSelectedFarmAreaUnit()));
        landTypesSpinner.setSelection(landTypeAdepter.getPosition(shetiHolder.getLandType()));
        selectCrop.setVisibility(View.GONE);
        pikName.setText(shetiHolder.getCrop());
        Glide.with(FarmDetails.this).load(shetiHolder.getPikImage()).into(pikImage);
        txtForSelectPik.setText(getString(R.string.your_selected_crop));
        submit.setText(getString(R.string.update));

    }





    public void getPik(String selectedCropCat) {
        list.clear();
        this.selectedCropCat = selectedCropCat;
        Query query = FirebaseFirestore.getInstance().collection("ShetiPik").whereEqualTo("mainCatName",selectedCropCat).limit(1);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {

                    ShetiMainCatHolder shetiMainCatHolder =  snapshot.toObject(ShetiMainCatHolder.class);
                    Query query = FirebaseFirestore.getInstance().collection("ShetiPik").document(snapshot.getId())
                            .collection("SubCat").orderBy("sno", Query.Direction.ASCENDING);

                    query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                            for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()) {
                                PikHolder pikHolder = snapshot.toObject(PikHolder.class);
                                Log.d("TAGGGGGGG", "onSuccess: "+pikHolder.getPikName());
                                list.add(pikHolder);
                            }
                            adapter = new PikAdapter(FarmDetails.this, list);
                            recyclerView.setAdapter(adapter);
                            adapter.notifyDataSetChanged();
                            mainCatRecyclerView.setVisibility(View.GONE);
                            recyclerLayout.setVisibility(View.VISIBLE);
                        }
                    });

                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("TAGGGGGGG", "onFailure: " + e);
            }
        });

    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void updateLabel(){

        String myFormat="dd/MM/yyyy";
        SimpleDateFormat dateFormat=new SimpleDateFormat(myFormat, Locale.US);
        edCropDate.setText(dateFormat.format(myCalendar.getTime()));
    }

    private void uploadDataByQuery() {

        HashMap<String, Object> hashMap = new HashMap<>();

        hashMap.put("landType", selectedLandType);
        hashMap.put("cropDateString", cropDate);
        hashMap.put("cropDate", new Timestamp(AppUtils.convertStringToTimestamp(cropDate)));
        hashMap.put("userId",FirebaseAuth.getInstance().getCurrentUser().getUid());
        hashMap.put("selectedFarmAreaUnit",selectedFarmArea);
        hashMap.put("state",selectedState);
        hashMap.put("district",selectedDistrict);
        hashMap.put("tahsil",selectedTaluka);
        hashMap.put("village",selectedVillage);
        hashMap.put("crop", pikHolder.getPikName());
        hashMap.put("farmArea", Integer.parseInt(edSheti.getText().toString()));

        hashMap.put("date",new Timestamp(new Date()));
        hashMap.put("pikImage",pikHolder.getImg());
        hashMap.put("cropMainCat",selectedCropCat);

        db.collection("Sheti").add(hashMap).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
            @Override
            public void onSuccess(DocumentReference documentReference) {
                SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                editor.putString("farmArea", selectedFarmArea);
                editor.putString("landType", selectedLandType);


                editor.apply();

                Toast.makeText(FarmDetails.this, "माहिती जमा..", Toast.LENGTH_SHORT).show();

                /*Intent intent = new Intent(FarmDetails.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();*/

                uploadFarmInfoInProfile();
            }
        });

    }

    private void uploadFarmInfoInProfile() {

        DocumentReference documentReference = FirebaseFirestore.getInstance()
                .collection("Userinfo").document(currentUserDocId);
        documentReference.update("ShetiCat", FieldValue.arrayUnion(selectedCropCat));
        documentReference.update("ShetiCrop", FieldValue.arrayUnion(pikHolder.getPikName()));

        documentReference.update("shetiCount",farmCount+1).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()){
                    SharedPreferences.Editor editor = getSharedPreferences("userData",MODE_PRIVATE).edit();
                    editor.putInt("farmCount",farmCount+1);
                    editor.apply();

                    gotoSatellite.show();

                }
            }
        });

    }

    private void uploadDataWithDocument() {
        HashMap<String, Object> hashMap = new HashMap<>();

        hashMap.put("landType", selectedLandType);
        hashMap.put("cropDateString", cropDate);
        hashMap.put("cropDate", new Timestamp(AppUtils.convertStringToTimestamp(cropDate)));
        hashMap.put("userId",FirebaseAuth.getInstance().getCurrentUser().getUid());


        hashMap.put("date",new Timestamp(new Date()));
        hashMap.put("selectedFarmAreaUnit",selectedFarmArea);
        hashMap.put("state",selectedState);
        hashMap.put("district",selectedDistrict);
        hashMap.put("tahsil",selectedTaluka);
        hashMap.put("village",selectedVillage);
        hashMap.put("crop", pikHolder.getPikName());
        hashMap.put("farmArea", Integer.parseInt(edSheti.getText().toString()));
        hashMap.put("pikImage",pikHolder.getImg());

        hashMap.put("cropMainCat",selectedCropCat);

        db.collection("Sheti").add(hashMap).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
            @Override
            public void onSuccess(DocumentReference documentReference) {
                Toast.makeText(FarmDetails.this, getString(R.string.information_submitted), Toast.LENGTH_SHORT).show();
                SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                editor.putString("farmArea", selectedFarmArea);
                editor.putString("landType", selectedLandType);
                //   editor.putString("crop", selectedCrop);

                editor.apply();

                gotoSatellite.show();

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull @NotNull Exception e) {
                Toast.makeText(FarmDetails  .this, getString(R.string.information_not_submitted_please_refill_the_info), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadData() {
        HashMap<String, Object> hashMap = new HashMap<>();


        hashMap.put("landType", selectedLandType);
        hashMap.put("cropDateString", cropDate);
        hashMap.put("cropDate", new Timestamp(AppUtils.convertStringToTimestamp(cropDate)));

        hashMap.put("selectedFarmAreaUnit",selectedFarmArea);
        hashMap.put("state",selectedState);
        hashMap.put("district",selectedDistrict);
        hashMap.put("tahsil",selectedTaluka);
        hashMap.put("village",selectedVillage);

        hashMap.put("farmArea", Integer.parseInt(edSheti.getText().toString()));

        db.collection("Sheti").document(shetiHolder.getDocID()).update(hashMap).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(FarmDetails.this, getString(R.string.information_submitted), Toast.LENGTH_SHORT).show();
                uploadFarmInfoInProfile();
                onBackPressed();
            }
        });
    }

}