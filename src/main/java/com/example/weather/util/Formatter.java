package com.example.weather.util;

import com.example.weather.model.WeatherResponse;

public class Formatter {
    
    public static String formatWeatherData(String cityName, String temperature, String description) {
        return String.format("Weather in %s:\nTemperature: %s°C\nDescription: %s", cityName, temperature, description);
    }

    public static String formatWeatherResponse(WeatherResponse response) {
        if (response == null || response.getCurrentWeather() == null) {
            return "Dados do clima indisponíveis";
        }

        WeatherResponse.CurrentWeather cw = response.getCurrentWeather();
        return String.format(
                "Temperatura: %.1f°C\nVento: %.1f km/h",
                cw.getTemperature(),
                cw.getWindSpeed()
        );
    }

    public static String formatError(String message) {
        return String.format("Error: %s", message);
    }
}