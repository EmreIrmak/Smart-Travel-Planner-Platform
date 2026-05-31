package patterns.strategy;

import models.City;
import java.util.Comparator;
import java.util.List;

public class NameSortStrategy implements SortStrategy {
    @Override
    public void sort(List<City> cities) {
        cities.sort(Comparator.comparing(City::getName));
    }
}
