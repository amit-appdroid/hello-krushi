package com.appdroid.hellokrushi.satelliteFunctions.Holder;


import java.io.Serializable;

public class CropHolderSat implements Serializable {
    private String english;
    private String image;
    private String marathi;
    private int sr;

    public CropHolderSat() {
    }

    public CropHolderSat(String english, String image, String marathi, int sr) {
        this.english = english;
        this.image = image;
        this.marathi = marathi;
        this.sr = sr;
    }

    public String getEnglish() {
        return english;
    }

    public void setEnglish(String english) {
        this.english = english;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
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
}
