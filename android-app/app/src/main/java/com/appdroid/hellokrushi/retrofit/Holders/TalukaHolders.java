package com.appdroid.hellokrushi.retrofit.Holders;

public class TalukaHolders {
    String Tahsilcode,Tahsilname,Villagecode,Villagename,distcode,distname;

    public TalukaHolders(String tahsilcode, String tahsilname, String villagecode, String villagename, String distcode, String distname) {
        this.Tahsilcode = tahsilcode;
        this.Tahsilname = tahsilname;
        this.Villagecode = villagecode;
        this.Villagename = villagename;
        this.distcode = distcode;
        this.distname = distname;
    }

    public TalukaHolders() {
    }

    public String getTahsilcode() {
        return Tahsilcode;
    }

    public void setTahsilcode(String tahsilcode) {
        Tahsilcode = tahsilcode;
    }

    public String getTahsilname() {
        return Tahsilname;
    }

    public void setTahsilname(String tahsilname) {
        Tahsilname = tahsilname;
    }

    public String getVillagecode() {
        return Villagecode;
    }

    public void setVillagecode(String villagecode) {
        Villagecode = villagecode;
    }

    public String getVillagename() {
        return Villagename;
    }

    public void setVillagename(String villagename) {
        Villagename = villagename;
    }

    public String getDistcode() {
        return distcode;
    }

    public void setDistcode(String distcode) {
        this.distcode = distcode;
    }

    public String getDistname() {
        return distname;
    }

    public void setDistname(String distname) {
        this.distname = distname;
    }
}
