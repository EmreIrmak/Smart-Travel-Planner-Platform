package patterns.decorator;

import patterns.composite.Activity;

public class ParkVisit extends ActivityDecorator {
    public ParkVisit(Activity activity) {
        super(activity);
    }

    @Override
    public double getCost() {
        return super.getCost() + 7.0; 
    }

    @Override
    public double getHours() {
        return super.getHours() + 1.0; 
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Walk in the Park";
    }
}
