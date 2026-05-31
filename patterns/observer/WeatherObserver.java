package patterns.observer;

public interface WeatherObserver {
    /**
     * Called when the weather data has been updated.
     */
    void onWeatherUpdated();
}
