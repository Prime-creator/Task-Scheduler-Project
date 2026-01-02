public interface TaskStore<T extends ScheduledTask> {

    T peek();

    T poll();

    void add(T task);

    boolean remove(T task);

    boolean isEmpty();

    // Blocking versions for TaskRunner
    T take() throws InterruptedException;

    void put(T task) throws InterruptedException;
}
