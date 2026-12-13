import java.util.Comparator;

/**
 * Sorts documentation records with insertion sort or merge sort (requirement
 * FR-04). Both algorithms use the same Comparator, so for the same input they
 * produce the same final order.
 *
 * <p>Neither method changes the array it is given. Each sorts a new copy and
 * returns it in a {@link DocumentationSortResult}, so the stored collection
 * and its order are never affected. The copy holds the same Documentation
 * objects, so review status and ratings still match the stored records. No
 * method prints anything.</p>
 *
 * <p>Both algorithms are stable: records that the comparator treats as equal
 * keep the order they had in the input. (The standard orderings never treat
 * two different records as equal, because documentation IDs are unique.)</p>
 *
 * <p>Rules for the input: the array and the comparator must not be null, and
 * the array must not contain null records.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DocumentationSorter
{
    private DocumentationSorter()
    {
    }

    /**
     * Insertion sort. Takes each record in turn and shifts larger records one
     * place right until the record fits. Only records that are strictly
     * greater than the record being placed are shifted, which keeps the sort
     * stable.
     *
     * <p>Comparisons: n - 1 at best (already sorted), about n squared / 2 at
     * worst (reverse order). Extra storage for the sorting itself: constant.
     * The whole method also builds a copy of the input, which needs storage
     * proportional to n. moves counts one-place shifts.</p>
     *
     * @param records    the records to sort; not changed
     * @param comparator the ordering rule
     * @return a new sorted array with the comparison and move counts
     * @throws IllegalArgumentException if records or comparator is null, or
     *         records contains a null element
     */
    public static DocumentationSortResult insertionSort(
            Documentation[] records,
            Comparator<Documentation> comparator)
    {
        Documentation[] sorted = checkedCopy(records, comparator);
        long comparisons = 0;
        long moves = 0;

        for (int i = 1; i < sorted.length; i++)
        {
            Documentation key = sorted[i];
            int position = i - 1;

            while (position >= 0)
            {
                comparisons++;

                if (comparator.compare(sorted[position], key) <= 0)
                {
                    break;
                }

                sorted[position + 1] = sorted[position];
                moves++;
                position--;
            }

            sorted[position + 1] = key;
        }

        // Insertion sort is not recursive: the only level is the first call.
        return new DocumentationSortResult(sorted, comparisons, moves, 1);
    }

    /**
     * Merge sort (recursive, top-down). Splits the records in half, sorts
     * each half, and merges them. When two records are equal, the one from
     * the left half is taken first, which keeps the sort stable.
     *
     * <p>Comparisons: about n log n in every case. Extra storage for the
     * sorting itself: one helper array of the same length plus recursive
     * call stack space of about log n, which is proportional to n overall.
     * The copy of the input is also proportional to n. moves counts copies
     * into the helper array and writes back, including a record that is
     * copied to the same index it already had. maximumDepth is the deepest
     * recursive call (the first call is level 1).</p>
     *
     * @param records    the records to sort; not changed
     * @param comparator the ordering rule
     * @return a new sorted array with the comparison and move counts
     * @throws IllegalArgumentException if records or comparator is null, or
     *         records contains a null element
     */
    public static DocumentationSortResult mergeSort(
            Documentation[] records,
            Comparator<Documentation> comparator)
    {
        Documentation[] sorted = checkedCopy(records, comparator);
        Documentation[] helper = new Documentation[sorted.length];
        long[] counts = new long[3];   // [0] comparisons, [1] moves, [2] depth

        mergeSort(sorted, helper, comparator, 0, sorted.length - 1, 1, counts);

        return new DocumentationSortResult(
            sorted, counts[0], counts[1], (int) counts[2]);
    }

    private static void mergeSort(
            Documentation[] values,
            Documentation[] helper,
            Comparator<Documentation> comparator,
            int left,
            int right,
            int depth,
            long[] counts)
    {
        counts[2] = Math.max(counts[2], depth);

        if (left >= right)
        {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeSort(values, helper, comparator, left, middle, depth + 1, counts);
        mergeSort(values, helper, comparator, middle + 1, right, depth + 1, counts);
        merge(values, helper, comparator, left, middle, right, counts);
    }

    private static void merge(
            Documentation[] values,
            Documentation[] helper,
            Comparator<Documentation> comparator,
            int left,
            int middle,
            int right,
            long[] counts)
    {
        for (int i = left; i <= right; i++)
        {
            helper[i] = values[i];
            counts[1]++;
        }

        int leftIndex = left;
        int rightIndex = middle + 1;
        int destination = left;

        while (leftIndex <= middle && rightIndex <= right)
        {
            counts[0]++;

            // <= 0: the left record wins ties, which keeps the sort stable.
            if (comparator.compare(helper[leftIndex], helper[rightIndex]) <= 0)
            {
                values[destination] = helper[leftIndex];
                leftIndex++;
            }
            else
            {
                values[destination] = helper[rightIndex];
                rightIndex++;
            }

            counts[1]++;
            destination++;
        }

        while (leftIndex <= middle)
        {
            values[destination] = helper[leftIndex];
            counts[1]++;
            leftIndex++;
            destination++;
        }

        while (rightIndex <= right)
        {
            values[destination] = helper[rightIndex];
            counts[1]++;
            rightIndex++;
            destination++;
        }
    }

    /** Validates the input and returns a copy to sort. */
    private static Documentation[] checkedCopy(
            Documentation[] records,
            Comparator<Documentation> comparator)
    {
        if (records == null)
        {
            throw new IllegalArgumentException("Records are required");
        }

        if (comparator == null)
        {
            throw new IllegalArgumentException("Comparator is required");
        }

        for (Documentation record : records)
        {
            if (record == null)
            {
                throw new IllegalArgumentException(
                    "Records must not contain null");
            }
        }

        return records.clone();
    }
}
