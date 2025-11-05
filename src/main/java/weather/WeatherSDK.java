package weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WeatherSDK {
    private final String API_KEY;
    private final Mode MODE;
    private final WeatherCache CACHE;
    private final HttpClient HTTP_CLIENT;
    private final ObjectMapper OBJECT_MAPPER;
    private ScheduledExecutorService scheduler;

    public WeatherSDK(String apiKey, Mode mode) {
        this.API_KEY = apiKey;
        this.MODE = mode;
        this.CACHE = new WeatherCache();
        this.HTTP_CLIENT = HttpClient.newHttpClient();
        this.OBJECT_MAPPER = new ObjectMapper();

        if (MODE == Mode.POLLING) {
            startPolling();
        }
    }

    public WeatherData getWeather(String city) throws Exception {
        WeatherData data = CACHE.get(city);
        if (data != null) {
            return data;
        }

        String url = String.format("https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric",
                city, API_KEY);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET().build();

        HttpResponse<String> response;
        try {
            response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException exception) {
            throw new Exception("Error accessing API: " + exception.getMessage());
        }

        if (response.statusCode() != 200) {
            throw new Exception("API Error: " + response.body());
        }

        WeatherData weatherData = parseJson(response.body());
        CACHE.put(city, weatherData);
        return weatherData;
    }

    private WeatherData parseJson(String json) throws Exception {
        try {
            JsonNode root = OBJECT_MAPPER.readTree(json);
            WeatherData data = new WeatherData();

            data.setCity(root.path("name").asText());
            data.setTemp(root.path("main").path("temp").asDouble());
            data.setFeelsLike(root.path("main").path("feels_like").asDouble());
            data.setVisibility(root.path("visibility").asInt());
            data.setMain(root.path("weather").get(0).path("main").asText());
            data.setDescription(root.path("weather").get(0).path("description").asText());
            data.setWindSpeed(root.path("wind").path("speed").asDouble());
            data.setDatetime(root.path("dt").asLong());
            data.setSunrise(root.path("sys").path("sunrise").asLong());
            data.setSunset(root.path("sys").path("sunset").asLong());
            data.setTimezone(root.path("timezone").asInt());
            data.setLastUpdated(java.time.Instant.now());
            return data;
        } catch (Exception exception) {
            throw new Exception("JSON parsing error: " + exception.getMessage());
        }
    }

    private void startPolling() {
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
            for (String city : CACHE.getCities()) {
                try {
                    getWeather(city);
                } catch (Exception exception) {
                    System.out.println("City update error: " + city + ": " + exception.getMessage());
                }
            }
        }, 0, 10, TimeUnit.MINUTES);
    }

    public void stopPolling() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}
