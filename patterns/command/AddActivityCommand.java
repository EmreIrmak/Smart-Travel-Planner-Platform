package patterns.command;

import patterns.composite.Activity;
import patterns.composite.ActivityPlan;

public class AddActivityCommand implements Command {
    private ActivityPlan plan;
    private Activity activity;

    public AddActivityCommand(ActivityPlan plan, Activity activity) {
        this.plan = plan;
        this.activity = activity;
    }

    @Override
    public void execute() {
        plan.addActivity(activity);
    }

    @Override
    public void undo() {
        plan.removeActivity(activity);
    }
}
