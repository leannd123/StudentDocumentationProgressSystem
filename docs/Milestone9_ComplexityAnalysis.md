# Milestone 9 Complexity and Design Analysis

**Student Documentation & Progress System**

V is the number of vertices (documentation records in the graph) and E is the number of directed edges (follow-up links). The measured results are in `docs/Milestone9_PerformanceAnalysis.md`. This document covers the theoretical analysis, the comparison with earlier structures and the recommendation.

## A. Complexity of Graph Operations

The graph is an adjacency list: a `LinkedHashMap` from each vertex to a `LinkedHashSet` of its outgoing neighbors. "Expected" refers to hash-based lookup.

| Operation | Expected Complexity | Representation-Based Explanation |
| --- | --- | --- |
| Add vertex | Θ(1) | One map insertion and one empty neighbor set. |
| Add edge | Θ(1) | Two map lookups to check the endpoints, then one insertion into the neighbor set of the start vertex. The set also detects a duplicate in expected constant time. |
| Check edge | Θ(1) | One lookup of the start vertex and one membership test in its neighbor set. A matrix would do this in Θ(1) worst case; a list that stored neighbors in an `ArrayList` would need Θ(1 + d). |
| Retrieve neighbors | Θ(1 + d) | d is the out-degree of the vertex. The method returns a copy, so the work is proportional to the number of neighbors. |
| Remove edge | Θ(1) | One removal from one neighbor set. |
| Remove vertex | Θ(V) | The vertex's own list is dropped in constant time, but edges that end at the vertex are stored in other vertices' lists, so every list is checked. A reverse (incoming) structure would reduce this to the degree of the vertex. |
| BFS | Θ(V + E) | Each reachable vertex is queued and dequeued once. Each of its outgoing edges is examined once. Over only the reachable part this is Θ(Vr + Er). |
| DFS | Θ(V + E) | Each reachable vertex is pushed and popped once, and each outgoing edge is examined once. |
| Reachability, shortest chain | O(V + E) | One BFS, plus rebuilding the path from predecessor links in time proportional to the path length. |
| Add follow-up | O(V + E) | Constant-time rule checks, then one BFS from the follow-up record to make sure it cannot reach the original record (a loop check). |
| `isConsistent()` | O(V + E(V + E)) | One record lookup per vertex and one reachability search per edge, assuming expected constant-time lookups. |

### Space

| Item | Space | Explanation |
| --- | --- | --- |
| Graph storage | Θ(V + E) | One map entry per vertex and one set entry per edge. |
| Visited set | Θ(V) | One entry for each discovered vertex, in both BFS and DFS. |
| BFS queue | O(V) | Each vertex is queued at most once because it is marked when queued. The queue can hold a whole level at once. |
| DFS stack | O(V + E) | The explicit stack holds one iterator for each vertex on the current path, so it can hold V iterators on a long chain. Each iterator works on a snapshot copy of its vertex's neighbors, so the snapshots on the path can total O(E). |
| Result data | O(V) | The order list, predecessor map and level map each hold one entry per reached vertex. |
| Path reconstruction | O(path length) | A path has at most V vertices. |

### Effect of graph shape

| Question | Answer |
| --- | --- |
| Sparse and dense graphs | With E near V, a traversal costs about Θ(V). With E near V², it costs about Θ(V²). An adjacency list always costs Θ(V + E); a matrix traversal costs Θ(V²) however few edges there are, and needs V² cells of storage. The follow-up graph is sparse, so the list is the better fit. |
| Both experiment conditions | Both have E growing linearly with V (2V and 10V), so both are sparse in the formal sense. The 10V condition is called "denser" because it has five times as many edges per vertex. |
| Disconnected directed graphs | A traversal reaches only the portion reachable from its start vertex, so its cost is Θ(Vr + Er) for that portion. Records that cannot be reached from the start are never examined. To cover every vertex, a traversal must be restarted from each unvisited vertex, with a visited set shared between them. |
| Directed versus undirected counts | In a directed graph every edge is stored once. An undirected graph stores each edge in both neighbor lists, so it holds 2E adjacency entries for E logical edges, and a traversal examines 2E entries. This graph is directed, so A to B and B to A would be two separate edges. |
| Cycles | A visited set means every vertex is processed once, so a cycle cannot cause an endless traversal. |

