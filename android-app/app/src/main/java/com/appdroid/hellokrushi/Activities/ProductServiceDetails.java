package com.appdroid.hellokrushi.Activities;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.appdroid.hellokrushi.ECommers.Holders.LeadHolder;
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.ECommers.ShopDetails;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.room.ProductHolderForRoom;
import com.appdroid.hellokrushi.room.UserPostsRoomDatabase;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.net.URLEncoder;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import io.branch.indexing.BranchUniversalObject;
import io.branch.referral.util.LinkProperties;

public class ProductServiceDetails extends AppCompatActivity {

    private static final String TAG = "ProductServiceDetailsTAG";
    ImageView productImage, back;

    CircleImageView profilePic, shopLogo;
    TextView perOff,productPacks,productTitle,mrp_price_in_detail,productPrice,productDetails,userName,contactNo,cityName, shopName, shopContactNo, shopCityName;

    ProductHolder productHolder;

    LinearLayout call, whatsapp, share, verifiedTag;
    TextView shopWhatsapp;
    RelativeLayout priceLayout;
    RelativeLayout profileLayout, shopLayout;
    UserInfo  userInfo;
    TextView distanceKm, availability, txtAvailability, txtPlace, place;
    String latitude,longitude;

    ShimmerFrameLayout shimmerFrameLayout;
    Dialog dialog;
    Button viewLocation;
    public final static double AVERAGE_RADIUS_OF_EARTH_KM = 6371;

    ImageView save;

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


