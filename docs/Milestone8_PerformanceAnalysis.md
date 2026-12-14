# Milestone 8 Performance Analysis: Priority Review Queue

**Project:** Student Documentation & Progress System
**Author:** LeAnn Johnson
**Course:** CSC 223 Data Structures and Analysis of Algorithms

This analysis compares the binary-heap priority review queue with an unsorted list that finds the next record by scanning. It also compares the heap with the first-in, first-out (FIFO) review queue from Milestone 4.

**Priority rule (both structures):** lowest rating first; if ratings are equal, the record submitted earlier; if both are equal, the lower documentation ID.

![Priority Review Performance Comparison](Milestone8_PriorityChart.png)

*Figure 1. Average workload time (insert all, inspect 1,000 times, remove all in priority order) for 100 to 5,000 records. Values are the averages of three trials from the second experiment run.*

---

## 1. Time and space complexity

n is the number of records waiting for priority review.

| Operation | Binary heap | Unsorted list (scan) | FIFO queue (Milestone 4) |
|---|---|---|---|
| Add one record | O(log n) | Θ(1) amortized | Θ(1) |
| Inspect next record | Θ(1) | Θ(n) | Θ(1) |
| Remove next record | O(log n) | Θ(n) | Θ(1) |
| Insert n, then remove all n | O(n log n) | Θ(n²) | Θ(n) |
| Change a queued record's rating | O(n) | Θ(n) | not supported (order is arrival order) |
| Check the heap property (`isValidHeap`) | Θ(n) | not applicable | not applicable |

- **Heap add and remove:** a record moves along one root-to-leaf path. A complete binary tree with n nodes has height about log₂ n, so each add or remove does at most about log₂ n swaps.
- **Rating change:** the heap does not say where an arbitrary entry is, so `removeFirstMatch` scans for it (O(n)). Removing it and reinserting the new entry then costs O(log n), so the scan dominates.
- **Space:** all three structures store Θ(n) references. The heap and the list each hold one `ReviewEntry` per queued record, and each entry refers to the same `Documentation` object that the collection holds (not a copy). The FIFO queue holds one linked node per record. `pendingInPriorityOrder` and `displayPending` sort a copy of the heap, which takes O(n log n) time and Θ(n) extra space; the queue itself is not changed. `isConsistent` uses a set of seen IDs, so it takes Θ(n) time and space.

---

## 2. Actual experimental results

Every trial used the same records for both structures and checked that both removed them in the same order (`same_order` was `true` in all 30 rows). Averages below are of three trials per size, from the second run (`priority_review_results.csv`). "Workload" is insert all + 1,000 inspections + remove all.

| Records | Binary heap (ms) | Unsorted list (ms) | List ÷ heap |
|---:|---:|---:|---:|
| 100 | 0.1123 | 0.7771 | 6.9 |
| 500 | 0.3732 | 4.5196 | 12.1 |
| 1,000 | 0.5175 | 10.7533 | 20.8 |
| 2,000 | 0.8945 | 28.9389 | 32.4 |
| 5,000 | 2.4782 | 153.0723 | 61.8 |

The same averages split by operation (ms; "inspect" is the total for 1,000 inspections):

| Records | Heap insert | List insert | Heap inspect | List inspect | Heap remove all | List remove all |
|---:|---:|---:|---:|---:|---:|---:|
| 100 | 0.0250 | 0.0063 | 0.0447 | 0.7113 | 0.0426 | 0.0594 |
| 500 | 0.0832 | 0.0266 | 0.0497 | 3.5324 | 0.2403 | 0.9605 |
| 1,000 | 0.1007 | 0.0484 | 0.0352 | 7.0555 | 0.3817 | 3.6495 |
| 2,000 | 0.1745 | 0.0933 | 0.0352 | 14.7340 | 0.6848 | 14.1116 |
| 5,000 | 0.4251 | 0.2738 | 0.0389 | 44.3441 | 2.0142 | 108.4544 |

What the numbers show:

- **The gap grows with size.** The list took 6.9 times as long as the heap at 100 records and 61.8 times as long at 5,000. When the number of records grew 50 times (100 to 5,000), the heap workload grew about 22 times and the list workload about 197 times.
- **Inspection is flat for the heap and linear for the list.** 1,000 heap inspections took about 0.04 ms at every size (roughly 40 ns each). The list's cost rose from 0.71 ms to 44.34 ms because every inspection scans all records.
- **Removal shows the biggest difference.** At 5,000 records, removing everything took 2.01 ms with the heap and 108.45 ms with the list (about 54 times longer). From 100 to 5,000 records the list's removal time grew about 1,826 times, which is close to the 2,500 times that Θ(n²) predicts; the heap's grew about 47 times, below the roughly 90 times that n log n would predict, probably because the smallest size includes fixed JVM overhead.
- **The list inserts faster.** Appending to the list took 0.27 ms at 5,000 records against 0.43 ms for the heap, because the heap does extra work to keep its order. This cost is small next to what the list pays later when it has to find the next record.

---

## 3. Heap versus unsorted list

Both structures give the same results; they differ in when they do the ordering work. The list does no work on insert and pays on every inspection and removal. The heap does a little work on every insert and gets inspection for free and removal cheap. In this workload, which does many inspections and removes every record, the heap won at every size tested. At 100 records both finished in under 1 ms, so for a very small queue the list would also be acceptable. The advantage matters as the queue grows.

