# Student Documentation & Progress System

## Project Description

This Java application helps educators organize student documentation and track student progress over time.

## Problem

Educators have to keep track of a lot of student documentation over time. This can make it difficult to keep observations organized and review a student's progress when it is time to rate their skills. This system keeps that information organized in one place.

## Intended Users

This project is intended for teachers and other educators who document and assess student learning and development.

## Current Development Status

**Milestone 7: Trees and Binary Search Trees**

- Milestone 1 was completed with a grade of 30/30 and no required revisions.
- Milestone 2 added requirements, a sequential search algorithm for finding students by ID, eight JUnit 5 tests, a complexity analysis, and a performance measurement plan.
- Milestone 3 added domain model classes, a resizable array collection for documentation records, a class diagram, a console demonstration, and additional automated tests.
- Milestone 4 added a Documentation Review Queue: a custom linked FIFO queue, review statuses, a review service, application integration, and twelve new automated tests.
- Milestone 5 adds sequential and binary search of documentation records by ID, insertion sort and merge sort of documentation records, application integration, twelve new automated tests, and a performance experiment with charts and analysis.
- Milestone 6 adds a hash index (a custom separate-chaining hash table) that retrieves documentation records by ID, a retrieval experiment that compares sequential search with the hash index, fourteen new automated tests, and analysis of the results.
- Milestone 7 adds a custom binary search tree ordered by documentation ID, so records can be listed in ID order, and the lowest ID, highest ID and an ID range can be found, without sorting the array. It also adds four traversals, integration with the collection, fourteen new automated tests, a tree-shape experiment, and analysis of the results.
- All 86 automated tests pass.

## Development Environment

- Java 21
- BlueJ 6.0.0
- JUnit 5
- GitHub

## Project Structure

- `src/`: Java source code for the application and the performance experiment.
- `test/`: Automated JUnit 5 tests.
- `docs/`: Requirements, algorithm documentation, testing documentation, complexity analysis, performance results, class diagram, design rationale, and Milestone 3, 4, 5, 6 and 7 documentation.
- `results/`: Raw and summary results of the Milestone 5, Milestone 6 and Milestone 7 experiments (CSV files).
- `README.md`: Project overview and development progress.

## Current Java Classes

### Domain Model

- `Student.java`: Stores a student's ID, name, age, school, and class name. Validates required student information.
- `ContentArea.java`: Stores a learning area's ID, name, and description, such as Mathematics.
- `Documentation.java`: Stores an observation record containing an ID, student, content area, date, skill, notes, rating from 1 to 10, an optional media reference, and a review status. A new record starts as NOT_SUBMITTED.
- `ReviewStatus.java`: Enum with the three review states NOT_SUBMITTED, PENDING, and REVIEWED.

### Data Storage

- `DocumentationCollection.java`: Stores documentation records in order using a resizable array and keeps a hash index and a binary search tree of the same records by documentation ID. A record that is PENDING review cannot be removed.

### Workflow

- `DocumentationQueue.java`: Custom singly linked first-in, first-out queue of documentation records.
- `DocumentationReviewService.java`: Connects the collection to the queue. Submits records for review, processes the oldest pending record, and keeps statuses consistent.

### Searching and Sorting (Milestone 5)

- `DocumentationSearch.java`: Sequential search on the stored collection and binary search on an array sorted by documentation ID. Also checks that an array is sorted by ID before a binary search, and copies the collection into an array.
- `DocumentationSearchResult.java`: Record holding the matching documentation record (or null) and the number of comparisons.
- `DocumentationSorter.java`: Insertion sort and merge sort. Each sorts a copy, so the stored collection is never changed. Both are stable.
- `DocumentationSortResult.java`: Record holding the sorted array, comparisons, moves, and maximum recursion depth.
- `DocumentationOrderings.java`: The two ordering rules: documentation ID ascending, and rating highest first with the lower ID first when ratings are equal.
- `DocumentationPerformanceExperiment.java`: Runs the search and sort experiment and writes the results to CSV files.

### Hash Index (Milestone 6)

- `SimpleMap.java`: Interface for a small map (size, isEmpty, containsKey, get, put, remove, clear). Null keys are not allowed and null values are allowed.
- `ChainedHashMap.java`: Generic hash table with separate chaining and resizing. It also reports its structure: capacity, load factor, resize count, used buckets, collisions, longest chain, and the number of `equals` checks for a key.
- `DocumentationIndex.java`: Wraps a `ChainedHashMap<Integer, Documentation>` and indexes records by documentation ID.
- `DocumentationIndexStatistics.java`: Record holding a snapshot of the index structure.
- `DocumentationLookupExperiment.java`: Runs the retrieval experiment and writes the results to CSV files.

### Binary Search Tree (Milestone 7)

