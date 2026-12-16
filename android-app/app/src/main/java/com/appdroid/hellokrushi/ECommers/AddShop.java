package com.appdroid.hellokrushi.ECommers;

import static java.io.File.createTempFile;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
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

import com.appdroid.hellokrushi.Activities.UploadProductServiceActivity;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yalantis.ucrop.UCrop;
import com.yalantis.ucrop.UCropActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import de.hdodenhof.circleimageview.CircleImageView;
import id.zelory.compressor.Compressor;
import uk.co.mgbramwell.geofire.android.GeoFire;

public class AddShop extends AppCompatActivity {
    private EditText editTextFounderName, editTextContactNo, editTextDescription,editTextAddress,editTextWhatsappNo;
    private EditText editTextEmail, editTextFacebook, editTextInstagram;
    private EditText  editTextShopName;
    private EditText editTextUserDocID, editTextYouTube;
    private Button buttonSelectLocation;


    private static final String SAMPLE_CROPPED_IMG_NAME = "SampleCropImg";

    ActivityResultLauncher<String> launcher;
    Uri filePathUri = null;
    private CircleImageView profilePhotoImageView;
    private ImageView buttonSelectProfilePhoto;

    // Uri for profile photo to differentiate from cover photo
    Uri profilePhotoUri = null;
    boolean selectingCoverPhoto;


    private ActivityResultLauncher<String> imagePickerLauncher;
    private ActivityResultLauncher<Intent> cropActivityResultLauncher;
    TextView uploadBTN;

    Bitmap bitmapForProfileImage = null;
    byte[] byteForProfileImage = new byte[0];
    String[] splitedStrings;
    List<String> stringList;

    private Uri coverImageDownloadUri;
    private Uri profileImageDownloadUri;
    private String TAG = "AddSHOP_TAG";
    StorageReference storageReference;

    private Dialog progressDialog;
    TextView per;
    TextView locationCord;

    Dialog shopCreatedDialog;
    Button goToShop;
    Spinner category;
    String categorySelected = "select";
    List<String> mainCategoryList;
    private ArrayAdapter<String>  mainCategoryAdepter;

