package com.example.weather.cli;

import com.example.weather.http.OpenMeteoClient;
import com.example.weather.model.WeatherResponse;
import com.example.weather.service.WeatherService;
import com.example.weather.util.Formatter;

import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void start(String[] args) {
        String city = (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty())
                ? String.join(" ", args).trim()
                : promptForCity();

        WeatherService weatherService = new WeatherService(new OpenMeteoClient());
        try {
            WeatherResponse response = weatherService.getWeather(city);
            String weatherInfo = Formatter.formatWeatherResponse(response);
            displayWeatherInfo(city, weatherInfo);
        } catch (RuntimeException e) {
            displayWeatherInfo(city, Formatter.formatError(e.getMessage()));
        } finally {
            close();
        }
    }

    public String promptForCity() {
        System.out.print("Digite o nome da cidade: ");
        return scanner.nextLine();
    }

    public void displayWeatherInfo(String city, String weatherInfo) {
        System.out.println("Informações do clima para " + city + ":");
        System.out.println(weatherInfo);
    }

    public void close() {
        scanner.close();
    }
}