- `DocumentationTree.java`: Custom binary search tree of `Documentation` records ordered by documentation ID. It supports insertion, retrieval, removal, minimum, maximum, range retrieval, height, node count, and preorder, inorder, postorder and level-order traversals. It also has checks that the tree is a valid binary search tree and that its size is correct (used by the tests). The node class is private.
- `DocumentationTreeExperiment.java`: Runs the tree-shape experiment and writes the results to a CSV file.

### Algorithm and Application

- `StudentSearch.java`: Searches an array of students by ID using the sequential search algorithm from Milestone 2.
- `StudentDocumentationApp.java`: Console application that demonstrates the classes, the collection operations, the review workflow, searching and sorting, and hash-based retrieval by documentation ID, and tree-based ordered retrieval working together.

### Tests

- `StudentSearchTest.java`: Eight tests for sequential search of students.
- `DomainModelTest.java`: Seventeen tests for Student, ContentArea, Documentation, and basic collection behavior.
- `DocumentationCollectionTest.java`: Nine tests for collection operations.
- `DocumentationQueueTest.java`: Seven tests for the review queue.
- `DocumentationReviewServiceTest.java`: Five tests for the review workflow.
- `DocumentationSearchTest.java`: Six tests for sequential and binary search of documentation records.
- `DocumentationSorterTest.java`: Six tests for insertion sort and merge sort.
- `ChainedHashMapTest.java`: Eight tests for the hash table, including forced collisions, removal from a chain, resizing, and negative hash codes.
- `DocumentationIndexTest.java`: Six tests for the hash index inside the collection, including duplicate IDs, removal, rating updates, and consistency with the array.
- `DocumentationTreeTest.java`: Eleven tests for the tree, including a known seven-record tree and its four traversals, skewed and balanced shapes, duplicate IDs, removal of a leaf, a one-child node, a two-child node and the root, ranges, minimum and maximum.
- `DocumentationTreeIntegrationTest.java`: Three tests for the tree inside the collection, including out-of-order additions, a rejected duplicate, removal, the pending-removal rule and rating updates.

## Resizable Array Implementation

`DocumentationCollection` stores records in a Documentation array with a separate size counter.

- The array starts with a capacity of 10.
- When the array is full, `ensureCapacity()` creates an array twice as large and copies the existing records into it.
- Records remain in the order they were added.
- Removing a record shifts later records one position to the left and clears the unused array position.
- Index validation uses the current collection size rather than the array capacity.
- Duplicate documentation IDs and null records are rejected.
- A hash index and a binary search tree (see below) are updated whenever a record is added or removed, so lookup by ID and duplicate checking do not scan the array, and records can be listed in ID order.

### Supported Documentation Operations

| Operation                                                     | Description                                                                                                                                                             |
| ------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `add(documentation)`                                          | Adds a record to the array, the hash index and the tree. Rejects null records and duplicate IDs.                                                                        |
| `get(index)`                                                  | Returns the record at a specified position. Throws IndexOutOfBoundsException for an invalid index.                                                                      |
| `findById(id)`                                                | Uses the hash index. Returns the matching record or null if no matching record exists.                                                                                  |
| `lookupById(id)`                                              | Uses the hash index. Returns the record (or null) and the number of `equals` checks made.                                                                               |
| `indexStatistics()`                                           | Returns the index capacity, load factor, resize count, collisions and longest chain.                                                                                    |
| `updateRating(id, rating)`                                    | Updates the rating of an existing record. Returns false if the ID is not found. Rejects ratings outside 1 to 10 when a matching record exists.                          |
| `remove(id)`                                                  | Removes a record by ID from the array, the hash index and the tree. Returns false if the ID is not found. Throws IllegalStateException if the record is PENDING review. |
| `recordsInIdOrder()`                                          | Uses the tree. Returns the records in ascending ID order without changing the array.                                                                                    |
| `recordsInIdRange(low, high)`                                 | Uses the tree. Returns the records with IDs from low to high, in ID order.                                                                                              |
| `lowestIdRecord()`, `highestIdRecord()`                       | Use the tree. Return the record with the lowest or highest ID. Throw NoSuchElementException if the collection is empty.                                                 |
| `idTreeHeight()`, `idTreeSize()`                              | Return the height and node count of the tree.                                                                                                                           |
| `idTreePreorder()`, `idTreePostorder()`, `idTreeLevelOrder()` | Return the records in that traversal order.                                                                                                                             |
| `idTreeIsConsistent()`                                        | Checks that the tree is a valid binary search tree holding the same records as the array.                                                                               |
| `displayRecords()`                                            | Displays all stored records or a message if the collection is empty.                                                                                                    |
| `calculateAverageRating()`                                    | Returns the average rating as a double or 0.0 if the collection is empty.                                                                                               |
| `size()`                                                      | Returns the number of stored records.                                                                                                                                   |
| `isEmpty()`                                                   | Returns whether the collection is empty.                                                                                                                                |

