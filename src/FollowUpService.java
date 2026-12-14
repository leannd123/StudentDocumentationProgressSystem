import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tracks which documentation records follow up on other records.
 *
 * Model: each vertex is a documentation ID. A directed edge from A to B
 * means "record B is a follow-up to record A". The graph stores IDs, not
 * Documentation objects; the DocumentationCollection stays the
 * authoritative source of the records.
 *
 * Rules for a follow-up edge:
 * both records must exist in the collection, they must belong to the
 * same student, the follow-up's date must be the same as or later than
 * the original's date (dates are yyyy-MM-dd), a record cannot follow
 * itself, a duplicate edge is not added again, and an edge that would
 * create a loop of follow-ups is rejected.
 *
 * Records must be removed through removeRecord so the vertex and its
 * edges are removed with the record. Removing a record directly through
 * the collection leaves a stale vertex, which isConsistent detects.
 *
 * Known limitation: the same-student and date rules are checked when a
 * link is added. Changing a record's date afterward (through the
 * collection) is not blocked; isConsistent detects the broken order.
 *
 * @author LeAnn Johnson
 * @version 9.0
 */
public class FollowUpService
{
    private final DocumentationCollection collection;
    private final Graph<Integer> graph;

    /**
     * Creates a service with an empty follow-up graph.
     *
     * @param collection the collection that owns the records
     * @throws IllegalArgumentException if the collection is null
     */
    public FollowUpService(DocumentationCollection collection)
    {
        if (collection == null)
        {
            throw new IllegalArgumentException(
                "collection must not be null");
        }

        this.collection = collection;
        this.graph = new AdjacencyListGraph<>();
    }

    /**
     * Adds a record to the follow-up graph without any relationship.
     *
     * @param documentationId the ID of a record in the collection
     * @return true if added, false if it was already in the graph
     * @throws IllegalArgumentException if the record is not in the
     *         collection
     */
    public boolean addRecord(int documentationId)
    {
        requireRecord(documentationId);
        return graph.addVertex(documentationId);
    }

    /**
     * Records that one documentation record follows up on another.
     * Records that are not yet in the graph are added.
     *
     * @param originalId the ID of the earlier record
     * @param followUpId the ID of the record that follows it
     * @return true if added, false if the relationship already existed
     * @throws IllegalArgumentException if a record is missing, both IDs
     *         are the same, the students differ, a date is not valid,
     *         the follow-up is dated before the original, or the edge
     *         would create a loop
     */
    public boolean addFollowUp(int originalId, int followUpId)
    {
        Documentation original = requireRecord(originalId);
        Documentation followUp = requireRecord(followUpId);

        if (originalId == followUpId)
        {
            throw new IllegalArgumentException(
                "A record cannot follow up on itself");
        }

        if (original.getStudent().getStudentId()
                != followUp.getStudent().getStudentId())
        {
            throw new IllegalArgumentException(
                "A follow-up must belong to the same student");
        }

        if (parseDate(followUp).isBefore(parseDate(original)))
        {
            throw new IllegalArgumentException(
                "A follow-up cannot be dated before the original record");
        }

        if (graph.containsEdge(originalId, followUpId))
        {
            return false;
        }

        if (graph.containsVertex(originalId)
                && graph.containsVertex(followUpId)
                && GraphAlgorithms.isReachable(
                    graph, followUpId, originalId))
        {
            throw new IllegalArgumentException(
                "This follow-up would create a loop");
        }

        graph.addVertex(originalId);
        graph.addVertex(followUpId);
        return graph.addEdge(originalId, followUpId);
    }

    /**
     * Removes a follow-up relationship. The records stay in the graph.
     *
     * @param originalId the ID of the earlier record
     * @param followUpId the ID of the follow-up record
     * @return true if removed, false if it was not present
     */
    public boolean removeFollowUp(int originalId, int followUpId)
    {
        return graph.removeEdge(originalId, followUpId);
    }

    /**
     * Removes a record from the collection and, with it, its vertex and
     * every follow-up edge that touches it. If the collection refuses
     * the removal (a record waiting for review), the graph is not
     * changed.
     *
     * @param documentationId the ID to remove
     * @return true if the record or its vertex was removed
     * @throws IllegalStateException if the record is PENDING review
     */
    public boolean removeRecord(int documentationId)
    {
        boolean removedRecord = collection.remove(documentationId);
        boolean removedVertex = graph.removeVertex(documentationId);
        return removedRecord || removedVertex;
    }

    /**
     * Lists the records that directly follow up on a record, in the
     * order the relationships were added.
     *
     * @param documentationId the ID of the original record
     * @return the direct follow-up records, possibly empty
     * @throws IllegalArgumentException if the record is not in the graph
     */
    public List<Documentation> followUpsOf(int documentationId)
    {
        return toRecords(graph.neighborsOf(documentationId));
    }

    /**
     * Tells whether a chain of follow-ups leads from one record to
     * another. A record always reaches itself.
     *
     * @param fromId the ID of the earlier record
     * @param toId the ID of the later record
     * @return true if a chain exists
     * @throws IllegalArgumentException if either ID is not in the graph
     */
    public boolean hasFollowUpChain(int fromId, int toId)
    {
        return GraphAlgorithms.isReachable(graph, fromId, toId);
    }

