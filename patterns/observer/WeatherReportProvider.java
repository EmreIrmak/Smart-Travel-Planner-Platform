package patterns.observer;

import models.City;
import models.WeatherState;
import repository.CityRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Subject/Publisher in the Observer Pattern.
 * Runs on a separate thread and randomly updates city weather and temperatures every 3 seconds.
 */
public class WeatherReportProvider implements Runnable {
    private List<WeatherObserver> observers;
    private boolean running;
    private Random random;

    public WeatherReportProvider() {
        observers = new ArrayList<>();
        running = true;
        random = new Random();
    }

    public void addObserver(WeatherObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(WeatherObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (WeatherObserver observer : observers) {
            observer.onWeatherUpdated();
        }
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                // Wait for 3 seconds as requested
                Thread.sleep(3000);

                List<City> cities = CityRepository.getInstance().getCities();
                if (cities != null && !cities.isEmpty()) {
                    WeatherState[] states = WeatherState.values();
                    
                    // Randomly update weather and temperature for each city
                    for (City city : cities) {
                        WeatherState randomState = states[random.nextInt(states.length)];
                        // Random temperature fluctuation between -2.0 and +2.0 degrees
                        double tempChange = -2.0 + (4.0 * random.nextDouble());
                        double newTemp = city.getCurrentTemperature() + tempChange;
                        
                        // Keeping reasonable bounds
                        if(newTemp > 50) newTemp = 50;
                        if(newTemp < -30) newTemp = -30;
                        
                        city.setCurrentWeatherState(randomState);
                        city.setCurrentTemperature(newTemp);
                    }
                    
                    // Notify observers (GUI charts) dynamically
                    notifyObservers();
                }

            } catch (InterruptedException e) {
                System.out.println("Weather report thread interrupted.");
                running = false;
            }
        }
    }
}
