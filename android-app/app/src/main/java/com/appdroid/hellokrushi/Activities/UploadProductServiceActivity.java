package com.appdroid.hellokrushi.Activities;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.Holder.DistrictDataSet;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.DistrictHolderForRegistration;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
import com.appdroid.hellokrushi.Utils.LocationSelector;
import com.appdroid.hellokrushi.retrofit.Holders.TalukaHolders;
import com.appdroid.hellokrushi.retrofit.Holders.VillagesHolder;
import com.appdroid.hellokrushi.retrofit.OurRetrofit;
import com.bumptech.glide.Glide;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.auth.User;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.yalantis.ucrop.UCrop;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import ch.hsr.geohash.GeoHash;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import uk.co.mgbramwell.geofire.android.GeoFire;

public class UploadProductServiceActivity extends AppCompatActivity {

    EditText edDescription,edQuantity,edMRP,edDiscountPer,edDiscountedMRP;
    TextInputEditText edTitle;
    Spinner category,unit;
    String categorySelected = "select",unitSelected = "select";

    RelativeLayout uploadPhoto;
    ActivityResultLauncher<String> launcher;
    private Uri filePathUri = null;

    ImageView imgProduct, back;
    Button upload;

    private Dialog progressDialog;
    TextView per;

    ArrayAdapter unitsArrayAdapter;
    String landUnits[] = {"गुंठा","बिघा","एकर","हेक्टर","चौरस फूट"};


    String[] splitedStrings;
    List<String> stringList;
    String pinCode;

    String latitude,longitude;

    SharedPreferences sharedPreferenceForUserData;
    String state,district,tahsil,village;

    TextInputLayout productNameTitle,productDetailTxt, txtQuantity, txtMrp, txtDiscountedMrp, txtDiscountPer;
    TextView  jamitTxtDistrict,jaminMoreHintText;
    String action;
    ProductHolder productHolder;




    Spinner shopsListSpinner;
    TextView shopTXT;






    BroadcastReceiver broadcastReceiver;

    TextView pickLocation,locationCord;
    EditText edName,edMoNumber;
    private int mRequestCode = 100;
    Button uploadLocation;

    SharedPreferences sharedPreferences;

    String selectedShop;
    int selectedShopPosition;
    ShopHolder shopHolder;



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



    List<String> mainCategoryList;
    //  private ArrayAdapter<String>  mainCategoryAdepter;


    ArrayAdapter<String> mainCategoryAdepter;



    String selectedDistrict,selectedTaluka,selectedVillage,selectedState;
    Spinner stateSpinner, districtSpinner, talukaSpinner, villageSpinner;
    LinearLayout districtLayoutENG,talukaLayout,villageLayout;


    String[] categoryKeys,farmTypeDisplay;


    @SuppressLint({"MissingInflatedId", "WrongViewCast"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_upload_product_service);




        broadcastReceiver = new ConnectionReceiver();
        registerNetworkBroadcast();
        edName = findViewById(R.id.edName);
        edMoNumber = findViewById(R.id.edMoNumber);

        uploadLocation = findViewById(R.id.uploadLocation);


        action = getIntent().getAction();

        sharedPreferences  =getSharedPreferences("Location",MODE_PRIVATE);

        latitude = sharedPreferences.getString("latitude","");
        longitude = sharedPreferences.getString("longitude","");



        sharedPreferenceForUserData = getSharedPreferences("userData",MODE_PRIVATE);
        state = sharedPreferenceForUserData.getString("state","");
        district = sharedPreferenceForUserData.getString("district","");
        tahsil =  sharedPreferenceForUserData.getString("tahsil","");
        village = sharedPreferenceForUserData.getString("village","");

        shopsListSpinner = findViewById(R.id.shopsList);
        shopTXT = findViewById(R.id.shopTXT);



        productNameTitle = findViewById(R.id.productNameTitle);
        productDetailTxt = findViewById(R.id.productDetailTxt);
        txtQuantity = findViewById(R.id.txtQuantity);

        txtMrp = findViewById(R.id.txtMrp);
        txtDiscountedMrp = findViewById(R.id.txtDiscountedMrp);
        txtDiscountPer = findViewById(R.id.txtDiscountPer);

        jamitTxtDistrict = findViewById(R.id.jamitTxtDistrict);
        jaminMoreHintText = findViewById(R.id.jaminMoreHintText);
        edTitle = findViewById(R.id.edTitle);
        edDescription = findViewById(R.id.edDescription);
        edQuantity = findViewById(R.id.edQuantity);
        edMRP = findViewById(R.id.edMRP);
        edDiscountPer = findViewById(R.id.edDiscountPer);
        stringList = new ArrayList<>();
        category = findViewById(R.id.category);

        mainCategoryList = new ArrayList<>();

        //  addListForMainCate();



        categoryKeys = getResources().getStringArray(R.array.categoryList_for_validation);
        farmTypeDisplay = getResources().getStringArray(R.array.categoryList); // visible to user

        mainCategoryAdepter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, farmTypeDisplay);
        mainCategoryAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(mainCategoryAdepter);

        //mainCategoryAdepter = new ArrayAdapter<>(UploadProductServiceActivity.this, R.layout.spinner_layout, mainCategoryList);
        //mainCategoryAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // category.setAdapter(mainCategoryAdepter);





        unit =  findViewById(R.id.unit);
        uploadPhoto = findViewById(R.id.uploadPhoto);
        imgProduct  = findViewById(R.id.imgProduct);

        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        per = progressDialog.findViewById(R.id.per);

        upload = findViewById(R.id.upload);
        edDiscountedMRP = findViewById(R.id.edDiscountedMRP);
        back = findViewById(R.id.back);

        locationCord = findViewById(R.id.locationCord);

        locationCord.setText(Html.fromHtml(getString(R.string.latitude)+latitude+getString(R.string.longitude)+longitude));

