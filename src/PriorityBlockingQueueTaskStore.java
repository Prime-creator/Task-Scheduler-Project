import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;

public class PriorityBlockingQueueTaskStore implements TaskStore<ScheduledTask> {

    private final PriorityBlockingQueue<ScheduledTask> taskQueue;

    public PriorityBlockingQueueTaskStore(Comparator<ScheduledTask> comparator, int queueSize) {
        this.taskQueue = new PriorityBlockingQueue<>(queueSize, comparator);
    }

    @Override
    public void add(ScheduledTask task) {
        taskQueue.offer(task);
    }

    @Override
    public ScheduledTask poll() {
        return taskQueue.poll();
    }

    @Override
    public ScheduledTask peek() {
        return taskQueue.peek();
    }

    @Override
    public boolean remove(ScheduledTask task) {
        return taskQueue.remove(task);
    }

    @Override
    public boolean isEmpty() {
        return taskQueue.isEmpty();
    }

    @Override
    public ScheduledTask take() throws InterruptedException {
        return taskQueue.take();
    }

    @Override
    public void put(ScheduledTask task) throws InterruptedException {
        taskQueue.put(task);
    }
}
