import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Tests for FollowUpService and its integration with the documentation
 * collection and the priority review queue.
 *
 * @author LeAnn Johnson
 * @version 9.0
 */
public class FollowUpServiceTest
{
    private Student emma;
    private Student noah;
    private ContentArea math;
    private DocumentationCollection collection;
    private FollowUpService service;

    @BeforeEach
    public void setUp()
    {
        emma = new Student(101, "Emma", 4, "Oak School", "Class A");
        noah = new Student(102, "Noah", 5, "Oak School", "Class A");
        math = new ContentArea(1, "Mathematics", "Counting skills");
        collection = new DocumentationCollection();
        service = new FollowUpService(collection);
    }

    // Adds a record to the collection and returns it.
    private Documentation addRecord(int id, Student student, String date)
    {
        Documentation record = new Documentation(id, student, math, date,
            "Counting", "Note " + id, 5, null);

        collection.add(record);
        return record;
    }

    @Test
    public void followUpMustBelongToTheSameStudent()
    {
        addRecord(1, emma, "2026-12-01");
        addRecord(2, emma, "2026-12-02");
        addRecord(3, noah, "2026-12-02");

        assertThrows(IllegalArgumentException.class,
            () -> service.addFollowUp(1, 3));
        assertThrows(IllegalArgumentException.class,
            () -> service.addFollowUp(1, 99));
        assertEquals(0, service.followUpCount());

        assertTrue(service.addFollowUp(1, 2));
        assertFalse(service.addFollowUp(1, 2));
        assertEquals(1, service.followUpCount());
        assertEquals(2, service.recordCount());
    }

    @Test
    public void followUpCannotBeDatedBeforeTheOriginal()
    {
        addRecord(1, emma, "2026-12-05");
        addRecord(2, emma, "2026-12-01");
        addRecord(3, emma, "2026-12-05");
        addRecord(4, emma, "2026-12-09");
        addRecord(5, emma, "next week");

        assertThrows(IllegalArgumentException.class,
            () -> service.addFollowUp(1, 2));
        assertThrows(IllegalArgumentException.class,
            () -> service.addFollowUp(1, 5));

        assertTrue(service.addFollowUp(1, 3));
        assertTrue(service.addFollowUp(1, 4));
        assertEquals(2, service.followUpCount());
        assertTrue(service.isConsistent());
    }

    @Test
    public void chainsAreFoundAndLoopsAreRejected()
    {
        for (int id = 1; id <= 4; id++)
        {
            addRecord(id, emma, "2026-12-01");
        }

        service.addFollowUp(1, 2);
        service.addFollowUp(2, 3);
        service.addRecord(4);

        assertTrue(service.hasFollowUpChain(1, 3));
        assertFalse(service.hasFollowUpChain(3, 1));
        assertFalse(service.hasFollowUpChain(1, 4));
        assertEquals(List.of(1, 2, 3), idsOf(service.shortestChain(1, 3)));
        assertEquals(List.of(2, 3), idsOf(service.allFollowUpsOf(1)));

        service.addFollowUp(1, 3);
        assertEquals(List.of(1, 3), idsOf(service.shortestChain(1, 3)));

        assertThrows(IllegalArgumentException.class,
            () -> service.addFollowUp(3, 1));
        assertThrows(IllegalArgumentException.class,
            () -> service.addFollowUp(2, 2));
        assertEquals(3, service.followUpCount());
        assertTrue(service.isConsistent());
    }

    @Test
    public void removingThroughTheServiceKeepsGraphAndCollectionInStep()
    {
        for (int id = 1; id <= 3; id++)
        {
            addRecord(id, emma, "2026-12-01");
        }

        service.addFollowUp(1, 2);
        service.addFollowUp(2, 3);

        assertTrue(service.removeRecord(2));

        assertNull(collection.findById(2));
        assertFalse(service.containsRecord(2));
        assertEquals(2, service.recordCount());
        assertEquals(0, service.followUpCount());
        assertTrue(service.isConsistent());

        PriorityReviewService review = new PriorityReviewService(collection);
        review.submitForPriorityReview(3);

        assertThrows(IllegalStateException.class,
            () -> service.removeRecord(3));
        assertTrue(service.containsRecord(3));
        assertNotNull(collection.findById(3));
        assertTrue(service.isConsistent());
    }

    @Test
    public void consistencyCheckDetectsStaleVertexAndBrokenDateOrder()
    {
        Documentation first = addRecord(1, emma, "2026-12-01");
        addRecord(2, emma, "2026-12-02");
        addRecord(3, emma, "2026-12-03");

        service.addFollowUp(1, 2);
        service.addFollowUp(2, 3);
        assertTrue(service.isConsistent());

        // Removing directly through the collection leaves a stale vertex.
        collection.remove(3);
        assertFalse(service.isConsistent());

        // Removing through the service cleans the stale vertex.
        service.removeRecord(3);
        assertTrue(service.isConsistent());

        // Changing a date after linking can break the date order.
        first.setDate("2026-12-20");
        assertFalse(service.isConsistent());
    }

    private static List<Integer> idsOf(List<Documentation> records)
    {
        return records.stream().map(Documentation::getDocumentationId)
            .toList();
    }
}
