import java.time.Instant;

public class TaskRunner implements Runnable {

    private final TaskStore<ScheduledTask> taskStore;
    private volatile boolean running = true;

    public TaskRunner(TaskStore<ScheduledTask> taskStore) {
        this.taskStore = taskStore;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                ScheduledTask task = taskStore.take(); // block until task available
                long delay = task.getNextExecutionTime() - Instant.now().toEpochMilli();

                if (delay > 0) {
                    // Not ready yet, put it back and sleep
                    taskStore.put(task);
                    Thread.sleep(delay);
                } else {
                    // Execute
                    task.execute();
                    // If recurring, schedule next
                    if (task.isRecurring()) {
                        taskStore.put(task.nextScheduledTask().get());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void stop() {
        running = false;
    }
}
