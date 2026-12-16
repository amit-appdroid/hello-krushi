package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class KidHolder implements Serializable {
    String pestImage, pestName, pesticides, prevention;

    public KidHolder() {
    }

    public KidHolder(String pestImage, String pestName, String pesticides, String prevention) {
        this.pestImage = pestImage;
        this.pestName = pestName;
        this.pesticides = pesticides;
        this.prevention = prevention;
    }

    public String getPestImage() {
        return pestImage;
    }

    public void setPestImage(String pestImage) {
        this.pestImage = pestImage;
    }

    public String getPestName() {
        return pestName;
    }

    public void setPestName(String pestName) {
        this.pestName = pestName;
    }

    public String getPesticides() {
        return pesticides;
    }

    public void setPesticides(String pesticides) {
        this.pesticides = pesticides;
    }

    public String getPrevention() {
        return prevention;
    }

    public void setPrevention(String prevention) {
        this.prevention = prevention;
    }
}
