# Task Scheduler Project

## Overview

This project implements a **simple Java task scheduler** that can run:

- **One-time tasks** — executed only once at a scheduled time.
- **Recurring tasks** — executed repeatedly at fixed intervals.

It uses **multithreading** and a **thread-safe task store** to ensure tasks are executed correctly and efficiently.

---


- `src/main/java` → contains all Java source files.
- `README.md` → this documentation.
- `pom.xml` → Maven build configuration (if using Maven).

---

## Key Components

### 1. ScheduledTask

Abstract base class for all tasks.

```java
abstract class ScheduledTask {
    ExecutionContext context;
    abstract boolean isRecurring();
    abstract long getNextExecutionTime();
    void execute() { context.execute(); }
    abstract Optional<ScheduledTask> nextScheduledTask();
} 
```
OneTimeTask: executes once.
RecurringTask: executes repeatedly, creating a new instance for the next execution.

2. ExecutionContext

Functional interface representing what a task should do.

``` java
public interface ExecutionContext {
void execute();
}
```

Usage examples:

Anonymous class

``` java
ExecutionContext ctx = new ExecutionContext() {
    @Override
    public void execute() {
    System.out.println("One-time task!");
  }
};
```

3. TaskStore

Thread-safe store for tasks.

``` java
public interface TaskStore<T extends ScheduledTask> {
    T peek();
    T poll();
    void add(T task);
    boolean remove(T task);
    boolean isEmpty();
    T take() throws InterruptedException; // blocking
    void put(T task) throws InterruptedException; // blocking
}

```

Implemented using PriorityBlockingQueue for ordering tasks by execution time.

Guarantees thread safety: only one thread can take a task at a time.

4. TaskRunner

Runnable that executes tasks from the store.

``` java
while (running && !Thread.currentThread().isInterrupted()) {
    ScheduledTask task = taskStore.take(); // blocks if empty
    long delay = task.getNextExecutionTime() - now;

    if (delay > 0) {
        taskStore.put(task);
        Thread.sleep(delay);
    } else {
        task.execute();
        if (task.isRecurring()) taskStore.put(task.nextScheduledTask().get());
    }
}
```
volatile boolean running → ensures visibility across threads.

take() → thread-safe blocking call.

Recurring tasks are re-added to the queue for future execution.

5. TaskScheduler

Manages multiple threads to run tasks concurrently.

``` java
for (int i = 0; i < config.getNumThreads(); i++) {
    TaskRunner runner = new TaskRunner(taskStore);
    Thread thread = new Thread(runner);
    thread.start();
}
```

Threads share the same task store → whichever thread takes a task first executes it.

stop() method:

``` java
taskRunners.forEach(TaskRunner::stop);
threads.forEach(t -> {
    t.interrupt(); // wake threads if sleeping
    t.join();      // wait for threads to finish
});
```
take() ensures no two threads execute the same task.

6. Thread Safety Concepts

Thread-safe DS: PriorityBlockingQueue ensures:

Only one thread can take a task at a time.

Multiple threads can safely add and remove tasks concurrently.

Volatile:

Ensures running flag is visible to all threads immediately.

Does not make compound operations atomic.

Interrupt + Join:

interrupt() → wakes threads blocked on sleep or wait.

join() → main thread waits until worker threads finish.


7. Example Usage

``` java
Comparator<ScheduledTask> comparator =
    Comparator.comparingLong(ScheduledTask::getNextExecutionTime);

TaskStore<ScheduledTask> store = new PriorityBlockingQueueTaskStore(comparator, 100);
ExecutorConfig config = new ExecutorConfig(2);
TaskScheduler scheduler = new TaskScheduler(config, store);

store.add(new OneTimeTask(() -> System.out.println("One-time task!"), System.currentTimeMillis() + 2000));
store.add(new RecurringTask(() -> System.out.println("Recurring task!"), System.currentTimeMillis() + 1000, 3000));

// Let tasks run for 10 seconds
Thread.sleep(10000);
scheduler.stop();
```

Output (approximate):

``` java
Recurring task!  (after 1s)
One-time task!   (after 2s)
Recurring task!  (after 4s)
Recurring task!  (after 7s)
```

8. Summary

TaskScheduler = Thread pool + shared thread-safe task queue.

TaskRunner = Worker thread that pulls tasks, executes, reschedules recurring tasks.

Thread safety ensures:

No task is executed twice.

Multiple threads can run tasks concurrently without conflicts.

Volatile + interrupt + join = safe shutdown of threads.

9. Key Takeaways

Use thread-safe queues for shared data between threads.

Volatile for visibility of simple flags.

Atomic operations (like take() / put()) prevent race conditions.

Runnable + threads + shared queue = simple, efficient task scheduler.