# Structured Concurrency Demo

## Overview
This project demonstrates **Structured Concurrency** in Java SE 25 using `StructuredTaskScope` class.  
It evaluates multiple text-based rules concurrently, each running in its own virtual thread.  
If any rule rejects the input, the evaluation short-circuits early, improving responsiveness.
The short-circuit logic is implemented via pre-configured `Joiner` returned by `StructuredTaskScope.Joiner.allUntil(Predicate isDone)` factory method.  

---

## Requirements
To build and run this project, you need:

- Java 25 (with preview features enabled)


## Build

Compile and package the application:

`mvn clean package`

This will generate an executable JAR file:

`target/structured-concurrency-demo-1.0.0.jar`

## Run

Run the packaged JAR with preview features enabled:

`java --enable-preview -jar target/structured-concurrency-demo-1.0.0.jar`

## Sample Output

Below is an example of what the console output may look like (lines order may vary):

```
--- TEST 1 ---
[00:51:08.083] Starting evaluation for input: 'cat'
[00:51:08.123] [VirtualThread[#29]/runnable@ForkJoinPool-1-worker-1] Rule 'Length < 3' START (preDelay=400, postDelay=600)
[00:51:08.124] [VirtualThread[#31]/runnable@ForkJoinPool-1-worker-2] Rule 'Does not contain 'a'' START (preDelay=300, postDelay=400)
[00:51:08.124] [VirtualThread[#34]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' START (preDelay=350, postDelay=200)
[00:51:08.125] [VirtualThread[#33]/runnable@ForkJoinPool-1-worker-3] Rule 'Start with uppercase' START (preDelay=550, postDelay=150)
[00:51:08.426] [VirtualThread[#31]/runnable@ForkJoinPool-1-worker-2] Rule 'Does not contain 'a'' evaluating...
[00:51:08.476] [VirtualThread[#34]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' evaluating...
[00:51:08.526] [VirtualThread[#29]/runnable@ForkJoinPool-1-worker-1] Rule 'Length < 3' evaluating...
[00:51:08.677] [VirtualThread[#33]/runnable@ForkJoinPool-1-worker-3] Rule 'Start with uppercase' evaluating...
[00:51:08.677] [VirtualThread[#34]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' evaluated ...
[00:51:08.678] [VirtualThread[#34]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' ACCEPTED
[00:51:08.828] [VirtualThread[#31]/runnable@ForkJoinPool-1-worker-2] Rule 'Does not contain 'a'' evaluated ...
[00:51:08.828] [VirtualThread[#31]/runnable@ForkJoinPool-1-worker-2] Rule 'Does not contain 'a'' ACCEPTED
[00:51:08.828] [VirtualThread[#33]/runnable@ForkJoinPool-1-worker-3] Rule 'Start with uppercase' evaluated ...
[00:51:08.829] [VirtualThread[#33]/runnable@ForkJoinPool-1-worker-3] Rule 'Start with uppercase' ACCEPTED
[00:51:09.127] [VirtualThread[#29]/runnable@ForkJoinPool-1-worker-1] Rule 'Length < 3' evaluated ...
[00:51:09.127] [VirtualThread[#29]/runnable@ForkJoinPool-1-worker-1] Rule 'Length < 3' ACCEPTED
[00:51:09.130] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@6f496d9f[Completed successfully]'
[00:51:09.130] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@723279cf[Completed successfully]'
[00:51:09.130] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@10f87f48[Completed successfully]'
[00:51:09.131] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@b4c966a[Completed successfully]'
[00:51:09.131] Global result for 'cat' = ACCEPTED
[00:51:09.131] TEST 1 completed in: 1.080 seconds


--- TEST 2 ---
[00:51:09.132] Starting evaluation for input: 'c!'
[00:51:09.133] [VirtualThread[#40]/runnable@ForkJoinPool-1-worker-4] Rule 'Does not contain 'a'' START (preDelay=300, postDelay=400)
[00:51:09.133] [VirtualThread[#41]/runnable@ForkJoinPool-1-worker-1] Rule 'Start with uppercase' START (preDelay=550, postDelay=150)
[00:51:09.133] [VirtualThread[#42]/runnable@ForkJoinPool-1-worker-3] Rule 'Ending with '!'' START (preDelay=350, postDelay=200)
[00:51:09.134] [VirtualThread[#39]/runnable@ForkJoinPool-1-worker-5] Rule 'Length < 3' START (preDelay=400, postDelay=600)
[00:51:09.434] [VirtualThread[#40]/runnable@ForkJoinPool-1-worker-4] Rule 'Does not contain 'a'' evaluating...
[00:51:09.484] [VirtualThread[#42]/runnable@ForkJoinPool-1-worker-3] Rule 'Ending with '!'' evaluating...
[00:51:09.535] [VirtualThread[#39]/runnable@ForkJoinPool-1-worker-5] Rule 'Length < 3' evaluating...
[00:51:09.685] [VirtualThread[#41]/runnable@ForkJoinPool-1-worker-1] Rule 'Start with uppercase' evaluating...
[00:51:09.685] [VirtualThread[#42]/runnable@ForkJoinPool-1-worker-3] Rule 'Ending with '!'' evaluated ...
[00:51:09.685] [VirtualThread[#42]/runnable@ForkJoinPool-1-worker-3] Rule 'Ending with '!'' REJECTED
[00:51:09.687] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@34a245ab[Unavailable]'
[00:51:09.687] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@7cc355be[Unavailable]'
[00:51:09.687] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@6e8cf4c6[Unavailable]'
[00:51:09.687] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@12edcd21[Completed successfully]'
[00:51:09.687] Global result for 'c!' = REJECTED
[00:51:09.688] TEST 2 completed in: 0.555 seconds


--- TEST 3 ---
[00:51:09.688] Starting evaluation for input: 'Dog'
[00:51:09.689] [VirtualThread[#44]/runnable@ForkJoinPool-1-worker-5] Rule 'Length < 3' START (preDelay=400, postDelay=600)
[00:51:09.689] [VirtualThread[#46]/runnable@ForkJoinPool-1-worker-4] Rule 'Start with uppercase' START (preDelay=550, postDelay=150)
[00:51:09.689] [VirtualThread[#45]/runnable@ForkJoinPool-1-worker-3] Rule 'Does not contain 'a'' START (preDelay=300, postDelay=400)
[00:51:09.689] [VirtualThread[#47]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' START (preDelay=350, postDelay=200)
[00:51:09.990] [VirtualThread[#45]/runnable@ForkJoinPool-1-worker-3] Rule 'Does not contain 'a'' evaluating...
[00:51:10.041] [VirtualThread[#47]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' evaluating...
[00:51:10.090] [VirtualThread[#44]/runnable@ForkJoinPool-1-worker-5] Rule 'Length < 3' evaluating...
[00:51:10.240] [VirtualThread[#46]/runnable@ForkJoinPool-1-worker-4] Rule 'Start with uppercase' evaluating...
[00:51:10.242] [VirtualThread[#47]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' evaluated ...
[00:51:10.242] [VirtualThread[#47]/runnable@ForkJoinPool-1-worker-4] Rule 'Ending with '!'' ACCEPTED
[00:51:10.390] [VirtualThread[#45]/runnable@ForkJoinPool-1-worker-3] Rule 'Does not contain 'a'' evaluated ...
[00:51:10.390] [VirtualThread[#45]/runnable@ForkJoinPool-1-worker-3] Rule 'Does not contain 'a'' REJECTED
[00:51:10.390] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@5b6f7412[Unavailable]'
[00:51:10.391] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@27973e9b[Completed successfully]'
[00:51:10.391] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@312b1dae[Unavailable]'
[00:51:10.391] Task: 'java.util.concurrent.StructuredTaskScopeImpl$SubtaskImpl@7530d0a[Completed successfully]'
[00:51:10.391] Global result for 'Dog' = REJECTED
[00:51:10.391] TEST 3 completed in: 0.703 seconds
```

