package io.github.pillowawa.tests;

import io.github.pillowawa.concurrent.*;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 3)
@Measurement(iterations = 5, time = 3)
@Fork(2)
@State(Scope.Group)
public class MainTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("Main");
    private static final ThreadLocalRandom random = ThreadLocalRandom.current();

    @State(Scope.Benchmark)
    public static class Shared {
        @Param({"concurrent", "sync", "cow", "arraylist"})
        String impl;

        @Param({"180", "320"})
        int size;

        List<Integer> i ;

        @Setup(Level.Trial)
        public void setup() {
            switch (impl) {
                case "concurrent":
                    i = new ConcurrentArrayList<>(size);
                    break;
                case "sync":
                    i = Collections.synchronizedList(new ArrayList<>(size));
                    break;
                case "cow":
                    i = new CopyOnWriteArrayList<>();
                    break;
                case "arraylist":
                    i = new ArrayList<>(size);
                    break;
                default: throw new IllegalArgumentException();
            }
            for (int j = 0; j < 100; j++) {
                if (i.size() > 10_000_000) break;
                i.add(j);
            }
        }
    }

    @Benchmark
    @Group("Getter")
    @GroupThreads()
    public int getSingle(Shared s) {
        return s.i.get(random.nextInt(0, s.i.size()));
    }

    @Benchmark
    @Group("Getter")
    @GroupThreads(8)
    public int getMultiple(Shared s) {
        return s.i.get(random.nextInt(0, s.i.size()));
    }

    @Benchmark
    @Group("Setter")
    @GroupThreads()
    public void setSingle(Shared s) {
        s.i.set(random.nextInt(0, s.i.size()), -2);
    }

    @Benchmark
    @Group("Setter")
    @GroupThreads(8)
    public void setMultiple(Shared s) {
        s.i.set(random.nextInt(0, s.i.size()), -4);
    }

    @Benchmark
    @Group("ForEach")
    @GroupThreads()
    public void forEachSingle(Shared s, Blackhole b) {
        s.i.forEach(b::consume);
    }

    @Benchmark
    @Group("ForEach")
    @GroupThreads(8)
    public void forEachMultiple(Shared s, Blackhole b) {
        s.i.forEach(b::consume);
    }

    @Benchmark
    @Group("Adder")
    @GroupThreads()
    public void addSingle(Shared s) {
        s.i.add(150);
        if (s.i.size() > 10_000_000) s.i.clear();
    }

    @Benchmark
    @Group("Adder")
    @GroupThreads(8)
    public void addMultiple(Shared s) {
        s.i.add(175);
        if (s.i.size() > 10_000_000) s.i.clear();
    }
}
