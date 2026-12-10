
# Milestone 3 Complexity Analysis

**Project:** Student Documentation & Progress System  
**Author:** LeAnn Johnson  
**Version:** 3.0

## 1. Input Size

In DocumentationCollection, n represents the number of documentation records currently stored in the collection. This is the value returned by size().

The number of stored records is different from the array capacity. The array starts with a capacity of 10 and doubles when it becomes full.

Removing a record decreases the collection size but does not decrease the array capacity.

For StudentSearch, n represents the number of elements in the Student array passed to the search method.

## 2. Time and Auxiliary Space Complexity

| Operation | Best Case | Worst Case | Auxiliary Space |
|---|---|---|---|
| Constructor | O(1) | O(1) | O(1) |
| size() | O(1) | O(1) | O(1) |
| isEmpty() | O(1) | O(1) | O(1) |
| get(index) | O(1) | O(1) | O(1) |
| add() successful | Θ(n) | Θ(n) | O(1), O(n) during resizing |
| add() rejected | O(1) | O(n) | O(1) |
| findById() | O(1) | O(n) | O(1) |
| updateRating() | O(1) | O(n) | O(1) |
| remove() successful | Θ(n) | Θ(n) | O(1) |
| remove() unsuccessful | O(1) if empty | O(n) | O(1) |
| displayRecords() | O(1) if empty | O(n) | O(1) |
| calculateAverageRating() | O(1) if empty | O(n) | O(1) |
| StudentSearch.findStudentById() | O(1) | O(n) | O(1) |

The analysis assumes that individual record information has a bounded length. Operations performed on an empty collection require constant time.

## 3. Explanation of Collection Operations

### Adding Records

Before adding a documentation record, the collection checks whether its ID already exists.

A successful addition requires checking all existing records to confirm that the ID is unique. Therefore, successful additions have linear time complexity.

A rejected addition can take O(1) time if the supplied record is null or if a duplicate ID is found at the first position.

If the array is full, resizing is also required before the new record can be added.

### Retrieving Records

The get() method uses an index to directly access an array position.

This operation takes O(1) time because it does not require searching through other records.

### Searching and Updating Records

The findById() method searches through the collection sequentially.

The best case occurs when the matching record is at the first position. The worst case occurs when the record is at the last position or does not exist.

The updateRating() method uses findById() before updating the rating. Therefore, its complexity depends on the search.

### Removing Records

The remove() method first searches for the documentation ID. After locating the record, it shifts the remaining records to the left.

Removing a record near the beginning requires fewer comparisons but more shifting. Removing a record near the end requires more comparisons but less shifting.

For a record located at index i:

- Comparisons: i + 1
- Shifts: n - 1 - i
- Total comparisons and shifts: n

Therefore, successful removal has linear time complexity regardless of the record's position.

### Traversing and Summarizing Records

The displayRecords() method visits each stored record to display its information.

The calculateAverageRating() method visits each stored record to calculate the total rating before dividing by the collection size.

Both operations have linear time complexity for nonempty collections and use constant auxiliary space.

## 4. Effect of Array Resizing

The collection starts with an array capacity of 10.

When the collection reaches its capacity, ensureCapacity() creates a new array with twice the previous capacity and copies the existing records into it.

The capacities increase as follows:

10, 20, 40, 80, 160, and so on.

A resizing operation takes O(n) time because all existing references must be copied.

Doubling the capacity reduces how frequently resizing occurs. The underlying array append operation has an amortized time complexity of O(1).

However, the complete add() method still takes O(n) time because it checks for duplicate documentation IDs.

Adding n unique records to an initially empty collection requires the following number of duplicate ID comparisons:

0 + 1 + 2 + ... + (n - 1)

This results in a total time complexity of Θ(n²).

During resizing, the old and new arrays temporarily exist at the same time. Therefore, resizing requires O(n) auxiliary space.

After the references have been copied and the new array replaces the original array, the old array becomes eligible for garbage collection.

## 5. Storage Complexity

The array stores references to Documentation objects.

For a collection that grows without removals, array storage has O(n) space complexity.

However, the array does not shrink when records are removed. Its capacity depends on the largest number of records previously stored.

After removing a record, the unused array position is set to null. This prevents the collection from retaining an unnecessary reference to the removed object.

Most collection operations require only a few temporary variables and therefore use O(1) auxiliary space.

## 6. Effect of the Selected Data Structure

The resizable array provides direct indexed access and maintains documentation records in their insertion order.

Because the records are not sorted by ID, searching, updating, duplicate checking, and removal require sequential searching.

A linked list could avoid shifting records during removal. However, it would still require a sequential search to locate a documentation record by ID.

The array provides a straightforward implementation that builds on the sequential collection concepts covered in Module 3.

## 7. Original Student Search Algorithm

The StudentSearch algorithm from Milestone 2 was retained.

The algorithm checks students sequentially until it finds a matching student ID.

- Best case: O(1)
- Worst case: O(n)
- Auxiliary space: O(1)

The original eight search tests continue to pass after the Student class was updated.

## 8. Conclusion

The resizable array provides constant time indexed access and supports collection growth without requiring a fixed maximum number of documentation records.

Searching, updating, removing, and adding records require linear time because documentation IDs are checked sequentially.

The current implementation provides a foundation for future searching, sorting, and progress tracking functionality.

This analysis is based on the implemented algorithms. Performance testing with larger datasets has not yet been completed.
