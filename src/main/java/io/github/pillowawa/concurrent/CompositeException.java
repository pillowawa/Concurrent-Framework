package io.github.pillowawa.concurrent;

import java.util.List;

public class CompositeException extends Exception {
    private final List<Throwable> causes ;

    public CompositeException(String msg, List<Throwable> causes) {
        super(msg);
        if (causes == null) {
            this.causes = List.of();
            return;
        }
        this.causes = List.copyOf(causes);
        if (causes.isEmpty()) {
            return;
        }
        initCause(causes.get(0));
        for (int i = 1; i < causes.size(); i++) {
            addSuppressed(causes.get(i));
        }
    }

    public CompositeException(List<Throwable> causes) {
        this(null, causes);
    }
}
