package com.appdroid.hellokrushi.satelliteFunctions.Holder;

public class CropHolder {
    int sr;
    String english,marathi,docId;

    public CropHolder() {
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public CropHolder(int sr, String english, String marathi) {
        this.sr = sr;
        this.english = english;
        this.marathi = marathi;
    }

    public String getMarathi() {
        return marathi;
    }

    public void setMarathi(String marathi) {
        this.marathi = marathi;
    }

    public int getSr() {
        return sr;
    }

    public void setSr(int sr) {
        this.sr = sr;
    }

    public String getEnglish() {
        return english;
    }

    public void setEnglish(String english) {
        this.english = english;
    }
}
