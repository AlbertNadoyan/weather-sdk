package weather;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class WeatherCache {
    private final int MAX_CITIES = 10;
    private final Map<String, WeatherData> cache;

    public WeatherCache() {
        cache = new LinkedHashMap<String, WeatherData>(MAX_CITIES, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, WeatherData> eldest) {
                return size() > MAX_CITIES;
            }
        };
    }

    public WeatherData get(String city) {
        WeatherData weatherData = cache.get(city);
        if (weatherData != null) {
            if (Duration.between(weatherData.getLastUpdated(), Instant.now()).toMinutes() < 10) {
                return weatherData;
            } else {
                cache.remove(city);
            }
        }
        return null;
    }

    public void put(String city, WeatherData weatherData) {
        weatherData.setLastUpdated(Instant.now());
        cache.put(city, weatherData);
    }

    public Set<String> getCities() {
        return cache.keySet();
    }
}
