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
Threads: 1xSingle Thread and 9xThreads, synchronize executing. 
### Compare with CopyOnWriteArrayList and Collections.synchronizedList
    Benchmark                             (impl)  (size)   Mode  Cnt          Score          Error  Units
    MainTest.Adder                    concurrent     180  thrpt   10    4716851.453 ±   587482.030  ops/s
    MainTest.Adder:addMultiple        concurrent     180  thrpt   10    4196328.981 ±   556419.967  ops/s
    MainTest.Adder:addSingle          concurrent     180  thrpt   10     520522.472 ±    77304.690  ops/s
    MainTest.Adder                    concurrent     320  thrpt   10    4667249.512 ±   621414.357  ops/s
    MainTest.Adder:addMultiple        concurrent     320  thrpt   10    4165211.652 ±   588245.111  ops/s
    MainTest.Adder:addSingle          concurrent     320  thrpt   10     502037.860 ±    66611.049  ops/s
    MainTest.Adder                          sync     180  thrpt   10    4240261.358 ±   207295.557  ops/s
    MainTest.Adder:addMultiple              sync     180  thrpt   10    3770050.492 ±   171655.049  ops/s
    MainTest.Adder:addSingle                sync     180  thrpt   10     470210.866 ±    68887.123  ops/s
    MainTest.Adder                          sync     320  thrpt   10    4230283.686 ±   143902.957  ops/s
    MainTest.Adder:addMultiple              sync     320  thrpt   10    3753466.436 ±   122697.853  ops/s
    MainTest.Adder:addSingle                sync     320  thrpt   10     476817.250 ±    46284.997  ops/s
    MainTest.Adder                           cow     180  thrpt   10       2636.780 ±     3058.770  ops/s
    MainTest.Adder:addMultiple               cow     180  thrpt   10       2160.239 ±     2425.237  ops/s
    MainTest.Adder:addSingle                 cow     180  thrpt   10        476.541 ±      685.982  ops/s
    MainTest.Adder                           cow     320  thrpt   10       2730.162 ±     2838.974  ops/s
    MainTest.Adder:addMultiple               cow     320  thrpt   10       2438.554 ±     2502.062  ops/s
    MainTest.Adder:addSingle                 cow     320  thrpt   10        291.608 ±      358.927  ops/s
    MainTest.Adder                     arraylist     180  thrpt    5   13370406.752 ±  2108632.509  ops/s
    MainTest.Adder:addMultiple         arraylist     180  thrpt    5   11876564.477 ±  1861957.521  ops/s
    MainTest.Adder:addSingle           arraylist     180  thrpt    5    1493842.275 ±   328523.114  ops/s
    MainTest.Adder                     arraylist     320  thrpt    5   13170867.087 ±  2351743.063  ops/s
    MainTest.Adder:addMultiple         arraylist     320  thrpt    5   11747744.012 ±  1988690.885  ops/s
    MainTest.Adder:addSingle           arraylist     320  thrpt    5    1423123.076 ±   482448.066  ops/s
    MainTest.ForEach                  concurrent     180  thrpt   10    2933873.952 ±   380879.224  ops/s
    MainTest.ForEach:forEachMultiple  concurrent     180  thrpt   10    2609765.013 ±   338168.013  ops/s
    MainTest.ForEach:forEachSingle    concurrent     180  thrpt   10     324108.939 ±    46787.178  ops/s
    MainTest.ForEach                  concurrent     320  thrpt   10    3049047.592 ±   114266.620  ops/s
    MainTest.ForEach:forEachMultiple  concurrent     320  thrpt   10    2725307.253 ±   102141.751  ops/s
    MainTest.ForEach:forEachSingle    concurrent     320  thrpt   10     323740.339 ±    17971.714  ops/s
    MainTest.ForEach                        sync     180  thrpt   10     295753.485 ±    25714.077  ops/s
    MainTest.ForEach:forEachMultiple        sync     180  thrpt   10     264970.721 ±    27694.393  ops/s
    MainTest.ForEach:forEachSingle          sync     180  thrpt   10      30782.764 ±    20680.972  ops/s
    MainTest.ForEach                        sync     320  thrpt   10     322968.720 ±    29432.420  ops/s
    MainTest.ForEach:forEachMultiple        sync     320  thrpt   10     283786.885 ±    28468.724  ops/s
    MainTest.ForEach:forEachSingle          sync     320  thrpt   10      39181.835 ±    23119.093  ops/s
    MainTest.ForEach                         cow     180  thrpt   10    4071087.082 ±   136591.395  ops/s
    MainTest.ForEach:forEachMultiple         cow     180  thrpt   10    3620539.278 ±   136929.463  ops/s
    MainTest.ForEach:forEachSingle           cow     180  thrpt   10     450547.804 ±    18159.573  ops/s
    MainTest.ForEach                         cow     320  thrpt   10    3952552.516 ±   185679.279  ops/s
    MainTest.ForEach:forEachMultiple         cow     320  thrpt   10    3511052.164 ±   181267.671  ops/s
    MainTest.ForEach:forEachSingle           cow     320  thrpt   10     441500.351 ±    18233.882  ops/s
    MainTest.ForEach                   arraylist     180  thrpt   10    3552670.411 ±   166657.879  ops/s
    MainTest.ForEach:forEachMultiple   arraylist     180  thrpt   10    3153004.048 ±   177702.566  ops/s
    MainTest.ForEach:forEachSingle     arraylist     180  thrpt   10     399666.363 ±    20549.814  ops/s
    MainTest.ForEach                   arraylist     320  thrpt   10    3584262.116 ±   173510.437  ops/s
    MainTest.ForEach:forEachMultiple   arraylist     320  thrpt   10    3184426.933 ±   151564.944  ops/s
    MainTest.ForEach:forEachSingle     arraylist     320  thrpt   10     399835.183 ±    24661.656  ops/s
    MainTest.Getter                   concurrent     180  thrpt   10  176256524.315 ±  5380304.458  ops/s
    MainTest.Getter:getMultiple       concurrent     180  thrpt   10  156590870.390 ±  4575960.627  ops/s
    MainTest.Getter:getSingle         concurrent     180  thrpt   10   19665653.925 ±   905256.410  ops/s
    MainTest.Getter                   concurrent     320  thrpt   10  175732654.524 ±  5789664.399  ops/s
    MainTest.Getter:getMultiple       concurrent     320  thrpt   10  156120594.463 ±  5351938.731  ops/s
    MainTest.Getter:getSingle         concurrent     320  thrpt   10   19612060.061 ±   589349.732  ops/s
    MainTest.Getter                         sync     180  thrpt   10    4484284.104 ±   122100.924  ops/s
    MainTest.Getter:getMultiple             sync     180  thrpt   10    3981395.541 ±   119357.367  ops/s
    MainTest.Getter:getSingle               sync     180  thrpt   10     502888.563 ±    74821.183  ops/s
    MainTest.Getter                         sync     320  thrpt   10    4511576.079 ±   121350.371  ops/s
    MainTest.Getter:getMultiple             sync     320  thrpt   10    4028829.958 ±    99439.801  ops/s
    MainTest.Getter:getSingle               sync     320  thrpt   10     482746.121 ±    61808.740  ops/s
    MainTest.Getter                          cow     180  thrpt   10  186836834.599 ± 18704331.262  ops/s
    MainTest.Getter:getMultiple              cow     180  thrpt   10  165927448.101 ± 17498786.760  ops/s
    MainTest.Getter:getSingle                cow     180  thrpt   10   20909386.498 ±  1759822.786  ops/s
    MainTest.Getter                          cow     320  thrpt   10  197597163.669 ±  1559061.925  ops/s
    MainTest.Getter:getMultiple              cow     320  thrpt   10  175786044.158 ±  1686134.036  ops/s
    MainTest.Getter:getSingle                cow     320  thrpt   10   21811119.511 ±   870291.778  ops/s
    MainTest.Getter                    arraylist     180  thrpt   10  213739872.574 ±  2636985.180  ops/s
    MainTest.Getter:getMultiple        arraylist     180  thrpt   10  189617371.821 ±  2704637.167  ops/s
    MainTest.Getter:getSingle          arraylist     180  thrpt   10   24122500.753 ±   707893.815  ops/s
    MainTest.Getter                    arraylist     320  thrpt   10  207361102.076 ±  3541783.394  ops/s
    MainTest.Getter:getMultiple        arraylist     320  thrpt   10  184675105.042 ±  3344022.801  ops/s
    MainTest.Getter:getSingle          arraylist     320  thrpt   10   22685997.034 ±   852859.103  ops/s
    MainTest.Setter                   concurrent     180  thrpt   10    5264934.362 ±  1705718.355  ops/s
    MainTest.Setter:setMultiple       concurrent     180  thrpt   10    4666297.913 ±  1507869.392  ops/s
    MainTest.Setter:setSingle         concurrent     180  thrpt   10     598636.449 ±   212419.471  ops/s
    MainTest.Setter                   concurrent     320  thrpt   10    4520498.737 ±   317887.146  ops/s
    MainTest.Setter:setMultiple       concurrent     320  thrpt   10    4016213.763 ±   294396.435  ops/s
    MainTest.Setter:setSingle         concurrent     320  thrpt   10     504284.974 ±    54116.461  ops/s
    MainTest.Setter                         sync     180  thrpt   10    4564717.743 ±    33973.354  ops/s
    MainTest.Setter:setMultiple             sync     180  thrpt   10    4016747.375 ±    64482.569  ops/s
    MainTest.Setter:setSingle               sync     180  thrpt   10     547970.368 ±    47912.437  ops/s
    MainTest.Setter                         sync     320  thrpt   10    4562044.900 ±    59681.725  ops/s
    MainTest.Setter:setMultiple             sync     320  thrpt   10    4036968.519 ±    61681.577  ops/s
    MainTest.Setter:setSingle               sync     320  thrpt   10     525076.381 ±    49054.888  ops/s
    MainTest.Setter                          cow     180  thrpt   10    6677210.467 ±    88983.522  ops/s
    MainTest.Setter:setMultiple              cow     180  thrpt   10    6213689.447 ±   134431.545  ops/s
    MainTest.Setter:setSingle                cow     180  thrpt   10     463521.020 ±    73961.424  ops/s
    MainTest.Setter                          cow     320  thrpt   10    6629012.801 ±    61771.096  ops/s
    MainTest.Setter:setMultiple              cow     320  thrpt   10    6159354.874 ±    86748.993  ops/s
    MainTest.Setter:setSingle                cow     320  thrpt   10     469657.927 ±    46450.488  ops/s
    MainTest.Setter                    arraylist     180  thrpt   10   66228813.688 ±  6510638.254  ops/s
    MainTest.Setter:setMultiple        arraylist     180  thrpt   10   58675811.567 ±  5746159.857  ops/s
    MainTest.Setter:setSingle          arraylist     180  thrpt   10    7553002.121 ±   780639.171  ops/s
    MainTest.Setter                    arraylist     320  thrpt   10   67481490.642 ±  2691120.681  ops/s
    MainTest.Setter:setMultiple        arraylist     320  thrpt   10   59953199.736 ±  2552462.485  ops/s
    MainTest.Setter:setSingle          arraylist     320  thrpt   10    7528290.905 ±   255476.455  ops/s
### Summary
This List implementation is suitable for the situation that requires concurrent reading and writing at the same time.
# About Author
pillow_awa (a.k.a. pillowawa), Chinese, [personal bilibili account](https://space.bilibili.com/1029324706)

# Licence
This project is licensed under [MIT Licence](https://mit-license.org).