    private void addListForMainCate() {
        mainCategoryList.add("उत्पादन किंवा सेवेचा प्रकार निवडा.");
        mainCategoryList.add("शेतमाल");
        mainCategoryList.add("खत दुकान / कृषी सेवा केंद्र");
        mainCategoryList.add("भाडेतत्वावर सेवा");
        mainCategoryList.add("रोपवाटीका");
        mainCategoryList.add("सेंद्रीय/जैविक खते");

        mainCategoryList.add("अवजारे व वाहने");
        mainCategoryList.add("जमीन खरेदी विक्री");

        mainCategoryList.add("पशू खरेदी विक्री");
        mainCategoryList.add("बी-बियाणे खरेदी विक्री");
        mainCategoryList.add("शेतीपूरक व्यवसाय");
        mainCategoryList.add("कृषी पर्यटन केंद्र");
        mainCategoryList.add("मजूर/कामगार/चिटबाॅय");
        mainCategoryList.add("प्लंबर/वायरमन");


        mainCategoryList.add("पशू चिकित्सक");
        mainCategoryList.add("पोल्ट्री फार्म");
        mainCategoryList.add("शेळी/मेंढीपालन");
        mainCategoryList.add("दुग्धव्यवसाय");
        mainCategoryList.add("शेतीविषयक सेवा");

        mainCategoryList.add("कृषी प्रक्रीया उद्योग");
        mainCategoryList.add("इतर व्यवसाय");

    }

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_shop);
        locationCord = findViewById(R.id.locationCord);
        category = findViewById(R.id.category);
        mainCategoryList = new ArrayList<>();

        addListForMainCate();

        mainCategoryAdepter = new ArrayAdapter<>(AddShop.this, R.layout.spinner_layout, mainCategoryList);
        mainCategoryAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(mainCategoryAdepter);

        shopCreatedDialog = new Dialog(AddShop.this);
        shopCreatedDialog.setContentView(R.layout.shop_created_layout);
        goToShop = shopCreatedDialog.findViewById(R.id.goToShop);
        shopCreatedDialog.setCancelable(false);


        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        per = progressDialog.findViewById(R.id.per);


        storageReference = FirebaseStorage.getInstance().getReference();

        editTextFounderName = findViewById(R.id.editTextFounderName);

        editTextDescription = findViewById(R.id.editTextDescription);

        editTextContactNo = findViewById(R.id.editTextContactNo);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextFacebook = findViewById(R.id.editTextFacebook);
        editTextInstagram = findViewById(R.id.editTextInstagram);
        editTextShopName = findViewById(R.id.editTextShopName);
        editTextYouTube = findViewById(R.id.editTextYouTube);
        editTextAddress = findViewById(R.id.editTextAddress);
        editTextWhatsappNo = findViewById(R.id.editTextWhatsappNo);

        buttonSelectLocation = findViewById(R.id.buttonSelectLocation);
        uploadBTN = findViewById(R.id.UploadBTN);

        stringList = new ArrayList<>();

        profilePhotoImageView = findViewById(R.id.profilePhotoImageView);
        buttonSelectProfilePhoto = findViewById(R.id.buttonSelectProfilePhoto);

        buttonSelectProfilePhoto.setOnClickListener(view -> {
            selectingCoverPhoto = false; // Set the flag
            imagePickerLauncher.launch("image/*");
        });


        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                startCrop(uri, selectingCoverPhoto);
            }
        });

        goToShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent  i = new Intent(AddShop.this,ShopDetails.class);
                startActivity(i);
                finish();
            }
        });



        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                categorySelected=adapterView.getItemAtPosition(i).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        cropActivityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK) {
                final Uri resultUri = UCrop.getOutput(result.getData());
                if (resultUri != null) {

                    Log.d(TAG, "ADD_SHOW: "+selectingCoverPhoto);


                        profilePhotoUri = resultUri;
                        Glide.with(this).load(resultUri).into(profilePhotoImageView);
                }
            } else if (result.getResultCode() == UCrop.RESULT_ERROR) {
                final Throwable cropError = UCrop.getError(result.getData());
                Log.e("AddShop", "Crop error: ", cropError);
            }
        });


        buttonSelectLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Here, you would start an activity for result to select the location
                // This is a placeholder for your map location picker implementation
                selectLocationFromMap();
            }
        });

        uploadBTN.setOnClickListener(v -> {
            if (validateInputs()){
                spliteKeyword();
            }
        });



    }

    private void uploadImageAndSaveShopInfo(Uri imageUri, boolean isCoverPhoto) {
        progressDialog.show();

        File file = new File(imageUri.getPath());
        try {
            File compressedFile = new Compressor(this)
                    .setMaxHeight(450)
                    .setMaxWidth(400)
                    .setQuality(90)
                    .compressToFile(file);

            Uri compressedUri = Uri.fromFile(compressedFile);
            final StorageReference storageRef = storageReference.child("ShopMedia").
                    child(compressedUri.getLastPathSegment());

            storageRef.putFile(compressedUri).addOnProgressListener(snapshot -> {
                double progress = (100.0 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                per.setText("Uploading : " + (int) progress + "%");
            }).addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                progressDialog.dismiss();

                profileImageDownloadUri = uri;

                saveShopInfoToFirestore(profileImageDownloadUri);

            })).addOnFailureListener(e -> {
                progressDialog.dismiss();
                Log.e(TAG, "Upload failed: " + e.getMessage());
            });
        } catch (IOException e) {
            e.printStackTrace();
            progressDialog.dismiss();
        }
    }

    private void saveShopInfoToFirestore(Uri imageDownloadUri) {
        Map<String, Object> shopInfo = new HashMap<>();
        shopInfo.put("founderName", editTextFounderName.getText().toString().trim());
        shopInfo.put("shopLogo", imageDownloadUri.toString());
        shopInfo.put("youtube", editTextYouTube.getText().toString().trim());
        shopInfo.put("contactNumber",editTextContactNo.getText().toString());
        shopInfo.put("date",new Timestamp(new Date()));

        shopInfo.put("description", editTextDescription.getText().toString().trim());

        shopInfo.put("email", editTextEmail.getText().toString().trim());

        shopInfo.put("facebook", editTextFacebook.getText().toString().trim());
        shopInfo.put("instagram", editTextInstagram.getText().toString().trim());
        shopInfo.put("address", editTextAddress.getText().toString().trim());
        shopInfo.put("userDocID", FirebaseAuth.getInstance().getCurrentUser().getUid());
        shopInfo.put("views",0);
        shopInfo.put("whatsAppNumber",editTextWhatsappNo.getText().toString() );

        shopInfo.put("keywords", stringList);

        shopInfo.put("latitude", latLng.latitude);
        shopInfo.put("longitude", latLng.longitude);

        shopInfo.put("editUniqueId", UUID.randomUUID().toString().substring(0,11));

        shopInfo.put("shopName", editTextShopName.getText().toString().trim());

        shopInfo.put("categorySelected",categorySelected);

        // Save the correct image URL based on what was uploaded



        CollectionReference db  = FirebaseFirestore.getInstance().collection("Shops");

        GeoFire geoFire = new GeoFire(db);



    /*    db.add(shopInfo).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
            @Override
            public void onSuccess(DocumentReference documentReference) {
                geoFire.setLocation(documentReference.getId(),latLng.latitude,latLng.longitude);
                shopCreatedDialog.show();

            }
        });*/

        db.document(editTextShopName.getText().toString().replace(" ","_")).set(shopInfo).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                geoFire.setLocation(editTextShopName.getText().toString().replace(" ","_"),latLng.latitude,latLng.longitude);
                shopCreatedDialog.show();
            }
        });


    }

    private void startCrop(Uri imageUri, boolean isCoverPhoto) {
        if (imageUri != null) {
            String destinationFileName = SAMPLE_CROPPED_IMG_NAME + (isCoverPhoto ? "_Cover" : "_Profile") + System.currentTimeMillis() + ".jpg";
            Uri destinationUri = Uri.fromFile(new File(getCacheDir(), destinationFileName));

            UCrop uCrop = UCrop.of(imageUri, destinationUri);
            UCrop.Options options = new UCrop.Options();
            uCrop.withAspectRatio(1,1);
            options.setFreeStyleCropEnabled(true);

            // Customize options as needed
            uCrop.withOptions(options);

            // Launch UCrop
            Intent intent = uCrop.getIntent(this);
            cropActivityResultLauncher.launch(intent);
        }
    }


    private void spliteKeyword() {

        String lowerString = editTextShopName.getText().toString().toLowerCase()+" "
                +editTextFounderName.getText().toString().toLowerCase()+" "+editTextContactNo.getText().toString();

        splitedStrings = lowerString.split(" ");
        for (String s : splitedStrings){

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
                    stringList.add(appendString.trim().toLowerCase());
                }
            }
            lowerString = lowerString.replace(s,"");
        }

        for (int i = 0; i < stringList.size(); i++){
            stringList.get(i).trim();
        }
        uploadImageAndSaveShopInfo(profilePhotoUri, false);
        Log.d("AAASASSA", "spliteKeyword: "+stringList);
    }

    private static final int MAP_REQUEST_CODE = 1000;

    private void selectLocationFromMap() {
        Intent intent = new Intent(this, MapActivity.class);
        startActivityForResult(intent, MAP_REQUEST_CODE);
    }

    LatLng latLng;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Your existing MAP_REQUEST_CODE handling...
        if (requestCode == MAP_REQUEST_CODE && resultCode == RESULT_OK) {
            double lat = data.getDoubleExtra("selectedLocationLat", 0);
            double lng = data.getDoubleExtra("selectedLocationLng", 0);
            latLng = new LatLng(lat,lng);

            Log.d(TAG, "onActivityResult: "+lat+ " "+lng);

            locationCord.setText(""+latLng.toString());
            // Now you have the selected location's latitude and longitude
            // You can use these coordinates as needed in your app
        }

        if (resultCode == RESULT_OK) {
             if (requestCode == UCrop.REQUEST_CROP + 1) { // Profile photo
                final Uri resultUri = UCrop.getOutput(data);
                if (resultUri != null) {
                    profilePhotoImageView.setImageURI(resultUri);
                }
            }else if (requestCode == MAP_REQUEST_CODE){
                        }
        } else if (resultCode == UCrop.RESULT_ERROR) {
            final Throwable cropError = UCrop.getError(data);
            Log.e("AddShop", "Crop error: " + cropError);
        }
    }

    private boolean validateInputs() {
        // Mandatory fields

        String contactNo = editTextContactNo.getText().toString().trim();
        String whatsappNo = editTextWhatsappNo.getText().toString().trim();

        if (editTextShopName.getText().toString().trim().isEmpty()) {
            editTextShopName.setError(getString(R.string.shop_name_is_required));
            editTextShopName.requestFocus();
            return false;
        }

        if (categorySelected.equals("उत्पादन किंवा सेवेचा प्रकार निवडा.")){
            Toast.makeText(AddShop.this, R.string.please_select_shop_category, Toast.LENGTH_SHORT).show();
            return false;
        }

        if (editTextFounderName.getText().toString().trim().isEmpty()) {
            editTextFounderName.setError(getString(R.string.founder_s_name_is_required));
            editTextFounderName.requestFocus();
            return false;
        }

        if (editTextDescription.getText().toString().trim().isEmpty()) {
            editTextDescription.setError(getString(R.string.description_is_required));
            editTextDescription.requestFocus();
            return false;
        }


        if (editTextAddress.getText().toString().trim().isEmpty()) {
            editTextAddress.setError(getString(R.string.address_is_required));
            editTextAddress.requestFocus();
            return false;
        }

        Log.d(TAG, "validateInputs: "+contactNo.length()+"  " + whatsappNo.length());

        if (contactNo.isEmpty()) {
            editTextContactNo.setError(getString(R.string.contact_number_is_required));
            editTextContactNo.requestFocus();
            return false;
        } else if (contactNo.length() != 10) {
            editTextContactNo.setError(getString(R.string.contact_number_must_be_10_digits));
            editTextContactNo.requestFocus();
            return false;
        }

        // Validate WhatsApp number
        if (whatsappNo.isEmpty()) {
            editTextWhatsappNo.setError(getString(R.string.whatsapp_number_is_required));
            editTextWhatsappNo.requestFocus();
            return false;
        } else if (whatsappNo.length() != 10) {
            editTextWhatsappNo.setError(getString(R.string.whatsapp_number_must_be_10_digits));
            editTextWhatsappNo.requestFocus();
            return false;
        }

        if (profilePhotoUri == null) {
            Toast.makeText(this, R.string.please_select_a_logo_for_shop, Toast.LENGTH_SHORT).show();
            return false;
        }

        // If latitude and longitude are required, check if they are set
        if (latLng == null) {
            Toast.makeText(this, R.string.please_select_a_location, Toast.LENGTH_SHORT).show();
            return false;
        }

        return true; // All validations passed
    }


}