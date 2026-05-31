package patterns.decorator;

import patterns.composite.Activity;

public class ShoppingMallVisit extends ActivityDecorator {
    public ShoppingMallVisit(Activity activity) {
        super(activity);
    }

    @Override
    public double getCost() {
        return super.getCost() + 25.0; 
    }

    @Override
    public double getHours() {
        return super.getHours() + 2.0; 
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Visit Shopping Mall";
    }
}