    Button buyNowNewButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_product_service_details);

        save = findViewById(R.id.save);

        dialog = new Dialog(ProductServiceDetails.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.progress_dialog);

        shimmerFrameLayout = findViewById(R.id.profileShimmerEffect);

        SharedPreferences sharedPreferences  =getSharedPreferences("Location",MODE_PRIVATE);
        longitude = sharedPreferences.getString("longitude","");
        latitude = sharedPreferences.getString("latitude","");

        share = findViewById(R.id.share);
        viewLocation = findViewById(R.id.viewLocation);
        profileLayout = findViewById(R.id.profileLayout);
        shopLayout = findViewById(R.id.shopLayout);

        verifiedTag = findViewById(R.id.verifiedTag);
        productImage = findViewById(R.id.productImage);
        back = findViewById(R.id.img_back);
        perOff = findViewById(R.id.perOff);
        productPacks = findViewById(R.id.productPacks);
        productTitle = findViewById(R.id.productTitle);
        mrp_price_in_detail = findViewById(R.id.mrp_price_in_detail);
        productPrice = findViewById(R.id.productPrice);
        productDetails = findViewById(R.id.productDetails);
        profilePic = findViewById(R.id.profilePic);
        shopLogo = findViewById(R.id.shopLogo);
        distanceKm = findViewById(R.id.distanceKm);
        txtPlace = findViewById(R.id.txtPlace);
        place = findViewById(R.id.place);
        availability = findViewById(R.id.availability);
        txtAvailability = findViewById(R.id.txtAvailability);

        userName = findViewById(R.id.userName);
        contactNo = findViewById(R.id.contactNo);
        cityName = findViewById(R.id.cityName);

        shopName = findViewById(R.id.shopName);
        shopContactNo = findViewById(R.id.shopContact);
        shopCityName = findViewById(R.id.shopCityName);

        call = findViewById(R.id.call);
        whatsapp = findViewById(R.id.whatsapp);
        shopWhatsapp = findViewById(R.id.shopWhatsapp);
        priceLayout = findViewById(R.id.priceLayout);

        buyNowNewButton = findViewById(R.id.buyNowNewButton);


        if (getIntent().getAction() != null){
            if (getIntent().getAction().equals("fromLink")){

                Intent intent = getIntent();

                getProductInfoFromDocID(intent);
            }
        }else {
            productHolder = (ProductHolder) getIntent().getSerializableExtra("all");
            setData(productHolder);
            checkIsProductInCard(productHolder.getDocId());
            if (productHolder.getShopID() != null){
                getShopDetails();
            }else {
                buyNowNewButton.setVisibility(View.GONE);
            }

        }

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                generateShareLinkForWhatsApp(productHolder,"all");
            }
        });


        buyNowNewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBuyNowDialog();
            }
        });


        viewLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String strUri;

                try {
                    if (userInfo.getIsPaidUser().equals("true")){


                        if (shopHolder.getShopName() != null){
                            strUri = "http://maps.google.com/maps?q=loc:"
                                    + shopHolder.getLatitude() + ","
                                    + shopHolder.getLongitude() + " (" +shopHolder.getShopName()+ ")";
                        }else {
                            strUri = "http://maps.google.com/maps?q=loc:"
                                    + shopHolder.getLatitude() + ","
                                    + shopHolder.getLongitude() + " (" +productHolder.getTitle() + ")";
                        }

                    }else {

                        if (productHolder.getContactPersonName() != null){
                            strUri = "http://maps.google.com/maps?q=loc:" + productHolder.getLatitude() +
                                    "," + productHolder.getLongitude() +
                                    " (" +productHolder.getContactPersonName() + ")";
                        }else {
                            strUri = "http://maps.google.com/maps?q=loc:"
                                    + productHolder.getLatitude() + ","
                                    + productHolder.getLongitude() + " (" +productHolder.getTitle() + ")";
                        }


                    }
                }catch (Exception e){
                    if (productHolder.getContactPersonName() != null){
                        strUri = "http://maps.google.com/maps?q=loc:" + productHolder.getLatitude() +
                                "," + productHolder.getLongitude() +
                                " (" +productHolder.getContactPersonName() + ")";
                    }else {
                        strUri = "http://maps.google.com/maps?q=loc:"
                                + productHolder.getLatitude() + ","
                                + productHolder.getLongitude() + " (" +productHolder.getTitle() + ")";
                    }
                }



                try {
                    Intent intent = new Intent(android.content.Intent.ACTION_VIEW, Uri.parse(strUri));
                    intent.setClassName("com.google.android.apps.maps", "com.google.android.maps.MapsActivity");
                    startActivity(intent);
                }catch (Exception e){
                    Intent intent = new Intent(android.content.Intent.ACTION_VIEW, Uri.parse(strUri));
                    startActivity(intent);
                }


            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        shopWhatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    String url = "https://api.whatsapp.com/send?phone="+"+91"+ shopContactNo.getText().toString()
                            +"&text=" + URLEncoder.encode("नमस्कार, हॅलो कृषी या शेतीविषयक App वर आपली "
                            +"*"+productHolder.getTitle()+"*"+" ही जाहिरात पाहिली. कृपया अधिक माहिती द्या.", "UTF-8");
                    Intent i = new Intent(Intent.ACTION_VIEW);

                    i.setData(Uri.parse(url));
                    startActivity(i);

                } catch (Exception e){
                    Log.d("AAAAAASSSSSSSSS", "onClick: "+e.getLocalizedMessage());
                    e.printStackTrace();
                }

            }
        });

        whatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    String url = "https://api.whatsapp.com/send?phone="+ "+91"+contactNo.getText().toString()
                            +"&text=" + URLEncoder.encode("नमस्कार, हॅलो कृषी या शेतीविषयक App वर आपली "
                            +"*"+productHolder.getTitle()+"*"+" ही जाहिरात पाहिली. कृपया अधिक माहिती द्या.", "UTF-8");
                    Intent i = new Intent(Intent.ACTION_VIEW);

                    i.setData(Uri.parse(url));
                    startActivity(i);

                } catch (Exception e){
                    Log.d("AAAAAASSSSSSSSS", "onClick: "+e.getLocalizedMessage());
                    e.printStackTrace();
                }

            }
        });

        call.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                try {
                    if (userInfo.getIsPaidUser().equals("true")){

                        if (shopHolder.getContactNumber() != null){
                            Intent intent = new Intent(Intent.ACTION_DIAL);
                            intent.setData(Uri.parse("tel:"+shopHolder.getContactNumber()));
                            startActivity(intent);
                        }
                    }else {
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:"+userInfo.getUserContact()));
                        startActivity(intent);
                    }
                }catch (Exception e){
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:"+userInfo.getUserContact()));
                    startActivity(intent);
                }

                //  ganerateShareLinkForWhatsApp(productHolder);
            }
        });

        profileLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ProductServiceDetails.this, UserProfile.class);
                i.putExtra("UserId",userInfo.getUserID());
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }
        });

        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Thread  thread  = new Thread(new Runnable() {
                    @SuppressLint("LongLogTag")
                    @Override
                    public void run() {

                        boolean flag = UserPostsRoomDatabase.getInstance(ProductServiceDetails.this)
                                .postsDao()
                                .exists(productHolder.getDocId());

                        Log.d(TAG, "run: "+flag);


                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if (flag) {
                                    save.setImageDrawable(getResources().getDrawable(R.drawable.save_holo));
                                    deleteProductFromRoom(productHolder.getDocId());
                                } else {
                                    save.setImageDrawable(getResources().getDrawable(R.drawable.save_filled));
                                    ProductHolderForRoom productHolderForRoom = new ProductHolderForRoom();
                                    productHolderForRoom.setDocID(productHolder.getDocId());

                                    InsertTask insertTask = new InsertTask();
                                    insertTask.execute(productHolderForRoom);
                                    Toast.makeText(ProductServiceDetails.this, "Save", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                });
                thread.start();

            }
        });

        getCurrentUserInfo();



    }

    ShopHolder shopHolder;
    @SuppressLint("LongLogTag")
    private void getShopDetails() {

        Log.d(TAG, "getShopDetails: "+productHolder.getShopID());

        DocumentReference documentReference = FirebaseFirestore.getInstance().collection
                ("Shops").document(productHolder.getShopID());

        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                shopHolder = documentSnapshot.toObject(ShopHolder.class);
                shopHolder.setDocID(documentSnapshot.getId());

                Glide.with(getApplicationContext()).load(shopHolder.getShopLogo()).into(shopLogo);
                shopName.setText(shopHolder.getShopName());
                shopContactNo.setText(shopHolder.getContactNumber());
                shopCityName.setText(shopHolder.getLocation());
            }
        });

        shopLogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ProductServiceDetails.this, ShopDetails.class);
                i.setAction("usingDoc");
                i.putExtra("shopDocId",shopHolder.getDocID());
                startActivity(i);
            }
        });
    }

    UserInfo currentUserHolder;
    private void getCurrentUserInfo() {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo")
                .whereEqualTo("userID", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    currentUserHolder = documentSnapshot.toObject(UserInfo.class);
                    currentUserHolder.setDocID(documentSnapshot.getId());
                }
            }
        });

    }

    private void showBuyNowDialog() {
        Dialog buyNowDialog = new Dialog(this);
        buyNowDialog.setContentView(R.layout.dialog_buy_now);

        TextView dialogUserName = buyNowDialog.findViewById(R.id.dialogUserName);
        TextView dialogUserContact = buyNowDialog.findViewById(R.id.dialogUserContact);
        TextView dialogUserAddress = buyNowDialog.findViewById(R.id.dialogUserAddress);
        Button dialogSubmitButton = buyNowDialog.findViewById(R.id.dialogSubmitButton);
        Button dialogCancelButton = buyNowDialog.findViewById(R.id.dialogCancelButton);

        dialogUserName.setText(currentUserHolder.getUserName());
        dialogUserContact.setText(currentUserHolder.getUserContact());

        dialogUserAddress.setText(loadAddressFromPreferences());


        dialogSubmitButton.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("LongLogTag")
            @Override
            public void onClick(View v) {
                // Handle the submission process
                if (dialogUserName.getText().toString().isEmpty()) {
                    dialogUserName.setError(getString(R.string.name_is_required));
                    return;
                }

                if (dialogUserContact.getText().toString().isEmpty()) {
                    dialogUserContact.setError(getString(R.string.contact_number_is_required));
                    return;
                }

                if (dialogUserAddress.getText().toString().isEmpty()) {
                    dialogUserAddress.setError(getString(R.string.address_is_required));
                    return;
                }

                Log.d(TAG, "dialogUserAddress: "+productHolder.getOwnerId());

                LeadHolder leadHolder = new LeadHolder();
                leadHolder.setUserName(dialogUserName.getText().toString());
                leadHolder.setUserContact(dialogUserContact.getText().toString());
                leadHolder.setUserAddress(dialogUserAddress.getText().toString());
                leadHolder.setShopId(productHolder.getShopID());
                leadHolder.setOwnerId(productHolder.getOwnerId());
                leadHolder.setUserId(FirebaseAuth.getInstance().getUid());

                saveLeadToFirebase(leadHolder);
                saveAddressToPreferences(dialogUserAddress.getText().toString());
                buyNowDialog.dismiss();
            }
        });

        dialogCancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dismiss the dialog
                buyNowDialog.dismiss();
            }
        });

        buyNowDialog.show();
    }

    private void saveAddressToPreferences(String address) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserDetails", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("userAddress", address);
        editor.apply();
    }
    private String loadAddressFromPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences("UserDetails", MODE_PRIVATE);
        return sharedPreferences.getString("userAddress", ""); // Return an empty string if no address is found
    }


    private void saveLeadToFirebase(LeadHolder leadHolder) {
        // Get an instance of Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("userName",leadHolder.getUserName());
        hashMap.put("userContact","+91"+leadHolder.getUserContact());
        hashMap.put("userAddress",leadHolder.getUserAddress());
        hashMap.put("shopId",leadHolder.getShopId());
        hashMap.put("ownerId",leadHolder.getOwnerId());
        hashMap.put("userId",leadHolder.getUserId());
        hashMap.put("date",new Timestamp(new Date()));
        hashMap.put("productName",productHolder.getTitle());

        if (productHolder.getImage() != null){

            hashMap.put("productImage",productHolder.getImage());
        }else {

            hashMap.put("productImage",productHolder.getImages().get(0));
        }

        hashMap.put("productDocId",productHolder.getDocId());

   /*     db.collection("Shops")
                .document(productHolder.getShopID())
                .collection("LeadUsers")
                .add(hashMap)*/

        // Add a new document with a generated ID to a collection named "leads"
        db.collection("LeadUsers")
                .add(hashMap)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        // Handle success
                        Log.d("TAG", "DocumentSnapshot added with ID: " + documentReference.getId());
                        generateShareLinkLead(productHolder,leadHolder);
                        Toast.makeText(ProductServiceDetails.this, "Lead saved successfully", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle failure
                        Log.w("TAG", "Error adding document", e);
                        Toast.makeText(ProductServiceDetails.this, "Failed to save lead", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteProductFromRoom(String docID) {

        AsyncTask.execute(new Runnable() {
            @Override
            public void run() {
                // Insert Data
                UserPostsRoomDatabase.getInstance(ProductServiceDetails.this).postsDao()
                        .deleteProductFromRoom(docID);


                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(ProductServiceDetails.this, "Deleted.", Toast.LENGTH_SHORT).show();
                    }
                });



            }
        });


    }

    public class InsertTask extends AsyncTask<ProductHolderForRoom,Void,Void> {
        @Override
        protected Void doInBackground(ProductHolderForRoom... productHolderForRooms) {

            UserPostsRoomDatabase.getInstance(ProductServiceDetails.this)
                    .postsDao()
                    .insertProduct(productHolderForRooms[0]);

            return null;
        }
    }

    public void checkIsProductInCard(String docID) {
        Thread  thread  = new Thread(new Runnable() {
            @Override
            public void run() {

                boolean flag = UserPostsRoomDatabase.getInstance(ProductServiceDetails.this)
                        .postsDao()
                        .exists(docID);


                runOnUiThread(new Runnable() {

                    @Override
                    public void run() {
                        if (flag){
                            save.setImageDrawable(ProductServiceDetails.this.getResources().getDrawable(R.drawable.save_filled));
                        }else {
                            save.setImageDrawable(ProductServiceDetails.this.getResources().getDrawable(R.drawable.save_holo));
                        }

                    }
                });

            }
        });
        thread.start();

    }

    private void getProductInfoFromDocID(Intent intent) {
        String productDocId = intent.getStringExtra("productDocId");


        DocumentReference documentReference = FirebaseFirestore.getInstance()
                .collection("ECommerce").document(productDocId);

        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                ProductHolder productHolder = documentSnapshot.toObject(ProductHolder.class);
                productHolder.setDocId(documentReference.getId());
                setData(productHolder);
                checkIsProductInCard(productHolder.getDocId());


                if (productHolder.getShopID() != null){
                    getShopDetails();
                }else {
                    buyNowNewButton.setVisibility(View.GONE);
                }

            }
        });


    }

    private void setData(ProductHolder productHolder) {

        if (productHolder.getImage() == null){
            Glide.with(ProductServiceDetails.this).load(productHolder.getImages().get(1)).into(productImage);
        }else {
            Glide.with(ProductServiceDetails.this).load(productHolder.getImage()).into(productImage);
        }
        //Glide.with(ProductServiceDetails.this).load(productHolder.getImage()).into(productImage);

        this.productHolder = productHolder;
        perOff.setText(""+productHolder.getDiscount()+"% सूट");
        productPacks.setText("1/"+productHolder.getUnit());
        productTitle.setText(productHolder.getTitle());
        mrp_price_in_detail.setText(productHolder.getPrice());
        productDetails.setText(productHolder.getDescription().replace("\\n", "\n"));

        try {
            place.setText("गाव: "+productHolder.getVillage()+" | ता : "+productHolder.getTahsil()+" | जि :"+productHolder.getDistrict());
        }catch (Exception e){
            place.setVisibility(View.GONE);
            txtPlace.setVisibility(View.GONE);
        }

        if (productHolder.getCategory().equals("शेतमाल")){
            productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
            availability.setText(productHolder.getQuantity() + " " +productHolder.getUnit());
        }else if (productHolder.getCategory().equals("कृषी सेवा केंद्र - कीटकनाशक,खते") || productHolder.getCategory().equals("खत दुकान / कृषी सेवा केंद्र")){


            if (productHolder.getPrice().isEmpty()){
                perOff.setVisibility(View.GONE);
                priceLayout.setVisibility(View.GONE);
                availability.setVisibility(View.GONE);
                txtAvailability.setVisibility(View.GONE);
            }else {
                productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
                availability.setText(productHolder.getQuantity() + " " +productHolder.getUnit());
            }



        }else if (productHolder.getCategory().equals("भाडेतत्वावर सेवा")){
            productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
            availability.setText(productHolder.getQuantity());
        }else if (productHolder.getCategory().equals("रोपवाटीका")){
            productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
            availability.setText(productHolder.getQuantity() + " " +productHolder.getUnit());
        }else if (productHolder.getCategory().equals("खते")){
            productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
            availability.setText(productHolder.getQuantity() + " " +productHolder.getUnit());
        }else if (productHolder.getCategory().equals("अवजारे व वाहने")){
            productPrice.setText(productHolder.getDiscountPrice());
            availability.setText(productHolder.getQuantity());
        }else if (productHolder.getCategory().equals("जमीन खरेदी विक्री")){
            productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
            availability.setText(productHolder.getQuantity() + " " +productHolder.getUnit());
        }else if (productHolder.getCategory().equals("पशू खरेदी विक्री")){
            productPrice.setText(productHolder.getDiscountPrice());
            availability.setText(productHolder.getQuantity());
        }else if (productHolder.getCategory().equals("बी-बियाणे खरेदी विक्री")){
            productPrice.setText(productHolder.getDiscountPrice()+" / "+productHolder.getUnit());
            availability.setText(productHolder.getQuantity() + " " +productHolder.getUnit());
        }else if (productHolder.getCategory().equals("शेतीपूरक व्यवसाय")){
            productPrice.setText(productHolder.getDiscountPrice());
            availability.setText(productHolder.getQuantity());
        }else if (productHolder.getCategory().equals("कृषी पर्यटन केंद्र")){
            productPrice.setText(productHolder.getDiscountPrice()+" / व्यक्ती");
            availability.setVisibility(View.GONE);
            txtAvailability.setVisibility(View.GONE);
        }else if (productHolder.getCategory().equals("मजूर/कामगार/चिटबाॅय")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());
            availability.setText("आमचा "+productHolder.getQuantity()+" लोकांचा ग्रुप आहे. ");
        }else if (productHolder.getCategory().equals("प्लंबर/वायरमन")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());

            txtAvailability.setVisibility(View.GONE);
        }else if (productHolder.getCategory().equals("पशू चिकित्सक")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());

            txtAvailability.setVisibility(View.GONE);
        }else if (productHolder.getCategory().equals("पोल्ट्री फार्म")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());
            availability.setText(productHolder.getQuantity()+" "+productHolder.getUnit()+" प्रमाण उपलब्ध आहे.");

        }else if (productHolder.getCategory().equals("शेळी/मेंढीपालन")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());
            availability.setText(productHolder.getQuantity()+" "+productHolder.getUnit()+" प्रमाण उपलब्ध आहे.");

        }else if (productHolder.getCategory().equals("दुग्धव्यवसाय")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());
            availability.setText(productHolder.getQuantity()+" "+productHolder.getUnit()+" प्रमाण उपलब्ध आहे.");

        }else if (productHolder.getCategory().equals("शेतीविषयक सेवा")){
            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());

            txtAvailability.setVisibility(View.GONE);
        }else if (productHolder.getCategory().equals("कृषी प्रक्रीया उद्योग")){

            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());
            txtAvailability.setVisibility(View.GONE);
        }else if (productHolder.getCategory().equals("इतर व्यवसाय")){

            productPrice.setText(productHolder.getDiscountPrice()+"/"+productHolder.getUnit());
            txtAvailability.setVisibility(View.GONE);
        }

        if (productHolder.getDescription().isEmpty()){
            productDetails.setVisibility(View.GONE);
        }

        if (productHolder.getPrice().isEmpty()){
            perOff.setVisibility(View.GONE);
            priceLayout.setVisibility(View.GONE);
        }

        getProductOwnerInfo(productHolder);

        try{
            Boolean isVerified = productHolder.isVerified();

            if (isVerified == null) {
                verifiedTag.setVisibility(View.GONE);
            } else if (isVerified) {
                verifiedTag.setVisibility(View.VISIBLE);
            } else {
                verifiedTag.setVisibility(View.GONE);
            }
            Log.d("TAG", "verifiedTag: "+isVerified);

        }catch(Exception e){
            Log.d("TAG", "verifiedException: "+e.getLocalizedMessage());
        }

        int km = calculateDistanceInKilometer(Double.parseDouble(latitude),Double.parseDouble(longitude),Double.parseDouble(productHolder.getLatitude()),Double.parseDouble(productHolder.getLongitude()));
        if (km>=1){
            distanceKm.setText(km+getString(R.string.km_distance));
        }else {
            distanceKm.setText(getString(R.string.less_than_1_km_distance));
        }

    }

    private void getProductOwnerInfo(ProductHolder productHolder) {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID", productHolder.getOwnerId());
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                for (DocumentSnapshot documentSnapshot :queryDocumentSnapshots.getDocuments()){
                    userInfo = documentSnapshot.toObject(UserInfo.class);
                    Glide.with(getApplicationContext()).load(userInfo.getUserProfilePic()).into(profilePic);

                    if (productHolder.getContactPersonName() != null){
                        if (!productHolder.getContactPersonName().equals("")){

                            userName.setText(productHolder.getContactPersonName());
                            contactNo.setText(productHolder.getContactPersonNumber());

                        }else {
                            userName.setText(userInfo.getUserName());
                            contactNo.setText(userInfo.getUserContact());
                        }
                    }else {
                        userName.setText(userInfo.getUserName());
                        contactNo.setText(userInfo.getUserContact());
                    }

                    cityName.setText(userInfo.getVillage());

                    if (!userInfo.getUserProfilePic().equals("")){
                        Glide.with(getApplicationContext()).load(userInfo.getUserProfilePic()).into(profilePic);
                    }else {
                        loadProfilePic(userInfo.getUserName());
                    }

        /*            try {
                        if (userInfo.getIsPaidUser().equals("true")){
                            buyNowNewButton.setVisibility(View.VISIBLE);
                            shopLayout.setVisibility(View.VISIBLE);
                        }else {
                            buyNowNewButton.setVisibility(View.GONE);
                            shopLayout.setVisibility(View.GONE);
                        }
                    }catch (Exception e){

                    }
*/
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        shimmerFrameLayout.setVisibility(View.GONE);

                        try {
                            if (userInfo.getIsPaidUser().equals("true")){
                                buyNowNewButton.setVisibility(View.VISIBLE);
                                shopLayout.setVisibility(View.VISIBLE);

                                profileLayout.setVisibility(View.GONE);

                            }else {
                                buyNowNewButton.setVisibility(View.GONE);
                                shopLayout.setVisibility(View.GONE);
                                profileLayout.setVisibility(View.VISIBLE);
                            }
                        }catch (Exception e){
                            buyNowNewButton.setVisibility(View.GONE);
                            shopLayout.setVisibility(View.GONE);
                            profileLayout.setVisibility(View.VISIBLE);
                        }


                    }
                });


            }
        });
    }


    public int calculateDistanceInKilometer(double userLat, double userLng,
                                            double venueLat, double venueLng) {

        double latDistance = Math.toRadians(userLat - venueLat);
        double lngDistance = Math.toRadians(userLng - venueLng);


        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(userLat)) * Math.cos(Math.toRadians(venueLat))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));



        return (int) (Math.round(AVERAGE_RADIUS_OF_EARTH_KM * c));
    }

    public void generateShareLinkForWhatsApp(ProductHolder model, String platform) {
        String postId = model.getDocId();
        String userId = model.getOwnerId();
        String title = model.getTitle();
        String description = model.getDescription();
        String imageUrl = model.getImage();
        String fallbackUrl = "https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi&hl=en";

        Log.d("BranchLink", "Image URL: " + imageUrl);

        // 1. Create BranchUniversalObject with actual product details
        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("product/" + postId)
                .setTitle(title)
                .setContentDescription(description)
                .setContentImageUrl(imageUrl)
                .setContentIndexingMode(BranchUniversalObject.CONTENT_INDEX_MODE.PUBLIC)
                .addContentMetadata("productDocId", postId)
                .addContentMetadata("ownerUid", userId);

        // 2. Set link properties with full social metadata
        LinkProperties lp = new LinkProperties()
                .setFeature("sharing")
                .setCampaign("product_share")
                .addControlParameter("$og_title", title)
                .addControlParameter("$og_description", description)
                .addControlParameter("$og_image_url", imageUrl)
                .addControlParameter("$fallback_url", fallbackUrl);

        // 3. Generate and share the short link
        buo.generateShortUrl(this, lp, (url, error) -> {
            // Optional: if using progress dialog
            // if (dialog != null && dialog.isShowing()) dialog.dismiss();

            if (error == null) {
                String shareLink = url;

                String fullShareText = "*" + title + "*" + "\n\n" +
                        description + "\n\n" +
                        "*संपूर्ण माहिती पाहा:* \n" + shareLink + "\n\n" +
                        "*शेती माहिती, बातम्या, हवामान, बाजारभाव आणि बरेच काही एका Hello Krushi अ‍ॅप मध्ये – डाउनलोड करा*\nhttps://bit.ly/HelloKrushiApp";

                Intent intent;

                switch (platform) {
                    case "all":
                        intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_SUBJECT, "Hello Krushi");
                        intent.putExtra(Intent.EXTRA_TEXT, fullShareText);
                        startActivity(Intent.createChooser(intent, "Share via"));
                        break;

                    case "w":
                        intent = new Intent(Intent.ACTION_SEND);
                        intent.setPackage("com.whatsapp");
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_TEXT, shareLink);
                        startActivity(intent);
                        break;

                    case "t":
                        String telegramUrl = "https://telegram.me/share/url?url=" + Uri.encode(shareLink);
                        intent = new Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl));
                        startActivity(intent);
                        break;

                    default:
                        Toast.makeText(this, "Invalid platform selected", Toast.LENGTH_SHORT).show();
                        break;
                }

            } else {
                Log.e("BranchError", "Link generation failed: " + error.getMessage());
                Toast.makeText(this, "Failed to generate link", Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void generateShareLinkLead(ProductHolder model, LeadHolder leadHolder) {
        runOnUiThread(() -> dialog.show());

        String productDocId = model.getDocId();
        String ownerUid = model.getOwnerId();
        String title = model.getTitle();
        String description = model.getDescription();
        String imageUrl = model.getImage();

        // Fallback if image is null
        if (imageUrl == null || imageUrl.isEmpty()) {
            if (model.getImages() != null && !model.getImages().isEmpty()) {
                imageUrl = model.getImages().get(0);
            } else {
                imageUrl = "https://your-default-image.com/placeholder.jpg"; // optional
            }
        }

        // Step 1: Build BranchUniversalObject
        BranchUniversalObject buo = new BranchUniversalObject()
                .setCanonicalIdentifier("product/" + productDocId)
                .setTitle(title)
                .setContentDescription(description)
                .setContentImageUrl(imageUrl)
                .addContentMetadata("productDocId", productDocId)
                .addContentMetadata("ownerUid", ownerUid)
                .addContentMetadata("$og_title", title)
                .addContentMetadata("$og_description", description)
                .addContentMetadata("$og_image_url", imageUrl);

        // Step 2: Build LinkProperties
        LinkProperties lp = new LinkProperties()
                .setFeature("lead_share")
                .setCampaign("product_lead")
                .addControlParameter("$fallback_url", "https://play.google.com/store/apps/details?id=com.appdroid.hellokrushi");

        // Step 3: Generate short URL
        buo.generateShortUrl(ProductServiceDetails.this, lp, (url, error) -> {
            dialog.dismiss();

            if (error == null) {
                String shareLink = url;

                String message = "Hello, I am interested in your product: *" + title.trim() + "*\n\n"
                        + description + "\n\n"
                        + shareLink + "\n"
                        + "------------------------\n"
                        + "My details:\n"
                        + "Name: " + leadHolder.getUserName() + "\n"
                        + "Contact: " + leadHolder.getUserContact() + "\n"
                        + "Address: " + leadHolder.getUserAddress();

                try {

                    String whatsappNumber;
                    if (shopHolder.getWhatsAppNumber().toString().length() == 10){
                        whatsappNumber = "91" + shopHolder.getWhatsAppNumber();
                    }else {
                        whatsappNumber =  shopHolder.getWhatsAppNumber();

                    }
                    String urlEncoded = "https://api.whatsapp.com/send?phone=" +whatsappNumber
                            + "&text=" + URLEncoder.encode(message, "UTF-8");

                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(urlEncoded));
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e("BranchWhatsApp", "Error opening WhatsApp", e);
                    Toast.makeText(ProductServiceDetails.this, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.e("BranchError", "Branch link error: " + error.getMessage());
                Toast.makeText(ProductServiceDetails.this, "Failed to generate link", Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void loadProfilePic(String userName) {
        char first = userName.charAt(0);

        switch (first){
            case 'A' :
            case 'a' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_a).into(profilePic);
                break;
            case 'B' :
            case 'b' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_b).into(profilePic);
                break;
            case 'C' :
            case 'c' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_c).into(profilePic);
                break;
            case 'D' :
            case 'd' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_d).into(profilePic);
                break;
            case 'E' :
            case 'e' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_e).into(profilePic);
                break;
            case 'F' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_f).into(profilePic);
                break;
            case 'f' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_f).into(profilePic);
                break;
            case 'G' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_g).into(profilePic);
                break;
            case 'g' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_g).into(profilePic);
                break;
            case 'H' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_h).into(profilePic);
                break;
            case 'h' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_h).into(profilePic);
                break;
            case 'I' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_i).into(profilePic);
                break;
            case 'i' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_i).into(profilePic);
                break;
            case 'J' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_j).into(profilePic);
                break;
            case 'j' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_j).into(profilePic);
                break;

            case 'K' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_k).into(profilePic);
                break;
            case 'k' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_k).into(profilePic);
                break;
            case 'L' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_l).into(profilePic);
                break;
            case 'l' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_l).into(profilePic);
                break;
            case 'M' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_m).into(profilePic);
                break;
            case 'm' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_m).into(profilePic);
                break;
            case 'N' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_n).into(profilePic);
                break;
            case 'n' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_n).into(profilePic);
                break;
            case 'O' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_o).into(profilePic);
                break;
            case 'o' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_o).into(profilePic);
                break;
            case 'P' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_p).into(profilePic);
                break;
            case 'p' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_p).into(profilePic);
                break;
            case 'Q' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_q).into(profilePic);
                break;
            case 'q' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_q).into(profilePic);
                break;
            case 'R' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_r).into(profilePic);
                break;
            case 'r' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_r).into(profilePic);
                break;
            case 'S' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_s).into(profilePic);
                break;
            case 's' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_s).into(profilePic);
                break;
            case 'T' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_t).into(profilePic);
                break;
            case 't' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_t).into(profilePic);
                break;
            case 'U' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_u).into(profilePic);
                break;
            case 'u' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_u).into(profilePic);
                break;
            case 'V' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_v).into(profilePic);
                break;
            case 'v' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_v).into(profilePic);
                break;
            case 'W' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_w).into(profilePic);
                break;
            case 'w' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_w).into(profilePic);
                break;
            case 'X' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_x).into(profilePic);
                break;
            case 'x' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_x).into(profilePic);
                break;
            case 'Y' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_y).into(profilePic);
                break;
            case 'y' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_y).into(profilePic);
                break;
            case 'Z' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_z).into(profilePic);
                break;
            case 'z' :
                Glide.with(getApplicationContext()).load(R.drawable.ic_z).into(profilePic);
                break;
            default:

                Glide.with(getApplicationContext()).load(R.drawable.profile_1).into(profilePic);
                break;
        }

    }

}