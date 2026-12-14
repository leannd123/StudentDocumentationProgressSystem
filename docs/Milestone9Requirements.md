# Milestone 9 Requirements Update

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
| 8 | Not yet graded | No feedback has been received yet. |

**Revision made after the Milestone 3 score (done in Milestone 5):**

- Repository organization: the current `Documentation.java` and `ReviewStatus.java` were stored outside `src/`, and `src/` held an outdated copy of `Documentation.java`. The outdated copy was removed and both current files were moved into `src/`, so all source files are in one place. The instructor did not say that this was the reason for the lost points in Milestone 3, so this is listed as a correction that was made and not as a confirmed cause.

**Revisions made for Milestone 9:**

- No new written feedback has been received since Milestone 5, so no revision was made in response to new comments.
- The milestone says that graph correctness depends on stable vertex identifiers and consistent relationship rules, and asks for duplicate, equality, synchronization and identifier problems to be resolved before the graph is built. These were checked against the existing code before the graph was written:
  - **Duplicates:** `DocumentationCollection` rejects a second record with the same documentation ID, and the hash index (Milestone 6) holds one entry per ID, so an ID identifies exactly one record.
  - **Equality:** a vertex is an `Integer` documentation ID, so vertex equality is integer equality. No `equals` method on `Documentation` is involved.
  - **Identifier changes:** `Documentation` has no setter for its ID, so an ID cannot change after the record is created.
  - **Synchronization:** the existing rule that a PENDING record cannot be removed from the collection also protects the graph. Removal that must update the graph is routed through `FollowUpService` (see below).
- Existing behavior was kept. The stored order, FIFO review queue, priority queue, hash index, tree, and search and sort methods are unchanged. Only `StudentDocumentationApp` was changed, to add the Milestone 9 demonstration.
- All earlier tests still pass with the graph added (100 earlier tests plus 16 new ones, 116 in total).

## Functional Requirements

FR-11 is new in this milestone and is implemented and tested. The other requirements are unchanged from Milestone 8.

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| FR-01 | Manage Student Records | Partially Implemented | Student information can be created, validated, updated, and searched by ID. A complete student management collection is still needed. |
| FR-02 | Add Student Documentation | Implemented | Documentation records include a student, date, content area, skill, notes, rating, and optional media reference. Duplicate documentation IDs are rejected. |
| FR-03 | Search Documentation | Implemented for ID | Documentation can be located by documentation ID using sequential search and binary search. Searching by student name, content area, and skill is still planned. |
| FR-04 | Sort Documentation | Implemented | Documentation can be ordered by rating (highest first), then by documentation ID, using insertion sort and merge sort. |
| FR-05 | Track Student Progress | Partially Implemented | Ratings can be updated and an overall average rating can be calculated. Individual progress tracking across date ranges is still planned. |
| FR-06 | Organize Content Areas and Skills | Partially Implemented | Content areas and skills are represented in documentation records. Additional organization features are planned. |
| FR-07 | Manage Documentation Review Workflow | Implemented | Documentation records can be submitted, inspected, and reviewed in FIFO order. Review statuses are tracked, duplicate submissions are rejected, and pending records cannot be removed from the collection. |
| FR-08 | Retrieve Documentation by ID Using a Key-Based Structure | Implemented in Milestone 6 | A hash index maps each documentation ID to its record. |
| FR-09 | Tree-Based Ordered Retrieval | Implemented in Milestone 7 | A custom binary search tree ordered by documentation ID supplies records in ascending ID order, the lowest and highest ID, and ID ranges. |
| FR-10 | Priority Review Scheduling | Implemented in Milestone 8 | A custom binary min-heap reviews the record with the lowest rating first. |
| FR-11 | Documentation Follow-Up Connections | Implemented in Milestone 9 | A directed graph records which documentation record follows up on which earlier record, and supports neighbors, breadth-first and depth-first traversal, reachability and shortest follow-up chains (see below). |

## FR-11: Documentation Follow-Up Connections

**Requirement:** The application shall represent follow-up relationships between documentation records of the same student as directed edges, and shall determine whether a chain of follow-ups leads from one record to another, find the chain with the fewest links, and list every record that follows from a given record.

