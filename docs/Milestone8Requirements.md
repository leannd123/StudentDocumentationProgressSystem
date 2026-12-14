# Milestone 8 Requirements Update

**Student Documentation & Progress System**

## Previous Milestone Feedback

| Milestone | Score | Notes |
| --- | --- | --- |
| 1 | 30/30 | No revisions required. |
| 2 | 30/30 | No revisions required. |
| 3 | 24/30 | Full credit was not earned for Baseline Algorithm and Java Implementation (0/6). |
| 4 | 30/30 | No revisions required. |
| 5 | Not yet graded | No feedback has been received yet. |
| 6 | Not yet graded | No feedback has been received yet. |
| 7 | Not yet graded | No feedback has been received yet. |

**Revision made after the Milestone 3 score (done in Milestone 5):**

- Repository organization: the current `Documentation.java` and `ReviewStatus.java` were stored outside `src/`, and `src/` held an outdated copy of `Documentation.java`. The outdated copy was removed and both current files were moved into `src/`, so all source files are in one place. The instructor did not say that this was the reason for the lost points in Milestone 3, so this is listed as a correction that was made and not as a confirmed cause.

**Revisions made for Milestone 8:**

- No new written feedback has been received since Milestone 5, so no revision was made in response to new comments.
- The earlier instruction to correct unstable keys, inconsistent comparisons and incorrect equality rules was checked again for the priority ordering. The heap does not store `Documentation` objects directly in order. It stores `ReviewEntry` objects, which are immutable and hold the rating the record had when it was queued. A rating that changes after queuing therefore cannot move an entry into the wrong place inside the heap. The priority rule ends with the documentation ID, which is unique, so two different entries are never equal under the comparison.
- Existing behavior was kept. The Milestone 4 FIFO review queue and `DocumentationCollection` were not changed. The rule that a PENDING record cannot be removed from the collection still holds and also protects the priority queue.
- All earlier tests still pass with the priority queue added (86 earlier tests plus 14 new ones, 100 in total).

## Functional Requirements

FR-10 is new in this milestone and is implemented and tested. The other requirements are unchanged from Milestone 7.

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| FR-01 | Manage Student Records | Partially Implemented | Student information can be created, validated, updated, and searched by ID. A complete student management collection is still needed. |
| FR-02 | Add Student Documentation | Implemented | Documentation records include a student, date, content area, skill, notes, rating, and optional media reference. Duplicate documentation IDs are rejected. |
| FR-03 | Search Documentation | Implemented for ID | Documentation can be located by documentation ID using sequential search and binary search. Searching by student name, content area, and skill is still planned. |
| FR-04 | Sort Documentation | Implemented | Documentation can be ordered by rating (highest first), then by documentation ID, using insertion sort and merge sort. |
| FR-05 | Track Student Progress | Partially Implemented | Ratings can be updated and an overall average rating can be calculated. Individual progress tracking across date ranges is still planned. |
| FR-06 | Organize Content Areas and Skills | Partially Implemented | Content areas and skills are represented in documentation records. Additional organization features are planned. |
| FR-07 | Manage Documentation Review Workflow | Implemented | Documentation records can be submitted, inspected, and reviewed in FIFO order. Review statuses are tracked, duplicate submissions are rejected, and pending records cannot be removed from the collection. Unchanged in Milestone 8. |
| FR-08 | Retrieve Documentation by ID Using a Key-Based Structure | Implemented in Milestone 6 | A hash index maps each documentation ID to its record. |
| FR-09 | Tree-Based Ordered Retrieval | Implemented in Milestone 7 | A custom binary search tree ordered by documentation ID supplies records in ascending ID order, the lowest and highest ID, and ID ranges. |
| FR-10 | Priority Review Scheduling | Implemented in Milestone 8 | A custom binary min-heap reviews the record with the lowest rating first. Equal ratings are ordered by submission order, then by documentation ID (see below). |

## FR-10: Priority Review Scheduling

**Requirement:** The application shall allow documentation records to be submitted for priority review, and shall always make the record with the highest priority the next one to be inspected or reviewed. The priority is the lowest rating first (the weakest skill is reviewed first). The application shall support submission, inspecting the next record without removing it, processing the next record, changing the rating of a queued record, listing the waiting records in priority order, and checking that the queue agrees with the collection.

