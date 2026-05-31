package patterns.iterator;

import models.City;
import models.WeatherState;
import java.util.List;

public class CloudyIterator implements CityIterator {
    private List<City> cities;
    private int position = 0;

    public CloudyIterator(List<City> cities) {
        this.cities = cities;
    }

    @Override
    public boolean hasNext() {
        while (position < cities.size()) {
            if (cities.get(position).getCurrentWeatherState() == WeatherState.CLOUDY) {
                return true;
            }
            position++;
        }
        return false;
    }

    @Override
    public City next() {
        if (this.hasNext()) {
            return cities.get(position++);
        }
        return null;
    }
}
