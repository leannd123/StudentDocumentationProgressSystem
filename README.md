# Student Documentation & Progress System

## Project Description
This Java application helps educators organize student documentation and track student progress over time.

## Problem
Educators have to keep track of a lot of student documentation over time. This can make it difficult to keep observations organized and review a student's progress when it is time to rate their skills. This system keeps that information organized in one place.

## Intended Users
This project is intended for teachers and other educators who document and assess student learning and development.

## Current Development Status
**Milestone 10: Final Integration, Validation and Performance Evidence**

- Milestone 1 was completed with a grade of 30/30 and no required revisions.
- Milestone 2 added requirements, a sequential search algorithm for finding students by ID, eight JUnit 5 tests, a complexity analysis, and a performance measurement plan.
- Milestone 3 added domain model classes, a resizable array collection for documentation records, a class diagram, a console demonstration, and additional automated tests.
- Milestone 4 added a Documentation Review Queue: a custom linked FIFO queue, review statuses, a review service, application integration, and twelve new automated tests.
- Milestone 5 adds sequential and binary search of documentation records by ID, insertion sort and merge sort of documentation records, application integration, twelve new automated tests, and a performance experiment with charts and analysis.
- Milestone 6 adds a hash index (a custom separate-chaining hash table) that retrieves documentation records by ID, a retrieval experiment that compares sequential search with the hash index, fourteen new automated tests, and analysis of the results.
- Milestone 7 adds a custom binary search tree ordered by documentation ID, so records can be listed in ID order, and the lowest ID, highest ID and an ID range can be found, without sorting the array. It also adds four traversals, integration with the collection, fourteen new automated tests, a tree-shape experiment, and analysis of the results.
- Milestone 8 adds a custom binary min-heap and a priority review queue that supplements the first-in, first-out review queue. Records with the lowest rating are reviewed first, then by submission order, then by documentation ID. It also adds a service that keeps the priority queue in step with the collection, fourteen new automated tests, an experiment that compares the heap with an unsorted list, and analysis of the results.
- Milestone 9 adds a directed graph (an adjacency list) that records which documentation record follows up on which earlier record, with breadth-first and depth-first traversal, reachability and shortest follow-up chains, a service that applies the follow-up rules and keeps the graph in step with the collection, sixteen new automated tests, an experiment that measures traversal on sparse and denser graphs, and analysis of the results.
- Milestone 10 adds no new data structure. It adds a coordinator (`DocumentationSystem`) that applies each change to every structure that must agree, a validator that checks the whole system and reports defects with stable issue codes, a rebuild operation that repairs the derived structures, an integrated demonstration, eighteen new automated tests (integrated workflows, a long sequence, controlled defects with repair, and failure and recovery), a before-and-after comparison of finding a record by ID (linear scan against the existing hash index), a supplemental system experiment, and a report with complexity reconciliation, tradeoffs and review triggers.
- All 134 automated tests pass. This is release candidate RC1.

## Development Environment
- Java 21
- BlueJ 6.0.0
- JUnit 5
- GitHub

## Project Structure
- `src/`: Java source code for the application and the performance experiment.
- `test/`: Automated JUnit 5 tests.
- `docs/`: Requirements, algorithm documentation, testing documentation, complexity analysis, performance results, class diagram, design rationale, and Milestone 3, 4, 5, 6, 7, 8, 9 and 10 documentation.
- `results/`: Raw and summary results of the Milestone 5, Milestone 6, Milestone 7, Milestone 8, Milestone 9 and Milestone 10 experiments (CSV files).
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

### Priority Review Queue (Milestone 8)
- `BinaryHeap.java`: Generic custom binary min-heap stored in an `ArrayList`. It takes a `Comparator` and supports `add`, `peek`, `removeRoot`, `removeFirstMatch` (arbitrary removal, used when a rating changes), `size`, `isEmpty`, `clear`, `snapshot`, and `isValidHeap` (used by the tests). Upward and downward reheapification are private. `peek` and `removeRoot` return null when the heap is empty.
- `ReviewEntry.java`: Immutable record holding a reference to a `Documentation` record, the rating it had when it was queued, and its submission number. Holds `PRIORITY_ORDER`: lowest rating first, then earlier submission, then lower documentation ID.
- `PriorityReviewService.java`: Connects the collection to the heap. Submits records for priority review, inspects and processes the highest-priority record, changes the rating of a queued record, lists the waiting records in priority order, and checks that the queue agrees with the collection.
- `PriorityReviewExperiment.java`: Runs the heap versus unsorted-list experiment and writes the results to a CSV file.

### Follow-Up Graph (Milestone 9)
- `Graph.java`: Interface for a directed, unweighted graph: add and remove vertices and edges, check vertices and edges, neighbors, vertex and edge counts, empty check, clear, and a validity check. Null vertices, self-loops and edges with a missing endpoint are rejected.
- `AdjacencyListGraph.java`: Adjacency-list implementation (`LinkedHashMap` of vertex to `LinkedHashSet` of neighbors). Neighbors are returned in insertion order. A duplicate edge or vertex is not added a second time.
- `TraversalResult.java`: Immutable result of a traversal: the visiting order, predecessors, levels, the number of vertices processed and edges examined, reachability, and path reconstruction.
- `GraphAlgorithms.java`: Breadth-first search (queue), depth-first search (explicit stack), reachability, shortest path by edge count, and all vertices reachable from a start vertex.
- `FollowUpService.java`: Applies the follow-up rules (same student, date not earlier, no loops), answers follow-up questions about documentation IDs, removes records from the collection and the graph together, and checks that the graph agrees with the collection.
- `GraphPerformanceExperiment.java`: Runs the BFS and DFS experiment on sparse and denser graphs and writes the results to a CSV file.

### System Integration and Validation (Milestone 10)
- `DocumentationSystem.java`: Coordinator. Adds, removes and finds records, submits records to either review queue, changes ratings, processes reviews, adds and removes follow-ups, validates, rebuilds the derived structures and prints a summary report. A failed operation leaves every structure unchanged.
- `DocumentationSystemValidator.java`: Checks the representation, domain and cross-structure invariants of every structure and returns a `ValidationReport`. Each defect has a stable issue code (for example `STALE_PRIORITY_ENTRY`).
- `ValidationReport.java` and `ValidationIssue.java`: The result of a validation and one issue in it.
- `IntegratedSystemDemo.java`: Console demonstration of the workflows, a controlled defect, its detection and its repair.
- `SystemPerformanceExperiment.java`: Supplemental experiment for validation, rebuilding and 1,000 integrated workflows at five sizes.
- `OptimizationComparisonExperiment.java`: Before-and-after comparison of finding a record by ID with a linear scan of the array and with the hash index, at five sizes.
- Small additions to `DocumentationCollection` (rebuild of the index and tree), `DocumentationQueue` and `DocumentationReviewService` (read-only snapshot), and `PriorityReviewService` (entries, heap check, rebuild).

