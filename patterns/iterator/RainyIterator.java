package patterns.iterator;

import models.City;
import models.WeatherState;
import java.util.List;

public class RainyIterator implements CityIterator {
    private List<City> cities;
    private int position = 0;

    public RainyIterator(List<City> cities) {
        this.cities = cities;
    }

    @Override
    public boolean hasNext() {
        while (position < cities.size()) {
            if (cities.get(position).getCurrentWeatherState() == WeatherState.RAINY) {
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
