package com.app_meteo.model;

public class WheaterData {
    private double temperature;
    private double windSpeed;
    private double humidity;
    private double precipitation;
    private String description;

    public WheaterData() {
    }

    public WheaterData(double temperature, double windSpeed, String description) {
        this.temperature = temperature;
        this.windSpeed = windSpeed;
        this.description = description;
    }

    public WheaterData(double temperature, double windSpeed, double humidity, double precipitation, String description) {
        this.temperature = temperature;
        this.windSpeed = windSpeed;
        this.humidity = humidity;
        this.precipitation = precipitation;
        this.description = description;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(double precipitation) {
        this.precipitation = precipitation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
