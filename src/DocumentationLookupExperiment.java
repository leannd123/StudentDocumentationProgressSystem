import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

/**
 * Performance experiment for Milestone 6. Compares sequential search of the
 * stored collection with lookup through the hash index, for the same IDs in
 * the same collection. Run main to produce the results.
 *
 * <p>Design: five input sizes; four lookup conditions (ID at the beginning,
 * middle and end of the stored order, and a missing ID). Both methods look
 * up exactly the same IDs in exactly the same collection. Every result is
 * checked against the record that is expected (or against not found) before
 * anything is recorded.</p>
 *
 * <p>Two quantities are recorded. Comparisons are counted once per condition
 * because they do not change from run to run: the sequential method counts
 * records examined, and the hash index counts equals checks inside the
 * ID's bucket (0 when the bucket is empty). Elapsed time is measured over
 * three trials per condition. Each trial times {@code REPETITIONS} lookups
 * and records the average nanoseconds per lookup, because one lookup is too
 * short to time reliably. Each method is run before measuring (warm-up).</p>
 *
 * <p>Both timed methods return a result object that includes the comparison
 * count, so they do the same kind of work. Collection building, verification
 * and printing are outside the timed region. IDs are 1 to n, so the Integer
 * hash codes are consecutive; this spreads keys evenly and is the favourable
 * case for hashing. The table statistics below show how evenly.</p>
 *
 * <p>Results are written to Milestone6_RetrievalResults.csv and
 * Milestone6_TableStats.csv in the folder the program is run from.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DocumentationLookupExperiment
{
    private static final int[] SIZES = { 100, 500, 1_000, 2_000, 5_000 };
    private static final String[] CONDITIONS =
        { "beginning", "middle", "end", "missing" };
    private static final int TRIALS = 3;
    private static final int REPETITIONS = 10_000;
    private static final int WARM_UP = 2_000;

    private static final Student STUDENT =
        new Student(101, "Emma", 4, "Oak School", "Class A");
    private static final ContentArea CONTENT_AREA =
        new ContentArea(1, "Mathematics", "Counting skills");

    /** A lookup method under test. */
    private interface Lookup
    {
        DocumentationSearchResult find(DocumentationCollection collection, int id);
    }

    /** Written to by every timed lookup so the work cannot be optimized away. */
    private static long sink;

    private DocumentationLookupExperiment()
    {
    }

    /**
     * Runs the experiment and writes the CSV files.
     *
     * @param args not used
     * @throws IOException if a results file cannot be written
     */
    public static void main(String[] args) throws IOException
    {
        Lookup sequential = DocumentationSearch::sequentialSearch;
        Lookup hashIndex = DocumentationCollection::lookupById;

        System.out.println("=== Retrieval experiment: sequential search "
            + "vs hash index ===");
        System.out.printf("%-11s %-10s %7s %12s %12s%n",
            "method", "condition", "size", "comparisons", "avg ns/lookup");

        try (PrintWriter results = new PrintWriter(
                 new FileWriter("Milestone6_RetrievalResults.csv"));
             PrintWriter stats = new PrintWriter(
                 new FileWriter("Milestone6_TableStats.csv")))
        {
            results.println("method,condition,inputSize,comparisons,"
                + "trial1Ns,trial2Ns,trial3Ns,averageNs");
            stats.println("inputSize,capacity,loadFactor,resizes,"
                + "usedBuckets,collisions,maxChain");

            for (int size : SIZES)
            {
                // Built once per size, outside every timed region.
                Documentation[] stored = createRecords(size);
                DocumentationCollection collection = new DocumentationCollection();

                for (Documentation record : stored)
                {
                    collection.add(record);
                }

                recordTableStats(stats, collection.indexStatistics());

                int[] ids = {
                    stored[0].getDocumentationId(),
                    stored[size / 2].getDocumentationId(),
                    stored[size - 1].getDocumentationId(),
                    size + 1                     // IDs are 1..size, so absent
                };
                Documentation[] expected =
                    { stored[0], stored[size / 2], stored[size - 1], null };

                for (int c = 0; c < CONDITIONS.length; c++)
                {
                    measure("sequential", sequential, collection, ids[c],
                        expected[c], CONDITIONS[c], size, results);
                    measure("hash", hashIndex, collection, ids[c],
                        expected[c], CONDITIONS[c], size, results);
                }
            }
        }

        System.out.println();
        System.out.println("Checksum (keeps the timed work from being "
            + "removed): " + sink);
    }

    private static void measure(String method, Lookup lookup,
                                DocumentationCollection collection, int id,
                                Documentation expected, String condition,
                                int size, PrintWriter out)
    {
        // One verified lookup gives the comparison count and checks correctness.
        DocumentationSearchResult once = lookup.find(collection, id);

        if (once.match() != expected)
        {
            throw new IllegalStateException(method + " lookup gave the wrong "
                + "result for the " + condition + " condition at size " + size);
        }

        for (int i = 0; i < WARM_UP; i++)
        {
            sink += lookup.find(collection, id).comparisons();
        }

        double[] trialNs = new double[TRIALS];
        double total = 0.0;

        for (int trial = 0; trial < TRIALS; trial++)
        {
            long start = System.nanoTime();

            for (int i = 0; i < REPETITIONS; i++)
            {
                sink += lookup.find(collection, id).comparisons();
            }

            long elapsed = System.nanoTime() - start;
            trialNs[trial] = (double) elapsed / REPETITIONS;
            total += trialNs[trial];
        }

        double average = total / TRIALS;

        out.printf(Locale.ROOT, "%s,%s,%d,%d,%.2f,%.2f,%.2f,%.2f%n",
            method, condition, size, once.comparisons(),
            trialNs[0], trialNs[1], trialNs[2], average);
        System.out.printf(Locale.ROOT, "%-11s %-10s %7d %12d %12.2f%n",
            method, condition, size, once.comparisons(), average);
    }

    private static void recordTableStats(PrintWriter out,
                                         DocumentationIndexStatistics s)
    {
        out.printf(Locale.ROOT, "%d,%d,%.4f,%d,%d,%d,%d%n",
            s.size(), s.capacity(), s.loadFactor(), s.resizeCount(),
            s.usedBuckets(), s.collisionCount(), s.maximumChainLength());
        System.out.printf(Locale.ROOT,
            "  table at %d records: capacity %d, load %.2f, resizes %d, "
            + "collisions %d, longest chain %d%n",
            s.size(), s.capacity(), s.loadFactor(), s.resizeCount(),
            s.collisionCount(), s.maximumChainLength());
    }

    /** Creates records with IDs 1 to size, in increasing ID order. */
    private static Documentation[] createRecords(int size)
    {
        Documentation[] records = new Documentation[size];

        for (int i = 0; i < size; i++)
        {
            records[i] = new Documentation(i + 1, STUDENT, CONTENT_AREA,
                "2026-12-01", "Counting", "Counted objects", 1 + i % 10, null);
        }

        return records;
    }
}
