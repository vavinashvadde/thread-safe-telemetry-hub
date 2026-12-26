# Task 3: Thread-Safe Telemetry Hub

## What the program does

The six CSV files contain 11,617 non-blank data rows from milk-cooler gateways. `SequentialCounter.java` reads the six files one after another and gives the correct baseline. `UnsafeParallelCounter.java` reads the files with six worker threads but updates one normal `int` counter. `RepairedParallelCounter.java` keeps the six worker threads and uses `AtomicInteger` for the total and `ConcurrentHashMap` for counts by cooler.

## Results

The one-thread baseline is **11,617**. The ten unsafe runs and ten repaired runs are recorded in [`results/ten-run-results.txt`](results/ten-run-results.txt). The unsafe results differ because concurrent updates to a normal integer can be lost. Every repaired run returned **11,617**. The per-cooler counts are in [`results/repaired-output.txt`](results/repaired-output.txt). Three damaged rows do not contain a valid cooler ID, so they are included in the total but cannot be assigned to one of the 24 cooler entries.

## Explanation (7 sentences)

A normal integer counter is not safe when six threads update it at the same time. The operation `count++` is made of reading the old value, adding one, and writing the new value. Two threads can read the same old value and then overwrite each other's updates, so some rows are not counted. This is called a race condition, and it is why the unsafe total changes between runs. `AtomicInteger` makes the increment operation atomic, so each thread's update is recorded without losing another thread's update. `ConcurrentHashMap` safely stores the count for each cooler while the gateway threads work in parallel. The repaired program therefore gives the same total as the one-thread program in every run.

## How to compile and run

Install JDK 17 or newer. Open a terminal in the repository's main folder and run:

```bash
javac --release 17 -d out src/*.java
```

Run the one-thread baseline:

```bash
java -cp out SequentialCounter data/2026-11-21
```

Run the original unsafe six-thread version:

```bash
java -cp out UnsafeParallelCounter data/2026-11-21
```

Run the repaired six-thread version:

```bash
java -cp out RepairedParallelCounter data/2026-11-21
```

Run the unsafe and repaired commands ten times each to repeat the experiment. All source data files are included in `data/2026-11-21/`.
