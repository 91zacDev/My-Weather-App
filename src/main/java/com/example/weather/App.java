package com.example.weather;

import com.example.weather.cli.ConsoleUI;
import com.example.weather.web.WeatherHttpServer;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;

public class App {
    public static void main(String[] args) {
        if (args != null && args.length > 0 && "--server".equalsIgnoreCase(args[0])) {
            int port = 8080;
            if (args.length > 1) {
                try {
                    port = Integer.parseInt(args[1]);
                } catch (NumberFormatException ignored) {
                    // keep default
                }
            }

            try {
                WeatherHttpServer server = new WeatherHttpServer(port);
                server.start();
                System.out.println("Weather server running on http://localhost:" + server.getPort());
                System.out.println("Open http://localhost:" + server.getPort() + "/ in your browser");

                Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));

                CountDownLatch latch = new CountDownLatch(1);
                try {
                    latch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to start server", e);
            }
            return;
        }

        ConsoleUI consoleUI = new ConsoleUI();
        consoleUI.start(args);
    }
}