package com.appdroid.hellokrushi.DroneBooking.Holders;


import com.google.firebase.Timestamp;
import java.io.Serializable;

public class DroneOrder implements Serializable {
    private String userId, userName, area, crop, name, pricing;
    private double perAcerPrice;
    private Timestamp date;

    // Empty constructor required for Firestore
    public DroneOrder() {}

    // Getters and setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }





    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPerAcerPrice() {
        return perAcerPrice;
    }

    public void setPerAcerPrice(double perAcerPrice) {
        this.perAcerPrice = perAcerPrice;
    }

    public Timestamp getDate() {
        return date;
    }

    public void setDate(Timestamp date) {
        this.date = date;
    }

    public String getPricing() {
        return pricing;
    }

    public void setPricing(String pricing) {
        this.pricing = pricing;
    }
}
