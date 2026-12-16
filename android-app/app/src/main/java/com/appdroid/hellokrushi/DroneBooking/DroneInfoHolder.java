package com.appdroid.hellokrushi.DroneBooking;

import java.io.Serializable;
import java.util.Date;

public class DroneInfoHolder implements Serializable {
    String title,img,description,docID,droneTitleMarathi,descriptionMarathi;
    int sellingPrice,price;
    Date date;

    public DroneInfoHolder() {
    }

    public DroneInfoHolder(String title, String img, String description, String droneTitleMarathi, String descriptionMarathi, int sellingPrice, int price, Date date) {
        this.title = title;
        this.img = img;
        this.description = description;
        this.droneTitleMarathi = droneTitleMarathi;
        this.descriptionMarathi = descriptionMarathi;
        this.sellingPrice = sellingPrice;
        this.price = price;
        this.date = date;
    }

    public String getDroneTitleMarathi() {
        return droneTitleMarathi;
    }

    public void setDroneTitleMarathi(String droneTitleMarathi) {
        this.droneTitleMarathi = droneTitleMarathi;
    }

    public String getDescriptionMarathi() {
        return descriptionMarathi;
    }

    public void setDescriptionMarathi(String descriptionMarathi) {
        this.descriptionMarathi = descriptionMarathi;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(int sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
