package io.github.pillowawa.concurrent;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static io.github.pillowawa.concurrent.CASUtility.casEdit;

/**
 * The abstract class, which is a base of {@link SimpleTask} and {@link ComplicatedTask}.
 * @param <V> defines the type of the callable
 * @author pillow_awa
 */
public abstract class Task<V> implements ITask {
    protected final String name;
    protected final long id ;
    protected final Runnable task ;
    protected final Callable<V> optional ;
    protected final CompletableFuture<V> future = new CompletableFuture<>();
    protected final List<Throwable> runtime = new ConcurrentArrayList<>();
    protected final AtomicBoolean executed = new AtomicBoolean(false);
    protected volatile CompositeException cached = null;

    private boolean fromFactory = false;

    private static final AtomicLong idGen = new AtomicLong(0);

    public Task(String name, Runnable task) {
        this(name, Objects.requireNonNull(task), null);
    }

    public Task(String name, Runnable task, Callable<V> optional) {
        this.name = Objects.requireNonNull(name);
        this.task = Objects.requireNonNull(task);
        id = idGen.incrementAndGet();
        this.optional = optional;
    }

    public Task(String name, Callable<V> must) {
        this(name, null, Objects.requireNonNull(must));
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public long id() {
        return id;
    }

    @Override
    public void run() {
        if (!executed.compareAndSet(false, true)) {
            throw new IllegalStateException("Executed Already");
        }
        runtime.clear();
        cached = null;
        try {
            if (task != null) task.run();
            V r = (optional != null) ? optional.call() : null;
            future.complete(r);
        } catch (Exception e) {
            runtime.add(e);
            future.completeExceptionally(e);
        } catch (Error e) {
            future.completeExceptionally(e);
            throw e;
        }
    }

    public boolean isFromFactory() {
        return fromFactory;
    }

    @SuppressWarnings("unchecked")
    <T extends Task<V>> T setFromFactory() {
        this.fromFactory = true;
        return (T) this;
    }

    public boolean isDone() {
        return future.isDone();
    }

    public boolean isCompletedExceptionally() {
        return future.isCompletedExceptionally();
    }

    public CompositeException getFailure() {
        if  (!isCompletedExceptionally()) return null;
        if (runtime.isEmpty()) return null;
        CompositeException f = cached;
        if (f == null) {
            f = new CompositeException("Task Failed", runtime);
            if (!casEdit(this, Task.class, CompositeException.class, "cached", null, f)) {
                f = cached;
            }
        }
        return f;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Task)) return false;
        Task<?> task = (Task<?>) o;
        return id == task.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{name=\"" + name + "\", id=" + id + ", fromFactory=" + fromFactory + "}";
    }
}