        SharedPreferences locationSharedPreferences  = getSharedPreferences("Location", Context.MODE_PRIVATE);
        pinCode = locationSharedPreferences.getString("pinCode", "");


        getCurrentUserInfo();
        setUpAboutSpinners();
        getShopsList();

        uploadLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent= new Intent(UploadProductServiceActivity.this, PickLocation.class);
                startActivityForResult(intent,mRequestCode);
            }
        });

        if (action != null){
            if (action.equals("comingForEdit")){
                productHolder = (ProductHolder) getIntent().getSerializableExtra("all");
                setDataToFields();
                uploadPhoto.setEnabled(false);
                category.setEnabled(false);
                filePathUri = Uri.parse(productHolder.getImage());

            }
        }

        try {

            if(getIntent().getStringExtra("fromSellAnimal").equals("fromSellAnimal")){
                category.post(new Runnable() {
                    @Override
                    public void run() {
                        category.setSelection(getIndex(category, "पशू खरेदी विक्री"));
                    }
                });
            }
        }catch (Exception e){

        }








        shopsListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                selectedShop = adapterView.getSelectedItem().toString().trim();
                if (!selectedShop.equals(getResources().getString(R.string.please_select_shop))){


                    selectedShopPosition = i;
                    try {
                        shopHolder = shopListFromFirebase.get(selectedShopPosition-1);
                        Log.d("selectedShop", "onItemSelected: "+shopHolder.getShopName());
                        Log.d("selectedShop", "onItemSelected: "+shopHolder.getDocID());
                    }catch (Exception e){
                        Log.d("TAG", "onItemSelected: "+e.getLocalizedMessage());
                    }

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });







        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                // String selectedKey = categoryKeys[i];



                //   categorySelected=adapterView.getItemAtPosition(i).toString();

                categorySelected=categoryKeys[i];



                jamitTxtDistrict.setVisibility(View.GONE);
                jaminMoreHintText.setVisibility(View.GONE);



                if (categorySelected.equals("शेतमाल")){

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_shetmal));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);


                    setAllVisible();

                    //edTitle.setHint("आपल्या शेतमालचे नाव लिहा.");
                    //edDescription.setHint("शेत मालाची अधिक माहिती लिहा.");

                    //   setTextAccordingToShetmal();


                    setTextHints(
                            R.string.hint_product_name_shetmal,
                            R.string.hint_product_detail_shetmal,
                            R.string.hint_quantity_shetmal,
                            R.string.hint_discount
                    );


                }else if (categorySelected.equals("कृषी सेवा केंद्र - कीटकनाशक,खते")) {

                    if (userInfo.getIsPaidUser() != null){

                        try {
                            if (userInfo.getIsPaidUser().equals("false")) {
                                setAllVisible();
                                setTextAccordingToKhatDukan();

                            } else {



                                unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                                        R.layout.spinner_layout, getResources().getStringArray(R.array.units_khichadi));

                                unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                unit.setAdapter(unitsArrayAdapter);

                                setAllVisible();

                                setTextAccordingToPaidKhatDukan();


                            }
                        }catch (Exception e){
                            Log.d(TAG, "onItemSelected: "+e.getLocalizedMessage());
                        }

                    }else {
                        unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                                R.layout.spinner_layout, getResources().getStringArray(R.array.units_khichadi));

                        unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        unit.setAdapter(unitsArrayAdapter);

                        setAllVisible();

                        setTextAccordingToPaidKhatDukan();

                    }



                }else if (categorySelected.equals("रोपवाटीका")) {


                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_ropvatika));
                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();

                    setTextAccordingToRopvatika();

                    // set for ropvatika




                } else if (categorySelected.equals("सेंद्रीय/जैविक खते")) {
                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_khate));
                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();

                    setTextAccordingToKhate();



                } else if (categorySelected.equals("अवजारे व वाहने")) {


                    setAllVisible();


                    setTextAccordingToAvjareAndVahne();





                } else if (categorySelected.equals("भाडेतत्वावर सेवा")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_bhade_seva));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();


                    setHints(
                            R.string.hint_product_name_bhadetatva,
                            R.string.hint_product_detail_bhadetatva,
                            R.string.hint_quantity_bhadetatva
                    );

                    txtDiscountPer.setHint(getString(R.string.hint_discount_per_bhadetatva));

                    //   setTextAccordingToBhadeTatvavarSeva();

                } else if (categorySelected.equals("जमीन खरेदी विक्री")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_land));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);


                    setAllVisible();


                    setHints(
                            R.string.hint_product_name_jamin,
                            R.string.hint_product_detail_jamin,
                            R.string.hint_quantity_jamin
                    );

                    setTextAccordingToJaminKharedi();

                } else if (categorySelected.equals("पशू खरेदी विक्री")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, landUnits);
                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();


                    unitSelected = "noUnit";
                    //edMRP.setHint("दर");

                    unit.setVisibility(View.GONE);

                    setTextAccordingToPashuKharediVikri();


                    setHints(
                            R.string.hint_product_name_pashu,
                            R.string.hint_product_detail_pashu,
                            R.string.hint_quantity_pashu
                    );

                } else if (categorySelected.equals("बी-बियाणे खरेदी विक्री")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_bibiyane));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();

                    //   setTextAccordingToBiBiyane();
                    setHints(
                            R.string.hint_product_name_bibiyane,
                            R.string.hint_product_detail_bibiyane,
                            R.string.hint_quantity_bibiyane
                    );
                } else if (categorySelected.equals("शेतीपूरक व्यवसाय")) {

                    setAllVisible();

                    setTextAccordingToShetiPurakVyavsay();

                    setHints(
                            R.string.hint_product_name_sheti_purak,
                            R.string.hint_product_detail_sheti_purak,
                            R.string.hint_quantity_sheti_purak
                    );

                } else if (categorySelected.equals("कृषी पर्यटन केंद्र")) {
                    setAllVisible();

                    setHints(
                            R.string.hint_product_name_krushi_paryatan,
                            R.string.hint_product_detail_krushi_paryatan,
                            R.string.hint_quantity_krushi_paryatan
                    );

                    setTextAccordingToKrushiParyatanKendra();
                } else if (categorySelected.equals("मजूर/कामगार/चिटबाॅय")) {
                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_kamgar_majur));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToMajurKamgarChitboy();

                    setHints(
                            R.string.hint_product_name_kamgar,
                            R.string.hint_product_detail_kamgar,
                            R.string.hint_quantity_kamgar
                    );


                } else if (categorySelected.equals("प्लंबर/वायरमन")) {
                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_plumber_wireman));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToPlamberWireman();
                    setHints(
                            R.string.hint_product_name_plamber,
                            R.string.hint_product_detail_plamber,
                            R.string.hint_quantity_plamber
                    );


                } else if (categorySelected.equals("पशू चिकित्सक")) {


                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_janavar_doctor));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToPashuChikitsak();

                    setHints(
                            R.string.hint_product_name_chikitsak,
                            R.string.hint_product_detail_chikitsak,
                            R.string.hint_quantity_chikitsak
                    );

                } else if (categorySelected.equals("पोल्ट्री फार्म")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_porty_farm));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToPortyFarm();


                    setHints(
                            R.string.hint_product_name_porty_farm,
                            R.string.hint_product_detail_porty_farm,
                            R.string.hint_quantity_porty_farm
                    );


                } else if (categorySelected.equals("शेळी/मेंढीपालन")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_goat_farm));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();



                    setTextAccordingToGoatFarm();

                } else if (categorySelected.equals("दुग्धव्यवसाय")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_dudh));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToDughthalay();




                } else if (categorySelected.equals("शेतीविषयक सेवा")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_sheti_seva));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToShetiVishayakSeva();

                } else if (categorySelected.equals("कृषी प्रक्रीया उद्योग")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_krushi_udog));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToKrushiPrakriyaUdyog();

                } else if (categorySelected.equals("इतर व्यवसाय")) {

                    unitsArrayAdapter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                            R.layout.spinner_layout, getResources().getStringArray(R.array.units_itar_vyavsay));

                    unitsArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    unit.setAdapter(unitsArrayAdapter);

                    setAllVisible();
                    setTextAccordingToItarVyavsay();

                }


            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        unit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @SuppressLint("StringFormatInvalid")
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                unitSelected = adapterView.getItemAtPosition(i).toString();

                String mrpHint = "";
                String discountedHint = "";

                if (categorySelected.equals("रोपवाटीका")) {
                    mrpHint = getString(R.string.hint_ropvatika_mrp, unitSelected);
                    discountedHint = getString(R.string.hint_ropvatika_discount, unitSelected);

                } else if (categorySelected.equals("शेतमाल")) {
                    mrpHint = getString(R.string.hint_mrp_per_unit, unitSelected);
                    discountedHint = getString(R.string.hint_discounted_mrp_per_unit, unitSelected);

                } else if (categorySelected.equals("भाडेतत्वावर सेवा")) {
                    mrpHint = getString(R.string.hint_mrp_bhadetav, unitSelected);
                    discountedHint = getString(R.string.hint_discounted_mrp_bhadetav, unitSelected);

                } else if (categorySelected.equals("मजूर/कामगार/चिटबाॅय")) {
                    mrpHint = getResources().getString(R.string.hint_mrp_kamgar, unitSelected);

                } else if (categorySelected.equals("प्लंबर/वायरमन") || categorySelected.equals("पशू चिकित्सक")) {
                    mrpHint = getString(R.string.hint_mrp_wireman_chikitsak, unitSelected);

                } else {
                    mrpHint = getString(R.string.hint_mrp_per_unit, unitSelected);
                    discountedHint = getString(R.string.hint_discounted_mrp_per_unit, unitSelected);
                }

                txtMrp.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" + mrpHint));
                if (!discountedHint.isEmpty()) {
                    txtDiscountedMrp.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" + discountedHint));
                } else {
                    txtDiscountedMrp.setHint(""); // or keep previous, or hide
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) { }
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
                ImagePicker.with(UploadProductServiceActivity.this)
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

                if (!categorySelected.equals("उत्पादन किंवा सेवेचा प्रकार निवडा.")){
                    check();
                }else {

                    Toast.makeText(UploadProductServiceActivity.this,"कृपया उत्पादन किंवा सेवेचा प्रकार निवडा.",Toast.LENGTH_SHORT).show();
                }


            }
        });

        edDiscountedMRP.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                try {
                    float originalPrice =  Integer.parseInt(edMRP.getText().toString().replace(",",""));
                    float discountPrice = Integer.parseInt(charSequence.toString().replace(",",""));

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

                edDiscountedMRP.removeTextChangedListener(this);

                try {
                    String originalString = editable.toString();

                    Long longval;
                    if (originalString.contains(",")) {
                        originalString = originalString.replaceAll(",", "");
                    }
                    longval = Long.parseLong(originalString);

                    DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.US);
                    formatter.applyPattern("#,###,###,###");
                    String formattedString = formatter.format(longval);

                    //setting text after format to EditText
                    edDiscountedMRP.setText(formattedString);
                    edDiscountedMRP.setSelection(edDiscountedMRP.getText().length());
                } catch (NumberFormatException nfe) {
                    nfe.printStackTrace();
                }

                edDiscountedMRP.addTextChangedListener(this);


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
                edMRP.removeTextChangedListener(this);

                try {
                    String originalString = editable.toString();
                    if (originalString.contains(",")) {
                        originalString = originalString.replaceAll(",", "");
                    }

                    long longval = Long.parseLong(originalString);
                    DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.US);
                    formatter.applyPattern("#,###,###,###");
                    edMRP.setText(formatter.format(longval));
                    edMRP.setSelection(edMRP.getText().length());

                } catch (NumberFormatException nfe) {
                    nfe.printStackTrace();
                }

                edMRP.addTextChangedListener(this);

                edDiscountPer.setText("0%");
                edDiscountedMRP.setText("");

                String mrpHint = "";
                String discountedHint = "";

                switch (categorySelected) {
                    case "रोपवाटीका":
                        mrpHint = getString(R.string.hint_mrp_ropvatika, unitSelected);
                        discountedHint = getString(R.string.hint_discounted_ropvatika, unitSelected);
                        break;

                    case "अवजारे व वाहने":
                    case "शेतीपूरक व्यवसाय":
                        mrpHint = getString(R.string.hint_mrp_direct);
                        discountedHint = getString(R.string.hint_discounted_direct);
                        break;

                    case "कृषी पर्यटन केंद्र":
                        mrpHint = getString(R.string.hint_mrp_krushi_tourism);
                        discountedHint = getString(R.string.hint_discounted_krushi_tourism);
                        break;

                    case "पशू खरेदी विक्री":
                        mrpHint = getString(R.string.hint_mrp_animal_selling);
                        discountedHint = getString(R.string.hint_discounted_animal_selling);
                        break;

                    case "शेतमाल":
                        mrpHint = getString(R.string.hint_mrp_per_unit, unitSelected);
                        discountedHint = getString(R.string.hint_discounted_per_unit, unitSelected);
                        break;

                    case "भाडेतत्वावर सेवा":
                        mrpHint = getString(R.string.hint_mrp_per_unit_charge, unitSelected);
                        discountedHint = getString(R.string.hint_discounted_per_unit_charge, unitSelected);
                        break;

                    case "मजूर/कामगार/चिटबाॅय":
                    case "प्लंबर/वायरमन":
                    case "पशू चिकित्सक":
                        mrpHint = getString(R.string.hint_mrp_per_unit_charge, unitSelected);
                        break;

                    default:
                        mrpHint = getString(R.string.hint_mrp_per_unit, unitSelected);
                        discountedHint = getString(R.string.hint_discounted_per_unit, unitSelected);
                        break;
                }

                txtMrp.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + mrpHint));
                if (!discountedHint.isEmpty()) {
                    txtDiscountedMrp.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + discountedHint));
                } else {
                    txtDiscountedMrp.setHint("");
                }
            }


        });

    }

    String TAG = "UploadProductServiceTAG";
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


    private void setTextAccordingToItarVyavsay() {
        setHints(
                R.string.hint_product_name_itar,
                R.string.hint_product_detail_itar,
                R.string.hint_quantity_itar
        );
        txtMrp.setHint(getString(R.string.hint_mrp_itar));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_itar));
        txtQuantity.setVisibility(View.INVISIBLE);

    }

    private void setTextAccordingToKrushiPrakriyaUdyog() {
        setHints(
                R.string.hint_product_name_krushi_udyog,
                R.string.hint_product_detail_krushi_udyog,
                R.string.hint_quantity_krushi_udyog
        );
        txtMrp.setHint(getString(R.string.hint_mrp_krushi_udyog));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_krushi_udyog));

    }

    private void setTextAccordingToShetiVishayakSeva() {
        setHints(
                R.string.hint_product_name_sheti_seva,
                R.string.hint_product_detail_sheti_seva,
                R.string.hint_quantity_sheti_seva
        );

        txtMrp.setHint(getString(R.string.hint_mrp_sheti_seva));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_sheti_seva));

    }

    private void setTextAccordingToDughthalay() {
        setHints(
                R.string.hint_product_name_dugdh,
                R.string.hint_product_detail_dugdh,
                R.string.hint_quantity_dugdh
        );

        txtMrp.setHint(getString(R.string.hint_mrp_dugdh));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_dugdh));

    }

    private void setTextAccordingToGoatFarm() {

        setHints(
                R.string.hint_product_name_goat_farm,
                R.string.hint_product_detail_goat_farm,
                R.string.hint_quantity_goat_farm
        );

        txtMrp.setHint(getString(R.string.hint_mrp_goat_farm));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_goat_farm));
    }

    private void setTextAccordingToPashuChikitsak() {
        txtMrp.setHint(getString(R.string.hint_mrp_pashu_chikitsak));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_pashu_chikitsak));

        txtQuantity.setVisibility(View.INVISIBLE);

    }

    private void setTextAccordingToPortyFarm() {
        txtMrp.setHint(getString(R.string.hint_mrp_porty_farm));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_porty_farm));
    }

    private void setTextAccordingToPlamberWireman() {

        txtMrp.setHint(getString(R.string.hint_mrp_plamber));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_plamber));

        txtQuantity.setVisibility(View.INVISIBLE);

    }

    private void setTextAccordingToMajurKamgarChitboy() {
        txtMrp.setHint(getString(R.string.hint_mrp_kamgar));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_kamgar));
    }
    UserInfo userInfo;
    private void getCurrentUserInfo() {

        progressDialog.show();

        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID",FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);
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


                    try {
                        if (productHolder.getContactPersonName() != null){
                            Log.d("LLLLAAAAAAPPPPPP", "onSuccess: in "+productHolder.getContactPersonName());
                            if (productHolder.getContactPersonName().equals("")){
                                edName.setText(userInfo.getUserName());
                                edMoNumber.setText(userInfo.getUserContact());
                            }
                        }else{
                            Log.d("LLLLAAAAAAPPPPPP", "onSuccess: out "+productHolder.getContactPersonName());
                            edName.setText(userInfo.getUserName());
                            edMoNumber.setText(userInfo.getUserContact());
                        }
                        progressDialog.dismiss();


                    }catch (Exception e){
                        Log.d("ChetanALLLOAP", "onSuccess: out "+e.getLocalizedMessage());
                        edName.setText(userInfo.getUserName());
                        edMoNumber.setText(userInfo.getUserContact());
                        progressDialog.dismiss();
                    }



                }

            }
        });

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
    protected void onPause() {
        super.onPause();
        unregisterNetwork();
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

                shopNamesForList.add(getString(R.string.please_select_shop));

                for (DocumentSnapshot documentSnapshot  : queryDocumentSnapshots.getDocuments()){
                    ShopHolder shopHolder = documentSnapshot.toObject(ShopHolder.class);
                    shopHolder.setDocID(documentSnapshot.getId());
                    shopListFromFirebase.add(shopHolder);
                    shopNamesForList.add(shopHolder.getShopName());
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        shopsAdepter = new ArrayAdapter<>(UploadProductServiceActivity.this,
                                R.layout.spinner_layout, shopNamesForList);
                        shopsAdepter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        shopsListSpinner.setAdapter(shopsAdepter);


                        shopsListSpinner.post(new Runnable() {
                            @Override
                            public void run() {

                                try {
                                    if (action.equals("comingForEdit")){
                                        if (productHolder.getShopID() != null){
                                            shopsListSpinner.setSelection( shopsAdepter.getPosition(productHolder.getShopName()));
                                        }
                                    }

                                }catch (Exception e){
                                }
                            }
                        });

                    }
                });


            }
        });



    }



    private void setAllVisible() {
        productNameTitle.setVisibility(View.VISIBLE);
        edTitle.setVisibility(View.VISIBLE);
        productDetailTxt.setVisibility(View.VISIBLE);
        edDescription.setVisibility(View.VISIBLE);

        txtQuantity.setVisibility(View.VISIBLE);

        edQuantity.setVisibility(View.VISIBLE);
        unit.setVisibility(View.VISIBLE);
        txtMrp.setVisibility(View.VISIBLE);
        edMRP.setVisibility(View.VISIBLE);
        txtDiscountedMrp.setVisibility(View.VISIBLE);
        edDiscountedMRP.setVisibility(View.VISIBLE);

        txtDiscountPer.setVisibility(View.VISIBLE);

        edDiscountPer.setVisibility(View.VISIBLE);/*
        txtDistrict.setVisibility(View.VISIBLE);
        txtTaluka.setVisibility(View.VISIBLE);
        txtVillage.setVisibility(View.VISIBLE);*/

    }

    private void setTextAccordingToKrushiParyatanKendra() {
        txtMrp.setHint(getString(R.string.hint_mrp_majur));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_majur));
        jaminMoreHintText.setVisibility(View.VISIBLE);

    }

    private void setTextAccordingToShetiPurakVyavsay() {

        txtMrp.setHint(getString(R.string.hint_mrp_sheti_purak));
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_sheti_purak));

    }


    private void setTextAccordingToAvjareAndVahne() {
        setHints(
                R.string.hint_product_name_avjare,
                R.string.hint_product_detail_avjare,
                R.string.hint_quantity_avjare
        );

        unit.setVisibility(View.GONE);

        txtMrp.setHint(Html.fromHtml(getString(R.string.hint_mrp_direct)));
        txtDiscountedMrp.setHint(Html.fromHtml(getString(R.string.hint_discounted_direct)));
    }


    private void setTextAccordingToKhate() {

        setHints(
                R.string.hint_product_name_khate,
                R.string.hint_product_detail_khate,
                R.string.hint_quantity_khate
        );

    }

    private void setHints(int nameResId, int detailResId, int quantityResId) {
        // Required field for Product Name
        if (nameResId != -1) {
            String nameHint = getString(nameResId);
            productNameTitle.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + nameHint));
        }

        // Required field for Description
        if (detailResId != -1) {
            String detailHint = getString(detailResId);
            productDetailTxt.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + detailHint));
        }

        // Required field for Quantity (if visible)
        if (quantityResId != -1) {
            String quantityHint = getString(quantityResId);
            txtQuantity.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + quantityHint));
        }
    }



    private void setTextAccordingToRopvatika() {


        setHints(
                R.string.hint_product_name_ropvatika,
                R.string.hint_product_detail_ropvatika,
                R.string.hint_quantity_ropvatika
        );


    }

    private void setTextAccordingToPaidKhatDukan() {
        productNameTitle.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" +getResources(). getString(R.string.hint_product_name_paid_khat)));
        productDetailTxt.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" + getResources().getString(R.string.hint_product_detail_paid_khat)));
        txtQuantity.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" + getResources().getString(R.string.hint_quantity_paid_khat)));
    }

    private void setTextAccordingToKhatDukan() {
        productNameTitle.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + getString(R.string.hint_shop_name_khat)));
        productDetailTxt.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font> " + getString(R.string.hint_services_products_khat)));

        txtQuantity.setVisibility(View.GONE);
        edQuantity.setVisibility(View.GONE);
        txtDiscountedMrp.setVisibility(View.GONE);
        txtDiscountPer.setVisibility(View.GONE);
        edDiscountPer.setVisibility(View.GONE);
        edDiscountedMRP.setVisibility(View.GONE);
        txtMrp.setVisibility(View.GONE);
        unit.setVisibility(View.GONE);
        edMRP.setVisibility(View.GONE);
    }


    private void setTextAccordingToPashuKharediVikri() {
        txtDiscountedMrp.setHint(getString(R.string.hint_discounted_mrp_pashu));
        txtMrp.setHint(getString(R.string.hint_mrp_pashu));
        txtDiscountPer.setHint(getString(R.string.hint_discount_per_pashu));
    }


    @SuppressLint("SetTextI18n")
    private void setDataToFields() {


        category.post(new Runnable() {
            @Override
            public void run() {

                String savedMarathiCategory = productHolder.getCategory(); // e.g., "शेती निगडीत व्यवसाय"

                int index = 0;
                for (int i = 0; i < categoryKeys.length; i++) {
                    if (categoryKeys[i].equalsIgnoreCase(savedMarathiCategory)) {
                        index = i;
                        break;
                    }
                }
                Log.d(TAG, "savedMarathiCategory: "+savedMarathiCategory+ " "+ index);
                category.setSelection(index); // This works even if current UI language is English



                if (productHolder.getContactPersonName() != null){
                    if (!productHolder.getContactPersonName().equals("")){
                        edName.setText(productHolder.getContactPersonName());
                        edMoNumber.setText(productHolder.getContactPersonNumber());
                    }
                }


                if(productHolder.getUnit() != null){
                    new java.util.Timer().schedule(
                            new java.util.TimerTask() {
                                @Override
                                public void run() {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (unitsArrayAdapter != null){
                                                unit.setSelection(unitsArrayAdapter.getPosition(productHolder.getUnit()));
                                            }

                                        }
                                    });
                                }
                            }, 1000);
                }

            }
        });




        edTitle.setText(productHolder.getTitle());
        edDescription.setText(productHolder.getDescription().replace("\\n", "\n"));
        edQuantity.setText(productHolder.getQuantity());
        edMRP.setText(productHolder.getPrice());
        edDiscountedMRP.setText(productHolder.getDiscountPrice());
        edDiscountPer.setText(productHolder.getDiscount()+"%");
        Glide.with(UploadProductServiceActivity.this).load(productHolder.getImage()).into(imgProduct);

    }

    private int getIndex(Spinner spinner, String myString){
        for (int i=0;i<spinner.getCount();i++){
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(myString)){
                return i;
            }
        }

        return 0;
    }


    private void setTextAccordingToJaminKharedi() {
        jamitTxtDistrict.setVisibility(View.VISIBLE);
        jaminMoreHintText.setVisibility(View.VISIBLE);

        txtDiscountPer.setHint(getString(R.string.hint_discount_per_jamin));

    }

    private void setTextAccordingToBhadeTatvavarSeva() {

        productNameTitle.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>कोणते यंत्र/वाहन भाडेतत्वावर देता ते लिहा (उदा. जेसीबी,ट्रॅक्टर,रोटर)"));


        productDetailTxt.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>आपल्या सेवेबाबत अधिक माहिती लिहा."));


        txtQuantity.setHint("किती यंत्रे/वाहने आहे ते लिहा");





        txtDiscountPer.setHint("डिस्काउंट टक्केवारीत");


    }


    private void setTextHints(int nameResId, int detailResId, int quantityResId, int discountResId) {
        productNameTitle.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" + getString(nameResId)));
        productDetailTxt.setHint(getString(detailResId));
        txtQuantity.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>" + getString(quantityResId)));
        txtDiscountPer.setHint(getString(discountResId));
    }

  /*
    private void setTextAccordingToShetmal() {

        productNameTitle.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>शेतमालाचे नाव लिहा"));

        productDetailTxt.setHint("शेतमालाची अधिक माहिती लिहा");

        txtQuantity.setHint(Html.fromHtml("<font color = \"#c40000\"><b>*</b></font>किती प्रमानात उपलब्ध "));



        txtDiscountPer.setHint("डिस्काउंट टक्केवारीत");

    }*/

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == mRequestCode && resultCode == RESULT_OK){

            latitude = String.valueOf(data.getDoubleExtra("latitude",0.00));
            longitude = String.valueOf(data.getDoubleExtra("longitude",0.00));

            locationCord.setText(Html.fromHtml("अक्षांश: "+latitude+",\n\nरेखांश: "+longitude));

            Log.d("TAGASS", "onActivityResult:latitude : "+latitude + " longitude: "+longitude);
        }else if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 1121){

                filePathUri =  data.getData();
                if (filePathUri != null){
                    Glide.with(imgProduct.getContext()).load(filePathUri).into(imgProduct);
                }
            }

        }
    }

    private void check() {


        if (categorySelected.equals("कृषी पर्यटन केंद्र")){

            if (edTitle.getText().toString().isEmpty()) {
                edTitle.setError(productNameTitle.getHint().toString());

            } else if (edDescription.getText().toString().isEmpty()) {
                edDescription.setError(productDetailTxt.getHint().toString()+" लिहा.");
            }else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }

        }else if (categorySelected.equals("शेतमाल")){

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();

            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            }else if (edQuantity.getText().toString().isEmpty()) {

                edQuantity.setError(edQuantity.getHint().toString());
                edQuantity.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }

        }else if (categorySelected.equals("भाडेतत्वावर सेवा")){
            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, "भाडे कशानुसार घेता.?(तास/गुंठा/एकर/दिवस) निवडा.!", Toast.LENGTH_SHORT).show();
            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edDescription.getText().toString().isEmpty()) {

                edDescription.setError(edDescription.getHint().toString());
                edDescription.requestFocus();

            }  else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }
        }else if (categorySelected.equals("अवजारे व वाहने")){

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            }else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }

        }else if (categorySelected.equals("जमीन खरेदी विक्री")){

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edQuantity.getText().toString().isEmpty()) {

                edQuantity.setError(edQuantity.getHint().toString());
                edQuantity.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();
            }
        }else if (categorySelected.equals("बी-बियाणे खरेदी विक्री")){

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edQuantity.getText().toString().isEmpty()) {

                edQuantity.setError(edQuantity.getHint().toString());
                edQuantity.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }

        }else if (categorySelected.equals("शेतीपूरक व्यवसाय")){

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edDescription.getText().toString().isEmpty()) {

                edDescription.setError(edDescription.getHint().toString());
                edDescription.requestFocus();

            } else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }

        }else if (categorySelected.equals("रोपवाटीका")){

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edDescription.getText().toString().isEmpty()) {

                edDescription.setError(edDescription.getHint().toString());
                edDescription.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();
            }

        }else if (categorySelected.equals("प्लंबर/वायरमन") || categorySelected.equals("पशू चिकित्सक") || categorySelected.equals("शेतीविषयक सेवा") || categorySelected.equals("कृषी प्रक्रीया उद्योग") || categorySelected.equals("इतर व्यवसाय")){
            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edDescription.getText().toString().isEmpty()) {

                edDescription.setError(edDescription.getHint().toString());
                edDescription.requestFocus();

            }else if (unit.getSelectedItemPosition() == 0 ){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

                unit.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();

            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();
            }
        }else {

            Toast.makeText(this, "came here", Toast.LENGTH_SHORT).show();

            if (categorySelected.equals("select")){
                Toast.makeText(this, getString(R.string.error_select_category), Toast.LENGTH_SHORT).show();
            } else if (edTitle.getText().toString().isEmpty()) {

                edTitle.setError(edTitle.getHint().toString());
                edTitle.requestFocus();

            } else if (edDescription.getText().toString().isEmpty()) {

                edDescription.setError(edDescription.getHint().toString());
                edDescription.requestFocus();

            }else if (unitSelected.equals("युनिट") || unitSelected.equals("Unit")){
                Toast.makeText(this, getString(R.string.error_select_unit), Toast.LENGTH_SHORT).show();

            }else if (edQuantity.getText().toString().isEmpty()) {

                edQuantity.setError(edQuantity.getHint().toString());
                edQuantity.requestFocus();

            } else if (edMRP.getText().toString().isEmpty()) {

                edMRP.setError(edMRP.getHint().toString());
                edMRP.requestFocus();


            } else if (edDiscountedMRP.getText().toString().isEmpty()) {

                edDiscountedMRP.setError(edDiscountedMRP.getHint().toString());
                edDiscountedMRP.requestFocus();

            } else if (edDiscountPer.getText().toString().isEmpty()) {

                edDiscountPer.setError(edDiscountPer.getHint().toString());
                edDiscountPer.requestFocus();

            }else if (Integer.parseInt(edMRP.getText().toString().replace(",","")) < Integer.parseInt(edDiscountedMRP.getText().toString().replace(",",""))){
                Toast.makeText(this, getString(R.string.error_mrp_gt_discount), Toast.LENGTH_SHORT).show();
            }else if (filePathUri == null){
                Toast.makeText(this, getString(R.string.error_upload_photo), Toast.LENGTH_SHORT).show();

            }else {
                spliteKeyword();

            }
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
        uploadData();
        Log.d("AAASASSA", "spliteKeyword: "+stringList);
    }

    private void uploadData() {


        Log.d("TAG", "uploadDataCHETANTEST14June: "+userInfo.getIsPaidUser());

        if (userInfo.getIsPaidUser() != null){
            if (userInfo.getIsPaidUser().equals("true") ){
                if (selectedShop.equals(getResources().getString(R.string.please_select_shop))){
                    Toast.makeText(this, getString(R.string.error_select_shop), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }


        selectedDistrict = districtSpinner.getSelectedItem().toString();
        selectedTaluka = talukaSpinner.getSelectedItem().toString();
        selectedVillage = villageSpinner.getSelectedItem().toString();
        selectedState = stateSpinner.getSelectedItem().toString();

        if (stateSpinner.getSelectedItemPosition() == 0){
            Toast.makeText(this, getResources().getString(R.string.error_select_state), Toast.LENGTH_SHORT).show();
        }else if (districtSpinner.getSelectedItemPosition() == 0){
            Toast.makeText(this, getResources().getString(R.string.error_select_district), Toast.LENGTH_SHORT).show();
        }else if (talukaSpinner.getSelectedItemPosition() == 0){
            Toast.makeText(this, getResources().getString(R.string.error_select_taluka), Toast.LENGTH_SHORT).show();
        }else if (villageSpinner.getSelectedItemPosition() == 0){
            Toast.makeText(this, getResources().getString(R.string.error_select_village), Toast.LENGTH_SHORT).show();

        }else if (edName.getText().toString().isEmpty()){

            edName.requestFocus();
            edName.setError(getString(R.string.error_enter_name));


        }else if (edMoNumber.getText().toString().isEmpty()){

            edMoNumber.requestFocus();
            edMoNumber.setError(getString(R.string.error_enter_mobile));

        }else if (edMoNumber.getText().toString().length()!=10){

            edMoNumber.requestFocus();
            edMoNumber.setError(getString(R.string.error_invalid_mobile));
        }else {
            Log.d("AASSS", "uploadData: "+selectedDistrict+" "+selectedTaluka+" "+selectedVillage);

            progressDialog.show();
            per.setVisibility(View.VISIBLE);
            edDiscountPer.setText(edDiscountPer.getText().toString().replace("%",""));

            if (action != null){
                if (action.equals("comingForEdit")){
                    updateExistingData();
                }
            }else {
                uploadImage();
            }
        }



    }

    private void updateExistingData() {


        HashMap<String,Object> hashMap = new HashMap<>();
        if (categorySelected.equals("सेंद्रीय/जैविक खते")){
            hashMap.put("category","खते");
        }else if (categorySelected.equals("कृषी सेवा केंद्र - कीटकनाशक,खते")){
            hashMap.put("category","खत दुकान / कृषी सेवा केंद्र");
        }else {
            hashMap.put("category",categorySelected);
        }

        hashMap.put("date",new Timestamp(new Date()));

        String text = edDescription.getText().toString();
        text = text.replace("\n", "\\n");

        hashMap.put("description",text);

        if (!edDiscountPer.getText().toString().isEmpty()){
            hashMap.put("discount",Integer.parseInt(edDiscountPer.getText().toString()));
        }else{
            hashMap.put("discount",0);
        }


        if (!edDiscountedMRP.getText().toString().isEmpty()){
            hashMap.put("nextPrice",Integer.parseInt(edDiscountedMRP.getText().toString().replace(",","")));
        }else {
            hashMap.put("nextPrice",0);
        }

        hashMap.put("contactPersonName",edName.getText().toString());
        hashMap.put("contactPersonNumber",edMoNumber.getText().toString());


        hashMap.put("discountPrice",edDiscountedMRP.getText().toString());


        hashMap.put("price",edMRP.getText().toString());
        hashMap.put("quantity",edQuantity.getText().toString());
        hashMap.put("title",edTitle.getText().toString());
        hashMap.put("unit",unitSelected);
        hashMap.put("keywords",stringList);
        hashMap.put("visibility","yes");


        hashMap.put("latitude",latitude);
        hashMap.put("longitude",longitude);
        hashMap.put("tahsil",selectedTaluka);
        hashMap.put("village",selectedVillage);
        hashMap.put("district",selectedDistrict);
        hashMap.put("state",selectedState);

        CollectionReference firestore  = FirebaseFirestore.getInstance().collection("ECommerce");

        firestore.document(productHolder.getDocId()).update(hashMap).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                progressDialog.dismiss();

                onBackPressed();
                finish();
            }
        });

    }

    private void uploadImage() {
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

                        HashMap<String,Object> hashMap = new HashMap<>();

                        if (categorySelected.equals("सेंद्रीय/जैविक खते")){
                            hashMap.put("category","खते");
                        }else if (categorySelected.equals("कृषी सेवा केंद्र - कीटकनाशक,खते")){
                            hashMap.put("category","खत दुकान / कृषी सेवा केंद्र");
                        }else {
                            hashMap.put("category",categorySelected);
                        }

                        hashMap.put("date",new Timestamp(new Date()));

                        //hashMap.put("description",edDescription.getText().toString());


                        String text = edDescription.getText().toString();
                        text = text.replace("\n", "\\n");
                        hashMap.put("description",text);


                        if (!edDiscountPer.getText().toString().isEmpty()){
                            hashMap.put("discount",Integer.parseInt(edDiscountPer.getText().toString()));
                        }else{
                            hashMap.put("discount",0);
                        }


                        if (edDiscountedMRP.getText().toString().isEmpty()){
                            hashMap.put("nextPrice",0);
                        }else {
                            hashMap.put("nextPrice",Integer.parseInt(edDiscountedMRP.getText().toString().replace(",","")));
                        }

                        hashMap.put("contactPersonName",edName.getText().toString());
                        hashMap.put("contactPersonNumber",edMoNumber.getText().toString());

                        hashMap.put("discountPrice",edDiscountedMRP.getText().toString());
                        hashMap.put("image",imgUri);
                        hashMap.put("ownerId", FirebaseAuth.getInstance().getCurrentUser().getUid());
                        hashMap.put("price",edMRP.getText().toString());
                        hashMap.put("quantity",edQuantity.getText().toString());
                        hashMap.put("title",edTitle.getText().toString());
                        hashMap.put("unit",unitSelected);
                        hashMap.put("keywords",stringList);
                        hashMap.put("visibility","yes");


                        hashMap.put("latitude",latitude);
                        hashMap.put("longitude",longitude);

                        hashMap.put("tahsil",selectedTaluka);
                        hashMap.put("village",selectedVillage);
                        hashMap.put("district",selectedDistrict);
                        hashMap.put("state",selectedState);

                        hashMap.put("pinCode",pinCode);



                        if (userInfo.getIsPaidUser() != null){
                            if (userInfo.getIsPaidUser().equals("true")){
                                hashMap.put("shopID",shopHolder.getDocID());
                                hashMap.put("shopName",shopHolder.getShopName());

                                if (shopHolder.getCategorySelected().equals(categorySelected)){
                                    hashMap.put("verified",true);
                                }else {
                                    hashMap.put("verified",false);
                                }

                            }
                        }


                        // Calculate the geohash precision based on a hypothetical target area size
                        double targetAreaSizeKm2 = 5.0; // Example target area size, you can modify this based on actual requirements
                        int desiredPrecision;
                        if (targetAreaSizeKm2 > 500) {
                            desiredPrecision = 3;
                        } else if (targetAreaSizeKm2 > 50) {
                            desiredPrecision = 5;
                        } else if (targetAreaSizeKm2 > 1) {
                            desiredPrecision = 7;
                        } else {
                            desiredPrecision = 9;
                        }

                        // Get geohash string with the calculated precision
                        String geohash = GeoHash.geoHashStringWithCharacterPrecision(Double.parseDouble(latitude), Double.parseDouble(longitude), desiredPrecision);

                        hashMap.put("geohash",geohash);




                        CollectionReference firestore  = FirebaseFirestore.getInstance().collection("ECommerce");

                        GeoFire geoFire = new GeoFire(firestore);

                        firestore.add(hashMap).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override
                            public void onSuccess(DocumentReference documentReference) {
                                progressDialog.dismiss();
                                geoFire.setLocation(documentReference.getId(),Double.parseDouble(latitude),Double.parseDouble(longitude));

                                onBackPressed();
                                finish();
                            }
                        });

                    }
                });
                progressDialog.dismiss();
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

        uCrop.start(UploadProductServiceActivity.this);
    }

    @Override
    public void onBackPressed() {

        if(isTaskRoot()){
            startActivity(new Intent(UploadProductServiceActivity.this, SplashActivity.class));
            // using finish() is optional, use it if you do not want to keep currentActivity in stack
            finish();
        }else{
            super.onBackPressed();
        }

    }

}