    /**
     * Finds the shortest follow-up chain (fewest links) between records.
     *
     * @param fromId the ID of the earlier record
     * @param toId the ID of the later record
     * @return the records in order, including both ends, or an empty
     *         list if no chain exists
     * @throws IllegalArgumentException if either ID is not in the graph
     */
    public List<Documentation> shortestChain(int fromId, int toId)
    {
        return toRecords(GraphAlgorithms.shortestPath(graph, fromId, toId));
    }

    /**
     * Lists every record that follows from a record, directly or
     * through other follow-ups, in breadth-first order.
     *
     * @param documentationId the ID of the original record
     * @return the later records, possibly empty
     * @throws IllegalArgumentException if the record is not in the graph
     */
    public List<Documentation> allFollowUpsOf(int documentationId)
    {
        return toRecords(
            GraphAlgorithms.reachableFrom(graph, documentationId));
    }

    /**
     * @param startId the ID to start from
     * @return the IDs in breadth-first order
     * @throws IllegalArgumentException if the ID is not in the graph
     */
    public List<Integer> breadthFirstIds(int startId)
    {
        return GraphAlgorithms.breadthFirst(graph, startId).order();
    }

    /**
     * @param startId the ID to start from
     * @return the IDs in depth-first order
     * @throws IllegalArgumentException if the ID is not in the graph
     */
    public List<Integer> depthFirstIds(int startId)
    {
        return GraphAlgorithms.depthFirst(graph, startId).order();
    }

    /**
     * @return a snapshot of the IDs in the graph
     */
    public List<Integer> recordIds()
    {
        return Collections.unmodifiableList(
            new ArrayList<>(graph.vertices()));
    }

    /**
     * @param documentationId the ID to look for
     * @return true if the ID is a vertex of the graph
     */
    public boolean containsRecord(int documentationId)
    {
        return graph.containsVertex(documentationId);
    }

    /**
     * @return the number of records in the graph
     */
    public int recordCount()
    {
        return graph.vertexCount();
    }

    /**
     * @return the number of follow-up relationships
     */
    public int followUpCount()
    {
        return graph.edgeCount();
    }

    /**
     * @return true if no record is in the graph
     */
    public boolean isEmpty()
    {
        return graph.isEmpty();
    }

    /**
     * Prints each record ID and the IDs that directly follow it.
     */
    public void displayGraph()
    {
        if (graph.isEmpty())
        {
            System.out.println("The follow-up graph is empty.");
            return;
        }

        for (Integer id : graph.vertices())
        {
            System.out.println("ID " + id + " -> " + graph.neighborsOf(id));
        }

        System.out.println("Records: " + graph.vertexCount()
            + ", follow-up links: " + graph.edgeCount());
    }

    /**
     * Checks that the graph agrees with the collection: the graph is
     * valid, every vertex is a record in the collection, and every edge
     * still joins records of the same student with dates in order and
     * does not close a loop.
     *
     * Each edge needs one reachability search, so the worst case is
     * O(V + E(V + E)), assuming expected constant-time record lookups.
     *
     * @return true if the graph is consistent with the collection
     */
    public boolean isConsistent()
    {
        if (!graph.isValidGraph())
        {
            return false;
        }

        for (Integer id : graph.vertices())
        {
            if (collection.findById(id) == null)
            {
                return false;
            }
        }

        try
        {
            for (Integer from : graph.vertices())
            {
                for (Integer to : graph.neighborsOf(from))
                {
                    Documentation original = collection.findById(from);
                    Documentation followUp = collection.findById(to);

                    if (original.getStudent().getStudentId()
                            != followUp.getStudent().getStudentId()
                            || parseDate(followUp)
                                .isBefore(parseDate(original))
                            || GraphAlgorithms.isReachable(
                                graph, to, from))
                    {
                        return false;
                    }
                }
            }
        }
        catch (IllegalArgumentException e)
        {
            return false;
        }

        return true;
    }

    private Documentation requireRecord(int documentationId)
    {
        Documentation record = collection.findById(documentationId);

        if (record == null)
        {
            throw new IllegalArgumentException(
                "No record with ID " + documentationId);
        }

        return record;
    }

    private LocalDate parseDate(Documentation record)
    {
        try
        {
            return LocalDate.parse(record.getDate());
        }
        catch (DateTimeParseException e)
        {
            throw new IllegalArgumentException(
                "Record " + record.getDocumentationId()
                + " needs a date in the form yyyy-MM-dd");
        }
    }

    private List<Documentation> toRecords(List<Integer> ids)
    {
        List<Documentation> records = new ArrayList<>();

        for (Integer id : ids)
        {
            Documentation record = collection.findById(id);

            if (record == null)
            {
                throw new IllegalStateException(
                    "The graph refers to missing record " + id);
            }

            records.add(record);
        }

        return Collections.unmodifiableList(records);
    }
}
