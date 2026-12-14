import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Tests for PriorityReviewService and its integration with the
 * documentation collection and the first-in, first-out review service.
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public class PriorityReviewServiceTest
{
    private Student student;
    private ContentArea math;
    private DocumentationCollection collection;
    private PriorityReviewService service;

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        math = new ContentArea(1, "Mathematics", "Counting skills");
        collection = new DocumentationCollection();
        service = new PriorityReviewService(collection);
    }

    // Adds a record to the collection and returns it.
    private Documentation addRecord(int id, int rating)
    {
        Documentation record = new Documentation(id, student, math,
            "2026-12-01", "Counting", "Note " + id, rating, null);

        collection.add(record);
        return record;
    }

    // Reviews every waiting record and returns the IDs in the order reviewed.
    private List<Integer> processAllIds()
    {
        List<Integer> ids = new ArrayList<>();

        while (!service.isEmpty())
        {
            ids.add(service.processNext().getDocumentationId());
        }

        return ids;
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
    public void sevenRecordsAreProcessedInTheDocumentedOrderIncludingTies()
    {
        addRecord(1001, 5);
        addRecord(1002, 3);
        addRecord(1003, 8);
        addRecord(1004, 3);
        addRecord(1005, 1);
        addRecord(1006, 5);
        addRecord(1007, 9);

        // Submission order (and so sequence numbers 1 to 7):
        // 1006, 1001, 1004, 1002, 1003, 1007, 1005
        for (int id : new int[] { 1006, 1001, 1004, 1002, 1003, 1007, 1005 })
        {
            service.submitForPriorityReview(id);
        }

        assertEquals(7, service.size());
        assertTrue(service.isConsistent());

        // Rating 1 first. The two rating-3 records and the two rating-5
        // records are ordered by submission order, not by ID.
        assertEquals(List.of(1005, 1004, 1002, 1006, 1001, 1003, 1007),
            processAllIds());
        assertTrue(service.isEmpty());
    }

    @Test
    public void submissionMarksTheRecordPendingAndRejectsInvalidSubmissions()
    {
        Documentation record = addRecord(1001, 4);
        Documentation other = addRecord(1002, 6);
        Documentation reviewed = addRecord(1003, 2);

        service.submitForPriorityReview(1001);

        assertEquals(ReviewStatus.PENDING, record.getReviewStatus());
        assertEquals(1, service.size());

        assertThrows(IllegalStateException.class,
            () -> service.submitForPriorityReview(1001));
        assertThrows(IllegalArgumentException.class,
            () -> service.submitForPriorityReview(9999));

        service.submitForPriorityReview(1003);
        service.processNext();
        service.processNext();
        assertEquals(ReviewStatus.REVIEWED, reviewed.getReviewStatus());
        assertThrows(IllegalStateException.class,
            () -> service.submitForPriorityReview(1003));

        // A record waiting in the FIFO queue cannot also be submitted here.
        new DocumentationReviewService(collection).submitForReview(1002);
        assertEquals(ReviewStatus.PENDING, other.getReviewStatus());
        assertThrows(IllegalStateException.class,
            () -> service.submitForPriorityReview(1002));
        assertEquals(0, service.size());
    }

    @Test
    public void inspectionDoesNotRemoveAndProcessingMarksTheSameObjectReviewed()
    {
        Documentation low = addRecord(1001, 2);
        addRecord(1002, 7);
        service.submitForPriorityReview(1002);
        service.submitForPriorityReview(1001);

        assertSame(low, service.peekNext());
        assertSame(low, service.peekNext());
        assertEquals(2, service.size());
        assertEquals(ReviewStatus.PENDING, low.getReviewStatus());

        Documentation processed = service.processNext();

        assertSame(low, processed);
        assertSame(collection.findById(1001), processed);
        assertEquals(ReviewStatus.REVIEWED, processed.getReviewStatus());
        assertEquals(1, service.size());
        assertEquals(1002, service.peekNext().getDocumentationId());
    }

    @Test
    public void emptyServiceFollowsTheDocumentedEmptyRule()
    {
        assertTrue(service.isEmpty());
        assertEquals(0, service.size());
        assertThrows(NoSuchElementException.class, () -> service.peekNext());
        assertThrows(NoSuchElementException.class, () -> service.processNext());
        assertTrue(service.pendingInPriorityOrder().isEmpty());
        assertTrue(service.isConsistent());
    }

    @Test
    public void ratingUpdateReordersAQueuedRecordAndKeepsItsSubmissionOrder()
    {
        addRecord(1001, 7);
        addRecord(1002, 5);
        addRecord(1003, 9);
        service.submitForPriorityReview(1001);
        service.submitForPriorityReview(1002);
        service.submitForPriorityReview(1003);

        assertEquals(1002, service.peekNext().getDocumentationId());

        // 1003 drops from 9 to 2 and becomes the next record.
        assertTrue(service.updateRating(1003, 2));
        assertEquals(1003, service.peekNext().getDocumentationId());
        assertTrue(service.isConsistent());

        // 1001 drops from 7 to 2. It ties with 1003 but was submitted first.
        assertTrue(service.updateRating(1001, 2));
        assertEquals(List.of(1001, 1003, 1002),
            idsOf(service.pendingInPriorityOrder()));
        assertEquals(3, service.size());
        assertTrue(service.isConsistent());

        // An invalid rating is rejected and nothing changes.
        assertThrows(IllegalArgumentException.class,
            () -> service.updateRating(1002, 11));
        assertEquals(5, collection.findById(1002).getRating());
        assertTrue(service.isConsistent());

        // A missing ID is reported, and a record that is not queued only
        // has its rating changed.
        assertFalse(service.updateRating(9999, 3));
        addRecord(1004, 6);
        assertTrue(service.updateRating(1004, 1));
        assertEquals(3, service.size());
        assertEquals(1, collection.findById(1004).getRating());
    }

    @Test
    public void pendingPriorityRecordCannotBeRemovedAndTheStructuresStayInStep()
    {
        addRecord(1001, 4);
        addRecord(1002, 6);
        service.submitForPriorityReview(1001);

        assertThrows(IllegalStateException.class, () -> collection.remove(1001));
        assertEquals(2, collection.size());
        assertEquals(2, collection.idTreeSize());
        assertNotNull(collection.findById(1001));
        assertTrue(service.isConsistent());

        // After review the record is no longer pending and can be removed.
        service.processNext();

        assertTrue(collection.remove(1001));
        assertEquals(1, collection.size());
        assertTrue(collection.idTreeIsConsistent());
        assertTrue(service.isConsistent());

        // The collection's own rating update is not seen by the queue, and
        // isConsistent reports it.
        service.submitForPriorityReview(1002);
        collection.updateRating(1002, 1);
        assertFalse(service.isConsistent());
    }

    @Test
    public void pendingSummaryListsRecordsInPriorityOrderWithoutChangingTheQueue()
    {
        addRecord(1001, 6);
        addRecord(1002, 2);
        addRecord(1003, 6);
        service.submitForPriorityReview(1003);
        service.submitForPriorityReview(1001);
        service.submitForPriorityReview(1002);

        assertEquals(List.of(1002, 1003, 1001),
            idsOf(service.pendingInPriorityOrder()));

        // Listing does not remove or reorder anything.
        assertEquals(3, service.size());
        assertEquals(1002, service.peekNext().getDocumentationId());
        assertEquals(List.of(1002, 1003, 1001), processAllIds());
    }
}
