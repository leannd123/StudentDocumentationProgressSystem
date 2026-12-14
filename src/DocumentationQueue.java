import java.util.NoSuchElementException;

/**
 * A first-in, first-out queue of documentation records,
 * built from singly linked nodes.
 *
 * Representation:
 *   head = the front node (oldest record, next to be reviewed)
 *   tail = the rear node (most recently submitted record)
 *   size = the number of records in the queue
 *
 * Invariants (true before and after every operation):
 *   1. size is never negative.
 *   2. If size is 0, head and tail are both null.
 *   3. If size is greater than 0, head and tail are both not null.
 *   4. If size is 1, head and tail are the same node.
 *   5. If tail is not null, tail.next is null.
 *   6. The number of nodes reachable from head equals size.
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
public class DocumentationQueue
{
    /**
     * One link in the chain. Private so other classes
     * cannot change the links.
     */
    private static class Node
    {
        private Documentation documentation;
        private Node next;

        private Node(Documentation documentation)
        {
            this.documentation = documentation;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /**
     * Creates an empty queue.
     */
    public DocumentationQueue()
    {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * @return the number of records waiting in the queue
     */
    public int size()
    {
        return size;
    }

    /**
     * @return true if no records are waiting
     */
    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * Adds a record to the rear of the queue.
     *
     * @param documentation the record to add
     * @throws IllegalArgumentException if the record is null
     */
    public void enqueue(Documentation documentation)
    {
        if (documentation == null)
        {
            throw new IllegalArgumentException("Documentation is required");
        }

        Node newNode = new Node(documentation);

        if (isEmpty())
        {
            head = newNode;
            tail = newNode;
        }
        else
        {
            tail.next = newNode;
            tail = newNode;
        }
        
        size++;
    }

    /**
     * Removes and returns the record at the front of the queue.
     *
     * @return the oldest waiting record
     * @throws NoSuchElementException if the queue is empty
     */
    public Documentation dequeue()
    {
        ensureNotEmpty();

        Node removedNode = head;
        Documentation removed = removedNode.documentation;

        head = head.next;
        removedNode.next = null;
        size--;

        if (size == 0)
        {
            tail = null;
        }

        return removed;
    }

    /**
     * Returns the record at the front without removing it.
     *
     * @return the oldest waiting record
     * @throws NoSuchElementException if the queue is empty
     */
    public Documentation peek()
    {
        ensureNotEmpty();
        return head.documentation;
    }

    /**
     * Removes all records from the queue.
     * The records themselves are not changed.
     */
    public void clear()
    {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Returns a copy of the waiting records from front to rear. The queue is
     * not changed. Used by the system validator.
     *
     * @return the waiting records, oldest first
     */
    public java.util.List<Documentation> snapshot()
    {
        java.util.List<Documentation> records = new java.util.ArrayList<>();
        Node current = head;

        while (current != null)
        {
            records.add(current.documentation);
            current = current.next;
        }

        return java.util.Collections.unmodifiableList(records);
    }

    /**
     * Displays the waiting records from front to rear,
     * or a message if the queue is empty.
     */
    public void displayQueue()
    {
        if (isEmpty())
        {
            System.out.println("No records are waiting for review.");
            return;
        }

        Node current = head;
        int position = 1;

        while (current != null)
        {
            System.out.println(position + ". " + current.documentation);
            current = current.next;
            position++;
        }
    }

    /**
     * Throws an exception if the queue is empty.
     * Called before anything is changed, so a failed
     * operation leaves the queue unchanged.
     */
    private void ensureNotEmpty()
    {
        if (isEmpty())
        {
            throw new NoSuchElementException("The review queue is empty.");
        }
    }
}
