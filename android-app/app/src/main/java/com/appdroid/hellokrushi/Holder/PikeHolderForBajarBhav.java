package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class PikeHolderForBajarBhav implements Serializable {

    String value,pikeName;

    public PikeHolderForBajarBhav(String value, String pikeName) {
        this.value = value;
        this.pikeName = pikeName;
    }

    public PikeHolderForBajarBhav() {
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getPikeName() {
        return pikeName;
    }

    public void setPikeName(String pikeName) {
        this.pikeName = pikeName;
    }
}
