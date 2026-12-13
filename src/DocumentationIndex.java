/**
 * Finds documentation records by ID in expected constant time.
 *
 * <p>The index is a ChainedHashMap from documentation ID to the Documentation
 * object itself. The key is the record's documentation ID, which is final and
 * never changes, so a stored key cannot move to a different bucket because of
 * an edit. The index stores references, not copies, so a change to a record's
 * rating is seen through the index immediately.</p>
 *
 * <p>Only DocumentationCollection creates and updates an index. It adds to
 * the index when a record is added and removes from it when a record is
 * removed, so the index and the collection always hold the same records.</p>
 *
 * <p>IDs are positive, so zero and negative IDs are never present: find
 * returns null and remove returns false for them. Duplicate IDs are rejected
 * by add and the original record is kept.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class DocumentationIndex
{
    private final ChainedHashMap<Integer, Documentation> recordsById =
        new ChainedHashMap<>();

    /**
     * Adds a record unless its ID is already indexed.
     *
     * @param documentation the record to index; must not be null
     * @return true if added, false if a record with this ID already exists
     * @throws IllegalArgumentException if documentation is null
     */
    public boolean add(Documentation documentation)
    {
        if (documentation == null)
        {
            throw new IllegalArgumentException("Documentation is required");
        }

        Integer id = documentation.getDocumentationId();

        if (recordsById.containsKey(id))
        {
            return false;
        }

        recordsById.put(id, documentation);
        return true;
    }

    /**
     * Finds a record by ID.
     *
     * @param documentationId the ID to find
     * @return the record, or null if no record has this ID
     */
    public Documentation find(int documentationId)
    {
        return recordsById.get(documentationId);
    }

    /**
     * Finds a record by ID and reports how many equals checks the lookup made.
     * The count is 0 when the ID's bucket is empty.
     *
     * @param documentationId the ID to find
     * @return the record (or null) and the number of equals checks
     */
    public DocumentationSearchResult findWithCount(int documentationId)
    {
        Documentation match = recordsById.get(documentationId);
        int checks = recordsById.equalityChecksFor(documentationId);

        return new DocumentationSearchResult(match, checks);
    }

    /**
     * Tells whether a record with this ID is indexed.
     *
     * @param documentationId the ID to test
     * @return true if present
     */
    public boolean contains(int documentationId)
    {
        return recordsById.containsKey(documentationId);
    }

    /**
     * Removes the record with this ID from the index.
     *
     * @param documentationId the ID to remove
     * @return true if a record was removed, false if the ID was absent
     */
    public boolean remove(int documentationId)
    {
        return recordsById.remove(documentationId) != null;
    }

    /** Returns the number of indexed records. */
    public int size()
    {
        return recordsById.size();
    }

    /** Returns a snapshot of the table structure. */
    public DocumentationIndexStatistics statistics()
    {
        return new DocumentationIndexStatistics(
            recordsById.size(), recordsById.capacity(),
            recordsById.loadFactor(), recordsById.resizeCount(),
            recordsById.usedBucketCount(), recordsById.collisionCount(),
            recordsById.maximumChainLength());
    }
}
