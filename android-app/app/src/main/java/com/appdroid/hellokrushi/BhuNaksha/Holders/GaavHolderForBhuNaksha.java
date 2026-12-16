package com.appdroid.hellokrushi.BhuNaksha.Holders;

import java.io.Serializable;

public class GaavHolderForBhuNaksha implements Serializable{
    String value,code;

    public GaavHolderForBhuNaksha() {
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
