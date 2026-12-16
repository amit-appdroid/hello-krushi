package com.appdroid.hellokrushi.satelliteFunctions.Holder;

public class DateUrlHolder {
    String  url,date;

    public DateUrlHolder(String url, String date) {
        this.url = url;
        this.date = date;
    }

    public DateUrlHolder() {
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
