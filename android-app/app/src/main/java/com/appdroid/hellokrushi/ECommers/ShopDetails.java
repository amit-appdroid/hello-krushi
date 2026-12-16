package com.appdroid.hellokrushi.ECommers;

import static android.view.View.GONE;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Activities.UserProfile;
import com.appdroid.hellokrushi.Adapter.ProductAdapter;
import com.appdroid.hellokrushi.ECommers.Holders.ShopHolder;
import com.appdroid.hellokrushi.Holder.ProductHolder;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.AllProductsFromShop;
import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class ShopDetails extends AppCompatActivity {

    private ImageView back, shopImage, enquiry;
    private CircleImageView shopLogo;
    private TextView shopName, contactNo, description, shopLink;
    private LinearLayout editShop,contactLayout;
    private ShimmerFrameLayout shimmerFrameLayout;
    private RecyclerView recyclerViewForProducts;
    private LinearLayoutManager managerForProducts;
    private List<ProductHolder> productsList;
    private ProductAdapter productAdapter;

    private String currentId;
    private ShopHolder shopHolder;
    private LinearLayout firstLayout, whatsappImageView, visitShop, call, share;

    Button addShop;
    NestedScrollView nestedScrollView;

    private ImageView facebookImageView, instagramImageView, youtubeImageView, mapsImageView;
    private ClipboardManager clipboardManager;
    TextView more,labelForProducts;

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

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_shop_details);

        enquiry = findViewById(R.id.enquiry);
        whatsappImageView = findViewById(R.id.whatsapp);
        facebookImageView = findViewById(R.id.facebook);
        instagramImageView = findViewById(R.id.instagram);
        youtubeImageView = findViewById(R.id.youtube);
        mapsImageView = findViewById(R.id.maps);
        visitShop = findViewById(R.id.visitShop);

        addShop = findViewById(R.id.addShop);
        firstLayout = findViewById(R.id.firstLayout);
        nestedScrollView = findViewById(R.id.nestedScrollView);

        more = findViewById(R.id.more);
        labelForProducts = findViewById(R.id.labelForProducts);

        back = findViewById(R.id.back);
        shopImage = findViewById(R.id.shopImage);
        shopLogo = findViewById(R.id.shopLogo);
        shopName = findViewById(R.id.shopName);
        contactNo = findViewById(R.id.contactNo);
        description = findViewById(R.id.description);
        shopLink = findViewById(R.id.shopLink);
        editShop = findViewById(R.id.editShop);
        contactLayout = findViewById(R.id.contactLayout);
        call = findViewById(R.id.call);
        share = findViewById(R.id.share);

        recyclerViewForProducts = findViewById(R.id.recyclerViewForProducts);
        managerForProducts = new LinearLayoutManager(ShopDetails.this, LinearLayoutManager.HORIZONTAL, false);
        recyclerViewForProducts.setLayoutManager(managerForProducts);
        recyclerViewForProducts.setItemAnimator(new DefaultItemAnimator());
        recyclerViewForProducts.hasFixedSize();
        productsList = new ArrayList<>();
        productAdapter = new ProductAdapter(productsList, ShopDetails.this,"instant");
        recyclerViewForProducts.setAdapter(productAdapter);

        shimmerFrameLayout = findViewById(R.id.shimmer_view_container);

        clipboardManager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        setupCopyButton();

        if (getIntent().getAction() == null){
            currentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            getShopInfo(currentId);
            contactLayout.setVisibility(GONE);
        }else {
            getShopInfoUsingDocID(getIntent().getStringExtra("shopDocId"));
            editShop.setVisibility(GONE);
            enquiry.setVisibility(GONE);
        }

        enquiry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ShopDetails.this, QueryActivity.class));
            }
        });
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        addShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                startActivity(new Intent(ShopDetails.this, AddShop.class));
                finish();
            }
        });

        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent i = new Intent(ShopDetails.this, AllProductsFromShop.class);
                i.putExtra("all",shopHolder);
                startActivity(i);
            }
        });

        call.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:"+shopHolder.getContactNumber()));
                startActivity(intent);
            }
        });

        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sharedMsg = shopHolder.getShopName()+getString(R.string.shop_link)+shopUrl;
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hello Krushi");
                intent.putExtra(Intent.EXTRA_TEXT, sharedMsg);
                startActivity(Intent.createChooser(intent, "Share via"));
            }
        });

        editShop.setOnClickListener(new View.OnClickListener() {
            @Override
                public void onClick(View v) {

                Intent i = new Intent(ShopDetails.this,UpdateLinks.class);
                i.putExtra("all",shopHolder);
                startActivity(i);

                //    startActivity(new Intent(ShopDetails.this, EditShopWeb.class));
            }
        });
    }

    private void setupCopyButton() {
        ImageView copyButton = findViewById(R.id.copy);
        copyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyTextToClipboard();
            }
        });
    }

    private void copyTextToClipboard() {
        String textToCopy = shopLink.getText().toString();
        ClipData clipData = ClipData.newPlainText("text", textToCopy);
        clipboardManager.setPrimaryClip(clipData);

        // Optionally show a toast message
        Toast.makeText(this, "Link copied..!", Toast.LENGTH_SHORT).show();
    }


    private void setupClickListeners() {

        try {
            if (shopHolder.getWhatsAppNumber().equals("")){
                whatsappImageView.setVisibility(GONE);
            }
        }catch (Exception e){
            whatsappImageView.setVisibility(GONE);
        }

        whatsappImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = null;
                try {
                     url = "https://api.whatsapp.com/send?phone="+"+91"+shopHolder.getWhatsAppNumber()
                            +"&text=" + URLEncoder.encode("नमस्कार, हॅलो कृषी अँपवर मी आपल्या ऑनलाईन स्टोअरला भेट दिली. कृपया आपल्याकडील वस्तू, सेवा यांची अधिक माहिती द्या.", "UTF-8");

                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(url));
                startActivity(i);
            }
        });

