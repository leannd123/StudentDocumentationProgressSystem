import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * A generic binary heap stored in an ArrayList. The heap is a complete
 * binary tree in level order, so index 0 is the root. The comparator
 * defines priority: an element that compares before another element has
 * higher priority and moves toward the root.
 *
 * <p>Zero-based index formulas: the parent of index i (i greater than 0)
 * is (i - 1) / 2, the left child is 2i + 1 and the right child is 2i + 2.
 * A child index exists only when it is less than the current size.</p>
 *
 * <p>Policies: the comparator and the elements must not be null.
 * {@code peek} and {@code removeRoot} return null when the heap is empty.
 * The internal list is never returned to a caller.</p>
 *
 * @param <E> the type of element stored in the heap
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public final class BinaryHeap<E>
{
    private final List<E> elements;
    private final Comparator<? super E> comparator;

    /**
     * Creates an empty heap that uses the given priority policy.
     *
     * @param comparator the priority policy (must not be null)
     */
    public BinaryHeap(Comparator<? super E> comparator)
    {
        this.comparator = Objects.requireNonNull(
            comparator, "comparator must not be null");
        this.elements = new ArrayList<>();
    }

    /**
     * Adds an element at the next complete-tree position and then moves it
     * upward until heap order is restored.
     *
     * @param element the element to add (must not be null)
     */
    public void add(E element)
    {
        Objects.requireNonNull(element, "element must not be null");

        elements.add(element);
        moveUp(elements.size() - 1);
    }

    /**
     * Returns the highest-priority element without removing it.
     *
     * @return the root element, or null if the heap is empty
     */
    public E peek()
    {
        if (elements.isEmpty())
        {
            return null;
        }

        return elements.get(0);
    }

    /**
     * Removes and returns the highest-priority element. The final element
     * takes the root position and is moved downward until heap order is
     * restored.
     *
     * @return the removed root, or null if the heap is empty
     */
    public E removeRoot()
    {
        if (elements.isEmpty())
        {
            return null;
        }

        E removed = elements.get(0);
        E last = elements.remove(elements.size() - 1);

        if (!elements.isEmpty())
        {
            elements.set(0, last);
            moveDown(0);
        }

        return removed;
    }

    /**
     * Removes the first element, in storage order, that matches the test and
     * returns it. This is the procedure for changing a stored element's
     * priority: remove the old entry, then add a revised entry. Finding the
     * element takes linear time because heap order does not say where an
     * arbitrary element is. The last element fills the gap and is then moved
     * up or down as needed.
     *
     * @param match the test that identifies the element to remove
     * @return the removed element, or null if no element matches
     */
    public E removeFirstMatch(Predicate<? super E> match)
    {
        Objects.requireNonNull(match, "match must not be null");

        for (int index = 0; index < elements.size(); index++)
        {
            if (match.test(elements.get(index)))
            {
                E removed = elements.get(index);
                E last = elements.remove(elements.size() - 1);

                if (index < elements.size())
                {
                    elements.set(index, last);
                    moveUp(index);
                    moveDown(index);
                }

                return removed;
            }
        }

        return null;
    }

    /**
     * Returns the number of elements in the heap.
     *
     * @return the number of stored elements
     */
    public int size()
    {
        return elements.size();
    }

    /**
     * Tests whether the heap holds no elements.
     *
     * @return true if the heap is empty
     */
    public boolean isEmpty()
    {
        return elements.isEmpty();
    }

    /**
     * Removes all elements.
     */
    public void clear()
    {
        elements.clear();
    }

    /**
     * Checks the heap-order invariant: no child may have higher priority
     * than its parent. Complete shape is guaranteed by the representation,
     * because the active elements occupy consecutive indices. This method
     * examines every internal node, so it takes linear time.
     *
     * @return true if every parent has priority over (or equal to) its children
     */
    public boolean isValidHeap()
    {
        for (int parent = 0; parent < elements.size() / 2; parent++)
        {
            int left = leftChildIndex(parent);
            int right = rightChildIndex(parent);

            if (hasHigherPriority(elements.get(left), elements.get(parent)))
            {
                return false;
            }

            if (right < elements.size()
                && hasHigherPriority(elements.get(right), elements.get(parent)))
            {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns a read-only copy of the elements in level order. The copy is
     * a valid heap arrangement, not a sorted list.
     *
     * @return an unmodifiable snapshot of the heap's current arrangement
     */
    public List<E> snapshot()
    {
        return List.copyOf(elements);
    }

    // Moves the element at the given index up while it outranks its parent.
    private void moveUp(int index)
    {
        int current = index;

        while (current > 0)
        {
            int parent = parentIndex(current);

            if (!hasHigherPriority(elements.get(current), elements.get(parent)))
            {
                break;
            }

            swap(current, parent);
            current = parent;
        }
    }

    // Moves the element at the given index down while a child outranks it.
    private void moveDown(int index)
    {
        int current = index;
        int size = elements.size();

        while (true)
        {
            int left = leftChildIndex(current);

            if (left >= size)
            {
                break;
            }

            int right = rightChildIndex(current);
            int selected = left;

            if (right < size
                && hasHigherPriority(elements.get(right), elements.get(left)))
            {
                selected = right;
            }

            if (!hasHigherPriority(elements.get(selected), elements.get(current)))
            {
                break;
            }

            swap(current, selected);
            current = selected;
        }
    }

    // Strict comparison: equal priorities do not swap.
    private boolean hasHigherPriority(E first, E second)
    {
        return comparator.compare(first, second) < 0;
    }

    private int parentIndex(int index)
    {
        return (index - 1) / 2;
    }

    private int leftChildIndex(int index)
    {
        return 2 * index + 1;
    }

    private int rightChildIndex(int index)
    {
        return 2 * index + 2;
    }

    private void swap(int first, int second)
    {
        E temporary = elements.get(first);
        elements.set(first, elements.get(second));
        elements.set(second, temporary);
    }
}
