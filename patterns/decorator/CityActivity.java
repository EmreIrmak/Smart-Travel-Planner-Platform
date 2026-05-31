package patterns.decorator;

import models.City;
import patterns.composite.Activity;

public class CityActivity implements Activity {
    protected City city;

    public CityActivity(City city) {
        this.city = city;
    }

    public City getCity() {
        return city;
    }

    @Override
    public double getCost() {
        return 0.0;
    }

    @Override
    public double getHours() {
        return 0.0;
    }

    @Override
    public String getDescription() {
        return "Base plan for visiting " + city.getName();
    }
    
    @Override
    public String toString() {
        return getDescription() + " [" + getHours() + " h, $" + getCost() + "]";
    }
}
