# Milestone 7 Requirements Update

**Student Documentation & Progress System**

## Previous Milestone Feedback

| Milestone | Score          | Notes                                                                            |
| --------- | -------------- | -------------------------------------------------------------------------------- |
| 1         | 30/30          | No revisions required.                                                           |
| 2         | 30/30          | No revisions required.                                                           |
| 3         | 24/30          | Full credit was not earned for Baseline Algorithm and Java Implementation (0/6). |
| 4         | 30/30          | No revisions required.                                                           |
| 5         | Not yet graded | No feedback has been received yet.                                               |
| 6         | Not yet graded | No feedback has been received yet.                                               |

**Revision made after the Milestone 3 score (done in Milestone 5):**

- Repository organization: the current `Documentation.java` and `ReviewStatus.java` were stored outside `src/`, and `src/` held an outdated copy of `Documentation.java`. The outdated copy was removed and both current files were moved into `src/`, so all source files are in one place. The instructor did not say that this was the reason for the lost points in Milestone 3, so this is listed as a correction that was made and not as a confirmed cause.

**Revisions made for Milestone 7:**

- No new written feedback has been received since Milestone 5, so no revision was made in response to new comments.
- The prior-milestone instruction to correct unstable keys, inconsistent comparisons and incorrect equality rules before adding a tree was checked. The tree orders records by `documentationId`, which is a `final`, positive `int`. It is compared with `<`, `==` and `>`, so there is no comparator that could disagree with equality. The hash index from Milestone 6 treats two IDs as the same key under the same rule (`Integer.equals()`), so the tree and the hash index agree on which records are duplicates.
- Existing behavior was kept when the collection was changed. In particular, the Milestone 4 rule that a record waiting in the review queue (PENDING) cannot be removed still holds. The check happens before anything is changed, so a refused removal leaves the array, the hash index and the tree untouched. Its existing test passes, and a new integration test also checks it.
- All earlier tests still pass with the tree added (72 earlier tests plus 14 new ones, 86 in total).

## Functional Requirements

FR-09 is new in this milestone and is implemented and tested. The other requirements are unchanged from Milestone 6.

| ID    | Requirement                                              | Status                     | Progress                                                                                                                                                                                                   |
| ----- | -------------------------------------------------------- | -------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| FR-01 | Manage Student Records                                   | Partially Implemented      | Student information can be created, validated, updated, and searched by ID. A complete student management collection is still needed.                                                                      |
| FR-02 | Add Student Documentation                                | Implemented                | Documentation records include a student, date, content area, skill, notes, rating, and optional media reference. Duplicate documentation IDs are rejected.                                                 |
| FR-03 | Search Documentation                                     | Implemented for ID         | Documentation can be located by documentation ID using sequential search and binary search. Searching by student name, content area, and skill is still planned.                                           |
| FR-04 | Sort Documentation                                       | Implemented                | Documentation can be ordered by rating (highest first), then by documentation ID, using insertion sort and merge sort.                                                                                     |
| FR-05 | Track Student Progress                                   | Partially Implemented      | Ratings can be updated and an overall average rating can be calculated. Individual progress tracking across date ranges is still planned.                                                                  |
| FR-06 | Organize Content Areas and Skills                        | Partially Implemented      | Content areas and skills are represented in documentation records. Additional organization features are planned.                                                                                           |
| FR-07 | Manage Documentation Review Workflow                     | Implemented                | Documentation records can be submitted, inspected, and reviewed in FIFO order. Review statuses are tracked, duplicate submissions are rejected, and pending records cannot be removed from the collection. |
| FR-08 | Retrieve Documentation by ID Using a Key-Based Structure | Implemented in Milestone 6 | A hash index maps each documentation ID to its record, so a record can be retrieved and duplicate IDs can be detected without scanning the whole collection.                                               |
| FR-09 | Tree-Based Ordered Retrieval                             | Implemented in Milestone 7 | A custom binary search tree ordered by documentation ID supplies records in ascending ID order, the lowest and highest ID, and ID ranges without sorting the array (see below).                            |

## FR-09: Tree-Based Ordered Retrieval

**Requirement:** The application shall maintain the documentation records in a binary search tree ordered by unique documentation ID, and shall support insertion, retrieval by ID, removal, display in ascending ID order, the lowest and highest ID, retrieval of an ID range, tree height, and node count.

