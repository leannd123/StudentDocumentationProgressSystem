import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * A generic hash map that resolves collisions by separate chaining.
 *
 * <p>The table is an array of buckets. Each bucket is a linked list that is
 * created the first time a key maps to it. A key's bucket is
 * Math.floorMod(key.hashCode(), capacity), which is never negative. Lookup
 * scans only the selected bucket and uses equals to find the exact key, so
 * keys that share a bucket stay separate.</p>
 *
 * <p>When adding a new key would push size / capacity above the maximum load
 * factor, the table grows to 2 * capacity + 1 and every entry is rehashed
 * under the new capacity. Updating an existing key never resizes the table.</p>
 *
 * <p>Expected cost of get, put and remove is Theta(1 + load factor). The
 * worst case is Theta(n), when every key lands in one bucket. A put that
 * triggers a resize costs Theta(n), but resizes are rare, so put is
 * amortized expected Theta(1).</p>
 *
 * <p>Policy: null keys are rejected with a NullPointerException. Null values
 * are allowed. The structural methods near the end only report; they never
 * change the table.</p>
 *
 * @param <K> the key type; its equals and hashCode must be consistent, and
 *            the fields they use must not change while the key is stored
 * @param <V> the value type
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class ChainedHashMap<K, V> implements SimpleMap<K, V>
{
    private static final int DEFAULT_CAPACITY = 11;
    private static final double DEFAULT_MAX_LOAD = 0.75;

    private List<Entry<K, V>>[] table;
    private int size;
    private int resizeCount;
    private final double maxLoadFactor;

    /** Creates an empty map with capacity 11 and maximum load factor 0.75. */
    public ChainedHashMap()
    {
        this(DEFAULT_CAPACITY, DEFAULT_MAX_LOAD);
    }

    /**
     * Creates an empty map.
     *
     * @param initialCapacity the starting number of buckets; must be positive
     * @param maxLoadFactor the load factor above which the table grows;
     *                      must be finite and positive
     * @throws IllegalArgumentException if either argument is invalid
     */
    public ChainedHashMap(int initialCapacity, double maxLoadFactor)
    {
        if (initialCapacity <= 0)
        {
            throw new IllegalArgumentException("initialCapacity must be positive");
        }

        if (!(maxLoadFactor > 0.0) || Double.isInfinite(maxLoadFactor))
        {
            throw new IllegalArgumentException(
                "maxLoadFactor must be finite and positive");
        }

        this.table = createTable(initialCapacity);
        this.maxLoadFactor = maxLoadFactor;
    }

    /** The one place the unchecked generic-array cast happens. */
    @SuppressWarnings("unchecked")
    private List<Entry<K, V>>[] createTable(int capacity)
    {
        return (List<Entry<K, V>>[]) new List[capacity];
    }

    @Override
    public int size()
    {
        return size;
    }

    @Override
    public boolean isEmpty()
    {
        return size == 0;
    }

    @Override
    public boolean containsKey(K key)
    {
        return findEntry(key) != null;
    }

    @Override
    public V get(K key)
    {
        Entry<K, V> entry = findEntry(key);

        return entry == null ? null : entry.value;
    }

    @Override
    public V put(K key, V value)
    {
        Objects.requireNonNull(key, "key must not be null");

        int index = indexFor(key, table.length);
        List<Entry<K, V>> bucket = table[index];

        if (bucket != null)
        {
            for (Entry<K, V> entry : bucket)
            {
                if (entry.key.equals(key))
                {
                    V oldValue = entry.value;
                    entry.value = value;
                    return oldValue;
                }
            }
        }

        if ((double) (size + 1) / table.length > maxLoadFactor)
        {
            resize(table.length * 2 + 1);
            index = indexFor(key, table.length);
            bucket = table[index];
        }

        if (bucket == null)
        {
            bucket = new LinkedList<>();
            table[index] = bucket;
        }

        bucket.add(new Entry<>(key, value));
        size++;

        return null;
    }

    @Override
    public V remove(K key)
    {
        Objects.requireNonNull(key, "key must not be null");

        int index = indexFor(key, table.length);
        List<Entry<K, V>> bucket = table[index];

        if (bucket == null)
        {
            return null;
        }

        Iterator<Entry<K, V>> iterator = bucket.iterator();

        while (iterator.hasNext())
        {
            Entry<K, V> entry = iterator.next();

            if (entry.key.equals(key))
            {
                V oldValue = entry.value;
                iterator.remove();
                size--;

                if (bucket.isEmpty())
                {
                    table[index] = null;
                }

                return oldValue;
            }
        }

        return null;
    }

    @Override
    public void clear()
    {
        table = createTable(DEFAULT_CAPACITY);
        size = 0;
        resizeCount = 0;
    }

    // ------------------------------------------------------------------
    // Structural measurements (read only)
    // ------------------------------------------------------------------

    /** Returns the number of buckets. */
    public int capacity()
    {
        return table.length;
    }

    /** Returns size divided by capacity. */
    public double loadFactor()
    {
        return (double) size / table.length;
    }

    /** Returns how many times the table has grown since creation or clear. */
    public int resizeCount()
    {
        return resizeCount;
    }

    /** Returns the number of buckets that hold at least one entry. */
    public int usedBucketCount()
    {
        int count = 0;

        for (List<Entry<K, V>> bucket : table)
        {
            if (bucket != null)
            {
                count++;
            }
        }

        return count;
    }

    /** Returns the number of entries beyond the first in each nonempty bucket. */
    public int collisionCount()
    {
        int collisions = 0;

        for (List<Entry<K, V>> bucket : table)
        {
            if (bucket != null && bucket.size() > 1)
            {
                collisions += bucket.size() - 1;
            }
        }

        return collisions;
    }

    /** Returns the length of the longest bucket (0 for an empty map). */
    public int maximumChainLength()
    {
        int maximum = 0;

        for (List<Entry<K, V>> bucket : table)
        {
            if (bucket != null)
            {
                maximum = Math.max(maximum, bucket.size());
            }
        }

        return maximum;
    }

    /**
     * Counts the equals checks a lookup of this key makes: every entry in the
     * key's bucket is compared until the key is found or the bucket ends. The
     * count is 0 when the bucket does not exist. The map is not changed.
     *
     * @param key the key to look up; must not be null
     * @return the number of equals checks
     */
    public int equalityChecksFor(K key)
    {
        Objects.requireNonNull(key, "key must not be null");

        List<Entry<K, V>> bucket = table[indexFor(key, table.length)];

        if (bucket == null)
        {
            return 0;
        }

        int checks = 0;

        for (Entry<K, V> entry : bucket)
        {
            checks++;

            if (entry.key.equals(key))
            {
                break;
            }
        }

        return checks;
    }

    // ------------------------------------------------------------------
    // Internal helpers
    // ------------------------------------------------------------------

    private int indexFor(K key, int capacity)
    {
        return Math.floorMod(key.hashCode(), capacity);
    }

    private Entry<K, V> findEntry(K key)
    {
        Objects.requireNonNull(key, "key must not be null");

        List<Entry<K, V>> bucket = table[indexFor(key, table.length)];

        if (bucket == null)
        {
            return null;
        }

        for (Entry<K, V> entry : bucket)
        {
            if (entry.key.equals(key))
            {
                return entry;
            }
        }

        return null;
    }

    /** Builds a larger table and rehashes every entry under the new capacity. */
    private void resize(int newCapacity)
    {
        List<Entry<K, V>>[] oldTable = table;
        int expectedSize = size;

        table = createTable(newCapacity);
        size = 0;

        for (List<Entry<K, V>> bucket : oldTable)
        {
            if (bucket == null)
            {
                continue;
            }

            for (Entry<K, V> entry : bucket)
            {
                insertWithoutResize(entry.key, entry.value);
            }
        }

        resizeCount++;

        if (size != expectedSize)
        {
            throw new IllegalStateException("rehash changed map size");
        }
    }

    /** Places a known-distinct entry without checking for duplicates or load. */
    private void insertWithoutResize(K key, V value)
    {
        int index = indexFor(key, table.length);
        List<Entry<K, V>> bucket = table[index];

        if (bucket == null)
        {
            bucket = new LinkedList<>();
            table[index] = bucket;
        }

        bucket.add(new Entry<>(key, value));
        size++;
    }

    private static final class Entry<K, V>
    {
        private final K key;
        private V value;

        private Entry(K key, V value)
        {
            this.key = key;
            this.value = value;
        }
    }
}
