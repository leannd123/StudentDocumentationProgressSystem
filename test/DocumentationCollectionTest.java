import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DocumentationCollectionTest
{
    private DocumentationCollection collection;
    private Student student;
    private ContentArea contentArea;
    private Documentation first;
    private Documentation second;
    private Documentation third;

    @BeforeEach
    public void setUp()
    {
        collection = new DocumentationCollection();

        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        contentArea = new ContentArea(1, "Mathematics", "Counting skills");

        first = new Documentation(1001, student, contentArea,
                "2026-11-29", "Counting", "Counted objects", 5, null);
        second = new Documentation(1002, student, contentArea,
                "2026-11-29", "Sorting", "Sorted shapes", 7, null);
        third = new Documentation(1003, student, contentArea,
                "2026-11-29", "Patterns", "Created patterns", 9, null);
    }

    @Test
    public void emptyCollection()
    {
        assertTrue(collection.isEmpty());
        assertEquals(0, collection.size());
        assertEquals(0.0, collection.calculateAverageRating(), 0.001);
        assertNull(collection.findById(1001));
        assertFalse(collection.remove(1001));
    }

    @Test
    public void addRecords()
    {
        collection.add(first);
        collection.add(second);
        collection.add(third);

        assertEquals(3, collection.size());
        assertFalse(collection.isEmpty());
        assertSame(first, collection.get(0));
        assertSame(second, collection.get(1));
        assertSame(third, collection.get(2));
    }

    @Test
    public void invalidIndexThrows()
    {
        collection.add(first);

        assertThrows(IndexOutOfBoundsException.class, () -> {
            collection.get(-1);
        });

        assertThrows(IndexOutOfBoundsException.class, () -> {
            collection.get(1);
        });
    }

    @Test
    public void updateRating()
    {
        collection.add(first);

        assertTrue(collection.updateRating(1001, 8));
        assertEquals(8, collection.findById(1001).getRating());

        assertFalse(collection.updateRating(9999, 5));
    }

    @Test
    public void invalidRatingUpdateThrows()
    {
        collection.add(first);

        assertThrows(IllegalArgumentException.class, () -> {
            collection.updateRating(1001, 11);
        });

        assertEquals(5, collection.findById(1001).getRating());
    }

    @Test
    public void removeMiddleRecord()
    {
        collection.add(first);
        collection.add(second);
        collection.add(third);

        assertTrue(collection.remove(1002));
        assertEquals(2, collection.size());
        assertNull(collection.findById(1002));
        assertSame(first, collection.get(0));
        assertSame(third, collection.get(1));

        assertThrows(IndexOutOfBoundsException.class, () -> {
            collection.get(2);
        });
    }

    @Test
    public void removeFirstAndLastRecords()
    {
        collection.add(first);
        collection.add(second);
        collection.add(third);

        assertTrue(collection.remove(1001));
        assertEquals(2, collection.size());
        assertSame(second, collection.get(0));

        assertTrue(collection.remove(1003));
        assertEquals(1, collection.size());
        assertSame(second, collection.get(0));

        assertNull(collection.findById(1001));
        assertNull(collection.findById(1003));

        assertFalse(collection.remove(9999));
        assertEquals(1, collection.size());
    }

    @Test
    public void arrayResizesWhenFull()
    {
        for (int i = 0; i < 11; i++)
        {
            Documentation record = new Documentation(1001 + i, student, contentArea,
                    "2026-11-29", "Counting", "Counted objects", 7, null);
            collection.add(record);
        }

        assertEquals(11, collection.size());
        assertEquals(1001, collection.get(0).getDocumentationId());
        assertEquals(1011, collection.get(10).getDocumentationId());

        for (int i = 0; i < 11; i++)
        {
            assertEquals(1001 + i, collection.get(i).getDocumentationId());
        }
    }

    @Test
    public void averageRating()
    {
        collection.add(first);
        collection.add(second);
        collection.add(third);

        assertEquals(7.0, collection.calculateAverageRating(), 0.001);

        collection.remove(1003);
        assertEquals(6.0, collection.calculateAverageRating(), 0.001);
    }
}