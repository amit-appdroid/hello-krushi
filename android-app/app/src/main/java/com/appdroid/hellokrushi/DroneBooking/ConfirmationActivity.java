package com.appdroid.hellokrushi.DroneBooking;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.res.Configuration;
import android.os.Bundle;

import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class ConfirmationActivity extends AppCompatActivity {

    private TextView farmDetails;
    private TextView tvTotalAmount;
    private ImageView imgDrone;
    private TextView btnChangeAddress;
    private Button btnNext;
    String area;

    private AddressHolder addressHolder;
    private static final int REQUEST_CODE_ADD_ADDRESS = 1;
    DroneInfoHolder droneInfoHolder;
    TextView etName,price,areaTXT;

    TextView mrp,discount;

    String currentUserName;
    Dialog droneBookingDialog;
    Button okay;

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

    String name,crop;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPreferencesLang = getSharedPreferences("Lang",MODE_PRIVATE);
        localeName = sharedPreferencesLang.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_confirmation);
        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);

        back = findViewById(R.id.back);
        currentUserName =  sharedPreferences.getString("userName","");



        area = getIntent().getStringExtra("area");
        droneInfoHolder = (DroneInfoHolder) getIntent().getSerializableExtra("all");
        name  = getIntent().getStringExtra("name");
        crop = getIntent().getStringExtra("crop");




        farmDetails = findViewById(R.id.tvFarmDetails);

        imgDrone = findViewById(R.id.imgDrone);
        btnChangeAddress = findViewById(R.id.btnChangeAddress);
        btnNext = findViewById(R.id.btnNext);


        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        mrp = findViewById(R.id.mrp);
        discount = findViewById(R.id.discount);

        droneBookingDialog = new Dialog(ConfirmationActivity.this);
        droneBookingDialog.setContentView(R.layout.drone_payment_dialog);
        droneBookingDialog.setCancelable(false);
        okay = droneBookingDialog.findViewById(R.id.okay);


        etName = findViewById(R.id.etName);
        price = findViewById(R.id.price);
        areaTXT = findViewById(R.id.areaTXT);

        if (localeName.equals("mr")){
            etName.setText(droneInfoHolder.getDroneTitleMarathi());
        }else {
            etName.setText(droneInfoHolder.getTitle());
        }

        price.setText("₹"+droneInfoHolder.getSellingPrice()*Integer.parseInt(area));
        discount.setText("-- ₹"+(droneInfoHolder.getPrice()*Integer.parseInt(area)-droneInfoHolder.getSellingPrice()*Integer.parseInt(area)));
        areaTXT.setText(getString(R.string.for_per)+area+getString(R.string.acre_ac));

        mrp.setText("₹"+droneInfoHolder.getPrice()*Integer.parseInt(area));

        tvTotalAmount.setText("₹"+droneInfoHolder.getSellingPrice()*Integer.parseInt(area));


        Glide.with(ConfirmationActivity.this).load(droneInfoHolder.getImg()).into(imgDrone);

        btnChangeAddress.setOnClickListener(view -> {
            Intent intent = new Intent(ConfirmationActivity.this, AddAddressForDrone.class);

            if(addressHolder != null) {
                intent.putExtra("existingAddress", addressHolder);
            }

            startActivityForResult(intent, REQUEST_CODE_ADD_ADDRESS);
        });

        farmDetails.setOnClickListener(view -> {
            Intent intent = new Intent(ConfirmationActivity.this, AddAddressForDrone.class);

            if(addressHolder != null) {
                intent.putExtra("existingAddress", addressHolder);
            }

            startActivityForResult(intent, REQUEST_CODE_ADD_ADDRESS);
            farmDetails.setError(null);
        });

        btnNext.setOnClickListener(view -> {


            if(addressHolder != null) {
                saveDataToBooking();
            }else {
                farmDetails.setError("enter your address..!");
                Toast.makeText(ConfirmationActivity.this,"enter your address..!",Toast.LENGTH_SHORT).show();
            }



        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        okay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ConfirmationActivity.this, MainActivity.class));
                finishAffinity();
            }
        });

        getAddressHolderFromDatabase();

    }

    private void saveDataToBooking() {
        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        hashMap.put("address",addressHolder);
        hashMap.put("date",new Timestamp(new Date()));
        hashMap.put("userName",currentUserName);
        hashMap.put("area",area);
        hashMap.put("perAcerPrice",droneInfoHolder.getSellingPrice());
        hashMap.put("pricing",tvTotalAmount.getText().toString());

        hashMap.put("crop",crop);
        hashMap.put("name",name);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("DroneBookings").add(hashMap).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                if (task.isSuccessful()){
                    //droneBookingDialog.show();
                    startActivity(new Intent(ConfirmationActivity.this,OrderCompleted.class));

                }
            }
        });
    }

    private void getAddressHolderFromDatabase() {
        SharedPreferences sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        String DocID = sharedPreferences.getString("docID","");

        CollectionReference collectionReference =  FirebaseFirestore.getInstance().collection("Userinfo")
                .document(DocID)
                .collection("Address");

        collectionReference.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                if (queryDocumentSnapshots.getDocuments().size()>0){
                    for (DocumentSnapshot snapshot : queryDocumentSnapshots.getDocuments()){
                        addressHolder = snapshot.toObject(AddressHolder.class);
                        addressHolder.setDocId(snapshot.getId());
                    }
                    btnChangeAddress.setText("Update Address");

                    updateUIWithAddress(addressHolder);

                }
            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ADD_ADDRESS && resultCode == RESULT_OK) {
            // Handle the result from AddAddressForDrone
            addressHolder = (AddressHolder) data.getSerializableExtra("address");
            // Update your UI with the address details
            updateUIWithAddress(addressHolder);
        }
    }

    private void updateUIWithAddress(AddressHolder address) {
        // Update the TextViews and other UI elements with the address details
        farmDetails.setText(String.format("%s\n%s\n%s", address.getName(), address.getAddressLine1(), address.getVillage()));
        // ... update other UI elements ...
    }


}