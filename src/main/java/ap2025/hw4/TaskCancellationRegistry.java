package ap2025.hw4;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class TaskCancellationRegistry {
    private static final Set<Integer> cancelledTaskIds = Collections.synchronizedSet(new HashSet<>());

    public static void cancelTask(int taskId) {
        cancelledTaskIds.add(taskId);
    }

    public static boolean isCancelled(int taskId) {
        return cancelledTaskIds.contains(taskId);
    }
}