## Documentation Review Workflow (FR-07)

Records are submitted for review and reviewed in the order they were submitted.

- The workflow uses a queue because the oldest submission must be reviewed first. A stack would review the newest first, and a deque offers two-ended access that this workflow does not need.
- `DocumentationQueue` is a singly linked queue with head, tail, and size. New records join the rear and the oldest record is removed from the front. It has no fixed capacity.
- The queue holds references to the same Documentation objects stored in `DocumentationCollection`, so a status change is visible everywhere.
- A record moves only from NOT_SUBMITTED to PENDING to REVIEWED. Submitting a missing, pending, or reviewed record is rejected.
- Peeking at or processing an empty queue throws NoSuchElementException without changing anything.

### Review Operations

| Operation             | Description                                                                                                                |
| --------------------- | -------------------------------------------------------------------------------------------------------------------------- |
| `submitForReview(id)` | Finds the record, rejects missing, pending, or reviewed records, adds it to the rear of the queue, and sets it to PENDING. |
| `peekNext()`          | Returns the oldest pending record without removing it. Throws NoSuchElementException if empty.                             |
| `processNext()`       | Removes the oldest pending record, sets it to REVIEWED, and returns it. Throws NoSuchElementException if empty.            |
| `size()`              | Returns the number of records waiting for review.                                                                          |
| `isEmpty()`           | Returns whether no records are waiting.                                                                                    |
| `displayQueue()`      | Displays pending records from oldest to newest or a message if none are waiting.                                           |

## Searching and Sorting (FR-03 and FR-04)

Milestone 5 revises FR-03 (search documentation) and FR-04 (sort documentation).

### Search by documentation ID

| Algorithm         | Works on                               | Requirement                                                        | Time                                  |
| ----------------- | -------------------------------------- | ------------------------------------------------------------------ | ------------------------------------- |
| Sequential search | The stored collection, in stored order | None                                                               | O(1) best, O(n) average and worst     |
| Binary search     | An array sorted by documentation ID    | Sorted by ID, no null elements, confirmed with `requireSortedById` | O(1) best, O(log n) average and worst |

- Both return the matching record or a not-found result, plus the number of comparisons.
- A zero or negative ID is treated as not found.
- Binary search does not re-check the order, because that would cost O(n). The caller confirms the order once.

### Sort

| Algorithm      | Time (best / average / worst)        | Extra space                                          | Stable |
| -------------- | ------------------------------------ | ---------------------------------------------------- | ------ |
| Insertion sort | O(n) / O(n²) / O(n²)                 | O(1) for sorting work; O(n) including the input copy | Yes    |
| Merge sort     | O(n log n) / O(n log n) / O(n log n) | O(n)                                                 | Yes    |

- The two sort orders are documentation ID (lowest first) and rating (highest first, then lower ID first).
- Each sort works on a copy of the records. The stored collection and the review queue are not changed.
- Ratings can be updated, so a rating-sorted view must be sorted again after a rating changes.

## Hash Index and Key-Based Retrieval (FR-08)

Milestone 6 adds FR-08: retrieve a documentation record directly by its ID.

- **Key:** the documentation ID. It is `final` and positive, so a stored record can never move to a different key.
- **Value:** the same `Documentation` object that is in the array, not a copy. Ratings and review status are not part of the key, so changes to them are seen through both the array and the index.
- **Hash function:** `Integer.hashCode()`. The bucket is `Math.floorMod(hashCode, capacity)`, which is never negative.
- **Collision strategy:** separate chaining. Each bucket holds a list of entries.
- **Load factor and resizing:** the starting capacity is 11. When adding a new key would push the load factor above 0.75, the capacity becomes 2 × capacity + 1 and every entry is rehashed. Updating an existing key never resizes.
- **Duplicate IDs:** `add` throws `IllegalArgumentException` and keeps the original record.
- **Missing IDs:** a clear not-found result (null) with no exception.
- **Synchronization:** only `DocumentationCollection` changes the array and the index, and it changes them together. The array stays the authoritative copy and keeps the stored order.

### Retrieval Complexity

| Operation      | Resizable array                   | Hash index                                                                 |
| -------------- | --------------------------------- | -------------------------------------------------------------------------- |
| Lookup by ID   | O(1) best, O(n) average and worst | Expected O(1), worst O(n)                                                  |
| Insert         | O(1) amortized                    | Expected amortized O(1) with controlled load and resizing; worst case O(n) |
| Removal by ID  | O(n)                              | Expected O(1), worst O(n)                                                  |
| Full traversal | O(n)                              | O(n + capacity)                                                            |

Removal from the combined collection is still O(n), because the array must shift records to close the gap.

## Binary Search Tree and Ordered Retrieval (FR-09)

