package com.appdroid.hellokrushi.satelliteFunctions.Holder;

import java.util.List;

public class WeatherModel {
    private String windSpeed;
    private String cloudCover;
    private String narrative;
    private String precipChance;
    private String precipType;
    private String qpf;
    private String relativeHumidity;
    private String sunriseTimeLocal;
    private List<Double> temperature;
    private String thunderCategory;
    private String validTimeUtc;
    private String windDirection;

    // Constructor
    public WeatherModel(String windSpeed, String cloudCover, String narrative, String precipChance,
                        String precipType, String qpf, String relativeHumidity, String sunriseTimeLocal,
                        List<Double> temperature, String thunderCategory, String validTimeUtc, String windDirection) {
        this.windSpeed = windSpeed;
        this.cloudCover = cloudCover;
        this.narrative = narrative;
        this.precipChance = precipChance;
        this.precipType = precipType;
        this.qpf = qpf;
        this.relativeHumidity = relativeHumidity;
        this.sunriseTimeLocal = sunriseTimeLocal;
        this.temperature = temperature;
        this.thunderCategory = thunderCategory;
        this.validTimeUtc = validTimeUtc;
        this.windDirection = windDirection;
    }

    // Getters and Setters
    public String getWindSpeed() { return windSpeed; }
    public String getCloudCover() { return cloudCover; }
    public String getNarrative() { return narrative; }
    public String getPrecipChance() { return precipChance; }
    public String getPrecipType() { return precipType; }
    public String getQpf() { return qpf; }
    public String getRelativeHumidity() { return relativeHumidity; }
    public String getSunriseTimeLocal() { return sunriseTimeLocal; }
    public List<Double> getTemperature() { return temperature; }
    public String getThunderCategory() { return thunderCategory; }
    public String getValidTimeUtc() { return validTimeUtc; }
    public String getWindDirection() { return windDirection; }
}
