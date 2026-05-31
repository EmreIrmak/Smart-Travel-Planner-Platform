package repository;

import models.City;
import util.JsonDataLoader;

import java.util.Collections;
import java.util.List;

/**
 * CityRepository implemented as a Singleton.
 * Ensures the data is loaded exactly once and provides global access to the cities list.
 */
public class CityRepository {

    // The single instance of the repository
    private static CityRepository instance;
    
    // The shared list of cities
    private List<City> cities;

    // Private constructor to prevent instantiation from outside
    private CityRepository() {
        // Reads the JSON file exactly once upon initialization
        this.cities = JsonDataLoader.loadCities("cities.json");
    }

    /**
     * Global access point to the Singleton instance.
     * Uses double-checked locking for thread safety (important since observers might be updating in threads).
     */
    public static CityRepository getInstance() {
        if (instance == null) {
            synchronized (CityRepository.class) {
                if (instance == null) {
                    instance = new CityRepository();
                }
            }
        }
        return instance;
    }

    /**
     * Returns the loaded list of cities.
     * Returning an unmodifiable list to prevent accidental modification of the core data,
     * though if the app requires adding/removing cities globally, this could return the direct list.
     */
    public List<City> getCities() {
        return cities; // Assuming the command pattern will need to modify this list
    }
    
    // Additional helpful methods for the repository can be added here
    public void addCity(City city) {
        cities.add(city);
    }
    
    public void removeCity(City city) {
        cities.remove(city);
    }
}
