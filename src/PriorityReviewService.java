import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Manages priority review of documentation records. Records whose rating is
 * lowest are reviewed first. This supplements the first-in, first-out review
 * queue in {@link DocumentationReviewService}: a record is submitted to one
 * path or the other, and its review status (PENDING) keeps it from being
 * submitted twice.
 *
 * <p>Priority rule: lower rating first; if the ratings are equal, the record
 * submitted to this service earlier; if both are equal, the lower
 * documentation ID.</p>
 *
 * <p>The collection owns the records and their review status. The heap holds
 * {@link ReviewEntry} objects that refer to the same Documentation objects.
 * A rating change for a queued record must go through
 * {@link #updateRating(int, int)}, which replaces the old entry with a new
 * one. A rating changed directly in the collection would leave a stale entry,
 * and {@link #isConsistent()} reports that.</p>
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public class PriorityReviewService
{
    private final DocumentationCollection collection;
    private final BinaryHeap<ReviewEntry> heap;
    private long nextSequenceNumber;

    /**
     * Creates a priority review service for an existing collection
     * and starts with an empty priority queue.
     *
     * @param collection the collection holding the records
     * @throws IllegalArgumentException if the collection is null
     */
    public PriorityReviewService(DocumentationCollection collection)
    {
        if (collection == null)
        {
            throw new IllegalArgumentException("Collection is required");
        }

        this.collection = collection;
        this.heap = new BinaryHeap<>(ReviewEntry.PRIORITY_ORDER);
        this.nextSequenceNumber = 1;
    }

    /**
     * Finds a record by ID, validates it, and adds it to the priority
     * queue using its current rating. Its status becomes PENDING.
     *
     * @param documentationId the ID of the record to submit
     * @throws IllegalArgumentException if the ID is not in the collection
     * @throws IllegalStateException if the record is already PENDING
     *         or has already been REVIEWED
     */
    public void submitForPriorityReview(int documentationId)
    {
        Documentation record = collection.findById(documentationId);

        if (record == null)
        {
            throw new IllegalArgumentException("Documentation not found");
        }

        if (record.getReviewStatus() == ReviewStatus.PENDING)
        {
            throw new IllegalStateException(
                "Record is already waiting for review");
        }

        if (record.getReviewStatus() == ReviewStatus.REVIEWED)
        {
            throw new IllegalStateException(
                "Record has already been reviewed");
        }

        heap.add(new ReviewEntry(
            record, record.getRating(), nextSequenceNumber));
        nextSequenceNumber++;
        record.submitForReview();
    }

    /**
     * Returns the record that will be reviewed next without removing it.
     *
     * @return the highest-priority pending record
     * @throws NoSuchElementException if nothing is waiting
     */
    public Documentation peekNext()
    {
        ReviewEntry entry = heap.peek();

        if (entry == null)
        {
            throw new NoSuchElementException(
                "No records are waiting for priority review");
        }

        return entry.record();
    }

    /**
     * Removes the highest-priority pending record and marks it REVIEWED.
     *
     * @return the record that was reviewed
     * @throws NoSuchElementException if nothing is waiting
     */
    public Documentation processNext()
    {
        ReviewEntry entry = heap.removeRoot();

        if (entry == null)
        {
            throw new NoSuchElementException(
                "No records are waiting for priority review");
        }

        entry.record().completeReview();
        return entry.record();
    }

    /**
     * Changes a record's rating. If the record is waiting in the priority
     * queue, its entry is removed and replaced with an entry that has the new
     * rating and the same submission order, so the queue stays correctly
     * ordered. Finding the old entry takes linear time.
     *
     * @param documentationId the ID of the record
     * @param newRating the new rating from 1 to 10
     * @return true if the record exists, false if the ID is not found
     * @throws IllegalArgumentException if the rating is invalid (nothing changes)
     */
    public boolean updateRating(int documentationId, int newRating)
    {
        Documentation record = collection.findById(documentationId);

        if (record == null)
        {
            return false;
        }

        collection.updateRating(documentationId, newRating);

        ReviewEntry oldEntry = heap.removeFirstMatch(
            entry -> entry.record() == record);

        if (oldEntry != null)
        {
            heap.add(new ReviewEntry(
                record, newRating, oldEntry.sequenceNumber()));
        }

        return true;
    }

    /**
     * @return the number of records waiting for priority review
     */
    public int size()
    {
        return heap.size();
    }

    /**
     * @return true if no records are waiting for priority review
     */
    public boolean isEmpty()
    {
        return heap.isEmpty();
    }

    /**
     * Returns the pending records in the order they would be reviewed. The
     * queue is not changed. The records are sorted from a copy of the heap
     * with the same priority rule, because the heap's own array is only
     * partly ordered.
     *
     * @return the waiting records, next one first
     */
    public List<Documentation> pendingInPriorityOrder()
    {
        List<ReviewEntry> entries = new ArrayList<>(heap.snapshot());
        entries.sort(ReviewEntry.PRIORITY_ORDER);

        List<Documentation> records = new ArrayList<>();

        for (ReviewEntry entry : entries)
        {
            records.add(entry.record());
        }

        return records;
    }

    /**
     * Displays the pending records in the order they would be reviewed,
     * or a message if none are waiting.
     */
    public void displayPending()
    {
        if (heap.isEmpty())
        {
            System.out.println("No records are waiting for priority review.");
            return;
        }

        List<ReviewEntry> entries = new ArrayList<>(heap.snapshot());
        entries.sort(ReviewEntry.PRIORITY_ORDER);

        int number = 1;

        for (ReviewEntry entry : entries)
        {
            System.out.println(number + ". ID " + entry.record().getDocumentationId()
                + " | rating " + entry.rating()
                + " | submission " + entry.sequenceNumber()
                + " | " + entry.record().getStudent().getName());
            number++;
        }
    }

    /**
     * Checks that the priority queue agrees with the collection: the heap is
     * valid, every entry refers to a record that is in the collection and
     * still PENDING, no record appears twice, and each entry's rating matches
     * its record's current rating.
     *
     * @return true if the queue and the collection agree
     */
    public boolean isConsistent()
    {
        if (!heap.isValidHeap())
        {
            return false;
        }

        Set<Integer> seen = new HashSet<>();

        for (ReviewEntry entry : heap.snapshot())
        {
            Documentation record = entry.record();

            if (record.getReviewStatus() != ReviewStatus.PENDING
                || entry.rating() != record.getRating()
                || collection.findById(record.getDocumentationId()) != record
                || !seen.add(record.getDocumentationId()))
            {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns a copy of the heap's entries (in the heap's own arrangement,
     * not in review order). Used by the system validator.
     *
     * @return the entries currently in the priority queue
     */
    public List<ReviewEntry> entries()
    {
        return new ArrayList<>(heap.snapshot());
    }

    /**
     * @return true if the heap itself obeys the heap rule
     */
    public boolean heapIsValid()
    {
        return heap.isValidHeap();
    }

    /**
     * Repairs the priority queue from the collection. Every entry whose
     * record is still the collection's record for that ID and is still
     * PENDING is kept, with its original submission number, and receives the
     * record's current rating. Entries that no longer qualify, and second
     * entries for the same record, are dropped.
     *
     * @return the number of entries in the rebuilt queue
     */
    public int rebuild()
    {
        List<ReviewEntry> old = new ArrayList<>(heap.snapshot());
        old.sort(ReviewEntry.PRIORITY_ORDER);
        heap.clear();
        Set<Integer> seen = new HashSet<>();

        for (ReviewEntry entry : old)
        {
            Documentation record = entry.record();

            if (record.getReviewStatus() == ReviewStatus.PENDING
                && collection.findById(record.getDocumentationId()) == record
                && seen.add(record.getDocumentationId()))
            {
                heap.add(new ReviewEntry(
                    record, record.getRating(), entry.sequenceNumber()));
            }
        }

        return heap.size();
    }
}
