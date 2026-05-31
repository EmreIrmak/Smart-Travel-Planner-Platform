package patterns.strategy;

import models.City;
import java.util.Comparator;
import java.util.List;

public class PopulationSortStrategy implements SortStrategy {
    @Override
    public void sort(List<City> cities) {
        // Sorting in descending order, as highest population is usually desired first
        cities.sort(Comparator.comparingLong(City::getPopulation).reversed());
    }
}
