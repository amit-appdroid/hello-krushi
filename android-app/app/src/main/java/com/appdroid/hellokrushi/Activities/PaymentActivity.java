package com.appdroid.hellokrushi.Activities;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Adapter.ReviewAdapter;
import com.appdroid.hellokrushi.ECommers.ShopDetails;
import com.appdroid.hellokrushi.Holder.PackageHolder;
import com.appdroid.hellokrushi.Holder.Review;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.NewSatelliteService;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PaymentActivity extends AppCompatActivity implements PaymentResultListener {
    private static final String TAG = "PaymentActivityTAG";
    UserInfo userInfo;
    PackageHolder packageHolder;

    private LinearLayout monthlyServices, quarterlyServices, yearlyServices;
    private LinearLayout monthly, quarterly, yearly;
    private TextView monthPlanName, monthDuration, monthlyPrice;
    private TextView quarterPlanName, quarterDuration, quarterlyPrice;
    private TextView yearPlanName, yearDuration, yearlyPrice, planDescription;
    Dialog paymentSuccessDialog;
    Button goToShop;
    SharedPreferences sharedPreferences;
    String  userContact;

    private LinearLayout priceLayout;
    private RelativeLayout bottomLayout;
    private LinearLayout topLayout, topLayout2,topLayout3;
    private TextView planName, feature, description, discountedPrice, discountPrice, mainPrice, duration;
    private TextView planName2, feature2, description2, discountedPrice2, mainPrice2, duration2;
    private TextView planName3, feature3, description3, discountedPrice3, mainPrice3, duration3;
    private TextView payNow, toolbarTitle;

    Resources res;
    int purple, yellow, primary;
    RelativeLayout backLayout;
    PackageHolder sliderHolder, monthlyPackage, quarterPackage, yearlyPackage;
    private LinearLayout onlineShop1, onlineShop1Expanded;
    private LinearLayout leads1, leads1Expanded;
    private LinearLayout social1, social1Expanded;
    private LinearLayout marketing1, marketing1Expanded;
    private LinearLayout customer1, customer1Expanded;

    private LinearLayout onlineShop2, onlineShop2Expanded;
    private LinearLayout leads2, leads2Expanded;
    private LinearLayout social2, social2Expanded;
    private LinearLayout marketing2, marketing2Expanded;
    private LinearLayout customer2, customer2Expanded;

    private LinearLayout onlineShop3, onlineShop3Expanded;
    private LinearLayout sell3, sell3Expanded;
    private LinearLayout leads3, leads3Expanded;
    private LinearLayout social3, social3Expanded;
    private LinearLayout marketing3, marketing3Expanded;
    private LinearLayout customer3, customer3Expanded;
    private LinearLayout catalog3, catalog3Expanded;
    private LinearLayout verification3, verification3Expanded;
    private LinearLayout premium3, premium3Expanded;
    private LinearLayout connect3, connect3Expanded;
    private LinearLayout rating3, rating3Expanded;
    private LinearLayout qr3, qr3Expanded;

    private boolean isOnlineShop1Visible = false;
    private boolean isLeads1Visible = false;
    private boolean isSocial1Visible = false;
    private boolean isMarketing1Visible = false;
    private boolean isCustomer1Visible = false;

    private boolean isOnlineShop2Visible = false;
    private boolean isLeads2Visible = false;
    private boolean isSocial2Visible = false;
    private boolean isMarketing2Visible = false;
    private boolean isCustomer2Visible = false;

    private boolean isOnlineShop3Visible = false;
    private boolean isSell3Visible = false;
    private boolean isLeads3Visible = false;
    private boolean isSocial3Visible = false;
    private boolean isMarketing3Visible = false;
    private boolean isCustomer3Visible = false;
    private boolean isCatalog3Visible = false;
    private boolean isVerification3Visible = false;
    private boolean isPremium3Visible = false;
    private boolean isConnect3Visible = false;
    private boolean isRating3Visible = false;
    private boolean isQr3Visible = false;


    String selectedPackageFlag = "year";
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

    RecyclerView recyclerView;
    private EditText couponCodeInput;
    private TextView applyCouponButton, viewDemo;

    private double discountedTotalPrice = 0;

    private String currentCouponSubType;
    private String currentCouponAgentDocId,currentCouponDocId;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_payment);
        Intent intent = getIntent();

        viewDemo = findViewById(R.id.viewDemo);
        toolbarTitle = findViewById(R.id.toolbarTitle);

        //packageHolder = (PackageHolder) intent.getSerializableExtra("all");

        initializeVariables();

        applyCouponButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String couponCode = couponCodeInput.getText().toString().trim();
                if (!couponCode.isEmpty()) {
                    checkCoupon(couponCode);
                } else {
                    Toast.makeText(PaymentActivity.this, "Please enter a coupon code", Toast.LENGTH_SHORT).show();
                }
            }
        });




        res = getResources();
        purple = res.getColor(R.color.purple_700);
        yellow = res.getColor(R.color.yellow);
        primary = res.getColor(R.color.primary);

        sharedPreferences  =  getSharedPreferences("userData", MODE_PRIVATE);
        userContact = sharedPreferences.getString("userContact", "");

        paymentSuccessDialog = new Dialog(PaymentActivity.this);
        paymentSuccessDialog.setContentView(R.layout.payment_success_dialog);
        goToShop = paymentSuccessDialog.findViewById(R.id.goToShop);
        paymentSuccessDialog.setCancelable(false);

        /*if (packageHolder.getPackageName().equals("Monthly")){
            topLayout.setBackgroundColor(purple);
            mainPrice.setTextColor(purple);
            discountedPrice.setBackgroundColor(purple);
        }else if (packageHolder.getPackageName().equals("Quarterly")){
            topLayout.setBackgroundColor(yellow);
            mainPrice.setTextColor(yellow);
            discountedPrice.setBackgroundColor(yellow);
        }else if (packageHolder.getPackageName().equals("Yearly")){
            topLayout.setBackgroundColor(primary);
            mainPrice.setTextColor(primary);
            discountedPrice.setBackgroundColor(primary);
        }*/

        // Preload payment resources
        Checkout.preload(getApplicationContext());

        getCurrentUserInfo();
        getSliderData();

        monthly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                planDescription.setText(monthlyPackage.getPackageDescription());
                monthlyServices.setVisibility(View.VISIBLE);
                quarterlyServices.setVisibility(View.GONE);
                yearlyServices.setVisibility(View.GONE);

                monthly.setElevation(20);
                quarterly.setElevation(0);
                yearly.setElevation(0);
                selectedPackageFlag = "month";

                myOrders.setText(getString(R.string.pay_rs) + monthlyPackage.getDiscountPrice()+ "/-");

            }
        });

        quarterly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                planDescription.setText(quarterPackage.getPackageDescription());
                monthlyServices.setVisibility(View.GONE);
                quarterlyServices.setVisibility(View.VISIBLE);
                yearlyServices.setVisibility(View.GONE);

                monthly.setElevation(0);
                quarterly.setElevation(20);
                yearly.setElevation(0);
                selectedPackageFlag = "quarter";


                myOrders.setText(getString(R.string.pay_rs) + quarterPackage.getDiscountPrice()+ "/-");
            }
        });

        yearly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                planDescription.setText(yearlyPackage.getPackageDescription());
                monthlyServices.setVisibility(View.GONE);
                quarterlyServices.setVisibility(View.GONE);
                yearlyServices.setVisibility(View.VISIBLE);

                monthly.setElevation(0);
                quarterly.setElevation(0);
                yearly.setElevation(20);
                selectedPackageFlag = "year";


                myOrders.setText(getString(R.string.pay_rs) +yearlyPackage.getDiscountPrice()+ "/-");
            }
        });

        discountedPrice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPayment(monthlyPackage.getPackageName(),monthlyPackage.getDiscountPrice());

            }
        });

        discountedPrice2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPayment(quarterPackage.getPackageName(),quarterPackage.getDiscountPrice());

            }
        });

        discountedPrice3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPayment(yearlyPackage.getPackageName(),yearlyPackage.getDiscountPrice());

            }
        });

        goToShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(PaymentActivity.this, ShopDetails.class));
                finish();
            }
        });

        backLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        myOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String planName = "";
                String price = "";

                if ("month".equals(selectedPackageFlag)) {
                    planName = monthlyPackage.getPackageName();
                    price = String.valueOf(discountedTotalPrice > 0 ? discountedTotalPrice : Double.parseDouble(monthlyPackage.getDiscountPrice()));
                } else if ("quarter".equals(selectedPackageFlag)) {
                    planName = quarterPackage.getPackageName();
                    price = String.valueOf(discountedTotalPrice > 0 ? discountedTotalPrice : Double.parseDouble(quarterPackage.getDiscountPrice()));
                } else if ("year".equals(selectedPackageFlag)) {
                    planName = yearlyPackage.getPackageName();
                    price = String.valueOf(discountedTotalPrice > 0 ? discountedTotalPrice : Double.parseDouble(yearlyPackage.getDiscountPrice()));
                }

                Log.d(TAG, "onClickAAAAAASSSSS: "+planName+" "+price);
                if (!planName.isEmpty() && !price.isEmpty()) {
                    startPayment(planName, price);
                } else {
                    Toast.makeText(PaymentActivity.this, "No package selected", Toast.LENGTH_SHORT).show();
                }
            }
        });

        viewDemo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
                builder.setToolbarColor(ContextCompat.getColor(PaymentActivity.this, R.color.primaryDark));
                CustomTabsIntent customTabsIntent = builder.build();
                customTabsIntent.launchUrl(PaymentActivity.this, Uri.parse("https://website-texted.web.app"));
            }
        });

        db = FirebaseFirestore.getInstance();
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(reviewList, PaymentActivity.this);
        recyclerView.setAdapter(reviewAdapter);

        fetchReviews();

        toggleVisibility(onlineShop1, onlineShop1Expanded, new boolean[]{isOnlineShop1Visible});
        toggleVisibility(leads1, leads1Expanded, new boolean[]{isLeads1Visible});
        toggleVisibility(social1, social1Expanded, new boolean[]{isSocial1Visible});
        toggleVisibility(marketing1, marketing1Expanded, new boolean[]{isMarketing1Visible});
        toggleVisibility(customer1, customer1Expanded, new boolean[]{isCustomer1Visible});

        toggleVisibility(onlineShop2, onlineShop2Expanded, new boolean[]{isOnlineShop2Visible});
        toggleVisibility(leads2, leads2Expanded, new boolean[]{isLeads2Visible});
        toggleVisibility(social2, social2Expanded, new boolean[]{isSocial2Visible});
        toggleVisibility(marketing2, marketing2Expanded, new boolean[]{isMarketing2Visible});
        toggleVisibility(customer2, customer2Expanded, new boolean[]{isCustomer2Visible});

        toggleVisibility(onlineShop3, onlineShop3Expanded, new boolean[]{isOnlineShop3Visible});
        toggleVisibility(sell3, sell3Expanded, new boolean[]{isSell3Visible});
        toggleVisibility(leads3, leads3Expanded, new boolean[]{isLeads3Visible});
        toggleVisibility(social3, social3Expanded, new boolean[]{isSocial3Visible});
        toggleVisibility(marketing3, marketing3Expanded, new boolean[]{isMarketing3Visible});
        toggleVisibility(customer3, customer3Expanded, new boolean[]{isCustomer3Visible});
        toggleVisibility(catalog3, catalog3Expanded, new boolean[]{isCatalog3Visible});
        toggleVisibility(verification3, verification3Expanded, new boolean[]{isVerification3Visible});
        toggleVisibility(premium3, premium3Expanded, new boolean[]{isPremium3Visible});
        toggleVisibility(connect3, connect3Expanded, new boolean[]{isConnect3Visible});
        toggleVisibility(rating3, rating3Expanded, new boolean[]{isRating3Visible});
        toggleVisibility(qr3, qr3Expanded, new boolean[]{isQr3Visible});


    }
    private void checkCoupon(String couponCode) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Coupons").whereEqualTo("code", couponCode).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (!task.getResult().isEmpty()) {
                            DocumentSnapshot document = task.getResult().getDocuments().get(0);
                            String type = document.getString("type");
                            String subType = document.getString("subType");

                            long currentDate = System.currentTimeMillis();

                            if (!"shop".equals(type)) {
                                Toast.makeText(PaymentActivity.this, "Invalid coupon type", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            if ("seasonal".equals(subType)) {
                                Timestamp expiryDate = document.getTimestamp("expiryDate");
                                if (expiryDate != null && currentDate > expiryDate.toDate().getTime()) {
                                    Toast.makeText(PaymentActivity.this, "Coupon has expired", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                currentCouponDocId = document.getId(); // Store document ID
                            } else if ("referral".equals(subType)) {
                                boolean flag = document.getBoolean("flag");
                                if (!flag) {
                                    Toast.makeText(PaymentActivity.this, "Invalid referral coupon", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                currentCouponAgentDocId = document.getString("agentDocId");
                            }

                            currentCouponSubType = subType; // Store current coupon subtype
                            double discountPercent = Double.parseDouble(document.getString("discountPercentage"));
                            applyDiscount(discountPercent);
                        } else {
                            Toast.makeText(PaymentActivity.this, "Invalid coupon code", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(PaymentActivity.this, "Failed to check coupon code", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private SpannableString getFormattedPrice(double originalPrice, double discountedPrice) {
        String originalPriceText = getString(R.string.pay_rs) + originalPrice + "/-";
        String discountedPriceText = getString(R.string.pay_rs) + discountedPrice + "/-";

        SpannableString spannableString = new SpannableString(originalPriceText + " " + discountedPriceText);

        // Apply strikethrough to the original price
        spannableString.setSpan(new StrikethroughSpan(), 0, originalPriceText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Apply color to the original price (optional)
        spannableString.setSpan(new ForegroundColorSpan(Color.BLACK), 0, originalPriceText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Apply color to the discounted price (optional)
        spannableString.setSpan(new ForegroundColorSpan(Color.WHITE), originalPriceText.length() + 1, spannableString.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        return spannableString;
    }



    @SuppressLint("SetTextI18n")
    private void applyDiscount(double discountPercent) {
        double totalPrice = 0;

        couponCodeInput.clearFocus();
        if ("month".equals(selectedPackageFlag)) {
            totalPrice = Double.parseDouble(monthlyPackage.getDiscountPrice());
        } else if ("quarter".equals(selectedPackageFlag)) {
            totalPrice = Double.parseDouble(quarterPackage.getDiscountPrice());
        } else if ("year".equals(selectedPackageFlag)) {
            totalPrice = Double.parseDouble(yearlyPackage.getDiscountPrice());
        }

        discountedTotalPrice = totalPrice - (totalPrice * discountPercent / 100);
        if (discountedTotalPrice < 0) {
            discountedTotalPrice = 0;
        }

        Dialog celebrationDialog = new Dialog(PaymentActivity.this);
        celebrationDialog.setContentView(R.layout.celebration_dialog);
        TextView message = celebrationDialog.findViewById(R.id.massage);
        Button okayBtn = celebrationDialog.findViewById(R.id.okayBtn);

        message.setText(getResources().getString(R.string.you_have_saved) +(totalPrice - discountedTotalPrice)+getString(R.string.rs_));
       // message.setText(R.string.coupon_applied_successfully+" You have saved " +(totalPrice - discountedTotalPrice)+"/-");
        celebrationDialog.show();
        okayBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                celebrationDialog.dismiss();
            }
        });
        //myOrders.setText(getString(R.string.pay_rs) + discountedTotalPrice + "/-");
        SpannableString formattedPrice = getFormattedPrice(totalPrice, discountedTotalPrice);
        myOrders.setText(formattedPrice);
    }

    TextView discountPriceTXT;
    Button myOrders;
    private void initializeVariables() {
        backLayout = findViewById(R.id.backLayout);

        couponCodeInput = findViewById(R.id.couponCode);
        applyCouponButton = findViewById(R.id.applyCoupon);
        discountPriceTXT = findViewById(R.id.discountPrice);
        recyclerView = findViewById(R.id.review);
        monthly = findViewById(R.id.monthly);
        quarterly = findViewById(R.id.quarterly);
        yearly = findViewById(R.id.yearly);

        myOrders = findViewById(R.id.myOrders);

        monthlyServices = findViewById(R.id.monthlyServices);
        quarterlyServices = findViewById(R.id.quarterlyServices);
        yearlyServices = findViewById(R.id.yearlyServices);

        monthPlanName = findViewById(R.id.monthPlanName);
        quarterPlanName = findViewById(R.id.quarterPlanName);
        yearPlanName = findViewById(R.id.yearPlanName);
        monthDuration = findViewById(R.id.monthDuration);
        quarterDuration = findViewById(R.id.quarterDuration);
        yearDuration = findViewById(R.id.yearDuration);
        monthlyPrice = findViewById(R.id.monthlyPrice);
        quarterlyPrice = findViewById(R.id.quarterlyPrice);
        yearlyPrice = findViewById(R.id.yearlyPrice);
        planDescription = findViewById(R.id.planDescription);

        priceLayout = findViewById(R.id.priceLayout);
        //bottomLayout = findViewById(R.id.bottomLayout);
        planName = findViewById(R.id.planName);
        feature = findViewById(R.id.features);
        description = findViewById(R.id.description);
        discountedPrice = findViewById(R.id.discountedPrice);
        //discountPrice = findViewById(R.id.discountPrice);
        topLayout = findViewById(R.id.topLay);
        mainPrice = findViewById(R.id.mainPrice);
        duration = findViewById(R.id.duration);
        //payNow = findViewById(R.id.payNow);

        planName2 = findViewById(R.id.planName2);
        feature2 = findViewById(R.id.features2);
        description2 = findViewById(R.id.description2);
        discountedPrice2 = findViewById(R.id.discountedPrice2);
        topLayout2 = findViewById(R.id.topLay2);
        mainPrice2 = findViewById(R.id.mainPrice2);
        duration2 = findViewById(R.id.duration2);

        planName3 = findViewById(R.id.planName3);
        feature3 = findViewById(R.id.features3);
        description3 = findViewById(R.id.description3);
        discountedPrice3 = findViewById(R.id.discountedPrice3);
        topLayout3 = findViewById(R.id.topLay3);
        mainPrice3 = findViewById(R.id.mainPrice3);
        duration3 = findViewById(R.id.duration3);

        // Initialize the variables for monthly services
        onlineShop1 = findViewById(R.id.onlineShop1);
        onlineShop1Expanded = findViewById(R.id.onlineShop1Expanded);
        leads1 = findViewById(R.id.leads1);
        leads1Expanded = findViewById(R.id.leads1Expanded);
        social1 = findViewById(R.id.social1);
        social1Expanded = findViewById(R.id.social1Expanded);
        marketing1 = findViewById(R.id.marketing1);
        marketing1Expanded = findViewById(R.id.marketing1Expanded);
        customer1 = findViewById(R.id.customer1);
        customer1Expanded = findViewById(R.id.customer1Expanded);

        // Initialize the variables for quarterly services
        onlineShop2 = findViewById(R.id.onlineShop2);
        onlineShop2Expanded = findViewById(R.id.onlineShop2Expanded);
        leads2 = findViewById(R.id.leads2);
        leads2Expanded = findViewById(R.id.leads2Expanded);
        social2 = findViewById(R.id.social2);
        social2Expanded = findViewById(R.id.social2Expanded);
        marketing2 = findViewById(R.id.marketing2);
        marketing2Expanded = findViewById(R.id.marketing2Expanded);
        customer2 = findViewById(R.id.customer2);
        customer2Expanded = findViewById(R.id.customer2Expanded);

        // Initialize the variables for yearly services
        onlineShop3 = findViewById(R.id.onlineShop3);
        onlineShop3Expanded = findViewById(R.id.onlineShop3Expanded);
        sell3 = findViewById(R.id.sell3);
        sell3Expanded = findViewById(R.id.sell3Expanded);
        leads3 = findViewById(R.id.leads3);
        leads3Expanded = findViewById(R.id.leads3Expanded);
        social3 = findViewById(R.id.social3);
        social3Expanded = findViewById(R.id.social3Expanded);
        marketing3 = findViewById(R.id.marketing3);
        marketing3Expanded = findViewById(R.id.marketing3Expanded);
        customer3 = findViewById(R.id.customer3);
        customer3Expanded = findViewById(R.id.customer3Expanded);
        catalog3 = findViewById(R.id.catalog3);
        catalog3Expanded = findViewById(R.id.catalog3Expanded);
        verification3 = findViewById(R.id.verification3);
        verification3Expanded = findViewById(R.id.verification3Expanded);
        premium3 = findViewById(R.id.premium3);
        premium3Expanded = findViewById(R.id.premium3Expanded);
        connect3 = findViewById(R.id.connect3);
        connect3Expanded = findViewById(R.id.connect3Expanded);
        rating3 = findViewById(R.id.rating3);
        rating3Expanded = findViewById(R.id.rating3Expanded);
        qr3 = findViewById(R.id.qr3);
        qr3Expanded = findViewById(R.id.qr3Expanded);

    }

    private void toggleVisibility(View layout, final View expandedView, final boolean[] isVisible) {
        layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isVisible[0]) {
                    expandedView.setVisibility(View.GONE);
                } else {
                    expandedView.setVisibility(View.VISIBLE);
                }
                isVisible[0] = !isVisible[0];
            }
        });
    }

    FirebaseFirestore db;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;
    private void fetchReviews() {
        db.collection("Reviews")
                .whereEqualTo("type", "shop")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Review review = document.toObject(Review.class);
                            reviewList.add(review);
                        }
                        Log.d("fetchReviews", "fetchReviews: "+reviewList.size());
                        reviewAdapter.notifyDataSetChanged();
                    } else {
                        // Handle the error
                        Log.d("fetchReviews", "fetchReviews: error");
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d("fetchReviews", "fetchReviews: "+e.getLocalizedMessage());
                    }
                });
    }

    private void getSliderData() {

        List packageList = new ArrayList();
        Query query = FirebaseFirestore.getInstance().collection("Packages").orderBy("srno", Query.Direction.ASCENDING);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    sliderHolder = documentSnapshot.toObject(PackageHolder.class);
                    Log.d(TAG, "packages: " + sliderHolder.getPackageName());
                    packageList.add(sliderHolder);
                }

                monthlyPackage = (PackageHolder) packageList.get(0);
                quarterPackage = (PackageHolder) packageList.get(1);
                yearlyPackage = (PackageHolder) packageList.get(2);

                planName.setText(monthlyPackage.getPackageName());
                feature.setText(monthlyPackage.getPackageFeatures());
                description.setText(monthlyPackage.getPackageDescription());
                discountedPrice.setText("Rs."+monthlyPackage.getDiscountPrice()+"/-");
                mainPrice.setText("Price: Rs."+monthlyPackage.getPackagePrice()+"/-");
                duration.setText("("+monthlyPackage.getValidityInDays()+" days)");

                monthPlanName.setText(monthlyPackage.getPackageName());
                monthDuration.setText("("+monthlyPackage.getValidityInDays()+" days)");
                monthlyPrice.setText("Rs."+monthlyPackage.getDiscountPrice()+"/-");
                planDescription.setText(monthlyPackage.getPackageDescription());

                planName2.setText(quarterPackage.getPackageName());
                feature2.setText(quarterPackage.getPackageFeatures());
                description2.setText(quarterPackage.getPackageDescription());
                discountedPrice2.setText("Rs."+quarterPackage.getDiscountPrice()+"/-");
                mainPrice2.setText("Price: Rs."+quarterPackage.getPackagePrice()+"/-");
                duration2.setText("("+quarterPackage.getValidityInDays()+" days)");

                quarterPlanName.setText(quarterPackage.getPackageName());
                quarterDuration.setText("("+quarterPackage.getValidityInDays()+" days)");
                quarterlyPrice.setText("Rs."+quarterPackage.getDiscountPrice()+"/-");

                planName3.setText(yearlyPackage.getPackageName());
                feature3.setText(yearlyPackage.getPackageFeatures());
                description3.setText(yearlyPackage.getPackageDescription());
                discountedPrice3.setText("Rs."+yearlyPackage.getDiscountPrice()+"/-");
                mainPrice3.setText("Price: Rs."+yearlyPackage.getPackagePrice()+"/-");
                duration3.setText("("+yearlyPackage.getValidityInDays()+" days)");

                yearPlanName.setText(yearlyPackage.getPackageName());
                yearDuration.setText("("+yearlyPackage.getValidityInDays()+" days)");
                yearlyPrice.setText("Rs."+yearlyPackage.getDiscountPrice()+"/-");


                myOrders.setText(getString(R.string.pay_rs) + yearlyPackage.getDiscountPrice()+ "/-");

            }
        });
    }

    private void updateSubscriptionData(String docID) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> userUpdates = new HashMap<>();
        userUpdates.put("isPaidUser", "true");
        userUpdates.put("subscriptionStartDate", new Date()); // Current date as start date

        if (selectedPackageFlag.equals("month")) {
            // Calculate subscription end date based on validTill
            Date endDate = new Date(new Date().getTime() + (monthlyPackage.getValidityInDays()) * 24L * 60 * 60 * 1000); // validTill days from now
            userUpdates.put("subscriptionEndDate", endDate);
            userUpdates.put("subscriptionPackage", monthlyPackage.getPackageName()); // Replace with actual package name
        }else if (selectedPackageFlag.equals("quarter")) {
            // Calculate subscription end date based on validTill
            Date endDate = new Date(new Date().getTime() + (quarterPackage.getValidityInDays()) * 24L * 60 * 60 * 1000); // validTill days from now
            userUpdates.put("subscriptionEndDate", endDate);
            userUpdates.put("subscriptionPackage", quarterPackage.getPackageName()); // Replace with actual package name
        }else if (selectedPackageFlag.equals("year")) {
            // Calculate subscription end date based on validTill
            Date endDate = new Date(new Date().getTime() + (yearlyPackage.getValidityInDays()) * 24L * 60 * 60 * 1000); // validTill days from now
            userUpdates.put("subscriptionEndDate", endDate);
            userUpdates.put("subscriptionPackage", yearlyPackage.getPackageName()); // Replace with actual package name
        }

        db.collection("Userinfo").document(docID)
                .update(userUpdates)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                        editor.putString("isPaidUser","true");
                        editor.apply();

                        paymentSuccessDialog.show();
                    }
                });
    }

    public void startPayment(String planName, String price) {
        Log.d(TAG, "startPayment: "+price);
        Checkout checkout = new Checkout();
      //  checkout.setKeyID(getString(R.string.razPayKey));   most imp to check befor update

        checkout.setKeyID("rzp_live_euH8PbHmpRTp3e");


        //testKey = rzp_test_5M15RetZUMIz1k
        //liveKey = rzp_live_euH8PbHmpRTp3e
        // Set your logo here
        checkout.setImage(R.drawable.logo);

        try {
            JSONObject options = new JSONObject();

            options.put("name", "Hello Krushi");
            options.put("description", planName +" Plan");
            // You might want to pass the actual amount here

            double amountInDouble = Double.parseDouble(price);
            int amountInPaise = (int) (amountInDouble * 100);
            options.put("amount", amountInPaise);




         // Prefill options
            JSONObject preFill = new JSONObject();
            preFill.put("contact",userContact);

            options.put("prefill", preFill);

            checkout.open(this, options);
        } catch (Exception e) {
            Log.e(TAG, "Error in starting Razorpay Checkout", e);
        }
    }



    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        try {
            Log.d(TAG, "Payment Successful: " + razorpayPaymentID);
            // Here you can handle the successful payment, e.g., showing a success dialog or updating the backend
            updateSubscriptionData(userInfo.getDocID());

            if ("seasonal".equals(currentCouponSubType)) {
                saveSeasonalUserDetails();
            } else if ("referral".equals(currentCouponSubType)) {
                saveReferralUser(currentCouponAgentDocId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentSuccess", e);
        }
    }

    private void saveReferralUser(String agentDocId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("name", userInfo.getUserName());
        userDetails.put("contact", userInfo.getUserContact());
        userDetails.put("userID", FirebaseAuth.getInstance().getCurrentUser().getUid());
        userDetails.put("date", new Timestamp(new Date()));

        db.collection("ShopsAgents").document(agentDocId).collection("Users")
                .add(userDetails).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {

                    }
                });
    }


    private void saveSeasonalUserDetails() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String userName = userInfo.getUserName(); // Assume userInfo contains user name
        String userContact = userInfo.getUserContact();
        // Assume userInfo contains user contact

        // Prepare user data
        Map<String, Object> userData = new HashMap<>();
        userData.put("userName", userName);
        userData.put("contact", userContact);
        userData.put("userID", userId);
        userData.put("date", new Timestamp(new Date()));

        db.collection("Coupons").document(currentCouponDocId).collection("Users")
                .add(userData)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {

                    }
                });
    }



