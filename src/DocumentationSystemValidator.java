import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Checks the whole system: the collection (array, hash index and ID tree),
 * the first-in, first-out review queue, the priority review queue and the
 * follow-up graph. It reads the structures and never changes them.
 *
 * <p>Invariant levels: representation (the heap rule, the tree order),
 * domain (a PENDING record is in exactly one review queue; a follow-up
 * belongs to the same student and is not dated earlier) and cross-structure
 * (every index, tree, queue and graph entry refers to a record that the
 * collection really holds).</p>
 *
 * <p>The cost is about linear in the number of records plus the number of
 * follow-up links times the length of a follow-up chain, so it is meant for
 * tests, recovery and reports, not for every operation.</p>
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class DocumentationSystemValidator
{
    public static final String NULL_RECORD_IN_COLLECTION =
        "NULL_RECORD_IN_COLLECTION";
    public static final String DUPLICATE_ID_IN_COLLECTION =
        "DUPLICATE_ID_IN_COLLECTION";
    public static final String INDEX_SIZE_MISMATCH = "INDEX_SIZE_MISMATCH";
    public static final String INDEX_MISSING_RECORD = "INDEX_MISSING_RECORD";
    public static final String TREE_SIZE_MISMATCH = "TREE_SIZE_MISMATCH";
    public static final String TREE_MISSING_RECORD = "TREE_MISSING_RECORD";
    public static final String TREE_ORDER_INVALID = "TREE_ORDER_INVALID";
    public static final String TREE_INVALID = "TREE_INVALID";
    public static final String QUEUE_SIZE_MISMATCH = "QUEUE_SIZE_MISMATCH";
    public static final String QUEUE_RECORD_NOT_IN_COLLECTION =
        "QUEUE_RECORD_NOT_IN_COLLECTION";
    public static final String QUEUE_RECORD_NOT_PENDING =
        "QUEUE_RECORD_NOT_PENDING";
    public static final String DUPLICATE_QUEUE_ENTRY = "DUPLICATE_QUEUE_ENTRY";
    public static final String HEAP_INVALID = "HEAP_INVALID";
    public static final String PRIORITY_ENTRY_NOT_IN_COLLECTION =
        "PRIORITY_ENTRY_NOT_IN_COLLECTION";
    public static final String PRIORITY_ENTRY_NOT_PENDING =
        "PRIORITY_ENTRY_NOT_PENDING";
    public static final String STALE_PRIORITY_ENTRY = "STALE_PRIORITY_ENTRY";
    public static final String DUPLICATE_PRIORITY_ENTRY =
        "DUPLICATE_PRIORITY_ENTRY";
    public static final String RECORD_IN_BOTH_QUEUES = "RECORD_IN_BOTH_QUEUES";
    public static final String PENDING_RECORD_NOT_QUEUED =
        "PENDING_RECORD_NOT_QUEUED";
    public static final String MISSING_RECORD_FOR_VERTEX =
        "MISSING_RECORD_FOR_VERTEX";
    public static final String MISSING_RECORD_FOR_FOLLOW_UP =
        "MISSING_RECORD_FOR_FOLLOW_UP";
    public static final String FOLLOW_UP_DIFFERENT_STUDENT =
        "FOLLOW_UP_DIFFERENT_STUDENT";
    public static final String FOLLOW_UP_DATE_ORDER = "FOLLOW_UP_DATE_ORDER";
    public static final String FOLLOW_UP_CYCLE = "FOLLOW_UP_CYCLE";

    /**
     * Validates the complete system.
     *
     * @param collection the documentation collection
     * @param reviewService the first-in, first-out review service
     * @param priorityService the priority review service
     * @param followUpService the follow-up graph service
     * @return a report that lists every issue found
     */
    public ValidationReport validate(DocumentationCollection collection,
                                     DocumentationReviewService reviewService,
                                     PriorityReviewService priorityService,
                                     FollowUpService followUpService)
    {
        List<ValidationIssue> issues = new ArrayList<>();

        checkCollection(collection, issues);
        Set<Integer> fifoIds =
            checkFifoQueue(collection, reviewService, issues);
        Set<Integer> priorityIds =
            checkPriorityQueue(collection, priorityService, issues);
        checkQueuesTogether(collection, fifoIds, priorityIds, issues);
        checkFollowUps(collection, followUpService, issues);

        return new ValidationReport(issues);
    }

    private void add(List<ValidationIssue> issues, String code,
                     String component, String recordId, String message)
    {
        issues.add(new ValidationIssue(code, component, recordId, message));
    }

    private void checkCollection(DocumentationCollection collection,
                                 List<ValidationIssue> issues)
    {
        Set<Integer> arrayIds = new HashSet<>();

        for (int i = 0; i < collection.size(); i++)
        {
            Documentation record = collection.get(i);

            if (record == null)
            {
                add(issues, NULL_RECORD_IN_COLLECTION, "DocumentationCollection",
                    "position " + i, "The array holds null inside its size.");
                continue;
            }

            int id = record.getDocumentationId();

            if (!arrayIds.add(id))
            {
                add(issues, DUPLICATE_ID_IN_COLLECTION,
                    "DocumentationCollection", String.valueOf(id),
                    "The ID appears more than once in the array.");
            }

            if (collection.findById(id) != record)
            {
                add(issues, INDEX_MISSING_RECORD, "DocumentationIndex",
                    String.valueOf(id),
                    "The hash index does not return this array record.");
            }
        }

        if (collection.indexStatistics().size() != collection.size())
        {
            add(issues, INDEX_SIZE_MISMATCH, "DocumentationIndex", "none",
                "Index size " + collection.indexStatistics().size()
                + " differs from collection size " + collection.size() + ".");
        }

        checkTree(collection, arrayIds, issues);
    }

    private void checkTree(DocumentationCollection collection,
                           Set<Integer> arrayIds, List<ValidationIssue> issues)
    {
        int before = issues.size();
        List<Documentation> inOrder = collection.recordsInIdOrder();
        Set<Integer> treeIds = new HashSet<>();
        int previous = Integer.MIN_VALUE;
        boolean ordered = true;

        for (Documentation record : inOrder)
        {
            int id = record.getDocumentationId();
            treeIds.add(id);

            if (id <= previous)
            {
                ordered = false;
            }

            previous = id;
        }

        for (Integer id : arrayIds)
        {
            if (!treeIds.contains(id))
            {
                add(issues, TREE_MISSING_RECORD, "DocumentationTree",
                    String.valueOf(id), "The ID tree does not hold this record.");
            }
        }

        if (collection.idTreeSize() != collection.size())
        {
            add(issues, TREE_SIZE_MISMATCH, "DocumentationTree", "none",
                "Tree size " + collection.idTreeSize()
                + " differs from collection size " + collection.size() + ".");
        }

        if (!ordered)
        {
            add(issues, TREE_ORDER_INVALID, "DocumentationTree", "none",
                "The in-order traversal is not strictly increasing by ID.");
        }

        if (issues.size() == before && !collection.idTreeIsConsistent())
        {
            add(issues, TREE_INVALID, "DocumentationTree", "none",
                "The tree failed its own consistency check.");
        }
    }

    private Set<Integer> checkFifoQueue(DocumentationCollection collection,
                                        DocumentationReviewService service,
                                        List<ValidationIssue> issues)
    {
        List<Documentation> queued = service.queuedRecords();
        Set<Integer> ids = new HashSet<>();

        if (queued.size() != service.size())
        {
            add(issues, QUEUE_SIZE_MISMATCH, "DocumentationQueue", "none",
                "Queue size " + service.size() + " differs from its "
                + queued.size() + " linked records.");
        }

        for (Documentation record : queued)
        {
            int id = record.getDocumentationId();

            if (!ids.add(id))
            {
                add(issues, DUPLICATE_QUEUE_ENTRY, "DocumentationQueue",
                    String.valueOf(id), "The record is queued more than once.");
            }

            if (collection.findById(id) != record)
            {
                add(issues, QUEUE_RECORD_NOT_IN_COLLECTION,
                    "DocumentationQueue", String.valueOf(id),
                    "The queued record is not the collection's record.");
            }

            if (record.getReviewStatus() != ReviewStatus.PENDING)
            {
                add(issues, QUEUE_RECORD_NOT_PENDING, "DocumentationQueue",
                    String.valueOf(id),
                    "A queued record must be PENDING but is "
                    + record.getReviewStatus() + ".");
            }
        }

        return ids;
    }

    private Set<Integer> checkPriorityQueue(DocumentationCollection collection,
                                            PriorityReviewService service,
                                            List<ValidationIssue> issues)
    {
        Set<Integer> ids = new HashSet<>();

        if (!service.heapIsValid())
        {
            add(issues, HEAP_INVALID, "PriorityReviewService", "none",
                "The heap does not obey the heap rule.");
        }

        for (ReviewEntry entry : service.entries())
        {
            Documentation record = entry.record();
            int id = record.getDocumentationId();

            if (!ids.add(id))
            {
                add(issues, DUPLICATE_PRIORITY_ENTRY, "PriorityReviewService",
                    String.valueOf(id),
                    "The record has more than one priority entry.");
            }

            if (collection.findById(id) != record)
            {
                add(issues, PRIORITY_ENTRY_NOT_IN_COLLECTION,
                    "PriorityReviewService", String.valueOf(id),
                    "The entry's record is not the collection's record.");
            }

            if (record.getReviewStatus() != ReviewStatus.PENDING)
            {
                add(issues, PRIORITY_ENTRY_NOT_PENDING,
                    "PriorityReviewService", String.valueOf(id),
                    "An entry's record must be PENDING but is "
                    + record.getReviewStatus() + ".");
            }

            if (entry.rating() != record.getRating())
            {
                add(issues, STALE_PRIORITY_ENTRY, "PriorityReviewService",
                    String.valueOf(id),
                    "Entry rating " + entry.rating()
                    + " differs from the record's rating "
                    + record.getRating() + ".");
            }
        }

        return ids;
    }

    private void checkQueuesTogether(DocumentationCollection collection,
                                     Set<Integer> fifoIds,
                                     Set<Integer> priorityIds,
                                     List<ValidationIssue> issues)
    {
        for (Integer id : fifoIds)
        {
            if (priorityIds.contains(id))
            {
                add(issues, RECORD_IN_BOTH_QUEUES, "ReviewQueues",
                    String.valueOf(id),
                    "The record is in both the first-in, first-out queue "
                    + "and the priority queue.");
            }
        }

        for (int i = 0; i < collection.size(); i++)
        {
            Documentation record = collection.get(i);

            if (record != null && record.getReviewStatus() == ReviewStatus.PENDING
                && !fifoIds.contains(record.getDocumentationId())
                && !priorityIds.contains(record.getDocumentationId()))
            {
                add(issues, PENDING_RECORD_NOT_QUEUED, "ReviewQueues",
                    String.valueOf(record.getDocumentationId()),
                    "The record is PENDING but is in neither review queue.");
            }
        }
    }

    private void checkFollowUps(DocumentationCollection collection,
                                FollowUpService service,
                                List<ValidationIssue> issues)
    {
        for (Integer from : service.recordIds())
        {
            Documentation original = collection.findById(from);

            if (original == null)
            {
                add(issues, MISSING_RECORD_FOR_VERTEX, "FollowUpGraph",
                    String.valueOf(from),
                    "The graph vertex has no record in the collection.");
                continue;
            }

            List<Documentation> followUps;

            try
            {
                followUps = service.followUpsOf(from);
            }
            catch (IllegalStateException e)
            {
                add(issues, MISSING_RECORD_FOR_FOLLOW_UP, "FollowUpGraph",
                    String.valueOf(from),
                    "A follow-up of this record has no record in the "
                    + "collection.");
                continue;
            }

            for (Documentation followUp : followUps)
            {
                checkEdge(original, followUp, service, issues);
            }
        }
    }

    private void checkEdge(Documentation original, Documentation followUp,
                           FollowUpService service,
                           List<ValidationIssue> issues)
    {
        int from = original.getDocumentationId();
        int to = followUp.getDocumentationId();
        String edge = from + "->" + to;

        if (original.getStudent().getStudentId()
                != followUp.getStudent().getStudentId())
        {
            add(issues, FOLLOW_UP_DIFFERENT_STUDENT, "FollowUpGraph", edge,
                "The two records belong to different students.");
        }

        try
        {
            if (LocalDate.parse(followUp.getDate())
                    .isBefore(LocalDate.parse(original.getDate())))
            {
                add(issues, FOLLOW_UP_DATE_ORDER, "FollowUpGraph", edge,
                    "The follow-up is dated before the original.");
            }
        }
        catch (DateTimeParseException e)
        {
            add(issues, FOLLOW_UP_DATE_ORDER, "FollowUpGraph", edge,
                "A record date is not in the form yyyy-MM-dd.");
        }

        if (service.hasFollowUpChain(to, from))
        {
            add(issues, FOLLOW_UP_CYCLE, "FollowUpGraph", edge,
                "The follow-up links form a loop.");
        }
    }
}
