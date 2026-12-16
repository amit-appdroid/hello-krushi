package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import java.util.List;

public class PestModel {
    private String affectedPart;
    private String cropName;
    private String date;
    private String pestName;
    private List<String> pestImgUrl;
    private String modeOfSpread;
    private String pathogen;
    private String solution;
    private String stageOfInfection;
    private String symptoms;

    // Constructor, getters, and setters
    public PestModel(String affectedPart, String cropName, String date, String pestName, List<String> pestImgUrl,
                     String modeOfSpread, String pathogen, String solution, String stageOfInfection, String symptoms) {
        this.affectedPart = affectedPart;
        this.cropName = cropName;
        this.date = date;
        this.pestName = pestName;
        this.pestImgUrl = pestImgUrl;
        this.modeOfSpread = modeOfSpread;
        this.pathogen = pathogen;
        this.solution = solution;
        this.stageOfInfection = stageOfInfection;
        this.symptoms = symptoms;
    }

    public PestModel() {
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

    public String getPestName() {
        return pestName;
    }

    public void setPestName(String pestName) {
        this.pestName = pestName;
    }

    public List<String> getPestImgUrl() {
        return pestImgUrl;
    }

    public void setPestImgUrl(List<String> pestImgUrl) {
        this.pestImgUrl = pestImgUrl;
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
