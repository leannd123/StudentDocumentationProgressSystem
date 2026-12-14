import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Breadth-first search, depth-first search and the reachability and
 * path features built on them.
 *
 * Neighbor order is the graph's own order (insertion order for
 * AdjacencyListGraph). With adjacency lists, a complete BFS or DFS is
 * Theta(V + E). Nothing here calls a library graph algorithm.
 *
 * @author LeAnn Johnson
 * @version 9.0
 */
public final class GraphAlgorithms
{
    private GraphAlgorithms()
    {
    }

    /**
     * Breadth-first search with a FIFO queue. A vertex is marked
     * visited when it is queued, so no vertex is queued twice.
     *
     * @param <V> the vertex type
     * @param graph the graph to search
     * @param start the start vertex
     * @return order, hop levels, predecessors and work counts
     * @throws IllegalArgumentException if the start vertex is missing
     */
    public static <V> TraversalResult<V> breadthFirst(
            Graph<V> graph, V start)
    {
        requireVertex(graph, start);

        List<V> order = new ArrayList<>();
        Set<V> visited = new HashSet<>();
        Map<V, V> predecessor = new LinkedHashMap<>();
        Map<V, Integer> level = new LinkedHashMap<>();
        Deque<V> queue = new ArrayDeque<>();
        int edgesExamined = 0;

        visited.add(start);
        level.put(start, 0);
        queue.addLast(start);

        while (!queue.isEmpty())
        {
            V current = queue.removeFirst();
            order.add(current);

            for (V neighbor : graph.neighborsOf(current))
            {
                edgesExamined++;

                if (visited.add(neighbor))
                {
                    predecessor.put(neighbor, current);
                    level.put(neighbor, level.get(current) + 1);
                    queue.addLast(neighbor);
                }
            }
        }

        return new TraversalResult<>(
            start, order, predecessor, level, edgesExamined);
    }

    /**
     * Depth-first search using a private recursive helper. The first
     * neighbor in the graph's order is explored first. Recursion depth
     * can reach V on a long chain. Each active call also holds a snapshot
     * of its vertex's neighbors, so auxiliary space is O(V + E).
     *
     * @param <V> the vertex type
     * @param graph the graph to search
     * @param start the start vertex
     * @return order, depths, predecessors and work counts
     * @throws IllegalArgumentException if the start vertex is missing
     */
    public static <V> TraversalResult<V> depthFirst(
            Graph<V> graph, V start)
    {
        requireVertex(graph, start);

        List<V> order = new ArrayList<>();
        Set<V> visited = new HashSet<>();
        Map<V, V> predecessor = new LinkedHashMap<>();
        Map<V, Integer> depth = new LinkedHashMap<>();
        int[] edgesExamined = new int[1];

        depth.put(start, 0);
        visit(graph, start, order, visited, predecessor, depth,
            edgesExamined);

        return new TraversalResult<>(
            start, order, predecessor, depth, edgesExamined[0]);
    }

    private static <V> void visit(
            Graph<V> graph, V current, List<V> order, Set<V> visited,
            Map<V, V> predecessor, Map<V, Integer> depth,
            int[] edgesExamined)
    {
        visited.add(current);
        order.add(current);

        for (V neighbor : graph.neighborsOf(current))
        {
            edgesExamined[0]++;

            if (!visited.contains(neighbor))
            {
                predecessor.put(neighbor, current);
                depth.put(neighbor, depth.get(current) + 1);
                visit(graph, neighbor, order, visited, predecessor,
                    depth, edgesExamined);
            }
        }
    }

    /**
     * Tells whether a directed path exists from one vertex to another.
     * A vertex can always reach itself.
     *
     * @param <V> the vertex type
     * @param graph the graph to search
     * @param from the start vertex
     * @param to the destination vertex
     * @return true if a path exists
     * @throws IllegalArgumentException if either vertex is missing
     */
    public static <V> boolean isReachable(Graph<V> graph, V from, V to)
    {
        requireVertex(graph, to);
        return breadthFirst(graph, from).isReachable(to);
    }

    /**
     * Finds a path with the fewest edges (BFS). When several shortest
     * paths exist, the one found first under the neighbor order is used.
     *
     * @param <V> the vertex type
     * @param graph the graph to search
     * @param from the start vertex
     * @param to the destination vertex
     * @return the path including both ends, a one-vertex list when
     *         from equals to, or an empty list if no path exists
     * @throws IllegalArgumentException if either vertex is missing
     */
    public static <V> List<V> shortestPath(Graph<V> graph, V from, V to)
    {
        requireVertex(graph, to);
        return breadthFirst(graph, from).pathTo(to);
    }

    /**
     * Lists every vertex reachable from the start, not including the
     * start itself, in BFS order.
     *
     * @param <V> the vertex type
     * @param graph the graph to search
     * @param start the start vertex
     * @return the reachable vertices, possibly empty
     * @throws IllegalArgumentException if the start vertex is missing
     */
    public static <V> List<V> reachableFrom(Graph<V> graph, V start)
    {
        List<V> order = new ArrayList<>(
            breadthFirst(graph, start).order());
        order.remove(0);
        return Collections.unmodifiableList(order);
    }

    private static <V> void requireVertex(Graph<V> graph, V vertex)
    {
        if (graph == null)
        {
            throw new IllegalArgumentException("graph must not be null");
        }

        if (!graph.containsVertex(vertex))
        {
            throw new IllegalArgumentException(
                "vertex is not in the graph: " + vertex);
        }
    }
}
