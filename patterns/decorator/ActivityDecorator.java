package patterns.decorator;

import patterns.composite.Activity;

public abstract class ActivityDecorator implements Activity {
    protected Activity wrappedActivity;

    public ActivityDecorator(Activity activity) {
        this.wrappedActivity = activity;
    }

    @Override
    public double getCost() {
        return wrappedActivity.getCost();
    }

    @Override
    public double getHours() {
        return wrappedActivity.getHours();
    }

    @Override
    public String getDescription() {
        return wrappedActivity.getDescription();
    }
}
