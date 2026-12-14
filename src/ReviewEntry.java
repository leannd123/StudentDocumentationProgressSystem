import java.util.Comparator;

/**
 * One entry in the priority review queue. An entry is immutable: it keeps the
 * rating the record had when the entry was created, together with the order
 * in which the record was submitted. Because the ordering fields cannot
 * change, an entry stored in the heap can never end up in the wrong place.
 * A record whose rating changes gets a new entry (see
 * {@link PriorityReviewService#updateRating(int, int)}).
 *
 * <p>The entry holds a reference to the same Documentation object that the
 * collection holds, never a copy.</p>
 *
 * @param record the documentation record waiting for review (not null)
 * @param rating the rating used for priority (a smaller rating is reviewed first)
 * @param sequenceNumber the priority submission order, 0 or greater
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public record ReviewEntry(Documentation record, int rating, long sequenceNumber)
{
    /**
     * The priority rule: lower rating first, then earlier priority
     * submission, then lower documentation ID. The ID is used only when the
     * rating and the sequence number are both equal.
     */
    public static final Comparator<ReviewEntry> PRIORITY_ORDER =
        Comparator
            .comparingInt(ReviewEntry::rating)
            .thenComparingLong(ReviewEntry::sequenceNumber)
            .thenComparingInt(entry -> entry.record().getDocumentationId());

    /**
     * Validates the entry data.
     */
    public ReviewEntry
    {
        if (record == null)
        {
            throw new IllegalArgumentException("Record is required");
        }

        if (sequenceNumber < 0)
        {
            throw new IllegalArgumentException(
                "Sequence number must not be negative");
        }
    }
}
