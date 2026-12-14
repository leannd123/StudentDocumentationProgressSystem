import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Failure and recovery tests. Each failed operation must leave every
 * structure unchanged, and each test ends with a valid system report.
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class SystemFailureRecoveryTest
{
    private DocumentationCollection collection;
    private DocumentationSystem system;

    @BeforeEach
    public void setUp()
    {
        collection = new DocumentationCollection();
        system = new DocumentationSystem(collection);
        SystemTestSupport.fill(system);
        system.addFollowUp(1, 2);
        system.addFollowUp(2, 4);
        system.submitForPriorityReview(1);
        system.submitForPriorityReview(2);
        system.submitForReview(5);
    }

    @Test
    public void duplicateAddLeavesTheStateUnchanged()
    {
        String before = system.summaryReport();

        assertThrows(IllegalArgumentException.class, () -> system.addRecord(
            SystemTestSupport.record(1, SystemTestSupport.NOAH, "2026-12-09", 3)));
        assertThrows(IllegalArgumentException.class,
            () -> system.addRecord(null));

        assertEquals(before, system.summaryReport());
        assertEquals(7, system.findById(1).getRating());
        assertEquals(List.of(1, 2, 3, 4, 5, 6),
            SystemTestSupport.ids(system.recordsInIdOrder()));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void loopFormingFollowUpLeavesTheGraphUnchanged()
    {
        assertThrows(IllegalArgumentException.class,
            () -> system.addFollowUp(4, 1));
        system.addFollowUp(4, 6);
        assertThrows(IllegalArgumentException.class,
            () -> system.addFollowUp(6, 4));

        assertEquals(3, system.followUpCount());
        assertFalse(system.hasFollowUpChain(6, 4));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void removingAPendingRecordIsRejectedAndNothingChanges()
    {
        assertThrows(IllegalStateException.class, () -> system.removeRecord(2));
        assertThrows(IllegalStateException.class, () -> system.removeRecord(5));

        assertEquals(6, system.recordCount());
        assertEquals(2, system.priorityQueueSize());
        assertEquals(1, system.reviewQueueSize());
        assertTrue(system.hasFollowUpChain(1, 4));
        assertNotNull(system.findById(2));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void invalidRatingLeavesRecordAndPriorityQueueUnchanged()
    {
        assertThrows(IllegalArgumentException.class,
            () -> system.updateRating(2, 0));
        assertThrows(IllegalArgumentException.class,
            () -> system.updateRating(2, 11));
        assertFalse(system.updateRating(99, 5));

        assertEquals(4, system.findById(2).getRating());
        assertEquals(2, system.peekNextPriorityReview().getDocumentationId());
        assertTrue(system.validate().isValid());
    }

    @Test
    public void emptyQueuesReportAClearError()
    {
        DocumentationSystem empty = new DocumentationSystem();

        assertThrows(NoSuchElementException.class,
            () -> empty.processNextReview());
        assertThrows(NoSuchElementException.class,
            () -> empty.processNextPriorityReview());
        assertThrows(NoSuchElementException.class,
            () -> empty.peekNextPriorityReview());
        assertFalse(empty.removeRecord(1));
        assertNull(empty.findById(1));
        assertTrue(empty.validate().isValid());
    }

    @Test
    public void rebuildRepairsSeveralDefectsAndKeepsTheSubmissionOrder()
    {
        system.submitForPriorityReview(4);               // ratings 7, 4, 4
        collection.updateRating(1, 3);                    // stale entry for 1
        collection.removeFromIndexOnlyForTesting(3);      // index defect
        collection.removeFromTreeOnlyForTesting(5);       // tree defect
        assertFalse(system.validate().isValid());

        ValidationReport repaired = system.rebuildDerivedStructures();

        assertTrue(repaired.isValid());
        // ratings are now 3, 4, 4; 2 was submitted before 4, so 2 stays ahead
        assertEquals(1, system.processNextPriorityReview().getDocumentationId());
        assertEquals(2, system.processNextPriorityReview().getDocumentationId());
        assertEquals(4, system.processNextPriorityReview().getDocumentationId());
        assertEquals(3, system.findById(3).getDocumentationId());
        assertTrue(system.validate().isValid());
    }
}