//        try {
//            if (shopHolder.getFacebook().equals("")){
//                facebookImageView.setVisibility(View.GONE);
//            }
//        }catch (Exception e){
//            facebookImageView.setVisibility(View.GONE);
//        }

        facebookImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (shopHolder.getFacebook().equals("")){
                    Toast.makeText(ShopDetails.this, "Facebook not linked...", Toast.LENGTH_SHORT).show();
                    return;
                }
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(ShopDetails.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(ShopDetails.this,
                            Uri.parse(shopHolder.getFacebook()));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse(shopHolder.getFacebook())));
                }
            }
        });

//        try {
//            if (shopHolder.getInstagram().equals("")){
//                instagramImageView.setVisibility(View.GONE);
//            }
//        }catch (Exception e){
//            instagramImageView.setVisibility(View.GONE);
//        }

        instagramImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (shopHolder.getInstagram().equals("")){
                    Toast.makeText(ShopDetails.this, "Instagram not linked...", Toast.LENGTH_SHORT).show();
                    return;
                }
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(ShopDetails.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(ShopDetails.this,
                            Uri.parse(shopHolder.getInstagram()));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse(shopHolder.getInstagram())));
                }
            }
        });

//        try {
//            if (shopHolder.getYoutube().equals("")){
//                youtubeImageView.setVisibility(View.GONE);
//            }
//        }catch (Exception e){
//            youtubeImageView.setVisibility(View.GONE);
//        }

        youtubeImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (shopHolder.getYoutube().equals("")){
                    Toast.makeText(ShopDetails.this, "Youtube not linked...", Toast.LENGTH_SHORT).show();
                    return;
                }
                CustomTabsIntent.Builder customIntent = new CustomTabsIntent.Builder();
                customIntent.setToolbarColor(ContextCompat.getColor(ShopDetails.this, R.color.primaryDark));
                String packageName = "com.android.chrome";
                if (packageName != null) {
                    customIntent.build().intent.setPackage(packageName);
                    customIntent.build().launchUrl(ShopDetails.this,
                            Uri.parse(shopHolder.getYoutube()));
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse(shopHolder.getYoutube())));
                }
            }
        });

        mapsImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String strUri = null;
                    strUri = "http://maps.google.com/maps?q=loc:"
                            + shopHolder.getLatitude() + ","
                            + shopHolder.getLongitude() + " (" +shopHolder.getShopName()+ ")";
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
    }



    private void getShopInfo(String currentId) {
        Query query = FirebaseFirestore.getInstance().collection("Shops")
                .whereEqualTo("userDocID", currentId).limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                if (queryDocumentSnapshots.getDocuments().size() == 0){
                    firstLayout.setVisibility(View.VISIBLE);
                    nestedScrollView.setVisibility(GONE);
                }else {
                    firstLayout.setVisibility(GONE);
                    nestedScrollView.setVisibility(View.VISIBLE);
                }

                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    shopHolder = new ShopHolder();

                    shopHolder = documentSnapshot.toObject(ShopHolder.class);
                    shopHolder.setDocID(documentSnapshot.getId());

                    shopName.setText(shopHolder.getShopName());
                    contactNo.setText(shopHolder.getContactNumber());
                    description.setText(shopHolder.getDescription());

                    if (!shopHolder.getShopLogo().equals("")) {
                        Glide.with(ShopDetails.this).load(shopHolder.getShopLogo()).into(shopImage);
                    }else {
                        loadProfilePic(shopHolder.getShopName());
                    }
                    //Glide.with(ShopDetails.this).load(shopHolder.getImageURL()).into(shopImage);
                    setupClickListeners();
                    getProducts();
                    displayShopLink();

                    if (shopHolder.getUserDocID().equals(FirebaseAuth.getInstance().getCurrentUser().getUid())){
                        editShop.setVisibility(View.VISIBLE);
                    }else {
                        editShop.setVisibility(GONE);
                    }
                }

            }
        });

        visitShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCustomTab(shopUrl);
            }
        });

    }

    private void getShopInfoUsingDocID(String shopDocID) {
        DocumentReference documentReference = FirebaseFirestore.getInstance().collection("Shops")
                .document(shopDocID);

        documentReference.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {

                firstLayout.setVisibility(GONE);
                nestedScrollView.setVisibility(View.VISIBLE);

                shopHolder = new ShopHolder();
                shopHolder = documentSnapshot.toObject(ShopHolder.class);
                shopHolder.setDocID(documentSnapshot.getId());

                shopName.setText(shopHolder.getShopName());
                contactNo.setText(shopHolder.getContactNumber());
                description.setText(shopHolder.getDescription());

                if (!shopHolder.getShopLogo().equals("")) {
                    Glide.with(ShopDetails.this).load(shopHolder.getShopLogo()).into(shopImage);
                } else {
                    loadProfilePic(shopHolder.getShopName());
                }
                //Glide.with(ShopDetails.this).load(shopHolder.getImageURL()).into(shopImage);

                getProducts();
                setupClickListeners();
                displayShopLink();
            }
        });

        visitShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCustomTab(shopUrl);
            }
        });

    }

    private void openCustomTab(String url) {
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        builder.setToolbarColor(ContextCompat.getColor(this, R.color.primaryDark));
        CustomTabsIntent customTabsIntent = builder.build();
        customTabsIntent.launchUrl(this, Uri.parse(url));
    }
    String  shopUrl;
    private void displayShopLink() {
        // Assuming you get a proper URL string stored in shopHolder.getShopLink()

        shopUrl = getString(R.string.domainLink)+shopHolder.getDocID();
        if (shopUrl != null && !shopUrl.isEmpty()) {
            shopLink.setText(Html.fromHtml("<a href=\"" + shopUrl + "\">"+shopUrl+"</a>"));
            shopLink.setMovementMethod(LinkMovementMethod.getInstance());
        }
    }

    private void getProducts() {
        Query query = FirebaseFirestore.getInstance().collection("ECommerce")
                .orderBy("date", Query.Direction.DESCENDING).whereEqualTo("shopID",shopHolder.getDocID()).limit(8);

        query.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.w("SSSSSSSS", "Listen failed.", error);
                    return;
                }

                if (value.getDocuments() != null){
                    productsList.clear();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        ProductHolder productModel = document.toObject(ProductHolder.class);
                        productModel.setDocId(document.getId());
                        productsList.add(productModel);
                    }
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(GONE);
                    recyclerViewForProducts.setVisibility(View.VISIBLE);

                    //viewMore.setVisibility(View.VISIBLE);
                    productAdapter.notifyDataSetChanged();

                    if (value.getDocuments().size()==0){
                        shimmerFrameLayout.setVisibility(GONE);
                        recyclerViewForProducts.setVisibility(GONE);
                    }

                }

            }
        });
    }

    private void loadProfilePic(String userName) {
        char first = userName.charAt(0);

        switch (first){
            case 'A' :
            case 'a' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_a).into(shopImage);
                break;
            case 'B' :
            case 'b' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_b).into(shopImage);
                break;
            case 'C' :
            case 'c' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_c).into(shopImage);
                break;
            case 'D' :
            case 'd' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_d).into(shopImage);
                break;
            case 'E' :
            case 'e' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_e).into(shopImage);
                break;
            case 'F' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_f).into(shopImage);
                break;
            case 'f' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_f).into(shopImage);
                break;
            case 'G' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_g).into(shopImage);
                break;
            case 'g' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_g).into(shopImage);
                break;
            case 'H' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_h).into(shopImage);
                break;
            case 'h' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_h).into(shopImage);
                break;
            case 'I' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_i).into(shopImage);
                break;
            case 'i' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_i).into(shopImage);
                break;
            case 'J' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_j).into(shopImage);
                break;
            case 'j' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_j).into(shopImage);
                break;

            case 'K' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_k).into(shopImage);
                break;
            case 'k' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_k).into(shopImage);
                break;
            case 'L' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_l).into(shopImage);
                break;
            case 'l' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_l).into(shopImage);
                break;
            case 'M' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_m).into(shopImage);
                break;
            case 'm' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_m).into(shopImage);
                break;
            case 'N' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_n).into(shopImage);
                break;
            case 'n' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_n).into(shopImage);
                break;
            case 'O' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_o).into(shopImage);
                break;
            case 'o' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_o).into(shopImage);
                break;
            case 'P' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_p).into(shopImage);
                break;
            case 'p' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_p).into(shopImage);
                break;
            case 'Q' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_q).into(shopImage);
                break;
            case 'q' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_q).into(shopImage);
                break;
            case 'R' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_r).into(shopImage);
                break;
            case 'r' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_r).into(shopImage);
                break;
            case 'S' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_s).into(shopImage);
                break;
            case 's' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_s).into(shopImage);
                break;
            case 'T' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_t).into(shopImage);
                break;
            case 't' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_t).into(shopImage);
                break;
            case 'U' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_u).into(shopImage);
                break;
            case 'u' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_u).into(shopImage);
                break;
            case 'V' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_v).into(shopImage);
                break;
            case 'v' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_v).into(shopImage);
                break;
            case 'W' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_w).into(shopImage);
                break;
            case 'w' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_w).into(shopImage);
                break;
            case 'X' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_x).into(shopImage);
                break;
            case 'x' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_x).into(shopImage);
                break;
            case 'Y' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_y).into(shopImage);
                break;
            case 'y' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_y).into(shopImage);
                break;
            case 'Z' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_z).into(shopImage);
                break;
            case 'z' :
                Glide.with(ShopDetails.this).load(R.drawable.ic_z).into(shopImage);
                break;
            default:

                Glide.with(ShopDetails.this).load(R.drawable.profile_1).into(shopImage);
                break;
        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}