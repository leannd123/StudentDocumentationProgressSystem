# Student Documentation & Progress System

## Project Description

This Java application helps educators organize student documentation and track student progress over time.

## Problem

Educators have to keep track of a lot of student documentation over time. This can make it difficult to keep observations organized and review a student's progress when it is time to rate their skills. This system keeps that information organized in one place.

## Intended Users

This project is intended for teachers and other educators who document and assess student learning and development.

## Current Development Status

**Milestone 6: Hashing and Key-Based Retrieval**

- Milestone 1 was completed with a grade of 30/30 and no required revisions.
- Milestone 2 added requirements, a sequential search algorithm for finding students by ID, eight JUnit 5 tests, a complexity analysis, and a performance measurement plan.
- Milestone 3 added domain model classes, a resizable array collection for documentation records, a class diagram, a console demonstration, and additional automated tests.
- Milestone 4 added a Documentation Review Queue: a custom linked FIFO queue, review statuses, a review service, application integration, and twelve new automated tests.
- Milestone 5 adds sequential and binary search of documentation records by ID, insertion sort and merge sort of documentation records, application integration, twelve new automated tests, and a performance experiment with charts and analysis.
- Milestone 6 adds a hash index (a custom separate-chaining hash table) that retrieves documentation records by ID, a retrieval experiment that compares sequential search with the hash index, fourteen new automated tests, and analysis of the results.
- All 72 automated tests pass.

## Development Environment

- Java 21
- BlueJ 6.0.0
- JUnit 5
- GitHub

## Project Structure

- `src/`: Java source code for the application and the performance experiment.
- `test/`: Automated JUnit 5 tests.
- `docs/`: Requirements, algorithm documentation, testing documentation, complexity analysis, performance results, class diagram, design rationale, and Milestone 3, 4, 5 and 6 documentation.
- `results/`: Raw and summary results of the Milestone 5 and Milestone 6 experiments (CSV files).
- `README.md`: Project overview and development progress.

## Current Java Classes

### Domain Model

- `Student.java`: Stores a student's ID, name, age, school, and class name. Validates required student information.
- `ContentArea.java`: Stores a learning area's ID, name, and description, such as Mathematics.
- `Documentation.java`: Stores an observation record containing an ID, student, content area, date, skill, notes, rating from 1 to 10, an optional media reference, and a review status. A new record starts as NOT_SUBMITTED.
- `ReviewStatus.java`: Enum with the three review states NOT_SUBMITTED, PENDING, and REVIEWED.

### Data Storage

- `DocumentationCollection.java`: Stores documentation records in order using a resizable array and keeps a hash index of the same records by documentation ID. A record that is PENDING review cannot be removed.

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

### Algorithm and Application

- `StudentSearch.java`: Searches an array of students by ID using the sequential search algorithm from Milestone 2.
- `StudentDocumentationApp.java`: Console application that demonstrates the classes, the collection operations, the review workflow, searching and sorting, and hash-based retrieval by documentation ID working together.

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

## Resizable Array Implementation

`DocumentationCollection` stores records in a Documentation array with a separate size counter.

- The array starts with a capacity of 10.
- When the array is full, `ensureCapacity()` creates an array twice as large and copies the existing records into it.
- Records remain in the order they were added.
- Removing a record shifts later records one position to the left and clears the unused array position.
- Index validation uses the current collection size rather than the array capacity.
- Duplicate documentation IDs and null records are rejected.
- A hash index (see below) is updated whenever a record is added or removed, so lookup by ID and duplicate checking do not scan the array.

### Supported Documentation Operations

| Operation                  | Description                                                                                                                                                   |
| -------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `add(documentation)`       | Adds a record to the array and the hash index. Rejects null records and duplicate IDs.                                                                        |
| `get(index)`               | Returns the record at a specified position. Throws IndexOutOfBoundsException for an invalid index.                                                            |
| `findById(id)`             | Uses the hash index. Returns the matching record or null if no matching record exists.                                                                        |
| `lookupById(id)`           | Uses the hash index. Returns the record (or null) and the number of `equals` checks made.                                                                     |
| `indexStatistics()`        | Returns the index capacity, load factor, resize count, collisions and longest chain.                                                                          |
| `updateRating(id, rating)` | Updates the rating of an existing record. Returns false if the ID is not found. Rejects ratings outside 1 to 10 when a matching record exists.                |
| `remove(id)`               | Removes a record by ID from the array and the hash index. Returns false if the ID is not found. Throws IllegalStateException if the record is PENDING review. |
| `displayRecords()`         | Displays all stored records or a message if the collection is empty.                                                                                          |
| `calculateAverageRating()` | Returns the average rating as a double or 0.0 if the collection is empty.                                                                                     |
| `size()`                   | Returns the number of stored records.                                                                                                                         |
| `isEmpty()`                | Returns whether the collection is empty.                                                                                                                      |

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
| `add()` successful         | O(1) expected, amortized | O(n)       |
| `findById()`               | O(1)                     | O(n)       |
| `updateRating()`           | O(1)                     | O(n)       |
| `remove()` successful      | O(n)                     | O(n)       |
| `displayRecords()`         | O(1) if empty            | O(n)       |
| `calculateAverageRating()` | O(1) if empty            | O(n)       |

