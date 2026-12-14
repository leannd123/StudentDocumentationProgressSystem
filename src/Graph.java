import java.util.List;
import java.util.Set;

/**
 * Contract for a directed, unweighted graph.
 *
 * Policies shared by every implementation: null vertices are rejected,
 * self-loops are rejected, a duplicate vertex or edge is not added a
 * second time, an edge endpoint must already be a vertex, and returned
 * collections are snapshots that do not expose internal state.
 *
 * @param <V> the vertex type
 * @author LeAnn Johnson
 * @version 9.0
 */
public interface Graph<V>
{
    /**
     * Adds a vertex.
     *
     * @param vertex the vertex to add
     * @return true if added, false if it was already present
     * @throws IllegalArgumentException if the vertex is null
     */
    boolean addVertex(V vertex);

    /**
     * Removes a vertex and every edge that starts or ends at it.
     *
     * @param vertex the vertex to remove
     * @return true if removed, false if it was not present
     */
    boolean removeVertex(V vertex);

    /**
     * Adds a directed edge from one vertex to another.
     *
     * @param from the start of the edge
     * @param to the end of the edge
     * @return true if added, false if the edge already existed
     * @throws IllegalArgumentException if an endpoint is missing or
     *         the edge is a self-loop
     */
    boolean addEdge(V from, V to);

    /**
     * Removes a directed edge.
     *
     * @param from the start of the edge
     * @param to the end of the edge
     * @return true if removed, false if it was not present
     */
    boolean removeEdge(V from, V to);

    /**
     * @param vertex the vertex to look for
     * @return true if the vertex is in the graph
     */
    boolean containsVertex(V vertex);

    /**
     * @param from the start of the edge
     * @param to the end of the edge
     * @return true if the directed edge exists
     */
    boolean containsEdge(V from, V to);

    /**
     * @return a snapshot of all vertices in insertion order
     */
    Set<V> vertices();

    /**
     * @param vertex the vertex whose outgoing neighbors are wanted
     * @return a snapshot list of outgoing neighbors in insertion order
     * @throws IllegalArgumentException if the vertex is missing
     */
    List<V> neighborsOf(V vertex);

    /**
     * @return the number of vertices
     */
    int vertexCount();

    /**
     * @return the number of directed edges
     */
    int edgeCount();

    /**
     * @return true if edges have a direction
     */
    boolean isDirected();

    /**
     * @return true if the graph has no vertices
     */
    boolean isEmpty();

    /**
     * Removes every vertex and edge.
     */
    void clear();

    /**
     * Checks the graph invariants.
     *
     * @return true if every invariant holds
     */
    boolean isValidGraph();
}
