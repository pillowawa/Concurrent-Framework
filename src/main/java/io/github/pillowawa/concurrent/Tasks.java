package io.github.pillowawa.concurrent;

import java.util.concurrent.Callable;

public final class Tasks {
    private Tasks() {}

    /**
     * Create a complicated task with customized name and returnable task.
     * @param name an available and nonnull name
     * @param c a nonnull task
     * @return a nonnull Complicated Task instance
     * @param <V> the type of the result
     */
    public static <V> ComplicatedTask<V> get(String name, Callable<V> c) {
        return new ComplicatedTask<>(name, c).setFromFactory();
    }

    /**
     * Create a complicated task with returnable task.
     * @param c a nonnull task
     * @return a nonnull Complicated Task instance
     * @param <V> the type of the result
     */
    public static <V> ComplicatedTask<V> get(Callable<V> c) {
        return new ComplicatedTask<>("FactoryComplicatedTask", c).setFromFactory();
    }

    /**
     * Create a complicated task with customized name, callable-based task and unreturnable tasks.
     * @param name the valid name
     * @param r an unreturnable task
     * @param c a nonnull task
     * @return a nonnull Complicated Task instance
     * @param <V> the type of the result
     */
    public static <V> ComplicatedTask<V> get(String name, Runnable r, Callable<V> c) {
        return new ComplicatedTask<>(name, r, c).setFromFactory();
    }

    /**
     * Create a complicated task with returnable and unreturnable tasks.
     * @param r an unreturnable task
     * @param c a nonnull task
     * @return a nonnull Complicated Task instance
     * @param <V> the type of the result
     */
    public static <V> ComplicatedTask<V> get(Runnable r, Callable<V> c) {
        return new ComplicatedTask<>("FactoryComplicatedTask", r, c).setFromFactory();
    }

    /**
     * Create a simple task with customized name and unreturnable task.
     * @param name a valid and nonnull name
     * @param r an unreturnable task
     * @return a nonnull simple task instance
     */
    public static SimpleTask get(String name, Runnable r) {
        return new SimpleTask(name, r).setFromFactory();
    }

    /**
     * Create a simple task with unreturnable task.
     * @param r an unreturnable task
     * @return a nonnull simple task instance
     */
    public static SimpleTask get(Runnable r) {
        return new SimpleTask("FactorySimpleTask", r).setFromFactory();
    }
}