### Algorithm and Application
- `StudentSearch.java`: Searches an array of students by ID using the sequential search algorithm from Milestone 2.
- `StudentDocumentationApp.java`: Console application that demonstrates the classes, the collection operations, the review workflow, searching and sorting, and hash-based retrieval by documentation ID, tree-based ordered retrieval, priority review, and the follow-up graph working together.

### Tests
- `DocumentationSystemTest.java`: Six tests for integrated workflows and a long sequence with a hand-calculated final state.
- `DocumentationSystemValidatorTest.java`: Six tests that create a defect on purpose, check that the validator reports it, and check the repair.
- `SystemFailureRecoveryTest.java`: Six tests for rejected operations that must leave the system unchanged, and for a rebuild that repairs several defects at once.
- `SystemTestSupport.java`: Helper that builds the sample system for the three classes above (it contains no tests).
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
- `BinaryHeapTest.java`: Six tests for the heap, including empty and null rules, the root being inspected without removal, ascending, descending and random insertion keeping the heap property, removal order, removal from any position, and null rejection.
- `ReviewEntryTest.java`: One test for the priority rule (rating, then submission order, then ID) and for invalid entries.
- `PriorityReviewServiceTest.java`: Seven tests for the priority review service, including a seven-record exact processing order with ties, submission rules, status changes, empty-queue exceptions, rating changes, synchronization with the collection, and the priority summary.
- `AdjacencyListGraphTest.java`: Four tests for the graph: an empty graph and added vertices, directed edges and neighbor order, duplicate edges, self-loops and missing vertices, and removing a vertex with its incident edges.
- `GraphAlgorithmsTest.java`: Seven tests for traversal and path analysis on a known eight-vertex graph with exact BFS and DFS orders, a cycle, an isolated vertex and a separate component, a missing start vertex, reachable and unreachable destinations, valid shortest paths, and a 20,000-vertex chain.
- `FollowUpServiceTest.java`: Five tests for the follow-up service: same-student rule, date rule, shortest chains and loop rejection, removal through the service including the PENDING rule, and detection of a stale vertex or a broken date order.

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
| Operation | Description |
|---|---|
| `add(documentation)` | Adds a record to the array, the hash index and the tree. Rejects null records and duplicate IDs. |
| `get(index)` | Returns the record at a specified position. Throws IndexOutOfBoundsException for an invalid index. |
| `findById(id)` | Uses the hash index. Returns the matching record or null if no matching record exists. |
| `lookupById(id)` | Uses the hash index. Returns the record (or null) and the number of `equals` checks made. |
| `indexStatistics()` | Returns the index capacity, load factor, resize count, collisions and longest chain. |
| `updateRating(id, rating)` | Updates the rating of an existing record. Returns false if the ID is not found. Rejects ratings outside 1 to 10 when a matching record exists. |
| `remove(id)` | Removes a record by ID from the array, the hash index and the tree. Returns false if the ID is not found. Throws IllegalStateException if the record is PENDING review. |
| `recordsInIdOrder()` | Uses the tree. Returns the records in ascending ID order without changing the array. |
| `recordsInIdRange(low, high)` | Uses the tree. Returns the records with IDs from low to high, in ID order. |
| `lowestIdRecord()`, `highestIdRecord()` | Use the tree. Return the record with the lowest or highest ID. Throw NoSuchElementException if the collection is empty. |
| `idTreeHeight()`, `idTreeSize()` | Return the height and node count of the tree. |
| `idTreePreorder()`, `idTreePostorder()`, `idTreeLevelOrder()` | Return the records in that traversal order. |
| `idTreeIsConsistent()` | Checks that the tree is a valid binary search tree holding the same records as the array. |
| `displayRecords()` | Displays all stored records or a message if the collection is empty. |
| `calculateAverageRating()` | Returns the average rating as a double or 0.0 if the collection is empty. |
| `size()` | Returns the number of stored records. |
| `isEmpty()` | Returns whether the collection is empty. |

## Documentation Review Workflow (FR-07)
Records are submitted for review and reviewed in the order they were submitted.

- The workflow uses a queue because the oldest submission must be reviewed first. A stack would review the newest first, and a deque offers two-ended access that this workflow does not need.
- `DocumentationQueue` is a singly linked queue with head, tail, and size. New records join the rear and the oldest record is removed from the front. It has no fixed capacity.
- The queue holds references to the same Documentation objects stored in `DocumentationCollection`, so a status change is visible everywhere.
- A record moves only from NOT_SUBMITTED to PENDING to REVIEWED. Submitting a missing, pending, or reviewed record is rejected.
- Peeking at or processing an empty queue throws NoSuchElementException without changing anything.
- This workflow stays strictly first-in, first-out. Milestone 8 adds a separate priority review path (see below). A record is submitted to one or the other, and its PENDING status prevents it from being submitted twice.

### Review Operations
| Operation | Description |
|---|---|
| `submitForReview(id)` | Finds the record, rejects missing, pending, or reviewed records, adds it to the rear of the queue, and sets it to PENDING. |
| `peekNext()` | Returns the oldest pending record without removing it. Throws NoSuchElementException if empty. |
| `processNext()` | Removes the oldest pending record, sets it to REVIEWED, and returns it. Throws NoSuchElementException if empty. |
| `size()` | Returns the number of records waiting for review. |
| `isEmpty()` | Returns whether no records are waiting. |
| `displayQueue()` | Displays pending records from oldest to newest or a message if none are waiting. |

## Searching and Sorting (FR-03 and FR-04)
Milestone 5 revises FR-03 (search documentation) and FR-04 (sort documentation).

### Search by documentation ID
| Algorithm | Works on | Requirement | Time |
|---|---|---|---|
| Sequential search | The stored collection, in stored order | None | O(1) best, O(n) average and worst |
| Binary search | An array sorted by documentation ID | Sorted by ID, no null elements, confirmed with `requireSortedById` | O(1) best, O(log n) average and worst |

- Both return the matching record or a not-found result, plus the number of comparisons.
- A zero or negative ID is treated as not found.
- Binary search does not re-check the order, because that would cost O(n). The caller confirms the order once.

