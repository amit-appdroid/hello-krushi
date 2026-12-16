package com.appdroid.hellokrushi.DownloadSaatBaaraUtara.Utility;

import android.os.AsyncTask;
import android.util.Log;

import com.appdroid.hellokrushi.mahabhumi.HtmlResponseListener;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.Map;

public class ViewStateFetcher {

    public void fetchViewState() {
        new FetchTask().execute("https://bhulekh.mahabhumi.gov.in/");
    }

    public static  HtmlResponseListener listener;

    public ViewStateFetcher(HtmlResponseListener listener) {
        this.listener = listener;
    }
    public static class FetchTask extends AsyncTask<String, Void, Void> {
        @Override
        protected Void doInBackground(String... urls) {
            try {
                Connection.Response response = Jsoup.connect(urls[0]).method(Connection.Method.GET).execute();
                Map<String, String> cookies = response.cookies();
                Document doc = response.parse();

                String viewState = getElementValue(doc, "__VIEWSTATE");
                String viewStateGen = getElementValue(doc, "__VIEWSTATEGENERATOR");
                String eventValidation = getElementValue(doc, "__EVENTVALIDATION");

                Log.d("ViewStateFetcherTAG", "Cookies: " + cookies.toString());
                Log.d("ViewStateFetcherTAG", "__VIEWSTATE: " + viewState);
                Log.d("ViewStateFetcherTAG", "__VIEWSTATEGENERATOR: " + viewStateGen);
                Log.d("ViewStateFetcherTAG", "__EVENTVALIDATION: " + eventValidation);

                MahabhumiApiCaller apiCaller = new MahabhumiApiCaller(listener);
                apiCaller.makeCall(viewState, viewStateGen, eventValidation, cookies);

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
}
