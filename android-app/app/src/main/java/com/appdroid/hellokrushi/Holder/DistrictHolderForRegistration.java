package com.appdroid.hellokrushi.Holder;

public class DistrictHolderForRegistration {
    String distname,distcode;

    public DistrictHolderForRegistration(String distname, String distcode) {
        this.distname = distname;
        this.distcode = distcode;
    }

    public DistrictHolderForRegistration() {
    }

    public String getDistname() {
        return distname;
    }

    public void setDistname(String distname) {
        this.distname = distname;
    }

    public String getDistcode() {
        return distcode;
    }

    public void setDistcode(String distcode) {
        this.distcode = distcode;
    }
}
