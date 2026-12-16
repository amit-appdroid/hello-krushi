package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Activities.OTP.OtpReceivedInterface;
import com.appdroid.hellokrushi.Activities.OTP.SmsBroadcastReceiver;
import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.MainActivity;
import com.appdroid.hellokrushi.R;
import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.StorageReference;


import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class VerifyOTP extends AppCompatActivity {
    Button verifyBTN;
    EditText otp;
    TextView codeTime;
    UserInfo userData;
    Uri filePathUri;
  //  ProgressDialog progressDialog;

    Dialog dialogForRegistration;

    TextView register;
    String codeFromServer,key;
    SmsBroadcastReceiver mSmsBroadcastReceiver;
    private StorageReference storageReference;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    String userContactNumberForResend;
    Dialog resendOTPDialog;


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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences("Lang",MODE_PRIVATE);
        String localeName = sharedPreferences.getString("lang","mr");
        changeLocale(localeName);

        setContentView(R.layout.activity_verify_otp);
        mSmsBroadcastReceiver = new SmsBroadcastReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SmsRetriever.SMS_RETRIEVED_ACTION);

        resendOTPDialog = new Dialog(VerifyOTP.this);
        resendOTPDialog.setContentView(R.layout.progress_dialog);

        Intent i =getIntent();
        key = i.getStringExtra("key");
        codeFromServer = i.getStringExtra("code");
        if (key.equals("register")){
            userData = (UserInfo) i.getSerializableExtra("userData");
        }else {
            userContactNumberForResend =   i.getStringExtra("contactNumber");
        }

        getApplicationContext().registerReceiver(mSmsBroadcastReceiver, intentFilter);
        verifyBTN = findViewById(R.id.verifyBTN);
        otp = findViewById(R.id.otp);
        codeTime = findViewById(R.id.codeTime);
        register = findViewById(R.id.register);

        dialogForRegistration = new Dialog(VerifyOTP.this);
        dialogForRegistration.setContentView(R.layout.progress_dialog);

        startSMSListener();

        new CountDownTimer(60000, 1000) {

            public void onTick(long millisUntilFinished) {
                codeTime.setText("Remaining Time : " + millisUntilFinished / 1000+"s");
                //here you can have your logic to set text to edittext
            }

            public void onFinish() {
                codeTime.setText("Resend OTP");
            }

        }.start();

        codeTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (codeTime.getText().toString().equals("Resend OTP")){
                    allAboutResendOtp();
                }
            }
        });

        register.setText(Html.fromHtml(getString(R.string.if_you_ve_not_registered_yet_then_u_click_here_u_to_get_registered)));
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), RegisterActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP & Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();
            }
        });

        verifyBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (otp.getText().toString().length() == 6){

                    dialogForRegistration.show();
                //    progressDialog.show();
                    codeVerification();
                }else {
                    Toast.makeText(VerifyOTP.this, "Enter OTP", Toast.LENGTH_SHORT).show();
                }
            }
        });

        mSmsBroadcastReceiver.setOnOtpListeners(new OtpReceivedInterface() {
            @Override
            public void onOtpReceived(String otsp) {
                String otpFromMassage = otsp.substring(0, 6);
                otp.setText(otpFromMassage);
                codeVerification();
            }

            @Override
            public void onOtpTimeout() {
                Log.d("SSSSSSSSAAAAA", "time  out: ");
            }
        });

    }

    private void allAboutResendOtp() {

        resendOTPDialog.show();

        if (key.equals("register")){
            userContactNumberForResend  = userData.getUserContact();
        }

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                .setPhoneNumber("+91"+userContactNumberForResend)       // Phone number to verify
                .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                .setActivity(this)                 // Activity (for callback binding)
                .setCallbacks(mCallbacks)
                .setForceResendingToken(LoginActivity.saveForLaterToken)// OnVerificationStateChangedCallbacks
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onVerificationCompleted(PhoneAuthCredential credential) {
            Toast.makeText(VerifyOTP.this, "Complete", Toast.LENGTH_SHORT).show();
            resendOTPDialog.dismiss();
        }

        @Override
        public void onVerificationFailed(FirebaseException e) {

            resendOTPDialog.dismiss();
            Log.d("AAAAAAAAAAAAS", "onVerificationFailed: "+e.getLocalizedMessage());
            Toast.makeText(VerifyOTP.this, "Failed...", Toast.LENGTH_SHORT).show();

        }

        @Override
        public void onCodeSent(@NonNull String verificationId,
                               @NonNull PhoneAuthProvider.ForceResendingToken token) {

            Toast.makeText(VerifyOTP.this, "OTP Sent Successfully", Toast.LENGTH_SHORT).show();

            new CountDownTimer(60000, 1000) {

                public void onTick(long millisUntilFinished) {

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            codeTime.setText("Remaining Time : " + millisUntilFinished / 1000+"s");
                        }
                    });

                    //here you can have your logic to set text to edittext
                }

                public void onFinish() {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            codeTime.setText("Resend OTP");
                        }
                    });


                }

            }.start();

            resendOTPDialog.dismiss();
            codeFromServer = verificationId;
        }
    };


    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {

                    FirebaseMessaging.getInstance().subscribeToTopic("news").addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Log.d("Subscribe", "subscribe to topic: ");
                        }
                    });

                    if (key.equals("register")) {

                        //uploadNewPic(Uri.parse(userData.getUserProfilePic()));

                      uploadWithoutPic();
                    }else{

                        Intent intent = new Intent(VerifyOTP.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);

                        dialogForRegistration.dismiss();
                        finish();
                        Log.d("SSSSSSSSAAAAA", "onComplete: "+"Login with allready");
                    }

                }else {
                    Toast.makeText(VerifyOTP.this, "Login Failed.", Toast.LENGTH_SHORT).show();
                  //  progressDialog.dismiss();
                    dialogForRegistration.dismiss();
                }

            }
        });
    }

    private void uploadWithoutPic() {
        dialogForRegistration.show();
       /// progressDialog.show();
        final HashMap<String, Object> userInfo = new HashMap<>();
        userInfo.put("userID", FirebaseAuth.getInstance().getCurrentUser().getUid());
        userInfo.put("userName", userData.getUserName());
        userInfo.put("userContact", userData.getUserContact());
        userInfo.put("age",userData.getAge());
        userInfo.put("userProfilePic",userData.getUserProfilePic());
        userInfo.put("date", new Timestamp(new Date()));
        userInfo.put("keywords",userData.getKeywords());
        userInfo.put("district",userData.getDistrict());
        userInfo.put("tahsil",userData.getTahsil());
        userInfo.put("village",userData.getVillage());
        userInfo.put("shetiCount",0);
        userInfo.put("userGender",userData.getUserGender());
        userInfo.put("userType",userData.getUserType());

        db.collection("Userinfo").add(userInfo).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull @NotNull Task<DocumentReference> task) {

                Toast.makeText(VerifyOTP.this, "User Registered..", Toast.LENGTH_SHORT).show();
                SharedPreferences.Editor editor = getSharedPreferences("userData", MODE_PRIVATE).edit();
                editor.putString("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
                editor.putString("userName", userData.getUserName());
                editor.putString("userContact", userData.getUserContact());
                editor.putString("userProfilePic", "");
                editor.putString("district",userData.getDistrict());
                editor.putString("tahsil",userData.getTahsil());
                editor.putString("village",userData.getVillage());
                editor.apply();

                String docId = task.getResult().getId();
                saveToFirebaseProfile(docId);

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull @NotNull Exception e) {
                Toast.makeText(VerifyOTP.this, "User Registration Failed..", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(getApplicationContext(), RegisterActivity.class));
                //progressDialog.dismiss();
                dialogForRegistration.dismiss();
                finish();
            }
        });
    }

    private void saveToFirebaseProfile(String docId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        UserProfileChangeRequest profileUpdates;

        profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(userData.getUserName())
                .setPhotoUri(Uri.parse(userData.getUserProfilePic()))
                .build();

        user.updateProfile(profileUpdates)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            //progressDialog.dismiss();

                            dialogForRegistration.show();
                            Intent intent = new Intent(VerifyOTP.this, FarmDetails.class);
                            intent.putExtra("docId",docId);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            //progressDialog.dismiss();
                            dialogForRegistration.dismiss();
                            finish();
                        }
                    }
                });

    }

    private void codeVerification(){
        String code = otp.getText().toString();
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(codeFromServer, code);
        signInWithPhoneAuthCredential(credential);
    }

    public void startSMSListener() {
        SmsRetrieverClient mClient = SmsRetriever.getClient(this);
        Task<Void> mTask = mClient.startSmsRetriever();
        mTask.addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override public void onSuccess(Void aVoid) {
              /*  layoutInput.setVisibility(View.GONE);
                layoutVerify.setVisibility(View.VISIBLE);*/
                //Toast.makeText(OTPActivity.this, "SMS Retriever starts", Toast.LENGTH_LONG).show();
            }
        });
        mTask.addOnFailureListener(new OnFailureListener() {
            @Override public void onFailure(@NonNull Exception e) {
                Toast.makeText(VerifyOTP.this, "Error", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void registerToRealtimeDatabase(UserInfo userData) {
        HashMap<String ,Object> hashMap = new HashMap<>();
        hashMap.put("contact","+91"+userData.getUserContact());
        hashMap.put("name",userData.getUserName());

        Log.d("SSSSSSSSAAAAA", "Inside Realtime");

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("UserMobile");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                databaseReference.setValue(hashMap);
               // progressDialog.dismiss();
                dialogForRegistration.dismiss();


                Log.d("SSSSSSSSAAAAA", "Registered..");
                Intent intent = new Intent(VerifyOTP.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                // after adding this data we are showing toast message.
                Toast.makeText(VerifyOTP.this, "data added", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // if the data is not added or it is cancelled then
                // we are displaying a failure toast message.
                Toast.makeText(VerifyOTP.this, "Fail to add data " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

}