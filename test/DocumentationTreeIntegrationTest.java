import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the ID tree inside DocumentationCollection stays in step with
 * the array and the hash index.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class DocumentationTreeIntegrationTest
{
    private Student student;
    private ContentArea contentArea;
    private DocumentationCollection collection;

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        contentArea = new ContentArea(1, "Mathematics", "Counting skills");
        collection = new DocumentationCollection();
    }

    private Documentation record(int id)
    {
        return new Documentation(id, student, contentArea, "2026-12-01",
                                 "Counting", "Counted objects", 5, null);
    }

    private List<Integer> idsOf(List<Documentation> records)
    {
        List<Integer> ids = new ArrayList<>();

        for (Documentation record : records)
        {
            ids.add(record.getDocumentationId());
        }

        return ids;
    }

    @Test
    public void recordsAddedOutOfOrderComeBackInIdOrderWithoutChangingTheArray()
    {
        collection.add(record(1040));
        collection.add(record(1020));
        collection.add(record(1070));
        collection.add(record(1010));

        assertEquals(List.of(1010, 1020, 1040, 1070),
            idsOf(collection.recordsInIdOrder()));
        assertEquals(1040, collection.get(0).getDocumentationId());
        assertEquals(1010, collection.get(3).getDocumentationId());
        assertEquals(1010, collection.lowestIdRecord().getDocumentationId());
        assertEquals(1070, collection.highestIdRecord().getDocumentationId());
        assertEquals(List.of(1020, 1040),
            idsOf(collection.recordsInIdRange(1015, 1050)));
        assertEquals(4, collection.idTreeSize());
        assertTrue(collection.idTreeIsConsistent());
    }

    @Test
    public void rejectedDuplicateAndRemovedRecordLeaveTheTreeInStep()
    {
        Documentation original = record(1020);
        collection.add(record(1040));
        collection.add(original);
        collection.add(record(1070));

        assertThrows(IllegalArgumentException.class,
            () -> collection.add(record(1020)));
        assertEquals(3, collection.idTreeSize());

        assertTrue(collection.remove(1040));

        assertEquals(2, collection.size());
        assertEquals(2, collection.idTreeSize());
        assertEquals(List.of(1020, 1070),
            idsOf(collection.recordsInIdOrder()));
        assertFalse(collection.remove(1040));
        assertTrue(collection.idTreeIsConsistent());
    }

    @Test
    public void pendingRecordCannotBeRemovedAndRatingUpdateIsSeenInTheTree()
    {
        Documentation pending = record(1020);
        collection.add(record(1040));
        collection.add(pending);
        pending.submitForReview();

        assertThrows(IllegalStateException.class,
            () -> collection.remove(1020));

        assertEquals(2, collection.size());
        assertEquals(2, collection.idTreeSize());
        assertSame(pending, collection.recordsInIdOrder().get(0));

        assertTrue(collection.updateRating(1040, 9));
        assertEquals(9, collection.recordsInIdOrder().get(1).getRating());
        assertTrue(collection.idTreeIsConsistent());
    }
}
