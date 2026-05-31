package patterns.decorator;

import patterns.composite.Activity;

public class MuseumVisit extends ActivityDecorator {
    public MuseumVisit(Activity activity) {
        super(activity);
    }

    @Override
    public double getCost() {
        return super.getCost() + 18.0; 
    }

    @Override
    public double getHours() {
        return super.getHours() + 2.0; 
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Visit Museum";
    }
}
