package patterns.composite;

/**
 * A leaf node representing a user-defined custom activity.
 */
public class CustomActivity implements Activity {
    private String name;
    private double cost;
    private double hours;

    public CustomActivity(String name, double cost, double hours) {
        this.name = name;
        this.cost = cost;
        this.hours = hours;
    }

    @Override
    public double getCost() {
        return cost;
    }

    @Override
    public double getHours() {
        return hours;
    }

    @Override
    public String getDescription() {
        return name;
    }
    
    @Override
    public String toString() {
        return name + " [" + hours + " h, $" + cost + "]";
    }
}
