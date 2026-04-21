package com.example.weather.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApiConfig {

    private static final String DEFAULT_FORECAST_BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String DEFAULT_GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/v1/search";

    private static final Properties PROPERTIES = loadProperties();

    private ApiConfig() {
    }

    public static String getBaseUrl() {
        return getForecastBaseUrl();
    }

    public static String getForecastBaseUrl() {
        return PROPERTIES.getProperty("api.base.url", DEFAULT_FORECAST_BASE_URL);
    }

    public static String getGeocodingBaseUrl() {
        return PROPERTIES.getProperty("api.geocoding.base.url", DEFAULT_GEOCODING_BASE_URL);
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream in = ApiConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException ignored) {
            // Defaults will be used.
        }
        return properties;
    }
}