Milestone 7 adds FR-09: retrieve documentation records in ID order without sorting the collection.

- **Structure:** a custom binary search tree. Each node holds a reference to one `Documentation` record, a left child and a right child.
- **Ordering key:** the documentation ID. A smaller ID goes in the left subtree and a larger ID goes in the right subtree. The key is `final` and positive, so a stored record can never move to a different place.
- **Values:** the same `Documentation` objects that are in the array and the hash index, not copies.
- **Duplicate IDs:** the tree rejects them and keeps the original record. Through the collection, `add` throws `IllegalArgumentException`, as before.
- **Missing IDs:** `find` returns null and `remove` returns false. `minimum` and `maximum` on an empty tree throw NoSuchElementException.
- **Balance:** the tree does not balance itself. New records are attached as leaves.
- **Removal:** a leaf or a node with one child is removed directly. A node with two children is replaced by its inorder successor (the smallest record in its right subtree).
- **Synchronization:** only `DocumentationCollection` changes the array, the hash index and the tree, and it changes them together. The array stays the authoritative copy and keeps the stored order. A PENDING record is refused before anything is changed.
- **Height:** counted in edges. An empty tree is -1 and a single record is 0.

### Traversals

| Traversal   | Order                               | Time | Extra space            |
| ----------- | ----------------------------------- | ---- | ---------------------- |
| Preorder    | Record, left, right                 | O(n) | O(h)                   |
| Inorder     | Left, record, right (ascending IDs) | O(n) | O(h)                   |
| Postorder   | Left, right, record                 | O(n) | O(h)                   |
| Level order | By depth, left to right (queue)     | O(n) | O(w), the widest level |

### Tree Complexity

| Operation            | Balanced tree                   | Worst case (skewed tree) |
| -------------------- | ------------------------------- | ------------------------ |
| Insert, find, remove | O(log n)                        | O(n)                     |
| Minimum, maximum     | O(log n)                        | O(n)                     |
| Range retrieval      | O(h + k) for k records returned | O(n)                     |
| Any traversal        | O(n)                            | O(n)                     |
| Space                | O(n) nodes                      | O(n)                     |

The height h decides the cost of insert, find and remove. Removal from the combined collection is still O(n), because the array must shift records.

## Baseline Algorithm

The student search algorithm uses sequential search to find a student by ID. It checks each student in order and returns the first matching student or null if no match is found.

The method throws IllegalArgumentException if the supplied array is null or the target ID is zero or less.

For this algorithm, n represents the number of elements in the student array.

- Best case: O(1)
- Average case: O(n)
- Worst case: O(n)
- Auxiliary space: O(1)

The original algorithm from Milestone 2 was retained and integrated into the application demonstration.

## Complexity Summary

For `DocumentationCollection`, n represents the number of documentation records currently stored.

| Operation                  | Best Case                | Worst Case |
| -------------------------- | ------------------------ | ---------- |
| `size()`                   | O(1)                     | O(1)       |
| `isEmpty()`                | O(1)                     | O(1)       |
| `get()`                    | O(1)                     | O(1)       |
| `add()` successful         | O(1) best; O(h + 1) expected amortized | O(n)       |
| `findById()`               | O(1)                     | O(n)       |
| `updateRating()`           | O(1)                     | O(n)       |
| `remove()` successful      | O(n)                     | O(n)       |
| `displayRecords()`         | O(1) if empty            | O(n)       |
| `calculateAverageRating()` | O(1) if empty            | O(n)       |

Since Milestone 7, `add()` and `remove()` also update the tree, which costs O(h) (O(log n) for a balanced tree, O(n) for a skewed one). The expected amortized insertion cost now depends on tree height, O(h + 1), assuming expected amortized constant-time array and hash insertion. The worst-case cost of insertion and removal remains O(n). Since Milestone 6, the duplicate-ID check and `findById()` use the hash index, so their expected time is O(1). In Milestone 5 and earlier they scanned the array, so a successful `add()` was O(n). The worst case is still O(n) because a resize, or many keys landing in one chain, takes linear time. `remove()` stays O(n) because the array shifts records after the removed one.

Basic array and hash operations generally require O(1) auxiliary space, except resizing, which temporarily requires O(n). Recursive tree removal uses O(h + 1) stack space; tree traversals also allocate result lists.

### Review Queue Complexity

For `DocumentationQueue`, n represents the number of records waiting in the queue.

| Operation             | Complexity | Reason                         |
| --------------------- | ---------- | ------------------------------ |
| enqueue               | O(1)       | Links one node after the tail. |
| peek                  | O(1)       | Reads the head node.           |
| dequeue               | O(1)       | Moves the head forward.        |
| `size()`, `isEmpty()` | O(1)       | Size is stored in a field.     |
| `clear()`             | O(1)       | Resets head, tail, and size.   |
| `displayQueue()`      | O(n)       | Visits each waiting node once. |

