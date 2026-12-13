import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Performance experiment for Milestone 5. Compares sequential search with
 * binary search, and insertion sort with merge sort, on documentation
 * records. Run main to produce the results; nothing else prints.
 *
 * <p>Search experiment: five input sizes, four target conditions (near the
 * beginning, near the middle, near the end, missing). Records are stored in
 * the order they were added, which is increasing ID order, so a target at the
 * beginning, middle or end is in the same position for both algorithms. Only
 * comparison counts are recorded. A count does not change from run to run,
 * so one run per condition is enough. For each size, the sorted array that
 * binary search needs is prepared once, and its order is confirmed once.
 * Every search result is checked against the record that is expected (or
 * against not found) before its count is recorded.</p>
 *
 * <p>Sort experiment: five input sizes, three input types (random, already
 * sorted, reverse sorted), three trials per condition. Both algorithms sort
 * the same source records. Each sorted result is verified before it is
 * recorded. Comparisons, moves (shifts for insertion sort, copies for merge
 * sort), maximum recursion depth and elapsed time are recorded.</p>
 *
 * <p>Data generation, verification and printing are outside the timed region.
 * The timed region is one call to the sort method, which includes the copy
 * of the input that the method makes. Elapsed time is measured with
 * System.nanoTime() and recorded in nanoseconds. Every algorithm is run a few
 * times before measuring (warm-up).</p>
 *
 * <p>Results are written to Milestone5_SearchResults.csv,
 * Milestone5_SortResults.csv and Milestone5_SortSummary.csv in the folder the
 * program is run from.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DocumentationPerformanceExperiment
{
    private static final int[] SIZES = { 100, 500, 1_000, 2_000, 5_000 };
    private static final int TRIALS = 3;
    private static final long SEED = 223L;
    private static final Comparator<Documentation> ORDER =
        DocumentationOrderings.BY_RATING_THEN_ID;

    private enum InputType
    {
        RANDOM,
        SORTED,
        REVERSE_SORTED
    }

    private interface Sorter
    {
        DocumentationSortResult sort(Documentation[] records,
                                     Comparator<Documentation> comparator);
    }

    private record Algorithm(String name, Sorter sorter)
    {
    }

    private static final Student STUDENT =
        new Student(101, "Emma", 4, "Oak School", "Class A");
    private static final ContentArea CONTENT_AREA =
        new ContentArea(1, "Mathematics", "Counting skills");

    private DocumentationPerformanceExperiment()
    {
    }

    public static void main(String[] args) throws IOException
    {
        runSearchExperiment();
        runSortExperiment();
    }

    // ------------------------------------------------------------------
    // Search experiment
    // ------------------------------------------------------------------

    private static void runSearchExperiment() throws IOException
    {
        System.out.println("=== Search experiment (comparison counts) ===");
        System.out.printf("%-12s %-10s %9s %12s%n",
            "algorithm", "target", "size", "comparisons");

        try (PrintWriter out = new PrintWriter(
                new FileWriter("Milestone5_SearchResults.csv")))
        {
            out.println("algorithm,targetPosition,inputSize,comparisons");

            for (int size : SIZES)
            {
                // Stored in the order added: increasing ID, as in the application.
                Documentation[] stored = DocumentationSorter.mergeSort(
                    createRecords(size), DocumentationOrderings.BY_ID).sorted();
                DocumentationCollection collection = new DocumentationCollection();

                for (Documentation record : stored)
                {
                    collection.add(record);
                }

                // Prepared once per size, outside the measurement.
                Documentation[] sortedById = DocumentationSorter.mergeSort(
                    stored, DocumentationOrderings.BY_ID).sorted();
                DocumentationSearch.requireSortedById(sortedById);

                String[] positions = { "beginning", "middle", "end", "missing" };
                Documentation[] expected = {
                    stored[0], stored[size / 2], stored[size - 1],
                    null                          // IDs are 1..size, so absent
                };
                int[] ids = {
                    stored[0].getDocumentationId(),
                    stored[size / 2].getDocumentationId(),
                    stored[size - 1].getDocumentationId(),
                    size + 1
                };

                for (int i = 0; i < positions.length; i++)
                {
                    DocumentationSearchResult sequential =
                        DocumentationSearch.sequentialSearch(collection, ids[i]);
                    DocumentationSearchResult binary =
                        DocumentationSearch.binarySearch(sortedById, ids[i]);

                    // Verify before recording.
                    verifySearch(sequential, expected[i], "sequential", positions[i]);
                    verifySearch(binary, expected[i], "binary", positions[i]);

                    record(out, "sequential", positions[i], size, sequential);
                    record(out, "binary", positions[i], size, binary);
                }
            }
        }

        System.out.println();
    }

    /** Checks a search found the expected record, or nothing if none is expected. */
    private static void verifySearch(DocumentationSearchResult result,
                                     Documentation expected,
                                     String algorithm, String position)
    {
        if (result.match() != expected)
        {
            throw new IllegalStateException(algorithm + " search gave the "
                + "wrong result for the " + position + " target");
        }
    }

    private static void record(PrintWriter out, String algorithm,
                               String position, int size,
                               DocumentationSearchResult result)
    {
        out.println(algorithm + "," + position + "," + size + ","
            + result.comparisons());
        System.out.printf("%-12s %-10s %9d %12d%n",
            algorithm, position, size, result.comparisons());
    }

    // ------------------------------------------------------------------
    // Sort experiment
    // ------------------------------------------------------------------

    private static void runSortExperiment() throws IOException
    {
        List<Algorithm> algorithms = List.of(
            new Algorithm("insertion", DocumentationSorter::insertionSort),
            new Algorithm("merge", DocumentationSorter::mergeSort));

        warmUp(algorithms);

        System.out.println("=== Sort experiment (averages over "
            + TRIALS + " trials) ===");
        System.out.printf("%-10s %-15s %6s %14s %12s %6s %12s%n",
            "algorithm", "input", "size", "comparisons", "moves", "depth",
            "avgMs");

        try (PrintWriter raw = new PrintWriter(
                 new FileWriter("Milestone5_SortResults.csv"));
             PrintWriter summary = new PrintWriter(
                 new FileWriter("Milestone5_SortSummary.csv")))
        {
            raw.println("algorithm,inputType,inputSize,trial,comparisons,"
                + "moves,maximumDepth,elapsedNanoseconds");
            summary.println("algorithm,inputType,inputSize,trial1Ns,trial2Ns,"
                + "trial3Ns,averageNs,comparisons,moves,maximumDepth");

            for (InputType type : InputType.values())
            {
                for (int size : SIZES)
                {
                    // One source dataset per condition, shared by both algorithms.
                    Documentation[] source = createInput(type, size);

                    for (Algorithm algorithm : algorithms)
                    {
                        runCondition(raw, summary, algorithm, type, size, source);
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Raw results: Milestone5_SortResults.csv and "
            + "Milestone5_SearchResults.csv");
        System.out.println("Averages: Milestone5_SortSummary.csv");
    }

    private static void runCondition(PrintWriter raw, PrintWriter summary,
                                     Algorithm algorithm, InputType type,
                                     int size, Documentation[] source)
    {
        long[] elapsed = new long[TRIALS];
        long comparisons = 0;
        long moves = 0;
        int depth = 0;

        for (int trial = 1; trial <= TRIALS; trial++)
        {
            long start = System.nanoTime();
            DocumentationSortResult result =
                algorithm.sorter().sort(source, ORDER);
            long end = System.nanoTime();

            verifySorted(source, result.sorted());   // outside the timed region

            elapsed[trial - 1] = end - start;
            comparisons = result.comparisons();      // same every trial
            moves = result.moves();
            depth = result.maximumDepth();

            raw.println(algorithm.name() + "," + type + "," + size + ","
                + trial + "," + comparisons + "," + moves + ","
                + depth + "," + elapsed[trial - 1]);
        }

        long average = (elapsed[0] + elapsed[1] + elapsed[2]) / TRIALS;

        summary.println(algorithm.name() + "," + type + "," + size + ","
            + elapsed[0] + "," + elapsed[1] + "," + elapsed[2] + ","
            + average + "," + comparisons + "," + moves + "," + depth);

        System.out.printf("%-10s %-15s %6d %14d %12d %6d %12.3f%n",
            algorithm.name(), type, size, comparisons, moves, depth,
            average / 1_000_000.0);
    }

    /** Runs each sort a few times first so start-up cost is not measured. */
    private static void warmUp(List<Algorithm> algorithms)
    {
        Documentation[] source = createRecords(1_000);

        for (int round = 0; round < 3; round++)
        {
            for (Algorithm algorithm : algorithms)
            {
                algorithm.sorter().sort(source, ORDER);
            }
        }
    }

    // ------------------------------------------------------------------
    // Data creation and verification
    // ------------------------------------------------------------------

    /** Records with unique IDs 1..size in random order, ratings 1 to 10. */
    private static Documentation[] createRecords(int size)
    {
        Random random = new Random(SEED + size);
        int[] ids = new int[size];

        for (int i = 0; i < size; i++)
        {
            ids[i] = i + 1;
        }

        for (int i = size - 1; i > 0; i--)
        {
            int j = random.nextInt(i + 1);
            int temporary = ids[i];
            ids[i] = ids[j];
            ids[j] = temporary;
        }

        Documentation[] records = new Documentation[size];

        for (int i = 0; i < size; i++)
        {
            records[i] = new Documentation(ids[i], STUDENT, CONTENT_AREA,
                "2026-11-29", "Counting", "Counted objects",
                1 + random.nextInt(10), null);
        }

        return records;
    }

    private static Documentation[] createInput(InputType type, int size)
    {
        Documentation[] records = createRecords(size);

        if (type == InputType.RANDOM)
        {
            return records;
        }

        Documentation[] sorted =
            DocumentationSorter.mergeSort(records, ORDER).sorted();

        if (type == InputType.SORTED)
        {
            return sorted;
        }

        Documentation[] reversed = new Documentation[size];

        for (int i = 0; i < size; i++)
        {
            reversed[i] = sorted[size - 1 - i];
        }

        return reversed;
    }

    /** Checks the order, the length, and that no record was lost or repeated. */
    private static void verifySorted(Documentation[] source,
                                     Documentation[] sorted)
    {
        if (sorted.length != source.length)
        {
            throw new IllegalStateException("record count changed");
        }

        boolean[] seen = new boolean[source.length + 1];

        for (int i = 0; i < sorted.length; i++)
        {
            int id = sorted[i].getDocumentationId();

            if (seen[id])
            {
                throw new IllegalStateException("record repeated");
            }

            seen[id] = true;

            if (i > 0 && ORDER.compare(sorted[i - 1], sorted[i]) > 0)
            {
                throw new IllegalStateException("records are not in order");
            }
        }
    }
}
