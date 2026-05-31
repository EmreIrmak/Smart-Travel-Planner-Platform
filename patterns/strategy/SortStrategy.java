package patterns.strategy;

import models.City;
import java.util.List;

public interface SortStrategy {
    void sort(List<City> cities);
}
