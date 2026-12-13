# Milestone 6: Retrieval Comparison and Analysis

**Author:** LeAnn Johnson\
**Project:** Student Documentation & Progress System

All numbers below come from my own run of `DocumentationLookupExperiment` in BlueJ. The raw files are `Milestone6_RetrievalResults.csv` and `Milestone6_TableStats.csv`, and the console output is in `Milestone6_PerformanceOutput.txt`. I ran the experiment twice. The first run is kept as `Milestone6_RetrievalResults_Run1.csv`, and this document uses the second run. The chart is `Milestone6_RetrievalChart.png`.

## Part 6: Retrieval Comparison

### Method

- **What is compared:** sequential search by documentation ID (`DocumentationSearch.sequentialSearch`) against the hash index (`DocumentationCollection.lookupById`, backed by my `ChainedHashMap`).
- **Input sizes:** 100, 500, 1,000, 2,000 and 5,000 records. The IDs are 1 to n.
- **Same keys for both methods:** the beginning (ID 1), the middle (ID n/2 + 1), the end (ID n) and a missing ID.
- **Counts:** comparison counts are deterministic, so each is counted once. For sequential search a comparison is one record examined. For the hash index it is one `equals` check inside the key's bucket.
- **Time:** 3 trials per case. Each trial does 10,000 lookups after a 2,000-lookup warm-up, and the result is the average nanoseconds per lookup (`System.nanoTime`). A checksum of the results is used so the JVM cannot skip the lookups, and every result is checked against the expected record before it is recorded.

### Results (averages of the 3 trials)

| Target    |  Size | Sequential comparisons | Hash equals checks | Sequential avg ns | Hash avg ns |
| --------- | ----: | ---------------------: | -----------------: | ----------------: | ----------: |
| beginning |   100 |                      1 |                  1 |             102.3 |       354.9 |
| beginning |   500 |                      1 |                  1 |              19.2 |       148.3 |
| beginning | 1,000 |                      1 |                  1 |              12.4 |        24.8 |
| beginning | 2,000 |                      1 |                  1 |              12.7 |        25.1 |
| beginning | 5,000 |                      1 |                  1 |               9.6 |        16.4 |
| middle    |   100 |                     51 |                  1 |             314.9 |        71.0 |
| middle    |   500 |                    251 |                  1 |             136.8 |       174.3 |
| middle    | 1,000 |                    501 |                  1 |             228.8 |        31.2 |
| middle    | 2,000 |                  1,001 |                  1 |             763.6 |        40.0 |
| middle    | 5,000 |                  2,501 |                  1 |           1,663.2 |        20.0 |
| end       |   100 |                    100 |                  1 |              96.9 |        33.1 |
| end       |   500 |                    500 |                  1 |             305.8 |        24.7 |
| end       | 1,000 |                  1,000 |                  1 |             512.2 |        25.6 |
| end       | 2,000 |                  2,000 |                  1 |             932.5 |        28.0 |
| end       | 5,000 |                  5,000 |                  1 |           2,880.4 |        27.2 |
| missing   |   100 |                    100 |                  0 |             705.4 |        79.1 |
| missing   |   500 |                    500 |                  0 |             242.3 |        22.3 |
| missing   | 1,000 |                  1,000 |                  0 |             488.9 |        22.4 |
| missing   | 2,000 |                  2,000 |                  0 |             987.8 |        17.4 |
| missing   | 5,000 |                  5,000 |                  0 |           3,031.8 |        16.3 |

The three individual trial times for every case are in the raw CSV.

### Hash table structure at each size

| Records | Capacity | Load factor | Resizes | Used buckets | Collisions | Longest chain |
| ------: | -------: | ----------: | ------: | -----------: | ---------: | ------------: |
|     100 |      191 |        0.52 |       4 |          100 |          0 |             1 |
|     500 |      767 |        0.65 |       6 |          500 |          0 |             1 |
|   1,000 |    1,535 |        0.65 |       7 |        1,000 |          0 |             1 |
|   2,000 |    3,071 |        0.65 |       8 |        2,000 |          0 |             1 |
|   5,000 |   12,287 |        0.41 |      10 |        5,000 |          0 |             1 |

### Chart

![Lookup time by input size](Milestone6_RetrievalChart.png)

## Part 7: Analysis

### Complexity

| Operation | Resizable array (sequential search) | Hash index (separate chaining) |
|---|---|---|
| Lookup, found | best Θ(1), average and worst Θ(n) | expected Θ(1 + α), worst Θ(n) |
| Lookup, missing | Θ(n) | expected Θ(1 + α), worst Θ(n) |
| Insert (`put`) | not applicable | Expected amortized Θ(1) with controlled load and resizing; worst case Θ(n) |
| Removal by ID | Θ(n) (find the record, then shift the array) | Expected Θ(1), worst Θ(n) |
| Full traversal | Θ(n) | Θ(n + capacity) |
| Resize | not applicable | Θ(n) each time, but rare because capacity roughly doubles |
| Space | Θ(n) for the array | Θ(n + capacity) on top of the array |