### Sort
| Algorithm | Time (best / average / worst) | Extra space | Stable |
|---|---|---|---|
| Insertion sort | O(n) / O(n²) / O(n²) | O(1) for sorting work; O(n) including the input copy | Yes |
| Merge sort | O(n log n) / O(n log n) / O(n log n) | O(n) | Yes |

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
| Operation | Resizable array | Hash index |
|---|---|---|
| Lookup by ID | O(1) best, O(n) average and worst | Expected O(1), worst O(n) |
| Insert | O(1) amortized | Expected amortized O(1) with controlled load and resizing; worst case O(n) |
| Removal by ID | O(n) | Expected O(1), worst O(n) |
| Full traversal | O(n) | O(n + capacity) |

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
| Traversal | Order | Time | Extra space |
|---|---|---|---|
| Preorder | Record, left, right | O(n) | O(h) |
| Inorder | Left, record, right (ascending IDs) | O(n) | O(h) |
| Postorder | Left, right, record | O(n) | O(h) |
| Level order | By depth, left to right (queue) | O(n) | O(w), the widest level |

### Tree Complexity
| Operation | Balanced tree | Worst case (skewed tree) |
|---|---|---|
| Insert, find, remove | O(log n) | O(n) |
| Minimum, maximum | O(log n) | O(n) |
| Range retrieval | O(h + k) for k records returned | O(n) |
| Any traversal | O(n) | O(n) |
| Space | O(n) nodes | O(n) |

The height h decides the cost of insert, find and remove. Removal from the combined collection is still O(n), because the array must shift records.

## Priority Review Scheduling (FR-10)
Milestone 8 adds FR-10: review the documentation with the lowest ratings first.

- **Structure:** a custom array-based binary min-heap (`BinaryHeap`). Java's `PriorityQueue` is not used. The heap is a complete binary tree stored in an `ArrayList`. For index i, the parent is `(i - 1) / 2`, the left child is `2i + 1` and the right child is `2i + 2`.
- **Priority rule:** lowest rating first. If the ratings are equal, the record submitted to the priority queue earlier. If both are equal, the lower documentation ID. Dates are not used, because they are stored as plain text.
- **What the heap stores:** `ReviewEntry` objects. Each holds a reference to the same `Documentation` object that the collection holds (not a copy), the rating the record had when it was queued, and its submission number. An entry cannot change, so it cannot end up in the wrong place in the heap.
- **Submitting:** the record is found and checked, an entry is added, and the record becomes PENDING. A missing, PENDING or REVIEWED record is rejected.
- **Processing:** the root entry is removed and `completeReview()` is called on its record, which becomes REVIEWED. The record stays in the collection.
- **Empty queue:** `PriorityReviewService.peekNext` and `processNext` throw NoSuchElementException, as the Milestone 4 review service does. `BinaryHeap.peek` and `removeRoot` return null.
- **Changing a rating:** `PriorityReviewService.updateRating` validates the new rating through the collection, removes the old entry, and adds a new entry with the new rating and the original submission number.
- **Synchronization:** the collection owns the records and their status. A PENDING record cannot be removed from the collection, so the queue never refers to a removed record. `isConsistent()` checks the heap property, that every entry's record is in the collection and PENDING, that no record is queued twice, and that every entry's rating matches its record.
- **Relationship to the FIFO queue:** the heap supplements the Milestone 4 queue and does not replace it.
- **Fairness:** records with the same rating are reviewed first come, first served. A record with a high rating can wait while lower-rated records keep arriving (starvation). Aging is not implemented.

### Priority Review Operations
| Operation | Description |
|---|---|
| `submitForPriorityReview(id)` | Finds the record, rejects missing, pending or reviewed records, adds an entry to the heap, and sets the record to PENDING. |
| `peekNext()` | Returns the highest-priority pending record without removing it. Throws NoSuchElementException if empty. |
| `processNext()` | Removes the highest-priority pending record, sets it to REVIEWED, and returns it. Throws NoSuchElementException if empty. |
| `updateRating(id, rating)` | Changes the rating through the collection and, if the record is queued, replaces its entry. Returns false if the ID is not found. An invalid rating is rejected and nothing changes. |
| `pendingInPriorityOrder()` | Returns the waiting records in the order they would be reviewed, from a sorted copy. The queue is not changed. |
| `displayPending()` | Displays the waiting records in priority order, or a message if none are waiting. |
| `size()`, `isEmpty()` | Number of waiting records, and whether there are none. |
| `isConsistent()` | Checks that the queue agrees with the collection. |

### Priority Review Complexity
n is the number of records waiting in the priority queue.

| Operation | Binary heap | Unsorted list (comparison) | FIFO queue |
|---|---|---|---|
| Add | O(log n) | Θ(1) amortized | Θ(1) |
| Inspect next | Θ(1) | Θ(n) | Θ(1) |
| Remove next | O(log n) | Θ(n) | Θ(1) |
| Process all n records | O(n log n) | Θ(n²) | Θ(n) |
| Change a queued rating | O(n) | Θ(n) | Not supported |

The heap stores Θ(n) references and does not copy the records. Changing a rating costs O(n) because the heap does not say where an arbitrary entry is, so it has to be found by scanning. `pendingInPriorityOrder` sorts a copy, which takes O(n log n) time and Θ(n) extra space.

## Follow-Up Graph and Connected Data (FR-11)
Milestone 9 adds FR-11: connect documentation records that follow up on earlier records, and answer questions about the chains they form.

- **Model:** each vertex is a documentation ID. A directed edge from A to B means that record B is a follow-up to record A. The graph is directed and unweighted. Self-loops and duplicate edges are not allowed.
- **Representation:** an adjacency list (`AdjacencyListGraph`): a `LinkedHashMap` from each vertex to a `LinkedHashSet` of its outgoing neighbors. The graph is sparse, so a list stores only the existing links, while an adjacency matrix would need a cell for every pair of records. Neighbors come back in insertion order, so traversal orders are repeatable.
- **Rules for a follow-up link:** both records exist in the collection; both belong to the same student; the follow-up is dated the same day as, or later than, the original (dates must be yyyy-MM-dd); a record cannot follow itself; and a link that would close a loop is rejected. The graph class itself allows cycles, and the traversals handle them.
- **Traversal:** breadth-first search uses a queue and marks a vertex when it is queued. Depth-first search uses an explicit stack of neighbor iterators, so a long chain of follow-ups cannot cause a stack overflow. Both visit each reachable vertex once.
- **Analysis feature:** whether a chain of follow-ups leads from one record to another, the shortest chain (fewest links, found with BFS and rebuilt from predecessor links), and every record that follows from a given record. When there is no connection, the answers are `false` or an empty list.
- **Synchronization:** the collection owns the records and the graph stores only IDs. Records must be removed through `FollowUpService.removeRecord()`, which removes the record from the collection and its vertex and edges from the graph. A PENDING record cannot be removed, and then the graph is not changed. `isConsistent()` checks that the graph agrees with the collection.
- **Relationship to the other structures:** the graph supplements the hash index and the tree. It does not replace them.

