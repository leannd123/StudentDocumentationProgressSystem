/**
 * The outcome of a documentation search: the matching record (or null when
 * nothing matched) and the number of ID comparisons the algorithm made.
 *
 * @param match       the record found, or null if no record has the ID
 * @param comparisons how many records were compared against the target ID
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public record DocumentationSearchResult(Documentation match, int comparisons)
{
    /**
     * Tells whether the search found a record.
     *
     * @return true if a matching record was found
     */
    public boolean found()
    {
        return match != null;
    }
}
