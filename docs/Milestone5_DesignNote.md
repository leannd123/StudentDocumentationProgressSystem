Milestone 5 Design Note: Searching and Sorting

Purpose. Milestone 5 adds two operations to the documentation collection: find a record by documentation ID (FR-03) and list records in a chosen order (FR-04). They are kept apart from the classes that store records and run the review workflow, so the Milestone 3 and 4 classes did not change.

Structure. DocumentationSearch holds sequential and binary search. DocumentationSorter holds insertion sort and merge sort. DocumentationOrderings defines the two ordering rules: ID ascending, and rating highest first with ID breaking ties. Each operation returns a small record (DocumentationSearchResult or DocumentationSortResult) holding the answer and the work counted. Both sorts use the same comparator, so the same input always gives the same order.

Sorting works on copies. The stored collection keeps the order in which records were added, and the review queue holds the same objects. Sorting the stored data would change the collection's original order. Sorting a separate copy preserves that order and leaves the review queue unaffected. The review queue is a separate data structure, so sorting the collection would not necessarily change its FIFO order. Each sort copies the records into a new array and sorts the copy. The copy holds the same Documentation objects, not duplicates, so ratings and review status always match what is stored. The tests and the console demonstration confirm that the stored order and the queue are unchanged after sorting.

Binary search needs sorted data. Checking the order inside binarySearch would mean scanning every record, which removes the advantage of binary search. Instead the method documents its preconditions (sorted by ID, no null elements), and the caller confirms them once with requireSortedById. The application sorts a copy by ID and confirms it before each demonstration search. The experiment prepares the sorted array once per size and measures only the searches.

Ratings can change. IDs never change, but ratings can be updated, so a rating-sorted view is only correct until the next update. The application sorts again after a rating change. The console demonstration shows this by updating record 1004 and sorting again.

Choosing the algorithms. The experiment results show that merge sort stays fast on every input order, while insertion sort slows sharply on random and reverse input. For one lookup in an unsorted collection, sequential search is cheaper than sorting first. Binary search pays off when many lookups use the same sorted copy.

Error handling. Null inputs raise IllegalArgumentException. A missing ID, or an invalid ID (zero or negative), returns a not-found result instead of an exception, because a normal search can end without a match.

Limits. Only ID search and the two sort orders are supported. Searching by student name or content area is outside this milestone.