| Question | Answer |
| --- | --- |
| Purpose | Review documentation with the lowest ratings before documentation with higher ratings, instead of strictly in arrival order |
| Data structure | A custom array-based binary min-heap (`BinaryHeap<E>`). Java's `PriorityQueue` is not used. |
| Priority rule | Lowest rating first. If ratings are equal, the record submitted to the priority queue earlier. If both are equal, the lower documentation ID. |
| Operations | Submit, inspect next, process next, change rating, list in priority order, size, empty check, consistency check |
| Relationship to Milestone 4 | Supplements the FIFO review queue. A record is submitted to one queue or the other. |
| Synchronization | The collection owns the records and their review status. The heap holds entries that refer to the same `Documentation` objects, not copies. |
| Validation | A missing ID, a record already PENDING, and a record already REVIEWED are rejected. Ratings must be 1 to 10. |
| Status | Implemented in Milestone 8 |
| Testing | 14 new tests; 100 tests pass in total (86 from earlier milestones) |
| Project data stored in the heap | `ReviewEntry` objects, each holding a reference to a `Documentation` record, the rating at the time of queuing, and a submission number |
| Priority key | Rating (lowest first), then submission number, then documentation ID |
| Can the priority change? | The rating of a record can change. The entry in the heap cannot change, so a changed rating is handled by removing the old entry and adding a new one (see Priority changes). |
| Insertion behavior | The entry is added at the end of the heap array and moved up while it has higher priority than its parent. |
| Inspection behavior | `peek` returns the root of the heap without removing it. Time Θ(1). |
| Removal behavior | The root is removed, the last entry takes its place and is moved down while a child has higher priority. |
| Duplicate handling | A record cannot be queued twice. Once it is PENDING a second submission throws `IllegalStateException`. |
| Empty-queue behavior | `BinaryHeap.peek` and `removeRoot` return `null`. `PriorityReviewService.peekNext` and `processNext` throw `NoSuchElementException`, the same exception type the Milestone 4 review service uses. |
| Invalid input | A null heap element or comparator throws `NullPointerException`. A `ReviewEntry` with a null record or a negative submission number throws `IllegalArgumentException`. A missing documentation ID throws `IllegalArgumentException("Documentation not found")`. |
| How it supports the application | Records with the weakest ratings are reviewed first, and the next record is found without scanning or sorting the queue. |
| How it is verified | `BinaryHeapTest` (6 tests), `ReviewEntryTest` (1 test), `PriorityReviewServiceTest` (7 tests), the Milestone 8 section of the application output, and `PriorityReviewExperiment` with `Milestone8_PriorityResults.csv`. |

## Structure Selection and Priority Design

### Why a binary heap

The review workflow needs the best record next, many times. It does not need the whole queue in sorted order, so keeping the entire queue sorted would do unnecessary work.

| Option | Fits the requirement? | Decision |
| --- | --- | --- |
| FIFO queue (Milestone 4) | Θ(1) operations, but only arrival order, so it cannot put low ratings first | Kept for arrival-order review |
| Unsorted list with a scan | Insert is amortized Θ(1), but finding the next record is Θ(n) every time | Used only as the comparison in the experiment |
| Sorted array or list | Next record is Θ(1) but each insertion shifts Θ(n) records | Not used |
| Binary search tree (Milestone 7) | Could give the minimum, but it can become a chain and is built for ordered lookup, not for repeatedly removing the best record | Not used for this purpose |
| Binary heap | Θ(1) inspect, amortized O(log n) add, O(log n) remove, stored in one array | **Chosen** |

### Heap shape and array positions

The heap is a complete binary tree stored in an `ArrayList` (zero-based):

| Relationship | Index formula |
| --- | --- |
| Parent of index i | (i - 1) / 2 |
| Left child of i | 2i + 1 |
| Right child of i | 2i + 2 |

It is a min-heap: the entry that comes first under the priority rule is always at index 0. Siblings are not ordered relative to each other, so the array is not in sorted order.

### Priority rule and ties

| Decision | Choice |
| --- | --- |
| Primary key | `rating`, lower first |
| First tie-breaker | `sequenceNumber`: the order records were submitted to the priority queue, lower first |
| Final tie-breaker | `documentationId`, lower first. It is unique, so no two entries compare as equal. |
| Why not use dates | Dates are stored as plain text in the current model, so comparing them would need parsing and new validation. Rating and submission order use data the project already has. |
| Comparison | `Comparator<ReviewEntry>` (`ReviewEntry.PRIORITY_ORDER`). The heap uses strict `<` on the comparison result. |

