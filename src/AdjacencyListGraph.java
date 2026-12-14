import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Directed, unweighted graph stored as an adjacency list.
 *
 * Storage: a map from each vertex to a LinkedHashSet of its outgoing
 * neighbors. Neighbors come back in the order the edges were added, so
 * BFS and DFS orders are repeatable. Space is Theta(V + E).
 * edgeCount counts directed edges: A to B and B to A are two edges.
 *
 * @param <V> the vertex type
 * @author LeAnn Johnson
 * @version 9.0
 */
public class AdjacencyListGraph<V> implements Graph<V>
{
    private final Map<V, LinkedHashSet<V>> adjacency;
    private int edgeCount;

    /**
     * Creates an empty graph.
     */
    public AdjacencyListGraph()
    {
        adjacency = new LinkedHashMap<>();
        edgeCount = 0;
    }

    @Override
    public boolean addVertex(V vertex)
    {
        requireNonNull(vertex);

        if (adjacency.containsKey(vertex))
        {
            return false;
        }

        adjacency.put(vertex, new LinkedHashSet<>());
        return true;
    }

    @Override
    public boolean removeVertex(V vertex)
    {
        if (vertex == null || !adjacency.containsKey(vertex))
        {
            return false;
        }

        edgeCount -= adjacency.get(vertex).size();
        adjacency.remove(vertex);

        // A directed edge into the vertex is stored in another
        // vertex's list, so every list must be checked.
        for (LinkedHashSet<V> neighbors : adjacency.values())
        {
            if (neighbors.remove(vertex))
            {
                edgeCount--;
            }
        }

        return true;
    }

    @Override
    public boolean addEdge(V from, V to)
    {
        requireExisting(from);
        requireExisting(to);

        if (from.equals(to))
        {
            throw new IllegalArgumentException(
                "self-loops are not allowed");
        }

        if (!adjacency.get(from).add(to))
        {
            return false;
        }

        edgeCount++;
        return true;
    }

    @Override
    public boolean removeEdge(V from, V to)
    {
        if (!containsEdge(from, to))
        {
            return false;
        }

        adjacency.get(from).remove(to);
        edgeCount--;
        return true;
    }

    @Override
    public boolean containsVertex(V vertex)
    {
        return vertex != null && adjacency.containsKey(vertex);
    }

    @Override
    public boolean containsEdge(V from, V to)
    {
        return containsVertex(from) && adjacency.get(from).contains(to);
    }

    @Override
    public Set<V> vertices()
    {
        return Collections.unmodifiableSet(
            new LinkedHashSet<>(adjacency.keySet()));
    }

    @Override
    public List<V> neighborsOf(V vertex)
    {
        requireExisting(vertex);
        return Collections.unmodifiableList(
            new ArrayList<>(adjacency.get(vertex)));
    }

    @Override
    public int vertexCount()
    {
        return adjacency.size();
    }

    @Override
    public int edgeCount()
    {
        return edgeCount;
    }

    @Override
    public boolean isDirected()
    {
        return true;
    }

    @Override
    public boolean isEmpty()
    {
        return adjacency.isEmpty();
    }

    @Override
    public void clear()
    {
        adjacency.clear();
        edgeCount = 0;
    }

    @Override
    public boolean isValidGraph()
    {
        int counted = 0;

        for (Map.Entry<V, LinkedHashSet<V>> entry : adjacency.entrySet())
        {
            for (V neighbor : entry.getValue())
            {
                if (!adjacency.containsKey(neighbor)
                        || neighbor.equals(entry.getKey()))
                {
                    return false;
                }

                counted++;
            }
        }

        return counted == edgeCount;
    }

    private void requireNonNull(V vertex)
    {
        if (vertex == null)
        {
            throw new IllegalArgumentException(
                "vertex must not be null");
        }
    }

    private void requireExisting(V vertex)
    {
        requireNonNull(vertex);

        if (!adjacency.containsKey(vertex))
        {
            throw new IllegalArgumentException(
                "vertex is not in the graph: " + vertex);
        }
    }
}
