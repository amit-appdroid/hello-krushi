package com.appdroid.hellokrushi.Holder;

import java.util.List;

public class PlansHolder {
    private String planName;
    private List<String> bulletPoints; // Use a List<String> for multiple bullet points
    private String  price;
    private String discountedPrice,validTill;

    public PlansHolder() {
        // Default constructor required for calls to DataSnapshot.getValue(PlansHolder.class)
    }



    public String getPlanName() {
        return planName;
    }

    public String getValidTill() {
        return validTill;
    }

    public void setValidTill(String validTill) {
        this.validTill = validTill;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public List<String> getBulletPoints() {
        return bulletPoints;
    }

    public void setBulletPoints(List<String> bulletPoints) {
        this.bulletPoints = bulletPoints;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getDiscountedPrice() {
        return discountedPrice;
    }

    public void setDiscountedPrice(String discountedPrice) {
        this.discountedPrice = discountedPrice;
    }
}
