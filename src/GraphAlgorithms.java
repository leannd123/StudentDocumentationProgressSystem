import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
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
     * Depth-first search using an explicit stack (ArrayDeque) that holds
     * one neighbor iterator per active vertex. The first neighbor in the
     * graph's order is explored first, so the order is the same as a
     * recursive search, but a long path cannot cause a
     * StackOverflowError. Each active vertex holds a snapshot of its
     * neighbors, so auxiliary space is O(V + E). Time is Theta(V + E).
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
        Deque<V> path = new ArrayDeque<>();
        Deque<Iterator<V>> pending = new ArrayDeque<>();
        int edgesExamined = 0;

        visited.add(start);
        depth.put(start, 0);
        order.add(start);
        path.push(start);
        pending.push(graph.neighborsOf(start).iterator());

        while (!pending.isEmpty())
        {
            Iterator<V> neighbors = pending.peek();

            if (!neighbors.hasNext())
            {
                // Every neighbor of the top vertex has been handled:
                // backtrack.
                pending.pop();
                path.pop();
                continue;
            }

            V current = path.peek();
            V neighbor = neighbors.next();
            edgesExamined++;

            if (visited.add(neighbor))
            {
                predecessor.put(neighbor, current);
                depth.put(neighbor, depth.get(current) + 1);
                order.add(neighbor);
                path.push(neighbor);
                pending.push(graph.neighborsOf(neighbor).iterator());
            }
        }

        return new TraversalResult<>(
            start, order, predecessor, depth, edgesExamined);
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
