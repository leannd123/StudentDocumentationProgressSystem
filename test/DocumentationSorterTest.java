import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests insertion sort and merge sort on documentation records: unsorted,
 * sorted, reverse-sorted, empty and single-record data, equal ratings,
 * duplicate keys (stability), correctness checks, and preservation of the
 * original data.
 *
 * @author LeAnn Johnson
 * @version 5.0
 */
public class DocumentationSorterTest
{
    private interface Sorter
    {
        DocumentationSortResult sort(Documentation[] records,
                                     Comparator<Documentation> comparator);
    }

    private Student student;
    private ContentArea contentArea;
    private Sorter[] sorters;
    private Documentation[] unsorted;
    private Documentation[] expected;   // BY_RATING_THEN_ID order of unsorted

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        contentArea = new ContentArea(1, "Mathematics", "Counting skills");

        sorters = new Sorter[] {
            DocumentationSorter::insertionSort,
            DocumentationSorter::mergeSort
        };

        // IDs 1..7 with ratings 7, 9, 7, 10, 9, 3, 7 (several equal ratings).
        int[] ratings = { 7, 9, 7, 10, 9, 3, 7 };
        unsorted = new Documentation[ratings.length];

        for (int i = 0; i < ratings.length; i++)
        {
            unsorted[i] = record(i + 1, ratings[i]);
        }

        // Rating high to low, equal ratings by ID: 4, 2, 5, 1, 3, 7, 6.
        expected = new Documentation[] {
            unsorted[3], unsorted[1], unsorted[4],
            unsorted[0], unsorted[2], unsorted[6], unsorted[5]
        };
    }

    private Documentation record(int id, int rating)
    {
        return new Documentation(id, student, contentArea,
                "2026-11-29", "Counting", "Counted objects", rating, null);
    }

    @Test
    public void testUnsortedSortedAndReverseSortedData()
    {
        Documentation[] reversed = new Documentation[expected.length];

        for (int i = 0; i < expected.length; i++)
        {
            reversed[i] = expected[expected.length - 1 - i];
        }

        for (Sorter sorter : sorters)
        {
            assertArrayEquals(expected,
                    sorter.sort(unsorted, DocumentationOrderings.BY_RATING_THEN_ID).sorted());
            assertArrayEquals(expected,
                    sorter.sort(expected, DocumentationOrderings.BY_RATING_THEN_ID).sorted());
            assertArrayEquals(expected,
                    sorter.sort(reversed, DocumentationOrderings.BY_RATING_THEN_ID).sorted());
        }
    }

    @Test
    public void testEmptySingleAndInvalidInput()
    {
        Documentation only = record(1, 5);
        Documentation[] single = { only };

        for (Sorter sorter : sorters)
        {
            DocumentationSortResult empty = sorter.sort(
                    new Documentation[0], DocumentationOrderings.BY_ID);
            assertEquals(0, empty.sorted().length);
            assertEquals(0, empty.comparisons());

            DocumentationSortResult one = sorter.sort(
                    single, DocumentationOrderings.BY_ID);
            assertEquals(1, one.sorted().length);
            assertSame(only, one.sorted()[0]);

            assertThrows(IllegalArgumentException.class,
                    () -> sorter.sort(null, DocumentationOrderings.BY_ID));
            assertThrows(IllegalArgumentException.class,
                    () -> sorter.sort(unsorted, null));
            assertThrows(IllegalArgumentException.class,
                    () -> sorter.sort(new Documentation[] { only, null },
                            DocumentationOrderings.BY_ID));
        }
    }

    @Test
    public void testEqualRatingsAreOrderedById()
    {
        // Same rating, different IDs: the ID breaks the tie.
        Documentation[] sameRating = {
            record(5, 8), record(2, 8), record(9, 8), record(1, 8)
        };
        int[] expectedIds = { 1, 2, 5, 9 };

        for (Sorter sorter : sorters)
        {
            Documentation[] result = sorter.sort(
                    sameRating, DocumentationOrderings.BY_RATING_THEN_ID).sorted();

            for (int i = 0; i < expectedIds.length; i++)
            {
                assertEquals(expectedIds[i], result[i].getDocumentationId());
            }
        }
    }

    @Test
    public void testDuplicateKeysKeepInputOrder()
    {
        // Rating only: records with the same rating are equal, so a stable
        // sort must keep them in their input order.
        Comparator<Documentation> ratingOnly =
                Comparator.comparingInt(Documentation::getRating).reversed();

        // Input IDs 1..7, ratings 7, 9, 7, 10, 9, 3, 7.
        int[] expectedIds = { 4, 2, 5, 1, 3, 7, 6 };

        for (Sorter sorter : sorters)
        {
            Documentation[] result = sorter.sort(unsorted, ratingOnly).sorted();

            for (int i = 0; i < expectedIds.length; i++)
            {
                assertEquals(expectedIds[i], result[i].getDocumentationId());
            }
        }
    }

    @Test
    public void testEveryRecordKeptAndBothAlgorithmsAgree()
    {
        Random random = new Random(223);
        Documentation[] data = new Documentation[60];

        for (int i = 0; i < data.length; i++)
        {
            data[i] = record(i + 1, 1 + random.nextInt(10));
        }

        Documentation[] insertion = DocumentationSorter.insertionSort(
                data, DocumentationOrderings.BY_RATING_THEN_ID).sorted();
        Documentation[] merge = DocumentationSorter.mergeSort(
                data, DocumentationOrderings.BY_RATING_THEN_ID).sorted();

        // Equivalent results from both algorithms.
        assertArrayEquals(insertion, merge);

        for (Documentation[] result : new Documentation[][] { insertion, merge })
        {
            assertEquals(data.length, result.length);

            // Each adjacent pair follows the comparison rule.
            for (int i = 0; i < result.length - 1; i++)
            {
                assertTrue(DocumentationOrderings.BY_RATING_THEN_ID
                        .compare(result[i], result[i + 1]) < 0);
            }

            // No record is lost or duplicated (IDs are unique, so each ID
            // must appear exactly once and be the original object).
            boolean[] seen = new boolean[data.length + 1];

            for (Documentation record : result)
            {
                assertFalse(seen[record.getDocumentationId()]);
                seen[record.getDocumentationId()] = true;
                assertSame(data[record.getDocumentationId() - 1], record);
            }
        }
    }

    @Test
    public void testSortDoesNotChangeOriginalData()
    {
        DocumentationCollection collection = new DocumentationCollection();

        for (Documentation record : unsorted)
        {
            collection.add(record);
        }

        unsorted[0].submitForReview();   // a record waiting in the review workflow

        Documentation[] storedBefore = DocumentationSearch.copyOf(collection);

        for (Sorter sorter : sorters)
        {
            Documentation[] input = DocumentationSearch.copyOf(collection);
            Documentation[] inputBefore = input.clone();

            DocumentationSortResult result = sorter.sort(
                    input, DocumentationOrderings.BY_RATING_THEN_ID);

            // The sorted result is a new array.
            assertNotSame(input, result.sorted());

            // The array that was passed in, and the stored collection, are unchanged.
            assertArrayEquals(inputBefore, input);
            assertArrayEquals(storedBefore, DocumentationSearch.copyOf(collection));
            assertEquals(unsorted.length, collection.size());

            // The same objects are used, so review status is unchanged.
            assertEquals(ReviewStatus.PENDING, unsorted[0].getReviewStatus());
        }
    }
}
