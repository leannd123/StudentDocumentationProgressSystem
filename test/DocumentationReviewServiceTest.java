import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the review workflow: submission, processing order,
 * status changes, rejected submissions, and integration
 * with the DocumentationCollection.
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
public class DocumentationReviewServiceTest
{
    private DocumentationCollection collection;
    private DocumentationReviewService service;
    private Documentation first;
    private Documentation second;
    private Documentation third;
    private Documentation fourth;

    @BeforeEach
    public void setUp()
    {
        collection = new DocumentationCollection();

        Student student = new Student(101, "Emma", 4, "Oak School", "Class A");
        ContentArea contentArea = new ContentArea(1, "Mathematics", "Counting skills");

        first = new Documentation(1001, student, contentArea,
                "2026-11-29", "Counting", "Counted objects", 5, null);
        second = new Documentation(1002, student, contentArea,
                "2026-11-29", "Sorting", "Sorted shapes", 7, null);
        third = new Documentation(1003, student, contentArea,
                "2026-11-29", "Patterns", "Created patterns", 9, null);
        fourth = new Documentation(1004, student, contentArea,
                "2026-11-29", "Measuring", "Compared lengths", 8, null);

        collection.add(first);
        collection.add(second);
        collection.add(third);
        collection.add(fourth);

        service = new DocumentationReviewService(collection);
    }

    @Test
    public void testSubmitForReview()
    {
        assertEquals(ReviewStatus.NOT_SUBMITTED, first.getReviewStatus());
        assertTrue(service.isEmpty());
        assertEquals(0, service.size());

        service.submitForReview(1001);

        assertEquals(ReviewStatus.PENDING, first.getReviewStatus());
        assertEquals(1, service.size());
        assertFalse(service.isEmpty());
        assertSame(first, service.peekNext());
    }

    @Test
    public void testProcessRecordsInFIFOOrder()
    {
        // Submitted in a different order than they sit in the collection.
        service.submitForReview(1003);
        service.submitForReview(1001);
        service.submitForReview(1004);
        service.submitForReview(1002);

        assertEquals(4, service.size());

        assertSame(third, service.processNext());
        assertSame(first, service.processNext());
        assertSame(fourth, service.processNext());
        assertSame(second, service.processNext());

        assertTrue(service.isEmpty());
        assertEquals(ReviewStatus.REVIEWED, first.getReviewStatus());
        assertEquals(ReviewStatus.REVIEWED, second.getReviewStatus());
        assertEquals(ReviewStatus.REVIEWED, third.getReviewStatus());
        assertEquals(ReviewStatus.REVIEWED, fourth.getReviewStatus());

        // The original collection still holds all four records.
        assertEquals(4, collection.size());
        assertSame(first, collection.findById(1001));
        assertSame(second, collection.findById(1002));
        assertSame(third, collection.findById(1003));
        assertSame(fourth, collection.findById(1004));

        assertThrows(NoSuchElementException.class, () -> {
            service.processNext();
        });
    }

    @Test
    public void testDuplicateSubmission()
    {
        service.submitForReview(1001);

        // Already PENDING
        assertThrows(IllegalStateException.class, () -> {
            service.submitForReview(1001);
        });
        assertEquals(1, service.size());

        service.processNext();

        // Already REVIEWED
        assertThrows(IllegalStateException.class, () -> {
            service.submitForReview(1001);
        });
        assertEquals(0, service.size());
        assertEquals(ReviewStatus.REVIEWED, first.getReviewStatus());
    }

    @Test
    public void testSubmitMissingRecord()
    {
        assertThrows(IllegalArgumentException.class, () -> {
            service.submitForReview(9999);
        });

        assertEquals(0, service.size());
        assertTrue(service.isEmpty());
    }

    @Test
    public void testRemovePendingRecord()
    {
        service.submitForReview(1001);

        // A pending record cannot be removed.
        assertThrows(IllegalStateException.class, () -> {
            collection.remove(1001);
        });
        assertEquals(4, collection.size());
        assertSame(first, collection.findById(1001));

        service.processNext();

        // A reviewed record can be removed.
        assertTrue(collection.remove(1001));
        assertEquals(3, collection.size());
        assertNull(collection.findById(1001));
    }
}