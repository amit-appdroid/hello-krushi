package com.appdroid.hellokrushi.Holder;

public class LocationHolder {
    String originalName,id,state,country;

    public LocationHolder(String originalName, String id, String state, String country) {
        this.originalName = originalName;
        this.id = id;
        this.state = state;
        this.country = country;
    }

    public LocationHolder() {
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
