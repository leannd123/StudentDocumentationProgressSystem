import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the DocumentationQueue: size, ordering, inspection,
 * empty-queue behavior, and clearing.
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
public class DocumentationQueueTest
{
    private DocumentationQueue queue;
    private Documentation first;
    private Documentation second;
    private Documentation third;
    private Documentation fourth;

    @BeforeEach
    public void setUp()
    {
        queue = new DocumentationQueue();

        Student student = new Student(101, "Emma", 4, "Oak School", "Class A");
        ContentArea contentArea = new ContentArea(1, "Mathematics", "Counting skills");

        first = new Documentation(1001, student, contentArea,
                "2026-11-29", "Counting", "Counted objects", 5, null);
        second = new Documentation(1002, student, contentArea,
                "2026-11-29", "Sorting", "Sorted shapes", 7, null);
        third = new Documentation(1003, student, contentArea,
                "2026-11-29", "Patterns", "Created patterns", 9, null);
        fourth = new Documentation(1004, student, contentArea,
                "2026-11-29", "Measuring", "Compared lengths", 8, null);
    }

    @Test
    public void testNewQueueIsEmpty()
    {
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    @Test
    public void testSingleRecordEnqueueAndDequeue()
    {
        queue.enqueue(first);

        assertFalse(queue.isEmpty());
        assertEquals(1, queue.size());

        assertSame(first, queue.dequeue());

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    @Test
    public void testPeekDoesNotRemove()
    {
        queue.enqueue(first);
        queue.enqueue(second);

        assertSame(first, queue.peek());
        assertEquals(2, queue.size());

        assertSame(first, queue.peek());
        assertEquals(2, queue.size());
    }

    @Test
    public void testFIFOOrder()
    {
        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);
        queue.enqueue(fourth);

        assertEquals(4, queue.size());
        assertSame(first, queue.dequeue());
        assertSame(second, queue.dequeue());
        assertSame(third, queue.dequeue());
        assertSame(fourth, queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    @Test
    public void testDequeueEmptyQueue()
    {
        assertThrows(NoSuchElementException.class, () -> {
            queue.dequeue();
        });

        assertEquals(0, queue.size());
    }

    @Test
    public void testPeekEmptyQueue()
    {
        assertThrows(NoSuchElementException.class, () -> {
            queue.peek();
        });

        assertEquals(0, queue.size());
    }

    @Test
    public void testClearQueue()
    {
        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        queue.clear();

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());

        queue.enqueue(fourth);

        assertEquals(1, queue.size());
        assertSame(fourth, queue.peek());
    }
}