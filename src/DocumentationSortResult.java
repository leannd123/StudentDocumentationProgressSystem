/**
 * The outcome of sorting documentation records: the sorted records and the
 * work the algorithm did.
 *
 * <p>The sorted array is a new array. The array that was passed to the sort
 * is never changed. The records inside are the same Documentation objects,
 * not copies of them.</p>
 *
 * <p>comparisons is the number of times the comparator was called. moves is
 * the number of counted shifts and copies: one-place shifts for insertion
 * sort, and copies for merge sort (every record copied into the helper array
 * and every record written back, including a record that is copied to the
 * same index it already had). The two kinds of move are not the same amount
 * of work, so they are not directly comparable.</p>
 *
 * @param sorted      the records in sorted order (a new array)
 * @param comparisons how many comparator calls were made
 * @param moves       how many element moves were made
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public record DocumentationSortResult(
        Documentation[] sorted,
        long comparisons,
        long moves)
{
}
