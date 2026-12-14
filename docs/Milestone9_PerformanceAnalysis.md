# Milestone 9 Graph Performance Analysis

**Student Documentation & Progress System**

All numbers below come from `results/Milestone9_GraphResults.csv`, produced by running `GraphPerformanceExperiment` on my own computer. The program saves its output as `graph_performance_results.csv`; the file was renamed `Milestone9_GraphResults.csv` in the repository. Times are in milliseconds per traversal.

## Experiment Design

| Item | Value |
| --- | --- |
| Graph | Directed, unweighted, adjacency list (`AdjacencyListGraph<Integer>`) |
| Vertex counts | 100, 500, 1,000, 2,000, 5,000 |
| Sparse condition | E = 2V (2 edges per vertex on average) |
| Denser condition | E = 10V (10 edges per vertex on average) |
| Algorithms | BFS (queue) and DFS (explicit stack) |
| Start vertex | Vertex 0 in every graph |
| Trials | 3 per algorithm, size and density |
| Traversals per trial | 20; the trial time is divided by 20 |
| Quantities recorded | Total time (`System.nanoTime()`), vertices processed, edges examined, checksum |
| Raw results | `results/Milestone9_GraphResults.csv` (60 rows) |
| Chart | `docs/Milestone9_GraphChart.png` |

**Terminology.** In the formal sense both conditions are sparse, because the number of edges grows linearly with V (a dense graph has a number of edges close to V squared). The second condition is called "denser" because it has 5 times as many edges per vertex as the first. The `density` column of the CSV uses the word `dense` for this denser condition.

**Graph-generation method.** Vertices are the integers 0 to V - 1. Each vertex from 1 upward receives one edge from a randomly chosen earlier vertex, so every vertex is reachable from vertex 0. Random edges between two different vertices are then added until the graph has exactly E edges (a duplicate edge is skipped and redrawn). A fixed random seed (9) makes the graphs repeatable. One graph is built for each size and density, and BFS and DFS both run on that same graph.

**Controls.** A warm-up run is made and discarded. The order of BFS and DFS alternates between trials (BFS first in trials 1 and 3, DFS first in trial 2), so neither algorithm always runs first. The checksum is used to reduce the risk of the JVM optimizing away the measured work; it does not guarantee that all JVM optimizations are prevented.

## Results

![Graph Traversal Performance Comparison](Milestone9_GraphChart.png)

| Algorithm / Representation | Vertices | Edges | Density | Trial 1 | Trial 2 | Trial 3 | Average |
| --- | ---: | ---: | --- | ---: | ---: | ---: | ---: |
| BFS / Adjacency List | 100 | 200 | Sparse | 0.0642 | 0.0442 | 0.0445 | 0.0510 |
| BFS / Adjacency List | 500 | 1,000 | Sparse | 0.2446 | 0.1648 | 0.1683 | 0.1926 |
| BFS / Adjacency List | 1,000 | 2,000 | Sparse | 0.3520 | 0.3424 | 0.3697 | 0.3547 |
| BFS / Adjacency List | 2,000 | 4,000 | Sparse | 0.8805 | 1.0794 | 1.0020 | 0.9873 |
| BFS / Adjacency List | 5,000 | 10,000 | Sparse | 1.6833 | 2.5307 | 1.9113 | 2.0417 |
| DFS / Adjacency List | 100 | 200 | Sparse | 0.0660 | 0.0514 | 0.0613 | 0.0596 |
| DFS / Adjacency List | 500 | 1,000 | Sparse | 0.3526 | 0.2636 | 0.2238 | 0.2800 |
| DFS / Adjacency List | 1,000 | 2,000 | Sparse | 0.3919 | 0.4734 | 0.4447 | 0.4367 |
| DFS / Adjacency List | 2,000 | 4,000 | Sparse | 1.0181 | 1.0833 | 0.7130 | 0.9382 |
| DFS / Adjacency List | 5,000 | 10,000 | Sparse | 2.3844 | 2.6259 | 1.8159 | 2.2754 |
| BFS / Adjacency List | 100 | 1,000 | Denser | 0.0627 | 0.0577 | 0.0932 | 0.0712 |
| BFS / Adjacency List | 500 | 5,000 | Denser | 0.3681 | 0.3391 | 0.3801 | 0.3624 |
| BFS / Adjacency List | 1,000 | 10,000 | Denser | 0.8540 | 0.8393 | 0.7698 | 0.8210 |
| BFS / Adjacency List | 2,000 | 20,000 | Denser | 1.4899 | 1.1573 | 1.1317 | 1.2596 |
| BFS / Adjacency List | 5,000 | 50,000 | Denser | 4.7284 | 3.1023 | 4.0691 | 3.9666 |
| DFS / Adjacency List | 100 | 1,000 | Denser | 0.0736 | 0.0665 | 0.1508 | 0.0970 |
| DFS / Adjacency List | 500 | 5,000 | Denser | 0.3833 | 0.3751 | 0.4015 | 0.3867 |
| DFS / Adjacency List | 1,000 | 10,000 | Denser | 0.9804 | 0.8706 | 1.0207 | 0.9572 |
| DFS / Adjacency List | 2,000 | 20,000 | Denser | 1.8428 | 1.8275 | 1.7681 | 1.8128 |
| DFS / Adjacency List | 5,000 | 50,000 | Denser | 5.7947 | 5.1787 | 4.5026 | 5.1587 |

