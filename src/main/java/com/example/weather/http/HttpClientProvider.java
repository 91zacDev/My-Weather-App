package com.example.weather.http;

import java.net.http.HttpClient;
import java.time.Duration;

public class HttpClientProvider {

    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static HttpClient getHttpClient() {
        return httpClient;
    }

    public static HttpClient createHttpClient() {
        return httpClient;
    }
}