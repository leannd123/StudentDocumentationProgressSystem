import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Tests for BinaryHeap.
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public class BinaryHeapTest
{
    private BinaryHeap<Integer> heap;

    @BeforeEach
    public void setUp()
    {
        heap = new BinaryHeap<>(Comparator.naturalOrder());
    }

    // Adds the values in order.
    private void addAll(int... values)
    {
        for (int value : values)
        {
            heap.add(value);
        }
    }

    @Test
    public void newHeapIsEmptyAndEmptyInspectionAndRemovalReturnNull()
    {
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
        assertNull(heap.peek());
        assertNull(heap.removeRoot());
        assertTrue(heap.isValidHeap());
    }

    @Test
    public void firstElementBecomesTheRootAndInspectionDoesNotRemoveIt()
    {
        heap.add(7);

        assertEquals(7, heap.peek());
        assertEquals(1, heap.size());

        heap.add(3);

        assertEquals(3, heap.peek());
        assertEquals(3, heap.peek());
        assertEquals(2, heap.size());

        assertEquals(3, heap.removeRoot());
        assertEquals(7, heap.removeRoot());
        assertTrue(heap.isEmpty());
    }

    @Test
    public void ascendingDescendingAndRandomInsertionKeepTheHeapProperty()
    {
        List<Integer> ascending = new ArrayList<>();

        for (int i = 0; i < 200; i++)
        {
            ascending.add(i);
        }

        List<Integer> descending = new ArrayList<>(ascending);
        Collections.reverse(descending);

        List<Integer> random = new ArrayList<>(ascending);
        Collections.shuffle(random, new Random(42));

        for (List<Integer> order : List.of(ascending, descending, random))
        {
            BinaryHeap<Integer> test = new BinaryHeap<>(Comparator.naturalOrder());

            for (int value : order)
            {
                test.add(value);
                assertTrue(test.isValidHeap(), "invalid after adding " + value);
            }

            // 200 entries is far more than the list's starting capacity.
            assertEquals(200, test.size());
            assertEquals(0, test.peek());
        }
    }

    @Test
    public void removalReturnsElementsInComparatorOrderAndSizeFallsByOne()
    {
        addAll(9, 4, 7, 2, 11, 6, 3);

        List<Integer> removed = new ArrayList<>();

        while (!heap.isEmpty())
        {
            int sizeBefore = heap.size();
            removed.add(heap.removeRoot());

            assertEquals(sizeBefore - 1, heap.size());
            assertTrue(heap.isValidHeap());
        }

        assertEquals(List.of(2, 3, 4, 6, 7, 9, 11), removed);
    }

    @Test
    public void removeFirstMatchRemovesAnElementFromAnyPositionAndKeepsHeapOrder()
    {
        addAll(1, 10, 2, 11, 12, 3, 4);
        assertEquals(List.of(1, 10, 2, 11, 12, 3, 4), heap.snapshot());

        // 4 fills the gap at index 3 and then moves up past 10.
        assertEquals(11, heap.removeFirstMatch(value -> value == 11));
        assertEquals(List.of(1, 4, 2, 10, 12, 3), heap.snapshot());
        assertTrue(heap.isValidHeap());

        // A value that is not stored changes nothing.
        assertNull(heap.removeFirstMatch(value -> value == 99));
        assertEquals(6, heap.size());

        // Removing the root through the same method moves the filler down.
        assertEquals(1, heap.removeFirstMatch(value -> value == 1));
        assertTrue(heap.isValidHeap());

        List<Integer> removed = new ArrayList<>();

        while (!heap.isEmpty())
        {
            removed.add(heap.removeRoot());
        }

        assertEquals(List.of(2, 3, 4, 10, 12), removed);
    }

    @Test
    public void nullComparatorAndNullElementAreRejected()
    {
        assertThrows(NullPointerException.class,
            () -> new BinaryHeap<Integer>(null));
        assertThrows(NullPointerException.class,
            () -> heap.add(null));

        assertTrue(heap.isEmpty());
    }
}
