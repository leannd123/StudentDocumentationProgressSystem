/**
 * Searches documentation records by documentation ID (requirement FR-03).
 *
 * <p>Two approaches are provided for the same operation and the same key:
 * sequential search on the stored collection, and binary search on an array
 * of records that has been sorted by documentation ID. Both return a
 * {@link DocumentationSearchResult}: the matching record or null, plus the
 * number of comparisons made. Neither method prints anything or changes the
 * records it searches.</p>
 *
 * <p>Documentation IDs are unique because DocumentationCollection rejects
 * duplicates, so at most one record can match. If an array passed to binary
 * search did contain repeated IDs, any one of the matching records may be
 * returned.</p>
 *
 * <p>Zero and negative IDs can never belong to a stored record, so both
 * searches treat them like any other missing ID: they return a not-found
 * result and throw no exception.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DocumentationSearch
{
    private DocumentationSearch()
    {
    }

    /**
     * Sequential search. Examines the records in storage order until the ID
     * is found or the end of the collection is reached. Does not require the
     * collection to be ordered. Counts one comparison per record examined.
     *
     * @param collection      the stored collection; must not be null
     * @param documentationId the ID to find (zero or negative gives not found)
     * @return the match (or null) and the comparison count
     * @throws IllegalArgumentException if collection is null
     */
    public static DocumentationSearchResult sequentialSearch(
            DocumentationCollection collection,
            int documentationId)
    {
        if (collection == null)
        {
            throw new IllegalArgumentException("Collection is required");
        }

        int comparisons = 0;

        for (int i = 0; i < collection.size(); i++)
        {
            Documentation record = collection.get(i);
            comparisons++;

            if (record.getDocumentationId() == documentationId)
            {
                return new DocumentationSearchResult(record, comparisons);
            }
        }

        return new DocumentationSearchResult(null, comparisons);
    }

    /**
     * Binary search. PRECONDITIONS: the array contains no null elements and
     * is sorted by documentation ID in ascending order. This method does not
     * re-check either condition, because
     * checking would cost O(n) and cancel the advantage of binary search.
     * Callers must confirm the order once, with
     * {@link #requireSortedById(Documentation[])}, after sorting. Counts one
     * comparison per middle record examined.
     *
     * @param sortedById      records sorted by ID ascending; the array and
     *                        its elements must not be null
     * @param documentationId the ID to find (zero or negative gives not found)
     * @return the match (or null) and the comparison count
     * @throws IllegalArgumentException if sortedById is null
     */
    public static DocumentationSearchResult binarySearch(
            Documentation[] sortedById,
            int documentationId)
    {
        if (sortedById == null)
        {
            throw new IllegalArgumentException("Records are required");
        }

        int low = 0;
        int high = sortedById.length - 1;
        int comparisons = 0;

        while (low <= high)
        {
            int middle = low + (high - low) / 2;
            int middleId = sortedById[middle].getDocumentationId();
            comparisons++;

            if (middleId == documentationId)
            {
                return new DocumentationSearchResult(
                    sortedById[middle], comparisons);
            }
            else if (middleId < documentationId)
            {
                low = middle + 1;
            }
            else
            {
                high = middle - 1;
            }
        }

        return new DocumentationSearchResult(null, comparisons);
    }

    /**
     * Tells whether the records are in ascending documentation ID order.
     *
     * @param records the records to check; must not be null or hold nulls
     * @return true if no record has a larger ID than the record after it
     * @throws IllegalArgumentException if records is null or has a null entry
     */
    public static boolean isSortedById(Documentation[] records)
    {
        if (records == null)
        {
            throw new IllegalArgumentException("Records are required");
        }

        for (int i = 0; i < records.length; i++)
        {
            if (records[i] == null)
            {
                throw new IllegalArgumentException(
                    "Records must not contain null");
            }

            if (i > 0 && records[i - 1].getDocumentationId()
                    > records[i].getDocumentationId())
            {
                return false;
            }
        }

        return true;
    }

    /**
     * Confirms the records are sorted by ID before a binary search.
     *
     * @param records the records to check
     * @throws IllegalStateException if the records are not in ID order
     */
    public static void requireSortedById(Documentation[] records)
    {
        if (!isSortedById(records))
        {
            throw new IllegalStateException(
                "Records must be sorted by documentation ID "
                + "before binary search");
        }
    }

    /**
     * Copies the stored records into a new array, in storage order. Sorting
     * the copy leaves the stored collection unchanged.
     *
     * @param collection the stored collection; must not be null
     * @return a new array holding the same Documentation objects
     * @throws IllegalArgumentException if collection is null
     */
    public static Documentation[] copyOf(DocumentationCollection collection)
    {
        if (collection == null)
        {
            throw new IllegalArgumentException("Collection is required");
        }

        Documentation[] copy = new Documentation[collection.size()];

        for (int i = 0; i < copy.length; i++)
        {
            copy[i] = collection.get(i);
        }

        return copy;
    }
}