Since Milestone 6, the duplicate-ID check and `findById()` use the hash index, so their expected time is O(1). In Milestone 5 and earlier they scanned the array, so a successful `add()` was O(n). The worst case is still O(n) because a resize, or many keys landing in one chain, takes linear time. `remove()` stays O(n) because the array shifts records after the removed one.

Most operations require O(1) auxiliary space. Resizing temporarily requires O(n) auxiliary space.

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

The application has 72 automated JUnit 5 tests. All 72 tests passed in BlueJ with zero errors and zero failures.

| Test Class                     | Number of Tests | Result         |
| ------------------------------ | --------------- | -------------- |
| StudentSearchTest              | 8               | Passed         |
| DomainModelTest                | 17              | Passed         |
| DocumentationCollectionTest    | 9               | Passed         |
| DocumentationQueueTest         | 7               | Passed         |
| DocumentationReviewServiceTest | 5               | Passed         |
| DocumentationSearchTest        | 6               | Passed         |
| DocumentationSorterTest        | 6               | Passed         |
| ChainedHashMapTest             | 8               | Passed         |
| DocumentationIndexTest         | 6               | Passed         |
| **Total**                      | **72**          | **All Passed** |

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

## How to Run

### Run the Application

1. Open the project in BlueJ. If starting from the GitHub source files, create a BlueJ project and import the Java files from the `src` folder.
2. Make sure all twenty source files are included in the project: Student, ContentArea, Documentation, ReviewStatus, DocumentationCollection, DocumentationQueue, DocumentationReviewService, StudentSearch, DocumentationSearchResult, DocumentationSearch, DocumentationOrderings, DocumentationSortResult, DocumentationSorter, DocumentationPerformanceExperiment, SimpleMap, ChainedHashMap, DocumentationIndex, DocumentationIndexStatistics, DocumentationLookupExperiment, and StudentDocumentationApp.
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
- Two optional questions (a documentation ID to search for, and a sort order). Press Enter at each question to skip it.
- Confirming that the stored collection and the review queue are unchanged by searching and sorting.
- Inspecting the next record without removing it.
- Processing records in first-in, first-out order.
- Confirming all records remain in the collection with the REVIEWED status.
- Handling an empty review queue.
- Removing a documentation record and confirming that the hash index agrees.
- Searching for a student by ID.

### Run the Tests

1. Make sure the nine JUnit 5 test classes from the `test` folder are included in the BlueJ project.
2. Compile the project.
3. Right-click each test class and select Test All, or use the Run Tests option to run all test classes.
4. Verify that all 72 tests pass with zero errors and zero failures.

### Run the Performance Experiment

1. Compile the project.
2. Right-click `DocumentationPerformanceExperiment` and select `void main(String[] args)`.
3. The terminal shows the search table and the sort averages. The program writes `Milestone5_SearchResults.csv`, `Milestone5_SortResults.csv` and `Milestone5_SortSummary.csv` to the BlueJ project folder. The copies in the `results/` folder are the files from the run reported here.

### Run the Retrieval Experiment

1. Compile the project.
2. Right-click `DocumentationLookupExperiment` and select `void main(String[] args)`.
3. The terminal shows the comparison table. The program writes `Milestone6_RetrievalResults.csv` and `Milestone6_TableStats.csv` to the BlueJ project folder. The copies in the `results/` folder are the files from the run reported here.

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
- The review workflow assumes that one review service manages the collection and that review statuses are changed only through that service.

## Future Development

Future development may include:

- A separate collection for student records.
- Searching documentation by student, content area or date, possibly with additional hash indexes.
- Sorting by additional fields, such as date.
- Tracking individual student progress across date ranges.
- Improved documentation output.
- Permanent data storage.
- An interactive user interface.
- Priority review using a priority queue, or urgent review using a deque.
- Withdrawing a pending record from the review queue.

## AI-Use Disclosure

**Milestone 4:** I used ChatGPT to help me understand queue concepts, identify potential edge cases in my workflow, suggest test conditions, and check my complexity analysis for accuracy and clarity. I wrote and verified the final implementation myself and tested the application in BlueJ, where all 46 automated tests passed.

**Milestone 5:** I used ChatGPT for explanations of searching, sorting, comparators, stability, and complexity,  rubric-based reviews, and GitHub organization. I reviewed the definitions and revised the documentation to clarify the scope of unique IDs, recursion depth, and preservation of the original collection. I compiled and ran the application in BlueJ, verified all 58 automated tests passed with zero errors and failures, and ran the performance experiment to obtain the recorded results. The reported measurements come from the application experiment, not AI-generated estimates.
**Milestone 6:** I used ChatGPT to review the implementation, identify potential issues, check the complexity analysis, and verify that the project addressed the milestone requirements. I reviewed the final implementation, compiled the project in BlueJ, ran all 72 automated tests, and conducted the retrieval experiment myself. The reported results and testing evidence come from my own BlueJ runs.
## Author
LeAnn Johnson