### Follow-Up Operations
| Operation | Description |
|---|---|
| `addRecord(id)` | Registers a record from the collection as a vertex without any link. |
| `addFollowUp(original, followUp)` | Adds the link after checking the rules. Returns false if the link exists. Throws IllegalArgumentException if a rule is broken. |
| `removeFollowUp(original, followUp)` | Removes one link. The records stay. |
| `removeRecord(id)` | Removes the record from the collection and its vertex and links from the graph. Throws IllegalStateException for a PENDING record and leaves the graph unchanged. |
| `followUpsOf(id)` | The records that directly follow a record. |
| `hasFollowUpChain(from, to)` | True if a chain of follow-ups leads from one record to the other. |
| `shortestChain(from, to)` | The chain with the fewest links, or an empty list. |
| `allFollowUpsOf(id)` | Every record that follows from a record, in BFS order. |
| `breadthFirstIds(id)`, `depthFirstIds(id)` | The IDs in traversal order. |
| `isConsistent()` | Checks that the graph agrees with the collection. |

### Graph Complexity
V is the number of vertices and E is the number of edges. "Expected" refers to hash-based lookup.

| Operation | Time | Notes |
|---|---|---|
| Add vertex | Θ(1) expected | |
| Add edge | Θ(1) expected | |
| Check edge | Θ(1) expected | |
| Retrieve neighbors | Θ(1 + d) | d is the out-degree; a copy is returned |
| Remove vertex | Θ(V) expected | Every list is checked for edges that end at the vertex |
| BFS or DFS | Θ(V + E) | Over the reachable part of the graph |
| Reachability or shortest chain | O(V + E) | One BFS |
| Add a follow-up | O(V + E) | Includes the loop check |
| `isConsistent()` | O(V + E(V + E)) | One reachability search per edge |

Graph storage is Θ(V + E). BFS needs a visited set and a queue (O(V)). DFS needs a visited set and a stack of iterators over neighbor snapshots (O(V + E)). A traversal reaches only the part of the graph connected to its start vertex. See `docs/Milestone9_ComplexityAnalysis.md`.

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

| Operation | Best Case | Worst Case |
|---|---|---|
| `size()` | O(1) | O(1) |
| `isEmpty()` | O(1) | O(1) |
| `get()` | O(1) | O(1) |
| `add()` successful | O(1) expected, amortized | O(n) |
| `findById()` | O(1) | O(n) |
| `updateRating()` | O(1) | O(n) |
| `remove()` successful | O(n) | O(n) |
| `displayRecords()` | O(1) if empty | O(n) |
| `calculateAverageRating()` | O(1) if empty | O(n) |

Since Milestone 7, `add()` and `remove()` also update the tree, which costs O(h) (O(log n) for a balanced tree, O(n) for a skewed one). The documented time for `add()` and `remove()` does not get worse, because the worst case was already O(n). Since Milestone 6, the duplicate-ID check and `findById()` use the hash index, so their expected time is O(1). In Milestone 5 and earlier they scanned the array, so a successful `add()` was O(n). The worst case is still O(n) because a resize, or many keys landing in one chain, takes linear time. `remove()` stays O(n) because the array shifts records after the removed one.

Most operations require O(1) auxiliary space. Resizing temporarily requires O(n) auxiliary space.

### Review Queue Complexity
For `DocumentationQueue`, n represents the number of records waiting in the queue.

| Operation | Complexity | Reason |
|---|---|---|
| enqueue | O(1) | Links one node after the tail. |
| peek | O(1) | Reads the head node. |
| dequeue | O(1) | Moves the head forward. |
| `size()`, `isEmpty()` | O(1) | Size is stored in a field. |
| `clear()` | O(1) | Resets head, tail, and size. |
| `displayQueue()` | O(n) | Visits each waiting node once. |

The queue uses O(n) space, with one node per waiting record. There is no resizing, so enqueue, peek, dequeue, size, isEmpty, and clear have O(1) worst-case time complexity. Displaying the queue requires O(n) time and O(1) auxiliary space.

The `submitForReview(id)` method also looks up the record by ID. Since Milestone 6 it uses the hash index, so the expected time is O(1) and the worst case is O(m), where m represents the number of stored documentation records. Processing the next record requires O(1) time.

See the Milestone 3 Complexity Analysis, the Milestone 4 Report, the Milestone 5 Search and Sorting documents, and the Milestone 6 Performance Analysis for additional explanations.

## Testing
The application has 134 automated JUnit 5 tests. All 134 tests passed in BlueJ with zero errors and zero failures.

