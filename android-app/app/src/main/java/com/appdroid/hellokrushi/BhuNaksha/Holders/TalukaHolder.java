package com.appdroid.hellokrushi.BhuNaksha.Holders;

import java.io.Serializable;

public class TalukaHolder implements Serializable {
    String code,value;

    public TalukaHolder() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
