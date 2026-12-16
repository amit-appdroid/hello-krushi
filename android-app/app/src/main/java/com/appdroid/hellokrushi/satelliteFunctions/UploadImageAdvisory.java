package com.appdroid.hellokrushi.satelliteFunctions;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.RetryPolicy;
import com.android.volley.toolbox.Volley;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.satelliteFunctions.Holder.FarmDetails;
import com.makeramen.roundedimageview.RoundedImageView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class UploadImageAdvisory extends AppCompatActivity {

    ImageView back;
    FarmDetails farmDetails;

    private Bitmap bitmap;
    private Button  btnSubmit;
    EditText comment,phoneNumber;
    SharedPreferences sharedPreferences;
    Dialog progressDialog;
    RoundedImageView imageView;

    LinearLayout btnSelectImage;

    Dialog massageDialog;
    Button okButton;

    String  TAG = "UploadImageAdvisoryTAG";
    private static final int PICK_IMAGE_REQUEST = 1;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);
        setContentView(R.layout.activity_upload_image_advisory);
        back = findViewById(R.id.back);

        sharedPreferences = getSharedPreferences("userData", MODE_PRIVATE);
        sharedPreferences.getString("userContact","");


        farmDetails = getIntent().getParcelableExtra("FARM_DETAILS");


        progressDialog = new Dialog(UploadImageAdvisory.this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCancelable(false);


        massageDialog = new Dialog(UploadImageAdvisory.this);
        massageDialog.setContentView(R.layout.image_advisory_massage_dialog);
        massageDialog.setCancelable(false);
        okButton = massageDialog.findViewById(R.id.okButton);

        imageView = findViewById(R.id.imagePreview);

        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSubmit = findViewById(R.id.btnSubmit);
        comment = findViewById(R.id.comment);
        phoneNumber = findViewById(R.id.phoneNumber);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        phoneNumber.setText(sharedPreferences.getString("userContact",""));
        btnSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage();
            }
        });
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                uploadImage();
            }
        });


        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (massageDialog.isShowing()) {
                    massageDialog.dismiss();
                }

                // Finish the current activity to go back to the previous activity
                finish();
            }
        });
    }

    private void uploadImage() {
        if (bitmap == null) {
            Toast.makeText(this, R.string.please_select_an_image_first, Toast.LENGTH_SHORT).show();
            return;
        }

        // Check for empty fields
        if (phoneNumber.getText().toString().isEmpty()) {
            phoneNumber.setError(getString(R.string.mobile_number_is_required));
            phoneNumber.requestFocus();
            return;
        }

        if (comment.getText().toString().isEmpty()) {
            comment.setError(getString(R.string.comment_cannot_be_empty));
            comment.requestFocus();
            return;
        }


        progressDialog.show();

        int socketTimeout = 30000;  // 30 seconds. You can change it to a suitable value based on your need.
        RetryPolicy policy = new DefaultRetryPolicy(socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        String url = "https://micro.satyukt.com/save/image";
        Map<String, String> params = new HashMap<>();

        params.put("farm_id", farmDetails.getFarmId());
        params.put("comment", comment.getText().toString());
        params.put("img_id", UUID.randomUUID().toString().substring(0,4));
        params.put("croptype", farmDetails.getCropType());
        params.put("query_id", UUID.randomUUID().toString().substring(0,4));
        params.put("phone", phoneNumber.getText().toString());
        params.put("key", getString(R.string.apiKey));

        // Convert bitmap to byte array
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
        byte[] imageData = byteArrayOutputStream.toByteArray();

        Map<String, VolleyMultipartRequest.DataPart> dataPartMap = new HashMap<>();
        dataPartMap.put("image", new VolleyMultipartRequest.DataPart(UUID.randomUUID().toString().substring(0,10)+".jpg", imageData, "image/jpeg"));

        VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, url, null, params, dataPartMap,
                response -> {
                    // handle the response
                    String responseData = new String(response.data, StandardCharsets.UTF_8);
                    Toast.makeText(UploadImageAdvisory.this, "Upload successful", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Response: " + responseData);

                    massageDialog.show();

                    progressDialog.dismiss();
                },
                error -> {
                    // handle error
                    Toast.makeText(UploadImageAdvisory.this, "Upload failed: " + error.toString(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error: " + error.toString());
                    progressDialog.dismiss();
                });
        request.setRetryPolicy(policy);

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }


    private void selectImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri filePath = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), filePath);
                imageView.setImageBitmap(bitmap);
                btnSelectImage.setVisibility(View.GONE);
                imageView.setVisibility(View.VISIBLE);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}