| Test Class | Number of Tests | Result |
|---|---|---|
| StudentSearchTest | 8 | Passed |
| DomainModelTest | 17 | Passed |
| DocumentationCollectionTest | 9 | Passed |
| DocumentationQueueTest | 7 | Passed |
| DocumentationReviewServiceTest | 5 | Passed |
| DocumentationSearchTest | 6 | Passed |
| DocumentationSorterTest | 6 | Passed |
| ChainedHashMapTest | 8 | Passed |
| DocumentationIndexTest | 6 | Passed |
| DocumentationTreeTest | 11 | Passed |
| DocumentationTreeIntegrationTest | 3 | Passed |
| BinaryHeapTest | 6 | Passed |
| ReviewEntryTest | 1 | Passed |
| PriorityReviewServiceTest | 7 | Passed |
| AdjacencyListGraphTest | 4 | Passed |
| GraphAlgorithmsTest | 7 | Passed |
| FollowUpServiceTest | 5 | Passed |
| DocumentationSystemTest | 6 | Passed |
| DocumentationSystemValidatorTest | 6 | Passed |
| SystemFailureRecoveryTest | 6 | Passed |
| **Total** | **134** | **All Passed** |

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
- A new heap being empty, with null results for `peek` and `removeRoot`.
- The first heap element becoming the root, and `peek` not removing it.
- The heap property holding after every insertion in ascending, descending and random order, and the heap growing past its starting capacity.
- Removal returning elements in comparator order, with the size falling by one each time.
- Removing a heap element from the middle and from the root, with the exact array contents and the heap property checked, and a missing value changing nothing.
- A null comparator and a null element being rejected.
- The priority rule: a lower rating wins, equal ratings use the earlier submission, and only then the lower ID.
- Seven records with tied ratings being processed in the exact documented order.
- Priority submission being rejected for missing, PENDING and REVIEWED records, including a record already waiting in the FIFO queue.
- Inspection not removing, and processing marking the same object REVIEWED.
- The empty priority queue throwing NoSuchElementException.
- A rating change reordering a queued record, keeping its submission order, rejecting an invalid rating without changing anything, and handling a missing ID.
- A PENDING record not being removed from the collection, and `isConsistent()` reporting a rating changed directly in the collection.
- The priority summary listing records in priority order without changing the queue.
- A new graph being empty, vertices being added and duplicates ignored, and null vertices rejected.
- Edges being directed (A to B does not give B to A), with neighbors returned in insertion order and the counts correct.
- A duplicate edge being ignored, and self-loops and missing vertices being rejected without changing the graph.
- Removing a vertex removing its incoming and outgoing edges and keeping the graph valid.
- Exact breadth-first and depth-first orders on a known eight-vertex graph under the insertion-order rule.
- A cycle not causing endless traversal, an isolated vertex returning only itself, another component not being visited, and a missing start vertex being rejected.
- Reachable and unreachable destinations, shortest paths that start and end at the requested vertices and use real edges, a vertex reaching itself, and a path in a graph with a cycle.
- Depth-first search on a chain of 20,000 vertices completing without a stack overflow.
- Follow-ups between different students, a follow-up dated earlier than the original, and a loop being rejected, with equal dates allowed.
- Shortest follow-up chains and all follow-ups of a record, and the follow-up records being the same objects as in the collection.
- Removing a record through the follow-up service removing its vertex and links, and a PENDING record not being removed and leaving the graph unchanged.
- `isConsistent()` detecting a record removed directly from the collection and a date changed after linking.

Fictional student information is used in the tests and application demonstration.

## Performance Experiment (Milestone 5)
`DocumentationPerformanceExperiment` compares sequential search with binary search, and insertion sort with merge sort, on documentation records.

- **Search:** five input sizes (100, 500, 1,000, 2,000, 5,000) and four targets (beginning, middle, end, missing). Comparison counts are recorded. Each result is checked before it is recorded.
- **Sort:** the same five sizes with random, already-sorted and reverse-sorted input, and three timed trials per condition. Comparisons, moves, maximum recursion depth and elapsed time are recorded. Each sorted result is verified before it is recorded.
- The experiment uses a fixed random seed, a warm-up before timing, and one source dataset shared by both algorithms in each condition.

Selected results at 5,000 records:

| Measure | Sequential search | Binary search |
|---|---|---|
| Comparisons, middle target | 2,501 | 12 |
| Comparisons, missing target | 5,000 | 13 |

| Input | Insertion sort comparisons | Merge sort comparisons | Insertion sort time | Merge sort time |
|---|---|---|---|---|
| Random | 6,150,535 | 55,220 | 49.771 ms | 1.358 ms |
| Already sorted | 4,999 | 32,004 | 0.072 ms | 0.806 ms |
| Reverse sorted | 12,497,500 | 29,804 | 105.673 ms | 0.715 ms |

Counts are exact. Times were measured on one computer and vary from run to run. See the Milestone 5 Performance Analysis for the full interpretation and recommendation.

## Retrieval Experiment (Milestone 6)
`DocumentationLookupExperiment` compares sequential search with the hash index for retrieving a record by ID.

- Five input sizes (100, 500, 1,000, 2,000, 5,000) and four targets (beginning, middle, end, missing). The IDs are 1 to n, and both methods use the same IDs.
- Comparison counts are exact. Timing uses three trials per case, each with 10,000 lookups after a warm-up, and reports average nanoseconds per lookup.
- The table statistics (capacity, load factor, resizes, collisions, longest chain) are recorded at each size.
- The experiment was run twice. The results below and the analysis use the second run. The first run is kept as `Milestone6_RetrievalResults_Run1.csv`.

Selected results at 5,000 records:

| Target | Sequential comparisons | Hash equals checks | Sequential time | Hash time |
|---|---|---|---|---|
| Middle | 2,501 | 1 | about 1,663 ns | about 20 ns |
| End | 5,000 | 1 | about 2,880 ns | about 27 ns |
| Missing | 5,000 | 0 | about 3,032 ns | about 16 ns |

Limits of the results: the IDs are consecutive, so the table had no collisions (longest chain 1) and this is the best case for hashing. Hash lookup was not faster for the first record, and timings at small sizes were noisy and differed between the two runs. The timed hash lookup also scans its bucket a second time to count comparisons. See the Milestone 6 Performance Analysis for the full interpretation and recommendation.

## Tree-Shape Experiment (Milestone 7)
`DocumentationTreeExperiment` compares trees built from the same records in ascending, descending and random insertion order.

- Five input sizes (100, 500, 1,000, 2,000, 5,000). The IDs are the even numbers 2 to 2n, so a missing ID can be searched for. Random order uses a shuffle with a fixed seed (42).
- Four search conditions: smallest, middle, largest and missing ID.
- The tree height and the number of nodes examined are exact. Timing uses 2,000 warm-up searches per condition, then three trials of 10,000 searches each, and reports average nanoseconds per search.
- Each result is checked before it is recorded. The results are in `Milestone7_TreeResults.csv`.

Selected results at 5,000 records (unsuccessful search for a missing ID):

| Insertion order | Tree height | Nodes examined | Average time |
|---|---|---|---|
| Ascending | 4,999 | 2,502 | about 22,831 ns |
| Descending | 4,999 | 2,500 | about 23,750 ns |
| Random | 25 | 14 | about 31 ns |

For 5,000 records the smallest possible height is 12. Ascending and descending insertion gave a height of n - 1 at every size, so the tree was a chain. Random insertion kept the height at 25 or less.

Limits of the results: the experiment ran on one computer, and times varied between trials (for example, the three ascending-largest trials at 500 records ranged from 1,938 to 2,849 ns). Some one-node searches took less than 1 ns, which is a measurement limit and not a real result. The nodes-examined counts are exact and are the more reliable evidence. In this project, documentation IDs are assigned in increasing order, which is the ascending case. See the Milestone 7 Performance Analysis for the full interpretation and recommendation.

## Priority Review Experiment (Milestone 8)
`PriorityReviewExperiment` compares the binary heap with an unsorted list that finds the highest-priority entry by scanning.

