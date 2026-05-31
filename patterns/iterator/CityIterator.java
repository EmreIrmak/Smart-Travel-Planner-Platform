package patterns.iterator;

import models.City;

public interface CityIterator {
    boolean hasNext();
    City next();
}
