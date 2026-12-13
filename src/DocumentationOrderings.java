import java.util.Comparator;

/**
 * The ordering rules for Documentation records, shared by binary search,
 * insertion sort and merge sort. Each rule is a Comparator, so every
 * algorithm that uses it orders records the same way.
 *
 * <p>Documentation IDs are unique, so both rules are total orders: no two
 * different records are ever equal, and the final order is always the same
 * no matter which algorithm produced it.</p>
 *
 * <p>Neither comparator accepts null records. Comparing a null record throws
 * a NullPointerException, so arrays must not contain nulls.</p>
 *
 * <p>A documentation ID never changes, but a rating can be updated. An array
 * sorted by BY_RATING_THEN_ID is therefore only correct until a rating
 * changes. After any rating update, the rating-based view must be sorted
 * again. An array sorted by BY_ID stays correct, because IDs are final.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DocumentationOrderings
{
    /**
     * Documentation ID, ascending. Used to prepare data for binary search.
     * This is the same order that DocumentationSearch.requireSortedById
     * checks. IDs never change, so a view sorted with this rule stays
     * correct. Null records are not accepted.
     */
    public static final Comparator<Documentation> BY_ID =
        Comparator.comparingInt(Documentation::getDocumentationId);

    /**
     * Rating, highest first. When two records have the same rating, the one
     * with the lower documentation ID comes first. This is the ordering
     * required by FR-04.
     *
     * <p>Ratings are mutable, so a view sorted with this rule is out of date
     * after a rating is updated and must be sorted again. Null records are
     * not accepted.</p>
     */
    public static final Comparator<Documentation> BY_RATING_THEN_ID =
        Comparator.comparingInt(Documentation::getRating).reversed()
            .thenComparingInt(Documentation::getDocumentationId);

    private DocumentationOrderings()
    {
    }
}