- Five input sizes (100, 500, 1,000, 2,000, 5,000) and three trials per size. Ratings are random values from 1 to 10 from a fixed seed, so many records tie.
- Both structures receive the same entries and use the same priority rule. The program checks that both remove the records in the same order (`same_order` was true in every row).
- Insertion, 1,000 inspections of the next record, and removal of all records are timed separately with `System.nanoTime()`. The records are created before any timer starts, and a warm-up run is discarded.
- A checksum is used to reduce the risk of the JVM optimizing away the measured operations. A checksum does not guarantee that all JVM optimizations are prevented.
- The experiment was run twice. The averages and the chart use the second run.

Average workload time (insert all, inspect 1,000 times, remove all), second run:

| Records | Binary heap | Unsorted list |
|---:|---:|---:|
| 100 | 0.1123 ms | 0.7771 ms |
| 500 | 0.3732 ms | 4.5196 ms |
| 1,000 | 0.5175 ms | 10.7533 ms |
| 2,000 | 0.8945 ms | 28.9389 ms |
| 5,000 | 2.4782 ms | 153.0723 ms |

At 5,000 records, removing every record took about 2.01 ms with the heap and about 108.45 ms with the list. The list was faster at inserting (about 0.27 ms against 0.43 ms), because it only appends.

Limits of the results: the heap was always measured before the list in each trial, so the JVM may have been warmer for the list. The experiment ran on one computer with three trials per size, and times varied between the two runs. The 1,000 repeated inspections are an arbitrary choice that favors the heap, so the removal times are also reported. Ratings from 1 to 10 produce many ties, and sorted or reverse-sorted ratings were not tested. See the Milestone 8 Performance Analysis for the full interpretation and recommendation.

## Graph Performance Experiment (Milestone 9)
`GraphPerformanceExperiment` measures breadth-first and depth-first search on directed graphs of increasing size.

- Five sizes (100, 500, 1,000, 2,000, 5,000 vertices). Each size has a sparse graph with E = 2V edges and a denser graph with E = 10V edges, and three trials per algorithm. Both conditions are sparse in the formal sense, because the edge count grows linearly with V; the second is called denser because it has five times as many edges per vertex.
- Graph generation: every vertex from 1 upward gets one edge from a randomly chosen earlier vertex, so all vertices are reachable from vertex 0, and random edges are added until the graph has exactly E edges. A fixed seed makes the graphs repeatable.
- BFS and DFS both start at vertex 0 of the same graph. A trial runs the algorithm 20 times and divides the time by 20. The order of the two algorithms alternates between trials, and a warm-up run is discarded.
- The program records the total time (`System.nanoTime()`), the vertices processed and the edges examined, and a checksum. In every row, the vertices processed equal V and the edges examined equal E.
- A checksum is used to reduce the risk of the JVM optimizing away the measured work. A checksum does not guarantee that all JVM optimizations are prevented.

Average time per traversal (3 trials):

| Vertices | BFS sparse | BFS denser | DFS sparse | DFS denser |
|---:|---:|---:|---:|---:|
| 100 | 0.0510 ms | 0.0712 ms | 0.0596 ms | 0.0970 ms |
| 500 | 0.1926 ms | 0.3624 ms | 0.2800 ms | 0.3867 ms |
| 1,000 | 0.3547 ms | 0.8210 ms | 0.4367 ms | 0.9572 ms |
| 2,000 | 0.9873 ms | 1.2596 ms | 0.9382 ms | 1.8128 ms |
| 5,000 | 2.0417 ms | 3.9666 ms | 2.2754 ms | 5.1587 ms |

Time rose roughly in proportion to V + E. The denser graphs have five times the edges but took about 1.3 to 2.3 times as long as the sparse graphs, because each vertex also costs time. DFS was slower than BFS on the denser graphs.

Limits of the results: one random graph per size and density, every vertex reachable from the start, one run on one computer, and timings that varied between trials (in 12 of 20 configurations the slowest trial was more than 25 percent slower than the fastest). Only the adjacency list was measured, so representations were not compared. See the Milestone 9 Performance Analysis for the full interpretation.

## How to Run

### Run the Application
1. Open the project in BlueJ. If starting from the GitHub source files, create a BlueJ project and import the Java files from the `src` folder.
2. Make sure all thirty-two source files are included in the project: Student, ContentArea, Documentation, ReviewStatus, DocumentationCollection, DocumentationQueue, DocumentationReviewService, StudentSearch, DocumentationSearchResult, DocumentationSearch, DocumentationOrderings, DocumentationSortResult, DocumentationSorter, DocumentationPerformanceExperiment, SimpleMap, ChainedHashMap, DocumentationIndex, DocumentationIndexStatistics, DocumentationLookupExperiment, DocumentationTree, DocumentationTreeExperiment, BinaryHeap, ReviewEntry, PriorityReviewService, PriorityReviewExperiment, Graph, AdjacencyListGraph, TraversalResult, GraphAlgorithms, FollowUpService, GraphPerformanceExperiment, and StudentDocumentationApp.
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
- Priority review: an empty priority queue, seven records submitted with tied ratings, the next record inspected without removal, the pending records in priority order, equal ratings ordered by submission, a rating change that moves a record to the front, removal of a pending record being refused, a FIFO submission being refused for a record already queued, and all records processed in priority order.
- Follow-up graph: an empty graph, seven records with five follow-up links and two unlinked records, the neighbors of a record, breadth-first and depth-first orders, reachability, shortest chains and the no-chain case, rejected links (a loop, an earlier date, a different student, a record following itself, a missing record), a missing start vertex, removal of a pending record being refused, removal through the follow-up service, and the graph being checked against the collection.
- Two optional questions (a documentation ID to search for, and a sort order). Press Enter at each question to skip it.
- Confirming that the stored collection and the review queue are unchanged by searching and sorting.
- Inspecting the next record without removing it.
- Processing records in first-in, first-out order.
- Confirming all records remain in the collection with the REVIEWED status.
- Handling an empty review queue.
- Removing a documentation record and confirming that the hash index and the tree agree.
- Searching for a student by ID.

### Run the Tests
1. Make sure the twenty JUnit 5 test classes from the `test` folder (and the helper `SystemTestSupport.java`) are included in the BlueJ project.
2. Compile the project.
3. Right-click each test class and select Test All, or use the Run Tests option to run all test classes.
4. Verify that all 134 tests pass with zero errors and zero failures.

