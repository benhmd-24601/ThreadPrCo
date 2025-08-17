package ap2025.hw4;

import java.util.*;

public class SchedulerMain {
    public static final Object globalTaskNotificationLock = new Object();

    public static void main(String[] args) throws InterruptedException {
        Map<Priority, BlockingTaskQueue> priorityQueues = new EnumMap<>(Priority.class);
        for (Priority p : Priority.values()) {
            priorityQueues.put(p, new BlockingTaskQueue(5));
        }

        TaskProducer producer1 = new TaskProducer(priorityQueues, 1, 10);
        TaskProducer producer2 = new TaskProducer(priorityQueues, 2, 10);
        TaskConsumer consumer1 = new TaskConsumer(priorityQueues, 1);
        TaskConsumer consumer2 = new TaskConsumer(priorityQueues, 2);

        Thread prodThread1 = new Thread(producer1);
        Thread prodThread2 = new Thread(producer2);
        Thread consThread1 = new Thread(consumer1);
        Thread consThread2 = new Thread(consumer2);

        prodThread1.start();
        prodThread2.start();

        TaskCancellationRegistry.cancelTask(3);

        consThread1.start();
        consThread2.start();

        Thread.sleep(5000);


        producer1.requestShutdown();
        producer2.requestShutdown();
        consumer1.signalShutdown();
        consumer2.signalShutdown();

        prodThread1.join();
        prodThread2.join();
        consThread1.join();
        consThread2.join();


        System.out.println("✅ تمام تردها به پایان رسیدند.");
    }
}
