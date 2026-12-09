public class DocumentationCollection
{
    private Documentation[] records;
    private int size;

    public DocumentationCollection()
    {
        records = new Documentation[10];
        size = 0;
    }

    public int size()
    {
        return size;
    }

    public boolean isEmpty()
    {
        return size == 0;
    }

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

    public Documentation get(int index)
    {
        if (index < 0 || index >= size)
        {
            throw new IndexOutOfBoundsException(
                "Index: " + index + ", Size: " + size);
        }

        return records[index];
    }

    public Documentation findById(int documentationId)
    {
        int index = indexOfId(documentationId);

        if (index == -1)
        {
            return null;
        }

        return records[index];
    }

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

    public boolean remove(int documentationId)
    {
        int index = indexOfId(documentationId);

        if (index == -1)
        {
            return false;
        }

        for (int i = index; i < size - 1; i++)
        {
            records[i] = records[i + 1];
        }

        size--;
        records[size] = null;
        return true;
    }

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