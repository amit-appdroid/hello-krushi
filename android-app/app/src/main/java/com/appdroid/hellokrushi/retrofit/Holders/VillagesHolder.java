package com.appdroid.hellokrushi.retrofit.Holders;

public class VillagesHolder {
    String Villagename,Villagecode;

    public VillagesHolder(String villagename, String villagecode) {
        Villagename = villagename;
        Villagecode = villagecode;
    }

    public VillagesHolder() {
    }

    public String getVillagename() {
        return Villagename;
    }

    public void setVillagename(String villagename) {
        Villagename = villagename;
    }

    public String getVillagecode() {
        return Villagecode;
    }

    public void setVillagecode(String villagecode) {
        Villagecode = villagecode;
    }
}
