package patterns.composite;

/**
 * The Component interface for the Composite Pattern.
 * It also serves as the Component interface for the Decorator Pattern.
 */
public interface Activity {
    double getCost();
    double getHours(); // Time in hours
    String getDescription();
}
