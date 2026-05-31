package patterns.command;

import patterns.composite.Activity;
import patterns.composite.ActivityPlan;

public class RemoveActivityCommand implements Command {
    private ActivityPlan plan;
    private Activity activity;
    private int previousIndex;

    public RemoveActivityCommand(ActivityPlan plan, Activity activity) {
        this.plan = plan;
        this.activity = activity;
    }

    @Override
    public void execute() {
        previousIndex = plan.getActivities().indexOf(activity);
        plan.removeActivity(activity);
    }

    @Override
    public void undo() {
        if (previousIndex >= 0 && previousIndex <= plan.getActivities().size()) {
            plan.getActivities().add(previousIndex, activity);
        } else {
            plan.addActivity(activity); // fallback
        }
    }
}
