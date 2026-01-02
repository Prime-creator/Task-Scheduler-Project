import java.util.Optional;

public class OneTimeTask extends ScheduledTask {
    private final long executionTime;

    public OneTimeTask(ExecutionContext context, long executionTime) {
        super(context);
        this.executionTime = executionTime;
    }

    @Override
    boolean isRecurring() {
        return false;
    }

    @Override
    Optional<ScheduledTask> nextScheduledTask() {
        return Optional.empty();
    }

    @Override
    long getNextExecutionTime() {
        return executionTime;
    }
}