---

## 4. Heap versus the FIFO queue

The FIFO queue (a linked queue with head and tail references) does add, remove and inspect in Θ(1), which is faster than the heap's O(log n) add and remove. It is faster because it does not have to decide anything: the next record is always the oldest one. It cannot reorder records by rating, which is the reason the heap was added. The two queues also do different jobs:

| | FIFO queue | Priority (heap) queue |
|---|---|---|
| Next record | Oldest submitted | Lowest rating, then oldest |
| Add / remove | Θ(1) | O(log n) |
| Fairness | Strict arrival order | Fair within a rating; lower ratings go first |
| Starvation possible | No | Yes (see section 6) |

The heap supplements the FIFO queue; it does not replace it. A record is submitted to one queue or the other. Its PENDING status blocks a second submission, so a record cannot be in both.

---

## 5. Priority updates and synchronization

- **Entries are immutable.** A `ReviewEntry` keeps the rating the record had when it was queued. Because the ordering fields cannot change, an entry stored in the heap can never end up in the wrong place.
- **Changing a rating:** `PriorityReviewService.updateRating` validates the new rating through the collection, removes the old entry (`removeFirstMatch`), and adds a new entry with the new rating and the **original** submission number. The record keeps its place among records with the same rating. This costs O(n).
- **One structure holds the records.** The collection owns the records and their review status. The heap holds entries that refer to the same objects. Processing a record calls `completeReview` on that same object, so the collection sees the change immediately. A PENDING record cannot be removed from the collection, which protects the queue from pointing at a deleted record.
- **Limitation:** rating changes for records awaiting priority review must go through `PriorityReviewService.updateRating()`. Updating the rating directly through the collection can leave a stale priority entry. `isConsistent()` detects this, and a test checks it (`pendingPriorityRecordCannotBeRemovedAndTheStructuresStayInStep`). The design was not changed to prevent it.
- **Limitation:** a record waiting for review cannot be withdrawn, because there is no way to set its status back to NOT_SUBMITTED. It leaves the queue only by being processed.

---

## 6. Fairness and starvation

The rule favors the weakest skills: a record with a low rating is reviewed before one with a high rating. Within the same rating it is first come, first served, so equal records are treated equally.

Starvation is possible. While lower-rated records keep being submitted, a record with a high rating, such as 9, can wait indefinitely. The FIFO queue cannot do this, because every record eventually reaches the front. This implementation has no aging (raising a waiting record's priority over time), so the risk is documented, not removed. In the current console project records are submitted and processed in short demonstration runs, so the risk does not show up; a continuously running system would need aging or a limit on how long a record can wait.

Ratings are only whole numbers from 1 to 10, so ties are very common (the experiment used random ratings, giving about n/10 records per rating). The submission number is what keeps the order fully determined, and the documentation ID is used only if both are equal.

---

## 7. Final project recommendation

Keep the FIFO queue for arrival-order review, and use the heap-based priority queue when records should be reviewed by rating. The heap's cost grows slowly (2.48 ms for the whole 5,000-record workload), while the unsorted list grew to 153.07 ms, so the heap is the structure that still works if the system grows. For the small queues in the current demonstration, either structure would work; the choice of the heap is about growth, not about the demo.

Conditions on the recommendation:

1. Rating changes for queued records go through `PriorityReviewService.updateRating()` and cost O(n); this is acceptable if rating changes for queued records stay much rarer than submissions and reviews (an assumption, not something measured).
2. Aging would be needed before the priority queue ran unattended for long periods.
3. If the data model ever needed frequent priority changes, a structure that tracks each entry's position would be a better fit than a scan.

---

## 8. Measurement limitations

- **Fixed execution order.** In every trial the heap was measured before the unsorted list. The JVM may be warmer when the list runs, and caching and memory effects may differ, so small timing differences should be read cautiously. A warm-up run (discarded) and three trials per size reduce this effect but do not remove it. The conclusion does not rest on small differences: the gap is 6.9 times at 100 records and 61.8 times at 5,000, and it widens steadily.
- **Run-to-run variation.** The experiment was run twice. The results had the same order and the same checksums, but the times differed. For example, the heap's three 5,000-record workload times were 2.16, 2.36 and 4.43 ms in the first run and 2.20, 2.47 and 2.77 ms in the second. The list's were 125.5, 154.3 and 148.6 ms in the first run and 147.0, 161.6 and 150.6 ms in the second. The charted averages are from the second run.
- **Few trials and one machine.** Three trials per size on one computer, using `System.nanoTime()`. Garbage collection or other programs running at the same time can affect individual trials.
- **Workload choice.** The "workload" includes 1,000 repeated inspections, an arbitrary number chosen for the experiment. It makes the list look worse than a workload with fewer inspections would; the removal column, which does not depend on that number, still shows 108.45 ms against 2.01 ms at 5,000 records.
- **Data.** Ratings were random values from 1 to 10, so there were many ties. Already sorted or reverse-sorted ratings were not tested. The list removal swaps the last element into the gap so that removal does not also shift the list; this favors the list slightly.
- **Checksum.** A checksum is used to reduce the risk of the JVM optimizing away the measured operations. A checksum does not guarantee that all JVM optimizations are prevented.
- **Sizes.** Only 100 to 5,000 records were tested, so the results do not show how the structures behave at much larger sizes.
