package com.appdroid.hellokrushi.mahabhumi;

import static com.appdroid.hellokrushi.DownloadSaatBaaraUtara.FinalResultActivity.getRandomString;

import android.app.ProgressDialog;
import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.ParcelFileDescriptor;
import android.text.InputType;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.print.PrintHelper;

import com.appdroid.hellokrushi.DownloadSaatBaaraUtara.FinalResultActivity;
import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.Holder.VillageHolder;
import com.appdroid.hellokrushi.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.github.chrisbanes.photoview.PhotoView;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.vision.Frame;
import com.google.android.gms.vision.text.TextBlock;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.skyhope.textrecognizerlibrary.TextScanner;
import com.skyhope.textrecognizerlibrary.callback.TextExtractCallback;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MahabhumiActivity extends AppCompatActivity {

    private WebView webView;
    private Spinner districtSpinner, talukaSpinner;
    private List<DistrictHolder> districtList = new ArrayList<>();
    private List<TalukaHolder> talukaList = new ArrayList<>();
    private ArrayAdapter<String> districtAdapter, talukaAdapter;



    private Spinner villageSpinner;
    private List<VillageHolder> villageList = new ArrayList<>();
    private ArrayAdapter<String> villageAdapter;

    private RadioGroup searchTypeGroup;
    private EditText searchInput;
    private Button searchButton;


    private Spinner surveyResultSpinner;
    private ArrayAdapter<String> surveyResultAdapter;
    private List<String> surveyResultList = new ArrayList<>();
    TextScanner textScanner;

    private ImageView captchaImageView;
    private EditText captchaInput;
    private Button captchaSubmitButton;


    ImageView mainImage;


    String TAG = "MahabhumiActivityTAG";

    private ProgressDialog progressDialog;


    private RelativeLayout imageZoomLayout;
    private PhotoView zoomImageView;
    private Button btnPrintZoomImage;


    NestedScrollView scrollView;

    ImageView backButton ;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mahabhumi);

        imageZoomLayout = findViewById(R.id.imageZoomLayout);
        zoomImageView = findViewById(R.id.zoomImageView);
        btnPrintZoomImage = findViewById(R.id.btnPrintZoomImage);

        scrollView = findViewById(R.id.scrollView);


        backButton = findViewById(R.id.back);

        webView = findViewById(R.id.mahabhumiWebView);
        districtSpinner = findViewById(R.id.districtSpinner);
        talukaSpinner = findViewById(R.id.talukaSpinner);

        villageSpinner = findViewById(R.id.villageSpinner);

        searchTypeGroup = findViewById(R.id.searchTypeGroup);
        searchInput = findViewById(R.id.searchInput);
        searchButton = findViewById(R.id.searchButton);

        mainImage = findViewById(R.id.mainImage);
        surveyResultSpinner = findViewById(R.id.surveyResultSpinner);

        textScanner =  TextScanner.getInstance(MahabhumiActivity.this)
                .init();

        textScanner.load(Uri.parse("https://www.moderatecontent.com/img/sample_text.png")).getCallback(new TextExtractCallback() {
            @Override
            public void onGetExtractText(List<String> list) {

            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


   /*     RadioGroup typeRadioGroup = findViewById(R.id.radioGroup); // update if radioGroup doesn't have an id
        RadioButton radio8A = findViewById(R.id.radio8A);
        RadioButton radio712 = findViewById(R.id.radio712);

// default selected (7/12 is already selected in WebView)
        radio712.setChecked(true);

// add listener
        typeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio8A) {
                injectTypeSelection("1"); // For 8A
            } else if (checkedId == R.id.radio712) {
                injectTypeSelection("0"); // For 7/12
            }
        });*/



        //   detectFromBitmap(null);

    //    recognizeTextFromUri(Uri.parse("https://firebasestorage.googleapis.com/v0/b/ai-search-e7e28.firebasestorage.app/o/download.png?alt=media&token=aaa578a4-4da3-42a1-ae54-4a7d287da795"));


        captchaImageView = findViewById(R.id.captchaImageView);
        captchaInput = findViewById(R.id.captchaInput);
        captchaSubmitButton = findViewById(R.id.captchaSubmitButton);



        searchTypeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            switch (checkedId) {
                case R.id.searchBySurveyNumber:
                    injectSearchType("0"); // 0 is index for सर्वे नंबर

                    searchInput.setInputType(InputType.TYPE_CLASS_NUMBER); // 📌 Numeric input

                    break;
                case R.id.searchByFirstName:
                    injectSearchType("1");
                    searchInput.setInputType(InputType.TYPE_CLASS_TEXT); // 🧑 Name input

                    injectSelectSearchType("3");   // पहिल्या नाव
                    break;
                case R.id.searchByMiddleName:
                    injectSearchType("2");
                    injectSelectSearchType("4");   // मधले नाव
                    break;
                case R.id.searchByLastName:
                    injectSearchType("3");
                    searchInput.setInputType(InputType.TYPE_CLASS_TEXT); // 🧑 Name input

                    injectSelectSearchType("5");   // आडनाव
                    break;
            }
            searchInput.setSelection(searchInput.getText().length());
        });


        searchButton.setOnClickListener(v -> {
            String inputText = searchInput.getText().toString().trim();
            if (!inputText.isEmpty()) {
                int checkedId = searchTypeGroup.getCheckedRadioButtonId();

                if (checkedId == R.id.searchBySurveyNumber) {
                    injectSurveyNumberAndSearch(inputText);
                } else {
                    injectNameAndSearch(inputText);
                }

                showLoading("Fetching search results...");
                waitForSurveyResultReady(() -> {
                    extractSurveyResults();
                    hideLoading();
                });

            }
        });



        captchaSubmitButton.setOnClickListener(v -> {
            String captchaText = captchaInput.getText().toString().trim();
            if (!captchaText.isEmpty()) {
                showLoading("Submitting captcha...");
                injectCaptchaText(captchaText);

                new Handler(Looper.getMainLooper()).postDelayed(this::clickSubmitButton, 800);
            }
        });





        showLoading("Loading page...");



        setupWebView();
        webView.loadUrl("https://bhulekh.mahabhumi.gov.in/");
    }


    private void showLoading(String message) {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(this);
            progressDialog.setCancelable(false);
        }
        progressDialog.setMessage(message);
        progressDialog.show();
    }

    private void hideLoading() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void injectTypeSelection(String index) {
        String js = "(function() {" +
                "var radio = document.getElementById('ContentPlaceHolder1_rbtnSelectType_" + index + "');" +
                "if (radio) {" +
                "  radio.checked = true;" +
                "  radio.click();" +
                "}" +
                "})();";
        webView.evaluateJavascript(js, null);
    }




    private void injectCaptchaText(String captchaText) {
        String escapedCaptcha = captchaText.replace("'", "\\'");
        String js = "document.querySelector('#ContentPlaceHolder1_txtcaptcha').value = '" + escapedCaptcha + "';";
        webView.evaluateJavascript(js, null);
    }

    private void clickSubmitButton() {
        String js = "document.querySelector('#ContentPlaceHolder1_btnmainsubmit').click();";
        webView.evaluateJavascript(js, null);

        new Handler(Looper.getMainLooper()).postDelayed(this::loadPCImageFromWebView, 4000);

    }




    private void extractSurveyResults() {
        String js = "(function() {" +
                "var options = document.querySelectorAll('#ContentPlaceHolder1_ddlsurveyno option');" +
                "var result = [];" +
                "for (var i = 0; i < options.length; i++) {" +
                "  if (options[i].value !== '' && options[i].value !== '--निवडा--') result.push(options[i].value);" +
                "}" +
                "return JSON.stringify(result);" +
                "})();";

        webView.evaluateJavascript(js, value -> {
            value = value.replaceAll("^\\[|\\]$", "").replaceAll("\"", "");

                    int checkedId = searchTypeGroup.getCheckedRadioButtonId();

                    if (checkedId == R.id.searchBySurveyNumber) {
                        value = value.replace("\\","").replace("[","").replace("]","");
                    }else {

                    }


            String[] surveyResults = value.split(",");

            List<String> surveyResultDisplayList = new ArrayList<>();
            List<String> surveyResultDisplayListTest = new ArrayList<>();
            surveyResultDisplayList.add("Select");  // Add "Select" as the first option
            surveyResultDisplayListTest.add("--निवडा--");

            for (String result : surveyResults) {
                Log.d("TAG", "extractSurveyResults: "+result);
                surveyResultDisplayList.add(result.trim().replace("[\\","").replace("\\]",""));
                surveyResultDisplayListTest.add(result.trim() .replace("\\","").replace("[\\","").replace("\\]","").replace("[","").replace("]",""));
            }

            // Bind the result to the spinner
            ArrayAdapter<String> surveyResultAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, surveyResultDisplayListTest);
            surveyResultAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            surveyResultSpinner.setAdapter(surveyResultAdapter);

            surveyResultSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(position -> {
                if (position == 0) return; // Skip "Select"

                String selectedValueOrignal = surveyResultDisplayList.get(position);
                String selectedValueDisplay = surveyResultDisplayListTest.get(position);

                Log.d(TAG, "extractSurveyResults: selectedValue selectedValueOrignal "+selectedValueOrignal);
                Log.d(TAG, "extractSurveyResults: selectedValue Display"+selectedValueDisplay);


                // Inject based on the search type
                if (checkedId == R.id.searchBySurveyNumber) {
                    // Direct injection for survey/gat number
                    injectSurveySelection(selectedValueOrignal);
                } else {
                    // Inject specific full name entry
                    injectSurveySelection(selectedValueOrignal);
                }



            }));

        });
    }

    private void injectRandomPhoneNumberWithDelay() {
        showLoading("Injecting phone number...");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                InputStream is = getAssets().open("mobile_numbers.json");
                int size = is.available();
                byte[] buffer = new byte[size];
                is.read(buffer);
                is.close();
                String jsonStr = new String(buffer, "UTF-8");

                JSONObject jsonObject = new JSONObject(jsonStr);
                JSONArray numbers = jsonObject.getJSONArray("mobile_numbers");

                String randomNumber = numbers.getString(new Random().nextInt(numbers.length()));

                String js = "document.querySelector('#ContentPlaceHolder1_txtmobile1').value = '" + randomNumber + "';";
                webView.evaluateJavascript(js, value -> {
                    Log.d("TAG", "Phone injected: " + randomNumber);

                    // 🧠 Wait 2 seconds then use already loaded captchaImageView bitmap
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        Bitmap captchaBitmap = ((BitmapDrawable) captchaImageView.getDrawable()).getBitmap();
                        hideLoading();
                   //     detectFromBitmap(captchaBitmap);  // 👈 new function below



                    }, 2000);
                });

            } catch (Exception e) {
                Log.e("TAG", "Error injecting phone: " + e.getMessage());
            }
        }, 3000);
    }


    private void detectFromBitmap(Bitmap bitmap) {
        Log.d(TAG, "detectFromBitmap: Starting OCR");
        showLoading("Reading captcha...");

                        InputImage image = InputImage.fromBitmap(bitmap, 0); // 0 = no rotation


                        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

                        recognizer.process(image)
                                .addOnSuccessListener(new OnSuccessListener<Text>() {
                                    @Override
                                    public void onSuccess(Text visionText) {
                                        // Handle recognized text here
                                        String resultText = visionText.getText();
                                        Log.d("OCR_RESULT", resultText);
                                        captchaInput.setText(resultText);
                                        injectCaptchaText(resultText);

                                        // Hit submit after 1 sec
                                        new Handler(Looper.getMainLooper()).postDelayed(() -> clickSubmitButton(), 1000);

                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        // Handle failure
                                        Log.e("OCR_ERROR", "Text recognition failed", e);
                                    }
                                });










       /*
        textScanner.load(Uri.parse("https://firebasestorage.googleapis.com/v0/b/ai-search-e7e28.firebasestorage.app/o/download.png?alt=media&token=aaa578a4-4da3-42a1-ae54-4a7d287da795")).getCallback(new TextExtractCallback() {

            @Override
            public void onGetExtractText(List<String> list) {

            }
        });

      /*  textScanner.load(Uri.parse("https://firebasestorage.googleapis.com/v0/b/ai-search-e7e28.firebasestorage.app/o/download.png?alt=media&token=aaa578a4-4da3-42a1-ae54-4a7d287da795")).getCallback(new TextExtractCallback() {
            @Override
            public void onGetExtractText(List<String> list) {
                String readValue = null;
                for (String s : list) {
                    readValue = s;
                    Log.d(TAG, "detectFromBitmap: "+readValue);
                    break;
                }

                if (readValue == null || readValue.trim().isEmpty()) {
                    readValue = getRandomString(5);  // fallback if OCR fails
                }

                String finalValue = readValue;
                runOnUiThread(() -> {
                    captchaInput.setText(finalValue);
                    injectCaptchaText(finalValue);

                    // Hit submit after 1 sec
                    new Handler(Looper.getMainLooper()).postDelayed(() -> clickSubmitButton(), 1000);
                });
            }


        });*/


    }





    private void injectSurveySelection(String surveyValue) {
        Log.d("TAG", "injectSurveySelection: " + surveyValue);

        int checkedId = searchTypeGroup.getCheckedRadioButtonId();

        // Inject based on the search type
        if (checkedId == R.id.searchBySurveyNumber) {
            String js = "var select = document.querySelector('#ContentPlaceHolder1_ddlsurveyno');" +
                    "select.value = '" + surveyValue + "';" +
                    "__doPostBack('ctl00$ContentPlaceHolder1$ddlsurveyno','');";
            webView.evaluateJavascript(js, null);
        }else {
            String escapedValue = surveyValue.replace("\"", "\\\""); // Escape double quotes if any

            String js = "var select = document.querySelector('#ContentPlaceHolder1_ddlsurveyno');" +
                    "var option = select.querySelector('option[value=\"" + escapedValue + "\"]');" +
                    "if(option) { option.selected = true; }" +
                    "__doPostBack('ctl00$ContentPlaceHolder1$ddlsurveyno','');";

            webView.evaluateJavascript(js, null);
        }
       injectRandomPhoneNumberWithDelay();


    }


    private void injectSurveyNumberAndSearch(String surveyNumber) {
        Log.d("TAG", "injectSurveyNumberAndSearch: " + surveyNumber);
        String escapedValue = surveyNumber.replace("\"", "\\\""); // Escape double quotes if any

        String js = "var field = document.querySelector('#ContentPlaceHolder1_txtcsno');" +
                "field.disabled = false;" +  // Enable the disabled field
                "field.value = '" + escapedValue + "';" +
                "document.querySelector('#ContentPlaceHolder1_btnsearchfind').click();";
        webView.evaluateJavascript(js, null);
    }



    private void injectNameAndSearch(String nameValue) {
        Log.d("TAG", "injectNameAndSearch: " + nameValue);
        String js = "document.querySelector('#ContentPlaceHolder1_txtnames').value = '" + nameValue + "';" +
                "document.querySelector('#ContentPlaceHolder1_btnsearchfind').click();";
        webView.evaluateJavascript(js, null);
    }


    private void injectSearchType(String searchTypeId) {
        Log.d("TAG", "injectSearchType: " + searchTypeId);

        showLoading("Updating search type...");  // 🔁 Show loading

        String js;
        if (searchTypeId.equals("0")) {
            js = "var radio = document.querySelector('#ContentPlaceHolder1_rbtnSearchType_0');" +
                    "radio.checked = true;" +
                    "radio.click();";
        } else {
            js = "var radio = document.querySelector('#ContentPlaceHolder1_rbtnSearchType_1');" +
                    "radio.checked = true;" +
                    "radio.click();";
        }

        webView.evaluateJavascript(js, value -> {
            Log.d("TAG", "Search type injected");
            hideLoading();  // ✅ Dismiss after JS injection finishes
        });
    }


 /*   private void injectSearchType(String searchTypeId) {

        Log.d("TAG", "injectSearchType: "+searchTypeId);
        String js = "";

        if (searchTypeId.equals("0")) {
            js = "var radio = document.querySelector('#ContentPlaceHolder1_rbtnSearchType_0');" +
                    "radio.checked = true;" +
                    "radio.click();" ;  // This triggers onchange / onclick handlers if defined

        } else {
            js = "var radio = document.querySelector('#ContentPlaceHolder1_rbtnSearchType_1');" +
                    "radio.checked = true;" +
                    "radio.click();";

        }

        webView.evaluateJavascript(js, null);
    }*/




    private void injectSelectSearchType(String value) {
        Log.d("TAG", "injectSelectSearchType: " + value);
        String js = "var select = document.querySelector('#ContentPlaceHolder1_ddlSelectSearchType');" +
                "select.value = '" + value + "';" +
                "__doPostBack('ctl00$ContentPlaceHolder1$ddlSelectSearchType','');";
        webView.evaluateJavascript(js, null);
    }



    private void setupWebView() {
        webView.getSettings().setJavaScriptEnabled(true);
       // webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
       // webView.clearCache(true);

        webView.setWebChromeClient(new WebChromeClient());

        webView.clearHistory();

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setSupportMultipleWindows(true); // important for popups
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);



        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                Log.d("JS_ALERT", "JavaScript Alert: " + message);

                result.confirm(); // Always confirm the alert (dismiss it)

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    loadCaptchaImage(); // Step 1: Reload image


                    hideLoading();       // delete if auto caapcha

                    captchaInput.setText("");

                    // Step 2: Delay again to allow image to finish loading into captchaImageView
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        Bitmap newCaptcha = ((BitmapDrawable) captchaImageView.getDrawable()).getBitmap();

                      // detectFromBitmap(newCaptcha); // perform OCR only after new image is loaded
                    }, 1500); // Give enough time for image to fully appear

                }, 100); // Initial delay for alert dismissal

                return true; // Alert handled
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView newWebView = new WebView(view.getContext());
                newWebView.getSettings().setJavaScriptEnabled(true);
                newWebView.getSettings().setDomStorageEnabled(true);
                newWebView.setWebViewClient(new WebViewClient());

                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(newWebView);
                resultMsg.sendToTarget();
                return true;
            }
        });




        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {


                waitForDistrictDropdownReady(() -> {

                    Log.d(TAG, "onPageFinished: called");
                    extractDistricts();
                    loadCaptchaImage();  // only now when it's safe
                    hideLoading();
                });


            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);

            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                Log.d("INTERCEPT_URL", "Loading: " + url);

                if (url.contains("object") || url.endsWith(".png")) {
                    runOnUiThread(() -> Glide.with(MahabhumiActivity.this).load(url).into(captchaImageView));
                }

                return super.shouldInterceptRequest(view, url);
            }
        });

    }

    private void waitForDistrictDropdownReady(Runnable onReady) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlMainDist');" +
                "return el && el.options && el.options.length > 1;" +
                "})();";

        webView.evaluateJavascript(jsCheck, result -> {
            if ("true".equals(result)) {
                Log.d("evaluateJavascriptTAG", "✅ District dropdown ready");
                onReady.run();
            } else {
                Log.d("evaluateJavascriptTAG", "⏳ Waiting for district dropdown...");
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForDistrictDropdownReady(onReady), 500);
            }
        });
    }




    private void loadCaptchaImage() {
        String js = "(function() {" +
                "var img = document.querySelector('#ContentPlaceHolder1_captchaImage');" +
                "if(img) return img.src;" +
                "return '';})();";

        webView.evaluateJavascript(js, base64Image -> {
            base64Image = base64Image.replace("\"", "").replace("data:image/png;base64,", "");

            try {
                byte[] decodedString = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                captchaImageView.setImageBitmap(decodedByte);
            } catch (Exception e) {
                Log.e("Captcha", "Failed to decode captcha image: " + e.getMessage());
            }
        });
    }





    private void loadPCImageFromWebView() {
        String js = "(function() {" +
                "var img = document.querySelector('#ContentPlaceHolder1_ImgPC');" +
                "if (img) return img.src;" +
                "return '';})();";

        webView.evaluateJavascript(js, base64Image -> {
            base64Image = base64Image.replace("\"", "").replace("data:image/gif;base64,", "");
            if (!base64Image.isEmpty()) {
               // finalBase64Image = base64Image;

                byte[] decodedBytes = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                zoomImageView.setImageBitmap(bitmap);

                scrollView.setVisibility(View.GONE);
                imageZoomLayout.setVisibility(View.VISIBLE);

                hideLoading();

              //  btnDownloadZoomImage.setOnClickListener(v -> downloadImageAsFile(finalBase64Image));

                btnPrintZoomImage.setOnClickListener(v -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                        PrintHelper printHelper = new PrintHelper(MahabhumiActivity.this);
                        printHelper.setScaleMode(PrintHelper.SCALE_MODE_FIT);
                        printHelper.printBitmap("Utara", bitmap);
                    } else {
                        Toast.makeText(this, "Printing not supported", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Log.d(TAG, "⚠️ PC Image src not found.");
            }
        });



    }







    private void extractDistricts() {
        showLoading("Fetching districts...");
        try {
            String js = "(function() {" +
                    "var options = document.querySelectorAll('#ContentPlaceHolder1_ddlMainDist option');" +
                    "var result = [];" +
                    "for (var i = 0; i < options.length; i++) {" +
                    "  if (options[i].value !== '') result.push(options[i].value + ' - ' + options[i].text);" +
                    "}" +
                    "return JSON.stringify(result);" +
                    "})();";

            webView.evaluateJavascript(js, value -> {
                value = value.replaceAll("^\\[|\\]$", "").replaceAll("\"", "");
                String[] districts = value.split(",");

                List<String> districtNames = new ArrayList<>();
                districtNames.add("--निवडा--");  // Add static option

                districtList.clear();
                for (String dist : districts) {
                    Log.d("TAG", "extractDistricts: "+dist);
                    dist = dist.trim().replace("\\", "").replace("[", "").replace("/", "").replace("]","").trim();
                    String id = dist.replaceAll("[^0-9]", "");
                    String name = dist.replaceFirst("^" + id + " - ", "");

                    districtList.add(new DistrictHolder("", id, name));
                    districtNames.add(name);
                }

                districtAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, districtNames);
                districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                districtSpinner.setAdapter(districtAdapter);

                hideLoading();

                districtSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(position -> {
                    if (position == 0) return; // Skip if 'Select' is chosen
                    String selectedId = districtList.get(position - 1).getId();
                    injectDistrictSelection(selectedId);
                }));
            });
        }catch (Exception e){
            Log.d("TAG", "extractDistricts: "+e.getLocalizedMessage());
            hideLoading();
        }

    }
  /*  private void injectDistrictSelection(String districtValue) {
        Log.d("TAG", "injectDistrictSelection: " + districtValue);

        // Inject the selected district value and trigger postback
        String js = "document.querySelector('#ContentPlaceHolder1_ddlMainDist').value = '" + districtValue + "';" +
                "__doPostBack('ctl00$ContentPlaceHolder1$ddlMainDist','');";
        webView.evaluateJavascript(js, null);

        // Show loading
        showLoading("Loading Talukas...");

        // First wait until taluka dropdown resets (to 1 or fewer options), then wait for it to load new data
        waitForTalukaDropdownReset(() -> {
            waitForTalukaDropdownReady(() -> {
                extractTalukas();
                hideLoading();
            });
        });
    }*/

    private void injectDistrictSelection(String districtValue) {
        Log.d("TAG", "injectDistrictSelection: " + districtValue);

        // Step 1: get current taluka first option text before reload
        String getFirstTalukaOptionJs = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlTalForAll');" +
                "if (el && el.options.length > 1) return el.options[1].text;" +
                "return 'none';" +
                "})();";

        webView.evaluateJavascript(getFirstTalukaOptionJs, oldFirstTalukaOption -> {
            Log.d("JS", "Old first taluka: " + oldFirstTalukaOption);

            // Step 2: inject district and trigger postback
            String js = "document.querySelector('#ContentPlaceHolder1_ddlMainDist').value = '" + districtValue + "';" +
                    "__doPostBack('ctl00$ContentPlaceHolder1$ddlMainDist','');";
            webView.evaluateJavascript(js, null);

            showLoading("Updating Taluka...");

            // Step 3: Wait until first taluka option text is changed
            waitForTalukaChanged(oldFirstTalukaOption.replace("\"", ""), () -> {
                extractTalukas();
                hideLoading();
            });
        });
    }


    private void waitForTalukaDropdownReset(Runnable onReset) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlTalForAll');" +
                "return el && el.options && el.options.length <= 1;" +
                "})();";

        webView.evaluateJavascript(jsCheck, result -> {
            if ("true".equals(result)) {
                Log.d("waitCheck", "♻️ Taluka dropdown reset detected");
                onReset.run();
            } else {
                Log.d("waitCheck", "⏳ Waiting for taluka dropdown reset...");
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForTalukaDropdownReset(onReset), 300);
            }
        });
    }



    private void extractTalukas() {
        String js = "(function() {" +
                "var options = document.querySelectorAll('#ContentPlaceHolder1_ddlTalForAll option');" +
                "var result = [];" +
                "for (var i = 0; i < options.length; i++) {" +
                "  if (options[i].value !== '' && options[i].value !== '--निवडा--') result.push(options[i].value + ' - ' + options[i].text);" +
                "}" +
                "return JSON.stringify(result);" +
                "})();";

        webView.evaluateJavascript(js, value -> {
            value = value.replaceAll("^\\[|\\]$", "").replaceAll("\"", "");
            String[] talukas = value.split(",");

            talukaList.clear();
            List<String> talukaNames = new ArrayList<>();
            for (String taluka : talukas) {
                String raw = taluka.trim().replace("\\", "").replace("[", "").replace("/", "").replace("]","").trim();
                String id = raw.replaceAll("[^0-9]", "");
                String name = raw.replaceFirst("^" + id + " - ", "");

                talukaList.add(new TalukaHolder(  id, name));
                talukaNames.add(name);
            }

            // Add "Select" as first option
            talukaNames.add(0, "--निवडा--");

            talukaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, talukaNames);
            talukaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            talukaSpinner.setAdapter(talukaAdapter);

            talukaSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(position -> {
                if (position == 0) return; // Skip "Select"

                // Correct ID based on position - 1 because of "Select"
                String selectedId = talukaList.get(position - 1).getValue();
                injectTalukaSelection(selectedId);
            }));
        });
    }


    private void injectTalukaSelection(String talukaValue) {
        Log.d("TAG", "injectTalukaSelection: " + talukaValue);

        // Step 1: Get current first village option before change
        String js = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlVillForAll');" +
                "if (el && el.options.length > 1) return el.options[1].text;" +
                "return 'none';" +
                "})();";

        webView.evaluateJavascript(js, oldFirstVillageOption -> {
            oldFirstVillageOption = oldFirstVillageOption.replace("\"", "");

            // Step 2: Inject taluka and postback
            String injectJS = "document.querySelector('#ContentPlaceHolder1_ddlTalForAll').value = '" + talukaValue + "';" +
                    "__doPostBack('ctl00$ContentPlaceHolder1$ddlTalForAll','');";
            webView.evaluateJavascript(injectJS, null);

            showLoading("Loading Villages...");

            // Step 3: Wait for village dropdown to update
            waitForVillageChanged(oldFirstVillageOption, () -> {
                extractVillages();
                hideLoading();
            });
        });
    }


    private void waitForVillageChanged(String previousFirstOptionText, Runnable onChanged) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlVillForAll');" +
                "if (!el || el.options.length <= 1) return 'waiting';" +
                "return el.options[1].text;" +
                "})();";

        webView.evaluateJavascript(jsCheck, newFirstText -> {
            newFirstText = newFirstText.replace("\"", "").trim();

            if (!newFirstText.equals("waiting") && !newFirstText.equals(previousFirstOptionText)) {
                Log.d("waitCheck", "✅ Village dropdown updated: " + newFirstText);
                onChanged.run();
            } else {
                Log.d("waitCheck", "⏳ Waiting for village dropdown update... current: " + newFirstText);
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForVillageChanged(previousFirstOptionText, onChanged), 400);
            }
        });
    }


    private void extractVillages() {
        String js = "(function() {" +
                "var options = document.querySelectorAll('#ContentPlaceHolder1_ddlVillForAll option');" +
                "var result = [];" +
                "for (var i = 0; i < options.length; i++) {" +
                "  var value = options[i].value.trim();" +
                "  var text = options[i].textContent.trim();" +
                "  if (value !== '' && value !== '--निवडा--') {" +
                "    result.push({id: value, name: text});" +
                "  }" +
                "}" +
                "return JSON.stringify(result);" +
                "})();";

        webView.evaluateJavascript(js, rawValue -> {
            // 🔧 1. Remove starting and ending quotes
            if (rawValue != null && rawValue.startsWith("\"") && rawValue.endsWith("\"")) {
                rawValue = rawValue.substring(1, rawValue.length() - 1);
                rawValue = rawValue.replaceAll("\\\\\"", "\""); // 🔧 2. Unescape inner quotes
            }

            Log.d("VillageRawJSON", rawValue);

            villageList.clear();
            List<String> villageNames = new ArrayList<>();
            villageNames.add("--निवडा--");

            try {
                JSONArray arr = new JSONArray(rawValue);  // ✅ This will now succeed
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    String id = obj.getString("id");
                    String name = obj.getString("name");

                    villageList.add(new VillageHolder(id, name));
                    villageNames.add(name);
                }
            } catch (Exception e) {
                Log.e("TAG", "Village JSON parsing error: " + e.getMessage());
                return;
            }

            ArrayAdapter<String> villageAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, villageNames);
            villageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            villageSpinner.setAdapter(villageAdapter);

            villageSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(position -> {
                if (position == 0) return;

                String selectedId = villageList.get(position - 1).getCcode();
                Log.d("TAG", "Selected village ID: " + selectedId);
                injectVillageSelection(selectedId);
            }));
        });
    }




    private void injectVillageSelection(String villageValue) {
        Log.d("TAG", "injectVillageSelection: " + villageValue);
        String js = "document.querySelector('#ContentPlaceHolder1_ddlVillForAll').value = '" + villageValue + "';" +
                "__doPostBack('ctl00$ContentPlaceHolder1$ddlVillForAll','');";
        webView.evaluateJavascript(js, null);
    }

    private void waitForTalukaDropdownReady(Runnable onReady) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlTalForAll');" +
                "return el && el.options && el.options.length > 1;" +
                "})();";

        webView.evaluateJavascript(jsCheck, result -> {
            if ("true".equals(result)) {
                Log.d("waitCheck", "✅ Taluka dropdown ready");
                onReady.run();
            } else {
                Log.d("waitCheck", "⏳ Waiting for taluka dropdown...");
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForTalukaDropdownReady(onReady), 500);
            }
        });
    }

    private void waitForVillageDropdownReady(Runnable onReady) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlVillForAll');" +
                "return el && el.options && el.options.length > 1;" +
                "})();";

        webView.evaluateJavascript(jsCheck, result -> {
            if ("true".equals(result)) {
                Log.d("waitCheck", "✅ Village dropdown ready");
                onReady.run();
            } else {
                Log.d("waitCheck", "⏳ Waiting for village dropdown...");
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForVillageDropdownReady(onReady), 500);
            }
        });
    }

    private void waitForSurveyResultReady(Runnable onReady) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlsurveyno');" +
                "return el && el.options && el.options.length > 1;" +
                "})();";

        webView.evaluateJavascript(jsCheck, result -> {
            if ("true".equals(result)) {
                Log.d("waitCheck", "✅ Survey result ready");
                onReady.run();
            } else {
                Log.d("waitCheck", "⏳ Waiting for survey result...");
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForSurveyResultReady(onReady), 500);
            }
        });
    }


    private void waitForTalukaChanged(String previousFirstOptionText, Runnable onChanged) {
        String jsCheck = "(function() {" +
                "var el = document.querySelector('#ContentPlaceHolder1_ddlTalForAll');" +
                "if (!el || el.options.length <= 1) return 'waiting';" +
                "return el.options[1].text;" +
                "})();";

        webView.evaluateJavascript(jsCheck, newFirstText -> {
            newFirstText = newFirstText.replace("\"", "").trim();

            if (!newFirstText.equals("waiting") && !newFirstText.equals(previousFirstOptionText)) {
                Log.d("waitCheck", "✅ Taluka changed: " + newFirstText);
                onChanged.run();
            } else {
                Log.d("waitCheck", "⏳ Waiting for taluka update... current: " + newFirstText);
                new Handler(Looper.getMainLooper()).postDelayed(() ->
                        waitForTalukaChanged(previousFirstOptionText, onChanged), 400);
            }
        });
    }



    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.loadUrl("about:blank");
          //  webView.clearHistory();
            webView.removeAllViews();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

}
