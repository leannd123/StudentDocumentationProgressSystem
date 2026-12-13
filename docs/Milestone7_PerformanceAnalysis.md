# Milestone 7 Performance Analysis

**Student Documentation & Progress System**
**Author:** LeAnn Johnson

This document covers Part 7 (tree performance investigation) and Part 8 (complexity and design analysis) for the `DocumentationTree`, a binary search tree ordered by documentation ID.

## Part 7: Tree Performance Investigation

### Method

`DocumentationTreeExperiment` builds the same records in a new `DocumentationTree` using three insertion orders and searches each tree for the same target IDs.

- **Input sizes:** 100, 500, 1,000, 2,000 and 5,000 records.
- **Input generation:** for each size n, the records have the even IDs 2, 4, ..., 2n. Ascending order inserts 2, 4, ..., 2n. Descending order inserts 2n, ..., 4, 2. Random order shuffles the same IDs with a Fisher-Yates shuffle from `java.util.Random` seeded with 42, so every run builds the same tree. Only the insertion order differs between the three trees.
- **Search conditions:** the same four target IDs in every order. Three are successful searches (the smallest ID, the middle ID and the largest ID) and one is an unsuccessful search for an odd ID in the middle of the range, which is never stored.
- **Measurements:** tree height (recorded for each search condition), nodes examined (counted once per search, because it does not change between runs) and elapsed time. Time was measured in 3 trials. Each search condition used 2,000 warm-up searches, followed by three trials of 10,000 searches each. Each trial recorded the average nanoseconds per search.
- **Checks:** each result was compared with the expected record (or with not found) before it was recorded, and each tree was checked for valid ordering and correct size.
- **Checksum:** A checksum is used to reduce the risk of the JVM optimizing away the measured operations. A checksum does not guarantee that all JVM optimizations are prevented.
- **Raw data:** `Milestone7_TreeResults.csv` holds all 60 rows with the three trials. `Milestone7_PerformanceOutput.txt` holds the console output of the same run.

### Results

**Tree height (edges)**

| Insertion order | n = 100 | n = 500 | n = 1,000 | n = 2,000 | n = 5,000 |
|---|---|---|---|---|---|
| ascending | 99 | 499 | 999 | 1999 | 4999 |
| descending | 99 | 499 | 999 | 1999 | 4999 |
| random | 13 | 18 | 26 | 23 | 25 |
| minimum possible (floor of log2 n) | 6 | 8 | 9 | 10 | 12 |

**Nodes examined by the search**

| Condition | Order | 100 | 500 | 1,000 | 2,000 | 5,000 |
|---|---|---|---|---|---|---|
| smallest | ascending | 1 | 1 | 1 | 1 | 1 |
| smallest | descending | 100 | 500 | 1,000 | 2,000 | 5,000 |
| smallest | random | 7 | 10 | 3 | 11 | 7 |
| middle | ascending | 51 | 251 | 501 | 1,001 | 2,501 |
| middle | descending | 50 | 250 | 500 | 1,000 | 2,500 |
| middle | random | 9 | 16 | 14 | 10 | 14 |
| largest | ascending | 100 | 500 | 1,000 | 2,000 | 5,000 |
| largest | descending | 1 | 1 | 1 | 1 | 1 |
| largest | random | 4 | 6 | 8 | 8 | 10 |
| missing | ascending | 52 | 252 | 502 | 1,002 | 2,502 |
| missing | descending | 50 | 250 | 500 | 1,000 | 2,500 |
| missing | random | 9 | 16 | 15 | 12 | 14 |

**Average time per search (nanoseconds, mean of 3 trials)**

