import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Tests for the directed adjacency-list graph.
 *
 * @author LeAnn Johnson
 * @version 9.0
 */
public class AdjacencyListGraphTest
{
    private Graph<String> graph;

    @BeforeEach
    public void setUp()
    {
        graph = new AdjacencyListGraph<>();
    }

    @Test
    public void newGraphIsEmptyAndVerticesCanBeAdded()
    {
        assertTrue(graph.isEmpty());
        assertEquals(0, graph.vertexCount());
        assertEquals(0, graph.edgeCount());

        assertTrue(graph.addVertex("A"));
        assertTrue(graph.addVertex("B"));
        assertTrue(graph.addVertex("C"));
        assertFalse(graph.addVertex("A"));

        assertFalse(graph.isEmpty());
        assertEquals(3, graph.vertexCount());
        assertTrue(graph.containsVertex("B"));
        assertFalse(graph.containsVertex("Z"));

        assertThrows(IllegalArgumentException.class,
            () -> graph.addVertex(null));
    }

    @Test
    public void edgesAreDirectedAndNeighborsKeepInsertionOrder()
    {
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        assertTrue(graph.addEdge("A", "C"));
        assertTrue(graph.addEdge("A", "B"));

        assertTrue(graph.isDirected());
        assertTrue(graph.containsEdge("A", "B"));
        assertFalse(graph.containsEdge("B", "A"));
        assertEquals(2, graph.edgeCount());
        assertEquals(List.of("C", "B"), graph.neighborsOf("A"));
        assertTrue(graph.neighborsOf("B").isEmpty());
        assertTrue(graph.isValidGraph());
    }

    @Test
    public void duplicateEdgeSelfLoopAndMissingVertexFollowTheRules()
    {
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B");

        assertFalse(graph.addEdge("A", "B"));
        assertEquals(1, graph.edgeCount());

        assertThrows(IllegalArgumentException.class,
            () -> graph.addEdge("A", "A"));
        assertThrows(IllegalArgumentException.class,
            () -> graph.addEdge("A", "Z"));
        assertThrows(IllegalArgumentException.class,
            () -> graph.addEdge("Z", "A"));
        assertThrows(IllegalArgumentException.class,
            () -> graph.neighborsOf("Z"));
        assertEquals(1, graph.edgeCount());
    }

    @Test
    public void removingVertexRemovesIncidentEdges()
    {
        for (String name : List.of("A", "B", "C"))
        {
            graph.addVertex(name);
        }

        graph.addEdge("A", "B");
        graph.addEdge("B", "C");
        graph.addEdge("C", "B");
        graph.addEdge("C", "A");

        assertTrue(graph.removeVertex("B"));

        assertEquals(2, graph.vertexCount());
        assertEquals(1, graph.edgeCount());
        assertFalse(graph.containsEdge("A", "B"));
        assertTrue(graph.containsEdge("C", "A"));
        assertTrue(graph.isValidGraph());
        assertFalse(graph.removeVertex("B"));
    }
}