The queue uses O(n) space, with one node per waiting record. There is no resizing, so enqueue, peek, dequeue, size, isEmpty, and clear have O(1) worst-case time complexity. Displaying the queue requires O(n) time and O(1) auxiliary space.

The `submitForReview(id)` method also looks up the record by ID. Since Milestone 6 it uses the hash index, so the expected time is O(1) and the worst case is O(m), where m represents the number of stored documentation records. Processing the next record requires O(1) time.

See the Milestone 3 Complexity Analysis, the Milestone 4 Report, the Milestone 5 Search and Sorting documents, and the Milestone 6 Performance Analysis for additional explanations.

## Testing

The application has 86 automated JUnit 5 tests. All 86 tests passed in BlueJ with zero errors and zero failures.

| Test Class                       | Number of Tests | Result         |
| -------------------------------- | --------------- | -------------- |
| StudentSearchTest                | 8               | Passed         |
| DomainModelTest                  | 17              | Passed         |
| DocumentationCollectionTest      | 9               | Passed         |
| DocumentationQueueTest           | 7               | Passed         |
| DocumentationReviewServiceTest   | 5               | Passed         |
| DocumentationSearchTest          | 6               | Passed         |
| DocumentationSorterTest          | 6               | Passed         |
| ChainedHashMapTest               | 8               | Passed         |
| DocumentationIndexTest           | 6               | Passed         |
| DocumentationTreeTest            | 11              | Passed         |
| DocumentationTreeIntegrationTest | 3               | Passed         |
| **Total**                        | **86**          | **All Passed** |

The tests cover:

- Valid and invalid object construction.
- Student and documentation updates.
- Rating validation.
- Sequential searching of students.
- Adding and retrieving records.
- Duplicate documentation IDs.
- Invalid collection indexes.
- Removing records while maintaining their order.
- Array resizing.
- Empty collections.
- Average rating calculations.
- Queue insertion, inspection, removal, and clearing.
- First-in, first-out ordering with four records.
- Empty-queue exceptions.
- Review status changes after submission and processing.
- Rejection of duplicate and missing submissions.
- Blocking removal of pending records.
- Records remaining in the collection after review.
- Sequential and binary search for first, middle, last, missing and invalid IDs.
- The binary search precondition (sorted order, no null elements).
- Empty and single-record search and sort.
- Insertion sort and merge sort on unsorted, sorted and reverse-sorted data.
- Equal ratings ordered by ID, and stable ordering of equal keys.
- Both sorts giving the same result, with no record lost or duplicated.
- Sorting leaving the stored collection and review status unchanged.
- Hash table put, get, update, and remove, including removing the first, middle and last entries of a chain.
- Forced collisions, with the used buckets, collisions, longest chain and `equals` checks reported correctly.
- Resizing keeping every entry, and negative and minimum-value hash codes mapping to valid buckets.
- Null keys rejected and null values allowed in the hash table.
- The index returning the same object as the array, rejecting duplicate IDs, and treating missing and invalid IDs as not found.
- The index and the array staying consistent after additions, resizing, rating updates and removals.
- A new tree being empty, and the first record becoming the root and being returned as the same object.
- Finding records on different branches, and a missing ID returning null.
- A duplicate ID being rejected and the original kept.
- The exact preorder, inorder, postorder and level-order results for a known seven-record tree.
- Ascending insertion giving a right-skewed tree, descending insertion a left-skewed tree, and a balanced insertion order a short tree.
- Removing a leaf, a one-child node, a two-child node and the root, with the tree staying a valid binary search tree.
- Range retrieval, minimum and maximum, and the empty-tree exception.
- Records added out of order coming back in ID order without changing the array.
- A rejected duplicate and a removed record leaving the array, hash index and tree in step.
- A PENDING record not being removed, and a rating update being seen through the tree.

Fictional student information is used in the tests and application demonstration.

## Performance Experiment (Milestone 5)

`DocumentationPerformanceExperiment` compares sequential search with binary search, and insertion sort with merge sort, on documentation records.

- **Search:** five input sizes (100, 500, 1,000, 2,000, 5,000) and four targets (beginning, middle, end, missing). Comparison counts are recorded. Each result is checked before it is recorded.
- **Sort:** the same five sizes with random, already-sorted and reverse-sorted input, and three timed trials per condition. Comparisons, moves, maximum recursion depth and elapsed time are recorded. Each sorted result is verified before it is recorded.
- The experiment uses a fixed random seed, a warm-up before timing, and one source dataset shared by both algorithms in each condition.

Selected results at 5,000 records:

| Measure                     | Sequential search | Binary search |
| --------------------------- | ----------------- | ------------- |
| Comparisons, middle target  | 2,501             | 12            |
| Comparisons, missing target | 5,000             | 13            |

