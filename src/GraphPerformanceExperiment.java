import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Performance experiment for Milestone 9. It measures breadth-first and
 * depth-first search on directed graphs of increasing size with a sparse
 * and a denser edge count.
 *
 * <p>Graph generation: the vertices are the integers 0 to V - 1. Each
 * vertex from 1 upward receives one edge from a randomly chosen earlier
 * vertex, which guarantees that every vertex is reachable from vertex 0.
 * Random edges between two different vertices are then added until the
 * graph has exactly E edges (a duplicate edge is skipped and redrawn).
 * Sparse graphs have E = 2V; denser graphs have E = 10V. A fixed random
 * seed makes the graphs repeatable.</p>
 *
 * <p>For every size and density, one graph is built and BFS and DFS both
 * start at vertex 0. A trial runs each algorithm REPEATS times and records
 * the total time with System.nanoTime(), the vertices processed and the
 * edges examined by one traversal, and a checksum. The checksum is used to
 * reduce the risk of the JVM optimizing away the measured work. It does
 * not guarantee that all JVM optimizations are prevented. The order of the
 * two algorithms alternates between trials so that neither always runs
 * first. The results are printed as CSV and saved to a file.</p>
 *
 * @author LeAnn Johnson
 * @version 9.0
 */
public class GraphPerformanceExperiment
{
    private static final int[] SIZES = { 100, 500, 1000, 2000, 5000 };
    private static final int SPARSE_FACTOR = 2;
    private static final int DENSE_FACTOR = 10;
    private static final int TRIALS = 3;
    private static final int REPEATS = 20;
    private static final long SEED = 9;
    private static final String OUTPUT_FILE = "graph_performance_results.csv";

    /**
     * Runs the experiment and writes the results.
     *
     * @param args not used
     */
    public static void main(String[] args)
    {
        Random random = new Random(SEED);

        // Warm-up so that the first measured trial is not the first time
        // the JVM runs this code. The results are discarded.
        Graph<Integer> warmUp = createGraph(500, 5000, random);

        for (int i = 0; i < 50; i++)
        {
            GraphAlgorithms.breadthFirst(warmUp, 0);
            GraphAlgorithms.depthFirst(warmUp, 0);
        }

        List<String> lines = new ArrayList<>();
        lines.add("algorithm,density,vertices,edges,trial,repeats,"
            + "total_ns,vertices_processed,edges_examined,checksum");

        for (int size : SIZES)
        {
            for (int factor : new int[] { SPARSE_FACTOR, DENSE_FACTOR })
            {
                String density = factor == SPARSE_FACTOR ? "sparse" : "dense";
                int edges = size * factor;
                Graph<Integer> graph = createGraph(size, edges, random);

                for (int trial = 1; trial <= TRIALS; trial++)
                {
                    boolean bfsFirst = trial % 2 == 1;

                    if (bfsFirst)
                    {
                        lines.add(measure(true, density, graph, trial));
                        lines.add(measure(false, density, graph, trial));
                    }
                    else
                    {
                        lines.add(measure(false, density, graph, trial));
                        lines.add(measure(true, density, graph, trial));
                    }
                }
            }
        }

        for (String line : lines)
        {
            System.out.println(line);
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(OUTPUT_FILE)))
        {
            for (String line : lines)
            {
                out.println(line);
            }

            System.out.println("\nSaved to " + OUTPUT_FILE);
        }
        catch (IOException e)
        {
            System.out.println("Could not save the CSV file: "
                + e.getMessage());
        }
    }

    // Builds a graph with the given vertex and edge counts. Every vertex
    // is reachable from vertex 0.
    private static Graph<Integer> createGraph(int vertices, int edges,
        Random random)
    {
        Graph<Integer> graph = new AdjacencyListGraph<>();

        for (int v = 0; v < vertices; v++)
        {
            graph.addVertex(v);
        }

        for (int v = 1; v < vertices; v++)
        {
            graph.addEdge(random.nextInt(v), v);
        }

        while (graph.edgeCount() < edges)
        {
            int from = random.nextInt(vertices);
            int to = random.nextInt(vertices);

            if (from != to)
            {
                graph.addEdge(from, to);
            }
        }

        return graph;
    }

    // Runs one algorithm REPEATS times from vertex 0 and returns one CSV row.
    private static String measure(boolean breadthFirst, String density,
        Graph<Integer> graph, int trial)
    {
        long checksum = 0;
        int processed = 0;
        int examined = 0;

        long start = System.nanoTime();

        for (int i = 0; i < REPEATS; i++)
        {
            TraversalResult<Integer> result = breadthFirst
                ? GraphAlgorithms.breadthFirst(graph, 0)
                : GraphAlgorithms.depthFirst(graph, 0);

            processed = result.verticesProcessed();
            examined = result.edgesExamined();
            checksum += result.order().get(result.order().size() - 1)
                + examined;
        }

        long elapsed = System.nanoTime() - start;

        return (breadthFirst ? "BFS" : "DFS") + "," + density + ","
            + graph.vertexCount() + "," + graph.edgeCount() + "," + trial
            + "," + REPEATS + "," + elapsed + "," + processed + ","
            + examined + "," + checksum;
    }
}
