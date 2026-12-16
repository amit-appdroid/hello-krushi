package com.appdroid.hellokrushi.Activities;

import static android.view.View.VISIBLE;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.location.Address;
import android.location.Geocoder;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictDataSet;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolderForRegistration;
import com.appdroid.hellokrushi.Holder.PincodeDataHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;
import com.appdroid.hellokrushi.retrofit.OurRetrofit;
import com.google.android.gms.auth.api.credentials.Credential;
import com.google.android.gms.auth.api.credentials.Credentials;
import com.google.android.gms.auth.api.credentials.CredentialsApi;
import com.google.android.gms.auth.api.credentials.HintRequest;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.hbb20.CountryCodePicker;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    Button registerUser;
    TextView login;
    EditText userVillage;
    TextInputEditText userName, userAge, userContact;

    private FirebaseAuth.AuthStateListener listener;

    ActivityResultLauncher<String> launcher;
    private Uri filePathUri;
    // EditText contryCode;
    TextView location;

    CountryCodePicker countryCodePicker;

    private int mRequestCode = 100;
    double lat, lng;

    List<PincodeDataHolder> listOfAddresses;
    int selectedPointer;
    String[] spitedStrings;
    List<String> stringList;






    String selectedGender = "emp";
    RadioGroup radioGroup;


    BroadcastReceiver broadcastReceiver;

    Dialog loadingDialog;
    Spinner userTypeSpinner;

    LinearLayout districtLayoutENG,talukaLayout,villageLayout;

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
    SharedPreferences sharedPreferences;


    Dialog dialogForRegistration;

    Spinner stateSpinner;
    List<String> stateNameList;
    ArrayAdapter<String> stateAdapter;
    String selectedState = "Select State";


    List<String> newDistrictNameList;
    ArrayAdapter<String> newDistrictAdapter;
    String selectedDistrict = "कृपया जिल्हा निवडा";
    Spinner districtSpinnerENG;

    Spinner talukaSpinner;
    List<String> talukaNamesForList;
    ArrayAdapter<String> talukaAdapter;
    String selectedTaluka = "कृपया तालुका निवडा";



    Spinner villageSpinner;
    List<String> villageNamesForList;
    ArrayAdapter<String> villageAdapter;
    String selectedVillage = "कृपया गाव निवडा";


    String selectedUserType = "";

    String[] marathiUserTypes = {
            "तुम्ही कोण आहात ते निवडा.!", // Skip for "Select User Type"
            "शेतकरी",
            "शेतमाल व्यापारी",
            "शेती निगडीत व्यवसाय",
            "थेट ग्राहक (नोकरदार वगैरे)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dialogForRegistration = new Dialog(RegisterActivity.this);
        dialogForRegistration.setContentView(R.layout.progress_dialog);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_register);



        districtLayoutENG = findViewById(R.id.districtLayoutENG);
        talukaLayout = findViewById(R.id.talukaLayout);
        villageLayout = findViewById(R.id.villageLayout);

        broadcastReceiver = new ConnectionReceiver();

        loadingDialog = new Dialog(RegisterActivity.this);
        loadingDialog.setContentView(R.layout.progress_dialog);
        userTypeSpinner = findViewById(R.id.userTypeSpinner);



        ArrayAdapter<CharSequence> userTypeAdapter = ArrayAdapter.createFromResource(
                this, R.array.user_types, R.layout.spinner_layout
        );
        userTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        userTypeSpinner.setAdapter(userTypeAdapter);



        registerNetworkBroadcast();

        Intent intent = getIntent();
        String inputeContactNumber = intent.getStringExtra("contactNumber");

        stringList = new ArrayList<>();






        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCanceledOnTouchOutside(false);

        registerUser = findViewById(R.id.registerUser);
        //proPic = findViewById(R.id.profilePic);
        login = findViewById(R.id.login);
        //selectPic = findViewById(R.id.addPic);
        userName = findViewById(R.id.userName);
        userContact = findViewById(R.id.userContact);

        userAge = findViewById(R.id.userAge);


        //     contryCode = findViewById(R.id.contryCode);

        listOfAddresses = new ArrayList<>();

        countryCodePicker = findViewById(R.id.ccp);

        countryCodePicker.registerCarrierNumberEditText(userContact);

        radioGroup  = findViewById(R.id.radioGroup);





        getStatesListFromFirebase();

        districtSpinnerENG = findViewById(R.id.districtSpinnerENG);
        newDistrictNameList = new ArrayList<>();
        newDistrictNameList.add(getString(R.string.choose_district));







        talukaSpinner = findViewById(R.id.talukaSpinner);
        talukaNamesForList = new ArrayList<>();
        talukaNamesForList.add(getString(R.string.choose_taluka));

        talukaAdapter = new ArrayAdapter<>(this, R.layout.spinner_layout, talukaNamesForList);
        talukaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        talukaSpinner.setAdapter(talukaAdapter);



        villageSpinner = findViewById(R.id.villageSpinner);
        villageNamesForList = new ArrayList<>();
        villageNamesForList.add(getString(R.string.choose_village));

        villageAdapter = new ArrayAdapter<>(this, R.layout.spinner_layout, villageNamesForList);
        villageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        villageSpinner.setAdapter(villageAdapter);




        if (inputeContactNumber != null){
            userContact.setText(inputeContactNumber);
        }

        userTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                selectedUserType = marathiUserTypes[position];

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        stateSpinner = findViewById(R.id.stateSpinner);
        stateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    selectedState = stateNameList.get(position).toLowerCase().replace(" ", "_");
                    // getDistrictsFromFirebase(selectedState);

                    districtLayoutENG.setVisibility(VISIBLE);
                    getDistrictsFromLocationsFirebase(selectedState); // selectedState should already be set
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });



        districtSpinnerENG.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    selectedDistrict = newDistrictNameList.get(position);
                    talukaLayout.setVisibility(VISIBLE);
                    getTalukasFromFirebase(selectedState, selectedDistrict);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        talukaSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    villageLayout.setVisibility(VISIBLE);
                    selectedTaluka = talukaNamesForList.get(position);
                    getVillagesFromFirebase(selectedState, selectedDistrict, selectedTaluka); // Already written earlier
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });



        villageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != 0) {
                    selectedVillage = villageNamesForList.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });






        login.setText(Html.fromHtml(getString(R.string.login_click_here_txt)));

        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), LoginActivity.class);
                i.putExtra("key", "onlyLogin");
                startActivity(i);
            }
        });

        listener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null){
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    finish();
                }else{
                    //Toast.makeText(RegisterUser.this, "Not logged in", Toast.LENGTH_SHORT).show();
                }
            }
        };


        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.male:

                        selectedGender = "male";
                        break;
                    case R.id.female:
                        selectedGender = "female";

                        break;

                }
            }
        });



        registerUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = userName.getText().toString();

                String contact = userContact.getText().toString().replace(" ","");

                String age = userAge.getText().toString();

                String profileImg = "";
                int length = contact.length();


                if (!name.isEmpty() && !contact.isEmpty() && !selectedState.equals("Select State") && !selectedDistrict.equals("कृपया जिल्हा निवडा") && !selectedTaluka.equals("कृपया तालुका निवडा")
                        && !selectedVillage.equals("कृपया गाव निवडा") && !age.isEmpty() && !selectedGender.equals("emp") && !selectedUserType.equals("तुम्ही कोण आहात ते निवडा.!")) {

                    if (length == 10) {
                        UserInfo userInfo = new UserInfo();

                        userInfo.setUserName(name);
                        userInfo.setUserContact(contact);



                        userInfo.setState(selectedState);
                        userInfo.setUserProfilePic(profileImg);
                        userInfo.setDistrict(selectedDistrict);
                        userInfo.setTahsil(selectedTaluka);
                        userInfo.setVillage(selectedVillage);
                        userInfo.setAge(age);
                        userInfo.setUserGender(selectedGender);
                        spiteKeyword(userInfo);
                        userInfo.setUserType(selectedUserType);


                    }else{

                        Toast.makeText(RegisterActivity.this, R.string.please_enter_valid_mobile_number, Toast.LENGTH_SHORT).show();
                        userContact.requestFocus();

                        return;
                    }
                }else{

                    if (name.isEmpty()){
                        Toast.makeText(RegisterActivity.this, R.string.enter_your_name, Toast.LENGTH_SHORT).show();
                    }
                    else if (selectedUserType.equals("तुम्ही कोण आहात ते निवडा.!")){
                        Toast.makeText(RegisterActivity.this, R.string.please_choose_your_profile_type, Toast.LENGTH_SHORT).show();
                    }
                    else if (userAge.getText().toString().isEmpty()){
                        Toast.makeText(RegisterActivity.this, R.string.enter_your_age, Toast.LENGTH_SHORT).show();
                    }else if (selectedGender.equals("emp")){
                        Toast.makeText(RegisterActivity.this, R.string.please_select_gender, Toast.LENGTH_SHORT).show();
                    } else if (contact.isEmpty()){
                        Toast.makeText(RegisterActivity.this, R.string.please_enter_valid_mobile_number, Toast.LENGTH_SHORT).show();
                    }else if (selectedState.equals(getResources().getString(R.string.please_select_state))){
                        Toast.makeText(RegisterActivity.this, R.string.please_select_state, Toast.LENGTH_SHORT).show();
                    } else if (selectedDistrict.equals("कृपया जिल्हा निवडा")){
                        Toast.makeText(RegisterActivity.this, R.string.please_select_district, Toast.LENGTH_SHORT).show();
                    }else if (selectedTaluka.equals("कृपया तालुका निवडा")){
                        Toast.makeText(RegisterActivity.this, R.string.please_select_taluka, Toast.LENGTH_SHORT).show();
                    }else if (selectedVillage.equals("कृपया गाव निवडा")){
                        Toast.makeText(RegisterActivity.this, R.string.please_select_village, Toast.LENGTH_SHORT).show();
                    }

                }
            }
        });


        userContact.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    try {
                        phoneSelection();
                    }catch (Exception e){
                        Toast.makeText(RegisterActivity.this, "No phone numbers found", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });

        /* runOnUiThread(new Runnable() {
            @Override
            public void run() {
                getDistrictList();
            }
        });*/


    }

    private void getVillagesFromFirebase(String stateKey, String districtKey, String talukaKey) {



        Log.d(TAG, "getVillagesFromFirebase: "+stateKey + " "+districtKey+" "+talukaKey);
        loadingDialog.show();
        villageNamesForList.clear();
        villageNamesForList.add(getString(R.string.choose_village));

        FirebaseFirestore.getInstance()
                .collection("Locations")
                .document(stateKey.toLowerCase().replace(" ", "_"))
                .collection("Districts")
                .document(districtKey.toLowerCase().replace(" ", "_"))
                .collection("SubDistricts")
                .document(talukaKey.toLowerCase().replace(" ", "_"))
                .collection("Villages")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String villageName = doc.getString("name");
                        if (villageName != null && !villageName.isEmpty()) {
                            villageNamesForList.add(toTitleCase(villageName));
                        }
                    }

                    villageAdapter = new ArrayAdapter<>(RegisterActivity.this, R.layout.spinner_layout, villageNamesForList);
                    villageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    villageSpinner.setAdapter(villageAdapter);
                    loadingDialog.dismiss();
                })
                .addOnFailureListener(e -> {
                    loadingDialog.dismiss();
                    Log.d(TAG, "getVillagesFromFirebase: "+e.getLocalizedMessage());
                    Toast.makeText(RegisterActivity.this, "Failed to load villages", Toast.LENGTH_SHORT).show();
                });
    }




    private void getTalukasFromFirebase(String stateKey, String districtKey) {
        loadingDialog.show();
        talukaNamesForList.clear();
        talukaNamesForList.add(getString(R.string.choose_taluka));

        FirebaseFirestore.getInstance()
                .collection("Locations")
                .document(stateKey.toLowerCase().replace(" ", "_"))
                .collection("Districts")
                .document(districtKey.toLowerCase().replace(" ", "_"))
                .collection("SubDistricts")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        talukaNamesForList.add(toTitleCase(doc.getId()));
                    }

                    talukaAdapter = new ArrayAdapter<>(RegisterActivity.this, R.layout.spinner_layout, talukaNamesForList);
                    talukaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    talukaSpinner.setAdapter(talukaAdapter);
                    loadingDialog.dismiss();
                })
                .addOnFailureListener(e -> {
                    loadingDialog.dismiss();
                    Toast.makeText(RegisterActivity.this, "Failed to load talukas", Toast.LENGTH_SHORT).show();
                });
    }




    private void getDistrictsFromLocationsFirebase(String stateKey) {



        loadingDialog.show();
        newDistrictNameList.clear();
        newDistrictNameList.add(getString(R.string.choose_district));

        FirebaseFirestore.getInstance()
                .collection("Locations")
                .document(stateKey)
                .collection("Districts")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String districtName = toTitleCase(doc.getId());
                        newDistrictNameList.add(districtName);
                        Log.d(TAG, "getDistrictsFromLocationsFirebase: "+districtName);
                    }

                    runOnUiThread(() -> {
                        newDistrictAdapter = new ArrayAdapter<>(RegisterActivity.this, R.layout.spinner_layout, newDistrictNameList);
                        newDistrictAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        districtSpinnerENG.setAdapter(newDistrictAdapter);
                        loadingDialog.dismiss();
                    });
                })
                .addOnFailureListener(e -> {
                    loadingDialog.dismiss();
                    Log.d(TAG, "getDistrictsFromLocationsFirebase: "+e.getLocalizedMessage());
                    Toast.makeText(RegisterActivity.this, "Failed to load districts", Toast.LENGTH_SHORT).show();
                });
    }



    private void getStatesListFromFirebase() {
        stateNameList = new ArrayList<>();
        stateNameList.add(getResources().getString(R.string.please_select_state));

        FirebaseFirestore.getInstance().collection("Locations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {

                        String rawState = doc.getId().replace("_", " ");
                        String formattedState = toTitleCase(rawState);
                        stateNameList.add(formattedState);

                    }

                    runOnUiThread(() -> {
                        stateAdapter = new ArrayAdapter<>(RegisterActivity.this, R.layout.spinner_layout, stateNameList);
                        stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        stateSpinner.setAdapter(stateAdapter);
                    });
                });
    }



    private String toTitleCase(String input) {
        StringBuilder titleCase = new StringBuilder();
        boolean nextTitleCase = true;

        for (char c : input.toCharArray()) {
            if (Character.isSpaceChar(c)) {
                nextTitleCase = true;
                titleCase.append(c);
            } else if (nextTitleCase) {
                titleCase.append(Character.toTitleCase(c));
                nextTitleCase = false;
            } else {
                titleCase.append(Character.toLowerCase(c));
            }
        }

        return titleCase.toString();
    }


    private static final int CREDENTIAL_PICKER_REQUEST = 1;

    private void phoneSelection() {
        HintRequest hintRequest = new HintRequest.Builder()
                .setPhoneNumberIdentifierSupported(true)
                .build();

        PendingIntent intent = Credentials.getClient(RegisterActivity.this).getHintPickerIntent(hintRequest);

        try {
            startIntentSenderForResult(intent.getIntentSender(), CREDENTIAL_PICKER_REQUEST, null, 0, 0, 0,new Bundle());
        }catch (IntentSender.SendIntentException e) {

        }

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



    private void spiteKeyword(UserInfo userInfo) {
        String lowerString = userName.getText().toString().toLowerCase().trim()+" "+userInfo.getUserContact();
        stringList.clear();
        spitedStrings = lowerString.split(" ");
        for (String s : spitedStrings){


            //    stringList.add(s);

            String appendString ="";
            char[] chars = lowerString.toCharArray();
            for (char ch : chars){
                appendString.trim();
                appendString += ch;
                if (ch == ' '){

                }else {
                    appendString = appendString.replaceAll("\\s", " ");
                    Log.d("TAG", "spliteKeyword: "+appendString.trim());
                    stringList.add(appendString.trim());
                }
            }
            lowerString = lowerString.replace(s,"");
        }

        for (int i = 0; i < stringList.size(); i++){
            stringList.get(i).trim();
        }

        userInfo.setKeywords(stringList);
        checkContactAllreadyExist(userInfo);
        Log.d("AAASASSA", "spliteKeyword: "+stringList);
    }


    public static void getAddress(Context context, double LATITUDE, double LONGITUDE) {

//Set Address
        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null && addresses.size() > 0) {



                String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                String city = addresses.get(0).getLocality();
                String state = addresses.get(0).getAdminArea();
                String country = addresses.get(0).getCountryName();
                String postalCode = addresses.get(0).getPostalCode();
                String knownName = addresses.get(0).getFeatureName(); // Only if available else return NULL

                Log.d(TAG, "getAddress:  address" + address);
                Log.d(TAG, "getAddress:  city" + city);
                Log.d(TAG, "getAddress:  state" + state);
                Log.d(TAG, "getAddress:  postalCode" + postalCode);
                Log.d(TAG, "getAddress:  knownName" + knownName);

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == mRequestCode && resultCode == RESULT_OK) {
            double latitude = data.getDoubleExtra("latitude", 0.00);
            double longitude = data.getDoubleExtra("longitude", 0.00);

            lat = latitude;
            lng = longitude;

            location.setText("" + latitude + "," + longitude);
            Log.d(TAG, "onActivityResult:latitude : " + latitude + " longitude: " + longitude);
            getAddress(RegisterActivity.this,lat,lng);
        }


        if (requestCode == CREDENTIAL_PICKER_REQUEST && resultCode == RESULT_OK) {
            Credential credentials = data.getParcelableExtra(Credential.EXTRA_KEY);
            String contact = credentials.getId().substring(3);
            userContact.setText(contact);

        }
        else if (requestCode == CREDENTIAL_PICKER_REQUEST && resultCode == CredentialsApi.ACTIVITY_RESULT_NO_HINTS_AVAILABLE)
        {
            // *** No phone numbers available ***
            Toast.makeText(RegisterActivity.this, "No phone numbers found", Toast.LENGTH_LONG).show();
        }

    }

    private void checkContactAllreadyExist(UserInfo userInfo) {

        Query query = FirebaseFirestore.getInstance().collection("Userinfo")
                .whereEqualTo("userContact",userInfo.getUserContact());
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                Log.d(TAG, "onSuccess: "+queryDocumentSnapshots.size());
         /*           if (queryDocumentSnapshots.size()>0) {

                        Log.d(TAG, "onSuccess: "+userContact.getText().toString());
                        Intent i = new Intent(getApplicationContext(), LoginActivity.class);
                        i.putExtra("key", "onlyLogin");
                        i.putExtra("contact",userContact.getText().toString());
                        i.putExtra("c_code",countryCodePicker.getSelectedCountryCodeWithPlus());
                        startActivity(i);

                    }else {
                        Intent i = new Intent(getApplicationContext(), LoginActivity.class);
                        i.putExtra("userData", userInfo);
                        i.putExtra("key", "register");
                        i.putExtra("c_code",countryCodePicker.getSelectedCountryCodeWithPlus());
                        startActivity(i);
                    }*/

                if (queryDocumentSnapshots.size()>0) {

                    Log.d(TAG, "onSuccess: "+userContact.getText().toString());
                    Intent i = new Intent(getApplicationContext(), LoginActivity.class);
                    i.putExtra("key", "onlyLogin");
                    i.putExtra("contact",userContact.getText().toString());
                    i.putExtra("c_code",countryCodePicker.getSelectedCountryCodeWithPlus());
                    startActivity(i);

                }else {
                    saveDataToFirebaseNowWithGoogle(userInfo);
                }

            }
        });
    }

    private void saveDataToFirebaseNowWithGoogle(UserInfo userData) {
        dialogForRegistration.show();
        /// progressDialog.show();
        final HashMap<String, Object> userInfo = new HashMap<>();
        userInfo.put("userID", FirebaseAuth.getInstance().getCurrentUser().getUid());
        userInfo.put("userName", userData.getUserName());
        userInfo.put("userContact", userData.getUserContact());
        userInfo.put("age",userData.getAge());
        userInfo.put("userProfilePic",userData.getUserProfilePic());
        userInfo.put("date", new Timestamp(new Date()));
        userInfo.put("keywords",userData.getKeywords());
        userInfo.put("district",userData.getDistrict());
        userInfo.put("tahsil",userData.getTahsil());
        userInfo.put("village",userData.getVillage());
        userInfo.put("shetiCount",0);
        userInfo.put("userGender",userData.getUserGender());
        userInfo.put("userType",userData.getUserType());

        userInfo.put("signInMethod","google");

        userInfo.put("newAppVersionUser","true");
        userInfo.put("state",userData.getState());



        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Userinfo").add(userInfo).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull @NotNull Task<DocumentReference> task) {

                Toast.makeText(RegisterActivity.this, "User Registered..", Toast.LENGTH_SHORT).show();
                SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                editor.putString("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
                editor.putString("userName", userData.getUserName());
                editor.putString("userContact", userData.getUserContact());
                editor.putString("userProfilePic", "");
                editor.putString("state",userData.getState());
                editor.putString("district",userData.getDistrict());
                editor.putString("tahsil",userData.getTahsil());
                editor.putString("village",userData.getVillage());
                editor.apply();

                String docId = task.getResult().getId();
                saveToFirebaseProfile(docId,userData);

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull @NotNull Exception e) {
                Toast.makeText(RegisterActivity.this, "User Registration Failed..", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(getApplicationContext(), RegisterActivity.class));
                //progressDialog.dismiss();
                dialogForRegistration.dismiss();
                finish();
            }
        });
    }



    private void saveToFirebaseProfile(String docId, UserInfo userData) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        UserProfileChangeRequest profileUpdates;

        profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(userData.getUserName())
                .setPhotoUri(Uri.parse(userData.getUserProfilePic()))
                .build();

        user.updateProfile(profileUpdates)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            //progressDialog.dismiss();

                            dialogForRegistration.show();
                            Intent intent = new Intent(RegisterActivity.this, FarmDetails.class);
                            intent.putExtra("docId",docId);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            //progressDialog.dismiss();
                            dialogForRegistration.dismiss();
                            finish();
                        }
                    }
                });

    }


    /*private void startCrop(Uri imageUri) {
        String desctinationFileNAme = imageUri.getLastPathSegment()+".jpg";
        UCrop uCrop = UCrop.of(imageUri, Uri.fromFile(new File(getCacheDir(), desctinationFileNAme)));
        uCrop.withAspectRatio(1,1);
        uCrop.withMaxResultSize(450,450);

        filePathUri = UCrop.getOutput(uCrop.getIntent(this));
        if (filePathUri != null){
            Glide.with(proPic.getContext()).load(filePathUri).into(proPic);
        }

        uCrop.start(RegisterActivity.this);
    }*/

}