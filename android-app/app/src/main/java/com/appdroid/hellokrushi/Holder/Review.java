package com.appdroid.hellokrushi.Holder;

import java.util.Date;

public class Review {
    private Date date;
    private String farmerName;
    private String ima;
    private String location;
    private String rating;
    private String review;
    private String type;
    private  String shopLink;
    String docId;

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public Review() {}

    // Getters and Setters


    public String getShopLink() {
        return shopLink;
    }

    public void setShopLink(String shopLink) {
        this.shopLink = shopLink;
    }

    public Review(Date date, String farmerName, String ima, String location, String rating, String review, String type, String shopLink, String docId) {
        this.date = date;
        this.farmerName = farmerName;
        this.ima = ima;
        this.location = location;
        this.rating = rating;
        this.review = review;
        this.type = type;
        this.shopLink = shopLink;
        this.docId = docId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getFarmerName() { return farmerName; }
    public void setFarmerName(String farmerName) { this.farmerName = farmerName; }

    public String getIma() { return ima; }
    public void setIma(String ima) { this.ima = ima; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getReview() { return review; }
    public void setReview(String review) { this.review = review; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