| Question | Answer |
| --- | --- |
| What each vertex represents | One documentation record, identified by its documentation ID (an `Integer`). |
| What each edge represents | A directed edge from A to B means that record B is a follow-up to record A. |
| Directed or undirected | Directed. A follow-up has a one-way meaning, so an undirected graph would be wrong. |
| Weighted or unweighted | Unweighted. No weights are used. |
| What edge weights represent | Not applicable. |
| Self-loops | Not allowed. A record cannot follow up on itself (`IllegalArgumentException`). |
| Duplicate edges | Not allowed. Adding an existing edge returns `false` and changes nothing. |
| Duplicate vertices | Not allowed. Adding an existing vertex returns `false`. |
| Missing vertex or record | An edge endpoint must exist in the collection (otherwise `IllegalArgumentException`). A traversal or query that starts at a missing vertex throws `IllegalArgumentException`. |
| Cycles | The graph class allows cycles, so BFS and DFS must handle them. The application rejects a follow-up that would create a loop, because two records cannot follow each other (directly or through other records). |
| Same student | A follow-up must belong to the same student as the original record. |
| Chronology | The follow-up must be dated the same day as, or later than, the original record. Dates must be in the form yyyy-MM-dd. |
| Required traversal behavior | Breadth-first and depth-first traversal from a chosen record, visiting each reachable record once. Neighbors are visited in the order the links were added. |
| Required path behavior | Reachability between two records, the shortest follow-up chain (fewest edges, found with BFS), and all records that follow from a record. |
| When no connection exists | `hasFollowUpChain` returns `false`; `shortestChain` and `allFollowUpsOf` return empty lists. A record always reaches itself (chain of one record). |
| How it supports the application | A teacher can see how documentation of a child's skill builds over time, which later records respond to an earlier one, and which records have no follow-up. |
| How it is verified | `AdjacencyListGraphTest` (4 tests), `GraphAlgorithmsTest` (7 tests), `FollowUpServiceTest` (5 tests), the Milestone 9 section of the application output, and `GraphPerformanceExperiment` with `Milestone9_GraphResults.csv`. |

## Graph Model and Representation

### Model

| Item | Choice |
| --- | --- |
| Vertex type | `Integer` (documentation ID) |
| Vertex identifier | The documentation ID. It is unique and never changes. |
| Edge meaning | B is a follow-up to A |
| Direction | Directed, one edge per ordered pair |
| Weights | None |
| Allowed edge conditions | Both records exist in the collection, same student, follow-up date not earlier than the original's date, no loop |
| Prohibited edge conditions | Self-loop, duplicate edge, different students, follow-up dated earlier than the original, edge that closes a loop, missing record, date not in yyyy-MM-dd form |
| Neighbor order | Insertion order (the order the links were added) |
| Edge count rule | One count per directed edge. A to B and B to A would be two edges. |

### Representation: adjacency list

`AdjacencyListGraph<V>` stores a `LinkedHashMap<V, LinkedHashSet<V>>`: each vertex maps to the set of vertices that follow it.

| Question | Answer |
| --- | --- |
| Why an adjacency list | Follow-up links are sparse. Most records have a few follow-ups at most, so a list stores only the existing edges, while a matrix would reserve a cell for every pair of records. For 5,000 records a matrix would need 25,000,000 cells. |
| How vertices are stored and retrieved | As keys of a hash map with insertion order. Expected Θ(1) lookup. |
| How neighbors are represented | As a `LinkedHashSet` for each vertex. Expected Θ(1) membership test, and iteration in insertion order, which makes traversal order repeatable. |
| How weights are represented | Not applicable. |
| How it supports BFS and DFS | Both algorithms ask for the neighbors of one vertex at a time, which is the stored list. |
| Space | Θ(V + E) |
| Limitations | Finding the edges that end at a vertex needs a scan of every list, so removing a vertex is Θ(V) expected. `neighborsOf` returns a copy so callers cannot change the graph; the copy costs time proportional to the degree. |

### Graph invariants

| Invariant | How it is kept or checked |
| --- | --- |
| Every edge endpoint is an existing vertex | `addEdge` requires both endpoints to exist; `removeVertex` removes incident edges; checked by `isValidGraph()` |
| Vertex count matches stored vertices | The count is the size of the map |
| Edge count matches the stored edges | A counter is updated by every add and remove; `isValidGraph()` recounts and compares |
| Edge direction is kept | An edge is stored only in the list of its starting vertex |
| Removed vertices leave no stale edges | `removeVertex` removes the vertex's own list and removes it from every other list |
| Duplicate and self-loop rules hold | `addEdge` rejects self-loops and does not add a duplicate |
| Graph agrees with the collection | `FollowUpService.isConsistent()` |

## Traversal and Analysis Features

### Traversal

