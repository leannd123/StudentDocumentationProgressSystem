import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable result of a BFS or DFS.
 *
 * The level of a vertex is its edge count from the start in a BFS
 * (the minimum) and its search-tree depth in a DFS (not a shortest
 * distance). The result also records how many vertices were processed
 * and how many edges were examined, for the performance experiment.
 *
 * Unreachable policy: isReachable is false, levelOf is -1, and
 * pathTo is an empty list.
 *
 * @param <V> the vertex type
 * @author LeAnn Johnson
 * @version 9.0
 */
public final class TraversalResult<V>
{
    private final V start;
    private final List<V> order;
    private final Set<V> discovered;
    private final Map<V, V> predecessor;
    private final Map<V, Integer> level;
    private final int edgesExamined;

    /**
     * Creates a result with defensive copies.
     *
     * @param start the start vertex
     * @param order vertices in the order they were processed
     * @param predecessor the predecessor of each non-start vertex
     * @param level the level of each discovered vertex
     * @param edgesExamined the number of edges looked at
     * @throws IllegalArgumentException if the start is null
     */
    public TraversalResult(V start, List<V> order,
            Map<V, V> predecessor, Map<V, Integer> level,
            int edgesExamined)
    {
        if (start == null)
        {
            throw new IllegalArgumentException("start must not be null");
        }

        this.start = start;
        this.order = Collections.unmodifiableList(new ArrayList<>(order));
        this.discovered = Collections.unmodifiableSet(
            new LinkedHashSet<>(order));
        this.predecessor = Collections.unmodifiableMap(
            new LinkedHashMap<>(predecessor));
        this.level = Collections.unmodifiableMap(
            new LinkedHashMap<>(level));
        this.edgesExamined = edgesExamined;
    }

    /**
     * @return the start vertex
     */
    public V start()
    {
        return start;
    }

    /**
     * @return the vertices in processing order (unmodifiable)
     */
    public List<V> order()
    {
        return order;
    }

    /**
     * @return the reachable vertices (unmodifiable)
     */
    public Set<V> discovered()
    {
        return discovered;
    }

    /**
     * @return the number of vertices processed
     */
    public int verticesProcessed()
    {
        return order.size();
    }

    /**
     * @return the number of edges examined
     */
    public int edgesExamined()
    {
        return edgesExamined;
    }

    /**
     * @param target the vertex to test
     * @return true if the search reached the target
     */
    public boolean isReachable(V target)
    {
        return discovered.contains(target);
    }

    /**
     * @param target the vertex to test
     * @return the level of the target, or -1 if unreachable
     */
    public int levelOf(V target)
    {
        Integer value = level.get(target);
        return value == null ? -1 : value;
    }

    /**
     * Rebuilds the path from the start to the target by following
     * predecessor links backward.
     *
     * @param target the vertex to reach
     * @return the path in order, or an empty list if unreachable
     * @throws IllegalStateException if the links are inconsistent
     */
    public List<V> pathTo(V target)
    {
        if (!isReachable(target))
        {
            return Collections.emptyList();
        }

        List<V> path = new ArrayList<>();
        V current = target;

        while (current != null)
        {
            path.add(current);

            if (path.size() > order.size())
            {
                throw new IllegalStateException(
                    "predecessor links contain a cycle");
            }

            current = predecessor.get(current);
        }

        Collections.reverse(path);

        if (!path.get(0).equals(start))
        {
            throw new IllegalStateException(
                "predecessor links do not lead to the start");
        }

        return Collections.unmodifiableList(path);
    }
}
