package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class PikHolder implements Serializable {

    String img, pikName;
    int sno;

    public PikHolder(String img, String pikName, int sno) {
        this.img = img;
        this.pikName = pikName;
        this.sno = sno;
    }

    public PikHolder() {
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getPikName() {
        return pikName;
    }

    public void setPikName(String pikName) {
        this.pikName = pikName;
    }

    public int getSno() {
        return sno;
    }

    public void setSno(int sno) {
        this.sno = sno;
    }
}
