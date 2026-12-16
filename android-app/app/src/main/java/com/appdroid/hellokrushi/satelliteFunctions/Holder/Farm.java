package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.GeoPoint;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.firebase.firestore.GeoPoint;

import java.util.ArrayList;
import java.util.List;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.firebase.firestore.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class Farm implements Parcelable {
    private String name,farmID,user_id,state,crop_type,docID,status,firebaseUserId,cropImage;
    private String district;
    private double area;
    private List<GeoPoint> coordinates;
    private GeoPoint center;

    String demo;

    public String getDemo() {
        return demo;
    }

    public void setDemo(String demo) {
        this.demo = demo;
    }

    public Farm() {}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDocID() {
        return docID;
    }

    public void setDocID(String docID) {
        this.docID = docID;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCrop_type() {
        return crop_type;
    }

    public void setCrop_type(String crop_type) {
        this.crop_type = crop_type;
    }

    public String getFarmID() {
        return farmID;
    }

    public void setFarmID(String farmID) {
        this.farmID = farmID;
    }

    public String getFirebaseUserId() {
        return firebaseUserId;
    }

    public void setFirebaseUserId(String firebaseUserId) {
        this.firebaseUserId = firebaseUserId;
    }

    public Farm(String name, String farmID, String user_id, String state, String crop_type, String docID,
                String status, String district, double area, List<GeoPoint> coordinates,
                GeoPoint center,String firebaseUserId,String cropImage) {
        this.name = name;
        this.farmID = farmID;
        this.user_id = user_id;
        this.state = state;
        this.crop_type = crop_type;
        this.docID = docID;
        this.status = status;
        this.district = district;
        this.area = area;
        this.coordinates = coordinates;
        this.center = center;
        this.firebaseUserId = firebaseUserId;
        this.cropImage = cropImage;
    }

    protected Farm(Parcel in) {
        name = in.readString();
        status = in.readString();
        docID = in.readString();
        district = in.readString();
        area = in.readDouble();
        center = new GeoPoint(in.readDouble(), in.readDouble()); // Reading the center

        farmID = in.readString();
        user_id = in.readString();
        state = in.readString();
        firebaseUserId = in.readString();
        cropImage = in.readString();

        // Read the coordinates list
        int size = in.readInt();
        coordinates = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            double latitude = in.readDouble();
            double longitude = in.readDouble();
            coordinates.add(new GeoPoint(latitude, longitude));
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(status);
        dest.writeString(docID);
        dest.writeString(district);
        dest.writeDouble(area);
        dest.writeDouble(center.getLatitude()); // Writing the latitude of the center
        dest.writeDouble(center.getLongitude()); // Writing the longitude of the center

        dest.writeString(farmID);
        dest.writeString(user_id);
        dest.writeString(state);
        dest.writeString(firebaseUserId);
        dest.writeString(cropImage);

        // Write coordinates
        if (coordinates != null) {
            dest.writeInt(coordinates.size());
            for (GeoPoint point : coordinates) {
                dest.writeDouble(point.getLatitude());
                dest.writeDouble(point.getLongitude());
            }
        } else {
            dest.writeInt(0); // No coordinates
        }
    }

    public static final Creator<Farm> CREATOR = new Creator<Farm>() {
        @Override
        public Farm createFromParcel(Parcel in) {
            return new Farm(in);
        }

        @Override
        public Farm[] newArray(int size) {
            return new Farm[size];
        }
    };

    // Getters and Setters...


    public String getCropImage() {
        return cropImage;
    }

    public void setCropImage(String cropImage) {
        this.cropImage = cropImage;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public List<GeoPoint> getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(List<GeoPoint> coordinates) {
        this.coordinates = coordinates;
    }

    public GeoPoint getCenter() {
        return center;
    }

    public void setCenter(GeoPoint center) {
        this.center = center;
    }



}

