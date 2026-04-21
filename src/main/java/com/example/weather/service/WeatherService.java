package com.example.weather.service;

import com.example.weather.http.OpenMeteoClient;
import com.example.weather.model.WeatherResponse;

public class WeatherService {

    private final OpenMeteoClient openMeteoClient;

    public WeatherService(OpenMeteoClient openMeteoClient) {
        this.openMeteoClient = openMeteoClient;
    }

    public WeatherResponse getWeather(String city) {
        return openMeteoClient.getWeather(city);
    }
}