| Question                        | Answer                                                                                                                                                                                                                                  |
| ------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Purpose                         | Retrieve documentation records in ID order without sorting the collection                                                                                                                                                               |
| Data structure                  | A custom binary search tree (`DocumentationTree`). Java's `TreeMap` and `TreeSet` are not used.                                                                                                                                         |
| Ordering                        | Unique documentation IDs in ascending order                                                                                                                                                                                             |
| Operations                      | Insertion, retrieval, removal, minimum, maximum and range retrieval, plus height and node count                                                                                                                                         |
| Traversals                      | Preorder, inorder, postorder and level order                                                                                                                                                                                            |
| Synchronization                 | The array remains the authoritative copy. The tree and the hash index hold references to the same `Documentation` objects, not copies, and only `DocumentationCollection` changes them.                                                 |
| Validation                      | Duplicate IDs are rejected. Pending records cannot be removed from the collection.                                                                                                                                                      |
| Status                          | Implemented in Milestone 7                                                                                                                                                                                                              |
| Testing                         | 14 new tests; 86 tests pass in total (72 from earlier milestones)                                                                                                                                                                       |
| Project data stored in the tree | `Documentation` records (the same objects that are in the array, not copies)                                                                                                                                                            |
| Ordering key                    | `documentationId`                                                                                                                                                                                                                       |
| Hierarchical relationship       | A record's left subtree holds smaller IDs and its right subtree holds larger IDs. This is an ordering relationship, not a category hierarchy.                                                                                           |
| Insertion behavior              | The new record is compared with the nodes from the root down and attached as a new leaf at the empty position the comparisons lead to. Nothing is moved or rebalanced.                                                                  |
| Retrieval behavior              | `find` follows one path from the root and returns the record, or `null` if no record has that ID.                                                                                                                                       |
| Traversal behavior              | Inorder gives ascending ID order. Preorder, postorder and level order are also provided.                                                                                                                                                |
| Duplicate handling              | A second record with an ID already in the tree is rejected and the original is kept. `DocumentationTree.add` returns `false`. Through the collection, `add` throws `IllegalArgumentException("Duplicate documentation ID")`, as before. |
| Missing-value behavior          | `find` returns `null` and `remove` returns `false`. No exception is thrown. IDs that are zero or negative are treated the same way. `minimum` and `maximum` on an empty tree throw `NoSuchElementException`.                            |
| Invalid input                   | A null record is rejected with `IllegalArgumentException`. A range whose low ID is greater than its high ID is rejected with `IllegalArgumentException`.                                                                                |
| How it supports the application | The collection can list records in ID order, report the lowest and highest ID, and return all records in an ID range, without sorting or scanning the whole array.                                                                      |
| How it is verified              | `DocumentationTreeTest` (11 tests), `DocumentationTreeIntegrationTest` (3 tests), the Milestone 7 section of the application output, and the tree-shape experiment.                                                                     |

## Tree Selection and Ordering Design

### Why a binary search tree

Retrieval by ID is already provided by the hash index, which is faster for a single exact match. The tree is added for what the hash index cannot do directly: ordered output, the lowest and highest ID, and ranges. A hash table does not keep keys in order.

| Option                                                   | Fits the requirement?                                                                                                 | Decision                                                                                    |
| -------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| Sorting a copy of the array each time (Milestone 5)      | Gives ordered output, but sorting takes extra time on every request and the copy goes out of date when records change | Kept from Milestone 5 for comparison                                                        |
| Hash index (Milestone 6)                                 | Fast exact lookup, but no order, minimum, maximum or range                                                            | Kept for lookup by ID                                                                       |
| General hierarchical tree (categories and subcategories) | Would need a new category structure that the project does not have yet                                                | Not used                                                                                    |
| Self-balancing tree (AVL or red-black)                   | Would keep the height logarithmic                                                                                     | Not used. It is beyond this milestone, and is listed as the recommended future replacement. |
| Binary search tree (custom)                              | Gives ordered traversal, minimum, maximum and ranges using the key the project already has                            | **Chosen**                                                                                  |

### What each node stores and how it is ordered

| Decision                                 | Choice                                                                                                                                               |
| ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| Node contents                            | A reference to one `Documentation` record, a left child reference and a right child reference                                                        |
| Parent-child rule                        | A record with a smaller ID than the node goes in the left subtree. A record with a larger ID goes in the right subtree.                              |
| Primary comparison key                   | `documentationId`                                                                                                                                    |
| Is the key unique?                       | Yes. Duplicate IDs are rejected.                                                                                                                     |
| Can the key change after insertion?      | No. `documentationId` is `final`, so a stored record cannot move to the wrong place.                                                                 |
| Comparison rule                          | The IDs are compared directly as `int` values. There is no comparator, so no comparison rule can disagree with equality.                             |
| Equal keys                               | Treated as duplicates: the new record is rejected.                                                                                                   |
| Null or invalid keys                     | A null record is rejected. A missing ID is reported as not found.                                                                                    |
| Does the tree replace another structure? | No. It supplements the array and the hash index.                                                                                                     |
| Limitations                              | The tree does not balance itself. Because IDs are normally assigned in increasing order, the tree can become a chain (see the performance analysis). |

