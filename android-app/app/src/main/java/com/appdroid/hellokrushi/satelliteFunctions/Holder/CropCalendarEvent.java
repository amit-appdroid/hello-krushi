package com.appdroid.hellokrushi.satelliteFunctions.Holder;


public class CropCalendarEvent {
    private String range;
    private String recommended;
    private String status;

    public CropCalendarEvent() {
    }

    // Constructor
    public CropCalendarEvent(String range, String recommended, String status) {
        this.range = range;
        this.recommended = recommended;
        this.status = status;
    }

    // Getters
    public String getRange() {
        return range;
    }

    public String getRecommended() {
        return recommended;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setRange(String range) {
        this.range = range;
    }

    public void setRecommended(String recommended) {
        this.recommended = recommended;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "CropCalendarEvent{" +
                "range='" + range + '\'' +
                ", recommended='" + recommended + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