| Condition | Order | 100 | 500 | 1,000 | 2,000 | 5,000 |
|---|---|---|---|---|---|---|
| smallest | ascending | 43.89 | 7.66 | 2.04 | 0.84 | 0.79 |
| smallest | descending | 274.22 | 2,350.30 | 5,873.70 | 20,415.27 | 47,476.42 |
| smallest | random | 19.13 | 16.81 | 2.80 | 19.25 | 10.34 |
| middle | ascending | 247.00 | 1,077.98 | 2,465.77 | 5,600.40 | 21,403.92 |
| middle | descending | 124.92 | 1,165.54 | 2,698.66 | 7,070.90 | 23,493.80 |
| middle | random | 22.03 | 42.15 | 28.64 | 19.24 | 28.64 |
| largest | ascending | 295.93 | 2,490.63 | 4,801.10 | 15,012.77 | 47,190.89 |
| largest | descending | 8.91 | 0.79 | 0.81 | 0.96 | 0.86 |
| largest | random | 14.36 | 12.58 | 11.48 | 13.37 | 17.07 |
| missing | ascending | 199.64 | 1,345.26 | 2,405.77 | 8,048.51 | 22,830.61 |
| missing | descending | 123.34 | 1,220.75 | 2,330.88 | 8,679.24 | 23,750.31 |
| missing | random | 21.35 | 59.68 | 35.27 | 31.96 | 31.47 |

The charts `Milestone7_TreeHeightChart.png` and `Milestone7_SearchPerformanceChart.png` show tree height and the number of nodes examined during an unsuccessful search against input size for the three insertion orders.

## Part 8: Complexity and Design Analysis

### A. Complexity analysis

In these tables, n is the number of records in the tree and h is the tree height in edges.

| Operation | Balanced or favorable case | Worst case | Explanation |
|---|---|---|---|
| Insert (`add`) | O(log n) | O(n) | Follows one path from the root to the empty position and attaches a leaf. The cost is the length of that path, which is at most h. |
| Search (`find`) | O(log n) | O(n) | Follows one path and examines at most h + 1 nodes. |
| Remove | O(log n) | O(n) | Searches one path, then a leaf or one-child node is bypassed in constant time. A two-child node also follows one path down its right subtree to the successor. The total is at most about h. |
| Traversal (all four) | O(n) | O(n) | Every node is visited once, whatever the shape. |
| Range retrieval | O(h + k) | O(n) | Skips subtrees that cannot hold an ID in the range, then visits the k records returned. |
| Height, size check, validation | O(n) | O(n) | Each visits every node. |

The favorable case applies only when the height stays close to log n. The tree does not balance itself, so the height depends on insertion order.

**Space.** The tree uses one node per record. Each node holds a reference to the record and two child references, so node storage is O(n), on top of the records themselves, which the array and the hash index already hold. `add` and `find` are iterative and use constant extra space. The traversals, `height`, `remove` and the validation methods are recursive, so their call-stack space is O(h): about log n in a balanced tree and up to n in a skewed one. Level order uses a queue whose size depends on the width of the tree instead.

### B. Empirical interpretation

**How insertion order affected height.** Ascending and descending insertion both produced a height of n - 1 at every size (99, 499, 999, 1,999 and 4,999), which means every node had one child and the tree was a chain. Random insertion produced heights of 13, 18, 26, 23 and 25. Those are much smaller, but they are about two to three times the minimum possible height for that many nodes (6, 8, 9, 10 and 12), so the random tree is reasonably short without being perfectly balanced. Each random height comes from one seeded shuffle, so I did not measure how much random heights vary from shuffle to shuffle.

**How height affected search.** The nodes-examined counts match the theory exactly. In the ascending tree the smallest ID took 1 node and the largest took n nodes (5,000 at the largest size). In the descending tree it was the reverse. The middle and missing searches took about n/2 nodes. In the random trees no search examined more than 16 nodes at any size. In the skewed trees the time followed the node count. The largest-ID search in the ascending tree took 295.93 ns at n = 100 and 47,190.89 ns at n = 5,000. In the random tree at n = 5,000 the same search took 17.07 ns.

**Best and worst conditions.** The best input condition was random insertion, with every search under 61 ns at every size. The worst were the searches that had to walk the whole chain: the largest ID in the ascending tree (47,190.89 ns at n = 5,000) and the smallest ID in the descending tree (47,476.42 ns). The fastest individual searches were the ones that found the root, such as the smallest ID in the ascending tree, because they examined one node.

