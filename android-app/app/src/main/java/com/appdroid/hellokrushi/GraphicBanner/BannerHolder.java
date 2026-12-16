package com.appdroid.hellokrushi.GraphicBanner;

import java.io.Serializable;
import java.util.Date;

public class BannerHolder implements Serializable {
    String bannerCategory, categoryId, image, imageDesc, imageName;
    Date date;

    public BannerHolder() {
    }

    public BannerHolder(String bannerCategory, String categoryId, String image, String imageDesc, String imageName, Date date) {
        this.bannerCategory = bannerCategory;
        this.categoryId = categoryId;
        this.image = image;
        this.imageDesc = imageDesc;
        this.imageName = imageName;
        this.date = date;
    }

    public String getBannerCategory() {
        return bannerCategory;
    }

    public void setBannerCategory(String bannerCategory) {
        this.bannerCategory = bannerCategory;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImageDesc() {
        return imageDesc;
    }

    public void setImageDesc(String imageDesc) {
        this.imageDesc = imageDesc;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