### Heap invariants

These must stay true after every operation, not only at the end of a demonstration.

| Invariant | How it is checked |
| --- | --- |
| Shape: the entries fill the array from index 0 with no gaps, so the tree is complete | The array is an `ArrayList`; size equals the number of entries |
| Heap order: no entry has higher priority than its parent | `isValidHeap()` in the tests, which checks every parent and child pair |
| The root is the highest-priority entry | `peek` returns index 0; tests compare with the expected order |
| Entries do not change while stored | `ReviewEntry` is an immutable record, and `snapshot()` returns an unmodifiable copy |
| Stored heap entries refer to distinct, pending collection records with matching ratings | `PriorityReviewService.isConsistent()` checks stored entries, but does not independently detect missing pending priority records. |

### Components

| Class | Role |
| --- | --- |
| `BinaryHeap<E>` | The heap: `add`, `peek`, `removeRoot`, `removeFirstMatch`, `size`, `isEmpty`, `clear`, `snapshot`, `isValidHeap`. Upward and downward reheapification are private iterative methods. |
| `ReviewEntry` | Immutable record of a `Documentation` reference, a rating and a submission number, plus `PRIORITY_ORDER` |
| `PriorityReviewService` | Submission, inspection, processing, rating changes, listing and consistency check for the priority queue. It owns a heap by composition. |
| `PriorityReviewExperiment` | The performance experiment (heap versus unsorted list) |
| `StudentDocumentationApp` | Updated to print "Current Stage: Milestone 8" and to run the priority review demonstration |

## Operations and Complexity

n is the number of entries waiting in the priority queue.

| Operation | Method | Time | Extra space |
| --- | --- | --- | --- |
| Submit a record | `submitForPriorityReview` | Expected amortized O(log n); O(n) heap resize | Θ(1) excluding resizing |
| Inspect the next record | `peekNext` | Θ(1) | Θ(1) |
| Process the next record | `processNext` | O(log n) | Θ(1) |
| Change a queued record's rating | `updateRating` | O(n) (scan to find the entry, then O(log n)) | Θ(1) |
| List in priority order | `pendingInPriorityOrder`, `displayPending` | O(n log n) (sorts a copy) | Θ(n) |
| Check the queue against the collection | `isConsistent` | Expected O(n) | Θ(n) |
| Process all n records | repeated `processNext` | O(n log n) | Θ(1) |

The heap stores Θ(n) references when capacity is proportional to size. It does not copy the records. An individual insertion that resizes the backing array takes O(n) time and may require O(n) temporary space.

## Review Processing and Status

| Step | Result |
| --- | --- |
| Submit | The record is found in the collection and checked. An entry holding its current rating and the next submission number is added to the heap. The record's status becomes PENDING. |
| Inspect | The record of the root entry is returned. Nothing is removed and the status does not change. |
| Process | The root entry is removed and `completeReview()` is called on its record. The status becomes REVIEWED. The record stays in the collection. |
| Submit again | A PENDING or REVIEWED record is rejected with `IllegalStateException`. |
| Both queues | A record waiting in the FIFO queue is PENDING, so it cannot also be submitted to the priority queue, and the other way round. |

## Priority Changes and Synchronization

The collection owns the records and their review status. The heap holds entries that refer to the same `Documentation` objects.

| Operation | What happens |
| --- | --- |
| Change a rating | `PriorityReviewService.updateRating` validates the new rating through the collection (an invalid rating throws and nothing changes). If the record is queued, the old entry is removed with `removeFirstMatch`, and a new entry with the new rating and the **original** submission number is added. The record keeps its place among records with the same rating. |
| Remove a record from the collection | A PENDING record cannot be removed (`IllegalStateException`, checked before anything changes), so the queue never refers to a removed record. After the record is processed it may be removed. |
| Record not queued | `updateRating` only changes the rating. |
| Missing ID | `updateRating` returns `false`. |
| Consistency check | `isConsistent()` returns true only if the heap property holds, every entry's record is in the collection and PENDING, no record appears twice, and each entry's rating equals its record's current rating. |

## Fairness and Starvation

