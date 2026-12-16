package com.appdroid.hellokrushi.Holder;

import java.io.Serializable;

public class WeatherHolder implements Serializable {
    String city, country, date, time, description, maxTemp, minTemp, temp, wind, humidity;

    public WeatherHolder() {
    }

    public WeatherHolder(String city, String country, String date, String time, String description, String maxTemp, String minTemp, String temp, String wind, String humidity) {
        this.city = city;
        this.country = country;
        this.date = date;
        this.time = time;
        this.description = description;
        this.maxTemp = maxTemp;
        this.minTemp = minTemp;
        this.temp = temp;
        this.wind = wind;
        this.humidity = humidity;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMaxTemp() {
        return maxTemp;
    }

    public void setMaxTemp(String maxTemp) {
        this.maxTemp = maxTemp;
    }

    public String getMinTemp() {
        return minTemp;
    }

    public void setMinTemp(String minTemp) {
        this.minTemp = minTemp;
    }

    public String getTemp() {
        return temp;
    }

    public void setTemp(String temp) {
        this.temp = temp;
    }

    public String getWind() {
        return wind;
    }

    public void setWind(String wind) {
        this.wind = wind;
    }

    public String getHumidity() {
        return humidity;
    }

    public void setHumidity(String humidity) {
        this.humidity = humidity;
    }
}