| Input          | Insertion sort comparisons | Merge sort comparisons | Insertion sort time | Merge sort time |
| -------------- | -------------------------- | ---------------------- | ------------------- | --------------- |
| Random         | 6,150,535                  | 55,220                 | 49.771 ms           | 1.358 ms        |
| Already sorted | 4,999                      | 32,004                 | 0.072 ms            | 0.806 ms        |
| Reverse sorted | 12,497,500                 | 29,804                 | 105.673 ms          | 0.715 ms        |

Counts are exact. Times were measured on one computer and vary from run to run. See the Milestone 5 Performance Analysis for the full interpretation and recommendation.

## Retrieval Experiment (Milestone 6)

`DocumentationLookupExperiment` compares sequential search with the hash index for retrieving a record by ID.

- Five input sizes (100, 500, 1,000, 2,000, 5,000) and four targets (beginning, middle, end, missing). The IDs are 1 to n, and both methods use the same IDs.
- Comparison counts are exact. Timing uses three trials per case, each with 10,000 lookups after a warm-up, and reports average nanoseconds per lookup.
- The table statistics (capacity, load factor, resizes, collisions, longest chain) are recorded at each size.
- The experiment was run twice. The results below and the analysis use the second run. The first run is kept as `Milestone6_RetrievalResults_Run1.csv`.

Selected results at 5,000 records:

| Target  | Sequential comparisons | Hash equals checks | Sequential time | Hash time   |
| ------- | ---------------------- | ------------------ | --------------- | ----------- |
| Middle  | 2,501                  | 1                  | about 1,663 ns  | about 20 ns |
| End     | 5,000                  | 1                  | about 2,880 ns  | about 27 ns |
| Missing | 5,000                  | 0                  | about 3,032 ns  | about 16 ns |

Limits of the results: the IDs are consecutive, so the table had no collisions (longest chain 1) and this is the best case for hashing. Hash lookup was not faster for the first record, and timings at small sizes were noisy and differed between the two runs. The timed hash lookup also scans its bucket a second time to count comparisons. See the Milestone 6 Performance Analysis for the full interpretation and recommendation.

## Tree-Shape Experiment (Milestone 7)

`DocumentationTreeExperiment` compares trees built from the same records in ascending, descending and random insertion order.

- Five input sizes (100, 500, 1,000, 2,000, 5,000). The IDs are the even numbers 2 to 2n, so a missing ID can be searched for. Random order uses a shuffle with a fixed seed (42).
- Four search conditions: smallest, middle, largest and missing ID.
- The tree height and the number of nodes examined are exact. Timing uses 2,000 warm-up searches per condition, then three trials of 10,000 searches each, and reports average nanoseconds per search.
- Each result is checked before it is recorded. The results are in `Milestone7_TreeResults.csv`.

Selected results at 5,000 records (unsuccessful search for a missing ID):

| Insertion order | Tree height | Nodes examined | Average time    |
| --------------- | ----------- | -------------- | --------------- |
| Ascending       | 4,999       | 2,502          | about 22,831 ns |
| Descending      | 4,999       | 2,500          | about 23,750 ns |
| Random          | 25          | 14             | about 31 ns     |

For 5,000 records the smallest possible height is 12. Ascending and descending insertion gave a height of n - 1 at every size, so the tree was a chain. Random insertion kept the height at 26 or less.

Limits of the results: the experiment ran on one computer, and times varied between trials (for example, the three ascending-largest trials at 500 records ranged from 1,938 to 2,849 ns). Some one-node searches took less than 1 ns, which is a measurement limit and not a real result. The nodes-examined counts are exact and are the more reliable evidence. In this project, documentation IDs are assigned in increasing order, which is the ascending case. See the Milestone 7 Performance Analysis for the full interpretation and recommendation.

## How to Run

### Run the Application

1. Open the project in BlueJ. If starting from the GitHub source files, create a BlueJ project and import the Java files from the `src` folder.
2. Make sure all twenty-two source files are included in the project: Student, ContentArea, Documentation, ReviewStatus, DocumentationCollection, DocumentationQueue, DocumentationReviewService, StudentSearch, DocumentationSearchResult, DocumentationSearch, DocumentationOrderings, DocumentationSortResult, DocumentationSorter, DocumentationPerformanceExperiment, SimpleMap, ChainedHashMap, DocumentationIndex, DocumentationIndexStatistics, DocumentationLookupExperiment, DocumentationTree, DocumentationTreeExperiment, and StudentDocumentationApp.
3. Click Compile.
4. Right-click `StudentDocumentationApp`.
5. Select `void main(String[] args)`.
6. Accept the default arguments and run the application.

The BlueJ terminal will display the application demonstration, including:

