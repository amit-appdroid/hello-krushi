package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import java.util.List;

public class PestDisease {
    private String affectedPart;
    private String cropName;
    private String date;
    private String diseaseOrPestName;
    private List<String> imageUrls;
    private String modeOfSpread;
    private String pathogen;
    private String solution;
    private String stageOfInfection;
    private String symptoms;

    // Constructor
    public PestDisease(String affectedPart, String cropName, String date, String diseaseOrPestName,
                       List<String> imageUrls, String modeOfSpread, String pathogen,
                       String solution, String stageOfInfection, String symptoms) {
        this.affectedPart = affectedPart;
        this.cropName = cropName;
        this.date = date;
        this.diseaseOrPestName = diseaseOrPestName;
        this.imageUrls = imageUrls;
        this.modeOfSpread = modeOfSpread;
        this.pathogen = pathogen;
        this.solution = solution;
        this.stageOfInfection = stageOfInfection;
        this.symptoms = symptoms;
    }

    public PestDisease() {
    }

    // Getters
    public String getAffectedPart() {
        return affectedPart;
    }

    public String getCropName() {
        return cropName;
    }

    public String getDate() {
        return date;
    }

    public String getDiseaseOrPestName() {
        return diseaseOrPestName;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public String getModeOfSpread() {
        return modeOfSpread;
    }

    public String getPathogen() {
        return pathogen;
    }

    public String getSolution() {
        return solution;
    }

    public String getStageOfInfection() {
        return stageOfInfection;
    }

    public String getSymptoms() {
        return symptoms;
    }

    // Setters if necessary
    // ...
}
