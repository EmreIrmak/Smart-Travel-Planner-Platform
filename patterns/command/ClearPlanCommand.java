package patterns.command;

import patterns.composite.Activity;
import patterns.composite.ActivityPlan;
import java.util.ArrayList;
import java.util.List;

public class ClearPlanCommand implements Command {
    private ActivityPlan plan;
    private List<Activity> backup;

    public ClearPlanCommand(ActivityPlan plan) {
        this.plan = plan;
    }

    @Override
    public void execute() {
        backup = new ArrayList<>(plan.getActivities());
        plan.getActivities().clear();
    }

    @Override
    public void undo() {
        plan.getActivities().addAll(backup);
    }
}