- Creating student and content area objects.
- Adding documentation records.
- Displaying stored documentation.
- Retrieving records by index and ID.
- Updating a documentation rating.
- Calculating the average rating.
- Submitting four records for review.
- Displaying the review queue in submission order.
- Searching for documentation IDs with sequential search, binary search and the hash index.
- Sorting the records by rating and by ID with insertion sort and merge sort.
- Updating a rating and sorting again.
- Key-based retrieval through the hash index: found and not-found lookups, a rejected duplicate ID, a rating update seen through the index, and the index structure (capacity, load factor, collisions, longest chain).
- Tree-based ordered retrieval: tree height, the four traversals, the lowest and highest ID, an ID range, a rejected duplicate, and removal of a leaf, a one-child node and a two-child node.
- Two optional questions (a documentation ID to search for, and a sort order). Press Enter at each question to skip it.
- Confirming that the stored collection and the review queue are unchanged by searching and sorting.
- Inspecting the next record without removing it.
- Processing records in first-in, first-out order.
- Confirming all records remain in the collection with the REVIEWED status.
- Handling an empty review queue.
- Removing a documentation record and confirming that the hash index and the tree agree.
- Searching for a student by ID.

### Run the Tests

1. Make sure the eleven JUnit 5 test classes from the `test` folder are included in the BlueJ project.
2. Compile the project.
3. Right-click each test class and select Test All, or use the Run Tests option to run all test classes.
4. Verify that all 86 tests pass with zero errors and zero failures.

### Run the Performance Experiment

1. Compile the project.
2. Right-click `DocumentationPerformanceExperiment` and select `void main(String[] args)`.
3. The terminal shows the search table and the sort averages. The program writes `Milestone5_SearchResults.csv`, `Milestone5_SortResults.csv` and `Milestone5_SortSummary.csv` to the BlueJ project folder. The copies in the `results/` folder are the files from the run reported here.

### Run the Tree-Shape Experiment

1. Compile the project.
2. Right-click `DocumentationTreeExperiment` and select `void main(String[] args)`.
3. The terminal shows the results. The program writes `Milestone7_TreeResults.csv` to the BlueJ project folder. The copy in the `results/` folder is the file from the run reported here.

### Run the Retrieval Experiment

1. Compile the project.
2. Right-click `DocumentationLookupExperiment` and select `void main(String[] args)`.
3. The terminal shows the comparison table. The program writes `Milestone6_RetrievalResults.csv` and `Milestone6_TableStats.csv` to the BlueJ project folder. The copies in the `results/` folder are the files from the run reported here.

## Milestone 7 Documentation

- [Milestone 7 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7Report.docx)
- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7Requirements.md)
- [Performance Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_PerformanceAnalysis.md)
- [Tree Height Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_TreeHeightChart.png)
- [Search Performance Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_SearchPerformanceChart.png)
- [Tree Results (raw)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone7_TreeResults.csv)
- [Performance Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_PerformanceOutput.txt)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_ApplicationOutput.txt)
- [Tree Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_TreeTestResults.png)
- [Integration Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_IntegrationTestResults.png)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_AllTestResults.png)
- [Compilation Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_Compilation.png)

## Milestone 6 Documentation

- [Milestone 6 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6Report.docx)
- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6Requirements.md)
- [Performance Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_PerformanceAnalysis.md)
- [Retrieval Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_RetrievalChart.png)
- [Retrieval Results (raw, second run)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone6_RetrievalResults.csv)
- [Retrieval Results (raw, first run)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone6_RetrievalResults_Run1.csv)
- [Table Statistics](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone6_TableStats.csv)
- [Performance Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_PerformanceOutput.txt)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_ApplicationOutput.txt)
- [Hash Table Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_HashMapTestResults.png)
- [Index Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_IndexTestResults.png)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_AllTestResults.png)
- [Compilation Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone6_Compilation.png)

## Milestone 5 Documentation

- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5Requirements.md)
- [Search Design and Pseudocode](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5Search.md)
- [Sorting Design and Pseudocode](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5Sorting.md)
- [Design Note](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_DesignNote.md)
- [Performance Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_PerformanceAnalysis.md)
- [Search Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_SearchChart.png)
- [Sort Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_SortChart.png)
- [Search Results (raw)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone5_SearchResults.csv)
- [Sort Results (raw)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone5_SortResults.csv)
- [Sort Results (averages)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone5_SortSummary.csv)
- [Performance Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_PerformanceOutput.txt)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_ApplicationOutput.txt)
- [Search Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_SearchTestResults.png)
- [Sort Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_SortTestResults.png)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_AllTestResults.png)
- [Compilation Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone5_Compilation.png)

## Milestone 4 Documentation

- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4Requirements.md)
- [Queue Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4_QueueTestResults.png)
- [Review Service Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4_ReviewServiceTestResults.png)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4_AllTestResults.png)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4_ApplicationOutput.txt)
- [Milestone 4 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4Report.docx)
- [Compilation Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4_Compilation.png)
- [Compilation Confirmation](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone4_CompilationConfirmation.png)

## Milestone 3 Documentation

- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone3Requirements.md)
- [Design Rationale](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone3DesignRationale.md)
- [Complexity Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone3ComplexityAnalysis.md)
- [Class Diagram](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone3ClassDiagram.drawio.png)
- [Editable Class Diagram](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone3ClassDiagram.drawio)

## Current Limitations

- The application currently uses a console demonstration with sample data and two optional questions, rather than an interactive menu.
- Records are stored in memory and are not retained when the application closes.
- Students are stored in a standard array rather than a resizable student collection.
- Duplicate student IDs are not yet checked by a student collection.
- Documentation can be searched and retrieved only by documentation ID. Searching by student name or content area is not supported.
- Documentation can be sorted only by ID or by rating (highest first, then ID).
- Binary search works only on a copy sorted by ID, and the caller must confirm the order first.
- A rating-sorted view is out of date after a rating changes and must be sorted again.
- The documentation array does not shrink after records are removed.
- Dates are stored as text and are not checked for a valid calendar date.
- `Documentation.toString()` currently displays only the documentation ID, student name, and content area. The application prints its own description of each record when it shows search and sort results.
- `StudentSearch` assumes that the supplied array does not contain null elements.
- The Milestone 2 performance plan for student search (10,000 students, ten repetitions) was not carried out. Milestone 5 measured documentation search and sorting instead.
- The Milestone 5 experiment used five sizes (100 to 5,000), one computer, and three timing trials. Nearly sorted data was not tested, and times vary from run to run.
- The review workflow is strictly first-in, first-out. It does not support priorities, withdrawing a pending record, or reviewing records out of order.
- The hash index covers documentation ID only, uses extra memory, and has to be kept in step with the array. Removing a record is still O(n) because the array shifts records.
- The Milestone 6 experiment used consecutive IDs, which gave no collisions, so it does not show how the hash index behaves with many collisions. Collisions are tested only in the unit tests. Timings at small sizes were noisy, and the timed hash lookup includes a second bucket scan used to count comparisons.
- The tree covers documentation ID only. It does not balance itself, uses extra memory, and has to be kept in step with the array and the hash index. Documentation IDs are normally assigned in increasing order, which is the worst case: the experiment gave a height of n - 1 for ascending insertion. A self-balancing tree would be needed if the collection grows.
- The Milestone 7 experiment used five sizes, one computer, and three timing trials. Timings were variable and some were below 1 ns, so the exact node counts and heights are the stronger evidence. The Milestone 6 and Milestone 7 timings come from different programs and are compared only roughly.
- Recursive tree methods use stack space proportional to the height, so a very tall tree could cause a stack overflow.
- The review workflow assumes that one review service manages the collection and that review statuses are changed only through that service.

## Future Development

Future development may include:

- A separate collection for student records.
- Searching documentation by student, content area or date, possibly with additional hash indexes or trees.
- A self-balancing tree, if the collection grows large.
- Sorting by additional fields, such as date.
- Tracking individual student progress across date ranges.
- Improved documentation output.
- Permanent data storage.
- An interactive user interface.
- Priority review using a priority queue, or urgent review using a deque.
- Withdrawing a pending record from the review queue.

## AI-Use Disclosure

**Milestone 4:** I used ChatGPT to help me understand queue concepts, identify potential edge cases in my workflow, suggest test conditions, and check my complexity analysis for accuracy and clarity. I wrote and verified the final implementation myself and tested the application in BlueJ, where all 46 automated tests passed.

**Milestone 5:** I used ChatGPT for explanations of searching, sorting, comparators, stability, and complexity, rubric-based reviews, and GitHub organization. I reviewed the definitions and revised the documentation to clarify the scope of unique IDs, recursion depth, and preservation of the original collection. I compiled and ran the application in BlueJ, verified all 58 automated tests passed with zero errors and failures, and ran the performance experiment to obtain the recorded results. The reported measurements come from the application experiment, not AI-generated estimates.

**Milestone 6:** I used ChatGPT to review the implementation, identify potential issues, check the complexity analysis, and verify that the project addressed the milestone requirements. I reviewed the final implementation, compiled the project in BlueJ, ran all 72 automated tests, and conducted the retrieval experiment myself. The reported results and testing evidence come from my own BlueJ runs.

**Milestone 7:**  I used ChatGPT to review my binary search tree implementation and collection integration, identify potential issues, review test coverage, and help organize and format my GitHub files. I compiled the project in BlueJ, ran all 86 automated tests, and conducted the tree performance experiment. The reported measurements and testing evidence come from my own BlueJ runs.

## Author

LeAnn Johnson
