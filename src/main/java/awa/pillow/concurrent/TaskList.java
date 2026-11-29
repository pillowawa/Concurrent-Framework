package awa.pillow.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

/**
 * A Specific List for tasks, also defines extra operations.
 * @see awa.pillow.concurrent.ConcurrentArrayList The superclass
 * @author pillow_awa
 */
public final class TaskList extends ConcurrentArrayList<Task<?>> {
    /**
     * Submit all tasks that are in this container, and transform them futures
     * @param executor Positioned to execute tasks
     * @return a nonnull list of futures
     * @throws IllegalStateException if the {@link java.util.concurrent.RejectedExecutionException} is thrown and the list is empty
     * <p><b>Note:</b></p>
     * <p><b> If the submitting is interrupted by other issues, this method will return a list that contains submitted tasks.</b></p>
     * <p><b>However, if the list is empty, this method will throw an {@link IllegalStateException} instead.</b></p>
     * <p><b>The size of the return value may be different with this container's size!!</b></p>
     */
    public List<Future<?>> submitAllTask(ExecutorService executor) {
        Objects.requireNonNull(executor);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (Task<?> t : this) {
                futures.add(executor.submit(t));
            }
        } catch (RejectedExecutionException e) {
            if (futures.isEmpty()) {
                throw new IllegalStateException("The execution was failed. May be the task pool is full or the thread is closed?", e);
            }
        }
        return List.copyOf(futures);
    }
}
