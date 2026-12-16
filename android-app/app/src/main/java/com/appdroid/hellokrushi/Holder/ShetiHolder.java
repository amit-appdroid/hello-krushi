package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;
import java.util.Date;

public class ShetiHolder implements Serializable {
    String crop,district,landType,selectedFarmAreaUnit,tahsil,userId,village,pikImage,cropMainCat,docID,cropDateString;
    Date cropDate;
    int farmArea;
    Date date;

    public ShetiHolder() {
    }

    public String getCropDateString() {
        return cropDateString;
    }

    public void setCropDateString(String cropDateString) {
        this.cropDateString = cropDateString;
    }

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public Date getCropDate() {
        return cropDate;
    }

    public void setCropDate(Date cropDate) {
        this.cropDate = cropDate;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getLandType() {
        return landType;
    }

    public void setLandType(String landType) {
        this.landType = landType;
    }

    public String getSelectedFarmAreaUnit() {
        return selectedFarmAreaUnit;
    }

    public void setSelectedFarmAreaUnit(String selectedFarmAreaUnit) {
        this.selectedFarmAreaUnit = selectedFarmAreaUnit;
    }

    public String getTahsil() {
        return tahsil;
    }

    public void setTahsil(String tahsil) {
        this.tahsil = tahsil;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public String getPikImage() {
        return pikImage;
    }

    public void setPikImage(String pikImage) {
        this.pikImage = pikImage;
    }

    public String getCropMainCat() {
        return cropMainCat;
    }

    public void setCropMainCat(String cropMainCat) {
        this.cropMainCat = cropMainCat;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public int getFarmArea() {
        return farmArea;
    }

    public void setFarmArea(int farmArea) {
        this.farmArea = farmArea;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }


}
