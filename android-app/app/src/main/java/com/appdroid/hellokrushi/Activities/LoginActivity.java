package com.appdroid.hellokrushi.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.appdroid.hellokrushi.Holder.UserInfo;
import com.appdroid.hellokrushi.R;
import com.appdroid.hellokrushi.SignInWithGoogle.LoginWIthGoogle;
import com.appdroid.hellokrushi.Utils.ConnectionReceiver;
import com.google.android.gms.auth.api.credentials.Credential;
import com.google.android.gms.auth.api.credentials.Credentials;
import com.google.android.gms.auth.api.credentials.CredentialsApi;
import com.google.android.gms.auth.api.credentials.HintRequest;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.hbb20.CountryCodePicker;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {

    Button sendOTP;
    EditText edMobileNum;
    private UserInfo userData;
    String key ,mobileNumber;
    TextView register;
    private final static int RESOLVE_HINT = 1011;
    Dialog progressDialog;
    EditText contryCode;

    CountryCodePicker countryCodePicker;

    BroadcastReceiver broadcastReceiver;

    public static PhoneAuthProvider.ForceResendingToken saveForLaterToken;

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

        setContentView(R.layout.activity_login);

        broadcastReceiver = new ConnectionReceiver();
        registerNetworkBroadcast();

        Intent i =getIntent();
        key = i.getStringExtra("key");

        Log.d("TAG", "onSuccess: "+key);
        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.setCanceledOnTouchOutside(false);

        contryCode = findViewById(R.id.contryCode);
        countryCodePicker = findViewById(R.id.countryCodePicker);

        sendOTP = findViewById(R.id.sendOTP);
        edMobileNum = findViewById(R.id.edMobileNum);
        register = findViewById(R.id.register);

        if (i.getStringExtra("fromResend") != null){
            progressDialog.show();
            if (key.equals("register")){
                userData = (UserInfo) i.getSerializableExtra("userData");
                contryCode.setText(i.getStringExtra("c_code"));
                edMobileNum.setText(userData.getUserContact());
                edMobileNum.setEnabled(false);

                getVerificationCode(contryCode.getText().toString()+userData.getUserContact());
            }else {
                mobileNumber = i.getStringExtra("contact");

                contryCode.setText(i.getStringExtra("c_code"));
                edMobileNum.setText(mobileNumber);
                edMobileNum.setEnabled(false);
                progressDialog.show();
                sendOTP.setEnabled(false);
                //  getVerificationCode("+91"+edMobileNum.getText().toString());
                getVerificationCode(contryCode.getText().toString() + mobileNumber);
            }

        }else {
            if (key.equals("register")){
                userData = (UserInfo) i.getSerializableExtra("userData");
                contryCode.setText(i.getStringExtra("c_code"));
                edMobileNum.setText(userData.getUserContact());
                edMobileNum.setEnabled(false);
                if (edMobileNum.getText().toString().length() == 10 && !contryCode.getText().toString().isEmpty()){
                    progressDialog.show();
                    sendOTP.setEnabled(false);
                    // getVerificationCode("+91"+edMobileNum.getText().toString());
                    getVerificationCode(contryCode.getText().toString()+userData.getUserContact());
                }else {
                    if (contryCode.getText().toString().isEmpty()){
                        Toast.makeText(LoginActivity.this, "please enter country code", Toast.LENGTH_SHORT).show();
                    }else {
                        Toast.makeText(LoginActivity.this, getString(R.string.contact_number_must_be_10_digits), Toast.LENGTH_SHORT).show();
                    }

                }
            }else {

                mobileNumber = i.getStringExtra("contact");

                if (mobileNumber != null) {

                    contryCode.setText(i.getStringExtra("c_code"));
                    edMobileNum.setText(mobileNumber);
                    edMobileNum.setEnabled(false);
                    progressDialog.show();
                    sendOTP.setEnabled(false);
                    //  getVerificationCode("+91"+edMobileNum.getText().toString());
                    getVerificationCode(contryCode.getText().toString() + mobileNumber);
                }
            }
        }

        register.setText(Html.fromHtml(getString(R.string.registration_click_here)));
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Intent i = new Intent(getApplicationContext(), RegisterActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP & Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish()*/;

                Intent intent = new Intent(LoginActivity.this, LoginWIthGoogle.class);
                intent.putExtra("key","");
                startActivity(intent);
                finish();

            }
        });

        edMobileNum.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    try {
                        phoneSelection();
                    }catch (Exception e){
                        Toast.makeText(LoginActivity.this, "No phone numbers found", Toast.LENGTH_LONG).show();
                    }

                }
            }
        });

        sendOTP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                mobileNumber = edMobileNum.getText().toString();
                Log.d("TAG", "Mobile NO: "+mobileNumber);
                int length = mobileNumber.length();
                Log.d("SSSSSSSSAAAAA", "I'm in send Otp...");
                if (mobileNumber.isEmpty() || length != 10 ){

                    Toast.makeText(LoginActivity.this, getString(R.string.please_enter_valid_mobile_number), Toast.LENGTH_SHORT).show();
                    edMobileNum.requestFocus();
                    return;
                }else{
                    // getVerificationCode("+91"+mobileNumber);.
                    progressDialog.show();

                    checkIsMobileIsRegister(mobileNumber);

                }
            }
        });
    }

    private static final int CREDENTIAL_PICKER_REQUEST = 1;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CREDENTIAL_PICKER_REQUEST && resultCode == RESULT_OK) {
            Credential credentials = data.getParcelableExtra(Credential.EXTRA_KEY);
            String contact = credentials.getId().substring(3);
            edMobileNum.setText(contact);

        }
        else if (requestCode == CREDENTIAL_PICKER_REQUEST && resultCode == CredentialsApi.ACTIVITY_RESULT_NO_HINTS_AVAILABLE)
        {
            // *** No phone numbers available ***
            Toast.makeText(LoginActivity.this, "No phone numbers found", Toast.LENGTH_LONG).show();
        }


    }


    private void phoneSelection() {
        HintRequest hintRequest = new HintRequest.Builder()
                .setPhoneNumberIdentifierSupported(true)
                .build();

        PendingIntent intent = Credentials.getClient(LoginActivity.this).getHintPickerIntent(hintRequest);

        try {
            startIntentSenderForResult(intent.getIntentSender(), CREDENTIAL_PICKER_REQUEST, null, 0, 0, 0,new Bundle());
        }catch (IntentSender.SendIntentException e) {

        }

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
    protected void onDestroy() {
        super.onDestroy();
        unregisterNetwork();
    }

    private void checkIsMobileIsRegister(final String mobileNumber) {
        Query query = FirebaseFirestore.getInstance().collection("Userinfo")
                .whereEqualTo("userContact",mobileNumber);

        query.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
            @Override
            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {



                if (queryDocumentSnapshots.getDocuments().size()>0) {

                    UserInfo userInfo = queryDocumentSnapshots.getDocuments().get(0).toObject(UserInfo.class);

                    assert userInfo != null;
                    if (userInfo.getSignInMethod() != null){
                        if (userInfo.getSignInMethod().equals("google")){
                            progressDialog.dismiss();
                            Intent intent = new Intent(LoginActivity.this, LoginWIthGoogle.class);
                            intent.putExtra("key","");
                            startActivity(intent);
                        }
                    }else {
                        getVerificationCode(countryCodePicker.getSelectedCountryCodeWithPlus()+mobileNumber);
                    }

                }else {
                    Toast.makeText(LoginActivity.this, getString(R.string.create_an_account_to_get_registered), Toast.LENGTH_SHORT).show();
                    /*Intent intent = new Intent(LoginActivity.this,RegisterActivity.class);
                    intent.setAction("fromLogin");
                    intent.putExtra("contactNumber",edMobileNum.getText().toString());
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();*/
                    progressDialog.dismiss();
                    Intent intent = new Intent(LoginActivity.this, LoginWIthGoogle.class);
                    intent.putExtra("key","");
                    startActivity(intent);

                }
            }
        });

    }

    private void getVerificationCode(String phoneNo){
        Log.d("GGGGGGGGG", "getVerificationCode: "+phoneNo);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                .setPhoneNumber(phoneNo)       // Phone number to verify
                .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                .setActivity(this)                 // Activity (for callback binding)
                .setCallbacks(mCallbacks)          // OnVerificationStateChangedCallbacks
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onVerificationCompleted(PhoneAuthCredential credential) {

   /*         Intent intent = new Intent(LoginActivity.this,CreateAccount.class);
            startActivity(intent);
            finish();*/

        }

        @Override
        public void onVerificationFailed(FirebaseException e) {

            progressDialog.dismiss();
            Toast.makeText(LoginActivity.this, "Failed...", Toast.LENGTH_SHORT).show();
            Log.d("GGGGGGGGGGG", "onVerificationFailed: +"+e.getLocalizedMessage());

            if (e instanceof FirebaseAuthInvalidCredentialsException) {
                // Invalid request
                // ...
                Log.d("GGGGGGGGGGG", "onVerificationFailed: +"+e.getLocalizedMessage());
            } else if (e instanceof FirebaseTooManyRequestsException) {

                Log.d("GGGGGGGGGGG", "onVerificationFailed: +"+e.getLocalizedMessage());
            }

        }

        @Override
        public void onCodeSent(@NonNull String verificationId,
                               @NonNull PhoneAuthProvider.ForceResendingToken token) {

            saveForLaterToken = token;
            Toast.makeText(LoginActivity.this, "OTP Sent Successfully", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();

            if (key.equals("register")) {
                Log.d("SSSSSSSSAAAAA", "I'm going forward with pic...");
                Intent i = new Intent(getApplicationContext(), VerifyOTP.class);
                i.putExtra("code", verificationId);
                i.putExtra("userData", userData);
                i.putExtra("key", "register");

                startActivity(i);
            }else{
                Log.d("SSSSSSSSAAAAA", "I'm going forward only Login...");
                Intent i = new Intent(getApplicationContext(), VerifyOTP.class);
                i.putExtra("code", verificationId);
                i.putExtra("key", "onlyLogin");
                i.putExtra("contactNumber",edMobileNum.getText().toString());
                i.putExtra("mobileNumber",countryCodePicker.getSelectedCountryCodeWithPlus()+mobileNumber);

                startActivity(i);
            }
            finish();

        }
    };

}