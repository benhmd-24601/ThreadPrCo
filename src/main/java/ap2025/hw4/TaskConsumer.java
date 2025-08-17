package ap2025.hw4;

import java.util.Map;
import java.util.Random;

public class TaskConsumer implements Runnable {
    private final Map<Priority, BlockingTaskQueue> priorityQueues;
    private final int workerId;
    volatile boolean shutdownSignalReceived = false;

    public TaskConsumer(Map<Priority, BlockingTaskQueue> priorityQueues, int workerId) {
        this.priorityQueues = priorityQueues;
        this.workerId = workerId;
    }

    @Override
    public void run() {
        System.out.println("Worker " + workerId + " (Thread: " + Thread.currentThread().getName() + ") started.");
        Random random = new Random();

        try {
            while (true) {
                Task task;
                synchronized (SchedulerMain.globalTaskNotificationLock) {
                    while ((task = attemptTakeByPriority()) == null) {
                        if (shutdownSignalReceived && areAllQueuesEmpty()) {
                            System.out.println("Worker " + workerId + " detected shutdown and empty queues. Exiting.");
                            return;
                        }
                        SchedulerMain.globalTaskNotificationLock.wait();
                    }
                }

                System.out.println("Worker " + workerId + " retrieved " + task);
                System.out.println("Worker " + workerId + " is processing " + task);
                Thread.sleep(random.nextInt(401) + 100);
                System.out.println("Worker " + workerId + " finished processing " + task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Worker " + workerId + " was interrupted. Shutting down.");
        }

        System.out.println("Worker " + workerId + " finished run method.");
    }

    private Task attemptTakeByPriority()  {
        for (Priority p : Priority.values()) {
            Task task = priorityQueues.get(p).poll();
            if (task != null) {

                if (TaskCancellationRegistry.isCancelled(task.getId())) {
                    System.out.println("⚠️ Worker " + workerId + " skipped cancelled task " + task.getId());
                    continue;
                }
                return task;
            }
        }
        return null;
    }

    private boolean areAllQueuesEmpty() {
        for (Priority p : Priority.values()) {
            if (!priorityQueues.get(p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void signalShutdown() {
        shutdownSignalReceived = true;
        synchronized (SchedulerMain.globalTaskNotificationLock) {
            SchedulerMain.globalTaskNotificationLock.notifyAll();
        }
    }
}