- **Breadth-first search** uses an `ArrayDeque` as a FIFO queue. A vertex is marked visited when it is added to the queue, so it is never queued twice, and cycles cannot cause repeated processing.
- **Depth-first search** uses an explicit stack (an `ArrayDeque` of neighbor iterators), so a long chain of follow-ups cannot overflow the call stack. It visits vertices in the same order as a recursive depth-first search.
- Both return a `TraversalResult` with the visiting order, the predecessor of each vertex, the level (edges from the start for BFS, tree depth for DFS), the number of vertices processed and the number of edges examined.
- A missing start vertex throws `IllegalArgumentException`. Starting at an isolated vertex returns only that vertex.

```
ALGORITHM breadthFirstSearch(graph, start)
    CREATE empty queue and empty visited set
    ADD start to visited; ENQUEUE start
    WHILE queue is not empty
        current = DEQUEUE; PROCESS current
        FOR each neighbor of current, in insertion order
            IF neighbor is not visited
                ADD neighbor to visited
                predecessor[neighbor] = current
                ENQUEUE neighbor

ALGORITHM depthFirstSearch(graph, start)
    CREATE empty stack of neighbor iterators and empty visited set
    ADD start to visited; PROCESS start; PUSH iterator over neighbors of start
    WHILE stack is not empty
        IF the top iterator has no more neighbors
            POP; CONTINUE
        neighbor = next from the top iterator
        IF neighbor is not visited
            ADD neighbor to visited
            predecessor[neighbor] = the vertex that owns the top iterator
            PROCESS neighbor; PUSH iterator over neighbors of neighbor
```

### Analysis feature: reachability and shortest follow-up chain

| Question | Answer |
| --- | --- |
| Project question | Does a chain of follow-ups lead from record A to record B, what is the shortest such chain, and which records follow from A? |
| Input | Two documentation IDs (or one, for "all follow-ups") |
| Algorithm | BFS from the first record. The path is rebuilt by following predecessor links back from the destination. |
| Output | A boolean, a list of records from the first to the last, or a list of the later records in BFS order |
| When no path exists | `false` or an empty list. No exception is thrown for an unreachable record. |
| Same start and destination | A chain of one record (`[A]`); reachable is `true`. |
| Ties | If several shortest chains exist, the one found first under the insertion-order rule is returned. |
| Complexity | O(V + E) |
| How it supports the application | The teacher can follow how a skill was documented and re-documented, and the same check prevents loops. |

## Synchronization with the Collection

`DocumentationCollection` is the authoritative source of the records. The graph stores only IDs, so it holds no stale object references, but a stale ID is still possible if a record is removed without updating the graph.

| Event | What happens |
| --- | --- |
| A record is added to the collection | Nothing, until it is registered with `FollowUpService.addRecord` or used in `addFollowUp`, which registers a missing vertex. Only records that exist in the collection can be registered. |
| A follow-up link is added | Checked against the rules above. If any rule fails, nothing changes. |
| A follow-up link is removed | `removeFollowUp` removes the edge only. Both records stay. |
| A record is removed | `FollowUpService.removeRecord` removes it from the collection first, then removes its vertex and every edge that touches it. If the collection refuses (the record is PENDING review), an `IllegalStateException` is thrown and the graph is not changed. |
| A record is removed directly through the collection | The graph keeps a stale vertex. `isConsistent()` detects it, and `removeRecord` on that ID cleans it up. The design does not prevent this; the application routes removal through the service. |
| A record's date changes after it was linked | Not blocked. `isConsistent()` detects a broken date order. |
| A vertex identifier changes | Not possible. A documentation ID has no setter. |
| Edge weights | Not used. |
| Consistency check | `isConsistent()` is true only if the graph is valid, every vertex is a record in the collection, and every edge joins records of the same student with the dates in order and does not close a loop. |

## Operations and Complexity

V is the number of vertices and E is the number of edges. "Expected" means the expected time of hash-based lookup.

| Operation | Time | Extra space |
| --- | --- | --- |
| Add vertex | Θ(1) expected | Θ(1) |
| Add edge | Θ(1) expected | Θ(1) |
| Check edge | Θ(1) expected | Θ(1) |
| Retrieve neighbors | Θ(1 + d), d = out-degree (a copy is returned) | Θ(1 + d) |
| Remove edge | Θ(1) expected | Θ(1) |
| Remove vertex | Θ(V) expected | Θ(1) |
| BFS | Θ(V + E) over the reachable part | O(V) |
| DFS | Θ(V + E) over the reachable part | O(V + E) (stack plus neighbor snapshots) |
| Reachability, shortest chain | O(V + E) | O(V) |
| Add a follow-up (includes the loop check) | O(V + E) | O(V) |
| `isConsistent()` | O(V + E(V + E)), assuming expected constant-time record lookups | O(V) |