/*    private void saveUserToCoupon(String couponCode) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String userName = userInfo.getUserName(); // Assume userInfo contains user name
        String userContact = userInfo.getUserContact();
        // Assume userInfo contains user contact

        // Prepare user data
        Map<String, Object> userData = new HashMap<>();
        userData.put("userName", userName);
        userData.put("contact", userContact);
        userData.put("userID", userId);
        userData.put("date", new Timestamp(new Date()));

        db.collection("Coupons")
                .whereEqualTo("code", couponCode)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (!task.getResult().isEmpty()) {
                            DocumentSnapshot document = task.getResult().getDocuments().get(0);
                            String type = document.getString("type");
                            String subType = document.getString("subType");

                            if ("shop".equals(type)) {
                                if ("seasonal".equals(subType)) {
                                    // Save user details to the nested "Users" collection
                                    document.getReference().collection("Users")
                                            .document(userId)
                                            .set(userData)
                                            .addOnSuccessListener(aVoid -> {
                                                Log.d(TAG, "User added to Coupons/Users collection");
                                            })
                                            .addOnFailureListener(e -> {
                                                Log.e(TAG, "Error adding user to Coupons/Users collection", e);
                                            });
                                } else {
                                    Log.d(TAG, "Coupon subtype is not seasonal, no user details saved");
                                }
                            } else {
                                Log.d(TAG, "Coupon type is not shop, no user details saved");
                            }
                        } else {
                            Log.e(TAG, "Coupon document not found");
                        }
                    } else {
                        Log.e(TAG, "Error getting Coupons document", task.getException());
                    }
                });
    }*/

    private void getCurrentUserInfo() {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo").whereEqualTo("userID", FirebaseAuth.getInstance().getCurrentUser().getUid()).limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()){
                    userInfo = new UserInfo();

                    userInfo = documentSnapshot.toObject(UserInfo.class);
                    userInfo.setDocID(documentSnapshot.getId());

                }
            }
        });
    }


    @Override
    public void onPaymentError(int code, String response) {
        try {
            Log.e(TAG, "Payment failed: " + code + " " + response);
            // Here you can handle the payment failure, e.g., showing an error dialog
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentError", e);
        }
    }

}