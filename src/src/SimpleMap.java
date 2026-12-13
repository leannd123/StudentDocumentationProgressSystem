/**
 * A small map contract used by the documentation index.
 *
 * <p>Policy: null keys are not permitted. Null values are permitted, so a null
 * result from get does not by itself prove a key is absent; use containsKey
 * for that. Keys are unique according to equals. put returns the previous
 * value (or null), and remove returns the removed value (or null).</p>
 *
 * @param <K> the key type
 * @param <V> the value type
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public interface SimpleMap<K, V>
{
    /** Returns the number of key-value associations. */
    int size();

    /** Tells whether the map has no associations. */
    boolean isEmpty();

    /** Tells whether an equal key is present. */
    boolean containsKey(K key);

    /** Returns the value for an equal key, or null if the key is absent. */
    V get(K key);

    /** Adds or replaces an association and returns the previous value, or null. */
    V put(K key, V value);

    /** Removes the association for an equal key and returns its value, or null. */
    V remove(K key);

    /** Removes every association. */
    void clear();
}
