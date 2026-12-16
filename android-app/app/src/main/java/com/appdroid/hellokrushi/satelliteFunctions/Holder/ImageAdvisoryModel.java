package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import java.util.List;

public class ImageAdvisoryModel {
    private String cropName;
    private String description;
    private String diseaseName;
    private String diseaseSolution;
    private String imgName;
    private String nutrientDeficiency;
    private String nutrientManagement;
    private String pestName;
    private String pestSolution;
    private String farmId;
    private String imgId;
    private String SKU;
    private String status;
    private String imageURL;  // New field for image URL
    public ImageAdvisoryModel(String SKU, String cropName, String description, String diseaseName, String diseaseSolution,
                              String farmId, String imgId, String imgName, String nutrientDeficiency, String nutrientManagement,
                              String pestName, String pestSolution, String status) {
        this.SKU = SKU;
        this.cropName = cropName;
        this.description = description;
        this.diseaseName = diseaseName;
        this.diseaseSolution = diseaseSolution;
        this.farmId = farmId;
        this.imgId = imgId;
        this.imgName = imgName;
        this.nutrientDeficiency = nutrientDeficiency;
        this.nutrientManagement = nutrientManagement;
        this.pestName = pestName;
        this.pestSolution = pestSolution;
        this.status = status;
    }

    public ImageAdvisoryModel() {
    }


    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDiseaseName() {
        return diseaseName;
    }

    public void setDiseaseName(String diseaseName) {
        this.diseaseName = diseaseName;
    }

    public String getDiseaseSolution() {
        return diseaseSolution;
    }

    public void setDiseaseSolution(String diseaseSolution) {
        this.diseaseSolution = diseaseSolution;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public String getNutrientDeficiency() {
        return nutrientDeficiency;
    }

    public void setNutrientDeficiency(String nutrientDeficiency) {
        this.nutrientDeficiency = nutrientDeficiency;
    }

    public String getNutrientManagement() {
        return nutrientManagement;
    }

    public void setNutrientManagement(String nutrientManagement) {
        this.nutrientManagement = nutrientManagement;
    }

    public String getPestName() {
        return pestName;
    }

    public void setPestName(String pestName) {
        this.pestName = pestName;
    }

    public String getPestSolution() {
        return pestSolution;
    }

    public void setPestSolution(String pestSolution) {
        this.pestSolution = pestSolution;
    }

    public String getFarmId() {
        return farmId;
    }

    public void setFarmId(String farmId) {
        this.farmId = farmId;
    }

    public String getImgId() {
        return imgId;
    }

    public void setImgId(String imgId) {
        this.imgId = imgId;
    }

    public String getSKU() {
        return SKU;
    }

    public void setSKU(String SKU) {
        this.SKU = SKU;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Getters and setters for each field
}