### Run the Performance Experiment
1. Compile the project.
2. Right-click `DocumentationPerformanceExperiment` and select `void main(String[] args)`.
3. The terminal shows the search table and the sort averages. The program writes `Milestone5_SearchResults.csv`, `Milestone5_SortResults.csv` and `Milestone5_SortSummary.csv` to the BlueJ project folder. The copies in the `results/` folder are the files from the run reported here.

### Run the Graph Performance Experiment
1. Compile the project.
2. Right-click `GraphPerformanceExperiment` and select `void main(String[] args)`.
3. The terminal shows the results as CSV. The program writes `graph_performance_results.csv` to the BlueJ project folder. The copy in the `results/` folder, renamed `Milestone9_GraphResults.csv`, is the file from the run reported here.

### Run the Priority Review Experiment
1. Compile the project.
2. Right-click `PriorityReviewExperiment` and select `void main(String[] args)`.
3. The terminal shows the results as CSV. The program writes `priority_review_results.csv` to the BlueJ project folder. The copy in the `results/` folder is the file from the run reported here.

### Run the Tree-Shape Experiment
1. Compile the project.
2. Right-click `DocumentationTreeExperiment` and select `void main(String[] args)`.
3. The terminal shows the results. The program writes `Milestone7_TreeResults.csv` to the BlueJ project folder. The copy in the `results/` folder is the file from the run reported here.

### Run the Retrieval Experiment
1. Compile the project.
2. Right-click `DocumentationLookupExperiment` and select `void main(String[] args)`.
3. The terminal shows the comparison table. The program writes `Milestone6_RetrievalResults.csv` and `Milestone6_TableStats.csv` to the BlueJ project folder. The copies in the `results/` folder are the files from the run reported here.

## Milestone 10 Experiments

### Before-and-after comparison: find by ID
`OptimizationComparisonExperiment` compares finding a record by ID with a linear scan of the array (the approach used before the index) and with the hash index added in Milestone 6. It does not claim that the index is new in Milestone 10; it measures the existing optimization again on the final system.

- Five sizes (1,000, 2,500, 5,000, 10,000, 20,000 records) with shuffled IDs, built once per size and outside the timed region.
- The same 1,000 queries for both versions (900 IDs that exist, 100 that do not). The program checks that both versions give the same answer for every query before timing.
- Two warm-up trials are discarded; seven trials are recorded. Medians and ranges are reported.

Median time for 1,000 lookups (7 trials):

| Records | Linear scan | Hash index | Speedup |
|---:|---:|---:|---:|
| 1,000 | 0.4784 ms | 0.2063 ms | 2.3x |
| 2,500 | 1.3578 ms | 0.1540 ms | 8.8x |
| 5,000 | 2.3048 ms | 0.3329 ms | 6.9x |
| 10,000 | 3.5462 ms | 0.2352 ms | 15.1x |
| 20,000 | 21.5449 ms | 0.2213 ms | 97.4x |

The linear scan grew with the number of records and the hash index stayed nearly flat. The growth of the linear scan is not smooth (it rose about 6 times from 10,000 to 20,000 records), the ranges are wide at small sizes, and one computer was used, so the speedup should be quoted with its range and not as an exact rate.

### Supplemental system experiment
`SystemPerformanceExperiment` measures full-system validation, rebuilding the index and tree, rebuilding everything and validating, and 1,000 integrated workflows (add a record, link it, submit it for priority review, change its rating, process the next review) at the same five sizes, with 2 warm-up and 7 recorded trials.

Median of 7 trials (ms):

| Records | Validate | Rebuild index and tree | Rebuild all and validate | 1,000 workflows |
|---:|---:|---:|---:|---:|
| 1,000 | 3.78 | 0.35 | 3.79 | 10.81 |
| 2,500 | 5.92 | 0.58 | 7.17 | 6.59 |
| 5,000 | 25.70 | 3.54 | 27.94 | 9.63 |
| 10,000 | 16.72 | 3.59 | 22.31 | 11.27 |
| 20,000 | 47.47 | 9.30 | 51.37 | 11.74 |

Validation and rebuilding grew with the number of records overall, but not steadily (5,000 records was slower than 10,000 for validation, with a wide range). The workflow time did not rise visibly. The follow-up graph used short chains, which is the favorable case for the validator's loop check. See the Milestone 10 Report for the interpretation and limits.

### Run the Integrated Demonstration
1. Compile the project.
2. Right-click `IntegratedSystemDemo` and select `void main(String[] args)`.
3. The terminal shows the workflows, one controlled defect, the validator's report and the repair. The output from the run reported here is in `docs/Milestone10_ApplicationOutput.txt`.

### Run the Milestone 10 Experiments
1. Compile the project.
2. Right-click `OptimizationComparisonExperiment` (or `SystemPerformanceExperiment`) and select `void main(String[] args)`.
3. Each program prints its results and writes two CSV files to the BlueJ project folder (`Milestone10_OptimizationResults.csv` and `Milestone10_OptimizationSummary.csv`, or `Milestone10_SystemResults.csv` and `Milestone10_SystemSummary.csv`). The copies in the `results/` folder are the files from the run reported here. Run the programs one at a time so the console output of each can be saved separately.

## Milestone 10 Documentation
- [Final Project Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/FinalProjectReport.docx)
- Release: **RC1** (Release Candidate 1, version tag 10.0). [Release Notes](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/RELEASE_NOTES.md) and [Release Review](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_ReleaseReview.md)
- [Milestone 10 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10Report.docx)
- [Architecture Diagram](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_ArchitectureDiagram.png)
- [System Experiment Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_SystemChart.png)
- [Optimization Comparison Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_OptimizationChart.png)
- [Optimization Comparison Results (raw)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone10_OptimizationResults.csv)
- [Optimization Comparison Summary](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone10_OptimizationSummary.csv)
- [System Experiment Results (raw)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone10_SystemResults.csv)
- [System Experiment Summary](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone10_SystemSummary.csv)
- [Optimization Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_OptimizationOutput.txt)
- [System Experiment Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_PerformanceOutput.txt)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_ApplicationOutput.txt)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone10_AllTestResults.png)
- Quality and security review: Section 14 of the Milestone 10 Report.

### Milestone 10 Limitations
- Changes made directly on an inner structure, not through `DocumentationSystem`, can leave structures out of step. The validator detects this.
- The first-in, first-out order and the follow-up links are not rebuilt; defects there are reported and fixed through the service.
- The ID tree is not balanced, so IDs added in increasing order build a chain.
- `StudentDocumentationApp` does not call `DocumentationSystem`; the coordinator is used by the demonstration, the experiments and the tests.
- Timings come from one computer and seven trials per size, with wide ranges at some sizes. The worst case for the validator (long follow-up chains) was not measured.

