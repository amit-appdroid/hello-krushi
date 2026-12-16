package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Adepters.ImageAdvisoryAdapter;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.ImageAdvisoryModel;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class ImageAdvisoryActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView imageView, back;
    private RelativeLayout notFoundLayout;

    FarmDetails farmDetails;;

    String TAG = "ImageAdvisoryActivityTAG";

    Dialog progressDialog;
    SharedPreferences sharedPreferences;

    private RecyclerView recyclerView;
    private ImageAdvisoryAdapter adapter;
    private List<ImageAdvisoryModel> imageAdvisories;

    ImageView addImages;
    ShimmerFrameLayout shimmerEffect;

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
        setContentView(R.layout.activity_image_advisory);

        back = findViewById(R.id.back);
        addImages = findViewById(R.id.addImages);
        shimmerEffect = findViewById(R.id.shimmerEffect);
        shimmerEffect.startShimmer();

        sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        sharedPreferences.getString("userContact","");

        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");
        progressDialog = new Dialog(ImageAdvisoryActivity.this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCancelable(false);

        notFoundLayout = findViewById(R.id.notFoundLayout);
        imageView = findViewById(R.id.imagePreview);

        try {

            if (getIntent().getStringExtra("DEMO").equals("YES")){
                addImages.setVisibility(View.GONE);
            }
        }catch (Exception e){
        }

        addImages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ImageAdvisoryActivity.this,UploadImageAdvisory.class);
                i.putExtra("FARM_DETAILS",farmDetails);
                startActivity(i);
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        imageAdvisories = new ArrayList<>();
        adapter = new ImageAdvisoryAdapter(this, imageAdvisories);
        recyclerView.setAdapter(adapter);

        fetchData();
    }
    private void fetchImageUrls() {
        String url = "https://micro.satyukt.com/retrieve/image?farm_id=" + farmDetails.getFarmId(); // Assuming farmId is known
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        Map<String, String> imageMap = new HashMap<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            String imageName = jsonObject.optString("Image_Name");
                            String imageUrl = jsonObject.optString("Image_URL");
                            imageMap.put(imageName, imageUrl);
                        }

                        // Update model objects with their image URLs
                        for (ImageAdvisoryModel model : imageAdvisories) {
                            if (imageMap.containsKey(model.getImgName())) {
                                model.setImageURL(imageMap.get(model.getImgName()));
                            }
                        }

                        adapter.notifyDataSetChanged();
                        progressDialog.dismiss();
                    } catch (JSONException e) {
                        Log.e("ImageAdvisoryActivity", "JSON Parsing error", e);
                        Log.d(TAG, "JSON Parsing error: "+e.getLocalizedMessage());
                        progressDialog.dismiss();
                    }
                }
                , new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "onErrorResponse: "+error.getLocalizedMessage());
                progressDialog.dismiss();
            }
        });
        request.setRetryPolicy(policy);
        queue.add(request);
    }

    private void fetchData() {
       // progressDialog.show();

        String url = "https://micro.satyukt.com/user/get/image/advisory?key="+getString(R.string.apiKey)+"&farm_id="+farmDetails.getFarmId();
       // String url = "https://micro.satyukt.com/user/get/image/advisorya?key=9iQmP5MpxekitLp7O04PmTjLEHIo5pJW7rMEAC6EIzM=7OzZrvSjjLKcfOSMdsMjvk76_An0r7QEbSJLimfZ_FQ=&farm_id=76687";
        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            ImageAdvisoryModel imageAdvisory = new ImageAdvisoryModel(
                                    jsonObject.optString("SKU"),
                                    jsonObject.optString("crop_name"),
                                    jsonObject.optString("description"),
                                    jsonObject.optString("disease_name"),
                                    jsonObject.optString("disease_solution"),
                                    jsonObject.optString("farm_id"),
                                    jsonObject.optString("img_id"),
                                    jsonObject.optString("img_name"),
                                    jsonObject.optString("nutrient_deficiency"),
                                    jsonObject.optString("nutrient_management"),
                                    jsonObject.optString("pest_name"),
                                    jsonObject.optString("pest_solution"),
                                    jsonObject.optString("status")
                            );
                            imageAdvisories.add(imageAdvisory);

                            if (imageAdvisories != null){
                                recyclerView.setVisibility(View.VISIBLE);
                                notFoundLayout.setVisibility(View.GONE);


                            }else {
                                recyclerView.setVisibility(View.GONE);
                                notFoundLayout.setVisibility(View.VISIBLE);
                            }

                            shimmerEffect.setVisibility(View.GONE);

                            fetchImageUrls();
                        }

                        Log.d(TAG, "CHETAN_GIRNRE: "+imageAdvisories.size());

                    } catch (JSONException e) {
                        Log.e("CHETAN_GIRNRE", "JSON Parsing error", e);
                       // Toast.makeText(this, "Failed to parse data", Toast.LENGTH_LONG).show();
                        progressDialog.dismiss();
                        shimmerEffect.setVisibility(View.GONE);


                        notFoundLayout.setVisibility(View.VISIBLE);

                    }
                },
                error -> {
                    Log.e("CHETAN_GIRNRE", "Volley error"+error.getLocalizedMessage());
                    progressDialog.dismiss();
                    shimmerEffect.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to fetch data", Toast.LENGTH_LONG).show();
                }
        );
        request.setRetryPolicy(policy);
        queue.add(request);
    }
    
}