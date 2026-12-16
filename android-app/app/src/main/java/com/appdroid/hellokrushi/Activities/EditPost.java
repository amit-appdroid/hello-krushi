package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Holder.PostHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.HashMap;
import java.util.Locale;

public class EditPost extends AppCompatActivity {

    private String key;
    private PostHolder postHolder;

    private ImageView back;
    private RoundedImageView postPhoto;
    Button upload;
    private EditText caption;
    ProgressDialog progressDialog;

    private FirebaseFirestore db = FirebaseFirestore.getInstance();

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


        setContentView(R.layout.activity_edit_post);

        progressDialog = new ProgressDialog(this);
        progressDialog.setCanceledOnTouchOutside(false);

        Intent i =getIntent();
        key = i.getStringExtra("key");
        postHolder = (PostHolder) i.getSerializableExtra("postHolder");

        back = findViewById(R.id.back);
        postPhoto = findViewById(R.id.postPhoto);
        upload = findViewById(R.id.upload);
        caption = findViewById(R.id.caption);

        if (key.matches("editPost")){
            Glide.with(postPhoto.getContext()).load(postHolder.getImgUri()).into(postPhoto);

            if (postHolder.getImgUri().equals("")){
                postPhoto.setVisibility(View.GONE);
            }
            caption.setText(postHolder.getCaption());
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                progressDialog.show();
                String newCaption = caption.getText().toString();
                HashMap<String, Object> post = new HashMap<>();
                post.put("caption",newCaption);

                db.collection("postFeedData").document(postHolder.getPostId()).update(post).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(getApplicationContext(), "Update Successful.", Toast.LENGTH_SHORT).show();
                        finish();
                        progressDialog.dismiss();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getApplicationContext(), "Update Failed. ", Toast.LENGTH_SHORT).show();
                        finish();
                        progressDialog.dismiss();
                    }
                });
            }
        });
    }
}