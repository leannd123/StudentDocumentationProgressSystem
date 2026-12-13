import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests sequential search and binary search on documentation records:
 * first, middle and last targets, missing and invalid IDs, empty and
 * single-record data, the binary search precondition, repeated IDs, and
 * null input.
 *
 * @author LeAnn Johnson
 * @version 5.0
 */
public class DocumentationSearchTest
{
    private Student student;
    private ContentArea contentArea;
    private DocumentationCollection collection;   // stored order: 30, 10, 50, 20, 40
    private Documentation[] sortedById;           // 10, 20, 30, 40, 50

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        contentArea = new ContentArea(1, "Mathematics", "Counting skills");

        collection = new DocumentationCollection();
        int[] ids = { 30, 10, 50, 20, 40 };

        for (int id : ids)
        {
            collection.add(record(id, 5));
        }

        sortedById = DocumentationSearch.copyOf(collection);
        Arrays.sort(sortedById, DocumentationOrderings.BY_ID);
    }

    private Documentation record(int id, int rating)
    {
        return new Documentation(id, student, contentArea,
                "2026-11-29", "Counting", "Counted objects", rating, null);
    }

    @Test
    public void testFindsFirstMiddleAndLastRecords()
    {
        // Sequential search follows stored order: first 30, middle 50, last 40.
        DocumentationSearchResult first = DocumentationSearch.sequentialSearch(collection, 30);
        DocumentationSearchResult middle = DocumentationSearch.sequentialSearch(collection, 50);
        DocumentationSearchResult last = DocumentationSearch.sequentialSearch(collection, 40);

        assertSame(collection.findById(30), first.match());
        assertSame(collection.findById(50), middle.match());
        assertSame(collection.findById(40), last.match());
        assertEquals(1, first.comparisons());
        assertEquals(3, middle.comparisons());
        assertEquals(5, last.comparisons());

        // Binary search follows sorted order: first 10, middle 30, last 50.
        int[] ids = { 10, 30, 50 };

        for (int id : ids)
        {
            DocumentationSearchResult result =
                    DocumentationSearch.binarySearch(sortedById, id);

            assertTrue(result.found());
            assertSame(collection.findById(id), result.match());
        }
    }

    @Test
    public void testMissingAndInvalidIdsAreNotFound()
    {
        // 25 is between two IDs, 99 is too large, 0 and -5 are invalid IDs.
        int[] ids = { 25, 99, 0, -5 };

        for (int id : ids)
        {
            DocumentationSearchResult sequential =
                    DocumentationSearch.sequentialSearch(collection, id);
            DocumentationSearchResult binary =
                    DocumentationSearch.binarySearch(sortedById, id);

            assertFalse(sequential.found());
            assertNull(sequential.match());
            assertEquals(5, sequential.comparisons());

            assertFalse(binary.found());
            assertNull(binary.match());
        }
    }

    @Test
    public void testEmptyAndSingleRecordSearch()
    {
        DocumentationCollection empty = new DocumentationCollection();

        DocumentationSearchResult sequential =
                DocumentationSearch.sequentialSearch(empty, 10);
        DocumentationSearchResult binary =
                DocumentationSearch.binarySearch(new Documentation[0], 10);

        assertFalse(sequential.found());
        assertFalse(binary.found());
        assertEquals(0, sequential.comparisons());
        assertEquals(0, binary.comparisons());

        Documentation only = record(10, 5);
        DocumentationCollection single = new DocumentationCollection();
        single.add(only);
        Documentation[] singleArray = { only };

        assertSame(only, DocumentationSearch.sequentialSearch(single, 10).match());
        assertSame(only, DocumentationSearch.binarySearch(singleArray, 10).match());
        assertFalse(DocumentationSearch.sequentialSearch(single, 11).found());
        assertFalse(DocumentationSearch.binarySearch(singleArray, 11).found());
    }

    @Test
    public void testBinarySearchPreconditionIsChecked()
    {
        Documentation[] unsorted = DocumentationSearch.copyOf(collection);

        assertTrue(DocumentationSearch.isSortedById(sortedById));
        assertFalse(DocumentationSearch.isSortedById(unsorted));

        // Sorted data is accepted; unsorted data and null elements are rejected.
        DocumentationSearch.requireSortedById(sortedById);
        assertThrows(IllegalStateException.class,
                () -> DocumentationSearch.requireSortedById(unsorted));

        Documentation[] withNull = { sortedById[0], null };
        assertThrows(IllegalArgumentException.class,
                () -> DocumentationSearch.requireSortedById(withNull));
    }

    @Test
    public void testRepeatedIdsInSortedArrayReturnAMatch()
    {
        // The collection never holds repeated IDs, but an array might.
        // The documented rule: binary search returns one of the matches.
        Documentation[] repeated = {
            record(1, 5), record(2, 6), record(2, 7), record(3, 8)
        };

        DocumentationSearchResult result = DocumentationSearch.binarySearch(repeated, 2);

        assertTrue(result.found());
        assertEquals(2, result.match().getDocumentationId());
    }

    @Test
    public void testNullInputIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
                () -> DocumentationSearch.sequentialSearch(null, 10));
        assertThrows(IllegalArgumentException.class,
                () -> DocumentationSearch.binarySearch(null, 10));
        assertThrows(IllegalArgumentException.class,
                () -> DocumentationSearch.copyOf(null));
    }
}
