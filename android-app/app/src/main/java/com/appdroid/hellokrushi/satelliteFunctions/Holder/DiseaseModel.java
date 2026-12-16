package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import java.util.List;

public class DiseaseModel {
    private String affectedPart;
    private String cropName;
    private String date;
    private String diseaseName;
    private List<String> diseaseImgUrl;
    private String modeOfSpread;
    private String pathogen;
    private String solution;
    private String stageOfInfection;
    private String symptoms;

    // Constructor, getters, and setters
    public DiseaseModel(String affectedPart, String cropName, String date, String diseaseName, List<String> diseaseImgUrl,
                        String modeOfSpread, String pathogen, String solution, String stageOfInfection, String symptoms) {
        this.affectedPart = affectedPart;
        this.cropName = cropName;
        this.date = date;
        this.diseaseName = diseaseName;
        this.diseaseImgUrl = diseaseImgUrl;
        this.modeOfSpread = modeOfSpread;
        this.pathogen = pathogen;
        this.solution = solution;
        this.stageOfInfection = stageOfInfection;
        this.symptoms = symptoms;
    }

    public DiseaseModel() {
    }

    public String getAffectedPart() {
        return affectedPart;
    }

    public void setAffectedPart(String affectedPart) {
        this.affectedPart = affectedPart;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDiseaseName() {
        return diseaseName;
    }

    public void setDiseaseName(String diseaseName) {
        this.diseaseName = diseaseName;
    }

    public List<String> getDiseaseImgUrl() {
        return diseaseImgUrl;
    }

    public void setDiseaseImgUrl(List<String> diseaseImgUrl) {
        this.diseaseImgUrl = diseaseImgUrl;
    }

    public String getModeOfSpread() {
        return modeOfSpread;
    }

    public void setModeOfSpread(String modeOfSpread) {
        this.modeOfSpread = modeOfSpread;
    }

    public String getPathogen() {
        return pathogen;
    }

    public void setPathogen(String pathogen) {
        this.pathogen = pathogen;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getStageOfInfection() {
        return stageOfInfection;
    }

    public void setStageOfInfection(String stageOfInfection) {
        this.stageOfInfection = stageOfInfection;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    // Add getters and setters here
}
