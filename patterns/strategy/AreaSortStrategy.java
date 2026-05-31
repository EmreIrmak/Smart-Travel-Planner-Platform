package patterns.strategy;

import models.City;
import java.util.Comparator;
import java.util.List;

public class AreaSortStrategy implements SortStrategy {
    @Override
    public void sort(List<City> cities) {
        // Sorting in descending order for area
        cities.sort(Comparator.comparingDouble(City::getArea).reversed());
    }
}
