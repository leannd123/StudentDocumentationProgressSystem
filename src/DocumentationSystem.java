import java.util.List;
import java.util.NoSuchElementException;

/**
 * The coordinator of the final system. It receives system-level operations
 * and is the one place that changes more than one structure, so the
 * collection, the two review queues and the follow-up graph stay in step.
 *
 * <p>Authority: the collection's array is authoritative for which records
 * exist. The hash index and the ID tree are derived from it. The review
 * queues and the follow-up graph hold references and IDs only; each record's
 * rating, date, student and review status live in the record itself.</p>
 *
 * <p>Failure guarantees: an operation that is rejected (a duplicate ID, a
 * follow-up that would create a loop, a rating outside 1 to 10, removing a
 * record that is waiting for review) leaves every structure unchanged.
 * {@link #validate()} checks the whole system, and
 * {@link #rebuildDerivedStructures()} repairs the derived structures.</p>
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class DocumentationSystem
{
    private final DocumentationCollection collection;
    private final DocumentationReviewService reviewService;
    private final PriorityReviewService priorityService;
    private final FollowUpService followUpService;
    private final DocumentationSystemValidator validator =
        new DocumentationSystemValidator();

    /**
     * Creates an empty system.
     */
    public DocumentationSystem()
    {
        this(new DocumentationCollection());
    }

    /**
     * Creates a system around an existing collection. The services are
     * created for that collection.
     *
     * @param collection the collection to coordinate
     * @throws IllegalArgumentException if the collection is null
     */
    public DocumentationSystem(DocumentationCollection collection)
    {
        if (collection == null)
        {
            throw new IllegalArgumentException("Collection is required");
        }

        this.collection = collection;
        this.reviewService = new DocumentationReviewService(collection);
        this.priorityService = new PriorityReviewService(collection);
        this.followUpService = new FollowUpService(collection);
    }

    // ---------- records ----------

    /**
     * Adds a record to the collection and to the follow-up graph.
     * If the graph step fails, the record is taken out of the collection
     * again.
     *
     * @param record the record to add
     * @throws IllegalArgumentException if the record is null or its ID exists
     */
    public void addRecord(Documentation record)
    {
        collection.add(record);

        try
        {
            followUpService.addRecord(record.getDocumentationId());
        }
        catch (RuntimeException e)
        {
            collection.remove(record.getDocumentationId());
            throw e;
        }
    }

    /**
     * Removes a record from the collection, the index, the tree and the
     * graph (with its follow-up links).
     *
     * @param documentationId the ID to remove
     * @return true if something was removed, false if the ID is unknown
     * @throws IllegalStateException if the record is waiting for review
     *         (nothing is changed)
     */
    public boolean removeRecord(int documentationId)
    {
        return followUpService.removeRecord(documentationId);
    }

    /**
     * Finds a record by ID with the hash index.
     *
     * @param documentationId the ID to find
     * @return the record, or null if not found
     */
    public Documentation findById(int documentationId)
    {
        return collection.findById(documentationId);
    }

    /**
     * @return the records in ID order, taken from the tree
     */
    public List<Documentation> recordsInIdOrder()
    {
        return collection.recordsInIdOrder();
    }

    /**
     * @return the number of records
     */
    public int recordCount()
    {
        return collection.size();
    }

    // ---------- review workflows ----------

    /**
     * Submits a record to the first-in, first-out review queue.
     *
     * @param documentationId the record to submit
     */
    public void submitForReview(int documentationId)
    {
        reviewService.submitForReview(documentationId);
    }

    /**
     * Submits a record to the priority review queue.
     *
     * @param documentationId the record to submit
     */
    public void submitForPriorityReview(int documentationId)
    {
        priorityService.submitForPriorityReview(documentationId);
    }

    /**
     * Changes a record's rating and, if the record is waiting in the
     * priority queue, moves its entry. An invalid rating changes nothing.
     *
     * @param documentationId the record to change
     * @param newRating the new rating from 1 to 10
     * @return true if updated, false if the ID is unknown
     */
    public boolean updateRating(int documentationId, int newRating)
    {
        return priorityService.updateRating(documentationId, newRating);
    }

    /**
     * Reviews the oldest record in the first-in, first-out queue.
     *
     * @return the reviewed record
     * @throws NoSuchElementException if the queue is empty
     */
    public Documentation processNextReview()
    {
        return reviewService.processNext();
    }

    /**
     * Reviews the record with the highest priority.
     *
     * @return the reviewed record
     * @throws NoSuchElementException if the priority queue is empty
     */
    public Documentation processNextPriorityReview()
    {
        return priorityService.processNext();
    }

    /**
     * @return the record that the priority queue would review next
     * @throws NoSuchElementException if the priority queue is empty
     */
    public Documentation peekNextPriorityReview()
    {
        return priorityService.peekNext();
    }

    /**
     * @return the number of records in the first-in, first-out queue
     */
    public int reviewQueueSize()
    {
        return reviewService.size();
    }

    /**
     * @return the number of records in the priority queue
     */
    public int priorityQueueSize()
    {
        return priorityService.size();
    }

    // ---------- follow-ups ----------

    /**
     * Records that one record follows up on another.
     *
     * @param originalId the earlier record
     * @param followUpId the follow-up record
     * @return true if added, false if the link already exists
     * @throws IllegalArgumentException if a rule is broken (nothing changes)
     */
    public boolean addFollowUp(int originalId, int followUpId)
    {
        return followUpService.addFollowUp(originalId, followUpId);
    }

    /**
     * Removes a follow-up link.
     *
     * @param originalId the earlier record
     * @param followUpId the follow-up record
     * @return true if the link existed
     */
    public boolean removeFollowUp(int originalId, int followUpId)
    {
        return followUpService.removeFollowUp(originalId, followUpId);
    }

    /**
     * @param fromId the start record
     * @param toId the record to reach
     * @return true if a chain of follow-ups leads from one to the other
     */
    public boolean hasFollowUpChain(int fromId, int toId)
    {
        return followUpService.hasFollowUpChain(fromId, toId);
    }

    /**
     * @param fromId the start record
     * @param toId the record to reach
     * @return the shortest chain of records, or an empty list if none
     */
    public List<Documentation> shortestFollowUpChain(int fromId, int toId)
    {
        return followUpService.shortestChain(fromId, toId);
    }

    /**
     * @return the number of follow-up links
     */
    public int followUpCount()
    {
        return followUpService.followUpCount();
    }

    // ---------- validation, recovery and reports ----------

    /**
     * Validates the whole system and returns a structured report.
     *
     * @return the report
     */
    public ValidationReport validate()
    {
        return validator.validate(collection, reviewService,
            priorityService, followUpService);
    }

    /**
     * Repairs the derived structures: the hash index and ID tree are rebuilt
     * from the array, and the priority queue is rebuilt from its entries and
     * the collection. Then the system is validated.
     *
     * @return the validation report after the repair
     */
    public ValidationReport rebuildDerivedStructures()
    {
        collection.rebuildDerivedStructures();
        priorityService.rebuild();
        return validate();
    }

    /**
     * Builds a short report of the system's current state.
     *
     * @return one line per fact
     */
    public String summaryReport()
    {
        int notSubmitted = 0;
        int pending = 0;
        int reviewed = 0;

        for (int i = 0; i < collection.size(); i++)
        {
            ReviewStatus status = collection.get(i).getReviewStatus();

            if (status == ReviewStatus.NOT_SUBMITTED)
            {
                notSubmitted++;
            }
            else if (status == ReviewStatus.PENDING)
            {
                pending++;
            }
            else
            {
                reviewed++;
            }
        }

        return "Records: " + collection.size()
            + " (NOT_SUBMITTED " + notSubmitted + ", PENDING " + pending
            + ", REVIEWED " + reviewed + ")" + System.lineSeparator()
            + "First-in, first-out queue: " + reviewService.size()
            + System.lineSeparator()
            + "Priority queue: " + priorityService.size()
            + System.lineSeparator()
            + "Follow-up links: " + followUpService.followUpCount()
            + System.lineSeparator()
            + "Average rating: "
            + String.format("%.2f", collection.calculateAverageRating());
    }
}
