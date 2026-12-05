package io.github.pillowawa.concurrent;

/**
 * Interface and template of task.
 * @see Task
 * @see ComplicatedTask
 * @see java.lang.Runnable
 * @see SimpleTask
 * @author pillow_awa
 */
interface ITask extends Runnable {
    String name();
    long id();
    @Override
    void run();
}
