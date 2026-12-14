/**
 * Manages the documentation review workflow.
 * Records stay in the DocumentationCollection. This class
 * puts references to them in a first-in, first-out queue and
 * updates their review status as they are submitted and reviewed.
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
public class DocumentationReviewService
{
    private final DocumentationCollection collection;
    private final DocumentationQueue queue;

    /**
     * Creates a review service for an existing collection
     * and starts with an empty review queue.
     *
     * @param collection the collection holding the records
     * @throws IllegalArgumentException if the collection is null
     */
    public DocumentationReviewService(DocumentationCollection collection)
    {
        if (collection == null)
        {
            throw new IllegalArgumentException("Collection is required");
        }

        this.collection = collection;
        this.queue = new DocumentationQueue();
    }

    /**
     * Finds a record by ID, validates it, and adds it to the rear
     * of the review queue. Its status becomes PENDING.
     *
     * @param documentationId the ID of the record to submit
     * @throws IllegalArgumentException if the ID is not in the collection
     * @throws IllegalStateException if the record is already PENDING
     *         or has already been REVIEWED
     */
    public void submitForReview(int documentationId)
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

        queue.enqueue(record);
        record.submitForReview();
    }

    /**
     * Returns the next record to review without removing it.
     *
     * @return the oldest pending record
     * @throws java.util.NoSuchElementException if nothing is waiting
     */
    public Documentation peekNext()
    {
        return queue.peek();
    }

    /**
     * Removes the oldest pending record and marks it REVIEWED.
     *
     * @return the record that was reviewed
     * @throws java.util.NoSuchElementException if nothing is waiting
     */
    public Documentation processNext()
    {
        Documentation record = queue.dequeue();
        record.completeReview();
        return record;
    }

    /**
     * @return the number of records waiting for review
     */
    public int size()
    {
        return queue.size();
    }

    /**
     * @return true if no records are waiting for review
     */
    public boolean isEmpty()
    {
        return queue.isEmpty();
    }

    /**
     * Returns a copy of the records waiting in the first-in, first-out
     * queue, oldest first. The queue is not changed.
     *
     * @return the waiting records
     */
    public java.util.List<Documentation> queuedRecords()
    {
        return queue.snapshot();
    }

    /**
     * Displays the pending records from oldest to newest.
     */
    public void displayQueue()
    {
        queue.displayQueue();
    }
}