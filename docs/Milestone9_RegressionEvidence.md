# Milestone 9 Regression Testing Evidence

**Student Documentation & Progress System**

## Summary

| Item | Result |
| --- | --- |
| Tests from Milestones 1 to 8 | 100 |
| New tests for Milestone 9 | 16 |
| Total tests | 116 |
| Earlier tests changed | None. All 100 earlier tests were run without modification. |
| Result in BlueJ | All 116 tests passed with zero errors and zero failures |

The Milestone 9 requirement is at least 14 new tests and all earlier milestone tests still passing. Earlier tests that depend on code touched in this milestone were run unchanged. Only `StudentDocumentationApp` was edited among existing classes, and no test calls it.

## Test Classes

| Test class | Milestone | Tests | What it covers |
| --- | --- | ---: | --- |
| StudentSearchTest | 2 | 8 | Sequential search of students |
| DomainModelTest | 3 | 17 | Student, ContentArea, Documentation, basic collection |
| DocumentationCollectionTest | 3 | 9 | Collection operations |
| DocumentationQueueTest | 4 | 7 | FIFO review queue |
| DocumentationReviewServiceTest | 4 | 5 | Review workflow |
| DocumentationSearchTest | 5 | 6 | Sequential and binary search |
| DocumentationSorterTest | 5 | 6 | Insertion sort and merge sort |
| ChainedHashMapTest | 6 | 8 | Hash table |
| DocumentationIndexTest | 6 | 6 | Hash index inside the collection |
| DocumentationTreeTest | 7 | 11 | Binary search tree |
| DocumentationTreeIntegrationTest | 7 | 3 | Tree inside the collection |
| BinaryHeapTest | 8 | 6 | Binary heap |
| ReviewEntryTest | 8 | 1 | Priority rule |
| PriorityReviewServiceTest | 8 | 7 | Priority review service |
| **Subtotal (earlier milestones)** | | **100** | |
| AdjacencyListGraphTest | 9 | 4 | Graph operations and rules |
| GraphAlgorithmsTest | 9 | 7 | BFS, DFS, reachability and paths |
| FollowUpServiceTest | 9 | 5 | Follow-up rules, synchronization, consistency |
| **Subtotal (Milestone 9)** | | **16** | |
| **Total** | | **116** | |

## New Milestone 9 Tests

| Test | Class | Behavior checked |
| --- | --- | --- |
| `newGraphIsEmptyAndVerticesCanBeAdded` | AdjacencyListGraphTest | New graph is empty; vertices added; duplicate vertex ignored; null rejected |
| `edgesAreDirectedAndNeighborsKeepInsertionOrder` | AdjacencyListGraphTest | A to B does not give B to A; neighbor order; counts; valid graph |
| `duplicateEdgeSelfLoopAndMissingVertexFollowTheRules` | AdjacencyListGraphTest | Duplicate edge ignored; self-loop and missing vertices rejected; counts unchanged |
| `removingVertexRemovesIncidentEdges` | AdjacencyListGraphTest | Incoming and outgoing edges removed; counts; valid graph |
| `breadthFirstFollowsTheDocumentedNeighborOrder` | GraphAlgorithmsTest | Exact BFS order and levels on an eight-vertex graph |
| `depthFirstFollowsTheDocumentedNeighborOrder` | GraphAlgorithmsTest | Exact DFS order; 20,000-vertex chain without stack overflow |
| `cycleDoesNotCauseInfiniteTraversal` | GraphAlgorithmsTest | BFS and DFS finish on a graph with a cycle |
| `isolatedVertexAndOtherComponentsAreNotVisited` | GraphAlgorithmsTest | Isolated start returns only itself; other components not reached |
| `missingStartVertexIsRejected` | GraphAlgorithmsTest | `IllegalArgumentException` for a missing start or destination |
| `reachableAndUnreachableDestinationsAreIdentified` | GraphAlgorithmsTest | Reachable, unreachable, empty path, all reachable vertices |
| `shortestPathUsesRealEdgesAndWorksWithCyclesAndSameVertex` | GraphAlgorithmsTest | Path begins and ends correctly, every pair is an edge, same vertex, cyclic graph |
| `followUpMustBelongToTheSameStudent` | FollowUpServiceTest | Different student and missing record rejected; duplicate link ignored |
| `followUpCannotBeDatedBeforeTheOriginal` | FollowUpServiceTest | Earlier and invalid dates rejected; equal and later dates accepted |
| `chainsAreFoundAndLoopsAreRejected` | FollowUpServiceTest | Reachability, shortest chain, all follow-ups, loop and self-link rejected |
| `removingThroughTheServiceKeepsGraphAndCollectionInStep` | FollowUpServiceTest | Vertex and links removed with the record; PENDING record refused, graph unchanged |
| `consistencyCheckDetectsStaleVertexAndBrokenDateOrder` | FollowUpServiceTest | Direct collection removal and a changed date are detected; cleanup restores consistency |

## Evidence Files

| File | Shows |
| --- | --- |
| `docs/Milestone9_Compilation.png` | Successful compilation of all source and test classes |
| `docs/Milestone9_AllTestResults.png` | The complete BlueJ test run: 116 passed |
| `docs/Milestone9_ApplicationOutput.txt` | Application output, including the Milestone 9 section (graph creation, neighbors, BFS, DFS, reachability, path, rejected links, synchronization) |
| `docs/Milestone9_PerformanceOutput.txt` | Console output of the graph performance experiment |
| `results/Milestone9_GraphResults.csv` | Raw experiment results |

## How the Tests Were Run

1. Open the project in BlueJ and click Compile.
2. Right-click each of the seventeen test classes and select Test All, or use the Run Tests option.
3. Check that the test results window shows 116 passed with no errors and no failures.
