package com.appdroid.hellokrushi.ECommers;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import id.zelory.compressor.Compressor;

public class UpdateLinks extends AppCompatActivity {

    private TextInputEditText facebookEditText, instagramEditText, youtubeEditText, whatsappEditText;
    private Button updateButton;
    private FirebaseFirestore firestore;

    ShopHolder shopHolder;
    private static final int MAP_REQUEST_CODE = 101; // Unique request code
    private TextView locationCord;
    private TextView buttonSelectLocation;

    private double latitude;
    private double longitude;
    ImageView back;
    Button updateShop;
    private ActivityResultLauncher<String> imagePickerLauncher;
    private ImageView profilePhotoImageView, buttonSelectProfilePhoto;
    private TextInputEditText shopName, contactEditText, addressEditText;
    private static final String SAMPLE_CROPPED_IMG_NAME = "SampleCropImg";
    private ActivityResultLauncher<Intent> cropActivityResultLauncher;

    Uri profilePhotoUri = null;
    private Dialog progressDialog;
    TextView per;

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

    Spinner category;
    String categorySelected = "select";
    List<String> mainCategoryList;
    private ArrayAdapter<String> mainCategoryAdepter;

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

    private int getIndex(Spinner spinner, String myString){
        for (int i=0;i<spinner.getCount();i++){
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(myString)){
                return i;
            }
        }

