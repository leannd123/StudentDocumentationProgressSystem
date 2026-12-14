import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Tests that the system validator reports a valid system as valid and
 * detects defects that are introduced on purpose. The defects use the
 * public methods of the structures or the package-level test seams in
 * DocumentationCollection, and each test that can repair the system ends
 * with a valid report.
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class DocumentationSystemValidatorTest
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
    public void healthySystemIsValid()
    {
        ValidationReport report = system.validate();

        assertTrue(report.isValid());
        assertEquals(0, report.issues().size());
        assertEquals("VALID (0 issues)", report.toString());
    }

    @Test
    public void missingIndexEntryIsDetectedAndRepaired()
    {
        collection.removeFromIndexOnlyForTesting(4);

        ValidationReport report = system.validate();
        assertFalse(report.isValid());
        assertTrue(report.hasCode(
            DocumentationSystemValidator.INDEX_MISSING_RECORD));
        assertTrue(report.hasCode(
            DocumentationSystemValidator.INDEX_SIZE_MISMATCH));
        assertEquals("4", report.issues().get(0).recordId());
        assertEquals("DocumentationIndex", report.issues().get(0).component());

        assertTrue(system.rebuildDerivedStructures().isValid());
        assertEquals(4, system.findById(4).getDocumentationId());
    }

    @Test
    public void missingTreeEntryIsDetectedAndRepaired()
    {
        collection.removeFromTreeOnlyForTesting(6);

        ValidationReport report = system.validate();
        assertTrue(report.hasCode(
            DocumentationSystemValidator.TREE_MISSING_RECORD));
        assertTrue(report.hasCode(
            DocumentationSystemValidator.TREE_SIZE_MISMATCH));

        assertTrue(system.rebuildDerivedStructures().isValid());
        assertEquals(List.of(1, 2, 3, 4, 5, 6),
            SystemTestSupport.ids(system.recordsInIdOrder()));
    }

    @Test
    public void staleRatingEntryIsDetectedAndRepaired()
    {
        // changing the rating through the collection bypasses the heap
        collection.updateRating(1, 1);

        ValidationReport report = system.validate();
        assertTrue(report.hasCode(
            DocumentationSystemValidator.STALE_PRIORITY_ENTRY));
        assertEquals("1", report.issues().get(0).recordId());

        assertTrue(system.rebuildDerivedStructures().isValid());
        assertEquals(1, system.peekNextPriorityReview().getDocumentationId());
    }

    @Test
    public void staleGraphVertexIsDetectedAndRepaired()
    {
        // 6 is only in the graph as a vertex; remove it behind the system's back
        assertTrue(collection.remove(6));

        ValidationReport report = system.validate();
        assertTrue(report.hasCode(
            DocumentationSystemValidator.MISSING_RECORD_FOR_VERTEX));
        assertEquals("6", report.issues().get(0).recordId());

        assertTrue(system.removeRecord(6));
        assertTrue(system.validate().isValid());
    }

    @Test
    public void statusDefectsAreDetected()
    {
        // 3 becomes PENDING without being queued
        system.findById(3).submitForReview();
        // 5 is queued but has been reviewed behind the queue's back
        system.findById(5).completeReview();

        ValidationReport report = system.validate();
        assertFalse(report.isValid());
        assertTrue(report.hasCode(
            DocumentationSystemValidator.PENDING_RECORD_NOT_QUEUED));
        assertTrue(report.hasCode(
            DocumentationSystemValidator.QUEUE_RECORD_NOT_PENDING));
    }
}
