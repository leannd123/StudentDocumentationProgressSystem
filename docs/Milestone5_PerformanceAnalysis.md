Milestone 5 – Part 7: Performance Interpretation and Recommendation

Author: LeAnn Johnson
Data: Milestone5_SearchResults.csv, Milestone5_SortResults.csv, Milestone5_SortSummary.csv, Milestone5_PerformanceOutput.txt
Charts: Milestone5_SearchChart.png, Milestone5_SortChart.png

All numbers below come from my own run of DocumentationPerformanceExperiment. Comparison and move counts are exact and repeat on every run. Times are measured on one computer and vary from run to run.

1. Theoretical analysis
Algorithm	Best case	Average case	Worst case	Extra space	Needs
Sequential search	O(1)	O(n)	O(n)	O(1)	nothing
Binary search	O(1)	O(log n)	O(log n)	O(1)	records sorted by ID
Insertion sort	O(n) (already sorted)	O(n²)	O(n²) (reverse order)	O(1) for sorting work; O(n) including the input copy	nothing
Merge sort	O(n log n)	O(n log n)	O(n log n)	O(n)	nothing

Both sorts are stable. Binary search only works after the records are sorted by ID, so a binary search on unsorted data first pays for a sort.

2. What the experiment showed
Search (comparison counts)
Records	Sequential: beginning / middle / end / missing	Binary: beginning / middle / end / missing
100	1 / 51 / 100 / 100	6 / 6 / 7 / 7
1,000	1 / 501 / 1,000 / 1,000	9 / 9 / 10 / 10
5,000	1 / 2,501 / 5,000 / 5,000	12 / 12 / 13 / 13
Sequential search grows in a straight line with the number of records. The middle target needs about n/2 comparisons, and the end and missing targets need n.
Binary search grows by about one comparison each time the size roughly doubles (13 at 5,000 records, matching log₂ 5000 ≈ 12.3 rounded up).
Sequential search is better in one case: a target at the very beginning needs 1 comparison, while binary search needs 6 to 12.
Sort (counts)
Input at 5,000 records	Insertion comparisons	Merge comparisons	Insertion moves	Merge moves
Random	6,150,535	55,220	6,145,547	123,616
Already sorted	4,999	32,004	0	123,616
Reverse sorted	12,497,500	29,804	12,497,500	123,616
Insertion sort is quadratic on random and reverse input. From 1,000 to 2,000 random records its comparisons grew from 253,429 to 1,023,309 (about 4 times for twice the records). On reverse input it made exactly n(n − 1)/2 comparisons (12,497,500 for n = 5,000). On random input it made about n²/4 (6,250,000 predicted, 6,150,535 measured).
Insertion sort is linear on already-sorted input. It made n − 1 comparisons and no moves (4,999 for 5,000 records). This is its best case.
Merge sort does about the same amount of work on every input. Its comparisons grew about 2.2 times from 1,000 to 2,000 random records, close to n log n. Its copy count does not depend on the input order (123,616 at 5,000 records in all three cases).
Maximum recursion depth for merge sort was 8 at 100 records and 14 at 5,000 records. It grows with log n, so the call stack stays small. Insertion sort is not recursive (depth 1).
Time
Input at 5,000 records	Insertion (ms)	Merge (ms)
Random	49.771	1.358
Already sorted	0.072	0.806
Reverse sorted	105.673	0.715
The times agree with the counts. On reverse input, going from 2,000 to 5,000 records made insertion sort about 6.5 times slower (16.235 ms to 105.673 ms), close to the 6.25 times that n² predicts. Merge sort stayed under 1 ms.
On already-sorted input, insertion sort was faster than merge sort at every size. Merge sort still splits, copies and merges every record, while insertion sort only checks each record once.
At 100 random records the two sorts were close (0.108 ms and 0.087 ms). For very small collections, the choice does not matter in time.
Timing noise. Insertion sort on random data took 8.002 ms at 1,000 records but 7.146 ms at 2,000, which is the opposite of the trend. The three trials at 1,000 records were 11.23, 10.98 and 1.80 ms, so one trial was much faster than the other two. This may be caused by Java runtime optimization or other timing variability. The experiment cannot establish the exact cause. The comparison counts for the same condition are exact and grow as expected. Because of this, I trust the counts for the main conclusion and treat the times as supporting evidence.
3. Recommendation for the Student Documentation & Progress System
Sorting: use merge sort as the default for the rating view and the ID view. Its cost stays near n log n for any input order, so the application does not slow down when records arrive in a bad order. Insertion sort at 5,000 reverse-ordered records took 105.673 ms against 0.715 ms for merge sort, and the gap grows with the number of records. Insertion sort is only a reasonable choice for very small collections, or for data known to be almost sorted (this experiment tested sorted input but not almost-sorted input, so I have not measured that second case).
Searching one record: use sequential search. For a single lookup in an unsorted collection, sorting first costs far more than scanning. At 5,000 records, merge sort took 55,220 comparisons on random data, while a sequential search takes at most 5,000.
Searching many records: use binary search on a copy sorted by ID. A middle-position target saves about 2,490 comparisons per lookup at 5,000 records (2,501 against 12). Dividing the 55,220 comparisons of one merge sort by that saving gives a rough break-even of about 22 lookups before binary search is cheaper overall. This is my own estimate from comparison counts, not a measured time.
Keep the safeguards from the design. Sorting works on a copy so the stored collection and the review queue never change. Binary search runs only after requireSortedById has confirmed the order. A rating change makes a rating-sorted view out of date, so it must be sorted again.
4. Limits of the experiment
Five input sizes (100 to 5,000), one computer, one Java runtime, and three timing trials per condition.
Times include the copy that each sort makes of its input.
The inputs were random, already sorted and reverse sorted. Nearly sorted data and large numbers of equal ratings were not tested.
Search results are comparison counts only. They do not include the time to prepare the sorted array.
The collection sizes in a real classroom are probably smaller than 5,000, so in practice the differences would be smaller than in the largest test.