**Theory versus results.** The counts matched the theory. The times matched it less exactly. From n = 500 to n = 5,000 the ascending largest-ID search examined 10 times as many nodes, but its time grew about 19 times (2,490.63 ns to 47,190.89 ns), so the time per node examined rose from about 5 ns to about 9 ns. I did not test why. A larger tree may use memory less efficiently, but I have no measurement that shows that.

**Anomalies and limitations.**
- The one-node searches at larger sizes are timed at under 1 ns per search (for example 0.79 ns for the smallest ID in the ascending tree at n = 5,000), and the same search took 43.89 ns at n = 100. A search that short is very sensitive to the JVM and to the timing loop, so I treat these times as unreliable and rely on the node counts for them.
- Trials of the same row sometimes differed a lot. For example, the descending smallest-ID search at n = 1,000 took 4,553.71, 5,038.07 and 8,029.33 ns in its three trials, and the ascending largest-ID search at n = 500 took 1,938.04 to 2,848.91 ns. Other programs on my computer and the JVM may both have played a part, but I did not isolate the cause.
- The results come from one computer and one run, so the timings show the pattern but are not exact values.
- Only successful and unsuccessful searches were timed. Insertion and removal time were not measured.

### C. Design comparison

The project now has three structures that hold the same records.

| Consideration | Array (sequential) | Hash index (Milestone 6) | ID tree (Milestone 7) |
|---|---|---|---|
| Find by ID | O(n) | Expected O(1), worst O(n) | O(h): O(log n) if balanced, O(n) if skewed |
| Ordered output by ID | Needs a sort first | Requires collecting and sorting entries | Inorder traversal, O(n), no sort |
| Lowest and highest ID | O(n) scan | Requires scanning entries | O(h) |
| ID range | O(n) scan | Requires scanning entries | O(h + k) |
| Insert | O(1) amortized | Expected O(1) amortized | O(h) |
| Remove | O(n), the array shifts | Expected O(1) on the index alone | O(h) |
| Extra memory | The array itself | A table of buckets plus an entry per record | Two child references per record |
| Needs balancing | No | Resizing keeps chains short | Yes, or a bad insertion order gives O(n) |

My Milestone 6 results at 5,000 records, from a different program, were: hash lookups of about 16 to 27 ns for found IDs and about 16 ns for a missing ID, against 1,663 to 3,032 ns for sequential search of the middle, last and missing IDs. In this milestone the random tree took about 10 to 31 ns at 5,000 records, which is in the same range as the hash index. I would not call that a direct comparison: the two experiments are different programs, and the Milestone 6 timing included building a result object. The results suggest that a tree with a short height can achieve search times comparable to the hash index at this size, while a skewed tree is substantially slower.

**Synchronization cost.** Every add and remove now updates three structures. The array and index were already updated by `DocumentationCollection`. The tree adds one more insertion and one more removal there. Because the array's remove is already O(n), the tree does not change the overall cost of a removal. The tree holds references to the same `Documentation` objects, so a rating change is seen in all three without extra work. The ID is `final`, so a stored key cannot change and break the tree's ordering.

**An important limit in my own project.** Documentation IDs in my system are assigned in increasing order (1001, 1002, 1003, ...). That is exactly the ascending input in my experiment. If the real application keeps adding records with increasing IDs, the ID tree will become a chain, with height n - 1 and O(n) operations, even though its ordering is correct. The experiment shows the cost: 47,190.89 ns for the last record at 5,000 records.

### D. Project recommendation

I recommend keeping the ID tree as a **supplement**, limited to the features that the other structures cannot provide: records in ID order without sorting, the lowest and highest ID, and ID range retrieval. It should not replace the hash index for finding one record by ID, because the hash index has expected constant time and does not depend on insertion order. It should not replace the array, which keeps the stored order and is the authoritative copy.

Because my IDs arrive in ascending order, the tree should not be treated as logarithmic in this project. If the collection grows, I would replace it with a self-balancing tree (such as an AVL tree or a red-black tree), which keeps the height logarithmic whatever the insertion order. For the current small collection it is acceptable, and the evidence above shows when it would stop being acceptable.
