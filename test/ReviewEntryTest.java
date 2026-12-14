import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the priority rule in ReviewEntry.
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public class ReviewEntryTest
{
    private Student student;
    private ContentArea math;

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        math = new ContentArea(1, "Mathematics", "Counting skills");
    }

    private ReviewEntry entry(int id, int rating, long sequence)
    {
        Documentation record = new Documentation(id, student, math,
            "2026-12-01", "Counting", "Note " + id, rating, null);

        return new ReviewEntry(record, rating, sequence);
    }

    @Test
    public void ratingThenSubmissionOrderThenIdDecidesPriority()
    {
        // A lower rating wins even when the other entry is older and has a lower ID.
        assertTrue(ReviewEntry.PRIORITY_ORDER.compare(
            entry(1009, 2, 9), entry(1001, 3, 1)) < 0);

        // With equal ratings, the earlier submission wins even with a higher ID.
        assertTrue(ReviewEntry.PRIORITY_ORDER.compare(
            entry(1009, 4, 1), entry(1001, 4, 2)) < 0);

        // Only when rating and submission order are equal does the ID decide.
        assertTrue(ReviewEntry.PRIORITY_ORDER.compare(
            entry(1001, 4, 5), entry(1002, 4, 5)) < 0);
        assertEquals(0, ReviewEntry.PRIORITY_ORDER.compare(
            entry(1001, 4, 5), entry(1001, 4, 5)));

        // An entry needs a record and a nonnegative submission number.
        assertThrows(IllegalArgumentException.class,
            () -> new ReviewEntry(null, 4, 1));
        assertThrows(IllegalArgumentException.class,
            () -> entry(1001, 4, -1));
    }
}
