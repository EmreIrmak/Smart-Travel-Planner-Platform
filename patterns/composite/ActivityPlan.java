package patterns.composite;

import java.util.ArrayList;
import java.util.List;

/**
 * The Composite node in the Composite Pattern.
 * Can contain both individual Activities (Leafs) or other ActivityPlans (Composites).
 */
public class ActivityPlan implements Activity {
    private String planName;
    private List<Activity> activities;

    public ActivityPlan(String planName) {
        this.planName = planName;
        this.activities = new ArrayList<>();
    }

    public void addActivity(Activity activity) {
        activities.add(activity);
    }

    public void removeActivity(Activity activity) {
        activities.remove(activity);
    }
    
    public void insertActivity(int index, Activity activity) {
        activities.add(index, activity);
    }

    public List<Activity> getActivities() {
        return activities;
    }
    
    public String getPlanName() {
        return planName;
    }

    @Override
    public double getCost() {
        double totalCost = 0;
        for (Activity activity : activities) {
            totalCost += activity.getCost();
        }
        return totalCost;
    }

    @Override
    public double getHours() {
        double totalHours = 0;
        for (Activity activity : activities) {
            totalHours += activity.getHours();
        }
        return totalHours;
    }

    @Override
    public String getDescription() {
        return planName; // Return just the plan name for tree display
    }
    
    @Override
    public String toString() {
        return planName + " [" + getHours() + " h, $" + getCost() + "]";
    }
}
