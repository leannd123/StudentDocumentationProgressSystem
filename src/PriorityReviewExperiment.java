import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Performance experiment for Milestone 8. It compares the binary heap with an
 * unsorted list that finds the highest-priority entry by scanning.
 *
 * <p>Both structures receive the same entries and use the same priority rule
 * ({@link ReviewEntry#PRIORITY_ORDER}). For every size and trial the program
 * measures three things separately with System.nanoTime(): inserting all
 * entries, inspecting the next entry (repeated PEEK_REPEATS times), and
 * removing all entries in priority order. It checks that both structures
 * produce the same removal order, prints the results as CSV, and saves the
 * CSV to a file.</p>
 *
 * <p>A checksum is used to reduce the risk of the JVM optimizing away the
 * measured operations. A checksum does not guarantee that all JVM
 * optimizations are prevented.</p>
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public class PriorityReviewExperiment
{
    private static final int[] SIZES = { 100, 500, 1000, 2000, 5000 };
    private static final int TRIALS = 3;
    private static final int PEEK_REPEATS = 1000;
    private static final long SEED = 8;
    private static final String OUTPUT_FILE = "priority_review_results.csv";

    /**
     * Runs the experiment and writes the results.
     *
     * @param args not used
     */
    public static void main(String[] args)
    {
        Student student = new Student(101, "Emma", 4, "Oak School", "Class A");
        ContentArea area = new ContentArea(1, "Mathematics", "Counting skills");
        Random random = new Random(SEED);

        // Warm-up run so that the first measured trial is not the first
        // time the JVM runs this code. Its results are discarded.
        runTrial(createEntries(500, student, area, random));

        List<String> lines = new ArrayList<>();
        lines.add("structure,size,trial,insert_ns,peek_total_ns,"
            + "peek_repeats,remove_all_ns,total_ns,checksum,same_order");

        for (int size : SIZES)
        {
            for (int trial = 1; trial <= TRIALS; trial++)
            {
                // Records are generated before any timer starts.
                List<ReviewEntry> entries =
                    createEntries(size, student, area, random);

                long[] heapResult = new long[4];
                long[] listResult = new long[4];
                List<Integer> heapOrder = new ArrayList<>();
                List<Integer> listOrder = new ArrayList<>();

                measureHeap(entries, heapResult, heapOrder);
                measureList(entries, listResult, listOrder);

                boolean same = heapOrder.equals(listOrder);

                lines.add(csvLine("heap", size, trial, heapResult, same));
                lines.add(csvLine("unsorted_list", size, trial,
                    listResult, same));
            }
        }

        for (String line : lines)
        {
            System.out.println(line);
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(OUTPUT_FILE)))
        {
            for (String line : lines)
            {
                out.println(line);
            }

            System.out.println("\nSaved to " + OUTPUT_FILE);
        }
        catch (IOException e)
        {
            System.out.println("Could not save the CSV file: " + e.getMessage());
        }
    }

    // Builds entries with ratings 1 to 10 and submission numbers 1 to size.
    private static List<ReviewEntry> createEntries(int size, Student student,
        ContentArea area, Random random)
    {
        List<ReviewEntry> entries = new ArrayList<>();

        for (int i = 1; i <= size; i++)
        {
            int rating = 1 + random.nextInt(10);
            Documentation record = new Documentation(i, student, area,
                "2026-12-01", "Counting", "Experiment record", rating, null);

            entries.add(new ReviewEntry(record, rating, i));
        }

        return entries;
    }

    // result: 0 insert, 1 peek total, 2 remove all, 3 checksum
    private static void measureHeap(List<ReviewEntry> entries, long[] result,
        List<Integer> order)
    {
        BinaryHeap<ReviewEntry> heap =
            new BinaryHeap<>(ReviewEntry.PRIORITY_ORDER);
        long checksum = 0;

        long start = System.nanoTime();

        for (ReviewEntry entry : entries)
        {
            heap.add(entry);
        }

        result[0] = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < PEEK_REPEATS; i++)
        {
            checksum += heap.peek().record().getDocumentationId();
        }

        result[1] = System.nanoTime() - start;

        start = System.nanoTime();

        while (!heap.isEmpty())
        {
            ReviewEntry next = heap.removeRoot();
            checksum += next.record().getDocumentationId();
            order.add(next.record().getDocumentationId());
        }

        result[2] = System.nanoTime() - start;
        result[3] = checksum;
    }

    private static void measureList(List<ReviewEntry> entries, long[] result,
        List<Integer> order)
    {
        List<ReviewEntry> list = new ArrayList<>();
        long checksum = 0;

        long start = System.nanoTime();

        for (ReviewEntry entry : entries)
        {
            list.add(entry);
        }

        result[0] = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < PEEK_REPEATS; i++)
        {
            checksum += list.get(indexOfNext(list)).record()
                .getDocumentationId();
        }

        result[1] = System.nanoTime() - start;

        start = System.nanoTime();

        while (!list.isEmpty())
        {
            int index = indexOfNext(list);
            ReviewEntry next = list.get(index);

            // Move the last entry into the gap so removal does not also
            // shift the whole list. The scan is still linear.
            ReviewEntry last = list.remove(list.size() - 1);

            if (index < list.size())
            {
                list.set(index, last);
            }

            checksum += next.record().getDocumentationId();
            order.add(next.record().getDocumentationId());
        }

        result[2] = System.nanoTime() - start;
        result[3] = checksum;
    }

    // Linear scan for the entry with the highest priority.
    private static int indexOfNext(List<ReviewEntry> list)
    {
        int best = 0;

        for (int i = 1; i < list.size(); i++)
        {
            if (ReviewEntry.PRIORITY_ORDER.compare(list.get(i),
                list.get(best)) < 0)
            {
                best = i;
            }
        }

        return best;
    }

    // Warm-up: runs both structures once and discards the results.
    private static void runTrial(List<ReviewEntry> entries)
    {
        measureHeap(entries, new long[4], new ArrayList<>());
        measureList(entries, new long[4], new ArrayList<>());
    }

    private static String csvLine(String structure, int size, int trial,
        long[] r, boolean same)
    {
        return structure + "," + size + "," + trial + "," + r[0] + ","
            + r[1] + "," + PEEK_REPEATS + "," + r[2] + ","
            + (r[0] + r[1] + r[2]) + "," + r[3] + "," + same;
    }
}
