package awa.pillow.concurrent;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * A Task class that can package a single Runnable-based task and callable-based task.
 * <p>It also can be executed by thread since it extended from {@link Runnable}!</p>
 * @param <V> type of the return value
 */
public class ComplicatedTask<V> extends Task<V> {
    public ComplicatedTask(String name, Runnable task, Callable<V> optional) {
        super(name, Objects.requireNonNull(task), optional);
    }

    public ComplicatedTask(String name, Callable<V> must) {
        super(name, must);
    }

    /**
     * @return a nonnull instance
     * @throws Exception If the task is completed with exceptions
     * @throws InterruptedException If the execution is interrupted
     * <p><b>Note: </b></p>
     * <p><b>This method will block current Thread if the task is uncompleted</b></p>
     */
    public V getResult() throws Exception {
        try {
            return future.get();
        } catch (ExecutionException e) {
            CompositeException cs = getFailure();
            if (cs == null) {
                Throwable t1 = e.getCause() == null ? e : e.getCause();
                throw new CompositeException("Execution of Task " + name + " Failed", List.of(t1));
            }
            throw cs;
        }
    }
}
