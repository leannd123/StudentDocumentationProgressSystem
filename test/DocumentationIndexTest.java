import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the hash index inside DocumentationCollection: retrieval by ID,
 * duplicate and missing IDs, removal, updates, and consistency with the
 * array of records.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class DocumentationIndexTest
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

    @Test
    public void addedRecordIsRetrievedByIdAsTheSameObject()
    {
        Documentation added = record(1001);
        collection.add(added);

        assertSame(added, collection.findById(1001));

        DocumentationSearchResult result = collection.lookupById(1001);

        assertTrue(result.found());
        assertSame(added, result.match());
        assertEquals(1, result.comparisons());
    }

    @Test
    public void duplicateIdIsRejectedAndTheOriginalIsKept()
    {
        Documentation original = record(1001);
        collection.add(original);

        assertThrows(IllegalArgumentException.class,
            () -> collection.add(record(1001)));

        assertEquals(1, collection.size());
        assertEquals(1, collection.indexStatistics().size());
        assertSame(original, collection.findById(1001));
    }

    @Test
    public void missingAndInvalidIdsReturnNullWithoutException()
    {
        collection.add(record(1001));

        assertNull(collection.findById(9999));
        assertNull(collection.findById(0));
        assertNull(collection.findById(-5));
        assertFalse(collection.lookupById(9999).found());
        assertFalse(collection.remove(9999));
        assertEquals(1, collection.size());
    }

    @Test
    public void removedRecordIsNoLongerRetrievableAndItsIdCanBeReused()
    {
        collection.add(record(1001));
        collection.add(record(1002));
        collection.add(record(1003));

        // A PENDING record cannot be removed, and the index keeps it.
        collection.findById(1003).submitForReview();
        assertThrows(IllegalStateException.class, () -> {
            collection.remove(1003);
        });
        assertEquals(3, collection.size());
        assertEquals(3, collection.indexStatistics().size());
        assertNotNull(collection.findById(1003));

        assertTrue(collection.remove(1002));

        assertNull(collection.findById(1002));
        assertEquals(2, collection.size());
        assertEquals(2, collection.indexStatistics().size());
        assertEquals(1001, collection.get(0).getDocumentationId());
        assertEquals(1003, collection.get(1).getDocumentationId());
        assertFalse(collection.remove(1002));

        collection.add(record(1002));

        assertEquals(1002, collection.findById(1002).getDocumentationId());
        assertEquals(3, collection.size());
    }

    @Test
    public void ratingUpdateIsSeenThroughTheIndexAndTheArray()
    {
        collection.add(record(1001));

        assertTrue(collection.updateRating(1001, 9));

        assertEquals(9, collection.findById(1001).getRating());
        assertSame(collection.get(0), collection.findById(1001));
        assertFalse(collection.updateRating(9999, 3));
    }

    @Test
    public void indexStaysCompleteAndConsistentAcrossResizesAndRemovals()
    {
        for (int id = 1; id <= 300; id++)
        {
            collection.add(record(id));
        }

        assertTrue(collection.indexStatistics().resizeCount() > 0);

        for (int id = 1; id <= 300; id++)
        {
            assertSame(collection.get(id - 1), collection.findById(id));
        }

        for (int id = 2; id <= 300; id += 2)
        {
            assertTrue(collection.remove(id));
        }

        assertEquals(150, collection.size());
        assertEquals(150, collection.indexStatistics().size());

        for (int id = 1; id <= 300; id++)
        {
            if (id % 2 == 0)
            {
                assertNull(collection.findById(id));
            }
            else
            {
                assertEquals(id, collection.findById(id).getDocumentationId());
            }
        }

        for (int i = 0; i < collection.size(); i++)
        {
            assertSame(collection.get(i),
                       collection.findById(collection.get(i).getDocumentationId()));
        }
    }
}
