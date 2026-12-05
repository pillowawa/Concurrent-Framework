package io.github.pillowawa.tests;

import io.github.pillowawa.concurrent.ConcurrentArrayList;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 5)
@Measurement(iterations = 5, time = 5)
@Fork(3)
@State(Scope.Group)
public class MainTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("Bench");
    private static final String TEST = "pillow_awa";

    private List<String> list;
    private List<String> cowal;
    private List<String> synchronization;
    private LongAdder readCount;
    private LongAdder read ;
    private LongAdder r ;

    @Setup(Level.Iteration)
    public void setup() {
        list = new ConcurrentArrayList<>(100_000);
        cowal = new CopyOnWriteArrayList<>();
        synchronization = Collections.synchronizedList(new ArrayList<>(100_000));
        readCount = new LongAdder();
        read = new LongAdder();
        r = new LongAdder();
        for (int i = 0; i < 50; i++) {
            list.add(TEST);
            cowal.add(TEST);
            synchronization.add(TEST);
        }
    }

    @Benchmark
    @Group("rw")
    @GroupThreads(4)
    public void write(Blackhole bh) {
        for (int i = 0; i < 25; i++) {
            list.add(TEST);
        }
        bh.consume(list);
    }

    @Benchmark
    @Group("rw")
    @GroupThreads(12)
    public void read(Blackhole bh) {
        int size = list.size();
        if (size > 0) {
            for (int i = 0; i < 25; i++) {
                String s = list.get(i);
                bh.consume(s);
                readCount.increment();
            }
        }
    }

    @Benchmark
    @Group("COWAL")
    @GroupThreads(4)
    public void writeCOWAL(Blackhole bh) {
        for (int i = 0; i < 25; i++) {
            cowal.add(TEST);
        }
        bh.consume(cowal);
    }


    @Benchmark
    @Group("COWAL")
    @GroupThreads(12)
    public void readCOWAL(Blackhole bh) {
        int size = cowal.size();
        if (size > 0) {
            for (int i = 0; i < 25; i++) {
                String s = cowal.get(i);
                bh.consume(s);
                read.increment();
            }
        }
    }

    @Benchmark
    @Group("Synchronized")
    @GroupThreads(12)
    public void readSynchronized(Blackhole bh) {
        int size = synchronization.size();
        if (size > 0) {
            for (int i = 0; i < 25; i++) {
                String s = synchronization.get(i);
                bh.consume(s);
                r.increment();
            }
        }
    }

    @Benchmark
    @Group("Synchronized")
    @GroupThreads(4)
    public void writeSynchronized(Blackhole bh) {
        for (int i = 0; i < 25; i++) {
            synchronization.add(TEST);
        }
        bh.consume(synchronization);
    }

    @TearDown(Level.Iteration)
    public void tearDown() {
        LOGGER.info("ConcurrentArrayList: Read Count: {}, Final Size of List: {}", readCount, list.size());
        LOGGER.info("CopyOnWriteArrayList: Read Count: {}, Final Size of List: {}", read, cowal.size());
        LOGGER.info("SynchronizedArrayList: Read Count: {}, Final Size of List: {}", r, synchronization.size());
    }
}
