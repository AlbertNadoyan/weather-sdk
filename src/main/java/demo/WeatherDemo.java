package demo;

import weather.Mode;
import weather.WeatherData;
import weather.WeatherSDK;

import java.time.Instant;

public class WeatherDemo {
    public static void main(String[] args) {
        String apiKey = "f1eaf8b8fae079becd3c05afd7c00acb";
        WeatherSDK weatherSDK = new WeatherSDK(apiKey, Mode.ON_DEMAND);

        try {
            WeatherData gyumri = weatherSDK.getWeather("Gyumri");
            System.out.println("Weather in Gyumri: ");
            System.out.println("Temperature: " + gyumri.getTemp() + "C");
            System.out.println("Feels like: " + gyumri.getFeelsLike() + "C");
            System.out.println("Description: " + gyumri.getDescription());
            System.out.println("Main: " + gyumri.getMain());
            System.out.println("Visibility: " + gyumri.getVisibility() + " m");
            System.out.println("Wind: " + gyumri.getWindSpeed() + " m/s");
            System.out.println("Sunrise: " + Instant.ofEpochSecond(gyumri.getSunrise()));
            System.out.println("Sunset: " + Instant.ofEpochSecond(gyumri.getSunset()));
            System.out.println("Timezone offset: " + gyumri.getTimezone() + " sec");
            System.out.println("Datetime: " + Instant.ofEpochSecond(gyumri.getDatetime()));

        } catch (Exception e) {
            e.printStackTrace();
        }

        WeatherSDK sdkPolling = new WeatherSDK(apiKey, Mode.POLLING);
        try {
            WeatherData paris = sdkPolling.getWeather("Paris");
            System.out.println("Weather in Paris: " + paris.getTemp() + "C");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sdkPolling.stopPolling();
        }
    }
}
