/**
 * The outcome of sorting documentation records: the sorted records and the
 * work the algorithm did.
 *
 * <p>The sorted array is a new array. The array that was passed to the sort
 * is never changed. The records inside are the same Documentation objects,
 * not copies of them.</p>
 *
 * <p>comparisons is the number of times the comparator was called. moves is
 * the number of times an element was moved to another position: one-place
 * shifts for insertion sort, and copies (into the helper array and back)
 * for merge sort.</p>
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
