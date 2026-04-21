package com.example.weather.http;

import com.example.weather.config.ApiConfig;
import com.example.weather.model.WeatherResponse;
import com.example.weather.model.GeocodingResponse;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.http.HttpClient;

import com.example.weather.util.TimedCache;

public class OpenMeteoClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String forecastBaseUrl;
    private final String geocodingBaseUrl;

    private final TimedCache<String, GeocodingResponse.Result> geocodeCache;
    private final TimedCache<String, WeatherResponse> weatherCache;

    public OpenMeteoClient() {
        this.httpClient = HttpClientProvider.getHttpClient();
        this.objectMapper = new ObjectMapper();
        this.forecastBaseUrl = ApiConfig.getForecastBaseUrl();
        this.geocodingBaseUrl = ApiConfig.getGeocodingBaseUrl();

        this.geocodeCache = new TimedCache<>(Duration.ofHours(12));
        this.weatherCache = new TimedCache<>(Duration.ofMinutes(10));
    }

    public WeatherResponse getWeather(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("Cidade não pode ser vazia");
        }

        String normalizedCity = city.trim();
        String cityKey = normalizedCity.toLowerCase();

        GeocodingResponse.Result location = geocodeCache.getOrCompute(cityKey, () -> geocode(normalizedCity));
        String weatherKey = location.getLatitude() + "," + location.getLongitude();

        return weatherCache.getOrCompute(weatherKey, () -> fetchForecast(location));
    }

    private WeatherResponse fetchForecast(GeocodingResponse.Result location) {
        String uri = String.format("%s?latitude=%s&longitude=%s&current_weather=true&timezone=auto",
                forecastBaseUrl, location.getLatitude(), location.getLongitude());

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Requisição interrompida ao buscar dados do clima", e);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao buscar dados do clima", e);
        }

        if (response.statusCode() == 200) {
            return parseWeatherResponse(response.body());
        }

        throw new RuntimeException("Falha ao buscar dados do clima: HTTP " + response.statusCode());
    }

    private WeatherResponse parseWeatherResponse(String responseBody) {
        try {
            return objectMapper.readValue(responseBody, WeatherResponse.class);
        } catch (IOException e) {
            throw new RuntimeException("Resposta inválida da API de clima", e);
        }
    }

    private GeocodingResponse.Result geocode(String city) {
        String uri = geocodingBaseUrl
                + "?name=" + URLEncoder.encode(city, StandardCharsets.UTF_8)
                + "&count=1&language=pt&format=json";

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Requisição interrompida ao buscar localização da cidade", e);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao buscar localização da cidade", e);
        }

        if (response.statusCode() != 200) {
            throw new RuntimeException("Falha ao buscar localização: HTTP " + response.statusCode());
        }

        GeocodingResponse geo;
        try {
            geo = objectMapper.readValue(response.body(), GeocodingResponse.class);
        } catch (IOException e) {
            throw new RuntimeException("Resposta inválida da API de geocoding", e);
        }

        if (geo.getResults() == null || geo.getResults().isEmpty()) {
            throw new IllegalArgumentException("Cidade não encontrada: " + city);
        }

        return geo.getResults().get(0);
    }
}