# Concurrent Framework
It is a Java-based project that provides extra features that don't exist in native Java.

# Features
1) Asynchronous Task class, based on CompletableFuture
2) Safe and high-performance arraylist, based on AtomicReferenceArray and ReentrantWriteReadLock

# Benchmark Result
[Benchmark Source Code](https://github.com/pillowawa/Concurrent-Framework/blob/main/src/jmh/java/io/github/pillowawa/tests/MainTest.java)
### Test Environment
OS: Linux AARCH64  
JDK: Bellsoft-Liberica JDK-11 Full Edition  
JMH Version: 1.37  
Threads: 12 Reads, 4 Writes  
### Compare with CopyOnWriteArrayList and Collections.synchronizedList
### First Test
    Benchmark                                 Mode  Cnt        Score        Error  Units
    MainTest.COWAL                           thrpt   15  5433036.341 ± 239798.737  ops/s
    MainTest.COWAL:readCOWAL                 thrpt   15  5432623.582 ± 239812.344  ops/s
    MainTest.COWAL:writeCOWAL                thrpt   15      412.758 ±     29.199  ops/s
    MainTest.Synchronized                    thrpt   15   327486.773 ±  15920.511  ops/s
    MainTest.Synchronized:readSynchronized   thrpt   15   236919.814 ±  13253.018  ops/s
    MainTest.Synchronized:writeSynchronized  thrpt   15    90566.959 ±   5369.519  ops/s
    MainTest.rw                              thrpt   15  4177276.563 ± 217412.592  ops/s
    MainTest.rw:read                         thrpt   15  4086938.298 ± 217057.104  ops/s
    MainTest.rw:write                        thrpt   15    90338.265 ±  13130.827  ops/s
### Second
    Benchmark                                 Mode  Cnt        Score        Error  Units
    MainTest.COWAL                           thrpt   15  5545071.715 ± 267138.661  ops/s
    MainTest.COWAL:readCOWAL                 thrpt   15  5544653.125 ± 267132.220  ops/s
    MainTest.COWAL:writeCOWAL                thrpt   15      418.591 ±     44.126  ops/s
    MainTest.Synchronized                    thrpt   15   318735.575 ±  16895.745  ops/s
    MainTest.Synchronized:readSynchronized   thrpt   15   223136.036 ±  18167.140  ops/s
    MainTest.Synchronized:writeSynchronized  thrpt   15    95599.539 ±   5120.276  ops/s
    MainTest.rw                              thrpt   15  4661547.887 ± 207896.905  ops/s
    MainTest.rw:read                         thrpt   15  4558904.753 ± 209726.368  ops/s
    MainTest.rw:write                        thrpt   15   102643.133 ±  14360.735  ops/s
### Third
    Benchmark                                 Mode  Cnt        Score        Error  Units
    MainTest.COWAL                           thrpt   15  5386439.615 ± 329809.289  ops/s
    MainTest.COWAL:readCOWAL                 thrpt   15  5386056.001 ± 329766.671  ops/s
    MainTest.COWAL:writeCOWAL                thrpt   15      383.613 ±     64.245  ops/s
    MainTest.Synchronized                    thrpt   15   332313.559 ±   6974.536  ops/s
    MainTest.Synchronized:readSynchronized   thrpt   15   234801.676 ±  11090.202  ops/s
    MainTest.Synchronized:writeSynchronized  thrpt   15    97511.883 ±   5571.156  ops/s
    MainTest.rw                              thrpt   15  4540900.674 ± 135972.667  ops/s
    MainTest.rw:read                         thrpt   15  4435696.374 ± 133025.242  ops/s
    MainTest.rw:write                        thrpt   15   105204.300 ±  10580.428  ops/s
### Summary
This List implementation is suitable for the situation that requires concurrent reading and writing at the same time.
# About Author
pillow_awa (a.k.a. pillowawa), Chinese, [personal bilibili account](https://space.bilibili.com/1029324706)

This project is licensed under [MIT Licence](https://mit-license.org).