### Tree invariants

These must stay true after every operation, not only at the end of a demonstration.

| Invariant                                                                                                                                                                                     | How it is checked                                                    |
| --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------- |
| An empty tree has no root and size 0                                                                                                                                                          | `hasValidSize()` in the tests                                        |
| Every record in a left subtree has a smaller ID than its node, and every record in a right subtree has a larger ID (checked against bounds inherited from all ancestors, not only the parent) | `isValidBst()` in the tests                                          |
| Each node has at most two children and one parent, and there are no cycles                                                                                                                    | Recursive traversals visit every node once and end                   |
| The stored size equals the number of reachable nodes                                                                                                                                          | `hasValidSize()`                                                     |
| No two nodes hold the same ID                                                                                                                                                                 | Duplicate insertion is rejected; inorder IDs are strictly increasing |
| The tree holds exactly the records the collection holds                                                                                                                                       | `idTreeIsConsistent()` in the collection                             |

### Components

| Class                         | Role                                                                                                                                                                                                                                                |
| ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `DocumentationTree`           | The binary search tree: `add`, `find`, `contains`, `remove`, `minimum`, `maximum`, `height`, `size`, `recordsInRange`, four traversals, `clear`, and the test helpers `isValidBst` and `hasValidSize`. The node class is private.                   |
| `DocumentationCollection`     | Keeps the array, the hash index and the tree together (changed in this milestone). Adds `recordsInIdOrder`, `recordsInIdRange`, `lowestIdRecord`, `highestIdRecord`, tree traversal methods, `idTreeHeight`, `idTreeSize` and `idTreeIsConsistent`. |
| `DocumentationTreeExperiment` | The performance experiment for Part 7                                                                                                                                                                                                               |

## Traversal and Processing

| Traversal   | Visit order                                  | Recursion or queue   | Project result                                       | Why it is useful                                          | Time and space                                     |
| ----------- | -------------------------------------------- | -------------------- | ---------------------------------------------------- | --------------------------------------------------------- | -------------------------------------------------- |
| Preorder    | Record, left, right                          | Recursion            | Records with each parent before the records below it | Shows the tree's shape and how it would be rebuilt        | O(n) time, O(h) stack                              |
| Inorder     | Left, record, right                          | Recursion            | Records in ascending ID order                        | Ordered output without sorting                            | O(n) time, O(h) stack                              |
| Postorder   | Left, right, record                          | Recursion            | Records with the records below them first            | Useful when lower records must be handled before a parent | O(n) time, O(h) stack                              |
| Level order | By depth, left to right                      | Queue (`ArrayDeque`) | Records one level at a time                          | Shows how wide and how deep the tree is                   | O(n) time, O(w) queue, where w is the widest level |
| Range       | Inorder, skipping subtrees outside the range | Recursion            | Records with IDs between a low and a high ID         | Returns part of the order without visiting every record   | O(h + k) time for k records returned               |

Inorder gives sorted output only because the tree is a valid binary search tree built with the same comparison rule.

## Keeping the Array, the Hash Index and the Tree Synchronized

The array is the authoritative copy of the data and keeps the stored order. The hash index and the tree are two further views of the same objects. Only `DocumentationCollection` changes any of them, so they are always updated together. The tree stores references to the same `Documentation` objects, not independent copies.