## Milestone 9 Documentation
- [Milestone 9 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9Report.docx)
- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9Requirements.md)
- [Graph Design Diagram](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_GraphDiagram.png)
- [Complexity and Design Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_ComplexityAnalysis.md)
- [Performance Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_PerformanceAnalysis.md)
- [Graph Performance Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_GraphChart.png)
- [Graph Performance Results (raw)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone9_GraphResults.csv)
- [Performance Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_PerformanceOutput.txt)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_ApplicationOutput.txt)
- [Regression Testing Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_RegressionEvidence.md)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_AllTestResults.png)
- [Compilation Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone9_Compilation.png)

## Milestone 8 Documentation
- [Milestone 8 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8Report.docx)
- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8Requirements.md)
- [Performance Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_PerformanceAnalysis.md)
- [Priority Performance Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_PriorityChart.png)
- [Priority Review Results (raw, second run)](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/results/Milestone8_PriorityResults.csv)
- [Performance Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_PerformanceOutput.txt)
- [Application Output](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_ApplicationOutput.txt)
- [Heap Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_HeapTestResults.png)
- [Review Entry Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_ReviewEntryTestResults.png)
- [Priority Review Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_PriorityReviewTestResults.png)
- [All Test Results](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_AllTestResults.png)
- [Compilation Evidence](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone8_Compilation.png)

## Milestone 7 Documentation
- [Milestone 7 Report](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7Report.docx)
- [Requirements Update](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7Requirements.md)
- [Performance Analysis](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_PerformanceAnalysis.md)
- [Tree Height Chart](https://github.com/leannd123/StudentDocumentationProgressSystem/blob/main/docs/Milestone7_TreeHeightChart%20%283%29.png)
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
- Dates are stored as text and are not checked for a valid calendar date. The follow-up rules need the form yyyy-MM-dd, and a record with another form cannot be linked.
- `Documentation.toString()` currently displays only the documentation ID, student name, and content area. The application prints its own description of each record when it shows search and sort results.
- `StudentSearch` assumes that the supplied array does not contain null elements.
- The Milestone 2 performance plan for student search (10,000 students, ten repetitions) was not carried out. Milestone 5 measured documentation search and sorting instead.
- The Milestone 5 experiment used five sizes (100 to 5,000), one computer, and three timing trials. Nearly sorted data was not tested, and times vary from run to run.
- The Milestone 4 review workflow is strictly first-in, first-out. Priority review is a separate path. Neither supports withdrawing a pending record, because there is no way to set a status back to NOT_SUBMITTED.
- The hash index covers documentation ID only, uses extra memory, and has to be kept in step with the array. Removing a record is still O(n) because the array shifts records.
- The Milestone 6 experiment used consecutive IDs, which gave no collisions, so it does not show how the hash index behaves with many collisions. Collisions are tested only in the unit tests. Timings at small sizes were noisy, and the timed hash lookup includes a second bucket scan used to count comparisons.
- The tree covers documentation ID only. It does not balance itself, uses extra memory, and has to be kept in step with the array and the hash index. Documentation IDs are normally assigned in increasing order, which is the worst case: the experiment gave a height of n - 1 for ascending insertion. A self-balancing tree would be needed if the collection grows.
- The Milestone 7 experiment used five sizes, one computer, and three timing trials. Timings were variable and some were below 1 ns, so the exact node counts and heights are the stronger evidence. The Milestone 6 and Milestone 7 timings come from different programs and are compared only roughly.
- Recursive tree methods use stack space proportional to the height, so a very tall tree could cause a stack overflow.
- The review workflow assumes that one review service manages the collection and that review statuses are changed only through that service.
- Rating changes for records awaiting priority review must go through `PriorityReviewService.updateRating()`. Updating the rating directly through `DocumentationCollection` can leave a stale priority entry. `isConsistent()` detects this and a test covers it. The design was not changed to prevent it.
- Changing the rating of a queued record is O(n), because the heap must scan to find the entry.
- Starvation is possible in the priority queue: a record with a high rating can wait while lower-rated records keep arriving. There is no aging.
- The priority rule uses the rating only (then submission order and ID). Review date, student and content area are not part of it. Ratings are whole numbers from 1 to 10, so many records tie.
- The Milestone 8 experiment used five sizes, one computer and three timing trials. The heap was always measured before the unsorted list, so the JVM may have been warmer for the second measurement. Timings varied between the two runs.
- Records must be removed through `FollowUpService.removeRecord()`. Removing a record directly through `DocumentationCollection` leaves a stale vertex in the follow-up graph. `isConsistent()` detects this and a test covers it. The design was not changed to prevent it.
- A date changed after a follow-up link was created can break the date order. This is not blocked; `isConsistent()` detects it.
- A follow-up link joins records of the same student only, and it has no reason or skill attached.
- Removing a vertex scans every neighbor list, because no reverse edge structure is kept. `isConsistent()` does one reachability search per edge.
- The graph is directed and unweighted. No cycle-detection algorithm, topological sort, weighted-path algorithm or adjacency matrix was implemented.
- The Milestone 9 experiment used one random graph per size and density, with every vertex reachable from the start vertex, one run on one computer and three trials per configuration. Timings varied noticeably between trials.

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
- Aging, so that records that have waited a long time move forward in the priority queue.
- A priority queue that tracks each entry's position, so a priority change does not need a scan.
- Urgent review using a deque.
- Withdrawing a pending record from the review queue.
- A reverse (incoming) edge structure in the graph, so removing a record does not scan every list.
- Notifying the graph when a record is removed from the collection, so a stale vertex cannot occur.
- Connected-component analysis to group related follow-up records into series.

## AI Use Disclosure

**Milestone 9:** I used ChatGPT to review my proposed graph designs, compare their suitability for my project, review my Java implementation, identify potential issues, check my complexity and performance analyses, and verify alignment with the assignment requirements. I developed the graph design, implementation, automated tests, and documentation. I compiled the project in BlueJ, ran all 116 automated tests, and conducted the graph performance experiment. All reported measurements and execution evidence came from my own runs.

**Milestone 10:** I used ChatGPT to review my Java code, identify potential implementation issues, explain data structure, and review performance results. I compiled the project, ran all 134 tests in BlueJ, collected the performance measurements on my computer, and verified the release candidate using a separate project copy. I reviewed the final code, verified the results, and approved all the technical decisions and conclusions.

## Author
LeAnn Johnson
