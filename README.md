# Concurrent Framework
It is a Java-based project that provides extra features that doesn't exist in native Java.

# Features
1) Asynchronous Task class, based on CompletableFuture
2) Safe and high-performance arraylist, based on AtomicReferenceArray and ReentrantWriteReadLock

# Benchmark Result
[Benchmark Source Code](https://github.com/pillowawa/Concurrent-Framework/src/jmh/java/io/github/pillowawa/tests/MainTest.java)
### Test Environment
OS: Linux AARCH64  
JDK: Bellsoft-Liberica JDK-11 Full Edition  
JMH Version: 1.37  
Threads: 12 Reads, 4 Writes  
### First Test
    Benchmark           Mode  Cnt        Score         Error  Units
    MainTest.rw        thrpt    5  5395290.350 ± 2854196.514  ops/s
    MainTest.rw:read   thrpt    5  5377890.861 ± 2850301.633  ops/s
    MainTest.rw:write  thrpt    5    17399.489 ±    4773.389  ops/s
### Second
    Benchmark           Mode  Cnt        Score         Error  Units
    MainTest.rw        thrpt    5  5157014.769 ± 2405582.957  ops/s
    MainTest.rw:read   thrpt    5  5137962.750 ± 2391362.335  ops/s
    MainTest.rw:write  thrpt    5    19052.018 ±   19367.675  ops/s
### Third
    Benchmark           Mode  Cnt        Score         Error  Units
    MainTest.rw        thrpt    5  3418470.190 ± 4062007.005  ops/s
    MainTest.rw:read   thrpt    5  3407067.791 ± 4048835.794  ops/s
    MainTest.rw:write  thrpt    5    11402.400 ±   14181.644  ops/s
### Compare with CopyOnWriteArrayList and Collections.synchronizedList
    Benchmark                                 Mode  Cnt         Score         Error  Units
    MainTest.COWAL                           thrpt   15  28219781.418 ± 4911662.225  ops/s
    MainTest.COWAL:readCOWAL                 thrpt   15  28219605.682 ± 4911676.589  ops/s
    MainTest.COWAL:writeCOWAL                thrpt   15       175.736 ±      23.769  ops/s
    MainTest.Synchronized                    thrpt   15   1253876.786 ±  535266.381  ops/s
    MainTest.Synchronized:readSynchronized   thrpt   15   1225299.861 ±  529084.518  ops/s
    MainTest.Synchronized:writeSynchronized  thrpt   15     28576.925 ±    6906.896  ops/s
    MainTest.rw                              thrpt   15   6999840.807 ± 1178486.394  ops/s
    MainTest.rw:read                         thrpt   15   6974193.906 ± 1175265.719  ops/s
    MainTest.rw:write                        thrpt   15     25646.901 ±    4171.614  ops/s
### The Average of default tests
    Benchmark           Mode  Cnt    Score(AVG)  Units
    MainTest.rw         thrpt   5   4657135.103  ops/s
    MainTest.rw:read    thrpt   5   4640973.801  ops/s
    MainTest.rw:write   thrpt   5     15951.302  ops/s
> **Note:** Average throughput is calculated by summing the result of three tests and taking the average.
### Summarize
This List implementation is suitable for the situation that requires concurrent reading and writing at the same time.
# About Author
pillow_awa (a.k.a. pillowawa), Chinese, [personal bilibili account](https://space.bilibili.com/1029324706)

This project is licensed under [MIT Licence](https://mit-license.org).
