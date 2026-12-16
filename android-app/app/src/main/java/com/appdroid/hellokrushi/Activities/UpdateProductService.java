package com.appdroid.hellokrushi.Activities;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class UpdateProductService extends AppCompatActivity {
    ProductHolder productHolder;

    EditText edTitle,edDescription,edQuantity,edMRP,edDiscountPer,edDiscountedMRP;
    Spinner category,unit;
    String categorySelected = "select",unitSelected = "select";

    RelativeLayout uploadPhoto;
    ActivityResultLauncher<String> launcher;
    private Uri filePathUri = null;

    ImageView imgProduct, back;
    Button upload;


    private Dialog progressDialog;
    TextView per;
    ArrayAdapter unitsArrayAdapter,productCategoryAdepter;
    String landUnits[] = {"गुंठा","बिघा","एकर","हेक्टर","चौरस फूट"};
    String shetmalArray[] = {"kg","ml","क्विंटल","टन","बॅग","बोनी","पीस"};
    String khateAndAvjare[] = {"KG","ML","बॅग","पीस"};
    String bhadeTatvavarSeva[] = {"तास","दिवस","प्रती गुंठा","प्रती एकर","प्रती हेक्टर"};
    String biBiyane[] = {"KG","बॅग"};
    String[] splitedStrings;
    List<String> stringList;
    String pinCode;

    String latitude,longitude;
    boolean wantUpdateImage = false;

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

    List<String> mainCategoryList;
    private ArrayAdapter<String>  mainCategoryAdepter;
    Spinner shopsListSpinner;
    TextView shopTXT;
    String selectedShop;
    int selectedShopPosition;
    ShopHolder shopHolder;


    @SuppressLint("ResourceType")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_update_product_service);

        shopsListSpinner = findViewById(R.id.shopsList);
        shopTXT = findViewById(R.id.shopTXT);

        productHolder = (ProductHolder) getIntent().getSerializableExtra("all");

         sharedPreferences  =getSharedPreferences("Location",MODE_PRIVATE);
        longitude = sharedPreferences.getString("longitude","");
        latitude = sharedPreferences.getString("latitude","");

        edTitle = findViewById(R.id.edTitle);
        edDescription = findViewById(R.id.edDescription);
        edQuantity = findViewById(R.id.edQuantity);
        edMRP = findViewById(R.id.edMRP);
        edDiscountPer = findViewById(R.id.edDiscountPer);
        stringList = new ArrayList<>();
        category = findViewById(R.id.category);
        unit =  findViewById(R.id.unit);
        uploadPhoto = findViewById(R.id.uploadPhoto);
        imgProduct  = findViewById(R.id.imgProduct);

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        per = progressDialog.findViewById(R.id.per);

        upload = findViewById(R.id.upload);
        edDiscountedMRP = findViewById(R.id.edDiscountedMRP);
        back = findViewById(R.id.back);

        SharedPreferences locationSharedPreferences  = getSharedPreferences("Location", Context.MODE_PRIVATE);
        pinCode = locationSharedPreferences.getString("pinCode", "");

        category.post(new Runnable() {
            @Override
            public void run() {
                category.setSelection(getIndex(category, productHolder.getCategory()));

            }
        });

        shopsListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                selectedShop = adapterView.getSelectedItem().toString().trim();
                if (!selectedShop.equals("कृपया शॉप निवडा")){

                    selectedShopPosition = i;
                    try {
                        shopHolder = shopListFromFirebase.get(selectedShopPosition);
                    }catch (Exception e){
                        Log.d("TAG", "onItemSelected: "+e.getLocalizedMessage());
                    }

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        setDataToFields();

        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                categorySelected=adapterView.getItemAtPosition(i).toString();

                if (categorySelected.equals("शेतमाल")){

                    unitsArrayAdapter = new ArrayAdapter<>(UpdateProductService.this,
                            android.R.layout.simple_spinner_dropdown_item, shetmalArray);
                    unit.setAdapter(unitsArrayAdapter);

                    edTitle.setHint("आपल्या शेतमालचे नाव लिहा.");
                    edDescription.setHint("शेत मालाची अधिक माहिती लिहा.");

                }else if (categorySelected.equals("खते आणि अवजारे")){

                    unitsArrayAdapter = new ArrayAdapter<>(UpdateProductService.this,
                            android.R.layout.simple_spinner_dropdown_item, khateAndAvjare);
                    unit.setAdapter(unitsArrayAdapter);
                    edTitle.setHint("उत्पादन/सेवेचे नाव लिहा.");
                    edDescription.setHint("उत्पादन/सेवेची अधिक माहिती लिहा.");

                }else if (categorySelected.equals("भाडेतत्वावर सेवा")){

                    unitsArrayAdapter = new ArrayAdapter<>(UpdateProductService.this,
                            android.R.layout.simple_spinner_dropdown_item, bhadeTatvavarSeva);
                    unit.setAdapter(unitsArrayAdapter);
                    edTitle.setHint("उत्पादन/सेवेचे नाव लिहा.");
                    edDescription.setHint("उत्पादन/सेवेची अधिक माहिती लिहा.");

                }else  if (categorySelected.equals("जमीन खरेदी विक्री")){

                    unitsArrayAdapter = new ArrayAdapter<>(UpdateProductService.this,
                            android.R.layout.simple_spinner_dropdown_item, landUnits);
                    unit.setAdapter(unitsArrayAdapter);
                    edTitle.setHint("उत्पादन/सेवेचे नाव लिहा.");
                    edDescription.setHint("उत्पादन/सेवेची अधिक माहिती लिहा.");
                }else  if (categorySelected.equals("पशू खरेदी विक्री")){

                    unitsArrayAdapter = new ArrayAdapter<>(UpdateProductService.this,
                            android.R.layout.simple_spinner_dropdown_item, landUnits);
                    unit.setAdapter(unitsArrayAdapter);
                    edTitle.setHint("बैल/म्हैस/गाय/ इत्यादी.. पशुचे नाव लिहा.");
                    edDescription.setHint("पासहूबाबत अधिक माहिती लिहा.");
                    unitSelected = "noUnit";
                    edMRP.setHint("दर");
                    edDiscountedMRP.setHint("Discounted दर");
                    unit.setVisibility(View.GONE);
                }else  if (categorySelected.equals("बी-बियाणे खरेदी विक्री")){

                    unitsArrayAdapter = new ArrayAdapter<>(UpdateProductService.this,
                            android.R.layout.simple_spinner_dropdown_item, biBiyane);
                    unit.setAdapter(unitsArrayAdapter);
                    edTitle.setHint("उत्पादन/सेवेचे नाव लिहा.");
                    edDescription.setHint("उत्पादन/सेवेची अधिक माहिती लिहा.");
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        unit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                unitSelected=adapterView.getItemAtPosition(i).toString();
                edMRP.setHint(getString(R.string.cost_per)+unitSelected);
                edDiscountedMRP.setHint(getString(R.string.discounted_cost_per)+unitSelected);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        uploadPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ImagePicker.with(UpdateProductService.this)
                        .crop()	    			//Crop image(Optional), Check Customization for more option
                        .compress(1024)			//Final image size will be less than 1 MB(Optional)
                        .maxResultSize(1080, 1080)	//Final image resolution will be less than 1080 x 1080(Optional)
                        .start(1121);

                //launcher.launch("image/*");
            }
        });

        launcher = registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
            @Override
            public void onActivityResult(Uri result) {
                startCrop(result);
            }
        });


        upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                check();
            }
        });

        edDiscountedMRP.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                try {
                    float originalPrice =  Integer.parseInt(edMRP.getText().toString());
                    float discountPrice = Integer.parseInt(charSequence.toString());

                    float discountPriceDifference = originalPrice - discountPrice ;

                    Log.d("chetanaaaaa", "orignal Price "+originalPrice);
                    Log.d("chetanaaaaa", "discountPrice  "+discountPrice);
                    Log.d("chetanaaaaa", "discountPriceDifference  "+discountPriceDifference);

                    float dicPer = (float) (discountPriceDifference/originalPrice)*100;
                    Log.d("chetanaaaaa", "dicPer  "+dicPer);

                    int a = (int) Math.round(dicPer);
                    edDiscountPer.setText(""+a+"%");

                }catch (Exception e){
                    edDiscountPer.setText("0%");
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        edMRP.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                edDiscountedMRP.setText("");
                edDiscountedMRP.setHint(getString(R.string.discounted_cost_per_unit));
                edDiscountPer.setText("0%");
            }
        });
        getShopsList();

        setUpIsUserPaidOrNot();
     //    getCurrentUserInfo();
    }

    private void setUpIsUserPaidOrNot() {
        Log.d("TAG", "setUpIsUserPaidOrNot: "+productHolder.getShopID());
        if (productHolder.getShopID() != null){
            shopsListSpinner.setVisibility(View.VISIBLE);
            shopTXT.setVisibility(View.VISIBLE);
        }else {
            shopsListSpinner.setVisibility(View.GONE);
            shopTXT.setVisibility(View.GONE);
        }

    }

    List<String> shopNamesForList;
    List<ShopHolder> shopListFromFirebase;
    private ArrayAdapter<String>  shopsAdepter;
    private void getShopsList() {

        shopNamesForList = new ArrayList<>();
        // shopsHoldersList = new ArrayList<>();
        shopListFromFirebase = new ArrayList<>();

        Query query = FirebaseFirestore.getInstance().collection
                        ("Shops")
                .whereEqualTo("userDocID",FirebaseAuth.getInstance().getCurrentUser().getUid());

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                shopNamesForList.add("कृपया शॉप निवडा");

                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    ShopHolder shopHolder = documentSnapshot.toObject(ShopHolder.class);
                    shopHolder.setDocID(documentSnapshot.getId());
                    shopListFromFirebase.add(shopHolder);
                    shopNamesForList.add(shopHolder.getShopName());
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        shopsAdepter = new ArrayAdapter<>(UpdateProductService  .this,
                                R.layout.spinner_layout, shopNamesForList);
                        shopsAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        shopsListSpinner.setAdapter(shopsAdepter);

                    }
                });


            }
        });


         /*  Retrofit retrofit = new Retrofit.Builder().baseUrl("https://digitalsatbara.mahabhumi.gov.in")
                .addConverterFactory(GsonConverterFactory.create()).build();

        OurRetrofit ourRetrofit = retrofit.create(OurRetrofit.class);
        DistrictDataSet districtDataSet  = new DistrictDataSet();
        districtDataSet.setDistcode(districtList.get((ia-1)).getDistcode());



     Call<List<TalukaHolders>> listCall = ourRetrofit.PostData(districtDataSet);
        listCall.enqueue(new Callback<List<TalukaHolders>>() {
            @Override
            public void onResponse(Call<List<TalukaHolders>> call, retrofit2.Response<List<TalukaHolders>> response) {

                talukaNamesForList.clear();
                talukaHoldersList.clear();
                talukaNamesForList.add("कृपया तालुका निवडा");

                for (TalukaHolders talukaHolder  : response.body()){
                    talukaNamesForList.add(talukaHolder.getTahsilname());
                    talukaHoldersList.add(talukaHolder);
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        talukaAdepter = new ArrayAdapter<>(UploadProductServiceActivity.this, R.layout.spinner_layout, talukaNamesForList);
                        talukaAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        talukaSpinner.setAdapter(talukaAdepter);

                        talukaSpinner.post(new Runnable() {
                            @Override
                            public void run() {

                                try {
                                    if (productHolder.getContactPersonName() != null){
                                        if (!productHolder.getContactPersonName().equals("")){
                                            talukaSpinner.setSelection( talukaAdepter.getPosition(productHolder.getTahsil()));
                                        }else {
                                            talukaSpinner.setSelection( talukaAdepter.getPosition(tahsil));
                                        }
                                    }else {
                                        talukaSpinner.setSelection( talukaAdepter.getPosition(tahsil));
                                    }
                                }catch (Exception e){
                                    talukaSpinner.setSelection( talukaAdepter.getPosition(tahsil));
                                }






                            }
                        });

                    }
                });

            }

            @Override
            public void onFailure(Call<List<TalukaHolders>> call, Throwable t) {
                getTalukaList(ia);
            }
        });*/
    }

    @SuppressLint("SetTextI18n")
    private void setDataToFields() {
        edTitle.setText(productHolder.getTitle());
        edDescription.setText(productHolder.getDescription());
        edQuantity.setText(productHolder.getQuantity());
        edMRP.setText(productHolder.getPrice());
        edDiscountedMRP.setText(productHolder.getDiscountPrice());
        edDiscountPer.setText(productHolder.getDiscount()+"%");
        Glide.with(UpdateProductService.this).load(productHolder.getImage()).into(imgProduct);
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
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1121){

                filePathUri =  data.getData();
                if (filePathUri != null){
                    wantUpdateImage = true;
                    Glide.with(imgProduct.getContext()).load(filePathUri).into(imgProduct);
                }
            }

        }
    }

    private void check() {
        if (categorySelected.equals("select")){
            Toast.makeText(this, "Select Category", Toast.LENGTH_SHORT).show();
        }else if (unitSelected.equals("select")){
            Toast.makeText(this, "Select Unit", Toast.LENGTH_SHORT).show();
        } else if (edTitle.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter Title", Toast.LENGTH_SHORT).show();
        } else if (edDescription.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter Description", Toast.LENGTH_SHORT).show();
        } else if (edQuantity.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter Quantity", Toast.LENGTH_SHORT).show();
        } else if (edMRP.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter MRP", Toast.LENGTH_SHORT).show();
        } else if (edDiscountedMRP.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter Discounted MRP", Toast.LENGTH_SHORT).show();
        } else if (edDiscountPer.getText().toString().isEmpty()) {
            Toast.makeText(this, "Enter Discount", Toast.LENGTH_SHORT).show();
        }else if (Integer.parseInt(edMRP.getText().toString()) < Integer.parseInt(edDiscountedMRP.getText().toString())){
            Toast.makeText(this, "MRP price must be greater then selling price", Toast.LENGTH_SHORT).show();
        }else if (filePathUri == null && wantUpdateImage){
            Toast.makeText(this, "Select Image", Toast.LENGTH_SHORT).show();
        }else {
            spliteKeyword();
            uploadData();
        }

    }

    private void spliteKeyword() {
        String lowerString = edTitle.getText().toString().toLowerCase();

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
                    stringList.add(appendString.trim());
                }
            }
            lowerString = lowerString.replace(s,"");
        }

        for (int i = 0; i < stringList.size(); i++){
            stringList.get(i).trim();
        }

        Log.d("AAASASSA", "spliteKeyword: "+stringList);
    }

    private void uploadData() {
        progressDialog.show();

        edDiscountPer.setText(edDiscountPer.getText().toString().replace("%",""));

        if (!wantUpdateImage){
            updateOnlyData(productHolder.getImage());
        }else {
            uploadImage();
        }
     //   uploadImage();
    }

    private void updateOnlyData(String imgUri) {

        DocumentReference documentReference  = FirebaseFirestore.getInstance().collection("ECommerce").document(productHolder.getDocId());
        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("category",categorySelected);
        hashMap.put("date",new Timestamp(new Date()));

        hashMap.put("description",edDescription.getText().toString());

        hashMap.put("discount",Integer.parseInt(edDiscountPer.getText().toString()));
        hashMap.put("discountPrice",edDiscountedMRP.getText().toString());
        hashMap.put("image",imgUri);
        hashMap.put("ownerId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        hashMap.put("price",edMRP.getText().toString());
        hashMap.put("quantity",edQuantity.getText().toString());
        hashMap.put("title",edTitle.getText().toString());
        hashMap.put("unit",unitSelected);
        hashMap.put("keywords",stringList);
        hashMap.put("visibility","yes");


        documentReference.update(hashMap).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()){
                    progressDialog.dismiss();
                    Toast.makeText(UpdateProductService.this, "Updated..", Toast.LENGTH_SHORT).show();
                    onBackPressed();
                }
            }
        });

    }

    private void uploadImage() {
        per.setVisibility(View.VISIBLE);
        StorageReference storageReference = FirebaseStorage.getInstance().getReference();
        final StorageReference path = storageReference.child("EMarketPlaceImages").child(filePathUri.getLastPathSegment());
        path.putFile(filePathUri).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot) {
                double progress = (100 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                int a = (int) progress;

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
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

                        deletePreviousImage(imgUri);

                    }
                });
                progressDialog.dismiss();
            }
        });

    }

    private void deletePreviousImage(String imgUri) {

        FirebaseStorage firebaseStorage = FirebaseStorage.getInstance();

        StorageReference photoRef = firebaseStorage.getReferenceFromUrl(productHolder.getImage());


        photoRef.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                updateOnlyData(imgUri);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception exception) {
                updateOnlyData(imgUri);
            }
        });


    }

    UserInfo userInfo;

    private void getCurrentUserInfo() {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID"
                ,FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    userInfo = documentSnapshot.toObject(UserInfo.class);

                    try {
                        Log.d("LLLLAAAAAAPPPPPP", "RajeshBHAU"+userInfo.getIsPaidUser());
                        if (userInfo.getIsPaidUser().equals("false")){
                            shopsListSpinner.setVisibility(View.GONE);
                            shopTXT.setVisibility(View.GONE);

                        }
                    }catch (Exception e){

                    }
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
            Glide.with(imgProduct.getContext()).load(filePathUri).into(imgProduct);
        }

        uCrop.start(UpdateProductService.this);
    }


}