## B. Empirical Interpretation

See `docs/Milestone9_PerformanceAnalysis.md`. In the measured results, every traversal processed exactly V vertices and examined exactly E edges, and the running time rose roughly in proportion to V + E, with large trial-to-trial variation.

## C. Design Comparison with Earlier Project Structures

| Aspect | Follow-up graph (Milestone 9) | Binary search tree by ID (Milestone 7) | Hash index by ID (Milestone 6) |
| --- | --- | --- | --- |
| Relationship representation | Explicit directed links between any two records of the same student | One implied relationship: smaller IDs on the left, larger IDs on the right. The tree says nothing about which record follows which. | None. It maps a key to a record only. |
| Retrieval behavior | Finds a vertex in expected Θ(1). Finds the records connected to a record by traversal in O(V + E). | Finds a record by ID in O(h + 1), h = tree height | Finds a record by ID in expected Θ(1) |
| Traversal capability | BFS and DFS along follow-up links; reachability and shortest chain | In-order, pre-order, post-order and level-order over the whole tree | None beyond scanning every entry |
| Ordering capability | Insertion order of neighbors only. No global order by key. | Ascending ID order, minimum, maximum, ID ranges | None |
| Memory overhead | Θ(V + E): a map entry per record and a set entry per link | Θ(n): a node with two child references per record | Θ(n) plus the table |
| Synchronization cost | Adding a record is Θ(1) expected. Adding a link is O(V + E) because of the loop check. Removing a record scans every list, Θ(V) expected. Links also depend on dates and students, so a changed date can make the graph inconsistent. | Insert and remove O(h + 1); the tree stores only the ID | Insert and remove in expected Θ(1) |
| Hierarchy or general connectivity | General connectivity: a record can have several follow-ups and several earlier records | A strict hierarchy of one parent per node, ordered by key | Not a relationship structure |
| Routes, dependencies and networks | Suited to dependencies and chains such as follow-ups | Not suited | Not suited |

The graph does not replace either structure. The tree and the hash index answer "which record has this ID or is nearest to it", and the graph answers "which records lead to or follow from this record". They hold the same records, but the collection owns the record data and the graph holds only IDs.

## D. Project Recommendation

**The graph should stay in the project, limited to the follow-up feature, and supplement the tree and the hash index.** The application needs to answer questions about chains of related records. The earlier structures cannot represent those relationships, and the graph answers them at a cost of O(V + E) per query. It does not replace an earlier relationship representation, because the earlier structures did not store relationships.

| Question | Recommendation |
| --- | --- |
| Replace an earlier structure? | No. It supplements the collection, the hash index and the tree. |
| Remain limited to one feature? | Yes, the follow-up feature. Other connections (for example between content areas or skills) are not yet a requirement. |
| Use a different representation? | Not now. The graph is sparse, so the adjacency list fits. A matrix would only be worth considering if the graph became dense. |
| Add weighted-path or connectivity features later? | Possible if a measure of how closely two records are related were needed. Connected-component analysis could group records into related series. Neither is required now. |
| Change the removal design? | A reverse (incoming) edge structure would make vertex removal proportional to the vertex's degree instead of V. It is not needed at the sizes in this project. |
| Prevent stale vertices? | Removal is routed through `FollowUpService`, and `isConsistent()` detects the cases the design does not prevent. A later version could make the collection notify the graph when a record is removed. |
| Remove unnecessary vertices before release? | Records with no links need not be added to the graph, because `addFollowUp` registers a record when it is first linked. `addRecord` is only for records that should appear without links. |