Records with low ratings are reviewed first. Among records with the same rating, the order is first come, first served. Under this rule, a record with a high rating can wait for as long as lower-rated records keep being submitted. This is called starvation. Aging (raising a waiting record's priority over time) is not implemented, so the risk is documented and not removed. The FIFO queue cannot starve a record, because every record eventually reaches the front.

## Shared Rules

- Existing behavior is kept: the stored order, the FIFO review queue, the PENDING removal rule, the hash index, the tree, and the search and sort methods are unchanged.
- The heap and service code is separate from the console interface and returns values and lists rather than only printing.
- `snapshot()` and `pendingInPriorityOrder()` return new lists, so the caller cannot change the heap through them.

## Traceability

| Requirement | Structure or algorithm | Data used | Input | Expected output | Verification |
| --- | --- | --- | --- | --- | --- |
| FR-10 | Heap insertion and upward reheapification | Integers | Ascending, descending and random insertion | Heap property after every add, size correct | `BinaryHeapTest` |
| FR-10 | Heap removal and downward reheapification | Integers | Seven values | Removed in comparator order, size falls by one | `BinaryHeapTest` |
| FR-10 | Empty and invalid input | Empty heap, null | `peek`, `removeRoot`, null element | `null` results, `NullPointerException` | `BinaryHeapTest` |
| FR-10 | Arbitrary removal | Heap of seven integers | A value in the middle, the root, a missing value | Exact array contents, heap property kept | `BinaryHeapTest` |
| FR-10 | Priority rule | `ReviewEntry` | Pairs differing in rating, submission order, ID | Correct comparison result | `ReviewEntryTest` |
| FR-10 | Processing order with ties | Seven records | Ratings 5, 3, 8, 3, 1, 5, 9 submitted in a fixed order | IDs processed in the exact documented order | `PriorityReviewServiceTest` |
| FR-07, FR-10 | Status and submission rules | Collection and both queues | Valid, duplicate, missing, PENDING and REVIEWED records | Correct status or exception | `PriorityReviewServiceTest` |
| FR-10 | Priority change | Three queued records | New ratings, invalid rating, missing ID | Reordered, submission order kept, nothing changed on error | `PriorityReviewServiceTest` |
| FR-07, FR-10 | Synchronization | Collection, hash index, tree, heap | Remove pending record, direct collection update | Removal refused, structures agree, stale entry detected | `PriorityReviewServiceTest` |
| FR-10 | Heap compared with unsorted list | Same records in both | Five sizes, three trials | Same removal order, measured times | `PriorityReviewExperiment`, `Milestone8_PriorityResults.csv`, `docs/Milestone8_PerformanceAnalysis.md` |

All 100 tests pass: the 86 tests from earlier milestones and 14 new ones.

## Quality Requirements Affected

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| QR-01 | Data Validation | Partially Implemented | The priority queue rejects missing IDs, duplicate submissions, reviewed records, invalid ratings, and null or negative entry data. |
| QR-02 | Performance | In Progress | The heap is compared with an unsorted list at five sizes with three trials each. |
| QR-03 | Privacy | Implemented | Fictional student information is used for testing and demonstrations. |
| QR-04 | Java Compatibility and Maintainability | In Progress | The project uses Java 21, BlueJ, separate classes, encapsulation, Javadocs, and automated tests. |

## Current Limitations

- Rating changes for records awaiting priority review must go through `PriorityReviewService.updateRating()`. Updating the rating directly through `DocumentationCollection` can leave a stale priority entry. `isConsistent()` detects this and a test covers it. The design was not changed to prevent it.
- A record waiting for review cannot be withdrawn, because there is no way to set its status back to NOT_SUBMITTED. It leaves the queue only by being processed.
- Changing the rating of a queued record is O(n), because the heap cannot locate an arbitrary entry without scanning.
- Starvation is possible for records with high ratings, and there is no aging.
- The priority rule uses the rating only. Review date, student or content area are not part of it.
- Ratings are whole numbers from 1 to 10, so many records tie on the main key, and the submission order decides most comparisons.
- The experiment ran the heap before the unsorted list in every trial, so the JVM may have been warmer for the second measurement. Only 100 to 5,000 records, three trials per size and one computer were used.
- The heap is not stable by itself. Equal-priority order depends on the submission number in the comparison, not on the heap.
- The application stores data in memory only.
