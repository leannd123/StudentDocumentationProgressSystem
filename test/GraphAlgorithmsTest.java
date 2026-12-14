import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Tests for breadth-first search, depth-first search and the
 * reachability and path features.
 *
 * Known graph (8 vertices, neighbors in the order the edges are added):
 * A to B, C; B to D, E; C to F; E to G; F to G; G to H.
 * Extra vertices Q (isolated), M and N (M to N) are not connected to A.
 *
 * @author LeAnn Johnson
 * @version 9.0
 */
public class GraphAlgorithmsTest
{
    private Graph<String> known;
    private Graph<String> cyclic;

    @BeforeEach
    public void setUp()
    {
        known = new AdjacencyListGraph<>();

        for (String name : List.of("A", "B", "C", "D", "E", "F", "G", "H",
                "Q", "M", "N"))
        {
            known.addVertex(name);
        }

        known.addEdge("A", "B");
        known.addEdge("A", "C");
        known.addEdge("B", "D");
        known.addEdge("B", "E");
        known.addEdge("C", "F");
        known.addEdge("E", "G");
        known.addEdge("F", "G");
        known.addEdge("G", "H");
        known.addEdge("M", "N");

        // X to Y to Z to X is a cycle; Z also leads to W.
        cyclic = new AdjacencyListGraph<>();

        for (String name : List.of("X", "Y", "Z", "W"))
        {
            cyclic.addVertex(name);
        }

        cyclic.addEdge("X", "Y");
        cyclic.addEdge("Y", "Z");
        cyclic.addEdge("Z", "X");
        cyclic.addEdge("Z", "W");
    }

    @Test
    public void breadthFirstFollowsTheDocumentedNeighborOrder()
    {
        TraversalResult<String> result =
            GraphAlgorithms.breadthFirst(known, "A");

        assertEquals(List.of("A", "B", "C", "D", "E", "F", "G", "H"),
            result.order());
        assertEquals(0, result.levelOf("A"));
        assertEquals(3, result.levelOf("G"));
    }

    @Test
    public void depthFirstFollowsTheDocumentedNeighborOrder()
    {
        TraversalResult<String> result =
            GraphAlgorithms.depthFirst(known, "A");

        assertEquals(List.of("A", "B", "D", "E", "G", "H", "C", "F"),
            result.order());

        // A very long path must not overflow the call stack.
        Graph<Integer> chain = new AdjacencyListGraph<>();

        for (int i = 0; i < 20000; i++)
        {
            chain.addVertex(i);
        }

        for (int i = 1; i < 20000; i++)
        {
            chain.addEdge(i - 1, i);
        }

        TraversalResult<Integer> deep = GraphAlgorithms.depthFirst(chain, 0);

        assertEquals(20000, deep.order().size());
        assertEquals(19999, deep.levelOf(19999));
    }

    @Test
    public void cycleDoesNotCauseInfiniteTraversal()
    {
        assertEquals(List.of("X", "Y", "Z", "W"),
            GraphAlgorithms.breadthFirst(cyclic, "X").order());
        assertEquals(List.of("X", "Y", "Z", "W"),
            GraphAlgorithms.depthFirst(cyclic, "X").order());
    }

    @Test
    public void isolatedVertexAndOtherComponentsAreNotVisited()
    {
        assertEquals(List.of("Q"),
            GraphAlgorithms.breadthFirst(known, "Q").order());
        assertEquals(List.of("Q"),
            GraphAlgorithms.depthFirst(known, "Q").order());

        TraversalResult<String> fromA =
            GraphAlgorithms.breadthFirst(known, "A");

        assertFalse(fromA.isReachable("M"));
        assertFalse(fromA.isReachable("Q"));
        assertEquals(-1, fromA.levelOf("N"));
    }

    @Test
    public void missingStartVertexIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
            () -> GraphAlgorithms.breadthFirst(known, "Z"));
        assertThrows(IllegalArgumentException.class,
            () -> GraphAlgorithms.depthFirst(known, "Z"));
        assertThrows(IllegalArgumentException.class,
            () -> GraphAlgorithms.isReachable(known, "A", "Z"));
    }

    @Test
    public void reachableAndUnreachableDestinationsAreIdentified()
    {
        assertTrue(GraphAlgorithms.isReachable(known, "A", "H"));
        assertFalse(GraphAlgorithms.isReachable(known, "H", "A"));
        assertFalse(GraphAlgorithms.isReachable(known, "A", "N"));
        assertTrue(GraphAlgorithms.shortestPath(known, "A", "N").isEmpty());
        assertEquals(List.of("B", "C", "D", "E", "F", "G", "H"),
            GraphAlgorithms.reachableFrom(known, "A"));
    }

    @Test
    public void shortestPathUsesRealEdgesAndWorksWithCyclesAndSameVertex()
    {
        List<String> path = GraphAlgorithms.shortestPath(known, "A", "H");

        assertEquals("A", path.get(0));
        assertEquals("H", path.get(path.size() - 1));
        assertEquals(5, path.size());

        for (int i = 0; i < path.size() - 1; i++)
        {
            assertTrue(known.containsEdge(path.get(i), path.get(i + 1)));
        }

        assertEquals(List.of("A"),
            GraphAlgorithms.shortestPath(known, "A", "A"));
        assertEquals(List.of("Z", "X", "Y"),
            GraphAlgorithms.shortestPath(cyclic, "Z", "Y"));
        assertEquals(List.of("X", "Y", "Z", "W"),
            GraphAlgorithms.shortestPath(cyclic, "X", "W"));
    }
}
