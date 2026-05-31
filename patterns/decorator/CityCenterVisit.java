package patterns.decorator;

import patterns.composite.Activity;

public class CityCenterVisit extends ActivityDecorator {
    public CityCenterVisit(Activity activity) {
        super(activity);
    }

    @Override
    public double getCost() {
        return super.getCost() + 0.0; 
    }

    @Override
    public double getHours() {
        return super.getHours() + 1.5; 
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Visit City Center";
    }
}
