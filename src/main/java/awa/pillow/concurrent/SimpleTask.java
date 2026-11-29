package awa.pillow.concurrent;


/**
 * A Simple Task, which packages a single Runnable-based task.
 * @author pillow_awa
 */
public class SimpleTask extends Task<Void> {
    public SimpleTask(String name, Runnable task) {
        super(name, task);
    }
}
