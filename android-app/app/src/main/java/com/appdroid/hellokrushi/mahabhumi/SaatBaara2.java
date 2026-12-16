package com.appdroid.hellokrushi.mahabhumi;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appdroid.hellokrushi.Holder.DistrictHolder;
import com.appdroid.hellokrushi.Holder.TalukaHolder;
import com.appdroid.hellokrushi.R;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SaatBaara2 extends AppCompatActivity   {

    private Spinner districtSpinner;
    private List<DistrictHolder> districtList = new ArrayList<>();
    private ArrayAdapter<DistrictHolder> adapter;

    private String viewState,viewStateA;
    private String viewStateGen,viewStateGenA;
    private String eventValidation,eventValidationA;
    private Map<String, String> cookies;

    private Spinner talukaSpinner;
    private List<TalukaHolder> talukaList = new ArrayList<>();
    private ArrayAdapter<TalukaHolder> talukaAdapter;

    String  TAG = "HtmlResponseListenerTAG";

    String cookiesa;
    String districtValue;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_saat_baara2);
        talukaSpinner = findViewById(R.id.talukaSpinner);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


      //  new ViewStateFetcher(this).fetchViewState();
        new FetchTask().execute("https://bhulekh.mahabhumi.gov.in/");


        districtSpinner = findViewById(R.id.districtSpinner);

        districtSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                DistrictHolder selectedDistrict = districtList.get(position);

                String districtName = selectedDistrict.getName();
                 districtValue = selectedDistrict.getId();


              //  fetchTalukas(viewState, viewStateGen, eventValidation, cookies, districtValue);
               // test();

                if (!districtName.equals("--निवडा--")){
                    makeCall(viewState, viewStateGen, eventValidation, cookies,districtValue);
                }




                // Example Usage
                Log.d("SPINNER_SELECTION", "Selected Name: " + districtName + ", Value: " + districtValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: Handle no selection
            }
        });


        talukaSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TalukaHolder selectedDistrict = talukaList.get(position);

                String talukaName = selectedDistrict.getDtname();
                String talukaValue = selectedDistrict.getValue();


                //  fetchTalukas(viewState, viewStateGen, eventValidation, cookies, districtValue);
                // test();

                if (!talukaName.equals("--निवडा--")){
                    makeCallForGetListOfVillages(viewState, viewStateGen, eventValidation,districtValue,talukaValue);
                }



                // Example Usage
                Log.d("SPINNER_SELECTION", "Selected Name: " + talukaName + ", Value: " + talukaValue);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: Handle no selection
            }
        });




        // Assuming you have the full HTML response as a String
      //  String htmlResponse = "YOUR_HTML_RESPONSE_HERE";
       // loadDistricts(htmlResponse);

    }







    private void loadDistricts(String html) {
        Document doc = Jsoup.parse(html);
        Element selectElement = doc.selectFirst("select[name=ctl00$ContentPlaceHolder1$ddlMainDist]");
        if (selectElement != null) {
            Elements options = selectElement.select("option");
            districtList.clear();
            districtList.add(0,new DistrictHolder("0","--निवडा--"));
            for (Element option : options) {
                String value = option.attr("value").trim();
                String text = option.text().trim();

                Log.d(TAG, "loadDistricts: "+text + " "+value);

                if (!value.isEmpty()) {
                    districtList.add(new DistrictHolder(value, text));
                }
            }
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, districtList);
            districtSpinner.setAdapter(adapter);

        }
    }

    private void loadTalukaList(String html) {
        Document doc = Jsoup.parse(html);
        Element selectElement = doc.selectFirst("select[name=ctl00$ContentPlaceHolder1$ddlTalForAll]");
        if (selectElement != null) {
            Elements options = selectElement.select("option");
            talukaList.clear();

            talukaList.add(0,new TalukaHolder("0","--निवडा--"));
            for (Element option : options) {
                String value = option.attr("value").trim();
                String text = option.text().trim();
                if (!value.isEmpty() && !value.equals("--निवडा--")) {
                    talukaList.add(new TalukaHolder(value, text));
                }
            }
            talukaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, talukaList);
            talukaSpinner.setAdapter(talukaAdapter);
        }
    }





    public class FetchTask extends AsyncTask<String, Void, Void> {
        @Override
        protected Void doInBackground(String... urls) {
            try {
                Connection.Response response = Jsoup.connect(urls[0]).method(Connection.Method.GET).execute();
                   cookies = response.cookies();
                Document doc = response.parse();

                 viewState = getElementValue(doc, "__VIEWSTATE");
                 viewStateGen = getElementValue(doc, "__VIEWSTATEGENERATOR");
                 eventValidation = getElementValue(doc, "__EVENTVALIDATION");

                 cookiesa = cookies.toString().replace("{","");
                cookiesa = cookiesa.replace("}","");
                cookiesa.trim();

                //Log.d("ViewStateFetcherTAG", "Cookies: " + cookiesa.toString());
                //Log.d("ViewStateFetcherTAG", "__VIEWSTATE: " + viewState);
                //Log.d("ViewStateFetcherTAG", "__VIEWSTATEGENERATOR: " + viewStateGen);
                //Log.d("ViewStateFetcherTAG", "__EVENTVALIDATION: " + eventValidation);

               // MahabhumiApiCaller apiCaller = new MahabhumiApiCaller(listener);
                //apiCaller.makeCall(viewState, viewStateGen, eventValidation, cookies);

              //  makeCall(viewState, viewStateGen, eventValidation, cookies,"8");

                Log.d("ExtractedFields", "OLD__VIEWSTATE: " + viewState);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String fullHtml = doc.html();
                        loadDistricts(fullHtml);


                    }
                });




            } catch (Exception e) {
                Log.e("ViewStateFetcherTAG", "Error fetching data", e);
            }
            return null;
        }

        private String getElementValue(Document doc, String name) {
            Element element = doc.selectFirst("input[name=" + name + "]");
            return element != null ? element.attr("value") : "";
        }
    }



    public void makeCall(String viewState, String viewStateGen, String eventValidation, Map<String, String> cookies,String selectedDistrictID) {
        OkHttpClient client = new OkHttpClient();

        String cookieHeader = buildCookieHeader(cookies);
        Log.d(TAG, "fetchTalukas: distict cookie "+cookieHeader);

        String postData = buildPostData(viewState, viewStateGen, eventValidation,selectedDistrictID);

        RequestBody body = RequestBody.create(postData, MediaType.parse("application/x-www-form-urlencoded; charset=UTF-8"));

        Request request = new Request.Builder()
                .url("https://bhulekh.mahabhumi.gov.in/")
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .addHeader("Origin", "https://bhulekh.mahabhumi.gov.in")
                .addHeader("Referer", "https://bhulekh.mahabhumi.gov.in/")
                .addHeader("Cookie", "ASP.NET_SessionId=oenh23h04wj3oyjur0tujsue; SRVNAME=App8")
                //.addHeader("Cookie",cookiesa)
                .build();

        new Thread(() -> {
            try {
                Response response = client.newCall(request).execute();
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();  // Read it once

                    String serverResponse = responseBody;

                     viewStateA = FormDataExtractor.getHiddenFieldValue(serverResponse, "__VIEWSTATE");
                     viewStateGenA = FormDataExtractor.getHiddenFieldValue(serverResponse, "__VIEWSTATEGENERATOR");
                     eventValidationA = FormDataExtractor.getHiddenFieldValue(serverResponse, "__EVENTVALIDATION");

                    Log.d("ExtractedFields", "NEW__VIEWSTATE: " + viewStateA);
                 //   Log.d("ExtractedFields", "__VIEWSTATEGENERATOR: " + viewStateGenA);
                   // Log.d("ExtractedFields", "__EVENTVALIDATION: " + eventValidationA);


                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            loadTalukaList(responseBody);

                        }
                    });

                    Log.d("POST_RESPONSE", responseBody);
                } else {
                    Log.e("POST_ERROR", "Code: " + response.code());
                }
            } catch (IOException e) {
                Log.e("POST_EXCEPTION", "Exception: ", e);
            }
        }).start();

    }

    private String buildPostData(String viewState, String viewStateGen, String eventValidation,String districtID) {
        Log.d(TAG, "buildPostData: "+districtID);

        Log.d(TAG, "buildPostDataForGettingVillages: Old : "+viewState);

        return "ctl00%24ContentPlaceHolder1%24ScriptManager1=ctl00%24ContentPlaceHolder1%24UpdatePanel1%7Cctl00%24ContentPlaceHolder1%24ddlMainDist" +
                "&__EVENTTARGET=ctl00%24ContentPlaceHolder1%24ddlMainDist" +
                "&__EVENTARGUMENT=" +
                "&__LASTFOCUS=" +
                "&__VIEWSTATE=" + encode(viewState) +
                "&__VIEWSTATEGENERATOR=" + encode(viewStateGen) +
                "&__EVENTVALIDATION=" + encode(eventValidation) +
                "&ctl00%24ContentPlaceHolder1%24rbtnULPIN=Know-no" +
                "&ctl00%24ContentPlaceHolder1%24rbtnSelectType=SelectSatbara" +
                "&ctl00%24ContentPlaceHolder1%24ddlMainDist="+districtID +
                "&ctl00%24ContentPlaceHolder1%24rbtnSearchType=17" +
                "&ctl00%24ContentPlaceHolder1%24ddlSelectSearchType=--निवडा--" +
                "&ctl00%24ContentPlaceHolder1%24txtcsno=" +
                "&ctl00%24ContentPlaceHolder1%24txtmobile1=" +
                "&ctl00%24ContentPlaceHolder1%24ddllangforAll=mr_in" +
                "&ctl00%24ContentPlaceHolder1%24txtcaptcha=" +
                "&ctl00%24ContentPlaceHolder1%24hfoption=" +
                "&ctl00%24ContentPlaceHolder1%24hfsaltstr=" +
                "&ctl00%24ContentPlaceHolder1%24hfcaptchacheck=" +
                "&ctl00%24ContentPlaceHolder1%24hfcaptchacheckPOSTING=" +
                "&__ASYNCPOST=true";
    }

    private String buildCookieHeader(Map<String, String> cookies) {
        StringBuilder cookieHeader = new StringBuilder();
        for (Map.Entry<String, String> entry : cookies.entrySet()) {
            cookieHeader.append(entry.getKey()).append("=").append(entry.getValue()).append("; ");
        }
        return cookieHeader.toString();
    }

    private String encode(String value) {
        return value.replace("+", "%2B").replace("=", "%3D");
    }


    @SuppressLint("LongLogTag")
    public void makeCallForGetListOfVillages(String viewState, String viewStateGen, String eventValidation,   String selectedDistrictID, String talukaValue) {
        OkHttpClient client = new OkHttpClient();

        String cookieHeader = buildCookieHeader(cookies);
        Log.d(TAG, "makeCallForGetListOfVillages: distict cookie "+cookieHeader);
        Log.d(TAG, "makeCallForGetListOfVillages: distict cookie "+cookiesa);

        String postData = buildPostDataForGettingVillages(viewState, viewStateGen, eventValidation,selectedDistrictID,talukaValue);



        RequestBody body = RequestBody.create(postData, MediaType.parse("application/x-www-form-urlencoded; charset=UTF-8"));

        Request request = new Request.Builder()
                .url("https://bhulekh.mahabhumi.gov.in/")
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .addHeader("Origin", "https://bhulekh.mahabhumi.gov.in")
                .addHeader("Referer", "https://bhulekh.mahabhumi.gov.in/")
                .addHeader("Cookie", "ASP.NET_SessionId=oenh23h04wj3oyjur0tujsue; SRVNAME=App8")
               // .addHeader("Cookie",cookiesa)
                .build();

        new Thread(() -> {
            try {
                Response response = client.newCall(request).execute();
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();  // Read it once
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Log.d(TAG, "makeCallForGetListOfVillages: "+responseBody);
                            /*if (selectedDistrictID.equals("8")){
                                loadDistricts(responseBody);
                            }else {
                                loadTalukaList(responseBody);
                            }*/

                        }
                    });

                    Log.d("makeCallForGetListOfVillages", responseBody);
                } else {
                    Log.e("POST_ERROR", "Code: " + response.code());
                }
            } catch (IOException e) {
                Log.e("POST_EXCEPTION", "Exception: ", e);
            }
        }).start();

    }

    private String buildPostDataForGettingVillages(String viewState, String viewStateGen, String eventValidation, String districtID, String talukaValue) {
        //Log.d(TAG, "buildPostData: districtID : "+districtID);
       // Log.d(TAG, "buildPostData: talukaValue : "+talukaValue);

        Log.d(TAG, "buildPostDataForGettingVillages: New : "+viewState);



      /*  return "ctl00%24ContentPlaceHolder1%24ScriptManager1=ctl00%24ContentPlaceHolder1%24UpdatePanel1%7Cctl00%24ContentPlaceHolder1%24ddlMainDist" +
                "&__EVENTTARGET=ctl00%24ContentPlaceHolder1%24ddlMainDist" +
                "&__EVENTARGUMENT=" +
                "&__LASTFOCUS=" +
                "&__VIEWSTATE=" + encode(viewState) +
                "&__VIEWSTATEGENERATOR=" + encode(viewStateGen) +
                "&__EVENTVALIDATION=" + encode(eventValidation) +
                "&ctl00%24ContentPlaceHolder1%24rbtnULPIN=Know-no" +
                "&ctl00%24ContentPlaceHolder1%24rbtnSelectType=SelectSatbara" +
                "&ctl00%24ContentPlaceHolder1%24ddlMainDist="+districtID +
                "ctl00$ContentPlaceHolder1$ddlTalForAll="+ talukaValue +
                "&ctl00%24ContentPlaceHolder1%24rbtnSearchType=17" +
                "&ctl00%24ContentPlaceHolder1%24ddlSelectSearchType=--निवडा--" +
                "&ctl00%24ContentPlaceHolder1%24txtcsno=" +
                "&ctl00%24ContentPlaceHolder1%24txtmobile1=" +
                "&ctl00%24ContentPlaceHolder1%24ddllangforAll=mr_in" +
                "&ctl00%24ContentPlaceHolder1%24txtcaptcha=" +
                "&ctl00%24ContentPlaceHolder1%24hfoption=" +
                "&ctl00%24ContentPlaceHolder1%24hfsaltstr=" +
                "&ctl00%24ContentPlaceHolder1%24hfcaptchacheck=" +`
                "&ctl00%24ContentPlaceHolder1%24hfcaptchacheckPOSTING=" +
                "&__ASYNCPOST=true";*/


          //  return "ctl00%24ContentPlaceHolder1%24ScriptManager1=ctl00%24ContentPlaceHolder1%24UpdatePanel1%7Cctl00%24ContentPlaceHolder1%24ddlTalForAll&ctl00%24ContentPlaceHolder1%24rbtnULPIN=Know-no&ctl00%24ContentPlaceHolder1%24rbtnSelectType=SelectSatbara&ctl00%24ContentPlaceHolder1%24ddlMainDist="+districtID+"&ctl00%24ContentPlaceHolder1%24ddlTalForAll="+talukaValue+"&ctl00%24ContentPlaceHolder1%24ddlVillForAll=--%E0%A4%A8%E0%A4%BF%E0%A4%B5%E0%A4%A1%E0%A4%BE--&ctl00%24ContentPlaceHolder1%24rbtnSearchType=17&ctl00%24ContentPlaceHolder1%24ddlSelectSearchType=2&ctl00%24ContentPlaceHolder1%24txtcsno=&ctl00%24ContentPlaceHolder1%24txtmobile1=&ctl00%24ContentPlaceHolder1%24ddllangforAll=mr_in&ctl00%24ContentPlaceHolder1%24txtcaptcha=&ctl00%24ContentPlaceHolder1%24hfoption=&ctl00%24ContentPlaceHolder1%24hfsaltstr=&ctl00%24ContentPlaceHolder1%24HiddenField1=&ctl00%24ContentPlaceHolder1%24HiddenField2=&ctl00%24ContentPlaceHolder1%24HiddenField3=&ctl00%24ContentPlaceHolder1%24HiddenField4=&ctl00%24ContentPlaceHolder1%24HiddenField5=&ctl00%24ContentPlaceHolder1%24HiddenField6=&ctl00%24ContentPlaceHolder1%24HiddenField7=&ctl00%24ContentPlaceHolder1%24HiddenField8=&ctl00%24ContentPlaceHolder1%24HiddenField9=&ctl00%24ContentPlaceHolder1%24hfdesig=&ctl00%24ContentPlaceHolder1%24hfcode=&ctl00%24ContentPlaceHolder1%24hfcaptchacheck=&ctl00%24ContentPlaceHolder1%24hfcaptchacheckPOSTING=&__EVENTTARGET=ctl00%24ContentPlaceHolder1%24ddlTalForAll&__EVENTARGUMENT=&__LASTFOCUS=&__VIEWSTATE="+viewState+"&__VIEWSTATEGENERATOR="+viewStateGen+"&__EVENTVALIDATION="+eventValidation+"__ASYNCPOST=true&";
        return "ctl00%24ContentPlaceHolder1%24ScriptManager1=ctl00%24ContentPlaceHolder1%24UpdatePanel1%7Cctl00%24ContentPlaceHolder1%24ddlTalForAll&ctl00%24ContentPlaceHolder1%24rbtnULPIN=Know-no&ctl00%24ContentPlaceHolder1%24rbtnSelectType=SelectSatbara&ctl00%24ContentPlaceHolder1%24ddlMainDist=19&ctl00%24ContentPlaceHolder1%24ddlTalForAll=9&ctl00%24ContentPlaceHolder1%24ddlVillForAll=--%E0%A4%A8%E0%A4%BF%E0%A4%B5%E0%A4%A1%E0%A4%BE--&ctl00%24ContentPlaceHolder1%24rbtnSearchType=17&ctl00%24ContentPlaceHolder1%24ddlSelectSearchType=2&ctl00%24ContentPlaceHolder1%24txtcsno=&ctl00%24ContentPlaceHolder1%24txtmobile1=&ctl00%24ContentPlaceHolder1%24ddllangforAll=mr_in&ctl00%24ContentPlaceHolder1%24txtcaptcha=&ctl00%24ContentPlaceHolder1%24hfoption=&ctl00%24ContentPlaceHolder1%24hfsaltstr=&ctl00%24ContentPlaceHolder1%24HiddenField1=&ctl00%24ContentPlaceHolder1%24HiddenField2=&ctl00%24ContentPlaceHolder1%24HiddenField3=&ctl00%24ContentPlaceHolder1%24HiddenField4=&ctl00%24ContentPlaceHolder1%24HiddenField5=&ctl00%24ContentPlaceHolder1%24HiddenField6=&ctl00%24ContentPlaceHolder1%24HiddenField7=&ctl00%24ContentPlaceHolder1%24HiddenField8=&ctl00%24ContentPlaceHolder1%24HiddenField9=&ctl00%24ContentPlaceHolder1%24hfdesig=&ctl00%24ContentPlaceHolder1%24hfcode=&ctl00%24ContentPlaceHolder1%24hfcaptchacheck=&ctl00%24ContentPlaceHolder1%24hfcaptchacheckPOSTING=&__EVENTTARGET=ctl00%24ContentPlaceHolder1%24ddlTalForAll&__EVENTARGUMENT=&__LASTFOCUS=&__VIEWSTATE=%2FwEPDwUKMTU5NTY3NjQ1NQ8WAh4Ldmlld0NhcHRjaGEFBlJsUGlwOBYCZg9kFgQCAw8PFgIeBFRleHQFsAFNQUhBIEJodWxla2ggKGkuZS4gTWFoYXJhc2h0cmEgQmh1bWkgQWJoaWxla2gpIC0gYSBsYW5kIHJlY29yZCB3ZWJzaXRlIG9mIE1haGFyYXNodHJhIHN0YXRlIChJbmRpYSkgdGhhdCBwcm92aWRlcyAgNy8xMiBleHRyYWN0LCA4QSBleHRyYWN0IGFuZCBQcm9wZXJ0eSBDYXJkIG9ubGluZSB0byBjaXRpemVuc2RkAgUPZBYGAgEPZBYKAgMPFgIeB1Zpc2libGVoZAIFDxYCHwJoZAIPDxBkZBYBAgFkAhEPZBYKAgUPDxYCHwFlZGQCCw8PFgIfAWVkZAIRDxBkZBYBZmQCFw8PFgIfAWVkZAIZDxYCHgNzcmMFghVkYXRhOmltYWdlL3BuZztiYXNlNjQsaVZCT1J3MEtHZ29BQUFBTlNVaEVVZ0FBQUl3QUFBQW9DQVlBQUFBc1RSTEdBQUFBQVhOU1IwSUFyczRjNlFBQUFBUm5RVTFCQUFDeGp3djhZUVVBQUFBSmNFaFpjd0FBRHNNQUFBN0RBY2R2cUdRQUFBZG1TVVJCVkhoZTFWdzdjaFU3RVBWbXFQSWFLQ0tIenNqSXFTSWlkT0xJVGh5VGtCT3dBSW9Wc0FFMjRBMndBUy9BN3gzak0zVnV1My9TNkY3Z1ZIV05SbjM2STZsSG83bDh6bTV2Yng4Vjl2NFVRTXpSdU1xbi9hZ1BZTVltUXVXTCttN01EbTlsL2haZXZtZlAxeW5ZWlBXK0draWxCN3IrWm5VakdQR1Q1VDJUVDJZejQ2OUM1bk5Yd1hqb0RDRGl6QXcrczRHTytvcEhaTHpWMFB4T2dSV3hYcnlTL2hiWXZFNmQ1Mnk4VTl1ZENzeHYrUTd6cjJEUHdsSjRyNGo4UnYwWlptd3lyUEEzWFRDckJ6T0xVK2N4RXEvaXJ2UVZRZTFHZlhqOGc0THhDT3lyZ2tGUHNZaHNJMjdFNzRDMnN6NzJ4Q1k2UGxiRU9RYXF2UDY2TTh6ZmtvL204YTh1cm9YSEgvV3g3VEJkd3oyODBlUXl3QmY5amZpMTNNaDJ4T2NvWm54WGVYZDlramVUQS9EaURCTTVHazFvQmRSWDVuZGx6Rld3T1kzazJPR2VZc3lJWWVQOGthK2tGWVB0K2xnNXNSMWY0TXpHOU96WUYvbWNqVFdMOU5EYlNhYmlkQWVrdks0TkFLN2xqOWdmQzZ0enFQeEYrdGs4SXJ2Mksya1BqdUd6Z3hWeHV6NW1ZKzNOOFZSenl6aFBCYk1xcVBXemVqRHFML005R3RmanIvRGhvY01ialcxaDdXZjhSVGJoR1FZR250Rkk4SXhMbmIwQ0hidGpZVzlzY0xvOHZXYW9PS3J2K0NOR3VBRDRRNGRlQnZBQ2pRYnZZcVhmek5jeDhxOThldnBqNUZFaGlzbCsxUzg1dzd4OSsvYko3dXpzTEJWeXdQLzY5ZXZqdzhQRHM0ZmZnSjd4Zi83OHVkbWhyVkJkSlcvZXZIbTh1cnA2NFVPaHVhOEN4OEVyOE92WHI2ZGNYcjE2dGNWREczM1FWVkJmRmw0OEQxWmYzUlBzMzJhb0NoUUJkaWdBVG9BS2RGNWJKWXFyZkN5MjhxcUNvYTJOaVlVQmJNelBuejl2SEF2TEJiUXZhbHQ4Ly83OUlCZFB3T21Dc2JLWW1XNFdCd1V6R3lBcW1FZ1FoMjA4WVI2MEtPenVVQlZNSmlnT2d1Tmx3VlRqdDNyZVozYlFZZmV3ZVhnQzd2MzkvYlBsSWJJWVhhaVBXWDlQQmRNeHpqaGFNQlV3SWZwRVE3d25pN3NLOUZuQnNBQ2kvQkR2L2Z2M0d4OWlYNFhIQm5ZMnhrYWVQMzc4ZU5iOHpsdm5EN25PSUZ1ZkN0WTI4MVd2OFArQWc4ekpTTUVRT01Oa2s2UkZvUVdEUEVZS2h0QWNvNjIvOGtGa1BOV3hqU3ZpWWpkRnNYcjJlcTRCc2hpRXg5RytqbzlSdEhjWUJmaHFNMU13QUcyc1AwQ0xJdE9oWUR4N0N6elZhZ1BReHJQVnZrcWZBVHpHeFR4RnZuVFhIVVUzbHdnZGUzSzI3Q3FqVEwrM1lHQnZnYUpBVE9pNXd6QUhiNGVwUUJ2NHNHUFJ4Ykk2am8zOTJKM3c1VVUrZGdiWWUxOThCSDJBcS8xczQwcWYwWm1PVUpzSVhvd1plTGJoQ25jU0k4RGhCSGFSdlpMZ1Q0dUNCVVBnbmpFNytRSGVEa05rVHpjWEcxZDdGbUdib2dkV3pVdGpvekQwREFNYnhvQmdYaFR3UTEvZHNjNGc4bTM3WDh5UUprandQbktxVDJIRUFmQVVZckYxNG1sbjBTMlk3ZzZqdTRJdUdCQVZER0xvWWtKMHdURWVMWHp3b3pPS3htRHVWank3VmZCOHo4VHJid2tPR0ZBTHhrNkNGY3V4U2ZPK0twaktIc0RuTEJaWGl3VkNrTXZGVkZ1MmRXendveHhDQzlqVEUxbzBWdTd1N3A1WmgyTTRCUkNQVW1GWHdSRDJLY3dFU2JFTk8zMzNhOExkZ29Hb3owaklzYnNMRU8wd2dJNk5lV2llYk91dWFZSFhqaTFhVDhESnprSmR3Q2F6bzI3Rzk4SG9xa0FSWU9OTmdJcHljR2J4Rms0UkZRejgySUxwU3ZRNTNTMllEUEROTVdxK0FJc0ZlZ2pQT216cjcwVGdXb0MzRjlaSDVUUFNsLysybXZkWkFKMVV5OE1Ub3dzQ3JoNE9DV3VuUlpIcE1vRWQ0bUc3dDM5V296NDdCWU5yQnMxSkN3YUZ4SDdzUW94cng2UTUyTUsyM0FpcmVRVDR0TWtmbXdKZnZueDV2TG01ZVR3L1A5OEdpM3RQUG43OCtCU1VQTng3UE1xSER4ODJMdHFSRGo1Vk55T1hsNWViUCsySGI0NE5WOVZaMGJGcHZoY1hGMXYvOWZYMUFaOXQzcFAzK3ZYcnJmL2J0Mi9Qc3gwRHRobFVYM0dKeUdaWHdYejY5T2xwVUoyQ2dieDc5MjdqSVFtSXgwTS9KaDFYY0xPQ3dXS3JMaE9OcDIzNFlDejJVV3pCcUoySzVxVDVkdWNHWW1OQjhGQldRRTRSb012MG8zaFJNRE1Cc0YzREJvT3RZSC9MMkh2b0hjM1Y0M2RlU2ZZSE5ldEhYejE2UnJIanRVQWYrOG56WG4rZWJZWEtwdVBUY2xvN1RPV1lrd3FwZ0FMaG41dkFyMzVPS2xnVTROajRYc0ZVT1dib0hucXp2N1BDZzZzdExQMmRCc1VUUVhOQSswL0N6cVhlbHl0Y0xRVDBJd1VEMkFXM093ajdNajN0N2VSQ040cHV3WGkvU0FQNDRpUEh4c2NEb3ZuQ0I4WkRIbllqSG9iSjZmeGxLc0xHODlEaEFCM2VOa09XSEJsNy9hTUZBMkJub1EyZVN2djdneTBxamF1NkZVK2pWekNNaHl0MUVJeVZyeHo3QmVoOUVnTzZ5MUE0SnR1L1lqd1pkQjYxM1VWL2hSTlVCZU1scHE4bWlIMDFhVkhZSGFZcUdDNUdGMTdCRUJ3Yi9PbVBiN2huR3dKZEZsTmpVSmduN3pFSGtZL01OLzJ3cmNqc2dFcHZjVEJEbm5ISDRjd09BK2pDUTdRd29vSkJQdFNoYlF0bWRBSUFYVXhyejdIaHloMUZDeDM5MFErQ0Z2Q04xNC9hbzQwK0hTUGdqWU45M1RHQ3AxeDc3OEh5TFk3MnZ6ZEV5UjB6WG5hZEFXeTFZTmdYWVNhV1o5UDFNeE52TDdhQ3lZS2ZPakdORjdVVjdOK1RaMlNMUW9HT0JaTWhpKy9wOXVUYlJSVmpKQWR3WDd5UzZDQnlwSHJsbndKVnJObDhNaHU3dzFTd3ZqUW5MNDdxVDRtWm1MZTN0NC8vQWEwT1hOT1JycElsQUFBQUFFbEZUa1N1UW1DQ2QCFQ9kFgJmD2QWCAIDDxYCHwJnFgYCAw8QZGQWAWZkAgUPDxYCHwJnZBYSAgEPDxYCHwEFLOClrS%2Fgpafgpagg4KSu4KS%2B4KS54KS%2F4KSk4KWAICg3LzEyIERldGFpbHMpZGQCBQ8QZA8WJGYCAQICAgMCBAIFAgYCBwIIAgkCCgILAgwCDQIOAg8CEAIRAhICEwIUAhUCFgIXAhgCGQIaAhsCHAIdAh4CHwIgAiECIgIjFiQQBRMtLeCkqOCkv%2BCkteCkoeCkvi0tZWcQBQ%2FgpIXgpJXgpYvgpLLgpL4FATVnEAUV4KSF4KSu4KSw4KS%2B4KS14KSk4KWABQE3ZxAFFeCkrOClgeCksuCkoeCkvuCko%2BCkvgUBNGcQBRLgpK%2FgpLXgpKTgpK7gpL7gpLMFAjE0ZxAFD%2BCkteCkvuCktuCkv%2BCkrgUBNmcQBRXgpKfgpL7gpLDgpL7gpLbgpL%2FgpLUFAjI5ZxAFMeCkm%2BCkpOCljeCksOCkquCkpOClgCDgpLjgpILgpK3gpL7gpJzgpYDgpKjgpJfgpLAFAjE5ZxAFD%2BCknOCkvuCksuCkqOCkvgUCMThnEAUS4KSo4KS%2B4KSC4KSm4KWH4KShBQIxNWcQBQ%2FgpKrgpLDgpK3gpKPgpYAFAjE3ZxAFCeCkrOClgOCkoQUCMjdnEAUP4KSy4KS%2B4KSk4KWC4KSwBQIyOGcQBRXgpLngpL%2FgpILgpJfgpYvgpLLgpYAFAjE2ZxAFDOCkoOCkvuCko%2BClhwUCMjFnEAUP4KSq4KS%2B4KSy4KSY4KSwBQIzNmcQBRzgpK7gpILgpKzgpIgg4KSJ4KSq4KSo4KSX4KSwBQIyMmcQBRvgpLDgpKTgpY3gpKjgpL7gpJfgpL%2FgpLDgpYAFAjMyZxAFD%2BCksOCkvuCkr%2BCkl%2BCkoQUCMjRnEAUe4KS44KS%2F4KSC4KSn4KWB4KSm4KWB4KSw4KWN4KSXBQIzM2cQBRjgpJfgpKHgpJrgpL%2FgpLDgpYvgpLLgpYAFAjEyZxAFFeCkl%2BCli%2BCkguCkpuCkv%2BCkr%2BCkvgUCMTFnEAUY4KSa4KSC4KSm4KWN4KSw4KSq4KWC4KSwBQIxM2cQBRLgpKjgpL7gpJfgpKrgpYLgpLAFATlnEAUS4KSt4KSC4KSh4KS%2B4KSw4KS%2BBQIxMGcQBQ%2FgpLXgpLDgpY3gpKfgpL4FAThnEAUV4KSF4KS54KSu4KSm4KSo4KSX4KSwBQIyNmcQBQ%2FgpJzgpLPgpJfgpL7gpLUFATNnEAUM4KSn4KWB4KSz4KWHBQEyZxAFGOCkqOCkguCkpuClgeCksOCkrOCkvuCksAUBMWcQBQ%2FgpKjgpL7gpLbgpL%2FgpJUFAjIwZxAFG%2BCkleCli%2BCksuCljeCkueCkvuCkquClguCksAUCMzRnEAUM4KSq4KWB4KSj4KWHBQIyNWcQBRLgpLjgpL7gpILgpJfgpLLgpYAFAjM1ZxAFEuCkuOCkvuCkpOCkvuCksOCkvgUCMzFnEAUV4KS44KWL4KSy4KS%2B4KSq4KWC4KSwBQIzMGcWAQIHZAIHDxBkDxYkZgIBAgICAwIEAgUCBgIHAggCCQIKAgsCDAINAg4CDwIQAhECEgITAhQCFQIWAhcCGAIZAhoCGwIcAh0CHgIfAiACIQIiAiMWJBAFEy0t4KSo4KS%2F4KS14KSh4KS%2BLS1lZxAFD%2BCkheCkleCli%2BCksuCkvgUBNWcQBRXgpIXgpK7gpLDgpL7gpLXgpKTgpYAFATdnEAUV4KSs4KWB4KSy4KSh4KS%2B4KSj4KS%2BBQE0ZxAFEuCkr%2BCkteCkpOCkruCkvuCkswUCMTRnEAUP4KS14KS%2B4KS24KS%2F4KSuBQE2ZxAFFeCkp%2BCkvuCksOCkvuCktuCkv%2BCktQUCMjlnEAUx4KSb4KSk4KWN4KSw4KSq4KSk4KWAIOCkuOCkguCkreCkvuCknOClgOCkqOCkl%2BCksAUCMTlnEAUP4KSc4KS%2B4KSy4KSo4KS%2BBQIxOGcQBRLgpKjgpL7gpILgpKbgpYfgpKEFAjE1ZxAFD%2BCkquCksOCkreCko%2BClgAUCMTdnEAUJ4KSs4KWA4KShBQIyN2cQBQ%2FgpLLgpL7gpKTgpYLgpLAFAjI4ZxAFFeCkueCkv%2BCkguCkl%2BCli%2BCksuClgAUCMTZnEAUM4KSg4KS%2B4KSj4KWHBQIyMWcQBQ%2FgpKrgpL7gpLLgpJjgpLAFAjM2ZxAFHOCkruCkguCkrOCkiCDgpIngpKrgpKjgpJfgpLAFAjIyZxAFG%2BCksOCkpOCljeCkqOCkvuCkl%2BCkv%2BCksOClgAUCMzJnEAUP4KSw4KS%2B4KSv4KSX4KShBQIyNGcQBR7gpLjgpL%2FgpILgpKfgpYHgpKbgpYHgpLDgpY3gpJcFAjMzZxAFGOCkl%2BCkoeCkmuCkv%2BCksOCli%2BCksuClgAUCMTJnEAUV4KSX4KWL4KSC4KSm4KS%2F4KSv4KS%2BBQIxMWcQBRjgpJrgpILgpKbgpY3gpLDgpKrgpYLgpLAFAjEzZxAFEuCkqOCkvuCkl%2BCkquClguCksAUBOWcQBRLgpK3gpILgpKHgpL7gpLDgpL4FAjEwZxAFD%2BCkteCksOCljeCkp%2BCkvgUBOGcQBRXgpIXgpLngpK7gpKbgpKjgpJfgpLAFAjI2ZxAFD%2BCknOCks%2BCkl%2BCkvuCktQUBM2cQBQzgpKfgpYHgpLPgpYcFATJnEAUY4KSo4KSC4KSm4KWB4KSw4KSs4KS%2B4KSwBQExZxAFD%2BCkqOCkvuCktuCkv%2BCklQUCMjBnEAUb4KSV4KWL4KSy4KWN4KS54KS%2B4KSq4KWC4KSwBQIzNGcQBQzgpKrgpYHgpKPgpYcFAjI1ZxAFEuCkuOCkvuCkguCkl%2BCksuClgAUCMzVnEAUS4KS44KS%2B4KSk4KS%2B4KSw4KS%2BBQIzMWcQBRXgpLjgpYvgpLLgpL7gpKrgpYLgpLAFAjMwZxYBAgdkAg0PEA8WBh4ORGF0YVZhbHVlRmllbGQFCnRhbHVrYWNvZGUeDURhdGFUZXh0RmllbGQFBmR0bmFtZR4LXyFEYXRhQm91bmRnZBAVChMtLeCkqOCkv%2BCkteCkoeCkvi0tD%2BCkleCkqOCljeCkqOCkoRjgpJbgpYHgpLLgpKTgpL7gpKzgpL7gpKYV4KSX4KSC4KSX4KS%2B4KSq4KWB4KSwMeCkm%2BCkpOCljeCksOCkquCkpOClgCDgpLjgpILgpK3gpL7gpJzgpYDgpKjgpJfgpLAM4KSq4KWI4KSg4KSjGOCkq%2BClgeCksuCkguCkrOCljeCksOClgBXgpLXgpYjgpJzgpL7gpKrgpYHgpLAV4KS44KS%2F4KSy4KWN4KSy4KWL4KShEuCkuOCli%2BCkr%2BCkl%2BCkvuCktRUKEy0t4KSo4KS%2F4KS14KSh4KS%2BLS0BMQE2ATgBNQE5ATQBNwEzATIUKwMKZ2dnZ2dnZ2dnZxYBAgJkAhMPEA8WBh8EBQVjY29kZR8FBQx2aWxsYWdlX25hbWUfBmdkEBVKEy0t4KSo4KS%2F4KS14KSh4KS%2BLS0b4KSF4KSs4KWN4KSm4KWB4KSy4KSq4KWB4KSwFeCkhuCkluCkpOCkteCkvuCkoeCkvhLgpIbgpJzgpK7gpKrgpYHgpLAV4KSH4KSC4KSm4KS%2B4KSq4KWB4KSwEuCkleCkqOCkleCktuClgOCksxjgpJXgpLjgpL7gpKzgpJbgpYfgpKHgpL4b4KSV4KS%2B4KSX4KSc4KWA4KSq4KWB4KSw4KS%2BFeCkleCkvuCkqOCkoeCkl%2BCkvuCktRLgpJXgpYzgpJ%2FgpJfgpL7gpLUV4KSW4KSk4KSo4KS%2B4KSq4KWB4KSwKOCkluCkvuCkguCkoeClgCDgpKrgpL%2FgpILgpKrgpLPgpJfgpL7gpLUS4KSW4KS%2B4KS44KSq4KWB4KSwEuCkluCkv%2BCksOCljeCkoeClgBjgpJbgpYHgpLLgpKTgpL7gpKzgpL7gpKYP4KSX4KSm4KS%2B4KSo4KS%2BGOCkl%2BCkguCkp%2BClh%2BCktuCljeCkteCksCXgpJfgpLLgpY3gpLLgpYcg4KSs4KWL4KSw4KSX4KS%2B4KSC4KS1FeCkl%2BCli%2BCks%2BClh%2BCkl%2BCkvuCktRjgpJjgpYvgpKHgpYfgpJfgpL7gpILgpLUV4KSa4KS%2F4KSC4KSa4KWL4KSy4KWAGOCknOCkvuCkq%2BCksOCkteCkvuCkoeClgAngpJ3gpLDgpYAl4KSf4KS%2B4KSV4KSz4KWAIOCksOCkvuCknOCkvuCksOCkvuCkrxjgpKTgpL7gpJzgpKjgpL7gpKrgpYHgpLAV4KSk4KS%2F4KS44KSX4KS%2B4KSC4KS1EuCkpuCksOClh%2BCkl%2BCkvuCktSXgpKbgpYfgpLXgpLPgpL7gpKPgpL4g4KSW4KWB4KSw4KWN4KSmK%2BCkpuClh%2BCkteCks%2BCkvuCko%2BCkviDgpKzgpYHgpKbgpY3gpLDgpYHgpJUV4KSn4KS%2B4KSu4KSj4KSX4KS%2B4KS1D%2BCkp%2BCkvuCkruCko%2BClgBvgpKjgpILgpKbgpY3gpLDgpL7gpKzgpL7gpKYo4KSo4KS%2F4KSw4KSX4KWB4KSh4KWAIOCkluClgeCksOCljeCkpuClhyXgpKjgpL%2FgpLDgpJfgpYHgpKHgpYAg4KSs4KWB4KSm4KWB4KSVFeCkquCks%2BCkuOCkl%2BCkvuCkguCktRXgpKrgpLPgpLjgpLXgpL7gpKHgpYAP4KSq4KS%2B4KSh4KSz4KWAEuCkquCkv%2BCkquCljeCksOClgBjgpKzgpL7gpKbgpLLgpL7gpKzgpL7gpIgP4KSs4KWL4KSh4KSW4KS%2BFeCkrOCli%2BCksOCkteCkvuCkoeClgAzgpK3gpKHgpJzgpYAY4KSt4KS%2B4KSC4KSh4KWH4KSX4KS%2B4KS1FeCkruCkguCkrOCkvuCkquClgeCksBXgpK7gpK7gpKjgpL7gpKrgpYHgpLAY4KSu4KSu4KWB4KSw4KS%2B4KSs4KS%2B4KSmGOCkruCksuCljeCkleCkvuCkquClgeCksBXgpK7gpLngpK7gpKbgpKrgpYHgpLAV4KSu4KS%2B4KSf4KSw4KSX4KS%2B4KS1FeCkruCkvuCkteCkuOCkvuCks%2BCkvhjgpK7gpY3gpLngpYjgpLjgpK7gpL7gpLMS4KSv4KWH4KS44KSX4KS%2B4KS1GOCksOCkuOClgeCksuCkquClgeCksOCkvgngpLDgpYfgpLIV4KSy4KS%2B4KSu4KSj4KSX4KS%2B4KS1DOCksuCli%2BCko%2BClgA%2FgpLXgpKHgpJfgpL7gpLUb4KS14KSh4KWL4KSm4KSW4KWB4KSw4KWN4KSmIuCkteCkoeCli%2BCkpiDgpKzgpYHgpKbgpY3gpLDgpYHgpJUV4KS14KS%2F4KSw4KSu4KSX4KS%2B4KS1D%2BCkteClh%2BCksOClgeCksyHgpLbgpILgpJXgpLDgpKrgpYHgpLDgpLXgpL7gpKHgpYAV4KS24KS54KSc4KSk4KSq4KWB4KSwGOCktuClgeCksuClgOCkreCkguCknOCkqBjgpLbgpYfgpJXgpL7gpKrgpYHgpLDgpYAS4KS24KWH4KSW4KSq4KWB4KSwDOCkuOCksOCkvuCkiBjgpLjgpL7gpLLgpYHgpJbgpYfgpKHgpL4V4KS44KS%2B4KS14KSW4KWH4KSh4KS%2BIeCkuOCkvuCkteCkguCkl%2BClgOCkrOCkvuCknOCkvuCksB7gpLjgpYHgpLLgpY3gpKTgpL7gpKjgpKrgpYHgpLAh4KS44KWB4KSy4KWN4KSk4KS%2B4KSo4KS%2B4KSs4KS%2B4KSmFeCkuOCli%2BCkqOCkluClh%2BCkoeCkvhXgpLjgpYvgpKzgpLLgpJfgpL7gpLUVShMtLeCkqOCkv%2BCkteCkoeCkvi0tEjI3MTkwMDA2MDIzOTAxMDAwMBIyNzE5MDAwNjAyMzg2MDAwMDASMjcxOTAwMDYwMjM4NTcwMDAwEjI3MTkwMDA2MDIzODg4MDAwMBIyNzE5MDAwNjAyMzg5NzAwMDASMjcxOTAwMDYwMjM4NzEwMDAwEjI3MTkwMDA2MDIzODc2MDAwMBIyNzE5MDAwNjAyMzg5ODAwMDASMjcxOTAwMDYwMjM4NTAwMDAwEjI3MTkwMDA2MDIzOTA2MDAwMBIyNzE5MDAwNjAyMzkyMjAwMDASMjcxOTAwMDYwMjM4NjEwMDAwEjI3MTkwMDA2MDIzODc4MDAwMBIyNzE5MDAwNjQxOTA2MDAwMDASMjcxOTAwMDYwMjM5MTQwMDAwEjI3MTkwMDA2MDIzODc5MDAwMBIyNzE5MDAwNjAyMzg1ODAwMDASMjcxOTAwMDYwMjM5MjAwMDAwEjI3MTkwMDA2MDIzOTIzMDAwMBIyNzE5MDAwNjAyMzg1OTAwMDASMjcxOTAwMDYwMjM5MjEwMDAwEjI3MTkwMDA2MDIzODgzMDAwMBIyNzE5MDAwNjAyMzkwNDAwMDASMjcxOTAwMDYwMjM4OTIwMDAwEjI3MTkwMDA2MDIzODUxMDAwMBIyNzE5MDAwNjAyMzg4MTAwMDASMjcxOTAwMDYwMjM5MDgwMDAwEjI3MTkwMDA2MDIzOTA3MDAwMBIyNzE5MDAwNjAyMzg5NjAwMDASMjcxOTAwMDYwMjM4ODYwMDAwEjI3MTkwMDA2MDIzODc1MDAwMBIyNzE5MDAwNjAyMzg1MzAwMDASMjcxOTAwMDYwMjM4NTUwMDAwEjI3MTkwMDA2MDIzODU0MDAwMBIyNzE5MDAwNjAyMzg2MjAwMDASMjcxOTAwMDYwMjM4ODIwMDAwEjI3MTkwMDA2MDIzODU2MDAwMBIyNzE5MDAwNjAyMzkyNzAwMDASMjcxOTAwMDYwMjM4ODQwMDAwEjI3MTkwMDA2MDIzOTE1MDAwMBIyNzE5MDAwNjAyMzkxODAwMDASMjcxOTAwMDYwMjM5MTIwMDAwEjI3MTkwMDA2MDIzODcwMDAwMBIyNzE5MDAwNjAyMzkxNjAwMDASMjcxOTAwMDYwMjM4OTEwMDAwEjI3MTkwMDA2MDIzODczMDAwMBIyNzE5MDAwNjAyMzg5OTAwMDASMjcxOTAwMDYwMjM5MDkwMDAwEjI3MTkwMDA2MDIzODc3MDAwMBIyNzE5MDAwNjAyMzkwMjAwMDASMjcxOTAwMDYwMjM5MTEwMDAwEjI3MTkwMDA2MDIzOTI1MDAwMBIyNzE5MDAwNjAyMzg5NDAwMDASMjcxOTAwMDYwMjM5MDMwMDAwEjI3MTkwMDA2MDIzODg3MDAwMBIyNzE5MDAwNjAyMzg4MDAwMDASMjcxOTAwMDYwMjM5MDAwMDAwEjI3MTkwMDA2MDIzOTEwMDAwMBIyNzE5MDAwNjAyMzkwNTAwMDASMjcxOTAwMDYwMjM4NjQwMDAwEjI3MTkwMDA2MDIzOTI0MDAwMBIyNzE5MDAwNjAyMzg3MjAwMDASMjcxOTAwMDYwMjM4NzQwMDAwEjI3MTkwMDA2MDIzODYzMDAwMBIyNzE5MDAwNjAyMzg5MDAwMDASMjcxOTAwMDYwMjM5MTcwMDAwEjI3MTkwMDA2MDIzODY3MDAwMBIyNzE5MDAwNjAyMzg4NTAwMDASMjcxOTAwMDYwMjM4OTMwMDAwEjI3MTkwMDA2MDIzOTEzMDAwMBIyNzE5MDAwNjAyMzg5NTAwMDASMjcxOTAwMDYwMjM5MTkwMDAwEjI3MTkwMDA2MDIzODg5MDAwMBQrA0pnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZ2dnZxYBZmQCFQ8PFgIfAWVkZAIXDxBkDxYBZhYBBUPgpLjgpLDgpY3gpLXgpYcg4KSo4KSC4KSs4KSwL%2BCkl%2BCknyDgpKjgpILgpKzgpLAoU3VydmV5L0dhdCBOdW1iZXIpFgFmZAIZDxAPFgYfBAUEc19pZB8FBQdzX2VuYW1lHwZnZBAVAxMtLeCkqOCkv%2BCkteCkoeCkvi0tHSDgpLjgpLDgpY3gpLXgpYcg4KSo4KSC4KSs4KSwL%2BCkheCkleCljeCkt%2BCksOClgCDgpLjgpLDgpY3gpLXgpYcg4KSo4KSC4KSs4KSwFQMTLS3gpKjgpL%2FgpLXgpKHgpL4tLQEyATgUKwMDZ2dnFgECAWQCGw9kFg4CAQ8PFgIfAQVA4KS44KSw4KWN4KS14KWHIOCkqOCkguCkrOCksCjgpK3gpL7gpJctMSkoU3VydmV5IE51bWJlcihQYXJ0LTEpKWRkAgcPDxYEHwFlHwJoZGQCCw8PFgIfAQUr4KS44KSw4KWN4KS14KWHIOCkqOCkguCkrOCksChTdXJ2ZXkgTnVtYmVyKWRkAg8PEGQQFQAVABQrAwAWAGQCGw8QZGQWAWZkAiMPFgIfAwWCFWRhdGE6aW1hZ2UvcG5nO2Jhc2U2NCxpVkJPUncwS0dnb0FBQUFOU1VoRVVnQUFBSXdBQUFBb0NBWUFBQUFzVFJMR0FBQUFBWE5TUjBJQXJzNGM2UUFBQUFSblFVMUJBQUN4and2OFlRVUFBQUFKY0VoWmN3QUFEc01BQUE3REFjZHZxR1FBQUFkbVNVUkJWSGhlMVZ3N2NoVTdFUFZtcVBJYUtDS0h6c2pJcVNJaWRPTElUaHlUa0JPd0FJb1ZzQUUyNEEyd0FTL0E3eDNqTTNWdXUzL1M2RjdnVkhXTlJuMzZJNmxIbzdsOHptNXZieDhWOXY0VVFNelJ1TXFuL2FnUFlNWW1RdVdMK203TURtOWwvaFpldm1mUDF5bllaUFcrR2tpbEI3citablVqR1BHVDVUMlRUMll6NDY5QzVuTlh3WGpvRENEaXpBdytzNEdPK29wSFpMelYwUHhPZ1JXeFhyeVMvaGJZdkU2ZDUyeThVOXVkQ3N4ditRN3pyMkRQd2xKNHI0ajhSdjBaWm13eXJQQTNYVENyQnpPTFUrY3hFcS9pcnZRVlFlMUdmWGo4ZzRMeENPeXJna0ZQc1loc0kyN0U3NEMyc3o3MnhDWTZQbGJFT1FhcXZQNjZNOHpma28vbThhOHVyb1hISC9XeDdUQmR3ejI4MGVReXdCZjlqZmkxM01oMnhPY29abnhYZVhkOWtqZVRBL0RpREJNNUdrMW9CZFJYNW5kbHpGV3dPWTNrMk9HZVlzeUlZZVA4a2Era0ZZUHQrbGc1c1IxZjRNekc5T3pZRi9tY2pUV0w5TkRiU2FiaWRBZWt2SzROQUs3bGo5Z2ZDNnR6cVB4Rit0azhJcnYySzJrUGp1R3pneFZ4dXo1bVkrM044VlJ6eXpoUEJiTXFxUFd6ZWpEcUwvTTlHdGZqci9EaG9jTWJqVzFoN1dmOFJUYmhHUVlHbnRGSThJeExuYjBDSGJ0allXOXNjTG84dldhb09LcnYrQ05HdUFENFE0ZGVCdkFDalFidllxWGZ6TmN4OHE5OGV2cGo1RkVoaXNsKzFTODV3N3g5Ky9iSjd1enNMQlZ5d1AvNjlldmp3OFBEczRmZmdKN3hmLzc4dWRtaHJWQmRKVy9ldkhtOHVycDY0VU9odWE4Q3g4RXI4T3ZYcjZkY1hyMTZ0Y1ZERzMzUVZWQmZGbDQ4RDFaZjNSUHMzMmFvQ2hRQmRpZ0FUb0FLZEY1YkpZcXJmQ3kyOHFxQ29hMk5pWVVCYk16UG56OXZIQXZMQmJRdmFsdDgvLzc5SUJkUHdPbUNzYktZbVc0V0J3VXpHeUFxbUVnUWgyMDhZUjYwS096dVVCVk1KaWdPZ3VObHdWVGp0M3JlWjNiUVlmZXdlWGdDN3YzOS9iUGxJYklZWGFpUFdYOVBCZE14empoYU1CVXdJZnBFUTd3bmk3c0s5Rm5Cc0FDaS9CRHYvZnYzR3g5aVg0WEhCblkyeGthZVAzNzhlTmI4emx2bkQ3bk9JRnVmQ3RZMjgxV3Y4UCtBZzh6SlNNRVFPTU5razZSRm9RV0RQRVlLaHRBY282Mi84a0ZrUE5XeGpTdmlZamRGc1hyMmVxNEJzaGlFeDlHK2pvOVJ0SGNZQmZocU0xTXdBRzJzUDBDTEl0T2hZRHg3Q3p6VmFnUFF4clBWdmtxZkFUekd4VHhGdm5UWEhVVTNsd2dkZTNLMjdDcWpUTCszWUdCdmdhSkFUT2k1d3pBSGI0ZXBRQnY0c0dQUnhiSTZqbzM5MkozdzVVVStkZ2JZZTE5OEJIMkFxLzFzNDBxZjBabU9VSnNJWG93WmVMYmhDbmNTSThEaEJIYVJ2WkxnVDR1Q0JVUGduakU3K1FIZURrTmtUemNYRzFkN0ZtR2JvZ2RXelV0am96RDBEQU1ieG9CZ1hoVHdRMS9kc2M0ZzhtMzdYOHlRSmtqd1BuS3FUMkhFQWZBVVlyRjE0bWxuMFMyWTdnNmp1NEl1R0JBVkRHTG9Za0owd1RFZUxYendvek9LeG1EdVZqeTdWZkI4ejhUcmJ3a09HRkFMeGs2Q0ZjdXhTZk8rS3BqS0hzRG5MQlpYaXdWQ2tNdkZWRnUyZFd6d294eENDOWpURTFvMFZ1N3U3cDVaaDJNNEJSQ1BVbUZYd1JEMktjd0VTYkVOTzMzM2E4TGRnb0dvejBqSXNic0xFTzB3Z0k2TmVXaWViT3V1YVlIWGppMWFUOERKemtKZHdDYXpvMjdHOThIb3FrQVJZT05OZ0lweWNHYnhGazRSRlF6ODJJTHBTdlE1M1MyWURQRE5NV3ErQUlzRmVnalBPbXpyNzBUZ1dvQzNGOVpINVRQU2wvKzJtdmRaQUoxVXk4TVRvd3NDcmg0T0NXdW5SWkhwTW9FZDRtRzd0MzlXb3o0N0JZTnJCczFKQ3dhRnhIN3NRb3hyeDZRNTJNSzIzQWlyZVFUNHRNa2Ztd0pmdm54NXZMbTVlVHcvUDk4R2kzdFBQbjc4K0JTVVBOeDdQTXFIRHg4Mkx0cVJEajVWTnlPWGw1ZWJQKzJIYjQ0TlY5VlowYkZwdmhjWEYxdi85ZlgxQVo5dDNwUDMrdlhycmYvYnQyL1BzeDBEdGhsVVgzR0p5R1pYd1h6NjlPbHBVSjJDZ2J4NzkyN2pJUW1JeDBNL0poMVhjTE9Dd1dLckxoT05wMjM0WUN6MlVXekJxSjJLNXFUNWR1Y0dZbU5COEZCV1FFNFJvTXYwbzNoUk1ETUJzRjNEQm9PdFlIL0wySHZvSGMzVjQzZGVTZllITmV0SFh6MTZSckhqdFVBZis4bnpYbitlYllYS3B1UFRjbG83VE9XWWt3cXBnQUxobjV2QXIzNU9LbGdVNE5qNFhzRlVPV2JvSG5xenY3UENnNnN0TFAyZEJzVVRRWE5BKzAvQ3pxWGVseXRjTFFUMEl3VUQyQVczT3dqN01qM3Q3ZVJDTjRwdXdYaS9TQVA0NGlQSHhzY0Rvdm5DQjhaREhuWWpIb2JKNmZ4bEtzTEc4OURoQUIzZU5rT1dIQmw3L2FNRkEyQm5vUTJlU3Z2N2d5MHFqYXU2RlUralZ6Q01oeXQxRUl5VnJ4ejdCZWg5RWdPNnkxQTRKdHUvWWp3WmRCNjEzVVYvaFJOVUJlTWxwcThtaUgwMWFWSFlIYVlxR0M1R0YxN0JFQndiL09tUGI3aG5Hd0pkRmxOalVKZ243ekVIa1kvTU4vMndyY2pzZ0VwdmNUQkRubkhINGN3T0ErakNRN1F3b29KQlB0U2hiUXRtZEFJQVhVeHJ6N0hoeWgxRkN4MzkwUStDRnZDTjE0L2FvNDArSFNQZ2pZTjkzVEdDcDF4Nzc4SHlMWTcydnpkRXlSMHpYbmFkQVd5MVlOZ1hZU2FXWjlQMU14TnZMN2FDeVlLZk9qR05GN1VWN04rVFoyU0xRb0dPQlpNaGkrL3A5dVRiUlJWakpBZHdYN3lTNkNCeXBIcmxud0pWck5sOE1odTd3MVN3dmpRbkw0N3FUNG1abUxlM3Q0Ly9BYTBPWE5PUnJwSWxBQUFBQUVsRlRrU3VRbUNDZAInDw8WAh8CaGRkAgcPZBYQAgMPEGRkFgBkAgkPEGRkFgFmZAIPDxBkZBYBZmQCFQ8QZGQWAWZkAhsPEGRkFgFmZAIhDxBkZBYBZmQCMw8QZGQWAWZkAjcPFgIfAwWCFWRhdGE6aW1hZ2UvcG5nO2Jhc2U2NCxpVkJPUncwS0dnb0FBQUFOU1VoRVVnQUFBSXdBQUFBb0NBWUFBQUFzVFJMR0FBQUFBWE5TUjBJQXJzNGM2UUFBQUFSblFVMUJBQUN4and2OFlRVUFBQUFKY0VoWmN3QUFEc01BQUE3REFjZHZxR1FBQUFkbVNVUkJWSGhlMVZ3N2NoVTdFUFZtcVBJYUtDS0h6c2pJcVNJaWRPTElUaHlUa0JPd0FJb1ZzQUUyNEEyd0FTL0E3eDNqTTNWdXUzL1M2RjdnVkhXTlJuMzZJNmxIbzdsOHptNXZieDhWOXY0VVFNelJ1TXFuL2FnUFlNWW1RdVdMK203TURtOWwvaFpldm1mUDF5bllaUFcrR2tpbEI3citablVqR1BHVDVUMlRUMll6NDY5QzVuTlh3WGpvRENEaXpBdytzNEdPK29wSFpMelYwUHhPZ1JXeFhyeVMvaGJZdkU2ZDUyeThVOXVkQ3N4ditRN3pyMkRQd2xKNHI0ajhSdjBaWm13eXJQQTNYVENyQnpPTFUrY3hFcS9pcnZRVlFlMUdmWGo4ZzRMeENPeXJna0ZQc1loc0kyN0U3NEMyc3o3MnhDWTZQbGJFT1FhcXZQNjZNOHpma28vbThhOHVyb1hISC9XeDdUQmR3ejI4MGVReXdCZjlqZmkxM01oMnhPY29abnhYZVhkOWtqZVRBL0RpREJNNUdrMW9CZFJYNW5kbHpGV3dPWTNrMk9HZVlzeUlZZVA4a2Era0ZZUHQrbGc1c1IxZjRNekc5T3pZRi9tY2pUV0w5TkRiU2FiaWRBZWt2SzROQUs3bGo5Z2ZDNnR6cVB4Rit0azhJcnYySzJrUGp1R3pneFZ4dXo1bVkrM044VlJ6eXpoUEJiTXFxUFd6ZWpEcUwvTTlHdGZqci9EaG9jTWJqVzFoN1dmOFJUYmhHUVlHbnRGSThJeExuYjBDSGJ0allXOXNjTG84dldhb09LcnYrQ05HdUFENFE0ZGVCdkFDalFidllxWGZ6TmN4OHE5OGV2cGo1RkVoaXNsKzFTODV3N3g5Ky9iSjd1enNMQlZ5d1AvNjlldmp3OFBEczRmZmdKN3hmLzc4dWRtaHJWQmRKVy9ldkhtOHVycDY0VU9odWE4Q3g4RXI4T3ZYcjZkY1hyMTZ0Y1ZERzMzUVZWQmZGbDQ4RDFaZjNSUHMzMmFvQ2hRQmRpZ0FUb0FLZEY1YkpZcXJmQ3kyOHFxQ29hMk5pWVVCYk16UG56OXZIQXZMQmJRdmFsdDgvLzc5SUJkUHdPbUNzYktZbVc0V0J3VXpHeUFxbUVnUWgyMDhZUjYwS096dVVCVk1KaWdPZ3VObHdWVGp0M3JlWjNiUVlmZXdlWGdDN3YzOS9iUGxJYklZWGFpUFdYOVBCZE14empoYU1CVXdJZnBFUTd3bmk3c0s5Rm5Cc0FDaS9CRHYvZnYzR3g5aVg0WEhCblkyeGthZVAzNzhlTmI4emx2bkQ3bk9JRnVmQ3RZMjgxV3Y4UCtBZzh6SlNNRVFPTU5razZSRm9RV0RQRVlLaHRBY282Mi84a0ZrUE5XeGpTdmlZamRGc1hyMmVxNEJzaGlFeDlHK2pvOVJ0SGNZQmZocU0xTXdBRzJzUDBDTEl0T2hZRHg3Q3p6VmFnUFF4clBWdmtxZkFUekd4VHhGdm5UWEhVVTNsd2dkZTNLMjdDcWpUTCszWUdCdmdhSkFUT2k1d3pBSGI0ZXBRQnY0c0dQUnhiSTZqbzM5MkozdzVVVStkZ2JZZTE5OEJIMkFxLzFzNDBxZjBabU9VSnNJWG93WmVMYmhDbmNTSThEaEJIYVJ2WkxnVDR1Q0JVUGduakU3K1FIZURrTmtUemNYRzFkN0ZtR2JvZ2RXelV0am96RDBEQU1ieG9CZ1hoVHdRMS9kc2M0ZzhtMzdYOHlRSmtqd1BuS3FUMkhFQWZBVVlyRjE0bWxuMFMyWTdnNmp1NEl1R0JBVkRHTG9Za0owd1RFZUxYendvek9LeG1EdVZqeTdWZkI4ejhUcmJ3a09HRkFMeGs2Q0ZjdXhTZk8rS3BqS0hzRG5MQlpYaXdWQ2tNdkZWRnUyZFd6d294eENDOWpURTFvMFZ1N3U3cDVaaDJNNEJSQ1BVbUZYd1JEMktjd0VTYkVOTzMzM2E4TGRnb0dvejBqSXNic0xFTzB3Z0k2TmVXaWViT3V1YVlIWGppMWFUOERKemtKZHdDYXpvMjdHOThIb3FrQVJZT05OZ0lweWNHYnhGazRSRlF6ODJJTHBTdlE1M1MyWURQRE5NV3ErQUlzRmVnalBPbXpyNzBUZ1dvQzNGOVpINVRQU2wvKzJtdmRaQUoxVXk4TVRvd3NDcmg0T0NXdW5SWkhwTW9FZDRtRzd0MzlXb3o0N0JZTnJCczFKQ3dhRnhIN3NRb3hyeDZRNTJNSzIzQWlyZVFUNHRNa2Ztd0pmdm54NXZMbTVlVHcvUDk4R2kzdFBQbjc4K0JTVVBOeDdQTXFIRHg4Mkx0cVJEajVWTnlPWGw1ZWJQKzJIYjQ0TlY5VlowYkZwdmhjWEYxdi85ZlgxQVo5dDNwUDMrdlhycmYvYnQyL1BzeDBEdGhsVVgzR0p5R1pYd1h6NjlPbHBVSjJDZ2J4NzkyN2pJUW1JeDBNL0poMVhjTE9Dd1dLckxoT05wMjM0WUN6MlVXekJxSjJLNXFUNWR1Y0dZbU5COEZCV1FFNFJvTXYwbzNoUk1ETUJzRjNEQm9PdFlIL0wySHZvSGMzVjQzZGVTZllITmV0SFh6MTZSckhqdFVBZis4bnpYbitlYllYS3B1UFRjbG83VE9XWWt3cXBnQUxobjV2QXIzNU9LbGdVNE5qNFhzRlVPV2JvSG5xenY3UENnNnN0TFAyZEJzVVRRWE5BKzAvQ3pxWGVseXRjTFFUMEl3VUQyQVczT3dqN01qM3Q3ZVJDTjRwdXdYaS9TQVA0NGlQSHhzY0Rvdm5DQjhaREhuWWpIb2JKNmZ4bEtzTEc4OURoQUIzZU5rT1dIQmw3L2FNRkEyQm5vUTJlU3Z2N2d5MHFqYXU2RlUralZ6Q01oeXQxRUl5VnJ4ejdCZWg5RWdPNnkxQTRKdHUvWWp3WmRCNjEzVVYvaFJOVUJlTWxwcThtaUgwMWFWSFlIYVlxR0M1R0YxN0JFQndiL09tUGI3aG5Hd0pkRmxOalVKZ243ekVIa1kvTU4vMndyY2pzZ0VwdmNUQkRubkhINGN3T0ErakNRN1F3b29KQlB0U2hiUXRtZEFJQVhVeHJ6N0hoeWgxRkN4MzkwUStDRnZDTjE0L2FvNDArSFNQZ2pZTjkzVEdDcDF4Nzc4SHlMWTcydnpkRXlSMHpYbmFkQVd5MVlOZ1hZU2FXWjlQMU14TnZMN2FDeVlLZk9qR05GN1VWN04rVFoyU0xRb0dPQlpNaGkrL3A5dVRiUlJWakpBZHdYN3lTNkNCeXBIcmxud0pWck5sOE1odTd3MVN3dmpRbkw0N3FUNG1abUxlM3Q0Ly9BYTBPWE5PUnJwSWxBQUFBQUVsRlRrU3VRbUNDZAIHDxYCHwJoZAIJDxYCHwJoZAILDxYCHwJoFgICAQ8WAh8CaGQCAw8WAh8CaGQCBQ8PFgIfAQUaYmh1bGVraC5tYWhhYmh1bWkuZ292LmluLTBkZBgBBR5fX0NvbnRyb2xzUmVxdWlyZVBvc3RCYWNrS2V5X18WAQUlY3RsMDAkQ29udGVudFBsYWNlSG9sZGVyMSRidG5yZWZlcmVzaBaeaH4v9FHS9tcMxBgD2GbqrvvqN%2BN7mbA1JH%2Fl%2Bnb5&__VIEWSTATEGENERATOR=73A8AD02&__EVENTVALIDATION=%2FwEdALoBPP944hkf%2FuTWmqP6sm3DswWMtF9jXrjBxuiIvTocdtERdbVG%2BWiyQmibevZmsL23YF7UTJKj4dc0SHQZwIhKLDkSBPh1gKA%2BqkXn6lNBX2PZBpWvBWEV%2BOWzQc0Vbcu0%2B2xghbnV6VZaz4WQxzPrYtYJytNPBmGCe5iiqhFZvaVMTYFWnmcRSvGEidJRLvFDz4IyzMs886%2BJa5yM41XL88bn1uQM2VcZvPicLxfkAMuSopJDPjURAt49Z7dhQPHPubWE1a0qnhP59ShqsjrXSjA%2B%2B%2FowcfIehPqafaoqMqijRDrEHnKRmOzcOMo1Vp50%2B43Wwtv%2Bg%2F%2FDjfcMvZS4AlcxVhJlilZeibikv8y%2Fwlyl%2BzS9LS40jWJJ2lf7EIWYL5aSw9JMKL3rZfPWNIvFaA074c2iCvIoKjbs2%2F%2BabQE3a%2FiIlZSBHTUG%2Fmjoir5dgMUoFX0swY7LwGCiUa6cQYfDc9xM%2Bav5hzJXfhWQsmpMZbZadG9YnCs3GGmnSfkO7BJVhIkNRhoVh6Rn%2B2epKPn2%2BJkS2yoY9cqqL%2BAfq7KCyZhP2W2DJS9vcLfA7vnw9DLVOZIXqipYXDPyXCEY7pcmrY5Dmadk4Cs7K8f5ZR6YWOYhPAexTjOe1Cqed%2BHVvbBxleNjc1F7sC2f5RnvlaefsyAAKbNGpL2dSuXfVy3SpfCRHuP7I2s0Su%2Fd%2BtKRupFmCDBMK20VzKbqHXeSo21p7%2BXmfWeZTSFi%2Ff3yzbhBUL9m%2FUnf2uPR3q6rXaefJKbvf%2BhCW8IAXLGpQrvb5VlZEHWYeok5FP%2FYN5b59lReymganOVyetus%2B%2FDvgQCX9k8q%2FwSTYbDwT%2FXaZlhlkua9vcShaLu3RfyzWfNILVZWHMgHzfg5jk1XcKBi3yOqNJlX7ZCsWxXe3ua1LjU%2BEUpt7PugJ0zZ7q7TSjozFtLIa7u6xuEdbyJUmnl5GFQoGArKZn3slrytlPNvpSnT7YEeYb%2Fe%2Fh6Y9QRLXg3UlNqZ%2Bkd2iG4MTZTD%2F5fZWm0Qqj6wXobCG0hw5Zu56CyqadGEuvIRfUBCvJcdpE4EH8HeEPnB1Zq2ngvT7bH5TY2m7%2BydEW14CswYAZFGjf4WrNf7pJUqdF0Qkh5ZhnEvT0YDQ4XNx3QG5sAoLNJywT%2BFyGNrP%2BUgA%2BSD7%2Fdfn2LFrDqM362M8d2lBXwS%2B40NW2%2F2RyJ1H17zmbl8qXEjwJQjy%2Fwq6Uusr9kcLhlUlBHMr1m6tjIgQNBzPovaBza4M765TaKkYkGEXABNDeq3yQ2XfENx8omuXdYJvNj6sOgnXZmebJmaU81O63bwIs3oMkpsr6J0oUGdHb5DPv6XLcu%2BM%2B9Wun3IOHe75WVPBMKVkInFMGm5gpaH%2BLspvo6DkF1rDDx7ArUtnQ2z1anUXUv8VYF%2FWb2w%2Fsb4%2F3VgXApZ2c76nqslSvnQqzduqGTTQ6KxG7N8N%2B6pF1LbHZYH58JGTKIfOrmFaWgvVbac31N2oX7asv1gwpvw4S%2FKRRHS4gCDSPJ0U4ekrUofj0r1gQb1gnHdD35JaYmpwoc6NL8RWcr1oQmQ9EE0S3rmAIpTVPpzqLLCc6ZqpNQ8rMW1OcPva4VXIoIXytWE4eZE%2FmDjiCly%2BWAQhpN7H6DIRN%2BnK9G7TsZDC%2BVXlbaWUyF92Lj3wJIBdglbkOIxGjqSXbZ0ErJfSlUFY%2BxyQKPxpj0l9ywtIHBJ3%2BLLIz5zhw1rubpAL%2B9oYSxaDn2etCNAuphVqzsCliDCQ5ZiVTBO0TqfJxMmj8HrxRwogUVVZ%2B%2Bo9%2BK%2FPjrNQSothpYg5MActKwb5TqoVAkh6EzZ7%2FyLzz%2FXNEZJd902w2rTFG4olGpl5ktwGX6P0gWIsycJv3mq%2FvItkkhRC0dHXmhKrjuFG9SO%2BElKSswZN3xN9%2BFJ2u7JS6qe5dbhsVY5pLF%2BglpL5F%2B3qEECRN4%2F%2FT8xbHqkWsmzh%2FWeAkvc4mkwtNdtiSw6wjFOPK%2BnVHgYzqE3Y7JPR89hN8u7q2odByE264ofM6rtRbwiIQ0ekW61QnBjZNr5zhFRQKo2Fec3Td2NKUf%2B3DifGcyqYF3yY0yWVZF4QrXCzYAHqBBi%2BYuGO1XDynYJqGa6IB8VnF7mN%2B5IhhadJnYcZX9corhk0BARofKlUUSJttuNnsaQLzKLA0gd5wuTtnlMHk1v8qUYEuxxe56bPfLsmtrQ0PmatoCPQNRFpOeJMz5wLrOP2xKGlIat7I1TUEMdWz2JykAvfjZHKWLGqUukuYk5taE%2FTruMPehcoU2xOPBRs%2Fy1iN6F061FC7Q4UiPK9D8R1iBBoiaGZAE3ouIbF5AlHjaRGqUV3qPpPye8y8qU04bd0%2B8AcBwUn4F7RgySFonwrfOJvAK7%2F3Xr3BCDkp%2FSa87D%2BvCprxWOaW587HAn20OUa%2Bu0m2O%2BUB0TTAjhIUMwqcKiT65KjRqZC5KA%2B4KeHij%2Bbf%2FKSAV4CqJQDlb5oCNxMtWWdP13UnoJQptqJ9UIr4mI9SFMAViZV%2FM%2BT24D2Ap%2FSaF8831j1D%2Fe8gxIkv33xFtfEpp4L9I5eLR4dHvAPkgAWGmwlqR2QYT8ziWaRMPod7t0%2BDM00AY201tQI1mDmk%2F13%2FPsINa%2BMumHH9PNmMyjkRinmjkwO8w09Fs5JzU9%2BFtsSdTV0aBdILex8RBbUa1I0ZWxtrz0SBojGqsq0DZKoKDKg1PsFoko2VoAQlZLuluY4A%2FVHDP9WsWk2QWWKuivTzXhCSbZnYdr9dW09y3o8%2BwzEfLLi8TESSuhP49T4x4rd6ANSiUOkJ270LvRLZlNdRcNe3GpDQ2XwrvQ%2Fo6EiHu3jMcO8WXtVwrXIBGt0Zge%2BXiIF4rzSuOCjLVpRTwTKBJHjU182Cqh3gpL2eN7AhdlcaeLrkoSCuFqSBdUqI59ZbUnjZ8GwuDjSbbhajhRNRH1wyEZuXpEkRfcKdosAEiwyU03Pu421qgkCpmxPn4JwyMg57LbDQYb4bh8aCfaSo1%2B18QyJeWyc8TmmJoJHy4fXcS%2BB270paFYDKMHt10w4bEGib331%2F4wU6p7D9l290Q%2FvmLO9UQtRLBlfoZfmzB7mRhp38WeXIl5YI5V7yOCY5X3OId7DCXQnT9L3TjG%2FIex5Gi%2FM%2Fpra5sH2gsKO8FQjZUH0kDuDDGlTEpVUDeb8qml05kL%2B7K%2BMFcGfBx87YcEpkOeVeIqQX72FPx0%2FFVKdiuZR9GvseEsi7Toc22DROVLuIVwdK%2BKwFblc0cer1ym1YTNf8K1xmSV0iBRKZzYhgSyiCqJdftGC4Kso1Y58itdLRMWkWzi%2Bij3%2BPXJqkDQwChMkM3cF5ftFjTBAMv0sa2to5fXlvuT1iK6XEsq2C8E9%2FYluPQw%2FEEYDNwn2xKDSjBeD3w%2FYwAsC1XgFsCmb7d%2BdgMKRpp2Tk7FZtu6T44ecfYCUc9EBT1Sz%2Fu75dre5rLfs3CQ%2FuoPqSUwtxL6KeYEaiUBqzoihmR6hEeAsbDe6auiHREQlM%2Fg4AUZYNUKfjfvXQpIXecVC9HwKongnfjc56OBRuMtaLbn1WIwwlrHO3AVlNd%2FpTihVY8jl2RWEQ%2FA8lyk%2B%2BXK9syeH5v10E6a0nTwDtrKKx03pfpDDV5OYJXZbSD2IpS03zGF8VywZZXI8E1E8p%2FvpDr3roXaWrJjigulpIXHrgS%2BqD%2Fts9kvSHkbhKkIsaT9NZ4XdQv%2Bv8RRmR9BjtEePLKzG20Q6NPB%2FWn3YTnwjOpxU%2BrF968WPNyzozgeIfJO0w4M1L5U%2FGYrY7D1cas5ghzPFJ3ew0Gh7qsY7MCxFKFm5RTqWZWLapWtfS03bVneOn7keW%2BImZwlQ1i1rEtSnku0Drr2jCcG2Ruw9%2FmJqIpVqnI4zLmC4dBNvC%2Ffwb53Cz9za2h9qLe%2Bq%2FnVwats0TQQ7MhCam%2BFUIrxbUFwS3dKc29l3vQT%2B5i4kDlYk9buy5Oz18PN4ueZd4WA%2BwFQqXio3fMVLHQc7ClzEDYc811d%2B6Ul0S1pw7W1n0E%3D&__ASYNCPOST=true&";

    }

}