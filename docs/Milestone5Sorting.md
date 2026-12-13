# Milestone 5, Part 3: Sorting Component

**Author:** LeAnn Johnson
**Requirement supported:** FR-04 (sort documentation by rating)
**Code:** `DocumentationSorter.java`, `DocumentationSortResult.java`, `DocumentationOrderings.java`

## What is sorted

| Item | Definition |
|---|---|
| Domain object | `Documentation` record |
| Algorithms | Insertion sort (simple quadratic approach) and merge sort (efficient approach) |
| Comparison rule | A `Comparator<Documentation>` passed to the sort. The sorting code never decides the order itself. |
| Result | `DocumentationSortResult`: a new sorted array, the number of comparisons, the number of moves, and the maximum recursion depth |

## Comparison rules

| Rule | Order | Used for |
|---|---|---|
| `BY_RATING_THEN_ID` | Rating **descending** (highest first), then documentation ID **ascending** | FR-04 display order |
| `BY_ID` | Documentation ID **ascending** | Preparing a copy for binary search |

- `DocumentationCollection` rejects duplicate documentation IDs, so records taken from the collection have unique IDs and these rules never treat two of them as equal. For such input, insertion sort and merge sort always give exactly the same final order. An array that was built some other way could contain repeated IDs. Both sorts would still be stable for it.
- Both algorithms are also **stable** for any comparator. If a comparator did treat two records as equal, they would stay in their input order. Insertion sort only shifts records that are strictly greater than the one being placed. Merge sort takes the left record first on a tie.
- Ratings can be updated, so a rating-sorted array goes out of date after a rating change. It must be sorted again.

## Rules

- **Original preserved.** Each sort works on a new copy and returns it. The array passed in, and the stored `DocumentationCollection` behind it, are never changed. The copy holds the same `Documentation` objects, so review status and ratings still match the stored records.
- **Input.** The array and the comparator must not be null, and the array must not contain null records. Otherwise `IllegalArgumentException` is thrown. An empty array gives an empty result with zero comparisons.
- **Output only.** The sorting code never prints. It returns the sorted records and the counts.
- **Counts.** A comparison is one comparator call. A move is a counted shift or copy: a one-place shift for insertion sort, and a copy for merge sort (every record copied into the helper array and every record written back, including a record that is copied to the same index it already had). The two kinds of move are not the same amount of work, so comparisons are the fairer measure between the two algorithms. The maximum recursion depth is the deepest level of nested calls, where the first call is level 1. Insertion sort is not recursive, so its depth is always 1. Merge sort's depth is the deepest recursive call, which grows with log n (8 levels for 100 records, 14 for 5,000).

## Pseudocode

```
ALGORITHM insertionSort(records, comparator)
    sorted = a copy of records
    comparisons = 0
    moves = 0
    maximumDepth = 1                  // not recursive: the first call is the only level

    FOR i FROM 1 TO size(sorted) - 1
        key = sorted[i]
        position = i - 1

        WHILE position is at least 0
            comparisons = comparisons + 1

            IF comparator says sorted[position] is not greater than key
                STOP the WHILE loop
            END IF

            sorted[position + 1] = sorted[position]
            moves = moves + 1
            position = position - 1
        END WHILE

        sorted[position + 1] = key
    END FOR

    RETURN (sorted, comparisons, moves, maximumDepth)
END ALGORITHM
```

```
ALGORITHM mergeSort(records, comparator)
    sorted = a copy of records
    helper = an empty array the same size
    comparisons = 0
    moves = 0
    maximumDepth = 0

    sortRange(0, size(sorted) - 1, 1)         // the first call is level 1

    RETURN (sorted, comparisons, moves, maximumDepth)

    PROCEDURE sortRange(left, right, depth)
        // Record the depth first, before the base case, so that calls
        // that stop immediately are also counted.
        IF depth is greater than maximumDepth
            maximumDepth = depth
        END IF

        IF left is not less than right
            RETURN
        END IF

        middle = left + (right - left) / 2
        sortRange(left, middle, depth + 1)
        sortRange(middle + 1, right, depth + 1)
        merge(left, middle, right)
    END PROCEDURE

    PROCEDURE merge(left, middle, right)
        copy sorted[left..right] into helper[left..right]     // counts moves
        leftIndex = left
        rightIndex = middle + 1
        destination = left

        WHILE leftIndex <= middle AND rightIndex <= right
            comparisons = comparisons + 1

            IF comparator says helper[leftIndex] is not greater than helper[rightIndex]
                sorted[destination] = helper[leftIndex]
                leftIndex = leftIndex + 1
            ELSE
                sorted[destination] = helper[rightIndex]
                rightIndex = rightIndex + 1
            END IF

            moves = moves + 1
            destination = destination + 1
        END WHILE

        copy any records left over in either half into sorted     // counts moves
    END PROCEDURE
END ALGORITHM
```

