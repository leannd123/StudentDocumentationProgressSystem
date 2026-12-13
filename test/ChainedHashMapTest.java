import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the custom ChainedHashMap: basic behavior, forced collisions,
 * removal from a collision chain, resizing and negative hash codes.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class ChainedHashMapTest
{
    /** Distinct keys (different ids) that can be forced to share a hash code. */
    private record ForcedHashKey(int id, int forcedHash)
    {
        @Override
        public int hashCode()
        {
            return forcedHash;
        }
    }

    private ChainedHashMap<String, Integer> map;

    @BeforeEach
    public void setUp()
    {
        map = new ChainedHashMap<>();
    }

    @Test
    public void newMapIsEmptyWithDefaultStructure()
    {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(11, map.capacity());
        assertEquals(0.0, map.loadFactor(), 0.0001);
        assertEquals(0, map.usedBucketCount());
        assertEquals(0, map.collisionCount());
        assertEquals(0, map.maximumChainLength());
    }

    @Test
    public void putGetAndUpdateKeepSizeCorrect()
    {
        assertNull(map.put("A", 10));
        assertNull(map.put("B", 20));
        assertEquals(Integer.valueOf(10), map.put("A", 99));

        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(99), map.get("A"));
        assertEquals(Integer.valueOf(20), map.get("B"));
    }

    @Test
    public void missingKeysAreHandledWithoutException()
    {
        map.put("A", 1);

        assertNull(map.get("Z"));
        assertFalse(map.containsKey("Z"));
        assertNull(map.remove("Z"));
        assertEquals(1, map.size());
    }

    @Test
    public void nullKeyIsRejectedAndNullValueIsAllowed()
    {
        assertThrows(NullPointerException.class, () -> map.put(null, 1));
        assertThrows(NullPointerException.class, () -> map.get(null));
        assertThrows(NullPointerException.class, () -> map.remove(null));

        map.put("K", null);

        assertTrue(map.containsKey("K"));
        assertNull(map.get("K"));
        assertEquals(1, map.size());
    }

    @Test
    public void collidingKeysRemainDistinctAndAreCounted()
    {
        ChainedHashMap<ForcedHashKey, String> collisions =
            new ChainedHashMap<>(5, 2.0);

        for (int id = 1; id <= 5; id++)
        {
            collisions.put(new ForcedHashKey(id, 7), "value-" + id);
        }

        assertEquals(5, collisions.size());
        assertEquals(1, collisions.usedBucketCount());
        assertEquals(4, collisions.collisionCount());
        assertEquals(5, collisions.maximumChainLength());

        for (int id = 1; id <= 5; id++)
        {
            assertEquals("value-" + id, collisions.get(new ForcedHashKey(id, 7)));
        }

        // The last key added is last in the chain, so all five are checked.
        assertEquals(5, collisions.equalityChecksFor(new ForcedHashKey(5, 7)));
        assertEquals(5, collisions.equalityChecksFor(new ForcedHashKey(99, 7)));
    }

    @Test
    public void removingFirstMiddleAndLastFromAChainKeepsTheOthers()
    {
        ChainedHashMap<ForcedHashKey, String> collisions =
            new ChainedHashMap<>(5, 2.0);

        for (int id = 1; id <= 5; id++)
        {
            collisions.put(new ForcedHashKey(id, 7), "value-" + id);
        }

        assertEquals("value-1", collisions.remove(new ForcedHashKey(1, 7)));
        assertEquals("value-3", collisions.remove(new ForcedHashKey(3, 7)));
        assertEquals("value-5", collisions.remove(new ForcedHashKey(5, 7)));

        assertEquals(2, collisions.size());
        assertEquals("value-2", collisions.get(new ForcedHashKey(2, 7)));
        assertEquals("value-4", collisions.get(new ForcedHashKey(4, 7)));
        assertNull(collisions.remove(new ForcedHashKey(3, 7)));
    }

    @Test
    public void resizingRehashesAndPreservesEveryEntry()
    {
        ChainedHashMap<Integer, String> numbers = new ChainedHashMap<>(5, 0.75);

        for (int i = 1; i <= 50; i++)
        {
            numbers.put(i, "v" + i);
        }

        assertEquals(50, numbers.size());
        assertTrue(numbers.resizeCount() > 1);
        assertTrue(numbers.capacity() > 5);
        assertTrue(numbers.loadFactor() <= 0.75);

        for (int i = 1; i <= 50; i++)
        {
            assertEquals("v" + i, numbers.get(i));
        }

        numbers.put(25, "updated");

        assertEquals(50, numbers.size());
        assertEquals("updated", numbers.get(25));
    }

    @Test
    public void negativeAndMinimumHashCodesMapToValidBuckets()
    {
        ChainedHashMap<ForcedHashKey, String> negatives =
            new ChainedHashMap<>(5, 2.0);

        negatives.put(new ForcedHashKey(1, -7), "negative");
        negatives.put(new ForcedHashKey(2, Integer.MIN_VALUE), "minimum");

        assertEquals("negative", negatives.get(new ForcedHashKey(1, -7)));
        assertEquals("minimum", negatives.get(new ForcedHashKey(2, Integer.MIN_VALUE)));
        assertEquals(2, negatives.size());
    }
}
