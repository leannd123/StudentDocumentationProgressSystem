# Milestone 5 Requirements Update

**Student Documentation & Progress System**

## Previous Milestone Feedback

| Milestone | Score | Notes |
| --- | --- | --- |
| 1 | 30/30 | No revisions required. |
| 2 | 30/30 | No revisions required. |
| 3 | 24/30 | Full credit was not earned for Baseline Algorithm and Java Implementation (0/6). |
| 4 | 30/30 | No revisions required. |

**Revisions made for Milestone 5:**

- Repository organization: the current `Documentation.java` and `ReviewStatus.java` were stored outside `src/`, and `src/` held an outdated copy of `Documentation.java`. The outdated copy was removed and both current files were moved into `src/`, so all source files are in one place and `src/` compiles on its own.

## Functional Requirements

FR-03 and FR-04 are revised in this milestone. The other requirements are unchanged.

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| FR-01 | Manage Student Records | Partially Implemented | Student information can be created, validated, updated, and searched by ID. A complete student management collection is still needed. |
| FR-02 | Add Student Documentation | Implemented | Documentation records include a student, date, content area, skill, notes, rating, and optional media reference. |
| FR-03 | Search Documentation | Revised in Milestone 5 | Documentation can be located by documentation ID using sequential search and binary search (see below). Searching by student name, content area, and skill is still planned. |
| FR-04 | Sort Documentation | Revised in Milestone 5 | Documentation can be ordered by rating (highest first), then by documentation ID, using insertion sort and merge sort (see below). |
| FR-05 | Track Student Progress | Partially Implemented | Ratings can be updated and an overall average rating can be calculated. Individual progress tracking across date ranges is still planned. |
| FR-06 | Organize Content Areas and Skills | Partially Implemented | Content areas and skills are represented in documentation records. Additional organization features are planned. |
| FR-07 | Manage Documentation Review Workflow | Implemented | Documentation records can be submitted, inspected, and reviewed in FIFO order. Review statuses are tracked, duplicate submissions are rejected, and pending records cannot be removed from the collection. |

## FR-03: Search Documentation by ID

**Requirement:** The application shall allow the user to locate a documentation record by its documentation ID and shall display a clear not-found result when no matching record exists.

| Question | Answer |
| --- | --- |
| Object searched | `Documentation` record |
| Search key | `documentationId` |
| Matches returned | At most one, because the collection rejects duplicate IDs |
| No match | A clear "not found" result. No exception is thrown for a missing ID. |
| Sorted first? | Sequential search: no. Binary search: yes, it runs on a copy sorted by documentation ID. |
| Result | The matching record is shown with the number of comparisons the search made. |

Two search approaches are provided for the same key: sequential search on the stored collection, and binary search on an ID-sorted copy. Binary search is used only after the order of the copy has been confirmed.

## FR-04: Sort Documentation by Rating

**Requirement:** The application shall display documentation records in descending rating order and, when ratings are equal, in ascending documentation ID order.

| Question | Answer |
| --- | --- |
| Objects ordered | `Documentation` records |
| Primary criterion | Rating, highest first |
| Secondary criterion | Documentation ID, lowest first |
| Duplicate values | Records with the same rating are ordered by ID. IDs are unique, so no two records are ever equal and the final order is always the same. |
| How it helps the user | An educator can see the highest-rated observations first, and the same sort tools can order records by ID to prepare data for binary search. |

Two sorting algorithms are provided for the same comparison rule: insertion sort (a simple quadratic approach) and merge sort (a more efficient approach).

## Shared Rules for Searching and Sorting

- Sorting works on a **copy** of the stored records. The stored `DocumentationCollection` keeps its original order, so existing behavior and the review workflow are not affected.
- The copy holds references to the same `Documentation` objects, so review status and ratings always match the stored collection.
- Both sorting algorithms must produce the same final order for the same input.
- Search and sort code is separate from console interface code and returns values rather than only printing.

## Traceability

| Requirement | Algorithm | Data used | Input | Expected output | Verification |
| --- | --- | --- | --- | --- | --- |
| FR-03 | Sequential search | Stored `DocumentationCollection` | Documentation ID | Matching record and comparison count, or a not-found result | Automated tests and performance experiment |
| FR-03 | Binary search | Copy sorted by documentation ID | Documentation ID | Matching record and comparison count, or a not-found result | Automated tests and performance experiment |
| FR-04 | Insertion sort | Copy of the stored records | Sort rule (rating descending, then ID) | Records in the required order | Automated tests, comparison with merge sort, performance experiment |
| FR-04 | Merge sort | Copy of the stored records | Sort rule (rating descending, then ID) | Records in the required order | Automated tests, comparison with insertion sort, performance experiment |

## Quality Requirements Affected

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| QR-01 | Data Validation | Partially Implemented | Search and sort reject missing collections and arrays. |
| QR-02 | Performance | In Progress | Search comparison counts and sort timings are measured in the Milestone 5 performance experiment. |
| QR-03 | Privacy | Implemented | Fictional student information is used for testing and demonstrations. |
| QR-04 | Java Compatibility and Maintainability | In Progress | The project uses Java 21, BlueJ, separate classes, encapsulation, Javadocs, and automated tests. |

## Current Limitations

Searching is limited to documentation ID. Sorting is limited to rating (descending) with an ID tie-breaker, and to ID order. Sorted results are not saved: they exist only as a copy while the application runs. The application stores data in memory only.
