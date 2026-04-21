package com.example.weather;

import com.example.weather.http.OpenMeteoClient;
import com.example.weather.model.WeatherResponse;
import com.example.weather.service.WeatherService;
import org.junit.Test;

import static org.junit.Assert.*;

public class WeatherServiceTest {

    private static class StubOpenMeteoClient extends OpenMeteoClient {
        private String lastCity;
        private WeatherResponse nextResponse;
        private RuntimeException nextException;

        @Override
        public WeatherResponse getWeather(String city) {
            this.lastCity = city;
            if (nextException != null) {
                throw nextException;
            }
            return nextResponse;
        }
    }

    @Test
    public void getWeather_delegatesToClient() {
        StubOpenMeteoClient stubClient = new StubOpenMeteoClient();

        WeatherResponse.CurrentWeather cw = new WeatherResponse.CurrentWeather();
        cw.setTemperature(25.0);
        WeatherResponse response = new WeatherResponse();
        response.setCurrentWeather(cw);

        stubClient.nextResponse = response;

        WeatherService weatherService = new WeatherService(stubClient);
        WeatherResponse actual = weatherService.getWeather("Lisboa");

        assertEquals("Lisboa", stubClient.lastCity);
        assertNotNull(actual);
        assertNotNull(actual.getCurrentWeather());
        assertEquals(25.0, actual.getCurrentWeather().getTemperature(), 0.0001);
    }

    @Test
    public void getWeather_propagatesClientError() {
        StubOpenMeteoClient stubClient = new StubOpenMeteoClient();
        stubClient.nextException = new IllegalArgumentException("Cidade não encontrada");

        WeatherService weatherService = new WeatherService(stubClient);
        try {
            weatherService.getWeather("CidadeInvalida");
            fail("Expected exception");
        } catch (IllegalArgumentException e) {
            assertEquals("Cidade não encontrada", e.getMessage());
        }
    }
}