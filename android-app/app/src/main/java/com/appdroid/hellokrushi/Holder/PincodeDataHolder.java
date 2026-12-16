package com.appdroid.hellokrushi.Holder;

public class PincodeDataHolder {
    String village,taluk,district, state;

    public PincodeDataHolder(String village, String taluk, String district, String state) {
        this.village = village;
        this.taluk = taluk;
        this.district = district;
        this.state = state;
    }

    public PincodeDataHolder() {
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public String getTaluk() {
        return taluk;
    }

    public void setTaluk(String taluk) {
        this.taluk = taluk;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
