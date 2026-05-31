package models;

public class City {
    private String name;
    private long population;
    private double area;
    private double currentTemperature;
    private WeatherState currentWeatherState;

    public City(String name, long population, double area, double currentTemperature, WeatherState currentWeatherState) {
        this.name = name;
        this.population = population;
        this.area = area;
        this.currentTemperature = currentTemperature;
        this.currentWeatherState = currentWeatherState;
    }

    // Getters
    public String getName() {
        return name;
    }

    public long getPopulation() {
        return population;
    }

    public double getArea() {
        return area;
    }

    public double getCurrentTemperature() {
        return currentTemperature;
    }

    public WeatherState getCurrentWeatherState() {
        return currentWeatherState;
    }

    // Setters
    public void setCurrentTemperature(double currentTemperature) {
        this.currentTemperature = currentTemperature;
    }

    public void setCurrentWeatherState(WeatherState currentWeatherState) {
        this.currentWeatherState = currentWeatherState;
    }

    @Override
    public String toString() {
        return String.format("%s (Pop: %d, Area: %.2f km2, Temp: %.1f°C, Weather: %s)", 
                name, population, area, currentTemperature, currentWeatherState);
    }
}