| Operation                                                                   | What happens                                                                                                                                                                                                                                                                                                                                                                           |
| --------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `add`                                                                       | Reject null and duplicate IDs (checked through the hash index). Append to the array, then add to the hash index and to the tree.                                                                                                                                                                                                                                                       |
| `findById` and `lookupById`                                                 | Use the hash index (unchanged from Milestone 6).                                                                                                                                                                                                                                                                                                                                       |
| `recordsInIdOrder`, `recordsInIdRange`, `lowestIdRecord`, `highestIdRecord` | Use the tree. The array order is not changed.                                                                                                                                                                                                                                                                                                                                          |
| `updateRating`                                                              | Find the record through the hash index and change it. The array and the tree hold the same object, so they see the change.                                                                                                                                                                                                                                                             |
| Ordering key changes                                                        | This cannot happen, because `documentationId` is `final`. A record that needed a different ID would have to be removed and added again as a new record.                                                                                                                                                                                                                                |
| `remove`                                                                    | If the ID is not indexed, return `false`. If the record is PENDING review, throw `IllegalStateException` before changing anything. Otherwise shift the array, then remove the ID from the hash index and from the tree.                                                                                                                                                                |
| Stale nodes                                                                 | A node is removed from the tree in the same operation that removes its record from the collection. When a node with two children is removed, a replacement node holding the successor's record takes its place, and the successor's old node is removed, so no node still refers to a removed record. `idTreeIsConsistent()` checks that the tree and the array hold the same records. |
| Review queue                                                                | The queue holds the same `Documentation` objects, so status changes are seen everywhere.                                                                                                                                                                                                                                                                                               |

## Shared Rules

- Existing behavior is kept: the stored order, the PENDING removal rule, the hash index, and the search and sort methods are unchanged.
- The tree code is separate from the console interface and returns lists and values rather than only printing.
- Traversals return new lists, so the caller cannot change the tree through them.
- Height uses edges: an empty tree has height -1 and a single record has height 0.

## Traceability

| Requirement  | Structure or algorithm                        | Data used                                 | Input                               | Expected output                                    | Verification                                                   |
| ------------ | --------------------------------------------- | ----------------------------------------- | ----------------------------------- | -------------------------------------------------- | -------------------------------------------------------------- |
| FR-09        | `DocumentationTree` insertion and retrieval   | Documentation ID keys                     | Documentation record or ID          | The same record object, or a not-found result      | `DocumentationTreeTest`                                        |
| FR-09        | Duplicate rule                                | Tree and collection                       | A second record with an existing ID | Rejected, original kept                            | `DocumentationTreeTest`, `DocumentationTreeIntegrationTest`    |
| FR-09        | Traversals                                    | Seven-record known tree                   | IDs 40, 20, 60, 10, 30, 50, 70      | Exact preorder, inorder, postorder and level order | `DocumentationTreeTest`                                        |
| FR-09        | Tree shape                                    | Ascending, descending and balanced orders | Seven IDs in three orders           | Heights 6, 6 and 2                                 | `DocumentationTreeTest`                                        |
| FR-09        | Removal (leaf, one child, two children, root) | Tree                                      | Documentation ID                    | Record removed, others kept, order valid           | `DocumentationTreeTest`                                        |
| FR-09        | Range, minimum, maximum                       | Tree                                      | Low and high ID                     | Records in range in ID order                       | `DocumentationTreeTest`, `DocumentationTreeIntegrationTest`    |
| FR-07, FR-09 | Remove with PENDING rule                      | Array, hash index and tree                | Documentation ID                    | PENDING record kept in all three                   | `DocumentationTreeIntegrationTest`                             |
| FR-09        | Tree shape and search comparison              | Same records in three orders              | Five sizes, four search conditions  | Heights, nodes examined, average time              | `DocumentationTreeExperiment` and `Milestone7_TreeResults.csv` |

All 86 tests pass: the 72 tests from earlier milestones and 14 new ones.

## Quality Requirements Affected

| ID    | Requirement                            | Status                | Progress                                                                                               |
| ----- | -------------------------------------- | --------------------- | ------------------------------------------------------------------------------------------------------ |
| QR-01 | Data Validation                        | Partially Implemented | The tree rejects null records and invalid ranges. Missing IDs are reported as not found.               |
| QR-02 | Performance                            | In Progress           | Tree height and search cost are measured for ascending, descending and random insertion at five sizes. |
| QR-03 | Privacy                                | Implemented           | Fictional student information is used for testing and demonstrations.                                  |
| QR-04 | Java Compatibility and Maintainability | In Progress           | The project uses Java 21, BlueJ, separate classes, encapsulation, Javadocs, and automated tests.       |

## Current Limitations

- The tree is ordered by documentation ID only. Ordering by student, content area or skill is still planned.
- The tree does not balance itself. Documentation IDs are normally assigned in increasing order, which is the worst case: the experiment produced a height of n - 1 for ascending insertion, and search then takes O(n) time.
- Recursive methods (`height`, `remove`, the traversals and the validation methods) use stack space proportional to the height, so a very tall tree could cause a stack overflow.
- Removing a record from the collection is still linear time because the array must shift records to close the gap.
- The tree and the hash index use extra memory in addition to the array.
- The tree supplies ordered output and ranges but is not used for single-record lookup, which stays with the hash index.
- The application stores data in memory only.
