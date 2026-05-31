package patterns.command;

import patterns.composite.Activity;
import patterns.composite.ActivityPlan;
import java.util.Collections;
import java.util.List;

public class MoveActivityDownCommand implements Command {
    private ActivityPlan plan;
    private Activity activity;

    public MoveActivityDownCommand(ActivityPlan plan, Activity activity) {
        this.plan = plan;
        this.activity = activity;
    }

    @Override
    public void execute() {
        List<Activity> activities = plan.getActivities();
        int index = activities.indexOf(activity);
        if (index >= 0 && index < activities.size() - 1) {
            Collections.swap(activities, index, index + 1);
        }
    }

    @Override
    public void undo() {
        List<Activity> activities = plan.getActivities();
        int index = activities.indexOf(activity);
        if (index > 0) {
            Collections.swap(activities, index, index - 1);
        }
    }
}
