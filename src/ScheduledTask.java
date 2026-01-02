import java.util.Optional;

public abstract class ScheduledTask {
    public final ExecutionContext context;

    public ScheduledTask(ExecutionContext context) {
        this.context = context;
    }

    abstract boolean isRecurring();

    void execute() {
        context.execute();
    }

    abstract Optional<ScheduledTask> nextScheduledTask();

    abstract long getNextExecutionTime();
}