Here α is the load factor (records divided by buckets). The worst case Θ(n) happens when a chain holds a number of entries proportional to n. That includes the extreme case where every key lands in one bucket, but a smaller number of very long chains can also produce it. My forced-collision unit test builds the extreme case on a small scale. Removal from the hash index alone is expected Θ(1), but removal from the combined collection is still Θ(n) because the array must shift records to close the gap. A full traversal of the hash table visits every bucket as well as every entry, so it costs Θ(n + capacity), while the array only costs Θ(n).

In the collection, `add` used to scan the array to check for a duplicate ID, which made it Θ(n). With the index, the duplicate check is expected Θ(1), so `add` is amortized expected Θ(1). `findById` is expected Θ(1). `remove` is still Θ(n) because the array must shift records to close the gap, even though the index part is expected Θ(1).

### What the measurements show

- **The counts match the theory exactly.** Sequential search needed 1, n/2 + 1, n and n comparisons for beginning, middle, end and missing targets. The hash index needed 1 `equals` check for every found ID and 0 for a missing ID.
- **Time follows the counts for larger inputs.** At 5,000 records an end lookup took about 2,880.4 ns sequentially and 27.2 ns with the hash index. A missing lookup took 3,031.8 ns against 16.3 ns. Sequential time grows as the input grows, while hash time stays roughly flat.
- **The hash index is not always faster.** For the first record, sequential search was faster at every size (for example 9.6 ns against 16.4 ns at 5,000 records). The likely reason is that the hash lookup does extra work: it computes the hash code, picks the bucket and walks the chain, while sequential search only checks the first record. Hash was also slower for the middle record at 500 records (174.3 ns against 136.8 ns).
- **Small-input timings are unreliable.** The comparison counts were identical in both runs, but some timings at 100 to 2,000 records differed by more than a factor of two between the runs. For example, the hash lookup of the middle record at 500 records took 40.29 ns in the first run and 174.29 ns in the second, and the hash lookup of the end record at 100 records took 294.73 ns and then 33.11 ns. This looks like JVM warm-up and timing noise, so I do not draw conclusions from differences at these sizes. The large differences at 5,000 records (a factor of more than 100 for end and missing targets) were the same in both runs.
- **Missing keys cost 0 checks.** The missing ID fell into an empty bucket every time, so no `equals` check was needed. That is a feature of my test keys, not a guarantee for all data.

### Limitations

- **Best case for hashing.** The IDs are consecutive integers. Their hash codes are distinct and the capacity is larger than the number of records, so every record sat alone in its bucket: 0 collisions and a longest chain of 1 at every size. Real IDs, or other key types, could collide much more. This experiment does not measure that. Collisions are only tested in the unit tests.
- **Load factor stayed between 0.41 and 0.65,** below the 0.75 limit, so the experiment does not show the table near its fullest.
- **Timing noise.** Nanosecond timings depend on the JVM, the computer and what else is running. I used 3 trials per case, and the two runs differed at small sizes. Comparison counts are the more reliable evidence.
- **The timed hash lookup does extra work.** `lookupById` finds the record and then scans the same bucket a second time to count the `equals` checks. The comparison count reports one scan, but the measured hash time includes both scans, so the hash times are somewhat higher than a lookup that does not count would take. This adds overhead to the measured hash lookup, although the exact amount of overhead was not measured. The performance difference at 5,000 records remains substantial. Sequential search counts its comparisons during its single pass.
- **Small range.** I tested up to 5,000 records on one computer.

### Tradeoffs and recommendation

|                        | Benefit                                                                                  | Cost                                                                                      |
| ---------------------- | ---------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| Hash index             | Expected constant-time lookup and duplicate checking, much faster for larger collections | Extra memory (table plus chains), more code, and the table and array must be kept in step |
| Sequential search only | Simple, no extra memory, nothing to keep in sync                                         | Time grows with the number of records                                                     |

**Recommendation:** keep the hash index for lookup and duplicate checking by documentation ID, and keep the array as the authoritative data. The array still gives the stored order and is what the sorts work on. The hash table does not keep any order, so it cannot replace the array for ordered views. The IDs are `final`, so the keys cannot change while stored. For a very small collection the time difference is tiny (the slowest sequential lookup at 100 records took under a microsecond), so sequential search would also be acceptable there. The index matters most as the system grows.

## Synchronization

The array is the single source of truth. `DocumentationCollection` is the only class that changes the array and the index, and it changes them together.

- **add:** reject null and duplicate IDs, append to the array, then add to the index.
- **remove:** if the ID is not in the index, return false. If the record is PENDING review, throw `IllegalStateException` before changing anything. Otherwise shift the array, then remove from the index.
- **update:** the index holds the same `Documentation` objects as the array, not copies, and ratings are not part of the key, so a rating change is seen through both.
- **Consistency checked by tests:** `DocumentationIndexTest` includes a test that adds 300 records and removes the even IDs, then checks that the array and index agree. `testRemovePendingRecord` confirms the Milestone 4 rule still holds.