        return 0;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_update_links);


        category = findViewById(R.id.category);
        mainCategoryList = new ArrayList<>();
        addListForMainCate();

        mainCategoryAdepter = new ArrayAdapter<>(UpdateLinks.this, R.layout.spinner_layout, mainCategoryList);
        mainCategoryAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(mainCategoryAdepter);


        shopHolder = (ShopHolder) getIntent().getSerializableExtra("all");
        stringList = new ArrayList<>();

        category.post(new Runnable() {
            @Override
            public void run() {
                category.setSelection(getIndex(category, shopHolder.getCategorySelected()));

            }
        });


        storageReference = FirebaseStorage.getInstance().getReference();

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        per = progressDialog.findViewById(R.id.per);


        back = findViewById(R.id.back);
        locationCord = findViewById(R.id.locationCord);
        buttonSelectLocation = findViewById(R.id.buttonSelectLocation);
        updateShop = findViewById(R.id.updateShop);

        // Initialize new fields
        profilePhotoImageView = findViewById(R.id.profilePhotoImageView);
        buttonSelectProfilePhoto = findViewById(R.id.buttonSelectProfilePhoto);


        shopName = findViewById(R.id.nameEditText);
        contactEditText = findViewById(R.id.contactEditText);
        addressEditText = findViewById(R.id.addressEditText);

        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                categorySelected=adapterView.getItemAtPosition(i).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        buttonSelectProfilePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imagePickerLauncher.launch("image/*");
            }
        });


        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                startCrop(uri, false);
            }
        });


        firestore = FirebaseFirestore.getInstance();

        facebookEditText = findViewById(R.id.facebookEditText);
        instagramEditText = findViewById(R.id.instagramEditText);
        youtubeEditText = findViewById(R.id.youtubeEditText);
        whatsappEditText = findViewById(R.id.whatsappEditText);
        updateButton = findViewById(R.id.updateButton);

        updateShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCustomTab(getString(R.string.updateWebDomain)+shopHolder.getEditUniqueId());
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String  whatsapp = whatsappEditText.getText().toString();
                String callingNumber = contactEditText.getText().toString();

                if (shopName.getText().toString().isEmpty()){
                    shopName.setError("Shop name must not be empty..!");
                    shopName.requestFocus();
                    return;
                }

                if (categorySelected.equals("उत्पादन किंवा सेवेचा प्रकार निवडा.")){
                    Toast.makeText(UpdateLinks.this, R.string.please_select_shop_category, Toast.LENGTH_SHORT).show();
                    return;
                }



                if (callingNumber.isEmpty() || callingNumber.length() != 10 ) {
                    Toast.makeText(UpdateLinks.this, R.string.whatsapp_number_must_be_10_digits, Toast.LENGTH_SHORT).show();
                    contactEditText.setError("Please make sure the phone number is in the format +91XXXXXXXXXX (10 digits after +91). ");
                    contactEditText.requestFocus();
                    return; // Stop execution if validation fails
                }


                if (addressEditText.getText().toString().isEmpty()){
                    addressEditText.setError("address must not be empty..!");
                    addressEditText.requestFocus();
                    return;
                }


                // Check if the WhatsApp number is valid
                if (whatsapp.isEmpty() || whatsapp.length() != 10 ) {
                    Toast.makeText(UpdateLinks.this, R.string.whatsapp_number_must_be_10_digits, Toast.LENGTH_SHORT).show();
                    whatsappEditText.setError("Please make sure the phone number is in the format  (10 digits). ");
                    whatsappEditText.requestFocus();
                    return; // Stop execution if validation fails
                }



                spliteKeyword();
                //updateLinks();
            }
        });

        cropActivityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK) {
                final Uri resultUri = UCrop.getOutput(result.getData());
                if (resultUri != null) {


                    profilePhotoUri = resultUri;
                    Glide.with(this).load(resultUri).into(profilePhotoImageView);
                }
            } else if (result.getResultCode() == UCrop.RESULT_ERROR) {
                final Throwable cropError = UCrop.getError(result.getData());
                Log.e("AddShop", "Crop error: ", cropError);
            }
        });


        setExistingData ();

    }

    private void startCrop(Uri imageUri, boolean isCoverPhoto) {
        if (imageUri != null) {
            String destinationFileName = SAMPLE_CROPPED_IMG_NAME + (isCoverPhoto ? "_Cover" : "_Profile") + System.currentTimeMillis() + ".jpg";
            Uri destinationUri = Uri.fromFile(new File(getCacheDir(), destinationFileName));

            UCrop uCrop = UCrop.of(imageUri, destinationUri);
            uCrop.withAspectRatio(1,1);
            UCrop.Options options = new UCrop.Options();
            options.setFreeStyleCropEnabled(true);

            // Customize options as needed
            uCrop.withOptions(options);

            // Launch UCrop
            Intent intent = uCrop.getIntent(this);
            cropActivityResultLauncher.launch(intent);
        }
    }

    private void openCustomTab(String url) {
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        builder.setToolbarColor(ContextCompat.getColor(this, R.color.primaryDark));
        CustomTabsIntent customTabsIntent = builder.build();
        customTabsIntent.launchUrl(this, Uri.parse(url));
    }

    String[] splitedStrings;
    List<String> stringList;
    private void spliteKeyword() {

        String lowerString = shopName.getText().toString().toLowerCase()+" "+shopHolder.getFounderName()+" "+contactEditText.getText().toString();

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

        if (profilePhotoUri != null){
            uploadImageAndSaveShopInfo(profilePhotoUri, false);
        }else {
            updateLinks();
        }

        Log.d("AAASASSA", "spliteKeyword: "+stringList);
    }
    private Uri profileImageDownloadUri;
    StorageReference storageReference;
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

                updateLinks();

            })).addOnFailureListener(e -> {
                progressDialog.dismiss();

            });
        } catch (IOException e) {
            e.printStackTrace();
            progressDialog.dismiss();
        }
    }


    private void updateLinks() {
        String facebook = facebookEditText.getText().toString();
        String instagram = instagramEditText.getText().toString();
        String youtube = youtubeEditText.getText().toString();
        String whatsapp = whatsappEditText.getText().toString();


        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("instagram",instagram);
        hashMap.put("facebook",facebook);
        hashMap.put("whatsAppNumber",whatsapp);
        hashMap.put("youtube",youtube);
        hashMap.put("latitude",latitude);
        hashMap.put("longitude",longitude);
        hashMap.put("keywords", stringList);

        if (profilePhotoUri != null){
            hashMap.put("shopLogo", profileImageDownloadUri.toString());
        }


        hashMap.put("categorySelected",categorySelected);
        hashMap.put("shopName",shopName.getText().toString());
        hashMap.put("contactNumber",contactEditText.getText().toString());
        hashMap.put("address",addressEditText.getText().toString());


        double degreeMatch = (latitude+90)*180+longitude;
        hashMap.put("geoFireLocation", degreeMatch);


        firestore.collection("Shops").document(shopHolder.getDocID())
                .update(hashMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(UpdateLinks.this, "Data updated successfully!", Toast.LENGTH_SHORT).show();
                        Intent returnIntent = new Intent();
                        returnIntent.putExtra("shop_data_flag","updatedShopInfo");
                        setResult(Activity.RESULT_OK,returnIntent);
                        finish();

                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MAP_REQUEST_CODE && resultCode == RESULT_OK) {
             latitude = data.getDoubleExtra("selectedLocationLat", 0);
             longitude = data.getDoubleExtra("selectedLocationLng", 0);
            locationCord.setText(Html.fromHtml("अक्षांश: "+latitude+",\n\nरेखांश: "+longitude));

            // Now you have the selected location's latitude and longitude
            // You can use these coordinates as needed in your app
        }


    }


    private void setExistingData() {
        if (shopHolder != null) {

            shopName.setText(shopHolder.getShopName());
            contactEditText.setText(shopHolder.getContactNumber().trim().replace(" ",""));
            addressEditText.setText(shopHolder.getAddress());

            Glide.with(UpdateLinks.this).load(shopHolder.getShopLogo()).into(profilePhotoImageView);

            facebookEditText.setText(shopHolder.getFacebook());
            instagramEditText.setText(shopHolder.getInstagram());
            youtubeEditText.setText(shopHolder.getYoutube());
            whatsappEditText.setText(shopHolder.getWhatsAppNumber().trim().replace(" ",""));

            latitude = shopHolder.getLatitude();
            longitude = shopHolder.getLongitude();

            locationCord.setText(Html.fromHtml("अक्षांश: "+latitude+",\n\nरेखांश: "+longitude));

        } else {
            Toast.makeText(this, "Shop details not available", Toast.LENGTH_SHORT).show();
            // Finish the activity or handle the null case appropriately
        }
    }


}