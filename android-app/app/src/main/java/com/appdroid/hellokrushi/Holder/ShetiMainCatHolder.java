package com.appdroid.hellokrushi.Holder;

public class ShetiMainCatHolder {
    int catSno;
    String mainCatName;

    public ShetiMainCatHolder() {
    }

    public ShetiMainCatHolder(int catSno, String mainCatName) {
        this.catSno = catSno;
        this.mainCatName = mainCatName;
    }

    public int getCatSno() {
        return catSno;
    }

    public void setCatSno(int catSno) {
        this.catSno = catSno;
    }

    public String getMainCatName() {
        return mainCatName;
    }

    public void setMainCatName(String mainCatName) {
        this.mainCatName = mainCatName;
    }
}
