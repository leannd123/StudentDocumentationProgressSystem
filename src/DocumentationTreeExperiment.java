import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Random;

/**
 * Performance experiment for Milestone 7. Shows how insertion order changes
 * the shape of the DocumentationTree and what that does to search. Run main
 * to produce the results.
 *
 * <p>Input generation: for each size n, the same n records are created with
 * the even IDs 2, 4, ..., 2n. They are inserted into a new tree in three
 * orders: ascending (2, 4, ... 2n), descending (2n, ... 4, 2) and random (the
 * same IDs shuffled with a Fisher-Yates shuffle from a java.util.Random seeded
 * with {@code SEED}, so every run builds the same tree). Because the data and
 * the targets are identical, only the insertion order differs.</p>
 *
 * <p>Design: five input sizes and four search conditions, with the same
 * target IDs in all three orders. Three conditions are successful searches
 * (the smallest ID, the middle ID and the largest ID) and one is an
 * unsuccessful search for an odd ID near the middle, which is inside the
 * range of stored IDs but never stored. Every result is checked against the
 * expected record (or against not found) before it is recorded, and each
 * tree is checked for valid ordering and size.</p>
 *
 * <p>Three quantities are recorded for each row. The tree height is recorded
 * for each search condition (it is the same for every condition of one
 * tree). The number of nodes examined by the search is counted once
 * because it does not change from run to run. Elapsed time is measured over
 * three trials; each trial times {@code REPETITIONS} searches and records
 * the average nanoseconds per search, because one search is too short to
 * time reliably. Each search is run before measuring (warm-up). Building the
 * trees, checking results and printing are outside the timed region. A
 * checksum is used to reduce the risk of the JVM optimizing away the
 * measured operations. A checksum does not guarantee that all JVM
 * optimizations are prevented.</p>
 *
 * <p>Results are written to Milestone7_TreeResults.csv in the folder the
 * program is run from.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public final class DocumentationTreeExperiment
{
    private static final int[] SIZES = { 100, 500, 1_000, 2_000, 5_000 };
    private static final String[] ORDERS =
        { "ascending", "descending", "random" };
    private static final String[] CONDITIONS =
        { "smallest", "middle", "largest", "missing" };
    private static final int TRIALS = 3;
    private static final int REPETITIONS = 10_000;
    private static final int WARM_UP = 2_000;
    private static final long SEED = 42L;

    private static final Student STUDENT =
        new Student(101, "Emma", 4, "Oak School", "Class A");
    private static final ContentArea CONTENT_AREA =
        new ContentArea(1, "Mathematics", "Counting skills");

    /** Written to by every timed search so the work cannot be optimized away. */
    private static long sink;

    private DocumentationTreeExperiment()
    {
    }

    /**
     * Runs the experiment and writes the CSV file.
     *
     * @param args not used
     * @throws IOException if the results file cannot be written
     */
    public static void main(String[] args) throws IOException
    {
        System.out.println("=== Tree shape experiment: ascending, "
            + "descending and random insertion ===");
        System.out.printf("%-11s %6s %7s %-9s %8s %14s%n",
            "order", "size", "height", "condition", "examined",
            "avg ns/search");

        try (PrintWriter results = new PrintWriter(
                 new FileWriter("Milestone7_TreeResults.csv")))
        {
            results.println("inputOrder,inputSize,treeHeight,"
                + "searchCondition,targetId,nodesExamined,"
                + "trial1Ns,trial2Ns,trial3Ns,averageNs");

            for (int size : SIZES)
            {
                // Records are created once per size, outside every timed region.
                Documentation[] byId = createRecords(size);
                int[] targets = {
                    byId[0].getDocumentationId(),
                    byId[size / 2].getDocumentationId(),
                    byId[size - 1].getDocumentationId(),
                    byId[size / 2].getDocumentationId() + 1   // odd, absent
                };
                Documentation[] expected =
                    { byId[0], byId[size / 2], byId[size - 1], null };

                for (String order : ORDERS)
                {
                    DocumentationTree tree = buildTree(byId, order);

                    if (tree.size() != size || !tree.isValidBst()
                        || !tree.hasValidSize())
                    {
                        throw new IllegalStateException("The " + order
                            + " tree of size " + size + " is not valid");
                    }

                    for (int c = 0; c < CONDITIONS.length; c++)
                    {
                        measure(tree, order, size, CONDITIONS[c], targets[c],
                            expected[c], results);
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Checksum (keeps the timed work from being "
            + "removed): " + sink);
    }

    private static void measure(DocumentationTree tree, String order,
                                int size, String condition, int targetId,
                                Documentation expected, PrintWriter out)
    {
        // One verified search gives the node count and checks correctness.
        if (tree.find(targetId) != expected)
        {
            throw new IllegalStateException("The " + order + " tree gave "
                + "the wrong result for the " + condition
                + " condition at size " + size);
        }

        int examined = tree.nodesExamined(targetId);

        for (int i = 0; i < WARM_UP; i++)
        {
            sink += idOf(tree.find(targetId));
        }

        double[] trialNs = new double[TRIALS];
        double total = 0.0;

        for (int trial = 0; trial < TRIALS; trial++)
        {
            long start = System.nanoTime();

            for (int i = 0; i < REPETITIONS; i++)
            {
                sink += idOf(tree.find(targetId));
            }

            long elapsed = System.nanoTime() - start;
            trialNs[trial] = (double) elapsed / REPETITIONS;
            total += trialNs[trial];
        }

        double average = total / TRIALS;
        int height = tree.height();

        out.printf(Locale.ROOT, "%s,%d,%d,%s,%d,%d,%.2f,%.2f,%.2f,%.2f%n",
            order, size, height, condition, targetId, examined,
            trialNs[0], trialNs[1], trialNs[2], average);
        System.out.printf(Locale.ROOT, "%-11s %6d %7d %-9s %8d %14.2f%n",
            order, size, height, condition, examined, average);
    }

    private static int idOf(Documentation record)
    {
        if (record == null)
        {
            return -1;
        }

        return record.getDocumentationId();
    }

    /** Inserts the records into a new tree in the requested order. */
    private static DocumentationTree buildTree(Documentation[] byId,
                                               String order)
    {
        int size = byId.length;
        int[] positions = new int[size];

        for (int i = 0; i < size; i++)
        {
            positions[i] = i;
        }

        if (order.equals("descending"))
        {
            for (int i = 0; i < size; i++)
            {
                positions[i] = size - 1 - i;
            }
        }
        else if (order.equals("random"))
        {
            Random random = new Random(SEED);

            for (int i = size - 1; i > 0; i--)
            {
                int j = random.nextInt(i + 1);
                int swap = positions[i];
                positions[i] = positions[j];
                positions[j] = swap;
            }
        }

        DocumentationTree tree = new DocumentationTree();

        for (int position : positions)
        {
            tree.add(byId[position]);
        }

        return tree;
    }

    /** Creates records with the even IDs 2, 4, ..., 2 * size. */
    private static Documentation[] createRecords(int size)
    {
        Documentation[] records = new Documentation[size];

        for (int i = 0; i < size; i++)
        {
            records[i] = new Documentation(2 * (i + 1), STUDENT, CONTENT_AREA,
                "2026-12-01", "Counting", "Counted objects", 1 + i % 10, null);
        }

        return records;
    }
}
