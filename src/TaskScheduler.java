import java.util.ArrayList;
import java.util.List;

public class TaskScheduler {

    private final List<Thread> threads = new ArrayList<>();
    private final List<TaskRunner> taskRunners = new ArrayList<>();
    private final TaskStore<ScheduledTask> taskStore;

    public TaskScheduler(ExecutorConfig executorConfig, TaskStore<ScheduledTask> taskStore) {
        this.taskStore = taskStore;
        for (int i = 0; i < executorConfig.getNumThreads(); i++) {
            TaskRunner runner = new TaskRunner(taskStore);
            Thread thread = new Thread(runner);
            thread.start();
            threads.add(thread);
            taskRunners.add(runner);
        }
    }

    public void stop() {
        taskRunners.forEach(TaskRunner::stop);
        threads.forEach(t -> {
            t.interrupt();
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
