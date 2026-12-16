package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;
import java.util.Date;

public class PackageHolder implements Serializable {

    String packageName, packagePrice, discountPrice, packageFeatures, packageDescription, validity;
    Date date;
    int srno;

    int validityInDays;
    public PackageHolder() {
    }

    public PackageHolder(String packageName, String packagePrice, String discountPrice, String packageFeatures, String packageDescription,
                         String validity, Date date, int srno) {
        this.packageName = packageName;
        this.packagePrice = packagePrice;
        this.discountPrice = discountPrice;
        this.packageFeatures = packageFeatures;
        this.packageDescription = packageDescription;
        this.validity = validity;
        this.date = date;
        this.srno = srno;
    }

    public int getValidityInDays() {
        return validityInDays;
    }

    public void setValidityInDays(int validityInDays) {
        this.validityInDays = validityInDays;
    }

    public String getValidity() {
        return validity;
    }

    public void setValidity(String validity) {
        this.validity = validity;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getPackagePrice() {
        return packagePrice;
    }

    public void setPackagePrice(String packagePrice) {
        this.packagePrice = packagePrice;
    }

    public String getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(String discountPrice) {
        this.discountPrice = discountPrice;
    }

    public String getPackageFeatures() {
        return packageFeatures;
    }

    public void setPackageFeatures(String packageFeatures) {
        this.packageFeatures = packageFeatures;
    }

    public String getPackageDescription() {
        return packageDescription;
    }

    public void setPackageDescription(String packageDescription) {
        this.packageDescription = packageDescription;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public int getSrno() {
        return srno;
    }

    public void setSrno(int srno) {
        this.srno = srno;
    }
}
