# Milestone 6 Requirements Update

**Student Documentation & Progress System**

## Previous Milestone Feedback

| Milestone | Score | Notes |
| --- | --- | --- |
| 1 | 30/30 | No revisions required. |
| 2 | 30/30 | No revisions required. |
| 3 | 24/30 | Full credit was not earned for Baseline Algorithm and Java Implementation (0/6). |
| 4 | 30/30 | No revisions required. |
| 5 | Not yet graded | No feedback has been received yet. |

**Revision made after the Milestone 3 score (done in Milestone 5):**

- Repository organization: the current `Documentation.java` and `ReviewStatus.java` were stored outside `src/`, and `src/` held an outdated copy of `Documentation.java`. The outdated copy was removed and both current files were moved into `src/`, so all source files are in one place. The instructor did not say that this was the reason for the lost points in Milestone 3, so this is listed as a correction that was made and not as a confirmed cause.

**Revisions made for Milestone 6:**

- No new written feedback has been received since Milestone 5, so no revision was made in response to new comments.
- Existing behavior was kept when the collection was changed. In particular, the Milestone 4 rule that a record waiting in the review queue (PENDING) cannot be removed still holds, and its existing test passes with the new index.

## Functional Requirements

FR-08 is new in this milestone and is implemented and tested. The other requirements are unchanged from Milestone 5.

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| FR-01 | Manage Student Records | Partially Implemented | Student information can be created, validated, updated, and searched by ID. A complete student management collection is still needed. |
| FR-02 | Add Student Documentation | Implemented | Documentation records include a student, date, content area, skill, notes, rating, and optional media reference. Duplicate documentation IDs are rejected. |
| FR-03 | Search Documentation | Implemented for ID | Documentation can be located by documentation ID using sequential search and binary search. Searching by student name, content area, and skill is still planned. |
| FR-04 | Sort Documentation | Implemented | Documentation can be ordered by rating (highest first), then by documentation ID, using insertion sort and merge sort. |
| FR-05 | Track Student Progress | Partially Implemented | Ratings can be updated and an overall average rating can be calculated. Individual progress tracking across date ranges is still planned. |
| FR-06 | Organize Content Areas and Skills | Partially Implemented | Content areas and skills are represented in documentation records. Additional organization features are planned. |
| FR-07 | Manage Documentation Review Workflow | Implemented | Documentation records can be submitted, inspected, and reviewed in FIFO order. Review statuses are tracked, duplicate submissions are rejected, and pending records cannot be removed from the collection. |
| FR-08 | Retrieve Documentation by ID Using a Key-Based Structure | Implemented in Milestone 6 | A hash index maps each documentation ID to its record, so a record can be retrieved and duplicate IDs can be detected without scanning the whole collection (see below). |

## FR-08: Retrieve Documentation by ID Using a Key-Based Structure

**Requirement:** The application shall retrieve a documentation record directly by its documentation ID, shall reject a new record whose ID already exists, and shall report a clear not-found result when no record has the requested ID.

| Question | Answer |
| --- | --- |
| What is retrieved | A `Documentation` record |
| Key | `documentationId` (an `int`, stored as an `Integer`) |
| Value | The `Documentation` object itself (the same object that is in the array, not a copy) |
| Is the key unique? | Yes. The collection rejects a second record with the same ID. |
| Can the key change? | No. `documentationId` is `final` and must be positive, so a stored record can never move to a different key. |
| Which fields can change? | Rating, notes and review status can change. They are not part of the key, so changing them does not affect the index. |
| Missing key | A clear not-found result: `null` from `findById`, and a result with no match from `lookupById`. No exception is thrown. IDs that are zero or negative are treated the same way. |
| Duplicate key | `add` throws `IllegalArgumentException("Duplicate documentation ID")`. The collection size is unchanged and the original record is kept. |
| Null record | `add` throws `IllegalArgumentException`. |
| Why a key-based structure | The user knows the ID and wants that one record. Sequential search must examine many records for this, while a hash index looks at one bucket. |

## Structure Selection and Key Design

### Why a hash table

Retrieval by ID is an exact-match lookup on a unique key. Hashing supports this directly. It does not keep records in order, which is acceptable because the array keeps the stored order and the sorts work on copies.

| Option | Fits the requirement? | Decision |
| --- | --- | --- |
| Sequential search of the array (current) | Works, but time grows with the number of records, and `add` needs the same scan to detect duplicates | Kept as the baseline for comparison |
| Binary search on a sorted copy | Needs sorting first, and the copy goes out of date when records change | Kept from Milestone 5 for comparison |
| Java `HashMap` | Would work | Not used. The course focus is how hashing works, and the project needs to report collisions and chain lengths. |
| Custom `ChainedHashMap` | Fits and exposes its structure | **Chosen** |

