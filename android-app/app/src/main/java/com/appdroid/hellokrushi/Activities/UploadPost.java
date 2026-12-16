package com.appdroid.hellokrushi.Activities;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.kwabenaberko.openweathermaplib.model.common.Main;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yalantis.ucrop.UCrop;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import id.zelory.compressor.Compressor;


public class UploadPost extends AppCompatActivity {

    Uri filePathUri = null;
    Dialog progressDialog;
    Bitmap thumBitmap = null;
    byte[] thum_byte = new byte[0];

    private StorageReference storageReference;
    private FirebaseUser user;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    EditText caption;
    RoundedImageView postPhoto;
    ImageView back;
    Button upload;
    CircleImageView profilePic;
    LinearLayout uploadLayout;
    UserInfo userInfo;

    ActivityResultLauncher<String> launcher;

    TextView progressPer;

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


    @SuppressLint("WrongThread")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_upload_post);

        userInfo = new UserInfo();

        progressDialog = new Dialog(UploadPost.this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressPer = progressDialog.findViewById(R.id.per);
        progressPer.setVisibility(View.VISIBLE);
        progressDialog.setCanceledOnTouchOutside(false);
        uploadLayout = findViewById(R.id.uploadLayout);

        storageReference = FirebaseStorage.getInstance().getReference();
        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        postPhoto = findViewById(R.id.postPhoto);
        upload = findViewById(R.id.upload);
        caption= findViewById(R.id.caption);
        back = findViewById(R.id.back);

        launcher = registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
            @Override
            public void onActivityResult(Uri result) {
                startCrop(result);
            }
        });


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        uploadLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                launcher.launch("image/*");
            }
        });

        postPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                launcher.launch("image/*");
            }
        });

        upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (filePathUri != null) {
                    uploadPost();
                }else {
                    if (!caption.getText().toString().isEmpty()){
                        uploadPostOnly();
                    }else{
                        Toast.makeText(getApplicationContext(), "Please enter caption.!", Toast.LENGTH_SHORT).show();
                    }


                }
            }
        });
    }

    private void uploadPostOnly() {
        String userID = user.getUid();
        String title = caption.getText().toString();
        HashMap<String, Object> post = new HashMap<>();
        post.put("uid",userID);
        post.put("imgUri","");
        post.put("caption",title);
        post.put("date",new Timestamp(new Date()));
        //post.put("uploaderName",userInfo.getUserName());

        db.collection("postFeedData").add(post).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
            @Override
            public void onSuccess(DocumentReference documentReference) {
                Toast.makeText(getApplicationContext(), "Upload Successful.", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(UploadPost.this, MainActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                i.setAction("fromUploadPost");
                startActivity(i);
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(getApplicationContext(), "Upload Failed. ", Toast.LENGTH_SHORT).show();
            }
        });
        progressDialog.dismiss();
    }


/*    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


            if (resultCode == RESULT_OK)
            {
                filePathUri = data.getData();
                //Log.d("TAG", "onCreateView: filePath "+filePathUri);
                if (filePathUri != null) {
                  Log.d("onActivityResult", "onCreateView: insideIf"+filePathUri.getLastPathSegment());
                   // postPhoto.setImageURI(filePathUri);
                    Glide.with(postPhoto.getContext()).load(filePathUri.toString()).into(postPhoto);

                   *//* Intent intent = new Intent(UploadPost.this, UploadPost.class);
                    intent.putExtra("filePath", filePathUri.toString());
                    startActivity(intent);*//*
                 *//*   Glide.with(postPhoto.getContext()).load(filePathUri.toString()).into(postPhoto);

                    File reduceSizeFile = new File(filePathUri.getPath());
                    try {
                        thumBitmap = new Compressor(this)
                                .setMaxHeight(450)
                                .setMaxWidth(400)
                                .setQuality(90)
                                .compressToBitmap(reduceSizeFile);
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    //postPhoto.setImageURI(filePathUri);
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    thumBitmap.compress(Bitmap.CompressFormat.JPEG,75,byteArrayOutputStream);
                    thum_byte = byteArrayOutputStream.toByteArray();
                    Glide.with(postPhoto.getContext()).load(filePathUri.toString()).into(postPhoto);*//*

                }

            }else if (resultCode == 1)
            {

            }
        }*/


    private void startCrop(Uri imageUri) {
        if (imageUri != null){
            String desctinationFileNAme = imageUri.getLastPathSegment()+".jpg";
            UCrop uCrop = UCrop.of(imageUri, Uri.fromFile(new File(UploadPost.this.getCacheDir(), desctinationFileNAme)));

            uCrop.withAspectRatio(1,1);
            filePathUri = UCrop.getOutput(uCrop.getIntent(UploadPost.this));

            Glide.with(postPhoto.getContext()).load(filePathUri.toString()).into(postPhoto);
            postPhoto.setVisibility(View.VISIBLE);
            uploadLayout.setVisibility(View.GONE);

            uCrop.start(UploadPost.this);
        }
    }

    private void uploadPost() {

        progressDialog.show();

        File reduceSizeFile = new File(filePathUri.getPath());
        try {
            thumBitmap = new Compressor(this)
                    .setMaxHeight(450)
                    .setMaxWidth(400)
                    .setQuality(90)
                    .compressToBitmap(reduceSizeFile);
        }catch (Exception e){
            e.printStackTrace();
        }

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        thumBitmap.compress(Bitmap.CompressFormat.JPEG,75,byteArrayOutputStream);
        thum_byte = byteArrayOutputStream.toByteArray();


        final StorageReference path = storageReference.child("postPhotos").child(filePathUri.getLastPathSegment());
        path.putBytes(thum_byte).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot) {
                double progress=(100* snapshot.getBytesTransferred())/snapshot.getTotalByteCount();
                int a= (int) progress;

                progressPer.setText("Uploading : "+a+"%");
            }
        }).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                path.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        String downloadUri = String.valueOf(uri);
                        String userID = user.getUid();
                        String title = caption.getText().toString();
                        HashMap<String, Object> post = new HashMap<>();
                        post.put("uid",userID);
                        post.put("imgUri",downloadUri);
                        post.put("caption",title);
                        post.put("date",new Timestamp(new Date()));
                        //post.put("uploaderName",userInfo.getUserName());

                        db.collection("postFeedData").add(post).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override
                            public void onSuccess(DocumentReference documentReference) {
                                Toast.makeText(getApplicationContext(), "Upload Successful.", Toast.LENGTH_SHORT).show();
                                Intent i = new Intent(UploadPost.this, MainActivity.class);
                                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                i.setAction("fromUploadPost");
                                startActivity(i);
                                finish();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(getApplicationContext(), "Upload Failed. ", Toast.LENGTH_SHORT).show();
                            }
                        });
                        progressDialog.dismiss();
                    }
                });
            }
        });
    }
}