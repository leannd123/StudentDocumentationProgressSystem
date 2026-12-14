import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Before-and-after optimization comparison for Milestone 10.
 *
 * <p>Question: how much faster is finding a record by ID with the hash
 * index (revised version) than with a linear scan of the authoritative
 * array (baseline, the original approach before the index was added)?</p>
 *
 * <p>Both versions run on the same DocumentationCollection, built once per
 * size from the same shuffled IDs, and answer the same list of 1,000
 * queries (900 IDs that exist and 100 that do not). Before timing, the two
 * versions are checked to return the same answer for every query. Two
 * warm-up trials are discarded and seven trials are recorded. The measured
 * region is only the 1,000 lookups. Medians and ranges are reported, with
 * the speedup (baseline median divided by revised median).</p>
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class OptimizationComparisonExperiment
{
    private static final int[] SIZES = { 1000, 2500, 5000, 10000, 20000 };
    private static final int WARMUP_TRIALS = 2;
    private static final int TRIALS = 7;
    private static final int QUERIES = 1000;
    private static final int MISSES = 100;
    private static final long SEED = 10;
    private static final String RAW_FILE = "Milestone10_OptimizationResults.csv";
    private static final String SUMMARY_FILE = "Milestone10_OptimizationSummary.csv";

    private static long sink;

    /**
     * Runs the comparison and writes the results.
     *
     * @param args not used
     */
    public static void main(String[] args) throws IOException
    {
        System.out.println("Milestone 10 optimization comparison: find by ID");
        System.out.println("Baseline: linear scan of the array. Revised: hash index.");
        System.out.println("Java " + System.getProperty("java.version") + ", "
            + System.getProperty("os.name") + ", processors "
            + Runtime.getRuntime().availableProcessors() + ", seed " + SEED);
        System.out.println("Queries per trial " + QUERIES + " (" + (QUERIES - MISSES)
            + " found, " + MISSES + " not found), warm-up trials " + WARMUP_TRIALS
            + ", recorded trials " + TRIALS);

        List<String> raw = new ArrayList<>();
        raw.add("records,trial,baseline_linear_ms,revised_hash_index_ms");
        List<String> summary = new ArrayList<>();
        summary.add("records,baseline_median_ms,revised_median_ms,speedup,"
            + "baseline_range_ms,revised_range_ms");

        for (int size : SIZES)
        {
            DocumentationCollection collection = build(size);
            int[] queries = makeQueries(size);
            verify(collection, queries, size);
            System.out.println("Records " + size + ": answers match; warming up");

            for (int i = 0; i < WARMUP_TRIALS; i++)
            {
                timeBaseline(collection, queries);
                timeRevised(collection, queries);
            }

            double[] baseline = new double[TRIALS];
            double[] revised = new double[TRIALS];

            for (int t = 0; t < TRIALS; t++)
            {
                baseline[t] = timeBaseline(collection, queries);
                revised[t] = timeRevised(collection, queries);
                raw.add(size + "," + (t + 1) + "," + f(baseline[t]) + ","
                    + f(revised[t]));
            }

            double baseMedian = median(baseline);
            double revMedian = median(revised);
            summary.add(size + "," + f(baseMedian) + "," + f(revMedian) + ","
                + String.format("%.1f", baseMedian / revMedian) + ","
                + f(range(baseline)) + "," + f(range(revised)));
        }

        System.out.println();
        System.out.println("Raw results (milliseconds for " + QUERIES + " lookups)");

        for (String line : raw)
        {
            System.out.println(line);
        }

        System.out.println();
        System.out.println("Summary: median and range over " + TRIALS + " trials");

        for (String line : summary)
        {
            System.out.println(line);
        }

        System.out.println("Checksum: " + sink);
        write(RAW_FILE, raw);
        write(SUMMARY_FILE, summary);
        System.out.println("Saved " + RAW_FILE + " and " + SUMMARY_FILE);
    }

    /**
     * Builds a collection with shuffled IDs. Not timed.
     */
    private static DocumentationCollection build(int size)
    {
        Random random = new Random(SEED + size);
        List<Integer> ids = new ArrayList<>();

        for (int i = 1; i <= size; i++)
        {
            ids.add(i);
        }

        Collections.shuffle(ids, random);
        Student student = new Student(1, "Student 1", 5, "Oak School", "Class A");
        ContentArea area = new ContentArea(1, "Mathematics", "Counting");
        DocumentationCollection collection = new DocumentationCollection();

        for (int id : ids)
        {
            collection.add(new Documentation(id, student, area, "2026-01-01",
                "Counting", "Note " + id, 1 + random.nextInt(10), null));
        }

        return collection;
    }

    /**
     * The same query list is used for both versions.
     */
    private static int[] makeQueries(int size)
    {
        Random random = new Random(SEED);
        int[] queries = new int[QUERIES];

        for (int i = 0; i < QUERIES; i++)
        {
            queries[i] = i < MISSES ? size + 1 + random.nextInt(size)
                : 1 + random.nextInt(size);
        }

        return queries;
    }

    /**
     * Baseline: scan the array from the front until the ID is found.
     */
    private static Documentation linearFind(DocumentationCollection collection,
        int id)
    {
        int count = collection.size();

        for (int i = 0; i < count; i++)
        {
            Documentation record = collection.get(i);

            if (record.getDocumentationId() == id)
            {
                return record;
            }
        }

        return null;
    }

    private static void verify(DocumentationCollection collection, int[] queries,
        int size)
    {
        int found = 0;

        for (int id : queries)
        {
            Documentation a = linearFind(collection, id);
            Documentation b = collection.findById(id);

            if (a != b)
            {
                throw new IllegalStateException("Versions disagree for ID "
                    + id + " at size " + size);
            }

            if (a != null)
            {
                found++;
            }
        }

        if (found != QUERIES - MISSES)
        {
            throw new IllegalStateException("Unexpected number of hits: " + found);
        }
    }

    private static double timeBaseline(DocumentationCollection collection,
        int[] queries)
    {
        long start = System.nanoTime();

        for (int id : queries)
        {
            Documentation r = linearFind(collection, id);
            sink += r == null ? 0 : r.getDocumentationId();
        }

        return (System.nanoTime() - start) / 1_000_000.0;
    }

    private static double timeRevised(DocumentationCollection collection,
        int[] queries)
    {
        long start = System.nanoTime();

        for (int id : queries)
        {
            Documentation r = collection.findById(id);
            sink += r == null ? 0 : r.getDocumentationId();
        }

        return (System.nanoTime() - start) / 1_000_000.0;
    }

    private static String f(double value)
    {
        return String.format("%.4f", value);
    }

    private static double median(double[] values)
    {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int n = sorted.length;
        return n % 2 == 1 ? sorted[n / 2]
            : (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0;
    }

    private static double range(double[] values)
    {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length - 1] - sorted[0];
    }

    private static void write(String file, List<String> lines) throws IOException
    {
        try (PrintWriter out = new PrintWriter(new FileWriter(file)))
        {
            for (String line : lines)
            {
                out.println(line);
            }
        }
    }
}
