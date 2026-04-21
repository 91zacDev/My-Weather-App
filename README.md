# My Weather App

## Description
My Weather App is a simple Java application that allows users to retrieve weather information for a specified city. The application interacts with the Open-Meteo API to fetch real-time weather data and presents it in a user-friendly format.

## Features
- Command-line interface for user interaction
- Fetches weather data from the Open-Meteo API
- Displays weather information in a clear and organized manner

## Project Structure
```
my-weather-app
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── weather
│   │   │               ├── App.java
│   │   │               ├── cli
│   │   │               │   └── ConsoleUI.java
│   │   │               ├── config
│   │   │               │   └── ApiConfig.java
│   │   │               ├── http
│   │   │               │   ├── HttpClientProvider.java
│   │   │               │   └── OpenMeteoClient.java
│   │   │               ├── model
│   │   │               │   ├── WeatherRequest.java
│   │   │               │   └── WeatherResponse.java
│   │   │               ├── service
│   │   │               │   └── WeatherService.java
│   │   │               └── util
│   │   │                   └── Formatter.java
│   │   └── resources
│   │       └── application.properties
│   └── test
│       └── java
│           └── com
│               └── example
│                   └── weather
│                       └── WeatherServiceTest.java
├── pom.xml
└── README.md
```

## Setup
1. Clone the repository:
   ```
   git clone <repository-url>
   ```
2. Navigate to the project directory:
   ```
   cd my-weather-app
   ```
3. Build the project using Maven:
   ```
   mvn clean install
   ```

## Usage
### CLI mode
Run in the terminal:
```
mvn -q exec:java
```
Or pass the city as an argument (avoids interactive prompt):
```
mvn -q exec:java "-Dexec.args=Lisboa"
mvn -q exec:java "-Dexec.args=São Paulo"
```

### Web mode (frontend + backend)
Start the HTTP server:
```
mvn -q exec:java "-Dexec.args=--server 8081"
```
Then open:
- http://localhost:8081/

Backend endpoint used by the page:
- http://localhost:8081/api/temperature?city=Lisboa

### Windows terminal encoding (optional)
If accented characters appear garbled, run this before executing the app:
```powershell
chcp 65001
```

### Validate
- Unit tests:
   ```
   mvn test
   ```
- End-to-end run (calls Open-Meteo):
   ```
   mvn -q exec:java "-Dexec.args=Itaquaquecetuba"
   ```

## Cache
The client caches:
- Geocoding (city -> latitude/longitude) for 12 hours
- Forecast (current weather for a lat/lon) for 10 minutes

Implementation: `TimedCache` in `src/main/java/com/example/weather/util/TimedCache.java`.

## Dependencies
- Java 11 or higher
- Maven

## License
This project is licensed under the MIT License. See the LICENSE file for more details.