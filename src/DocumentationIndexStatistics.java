/**
 * A read-only snapshot of the structure of the documentation index.
 *
 * @param size             number of indexed records
 * @param capacity         number of buckets
 * @param loadFactor       size divided by capacity
 * @param resizeCount      how many times the table has grown
 * @param usedBuckets      buckets holding at least one record
 * @param collisionCount   records beyond the first in each nonempty bucket
 * @param maximumChainLength length of the longest bucket
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public record DocumentationIndexStatistics(int size, int capacity,
                                           double loadFactor, int resizeCount,
                                           int usedBuckets, int collisionCount,
                                           int maximumChainLength)
{
}