## Expected cost

n is the number of records.

| Algorithm | Best time | Average time | Worst time | Auxiliary space, sorting work only | Auxiliary space, whole method | Stable? | Notes |
|---|---|---|---|---|---|---|---|
| Insertion sort | Θ(n) | Θ(n²) | Θ(n²) | Θ(1) | Θ(n) | Yes | Best: already sorted (n - 1 comparisons). Worst: reverse order (n(n - 1)/2 comparisons). |
| Merge sort | Θ(n log n) | Θ(n log n) | Θ(n log n) | Θ(n) | Θ(n) | Yes | One helper array of Θ(n) plus Θ(log n) recursive stack space, so Θ(n) overall. Cost barely depends on input order. |

**Whole method versus sorting work.** Both methods first build a Θ(n) copy of the input. That copy is what protects the stored collection, so the whole method needs Θ(n) additional storage even for insertion sort. The sorting work alone needs only Θ(1) for insertion sort, and Θ(n) for merge sort (its helper array, plus Θ(log n) stack space).

## Stability

A sort is **stable** if records that the comparator treats as equal stay in the order they had in the input.

- **Insertion sort** shifts a record only when it is strictly greater than the record being placed (`comparator says ... is not greater than key` stops the shifting). Equal records are never moved past each other.
- **Merge sort** takes the record from the left half first when two records are equal (the `is not greater than` test in `merge`). The left half always holds the records that came earlier in the input.
- For records taken from the collection, the standard rules never treat two different records as equal, because the ID is unique within the collection and breaks every tie. Stability still matters for a rule such as "rating only": records with the same rating must stay in their input order. The test `testDuplicateKeysKeepInputOrder` checks this for both algorithms.

## Recursion depth

- The **first call is level 1**.
- Insertion sort is not recursive, so its maximum depth is always 1.
- Merge sort splits the range in half each time, so its maximum depth is about ⌈log₂ n⌉ + 1. The experiment measured 8, 10, 11, 12 and 14 levels for 100, 500, 1,000, 2,000 and 5,000 records.
- The call stack therefore needs only Θ(log n) space. The deepest recursion measured in the experiment was 14 levels, at 5,000 records. Larger inputs were not tested.

## Preservation of the original collection

- Both sorts call `records.clone()` (through `checkedCopy`) and sort only the copy. The array that was passed in is never changed.
- The array comes from `DocumentationSearch.copyOf(collection)`, which reads the stored `DocumentationCollection` without changing it. The collection keeps its original order, and the review queue is unaffected.
- The copy holds the **same** `Documentation` objects, not duplicates. Ratings and review status in a sorted view always match the stored records.
- The tests and the console demonstration confirm this: the stored order is the same before and after sorting, and a record that is PENDING stays PENDING.

## Why these two algorithms

| Algorithm | Reason for choosing it |
|---|---|
| Insertion sort | A simple, stable algorithm that needs no helper array. It is the quadratic baseline for the comparison, and it is fast on data that is already sorted or very small. |
| Merge sort | An efficient, stable algorithm that costs Θ(n log n) for every input order. Its cost is the extra Θ(n) helper array. |

- Both are stable, so they can be compared fairly and give identical results for the same input and comparator.
- The two have clearly different growth rates (n² against n log n), which makes the difference visible in the performance experiment.
- Other algorithms were not chosen for these reasons. Selection sort and bubble sort are also quadratic and offer no advantage over insertion sort. Quicksort and heap sort are not stable, and quicksort can fall to n² on some inputs. Java's built-in sort was not used because the milestone asks for the algorithms to be implemented and measured.
- The experiment supports the choice: at 5,000 reverse-sorted records, insertion sort made 12,497,500 comparisons and merge sort made 29,804. See the Milestone 5 Performance Analysis.
