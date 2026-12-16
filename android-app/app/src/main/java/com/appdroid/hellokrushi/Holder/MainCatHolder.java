package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class MainCatHolder implements Serializable {

    String catImg, mainCatName;
    int catSno;

    public MainCatHolder() {
    }

    public MainCatHolder(String catImg, String mainCatName, int catSno) {
        this.catImg = catImg;
        this.mainCatName = mainCatName;
        this.catSno = catSno;
    }

    public String getCatImg() {
        return catImg;
    }

    public void setCatImg(String catImg) {
        this.catImg = catImg;
    }

    public String getMainCatName() {
        return mainCatName;
    }

    public void setMainCatName(String mainCatName) {
        this.mainCatName = mainCatName;
    }

    public int getCatSno() {
        return catSno;
    }

    public void setCatSno(int catSno) {
        this.catSno = catSno;
    }
}
