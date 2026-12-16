package com.appdroid.hellokrushi.Activities;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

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
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.LocationSelector;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;
import com.appdroid.hellokrushi.retrofit.OurRetrofit;
import com.bumptech.glide.Glide;
import com.google.android.gms.maps.model.ButtCap;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.yalantis.ucrop.UCrop;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EditProfile extends AppCompatActivity {

    private static final String TAG = "EditProfileTAG";
    private UserInfo userData;
    private CircleImageView proPic;
    private ImageView back, editPic;
    private TextView save;
    private TextInputEditText edName, edAge, contact,edAddress;
    private Uri filePathUri;
    private Dialog progressDialog;
    TextView per;

    private String docId;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    ActivityResultLauncher<String> launcher;
    String[] spitedStrings;
    List<String> stringList;

    SharedPreferences sharedPreferences;

    String state,district,tahsil,village;




    Button uploadData;
    String selectedUserType;
    Spinner userTypeSpinner;

    ArrayAdapter<CharSequence> userTypeAdepter;
    List<String> usersTypeList;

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
    String selectedDistrict,selectedTaluka,selectedVillage,selectedState;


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
        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_edit_profile);






        uploadData = findViewById(R.id.uploadData);



        usersTypeList = new ArrayList<>();
        usersTypeList.add("कृपया तुमचा प्रोफाइल टाइप निवडा");
        usersTypeList.add("शेतकरी");
        usersTypeList.add("शेतमाल व्यापारी");
        usersTypeList.add("शेती निगडीत व्यवसाय");
        usersTypeList.add("थेट ग्राहक (नोकरदार वगैरे)");

        sharedPreferences = getSharedPreferences("userData",MODE_PRIVATE);
        district = sharedPreferences.getString("district","");
        state = sharedPreferences.getString("state","");
        tahsil =  sharedPreferences.getString("tahsil","");
        village = sharedPreferences.getString("village","");

        setUpAboutSpinners();

        proPic = findViewById(R.id.proPic);
        edName = findViewById(R.id.edName);
        edAge = findViewById(R.id.edAge);
        contact = findViewById(R.id.edContact);
        back = findViewById(R.id.back);
        editPic = findViewById(R.id.editPhoto);
        save = findViewById(R.id.save);
        userTypeSpinner = findViewById(R.id.userTypeSpinner);

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        per = progressDialog.findViewById(R.id.per);

        stringList = new ArrayList<>();
        Intent i =getIntent();
        userData = (UserInfo) i.getSerializableExtra("userInfo");
        docId = i.getStringExtra("docId");
        edName.setText(userData.getUserName());
        contact.setText(userData.getUserContact());
        edAge.setText(userData.getAge());

        edAddress = findViewById(R.id.edAddress);


        if (userData.getUserType() != null){
        }
        if (userData.getAddress() != null){
            edAddress.setText(userData.getAddress());
        }

        userTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                selectedUserType = marathiUserTypes[position];

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        if (!userData.getUserProfilePic().equals("")) {
            Glide.with(proPic.getContext()).load(userData.getUserProfilePic()).into(proPic);
        }

        launcher = registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
            @Override
            public void onActivityResult(Uri result) {
                startCrop(result);
            }
        });




        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (filePathUri != null){
                    uploadNewPic(filePathUri);
                }else {
                    if (edName.getText().toString().isEmpty()){
                        Toast.makeText(EditProfile.this, getString(R.string.enter_your_name), Toast.LENGTH_SHORT).show();
                    }else if (edAge.getText().toString().isEmpty()){
                        Toast.makeText(EditProfile.this, getString(R.string.enter_your_age), Toast.LENGTH_SHORT).show();
                    }else if (contact.getText().toString().isEmpty()){
                        Toast.makeText(EditProfile.this, getString(R.string.enter_your_age), Toast.LENGTH_SHORT).show();
                    }else if (contact.getText().toString().length() != 10){
                        Toast.makeText(EditProfile.this, getString(R.string.contact_number_must_be_10_digits), Toast.LENGTH_SHORT).show();
                    }else if (userTypeSpinner.getSelectedItemPosition() == 0){
                        Toast.makeText(EditProfile.this, getString(R.string.please_choose_your_profile_type), Toast.LENGTH_SHORT).show();
                    } else if (stateSpinner.getSelectedItemPosition() == 0 ){
                        Toast.makeText(EditProfile.this, getString(R.string.please_select_state), Toast.LENGTH_SHORT).show();
                    } else if (districtSpinner.getSelectedItemPosition() == 0 ){
                        Toast.makeText(EditProfile.this, getString(R.string.please_select_district), Toast.LENGTH_SHORT).show();
                    }else if (talukaSpinner.getSelectedItemPosition() == 0 ){
                        Toast.makeText(EditProfile.this, getString(R.string.please_select_taluka), Toast.LENGTH_SHORT).show();
                    }else if (villageSpinner.getSelectedItemPosition() == 0 ){
                        Toast.makeText(EditProfile.this, getString(R.string.please_select_village), Toast.LENGTH_SHORT).show();
                    }else if (edAddress.getText().toString().isEmpty()){
                        Toast.makeText(EditProfile.this, getString(R.string.please_enter_your_address), Toast.LENGTH_SHORT).show();
                        edAddress.setError(getResources().getString(R.string.please_enter_your_address));
                        edAddress.requestFocus();
                    }

                    else {

                        spiteKeyword();

                    }

                }

            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        editPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launcher.launch("image/*");
            }
        });



        uploadData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        setUserTypeSpinner();
    }


    private void setUserTypeSpinner() {

        Log.d(TAG, "setUserTypeSpinner: "+userData.getUserType());

        userTypeAdepter = ArrayAdapter.createFromResource(this, R.array.user_types, R.layout.spinner_layout);
        userTypeAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        userTypeSpinner.setAdapter(userTypeAdepter);

        userTypeSpinner.post(new Runnable() {
            @Override
            public void run() {

                String userType = userData.getUserType(); // e.g., "शेती निगडीत व्यवसाय"

                int index = 0;
                for (int i = 0; i < marathiUserTypes.length; i++) {
                    if (marathiUserTypes[i].equalsIgnoreCase(userType)) {
                        index = i;
                        break;
                    }
                }
                userTypeSpinner.setSelection(index);


            }
        });

    }

    private void setUpAboutSpinners() {
        stateSpinner = findViewById(R.id.stateSpinner);
        districtSpinner = findViewById(R.id.districtSpinnerENG);
        talukaSpinner = findViewById(R.id.talukaSpinner);
        villageSpinner = findViewById(R.id.villageSpinner);

        Log.d(TAG, "setUpAboutSpinners: "+state+" "+district+" "+tahsil+" "+village);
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



    }



    private void updateUserData() {
        final String uName = edName.getText().toString();
        final String uAge = edAge.getText().toString();
        final String uContact = contact.getText().toString();



        selectedDistrict = districtSpinner.getSelectedItem().toString();
        selectedTaluka = talukaSpinner.getSelectedItem().toString();
        selectedVillage = villageSpinner.getSelectedItem().toString();
        selectedState = stateSpinner.getSelectedItem().toString();



        HashMap<String, Object> post = new HashMap<>();
        post.put("userName", uName);
        post.put("age", uAge);
        post.put("userContact", uContact);

        post.put("userType",selectedUserType);


        post.put("state",selectedState);
        post.put("district",selectedDistrict);
        post.put("tahsil",selectedTaluka);
        post.put("village",selectedVillage);

        post.put("keywords",stringList);
        post.put("address",edAddress.getText().toString());

        db.collection("Userinfo").document(userData.getDocID()).update(post).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {

                Toast.makeText(getApplicationContext(), R.string.profile_is_updated, Toast.LENGTH_SHORT).show();
                String profileUpdatePic = "null";
                updateUserInfoInFirebase(profileUpdatePic);

                Intent returnIntent = new Intent();
                returnIntent.putExtra("result","update");
                setResult(Activity.RESULT_OK,returnIntent);
                finish();

                SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                editor.putString("state",selectedState);
                editor.putString("district",selectedDistrict);
                editor.putString("tahsil",selectedTaluka);
                editor.putString("village",selectedVillage);
                editor.apply();

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(getApplicationContext(), "Update Failed. ", Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void spiteKeyword() {
        String lowerString = edName.getText().toString().toLowerCase().trim();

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

        //      userInfo.setKeywords(stringList);

        updateUserData();

        Log.d("AAASASSA", "spliteKeyword: "+stringList);
    }

    private void uploadNewPic(Uri filePathUri) {

        progressDialog.show();

        StorageReference storageReference = FirebaseStorage.getInstance().getReference();
        final StorageReference path = storageReference.child("ProfileImages").child(filePathUri.getLastPathSegment());
        path.putFile(filePathUri).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot) {
                double progress = (100 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                int a = (int) progress;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        per.setVisibility(View.VISIBLE);
                        per.setText(a+"%");
                    }
                });

            }
        }).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                path.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        final String imgUri = uri.toString();
                        HashMap<String, Object> post = new HashMap<>();
                        post.put("userProfilePic",imgUri);

                        db.collection("Userinfo").document(userData.getDocID()).update(post).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {

                                updateUserInfoInFirebase(imgUri);

                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(getApplicationContext(), "Update Failed. ", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
                progressDialog.dismiss();
            }
        });
    }

    private void updateUserInfoInFirebase(String profileUpdatePic) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        UserProfileChangeRequest profileUpdates;
        if (profileUpdatePic.equals("null")){
            profileUpdates = new UserProfileChangeRequest.Builder()
                    .setDisplayName(edName.getText().toString())
                    .build();
        }else {
            profileUpdates = new UserProfileChangeRequest.Builder()
                    .setDisplayName(edName.getText().toString())
                    .setPhotoUri(Uri.parse(profileUpdatePic))
                    .build();

        }


        user.updateProfile(profileUpdates)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(getApplicationContext(), R.string.profile_is_updated, Toast.LENGTH_SHORT).show();

                            Intent returnIntent = new Intent();
                            returnIntent.putExtra("result","update");
                            setResult(Activity.RESULT_OK,returnIntent);
                            finish();
                        }
                    }
                });
    }

    private void startCrop(Uri imageUri) {
        String desctinationFileNAme = imageUri.getLastPathSegment()+".jpg";
        UCrop uCrop = UCrop.of(imageUri, Uri.fromFile(new File(getCacheDir(), desctinationFileNAme)));
        uCrop.withAspectRatio(1,1);
        uCrop.withMaxResultSize(450,450);

        filePathUri = UCrop.getOutput(uCrop.getIntent(this));
        if (filePathUri != null){
            Glide.with(proPic.getContext()).load(filePathUri).into(proPic);
        }

        uCrop.start(EditProfile.this);
    }

}