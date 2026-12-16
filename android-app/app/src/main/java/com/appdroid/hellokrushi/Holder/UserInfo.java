package com.appdroid.hellokrushi.Holder;

import com.google.firebase.firestore.GeoPoint;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class UserInfo implements Serializable {

    String userName, userContact, userTaluka, userCity, userProfilePic,
            userID, docID, farmArea, crop, cropDate,district,
            tahsil,village,userGender,age,address,isPaidUserForSatToFarm;

    String userType,signInMethod;
    GeoPoint geoPoint;
    byte[] bytes;
    List<String> keywords;

    int shetiCount;

    String state;

    private String isPaidUser; // Changed from boolean to String
    private Date subscriptionStartDate;
    private Date subscriptionEndDate;
    private String subscriptionPackage;

    String newAppVersionUser;



    public String getIsPaidUserForSatToFarm() {
        return isPaidUserForSatToFarm;
    }

    public void setIsPaidUserForSatToFarm(String isPaidUserForSatToFarm) {
        this.isPaidUserForSatToFarm = isPaidUserForSatToFarm;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getSignInMethod() {
        return signInMethod;
    }

    public void setSignInMethod(String signInMethod) {
        this.signInMethod = signInMethod;
    }

    public int getShetiCount() {
        return shetiCount;
    }

    public void setShetiCount(int shetiCount) {
        this.shetiCount = shetiCount;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getUserGender() {
        return userGender;
    }

    public void setUserGender(String userGender) {
        this.userGender = userGender;
    }


    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public UserInfo() {
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserContact() {
        return userContact;
    }

    public void setUserContact(String userContact) {
        this.userContact = userContact;
    }

    public String getUserTaluka() {
        return userTaluka;
    }

    public void setUserTaluka(String userTaluka) {
        this.userTaluka = userTaluka;
    }

    public String getUserCity() {
        return userCity;
    }

    public void setUserCity(String userCity) {
        this.userCity = userCity;
    }

    public String getUserProfilePic() {
        return userProfilePic;
    }

    public void setUserProfilePic(String userProfilePic) {
        this.userProfilePic = userProfilePic;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }



    public String getFarmArea() {
        return farmArea;
    }

    public void setFarmArea(String farmArea) {
        this.farmArea = farmArea;
    }

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public String getCropDate() {
        return cropDate;
    }

    public void setCropDate(String cropDate) {
        this.cropDate = cropDate;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getTahsil() {
        return tahsil;
    }

    public void setTahsil(String tahsil) {
        this.tahsil = tahsil;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public GeoPoint getGeoPoint() {
        return geoPoint;
    }

    public void setGeoPoint(GeoPoint geoPoint) {
        this.geoPoint = geoPoint;
    }

    public byte[] getBytes() {
        return bytes;
    }

    public void setBytes(byte[] bytes) {
        this.bytes = bytes;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public String getIsPaidUser() {
        return isPaidUser;
    }

    public void setIsPaidUser(String isPaidUser) {
        this.isPaidUser = isPaidUser;
    }

    public Date getSubscriptionStartDate() {
        return subscriptionStartDate;
    }

    public void setSubscriptionStartDate(Date subscriptionStartDate) {
        this.subscriptionStartDate = subscriptionStartDate;
    }

    public Date getSubscriptionEndDate() {
        return subscriptionEndDate;
    }

    public void setSubscriptionEndDate(Date subscriptionEndDate) {
        this.subscriptionEndDate = subscriptionEndDate;
    }

    public String getSubscriptionPackage() {
        return subscriptionPackage;
    }

    public void setSubscriptionPackage(String subscriptionPackage) {
        this.subscriptionPackage = subscriptionPackage;
    }

    public String getNewAppVersionUser() {
        return newAppVersionUser;
    }

    public void setNewAppVersionUser(String newAppVersionUser) {
        this.newAppVersionUser = newAppVersionUser;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}