package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.List;

public class FarmDetails implements Parcelable {
    private String farmId;
    private String name;
    private String cropType;
    private String variety;
    private double area;
    private int cropAge;
    private String sowingDate;
    private String location;
    private List<LatLng> boundaryPoints;
    private LatLng center;
    String firebaseDocID;

    public String getFirebaseDocID() {
        return firebaseDocID;
    }

    public void setFirebaseDocID(String firebaseDocID) {
        this.firebaseDocID = firebaseDocID;
    }

    public FarmDetails(String farmId, String name, String cropType, String variety, double area,
                       int cropAge, String sowingDate, String location, List<LatLng> boundaryPoints, LatLng center) {
        this.farmId = farmId;
        this.name = name;
        this.cropType = cropType;
        this.variety = variety;
        this.area = area;
        this.cropAge = cropAge;
        this.sowingDate = sowingDate;
        this.location = location;
        this.boundaryPoints = new ArrayList<>(boundaryPoints);
        this.center = center;
    }

    protected FarmDetails(Parcel in) {
        farmId = in.readString();
        name = in.readString();
        cropType = in.readString();
        variety = in.readString();
        area = in.readDouble();
        cropAge = in.readInt();
        sowingDate = in.readString();
        location = in.readString();
        boundaryPoints = in.createTypedArrayList(LatLng.CREATOR);
        center = in.readParcelable(LatLng.class.getClassLoader());
    }

    public static final Creator<FarmDetails> CREATOR = new Creator<FarmDetails>() {
        @Override
        public FarmDetails createFromParcel(Parcel in) {
            return new FarmDetails(in);
        }

        @Override
        public FarmDetails[] newArray(int size) {
            return new FarmDetails[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(farmId);
        dest.writeString(name);
        dest.writeString(cropType);
        dest.writeString(variety);
        dest.writeDouble(area);
        dest.writeInt(cropAge);
        dest.writeString(sowingDate);
        dest.writeString(location);
        dest.writeTypedList(boundaryPoints);
        dest.writeParcelable(center, flags);
    }

    public String getFarmId() {
        return farmId;
    }

    public void setFarmId(String farmId) {
        this.farmId = farmId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCropType() {
        return cropType;
    }

    public void setCropType(String cropType) {
        this.cropType = cropType;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public int getCropAge() {
        return cropAge;
    }

    public void setCropAge(int cropAge) {
        this.cropAge = cropAge;
    }

    public String getSowingDate() {
        return sowingDate;
    }

    public void setSowingDate(String sowingDate) {
        this.sowingDate = sowingDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<LatLng> getBoundaryPoints() {
        return boundaryPoints;
    }

    public void setBoundaryPoints(List<LatLng> boundaryPoints) {
        this.boundaryPoints = boundaryPoints;
    }

    public LatLng getCenter() {
        return center;
    }

    public void setCenter(LatLng center) {
        this.center = center;
    }
// Getters here...

}
