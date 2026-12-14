import java.util.List;
import java.util.NoSuchElementException;


/**
 * Manages documentation records using a resizable array.
 * Supports adding, retrieving, searching, updating,
 * removing, displaying, and summarizing records.
 *
 * <p>The array is the authoritative copy of the data and keeps the order.
 * A DocumentationIndex (a hash table keyed by documentation ID) is kept in
 * step with it: add puts the record in both, remove takes it out of both.
 * Both hold the same Documentation objects, never copies, so an update to a
 * record is seen through either. Lookup and duplicate checking use the
 * index. Remove still takes linear time because the array must close the
 * gap.</p>
 *
 * <p>A DocumentationTree (a binary search tree ordered by documentation ID) is
 * kept in step the same way. It holds the same Documentation objects and
 * supplies records in ID order, the lowest and highest ID, and ID ranges
 * without sorting the array.</p>
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class DocumentationCollection
{
    private Documentation[] records;
    private int size;
    private DocumentationIndex idIndex = new DocumentationIndex();
    private DocumentationTree idTree = new DocumentationTree();

    /**
     * Creates an empty documentation collection
     * with an initial capacity of 10.
     */
    public DocumentationCollection()
    {
        records = new Documentation[10];
        size = 0;
    }

    /**
     * @return the number of documentation records currently stored
     */
    public int size()
    {
        return size;
    }

    /**
     * @return true if no documentation records are stored
     */
    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * Adds a documentation record to the end of the collection.
     * Increases the array capacity when additional space is needed.
     *
     * @param documentation the record to add
     * @throws IllegalArgumentException if the record is null
     *         or its documentation ID already exists
     */
    public void add(Documentation documentation)
    {
        if (documentation == null)
        {
            throw new IllegalArgumentException("Documentation is required");
        }

        if (idIndex.contains(documentation.getDocumentationId()))
        {
            throw new IllegalArgumentException("Duplicate documentation ID");
        }

        ensureCapacity();
        records[size] = documentation;
        size++;
        idIndex.add(documentation);
        idTree.add(documentation);
    }

    /**
     * Retrieves a documentation record at the specified index.
     *
     * @param index the position of the record
     * @return the documentation record at that position
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public Documentation get(int index)
    {
        if (index < 0 || index >= size)
        {
            throw new IndexOutOfBoundsException(
                "Index: " + index + ", Size: " + size);
        }

        return records[index];
    }

    /**
     * Finds a documentation record by ID using the hash index
     * (expected constant time).
     *
     * @param documentationId the ID to search for
     * @return the matching record, or null if not found
     */
    public Documentation findById(int documentationId)
    {
        return idIndex.find(documentationId);
    }

    /**
     * Finds a record by ID with the hash index and reports how many
     * equals checks the lookup made.
     *
     * @param documentationId the ID to find
     * @return the record (or null) and the number of equals checks
     */
    public DocumentationSearchResult lookupById(int documentationId)
    {
        return idIndex.findWithCount(documentationId);
    }

    /**
     * Returns a snapshot of the index's structure: size, capacity, load
     * factor, resize count, collisions and longest chain.
     *
     * @return the index statistics
     */
    public DocumentationIndexStatistics indexStatistics()
    {
        return idIndex.statistics();
    }

    /**
     * Returns the records in ascending documentation ID order by walking
     * the ID tree inorder. The array is not sorted or changed.
     *
     * @return a new list of the records in ascending ID order
     */
    public List<Documentation> recordsInIdOrder()
    {
        return idTree.inorder();
    }

    /**
     * Returns the records whose IDs are between low and high, inclusive,
     * in ascending ID order.
     *
     * @param low the smallest ID wanted
     * @param high the largest ID wanted
     * @return the matching records, empty if none
     * @throws IllegalArgumentException if low is greater than high
     */
    public List<Documentation> recordsInIdRange(int low, int high)
    {
        return idTree.recordsInRange(low, high);
    }

    /**
     * @return the record with the lowest documentation ID
     * @throws NoSuchElementException if the collection is empty
     */
    public Documentation lowestIdRecord()
    {
        return idTree.minimum();
    }

    /**
     * @return the record with the highest documentation ID
     * @throws NoSuchElementException if the collection is empty
     */
    public Documentation highestIdRecord()
    {
        return idTree.maximum();
    }

    /**
     * @return the height of the ID tree in edges (-1 when empty)
     */
    public int idTreeHeight()
    {
        return idTree.height();
    }

    /**
     * @return the number of records in the ID tree
     */
    public int idTreeSize()
    {
        return idTree.size();
    }

    /**
     * Returns the records in preorder from the ID tree. Parents appear
     * before the records in their subtrees.
     *
     * @return a new list of the records in preorder
     */
    public List<Documentation> idTreePreorder()
    {
        return idTree.preorder();
    }

    /**
     * Returns the records in level order from the ID tree.
     *
     * @return a new list of the records in level order
     */
    public List<Documentation> idTreeLevelOrder()
    {
        return idTree.levelOrder();
    }

    /**
     * Returns the records in postorder from the ID tree.
     *
     * @return a new list of the records in postorder
     */
    public List<Documentation> idTreePostorder()
    {
        return idTree.postorder();
    }

    /**
     * Tells whether the ID tree holds exactly the records the collection
     * holds, in valid search-tree order. Used by tests and the demo.
     *
     * @return true if the tree is valid and matches the collection
     */
    public boolean idTreeIsConsistent()
    {
        if (!idTree.isValidBst() || !idTree.hasValidSize()
            || idTree.size() != size)
        {
            return false;
        }

        for (int i = 0; i < size; i++)
        {
            if (idTree.find(records[i].getDocumentationId()) != records[i])
            {
                return false;
            }
        }

        return true;
    }

    /**
     * Updates the rating of an existing documentation record.
     *
     * @param documentationId the ID of the record to update
     * @param newRating the new rating between 1 and 10
     * @return true if updated, or false if the ID is not found
     * @throws IllegalArgumentException if the record exists
     *         and the new rating is invalid
     */
    public boolean updateRating(int documentationId, int newRating)
    {
        Documentation found = findById(documentationId);

        if (found == null)
        {
            return false;
        }

        found.setRating(newRating);
        return true;
    }

    /**
     * Removes a documentation record and shifts the remaining
     * records to maintain their original order. A record that is
     * waiting in the review queue cannot be removed. The record is also
     * removed from the hash index and the ID tree.
     *
     * @param documentationId the ID of the record to remove
     * @return true if removed, or false if the ID is not found
     * @throws IllegalStateException if the record is PENDING review
     */
    public boolean remove(int documentationId)
    {
        if (!idIndex.contains(documentationId))
        {
            return false;
        }

        int position = indexOfId(documentationId);

        if (records[position].getReviewStatus() == ReviewStatus.PENDING)
        {
            throw new IllegalStateException(
                "Cannot remove a record that is waiting for review");
        }

        for (int i = position; i < size - 1; i++)
        {
            records[i] = records[i + 1];
        }

        size--;
        records[size] = null;
        idIndex.remove(documentationId);
        idTree.remove(documentationId);
        return true;
    }

    /**
     * Rebuilds the hash index and the ID tree from the array, which is the
     * authoritative copy. Use it to repair either derived structure.
     * The array is not changed.
     */
    public void rebuildDerivedStructures()
    {
        DocumentationIndex newIndex = new DocumentationIndex();
        DocumentationTree newTree = new DocumentationTree();

        for (int i = 0; i < size; i++)
        {
            newIndex.add(records[i]);
            newTree.add(records[i]);
        }

        idIndex = newIndex;
        idTree = newTree;
    }

    /**
     * Test seam: removes a record from the hash index only, which makes
     * the index disagree with the array. Used to prove that the system
     * validator detects the problem. Not for normal use.
     *
     * @param documentationId the ID to remove from the index
     */
    void removeFromIndexOnlyForTesting(int documentationId)
    {
        idIndex.remove(documentationId);
    }

    /**
     * Test seam: removes a record from the ID tree only, which makes the
     * tree disagree with the array. Not for normal use.
     *
     * @param documentationId the ID to remove from the tree
     */
    void removeFromTreeOnlyForTesting(int documentationId)
    {
        idTree.remove(documentationId);
    }

    /**
     * Displays all documentation records in their stored order.
     * Displays a message if the collection is empty.
     */
    public void displayRecords()
    {
        if (isEmpty())
        {
            System.out.println("No documentation records.");
            return;
        }

        for (int i = 0; i < size; i++)
        {
            System.out.println(records[i]);
        }
    }

    /**
     * Calculates the average rating of all stored documentation records.
     *
     * @return the average rating, or 0.0 if the collection is empty
     */
    public double calculateAverageRating()
    {
        if (isEmpty())
        {
            return 0.0;
        }

        int total = 0;

        for (int i = 0; i < size; i++)
        {
            total += records[i].getRating();
        }

        return (double) total / size;
    }

    /**
     * Searches for the index of a documentation record by ID.
     *
     * @param documentationId the ID to search for
     * @return the matching index, or -1 if not found
     */
    private int indexOfId(int documentationId)
    {
        for (int i = 0; i < size; i++)
        {
            if (records[i].getDocumentationId() == documentationId)
            {
                return i;
            }
        }

        return -1;
    }

    /**
     * Doubles the array capacity when the array is full
     * and copies the existing records into the new array.
     */
    private void ensureCapacity()
    {
        if (size == records.length)
        {
            Documentation[] newRecords = new Documentation[records.length * 2];

            for (int i = 0; i < size; i++)
            {
                newRecords[i] = records[i];
            }

            records = newRecords;
        }
    }
}
