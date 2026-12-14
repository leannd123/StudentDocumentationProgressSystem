import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Integration and sequence tests for DocumentationSystem. Expected results
 * were worked out by hand from the sample data in SystemTestSupport.
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class DocumentationSystemTest
{
    private DocumentationSystem system;

    @BeforeEach
    public void setUp()
    {
        system = SystemTestSupport.sampleSystem();
    }

    @Test
    public void addedRecordsAreFoundByIdAndListedInIdOrder()
    {
        assertEquals(6, system.recordCount());
        assertEquals(7, system.findById(1).getRating());
        assertNull(system.findById(99));
        assertEquals(List.of(1, 2, 3, 4, 5, 6),
            SystemTestSupport.ids(system.recordsInIdOrder()));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void followUpRulesAndReachabilityWork()
    {
        assertTrue(system.addFollowUp(1, 2));
        assertTrue(system.addFollowUp(2, 4));
        assertTrue(system.addFollowUp(4, 6));
        assertFalse(system.addFollowUp(1, 2));

        // different student, date before the original, and a loop
        assertThrows(IllegalArgumentException.class,
            () -> system.addFollowUp(1, 3));
        assertThrows(IllegalArgumentException.class,
            () -> system.addFollowUp(4, 1));
        assertThrows(IllegalArgumentException.class,
            () -> system.addFollowUp(6, 4));
        assertEquals(3, system.followUpCount());

        assertTrue(system.hasFollowUpChain(1, 6));
        assertFalse(system.hasFollowUpChain(6, 1));
        assertFalse(system.hasFollowUpChain(1, 5));
        assertEquals(List.of(1, 2, 4),
            SystemTestSupport.ids(system.shortestFollowUpChain(1, 4)));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void priorityQueueFollowsRatingChanges()
    {
        system.submitForPriorityReview(1);
        system.submitForPriorityReview(2);
        system.submitForPriorityReview(3);
        system.submitForPriorityReview(4);

        // lowest rating first; 2 and 4 tie on rating 4, so submission order
        assertEquals(2, system.peekNextPriorityReview().getDocumentationId());

        assertTrue(system.updateRating(3, 1));
        assertEquals(3, system.peekNextPriorityReview().getDocumentationId());
        assertEquals(3, system.processNextPriorityReview().getDocumentationId());
        assertEquals(ReviewStatus.REVIEWED, system.findById(3).getReviewStatus());
        assertEquals(2, system.processNextPriorityReview().getDocumentationId());
        assertEquals(4, system.processNextPriorityReview().getDocumentationId());
        assertEquals(1, system.processNextPriorityReview().getDocumentationId());
        assertThrows(NoSuchElementException.class,
            () -> system.processNextPriorityReview());
        assertTrue(system.validate().isValid());
    }

    @Test
    public void aPendingRecordCannotJoinTheOtherQueue()
    {
        system.submitForReview(5);
        system.submitForReview(6);
        assertThrows(IllegalStateException.class,
            () -> system.submitForPriorityReview(5));
        assertThrows(IllegalStateException.class,
            () -> system.submitForReview(5));

        assertEquals(5, system.processNextReview().getDocumentationId());
        assertEquals(6, system.processNextReview().getDocumentationId());
        assertEquals(0, system.reviewQueueSize());
        assertTrue(system.validate().isValid());
    }

    @Test
    public void removingAReviewedRecordCleansEveryStructure()
    {
        system.addFollowUp(3, 5);
        system.submitForReview(3);
        system.processNextReview();

        assertTrue(system.removeRecord(3));
        assertNull(system.findById(3));
        assertEquals(List.of(1, 2, 4, 5, 6),
            SystemTestSupport.ids(system.recordsInIdOrder()));
        assertEquals(0, system.followUpCount());
        assertFalse(system.removeRecord(3));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void longSequenceEndsWithTheExpectedStateAndAValidSystem()
    {
        system.addFollowUp(1, 2);
        system.addFollowUp(2, 4);
        system.addFollowUp(3, 5);
        system.addFollowUp(4, 6);

        system.submitForPriorityReview(1);   // rating 7
        system.submitForPriorityReview(2);   // rating 4
        system.submitForPriorityReview(3);   // rating 9
        system.submitForPriorityReview(4);   // rating 4
        system.updateRating(3, 1);
        assertEquals(3, system.processNextPriorityReview().getDocumentationId());

        system.submitForReview(5);
        system.submitForReview(6);
        assertEquals(5, system.processNextReview().getDocumentationId());

        assertThrows(IllegalStateException.class, () -> system.removeRecord(4));
        assertTrue(system.removeRecord(3));
        assertTrue(system.rebuildDerivedStructures().isValid());

        // priority order now 2, 4, 1; one record in the first-in, first-out queue
        assertEquals(2, system.peekNextPriorityReview().getDocumentationId());
        assertEquals(3, system.priorityQueueSize());
        assertEquals(1, system.reviewQueueSize());
        assertEquals(3, system.followUpCount());

        String expected = "Records: 5 (NOT_SUBMITTED 0, PENDING 4, REVIEWED 1)"
            + System.lineSeparator() + "First-in, first-out queue: 1"
            + System.lineSeparator() + "Priority queue: 3"
            + System.lineSeparator() + "Follow-up links: 3"
            + System.lineSeparator() + "Average rating: 4.40";
        assertEquals(expected, system.summaryReport());
        assertTrue(system.validate().isValid());
    }
}
