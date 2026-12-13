# Milestone 5, Part 2: Searching Component

**Author:** LeAnn Johnson
**Requirement supported:** FR-03 (search documentation, by ID)
**Code:** `DocumentationSearch.java`, `DocumentationSearchResult.java`

## What is searched

| Item | Definition |
|---|---|
| Domain object | `Documentation` record |
| Search key | `documentationId` (a whole number) |
| Data for sequential search | The stored `DocumentationCollection`, in storage order |
| Data for binary search | A copy of the stored records, sorted by documentation ID ascending |
| Result | `DocumentationSearchResult`: the matching record (or `null`) and the number of comparisons made |

## Rules

- **One match at most.** `DocumentationCollection` rejects duplicate IDs, so a search finds zero or one record. If an array handed to binary search did contain a repeated ID, any one matching record may be returned.
- **Not found.** Both searches return a result whose `match` is `null` (`found()` is false). They never throw an exception for a missing ID and never print.
- **Same key, same answer.** Both searches use the same key and return the same record for the same ID.
- **Invalid IDs.** Zero and negative IDs cannot belong to a stored record, so both searches treat them like any other missing ID. They return a not-found result and do not throw an exception. This is intentional and is covered by tests.
- **Binary search preconditions.** The array must not contain null elements, and it must be sorted by documentation ID in ascending order. `binarySearch` assumes both. `requireSortedById` rejects an array with a null element (`IllegalArgumentException`) and an array that is out of order (`IllegalStateException`). The order is checked once, with `requireSortedById`, after sorting and before searching. It is not re-checked inside every search, because that check costs O(n) and would remove the advantage of binary search.
- **No changes to stored data.** Searching never changes records. Binary search works on a copy made with `copyOf`, so sorting that copy leaves the stored collection unchanged.
- **Comparison counting.** Sequential search counts one comparison per record examined. Binary search counts one comparison per middle record examined.

## Pseudocode

```
ALGORITHM sequentialSearch(collection, targetId)
    comparisons = 0

    FOR each record IN collection, in storage order
        comparisons = comparisons + 1

        IF record.documentationId equals targetId
            RETURN (record, comparisons)
        END IF
    END FOR

    RETURN (not found, comparisons)
END ALGORITHM
```

```
ALGORITHM binarySearch(sortedRecords, targetId)
    // PRECONDITION: sortedRecords is sorted by documentationId, ascending
    low = 0
    high = size(sortedRecords) - 1
    comparisons = 0

    WHILE low is less than or equal to high
        middle = low + (high - low) / 2
        comparisons = comparisons + 1

        IF sortedRecords[middle].documentationId equals targetId
            RETURN (sortedRecords[middle], comparisons)
        ELSE IF sortedRecords[middle].documentationId is less than targetId
            low = middle + 1
        ELSE
            high = middle - 1
        END IF
    END WHILE

    RETURN (not found, comparisons)
END ALGORITHM
```

```
ALGORITHM requireSortedById(records)
    FOR position FROM 1 TO size(records) - 1
        IF records[position - 1].documentationId is greater than
           records[position].documentationId
            REPORT error: records are not sorted
        END IF
    END FOR
END ALGORITHM
```

## Expected cost

n is the number of records.

| Operation | Best time | Worst time | Auxiliary space | Notes |
|---|---|---|---|---|
| Sequential search | Θ(1) | Θ(n) | Θ(1) | Best: first record. Worst: last record or not found. No sorted data needed. |
| Binary search | Θ(1) | Θ(log n) | Θ(1) | Best: middle record. Needs sorted data. The loop is iterative, so it uses no extra storage. |
| Copy collection | Θ(n) | Θ(n) | Θ(n) | Makes the array that is sorted before binary search. |
| Verify sorted order | Θ(1) | Θ(n) | Θ(1) | Best: the first pair is out of order. Worst: the array is sorted, so every pair is checked. |

Binary search also needs the data to be sorted first. Sorting costs more than one sequential search, so binary search is worth it when the same data is searched many times. Part 6 measures this with real counts and timings.
