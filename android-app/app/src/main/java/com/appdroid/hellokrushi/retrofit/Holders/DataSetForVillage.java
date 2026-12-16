package com.appdroid.hellokrushi.retrofit.Holders;

public class DataSetForVillage {
    String Tahsilcode,distcode;

    public DataSetForVillage(String tahsilcode, String distcode) {
        Tahsilcode = tahsilcode;
        this.distcode = distcode;
    }

    public DataSetForVillage() {
    }

    public String getTahsilcode() {
        return Tahsilcode;
    }

    public void setTahsilcode(String tahsilcode) {
        Tahsilcode = tahsilcode;
    }

    public String getDistcode() {
        return distcode;
    }

    public void setDistcode(String distcode) {
        this.distcode = distcode;
    }
}
