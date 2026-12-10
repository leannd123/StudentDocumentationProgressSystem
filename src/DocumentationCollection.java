
/**
 * Manages documentation records using a resizable array.
 * Supports adding, retrieving, searching, updating,
 * removing, displaying, and summarizing records.
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
public class DocumentationCollection
{
    private Documentation[] records;
    private int size;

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

        if (indexOfId(documentation.getDocumentationId()) != -1)
        {
            throw new IllegalArgumentException("Duplicate documentation ID");
        }

        ensureCapacity();
        records[size] = documentation;
        size++;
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
     * Searches for a documentation record using its ID.
     *
     * @param documentationId the ID to search for
     * @return the matching record, or null if not found
     */
    public Documentation findById(int documentationId)
    {
        int index = indexOfId(documentationId);

        if (index == -1)
        {
            return null;
        }

        return records[index];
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
     * waiting in the review queue cannot be removed.
     *
     * @param documentationId the ID of the record to remove
     * @return true if removed, or false if the ID is not found
     * @throws IllegalStateException if the record is PENDING review
     */
    public boolean remove(int documentationId)
    {
        int index = indexOfId(documentationId);

        if (index == -1)
        {
            return false;
        }

        if (records[index].getReviewStatus() == ReviewStatus.PENDING)
        {
            throw new IllegalStateException(
                "Cannot remove a record that is waiting for review");
        }

        for (int i = index; i < size - 1; i++)
        {
            records[i] = records[i + 1];
        }

        size--;
        records[size] = null;
        return true;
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