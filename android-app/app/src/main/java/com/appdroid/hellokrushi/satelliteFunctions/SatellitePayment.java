package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.Farm;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class SatellitePayment extends AppCompatActivity implements PaymentResultListener {

    ImageView back;
    Farm farm;

    TextView priceTextView, farmId, farmArea, applyCoupon;
    EditText couponCode;
    Button pay;
    String TAG = "SatellitePaymentTAG";
    int totalPriceInt, discountedPriceInt;
    double discountPercentage = 0;

    UserInfo userInfo;
    Dialog loadingDialog;


    private double newLimit;
    private String couponId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_satellite_payment);
        discountedPriceInt = -1;

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.progress_dialog);
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        loadingDialog.setCancelable(false);

        farm = getIntent().getParcelableExtra("all");

        back = findViewById(R.id.back);
        farmArea = findViewById(R.id.farmArea);
        farmId = findViewById(R.id.farmId);
        priceTextView = findViewById(R.id.price);
        couponCode = findViewById(R.id.couponCode);
        applyCoupon = findViewById(R.id.applyCoupon);
        pay = findViewById(R.id.pay);

        farmArea.setText("Area of Farm: " + String.format("%.2f", farm.getArea()) + " Acer");
        farmId.setText("Farm ID: " + farm.getFarmID());

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        applyCoupon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateCouponCode(couponCode.getText().toString().trim());
            }
        });

        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (discountedPriceInt == 0) {
                    unlockFarm();  // Unlock the farm directly if no payment is required
                } else {
                    startPayment(discountedPriceInt > 0 ? discountedPriceInt : totalPriceInt);
                }
            }
        });


        if (farm != null) {
            updatePricing(farm.getArea());
        }

        getCurrentUserInfo();
    }

    public void startPayment(int price) {
        Log.d(TAG, "startPayment: " + price * 100);
        Checkout checkout = new Checkout();
        checkout.setKeyID(getString(R.string.razPayKey));
        checkout.setImage(R.drawable.logo);

        try {
            JSONObject options = new JSONObject();
            options.put("name", "Hello Krushi");
            options.put("description", "Satellite Service");
            options.put("amount", price * 100);
            JSONObject preFill = new JSONObject();
            preFill.put("contact", userInfo.getUserContact());
            options.put("prefill", preFill);
            checkout.open(this, options);
        } catch (Exception e) {
            Log.e(TAG, "Error in starting Razorpay Checkout", e);
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        try {
            Toast.makeText(SatellitePayment.this, "Payment Successful...!", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Payment Successful: " + razorpayPaymentID);
            unlockFarm();
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentSuccess", e);
        }
    }

    private void unlockFarm() {
        loadingDialog.show();

        String apiKey = getString(R.string.apiKey);
        String farmId = farm.getFarmID();
        int socketTimeout = 30000;
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        String url = "https://micro.satyukt.com/new/lockstatus?key=" + apiKey + "&farm_id="
                + farmId + "&language=mr&lockstatus=unlock&company=HelloKrushi";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Farm unlocked successfully: " + response);
                        upDateToFirebase();
                        Toast.makeText(SatellitePayment.this, R.string.farm_unlocked_successfully, Toast.LENGTH_LONG).show();

                        // Check if a coupon was applied
                        if (couponId != null && !couponId.isEmpty()) {
                            if (newLimit >= 0) {  // Update only if it's a FREE coupon
                                // Update the limit in the database after unlocking the farm
                                FirebaseFirestore.getInstance().collection("Coupons")
                                        .document(couponId)
                                        .update("limit", String.valueOf(newLimit))
                                        .addOnSuccessListener(aVoid -> {
                                            Log.d(TAG, "Coupon limit updated successfully");
                                            saveFarmDetailsToCoupon();  // Save the farm details after updating the limit
                                        })
                                        .addOnFailureListener(e -> Log.e(TAG, "Error updating coupon limit", e));
                            } else {
                                saveFarmDetailsToCoupon();  // Save the farm details directly for seasonal coupon
                            }
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error unlocking farm: " + error.toString());
                Toast.makeText(SatellitePayment.this, R.string.failed_to_unlock_farm, Toast.LENGTH_LONG).show();
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }





   /* private void unlockFarm() {
        loadingDialog.show();

        String apiKey = getString(R.string.apiKey);
        String farmId = farm.getFarmID();
        int socketTimeout = 30000;
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        String url = "https://micro.satyukt.com/new/lockstatus?key=" + apiKey + "&farm_id="
                + farmId + "&language=mr&lockstatus=unlock&company=HelloKrushi";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Farm unlocked successfully: " + response);
                        upDateToFirebase();
                        Toast.makeText(SatellitePayment.this, R.string.farm_unlocked_successfully, Toast.LENGTH_LONG).show();

                        // Check if a coupon was applied
                        if (couponId != null && !couponId.isEmpty()) {
                            // Update the limit in the database after unlocking the farm
                            FirebaseFirestore.getInstance().collection("Coupons")
                                    .document(couponId)
                                    .update("limit", String.valueOf(newLimit))
                                    .addOnSuccessListener(aVoid -> {
                                        Log.d(TAG, "Coupon limit updated successfully");
                                        saveFarmDetailsToCoupon();  // Save the farm details after updating the limit
                                    })
                                    .addOnFailureListener(e -> Log.e(TAG, "Error updating coupon limit", e));
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error unlocking farm: " + error.toString());
                Toast.makeText(SatellitePayment.this, R.string.failed_to_unlock_farm, Toast.LENGTH_LONG).show();
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }*/



/*    private void unlockFarm() {
        loadingDialog.show();

        String apiKey = getString(R.string.apiKey);
        String farmId = farm.getFarmID();
        int socketTimeout = 30000;
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        String url = "https://micro.satyukt.com/new/lockstatus?key=" + apiKey + "&farm_id="
                + farmId + "&language=mr&lockstatus=unlock&company=HelloKrushi";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Farm unlocked successfully: " + response);
                        upDateToFirebase();
                        Toast.makeText(SatellitePayment.this, R.string.farm_unlocked_successfully, Toast.LENGTH_LONG).show();

                        // Update the limit in the database after unlocking the farm
                        FirebaseFirestore.getInstance().collection("Coupons")
                                .document(couponId)
                                .update("limit", String.valueOf(newLimit))
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "Coupon limit updated successfully");
                                    saveFarmDetailsToCoupon();  // Save the farm details after updating the limit
                                })
                                .addOnFailureListener(e -> Log.e(TAG, "Error updating coupon limit", e));
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error unlocking farm: " + error.toString());
                Toast.makeText(SatellitePayment.this, R.string.failed_to_unlock_farm, Toast.LENGTH_LONG).show();
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }*/


    private void saveFarmDetailsToCoupon() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Create a map for the farm details
        Map<String, Object> farmDetails = new HashMap<>();
        farmDetails.put("name", farm.getName());
        farmDetails.put("farmID", farm.getFarmID());
        farmDetails.put("area", farm.getArea());
       // farmDetails.put("crop", farm.getCrop_type());
        farmDetails.put("userID", userId);
        farmDetails.put("userVillage",userInfo.getVillage());
        farmDetails.put("userName",userInfo.getUserName());
        farmDetails.put("userContact",userInfo.getUserContact());

        // Save the farm details to a nested collection under the coupon document
        FirebaseFirestore.getInstance().collection("Coupons")
                .document(couponId)
                .collection("UsedFarms")
                .add(farmDetails)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Farm details saved to coupon successfully"))
                .addOnFailureListener(e -> Log.e(TAG, "Error saving farm details to coupon", e));
    }

/*    private void unlockFarm() {
        loadingDialog.show();

        String apiKey = getString(R.string.apiKey);
        String farmId = farm.getFarmID();
        int socketTimeout = 30000;
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        String url = "https://micro.satyukt.com/new/lockstatus?key=" + apiKey + "&farm_id="
                + farmId + "&language=mr&lockstatus=unlock&company=HelloKrushi";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Farm unlocked successfully: " + response);
                        upDateToFirebase();
                        Toast.makeText(SatellitePayment.this, R.string.farm_unlocked_successfully, Toast.LENGTH_LONG).show();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error unlocking farm: " + error.toString());
                Toast.makeText(SatellitePayment.this, R.string.failed_to_unlock_farm, Toast.LENGTH_LONG).show();
            }
        });
        stringRequest.setRetryPolicy(policy);
        queue.add(stringRequest);
    }*/

    private void upDateToFirebase() {
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("status", "paid");

        DocumentReference documentReference = FirebaseFirestore.getInstance()
                .collection("SatToFarm")
                .document(farm.getDocID());

        documentReference.update(hashMap).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    loadingDialog.dismiss();
                    Intent i = new Intent(SatellitePayment.this, FarmsListFromSat.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finishAffinity();
                }
            }
        });

    }

    @Override
    public void onPaymentError(int code, String response) {
        try {
            Log.e(TAG, "Payment failed: " + code + " " + response);
            Toast.makeText(SatellitePayment.this, "Payment failed..!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Exception in onPaymentError", e);
        }
    }

    private void getCurrentUserInfo() {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo")
                .whereEqualTo("userID", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .limit(1);
        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                for (DocumentSnapshot documentSnapshot : queryDocumentSnapshots.getDocuments()) {
                    userInfo = new UserInfo();
                    userInfo = documentSnapshot.toObject(UserInfo.class);
                    userInfo.setDocID(documentSnapshot.getId());
                }
            }
        });
    }

    private void updatePricing(double areaInAcres) {
        Log.d(TAG, "updatePricing: " + areaInAcres);

        double basePrice = 400; // INR 400 for the first acre
        if (areaInAcres > 1) {
            double additionalAreaInGunthas = (areaInAcres - 1) * 40; // convert additional acres to Gunthas
            double additionalPrice = additionalAreaInGunthas * 10; // INR 10 for each extra Guntha
            basePrice += additionalPrice;
        }

        double gst = basePrice * 0.18;
        double totalPrice = basePrice + gst;
        totalPriceInt = (int) totalPrice;

        priceTextView.setText("Rs. " + totalPriceInt + "/-");
    }


    private void validateCouponCode(String code) {
        if (code.isEmpty()) {
            Toast.makeText(SatellitePayment.this, "Please enter a coupon code", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore.getInstance().collection("Coupons")
                .whereEqualTo("type", "sat")
                .whereEqualTo("code", code)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        String subType = document.getString("subType");

                        if ("seasonal".equals(subType)) {
                            Timestamp expiryTimestamp = document.getTimestamp("expiryDate");
                            if (expiryTimestamp != null && expiryTimestamp.toDate().before(new Date())) {
                                Toast.makeText(SatellitePayment.this, "Coupon expired", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            double discountPercentage = Double.parseDouble(document.getString("discountPercentage"));  // Get the discount percentage
                            applySeasonalDiscount(discountPercentage, document.getId());  // Apply the seasonal discount
                        } else if ("FREE".equals(subType)) {
                            double maxDiscountAmount = Double.parseDouble(document.getString("discountAmount"));  // Get the max discount amount
                            double limit = Double.parseDouble(document.getString("limit"));  // Get the coupon limit
                            checkAndApplyDiscount(maxDiscountAmount, limit, document.getId(), subType);  // Apply the discount based on the max amount and limit
                        } else {
                            Toast.makeText(SatellitePayment.this, "Invalid coupon type", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SatellitePayment.this, "Invalid coupon code", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void applySeasonalDiscount(double discountPercentage, String couponId) {
        double discountAmount = totalPriceInt * (discountPercentage / 100);
        discountedPriceInt = totalPriceInt - (int) discountAmount;

        Toast.makeText(SatellitePayment.this, "Coupon applied: " + discountPercentage + "% off", Toast.LENGTH_SHORT).show();

        priceTextView.setText("Rs. " + discountedPriceInt + "/- (Discounted)");

        // Store the coupon ID for further processing
        this.couponId = couponId;
        this.newLimit = -1;  // No limit update for seasonal coupons
    }



    private void checkAndApplyDiscount(double maxDiscountAmount, double limit, String couponId, String subType) {
        if (limit <= 0) {
            Toast.makeText(SatellitePayment.this, "Coupon expired", Toast.LENGTH_SHORT).show();
            return;
        }

        double discountAmount = Math.min(maxDiscountAmount, limit);
        applyDiscount(discountAmount, couponId, limit - discountAmount, subType);
    }


    private void applyDiscount(double discountAmount, String couponId, double newLimit, String subType) {
        discountedPriceInt = totalPriceInt;

        if (totalPriceInt > discountAmount) {
            discountedPriceInt = totalPriceInt - (int) discountAmount;
            Toast.makeText(SatellitePayment.this, "Coupon applied: Rs. " + discountAmount + " off", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(SatellitePayment.this, "Coupon applied: Rs. " + totalPriceInt + " off", Toast.LENGTH_SHORT).show();
            discountedPriceInt = 0;  // User doesn't need to pay anything if the discount covers the total price
            pay.setText("Unlock Free");  // Update the button text
        }

        priceTextView.setText("Rs. " + discountedPriceInt + "/- (Discounted)");

        // Store the new limit and coupon ID to update after unlocking the farm
        this.newLimit = newLimit;
        this.couponId = couponId;
    }




    /*    private void validateCouponCode(String code) {
        if (code.isEmpty()) {
            Toast.makeText(SatellitePayment.this, "Please enter a coupon code", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore.getInstance().collection("Coupons")
                .whereEqualTo("type", "sat")
                .whereEqualTo("code", code)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        if ("FREE".equals(document.getString("subType"))) {
                            double maxDiscountAmount = Double.parseDouble(document.getString("discountAmount"));  // Get the max discount amount
                            applyDiscount(maxDiscountAmount);  // Apply the discount based on the max amount
                        } else {
                            Toast.makeText(SatellitePayment.this, "Invalid coupon type", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SatellitePayment.this, "Invalid coupon code", Toast.LENGTH_SHORT).show();
                    }
                });
    }*/
/*    private void applyDiscount(double maxDiscountAmount) {
        discountedPriceInt = totalPriceInt;

        if (totalPriceInt > maxDiscountAmount) {
            discountedPriceInt = totalPriceInt - (int) maxDiscountAmount;
            Toast.makeText(SatellitePayment.this, "Coupon applied: Rs. " + maxDiscountAmount + " off", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(SatellitePayment.this, "Coupon applied: Rs. " + totalPriceInt + " off", Toast.LENGTH_SHORT).show();
            discountedPriceInt = 0;  // User doesn't need to pay anything if the discount covers the total price
            pay.setText("Unlock Free");  // Update the button text
        }

        priceTextView.setText("Rs. " + discountedPriceInt + "/- (Discounted)");
    }*/



 /*   private void applyDiscount() {
        double discountAmount = totalPriceInt * (discountPercentage / 100);
        discountedPriceInt = totalPriceInt - (int) discountAmount;
        priceTextView.setText("Rs. " + discountedPriceInt + "/- (Discounted)");
        Toast.makeText(SatellitePayment.this, "Coupon applied: " + discountPercentage + "% off", Toast.LENGTH_SHORT).show();
    }*/
}
