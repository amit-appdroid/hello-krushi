package com.appdroid.hellokrushi.BhuNaksha.Holders;

import java.io.Serializable;

public class DistrictHolder implements Serializable {

    String value,districtName;

    public DistrictHolder() {
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDistrictName() {
        return districtName;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }
}