See `docs/Milestone9_ComplexityAnalysis.md` and `docs/Milestone9_PerformanceAnalysis.md` for the full analysis and the measured results.

## Components

| Class | Role |
| --- | --- |
| `Graph<V>` | Interface for the directed unweighted graph |
| `AdjacencyListGraph<V>` | Adjacency-list implementation |
| `TraversalResult<V>` | Immutable result of a BFS or DFS |
| `GraphAlgorithms` | BFS, DFS, reachability, shortest path, reachable-from |
| `FollowUpService` | Rules for follow-up links, queries, synchronization and consistency check |
| `GraphPerformanceExperiment` | Performance experiment for BFS and DFS |
| `StudentDocumentationApp` | Updated to print "Current Stage: Milestone 9" and run the follow-up graph demonstration |

## Traceability

| Requirement | Structure or algorithm | Input | Expected output | Verification |
| --- | --- | --- | --- | --- |
| FR-11 | Graph operations | New graph, vertices, edges | Empty graph; counts; directed edges; neighbors in insertion order | `AdjacencyListGraphTest` |
| FR-11 | Edge and vertex rules | Duplicate and self-loop edges, missing vertices, vertex removal | Rejected or ignored as documented; incident edges removed | `AdjacencyListGraphTest` |
| FR-11 | BFS and DFS | Known graph with 8 connected vertices | Exact orders under the insertion-order rule | `GraphAlgorithmsTest` |
| FR-11 | Cycles, isolation, missing start | Graph with a cycle, isolated vertex, other component, missing vertex | Finite traversal; only reachable vertices; exception for a missing start | `GraphAlgorithmsTest` |
| FR-11 | Reachability and path | Reachable, unreachable and equal vertices, a cyclic graph | Correct booleans; valid paths from start to end; chain of one | `GraphAlgorithmsTest` |
| FR-11 | Long path | Chain of 20,000 vertices | Depth-first search completes | `GraphAlgorithmsTest` |
| FR-11 | Follow-up rules | Different students, earlier date, same date, loops | Rejected or accepted as documented | `FollowUpServiceTest` |
| FR-07, FR-10, FR-11 | Synchronization | Removal through the service, PENDING record, direct removal, changed date | Graph and collection agree; refusal leaves the graph unchanged; inconsistency detected | `FollowUpServiceTest` |
| FR-11 | BFS and DFS performance | Five sizes, sparse and denser graphs, three trials | Vertices processed = V, edges examined = E, measured times | `GraphPerformanceExperiment`, `results/Milestone9_GraphResults.csv`, `docs/Milestone9_PerformanceAnalysis.md` |

All 116 tests pass: the 100 tests from earlier milestones and 16 new ones.

## Quality Requirements Affected

| ID | Requirement | Status | Progress |
| --- | --- | --- | --- |
| QR-01 | Data Validation | Partially Implemented | The graph rejects null vertices, self-loops, duplicates and missing endpoints. The follow-up service also rejects different students, earlier dates, invalid dates and loops. |
| QR-02 | Performance | In Progress | BFS and DFS are measured at five sizes, with a sparse and a denser condition, three trials each. |
| QR-03 | Privacy | Implemented | Fictional student information is used for testing and demonstrations. |
| QR-04 | Java Compatibility and Maintainability | In Progress | The project uses Java 21, BlueJ, separate classes, encapsulation, Javadocs, and automated tests. |

## Current Limitations

- Records must be removed through `FollowUpService.removeRecord()`. Removing a record directly through `DocumentationCollection` leaves a stale vertex. `isConsistent()` detects this and a test covers it. The design was not changed to prevent it.
- A date changed after a link was created can break the date order. This is not blocked; `isConsistent()` detects it.
- Dates are stored as text. The follow-up rules need the form yyyy-MM-dd, and a record with another form cannot be linked.
- The relationship is a single kind of link (follow-up). It does not record why a record is a follow-up or which skill it responds to.
- A record cannot be linked to a record of another student, even when that might be useful.
- Removing a vertex scans every list because there is no reverse (incoming) edge structure.
- `isConsistent()` does one reachability search for every edge, so it is slow for large graphs.
- The graph is directed and unweighted. No weighted-path algorithm, cycle-detection algorithm, topological sort or adjacency matrix was implemented.
- The performance experiment used one random graph per size and density, with every vertex reachable from the start vertex, three trials per configuration, one run and one computer. The timings varied noticeably between trials.
- The application stores data in memory only.
