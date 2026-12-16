package com.appdroid.hellokrushi.BhuNaksha;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Picture;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import com.appdroid.hellokrushi.R;


import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.ml.vision.FirebaseVision;
import com.google.firebase.ml.vision.common.FirebaseVisionImage;
import com.google.firebase.ml.vision.common.FirebaseVisionImageMetadata;
import com.google.firebase.ml.vision.text.FirebaseVisionText;
import com.google.firebase.ml.vision.text.FirebaseVisionTextRecognizer;
import com.gun0912.tedpermission.PermissionListener;
import com.gun0912.tedpermission.normal.TedPermission;
import com.skyhope.textrecognizerlibrary.TextScanner;
import com.skyhope.textrecognizerlibrary.callback.TextExtractCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SaveBhuNaksha extends AppCompatActivity {

    String giscode,plotNo;
    private String TAG = "SaveBhuNakshaA";
    Dialog progressDialog;



    String linkA;
    Button saveBtn;
    PrintJob printJob;

    PermissionListener permissionlistener;


    WebView web_view;

    boolean printBtnPressed = false;
    TextScanner textScanner;
    String websiteCookie;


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


        setContentView(R.layout.activity_save_bhu_naksha);

        websiteCookie = getIntent().getStringExtra("websiteCookie");

        textScanner =  TextScanner.getInstance(SaveBhuNaksha.this)
                .init();

        textScanner.load(Uri.parse("https://www.moderatecontent.com/img/sample_text.png")).getCallback(new TextExtractCallback() {
            @Override
            public void onGetExtractText(List<String> list) {

            }
        });

        web_view = findViewById(R.id.web_view);

        web_view.getSettings().setJavaScriptEnabled(true);
        web_view.getSettings().setUseWideViewPort(true);
        web_view.setInitialScale(1);
        web_view.getSettings().setBuiltInZoomControls(true);
        web_view.getSettings().setSupportZoom(true);

        web_view.setWebChromeClient(new WebChromeClient() {
            public void onProgressChanged(WebView view, int progress) {
                if (progress < 100) {
                    progressDialog.show();
                }
                if (progress == 100) {
                    progressDialog.dismiss();
                }
            }
        });

        web_view.setWebViewClient(new WebViewClient(){
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                Log.d(TAG, "onPageFinished: now");
                
                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        getDataFromImage();
                    }
                }, 4000);
                

            }
        });




        saveBtn = findViewById(R.id.saveBtn);




        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.progress_dialog);
        progressDialog.show();



        Intent intent = getIntent();
        giscode =  intent.getStringExtra("giscode");
        plotNo = intent.getStringExtra("plotNo");

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                permissionlistener = new PermissionListener() {
                    @Override
                    public void onPermissionGranted() {
                        PrintTheWebPage(web_view);
                    }
                    @Override
                    public void onPermissionDenied(List<String> deniedPermissions) {
                        Toast.makeText(SaveBhuNaksha.this, "Permission Denied" + deniedPermissions.toString(), Toast.LENGTH_SHORT).show();
                    }
                };

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){

                          PrintTheWebPage(web_view);

                }else {
                    TedPermission.create()
                            .setPermissionListener(permissionlistener)
                            .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                            .setPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE,Manifest.permission.READ_EXTERNAL_STORAGE)
                            .check();
                }

            }
        });
       getPDF();

    }

    private void callForPermission() {
        try {
            Intent intent = new Intent();
            intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
            Uri uri = Uri.fromParts("package",this.getPackageName(),null);
            intent.setData(uri);
            startActivity(intent);

        }catch (Exception e){
            Intent intent = new Intent();
            intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
            startActivity(intent);
        }
    }


    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            return Environment.isExternalStorageManager();
        }
        return false;
    }



    private void getDataFromImage() {



        Picture picture = web_view.capturePicture();
        Log.d(TAG, "onPageFinished: after sleep "+picture.getHeight());

        // Create a Bitmap object and draw the Picture onto it
        Bitmap bitmap = Bitmap.createBitmap(picture.getWidth(), 550, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        picture.draw(canvas);

        // Create a FirebaseVisionImage object from the Bitmap
        FirebaseVisionImage image = FirebaseVisionImage.fromBitmap(bitmap);

        // Use the Firebase ML Kit on-device text recognizer to extract text from the image
        FirebaseVisionTextRecognizer recognizer = FirebaseVision.getInstance().getOnDeviceTextRecognizer();
        Task<FirebaseVisionText> task = recognizer.processImage(image);
        task.addOnSuccessListener(new OnSuccessListener<FirebaseVisionText>() {
            @Override
            public void onSuccess(FirebaseVisionText firebaseVisionText) {
                // Handle the extracted text
                String text = firebaseVisionText.getText();
                Log.d(TAG, "onPageFinished: Text " + text);


                Pattern pattern = Pattern.compile("\\d+");
                Matcher matcher = pattern.matcher(text);
                List<Integer> numbersList = new ArrayList<>();

                while (matcher.find()) {
                    int number = Integer.parseInt(matcher.group());
                    numbersList.add(number);
                    Log.d(TAG, "onPageFinished: int : "+number);
                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, "onPageFinished: onFailure : "+e.getLocalizedMessage());
            }
        });


    }


    @Override
    protected void onResume() {
        super.onResume();
        if (printJob != null && printBtnPressed) {
            printBtnPressed = false;
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void PrintTheWebPage(WebView webView) {

        // set printBtnPressed true
        printBtnPressed = true;

        // Creating  PrintManager instance
        PrintManager printManager = (PrintManager) this
                .getSystemService(Context.PRINT_SERVICE);

        // setting the name of job
        String jobName = "भु-नक्षा प्लॉट क्रमांक : "+plotNo;


        // Creating  PrintDocumentAdapter instance
        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter(jobName);

        // Create a print job with name and adapter instance
        assert printManager != null;
        printJob = printManager.print(jobName, printAdapter,
                new PrintAttributes.Builder().build());
    }

    String base64Data;

    private void loadWebView(String finalPDFlink) {

        base64Data = finalPDFlink;

        web_view.post(new Runnable() {
            public void run() {
                web_view.loadData("<!DOCTYPE html>\n" +
                                "<html>\n" +
                                "<head>\n" +
                                "  <meta charset=\"UTF-8\">\n" +
                                "  <title>'Hello, world!' base64 example</title>\n" +
                                "</head>\n" +
                                "<body>\n" +

                                "<canvas id=\"the-canvas\" style=\"border:1px  solid black\"></canvas>\n" +
                                "\n" +
                                "<!--\n" +
                                "<script src=\"../../node_modules/pdfjs-dist/build/pdf.js\"></script>\n" +
                                "-->\n" +
                                "<!--\n" +
                                "<script src=\"https://cdnjs.cloudflare.com/ajax/libs/pdf.js/2.0.487/pdf.js\"></script>\n" +
                                "-->\n" +
                                "<script src=\"https://cdnjs.cloudflare.com/ajax/libs/pdf.js/2.0.487/pdf.min.js\"></script>\n" +
                                "\n" +
                                "<script id=\"script\">\n" +
                                "\n" +
                                "  var pdfData = atob('"+finalPDFlink+"');\n" +
                                "\n" +
                                "\n" +
                                "\n" +
                                "  //\n" +
                                "  // The workerSrc property shall be specified.\n" +
                                "  //\n" +
                                "  pdfjsLib.GlobalWorkerOptions.workerSrc = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/2.0.487/pdf.worker.min.js';\n" +
                                "\n" +
                                "  // Opening PDF by passing its binary data as a string. It is still preferable\n" +
                                "  // to use Uint8Array, but string or array-like structure will work too.\n" +
                                "  pdfjsLib.getDocument({data: pdfData}).then(function getPdfHelloWorld(pdf) {\n" +
                                "    // Fetch the first page.\n" +
                                "    pdf.getPage(1).then(function getPageHelloWorld(page) {\n" +
                                "      var scale = 1.5;\n" +
                                "      var viewport = page.getViewport(scale);\n" +
                                "\n" +
                                "      // Prepare canvas using PDF page dimensions.\n" +
                                "      var canvas = document.getElementById('the-canvas');\n" +
                                "      var context = canvas.getContext('2d');\n" +
                                "      canvas.height = viewport.height;\n" +
                                "      canvas.width = viewport.width;\n" +
                                "\n" +
                                "      // Render PDF page into canvas context.\n" +
                                "      var renderContext = {\n" +
                                "        canvasContext: context,\n" +
                                "        viewport: viewport\n" +
                                "      };\n" +
                                "      page.render(renderContext);\n" +
                                "    });\n" +
                                "  });\n" +
                                "</script>\n" +
                                "\n" +
                                "<script>\n" +
                                "  document.getElementById('code').textContent =\n" +
                                "    document.getElementById('script').text;\n" +
                                "</script>\n" +
                                "</body>\n" +
                                "</html>\n",
                        "text/html", "UTF-8");
            }
        });




    }




    private void getPDF() {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, "state=27&giscode="+giscode+"&plotno="+plotNo+"&sameownerplotreport=false&derivedlayerids=-1&selectedlayerids=-1&scaletextfield=0&dscstatus=");
        Request request = new Request.Builder()
                .url("https://mahabhunakasha.mahabhumi.gov.in/rest/Reports/PlotReportPDFBase64")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .addHeader("Cookie", websiteCookie)
                .build();


        Thread thread = new Thread(new Runnable() {

            @Override
            public void run() {
                try  {
                    Response response = client.newCall(request).execute();

                    showPDF(response.body().string().trim());
                  //  progressDialog.dismiss();

                } catch (Exception e) {
                    e.printStackTrace();
                    progressDialog.dismiss();
                    getPDF();
                }
            }
        });

        thread.start();

    }

    private void showPDF(String finalPDFlink) {

        Log.d(TAG, "showPDF: "+finalPDFlink);
        loadWebView(finalPDFlink);

      /*  linkA = finalPDFlink;

        try {
            byte[] decodedString = android.util.Base64.decode(finalPDFlink , android.util.Base64.DEFAULT);

            pdfView.fromBytes(decodedString)
                    .onLoad(new OnLoadCompleteListener() {
                        @Override
                        public void loadComplete(int nbPages) {

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Log.d(TAG, "onPostExecute: "+nbPages);
                                    progressDialog.dismiss();
                                }
                            });
                        }
                    }).onError(new OnErrorListener() {
                        @Override
                        public void onError(Throwable t) {
                            Log.d(TAG, "onPostExecute: "+t.getLocalizedMessage());
                        }
                    })
                    .enableDoubletap(true)
                    .load();

        }catch (Exception e){
            Log.d(TAG, "showPDF: "+e.getLocalizedMessage());
        }


        linkA = finalPDFlink;*/

    }
}