### Key and hash design

| Decision | Choice |
| --- | --- |
| Key type | `Integer` (the documentation ID) |
| Key equality | `Integer.equals()` decides whether two keys represent the same documentation ID. Equal keys must have equal hash codes, and `Integer` guarantees this. |
| Hash function | `Integer.hashCode()` (the value itself) |
| Bucket index | `Math.floorMod(key.hashCode(), capacity)`, which is never negative |
| Collision strategy | Separate chaining. Each bucket holds a list of entries. |
| Starting capacity | 11 |
| Load factor limit | 0.75. The table grows when adding a new key would push the load above this. |
| Resizing | New capacity is 2 × capacity + 1. Every entry is rehashed into the new table. Updating an existing key never resizes. |
| Null rules | Null keys are not allowed (`NullPointerException`). Null values are allowed in the map, but the index never stores one. |

### Components

| Class | Role |
| --- | --- |
| `SimpleMap<K, V>` | Interface describing the map operations and the null policy |
| `ChainedHashMap<K, V>` | The hash table with separate chaining and resizing |
| `DocumentationIndex` | Wraps a `ChainedHashMap<Integer, Documentation>` and exposes `add`, `find`, `findWithCount`, `contains`, `remove` and `statistics` |
| `DocumentationIndexStatistics` | A record reporting size, capacity, load factor, resize count, used buckets, collisions and longest chain |
| `DocumentationCollection` | Keeps the array and the index together (changed in this milestone) |

## Keeping the Array and the Index Synchronized

The array is the authoritative copy of the data and keeps the stored order. The index is a second view of the same objects. Only `DocumentationCollection` changes either one, so they are always updated together.

| Operation | What happens |
| --- | --- |
| `add` | Reject null and duplicate IDs. Append to the array, then add to the index. |
| `findById` | Use the index. |
| `lookupById` | Use the index and report the number of `equals` checks. |
| `updateRating` | Find the record through the index and change it. The array holds the same object, so both see the change. |
| `remove` | If the ID is not indexed, return `false`. If the record is PENDING review, throw `IllegalStateException` before changing anything. Otherwise shift the array, then remove the ID from the index. |
| Review queue | The queue holds the same `Documentation` objects, so status changes are seen everywhere. |

## Shared Rules

- Existing behavior is kept: the stored order, the PENDING removal rule, and the search and sort methods are unchanged.
- The hash table code is separate from the console interface and returns values rather than only printing.
- Counting `equals` checks for a hash lookup is separate from sequential search, which counts records examined. Both are reported in the same result type.

## Traceability

| Requirement | Structure or algorithm | Data used | Input | Expected output | Verification |
| --- | --- | --- | --- | --- | --- |
| FR-08 | `ChainedHashMap` | Documentation ID keys | Documentation ID | The record, or a not-found result | `ChainedHashMapTest` (8 tests) |
| FR-08 | `DocumentationIndex` inside `DocumentationCollection` | Same records as the array | Documentation ID | The same record object, or a not-found result | `DocumentationIndexTest` (6 tests) |
| FR-02, FR-08 | Duplicate check through the index | Index | New record | `IllegalArgumentException` and no change | `DocumentationIndexTest` and `DocumentationCollectionTest` |
| FR-07, FR-08 | Remove with PENDING rule | Array and index | Documentation ID | PENDING record kept in both; other records removed from both | `DocumentationReviewServiceTest` and `DocumentationIndexTest` |
| FR-03, FR-08 | Sequential search compared with hash lookup | Same IDs | Beginning, middle, end and missing IDs at 5 sizes | Comparison counts and average time | `DocumentationLookupExperiment` and `Milestone6_RetrievalResults.csv` |

All 72 tests pass: the 58 tests from earlier milestones and 14 new ones.

## Quality Requirements Affected

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| QR-01 | Data Validation | Partially Implemented | The index rejects null records. The map rejects null keys. Invalid IDs are reported as not found. |
| QR-02 | Performance | In Progress | Hash lookup and sequential search are compared in the Milestone 6 retrieval experiment. |
| QR-03 | Privacy | Implemented | Fictional student information is used for testing and demonstrations. |
| QR-04 | Java Compatibility and Maintainability | In Progress | The project uses Java 21, BlueJ, separate classes, encapsulation, Javadocs, and automated tests. |

## Current Limitations

- The hash index covers documentation ID only. Retrieval by student, content area or skill is still planned.
- Removing a record from the collection is still linear time because the array must shift records to close the gap.
- The hash index uses extra memory in addition to the array.
- The experiment used consecutive IDs, which spread evenly across buckets, so it does not show how the table behaves under many collisions. Collisions are tested with forced hash codes in the unit tests.
- The application stores data in memory only.
