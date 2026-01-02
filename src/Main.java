import java.util.Comparator;

import java.util.Comparator;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        // 1️⃣ Comparator: tasks with earlier execution time run first
        Comparator<ScheduledTask> comparator =
                Comparator.comparingLong(ScheduledTask::getNextExecutionTime);

        // 2️⃣ Create the task store (priority queue)
        TaskStore<ScheduledTask> store = new PriorityBlockingQueueTaskStore(comparator, 100);

        // 3️⃣ Configure scheduler with 2 threads
        ExecutorConfig config = new ExecutorConfig(2);
        TaskScheduler scheduler = new TaskScheduler(config, store);

        // 4️⃣ Create tasks
        // Option A: using a named class
        class MyOneTimeTask implements ExecutionContext {
            @Override
            public void execute() {
                System.out.println("One-time task!");
            }
        }

        ExecutionContext oneTimeCtx = new MyOneTimeTask();
        store.add(new OneTimeTask(oneTimeCtx, System.currentTimeMillis() + 2000));

        // Option B: using a lambda (shortcut for ExecutionContext)
        store.add(new RecurringTask(
                () -> System.out.println("Recurring task!"),
                System.currentTimeMillis() + 1000,
                3000
        ));

        // 5️⃣ Let the tasks run for 10 seconds
        Thread.sleep(10000);

        // 6️⃣ Stop the scheduler and threads cleanly
        scheduler.stop();
    }
}