Every row of the CSV shows `vertices_processed` equal to the number of vertices and `edges_examined` equal to the number of edges. This is the expected result, because every vertex is reachable from vertex 0, and it confirms that BFS and DFS each processed every vertex once and examined every edge once.

### Time per vertex (average time divided by V, in nanoseconds)

| Algorithm / Density | 100 | 500 | 1,000 | 2,000 | 5,000 |
| --- | ---: | ---: | ---: | ---: | ---: |
| BFS sparse | 510 | 385 | 355 | 494 | 408 |
| BFS denser | 712 | 725 | 821 | 630 | 793 |
| DFS sparse | 596 | 560 | 437 | 469 | 455 |
| DFS denser | 970 | 773 | 957 | 906 | 1,032 |

## Empirical Interpretation

**Effect of size.** For each algorithm and density, time grew as the graph grew. From 100 to 5,000 vertices, V + E grows by a factor of 50 in both conditions. The measured time grew by 38 to 40 times for the sparse graphs and by 53 to 56 times for the denser graphs. Time per vertex stayed in a fairly narrow band for each series (for example 355 to 510 ns for BFS on sparse graphs), which is what a running time proportional to V + E predicts when E is a fixed multiple of V.

**Sparse versus denser.** The denser graphs have 5 times as many edges as the sparse graphs at the same V, but they took only about 1.3 to 2.3 times as long (BFS: 1.40, 1.88, 2.31, 1.28 and 1.94 times at the five sizes; DFS: 1.63, 1.38, 2.19, 1.93 and 2.27 times). Time was therefore not proportional to E alone. Each vertex has fixed work (a visited-set check, recording its predecessor and level, and creating a new neighbor list), so the time per edge is smaller than the time per vertex. As a rough estimate from the two 5,000-vertex BFS averages only, vertex work was about 310 ns per vertex and edge work about 50 ns per edge. This is a two-point estimate, not a fitted model.

**BFS versus DFS.** The two algorithms were close on sparse graphs (DFS took 0.95 to 1.45 times as long as BFS). On denser graphs DFS was slower at every size, by 1.07 to 1.44 times, and was 1.30 times slower at 5,000 vertices (5.16 ms against 3.97 ms). Both algorithms do the same asymptotic work, and the trial spread is large (see below), so I do not treat small differences as meaningful. One possible explanation for the consistent denser-graph gap, which I did not test, is that the DFS here creates an iterator and pushes two stack entries for every vertex while BFS pushes one queue entry.

**Representation.** Only the adjacency list was implemented and measured, so this experiment does not compare representations. By arithmetic, an adjacency matrix for 5,000 vertices would need 5,000 x 5,000 = 25,000,000 cells, while the adjacency list for the sparse graph stores 5,000 vertices and 10,000 edges. The follow-up graph in this project is sparse, so the list matches the data.

**Match with theory.** The results agree with the expected Θ(V + E) running time for BFS and DFS with adjacency lists: processed vertices and examined edges equal V and E exactly, and time rose roughly in proportion to V + E. The agreement is approximate, not exact.

## Anomalies and Limitations

- **Timing noise.** In 12 of the 20 configurations the slowest trial was more than 25 percent slower than the fastest. The largest spread was DFS on the denser 100-vertex graph (0.0736, 0.0665 and 0.1508 ms). BFS on the denser 5,000-vertex graph ranged from 3.10 to 4.73 ms. Small averages therefore cannot support fine comparisons.
- **One graph per configuration.** Every trial for a size and density uses the same random graph, so the experiment measures timing variation, not variation between different random graphs.
- **Reachability.** Every vertex was reachable from the start vertex, so the experiment does not measure the cheaper case of a traversal that reaches only part of a disconnected graph.
- **Neighbor snapshots.** `neighborsOf` returns a copy of the neighbor list so callers cannot change the graph. Copying adds allocation work that is included in every measurement. A design that returned a read-only view would probably be faster, but I did not test this.
- **Short runs.** The 100-vertex trials take only about 1 to 3 ms in total (20 traversals), which is close to the resolution at which JVM start-up and garbage-collection effects matter.
- **Memory.** Memory was not measured. The space analysis in the report is theoretical.
- **Single machine and run.** The results come from one run on one computer and may differ on another.
