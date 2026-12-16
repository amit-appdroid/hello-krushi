package com.appdroid.hellokrushi.DroneBooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.res.Configuration;
import android.os.Bundle;

import com.appdroid.hellokrushi.R;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Holders.VibhagHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolderForRegistration;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.LocationSelector;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddAddressForDrone extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    String state, district,tahsil,village;

    EditText etName, etMobileNumber, etPincode, etAddressLine1, etAddressLine2;
    Button btnSave;

    AddressHolder addressHolder;
    ImageView back;
    String localeName;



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
    String selectedDistrict,selectedTaluka,selectedVillage,selectedState;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferencesLang = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferencesLang.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_add_address_for_drone);


        sharedPreferences = getSharedPreferences("userData",MODE_PRIVATE);
        state = sharedPreferences.getString("state","");
        district = sharedPreferences.getString("district","");
        tahsil =  sharedPreferences.getString("tahsil","");
        village = sharedPreferences.getString("village","");



        etName = findViewById(R.id.etName);
        etMobileNumber = findViewById(R.id.etMobileNumber);
        etPincode = findViewById(R.id.etPincode);
        etAddressLine1 = findViewById(R.id.etAddressLine1);
        etAddressLine2 = findViewById(R.id.etAddressLine2);
        btnSave = findViewById(R.id.btnSaveAddress);
        back = findViewById(R.id.back);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });



        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(validateFields()) {
                    // All fields are valid, proceed with saving the address
                    saveAddressToFirestore();
                }
            }
        });


        if(getIntent().hasExtra("existingAddress")) {
            addressHolder = (AddressHolder) getIntent().getSerializableExtra("existingAddress");
            populateFieldsWithExistingAddress(addressHolder);
        }

        setUpAboutSpinners();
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


    private void populateFieldsWithExistingAddress(AddressHolder address) {
        // Populate your EditTexts and Spinners with the address details
        etName.setText(address.getName());
        etMobileNumber.setText(address.getMobile());
        etPincode.setText(address.getPincode());
        etAddressLine1.setText(address.getAddressLine1());

        if (address.getAddressLine2() != null){
            etAddressLine2.setText(address.getAddressLine2());
        }

    }




    private void saveAddressToFirestore() {

        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        String DocID = sharedPreferences.getString("docID","");


        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Create a new user with address details
        Map<String, Object> addressData = new HashMap<>();
        addressData.put("name", etName.getText().toString().trim());
        addressData.put("mobile", etMobileNumber.getText().toString().trim());
        addressData.put("pincode", etPincode.getText().toString().trim());
        addressData.put("addressLine1", etAddressLine1.getText().toString().trim());
        addressData.put("addressLine2", etAddressLine2.getText().toString().trim());
        addressData.put("state",selectedState);
        addressData.put("village", selectedVillage);
        addressData.put("taluka", selectedTaluka);
        addressData.put("district", selectedDistrict);


        DocumentReference addressRef;

        if (addressHolder != null && addressHolder.getDocId() != null) {
            // Update existing document
            addressRef = db.collection("Userinfo").document(DocID)
                    .collection("Address").document(addressHolder.getDocId());
            addressRef.update(addressData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(AddAddressForDrone.this, "Address updated successfully!", Toast.LENGTH_SHORT).show();
                        moveToBack(addressRef);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error updating address", e);
                        Toast.makeText(AddAddressForDrone.this, "Error updating address.", Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Add new document
            addressRef = db.collection("Userinfo").document(DocID)
                    .collection("Address").document();
            addressRef.set(addressData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(AddAddressForDrone.this, "Address saved successfully!", Toast.LENGTH_SHORT).show();
                        moveToBack(addressRef);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error adding address", e);
                        Toast.makeText(AddAddressForDrone.this, "Error saving address.", Toast.LENGTH_SHORT).show();
                    });
        }



    }

    private void moveToBack(DocumentReference documentReference) {

        selectedDistrict = districtSpinner.getSelectedItem().toString();
        selectedTaluka = talukaSpinner.getSelectedItem().toString();
        selectedVillage = villageSpinner.getSelectedItem().toString();
        selectedState = stateSpinner.getSelectedItem().toString();



        AddressHolder address  = new AddressHolder();
        address.setName(etName.getText().toString());
        address.setMobile(etMobileNumber.getText().toString());
        address.setAddressLine1(etAddressLine1.getText().toString());
        address.setAddressLine2(etAddressLine2.getText().toString());
        address.setState(selectedState);
        address.setDistrict(selectedDistrict);
        address.setTaluka(selectedTaluka);
        address.setVillage(selectedVillage);
        address.setVibhag("");
        address.setDocId(documentReference.getId());
        address.setPincode(etPincode.getText().toString());

        Intent returnIntent = new Intent();
        returnIntent.putExtra("address", address);
        setResult(RESULT_OK, returnIntent);
        finish();
    }

    private boolean validateFields() {

        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);

        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError(getString(R.string.name_is_required));
            etName.requestFocus();

            return false;
        }

        if (etMobileNumber.getText().toString().trim().isEmpty()) {
            etMobileNumber.setError(getString(R.string.mobile_number_is_required));
            etMobileNumber.requestFocus();
            return false;
        }

        if (etPincode.getText().toString().trim().isEmpty()) {
            etPincode.setError(getString(R.string.pincode_is_required));
            etPincode.requestFocus();
            return false;
        }

        if (etAddressLine1.getText().toString().trim().isEmpty()) {
            etAddressLine1.setError(getString(R.string.address_line_1_is_required));
            etAddressLine1.requestFocus();
            return false;
        }

        if(stateSpinner.getSelectedItemPosition() == 0) {

            ((View) stateSpinner.getParent()).startAnimation(shake);
            stateSpinner.requestFocus();

            Toast.makeText(this, R.string.please_select_state, Toast.LENGTH_SHORT).show();
            return false;
        }

        if(districtSpinner.getSelectedItemPosition() == 0) {

            ((View) districtSpinner.getParent()).startAnimation(shake);
            districtSpinner.requestFocus();

            Toast.makeText(this, R.string.please_select_district, Toast.LENGTH_SHORT).show();
            return false;
        }

        if( talukaSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.please_select_taluka, Toast.LENGTH_SHORT).show();
            ((View) talukaSpinner.getParent()).startAnimation(shake);
            talukaSpinner.requestFocus();
            return false;
        }

        if(villageSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.please_select_village, Toast.LENGTH_SHORT).show();

            ((View) villageSpinner.getParent()).startAnimation(shake);
            villageSpinner.requestFocus();

            return false;
        }


        return true;
    }

}