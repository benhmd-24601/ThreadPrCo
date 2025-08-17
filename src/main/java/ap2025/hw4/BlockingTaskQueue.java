package ap2025.hw4;

import java.util.LinkedList;
import java.util.List;

public class BlockingTaskQueue {
    private final List<Task> queue;
    private final int capacity;

    public BlockingTaskQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive for the queue.");
        }
        this.queue = new LinkedList<>();
        this.capacity = capacity;
    }

    public void put(Task task) throws InterruptedException {
        synchronized (this) {
            while (queue.size() >= capacity) {
                wait();
            }
            queue.add(task);
            synchronized (SchedulerMain.globalTaskNotificationLock) {
                SchedulerMain.globalTaskNotificationLock.notifyAll();
            }
            notifyAll();
            System.out.println("➕ Producer " + Thread.currentThread().getName() + " added: " + task);
        }
    }


    public Task take() throws InterruptedException {
        synchronized (this) {
            while (queue.isEmpty()) {
                wait();
            }
            Task task = queue.remove(0);
            notifyAll();
            return task;
        }
    }

    public synchronized Task poll() {
        if (!queue.isEmpty()) {
            return queue.remove(0);
        }
        return null;
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized int size() {
        return queue.size();
    }
}
