import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Performance experiment for Milestone 10. It measures the integrated
 * system, not one structure, with three questions:
 * (1) How does a full system validation grow with the number of records?
 * (2) How long does it take to rebuild the derived structures (the hash
 * index and ID tree, and then everything including the priority queue)?
 * (3) How long do 1,000 realistic workflows take on a system that already
 * holds N records?
 *
 * <p>Data: N records with shuffled IDs (an unbalanced tree built from IDs
 * in order would be a long chain), 100 students, one date per student
 * that moves forward, ratings 1 to 10 from a seeded random generator.
 * Follow-up chains of five records per student are built (about 0.8 N
 * links). Every fifth record is submitted to the priority queue and about
 * one record in ten to the first-in, first-out queue.</p>
 *
 * <p>One workflow = add a record, link it as a follow-up to the same
 * student's latest record, submit it for priority review, change its
 * rating, and process the next priority review.</p>
 *
 * <p>Method: the system is built before any timing. Before timing, each
 * size is checked: the system validates, the rebuild keeps the same
 * records, and a set of workflows leaves a valid system. Two warm-up
 * trials are discarded. Seven trials are recorded. In each trial the
 * system is built again, and the measured regions are validation, the two
 * rebuilds and the 1,000 workflows, in that order. Medians and ranges are
 * reported. Raw trials and the summary are saved to CSV files.</p>
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class SystemPerformanceExperiment
{
    private static final int[] SIZES = { 1000, 2500, 5000, 10000, 20000 };
    private static final int WARMUP_TRIALS = 2;
    private static final int TRIALS = 7;
    private static final int WORKFLOWS = 1000;
    private static final int STUDENTS = 100;
    private static final long SEED = 10;
    private static final String RAW_FILE = "Milestone10_SystemResults.csv";
    private static final String SUMMARY_FILE = "Milestone10_SystemSummary.csv";

    private static long sink;

    /**
     * A built system with the information the workflows need.
     */
    private static class Built
    {
        DocumentationCollection collection;
        DocumentationSystem system;
        Student[] students = new Student[STUDENTS];
        int[] lastIdOfStudent = new int[STUDENTS];
        int links;
        int priorityQueued;
    }

    /**
     * Runs the experiment and writes the results.
     *
     * @param args not used
     */
    public static void main(String[] args) throws IOException
    {
        System.out.println("Milestone 10 system experiment");
        System.out.println("Java " + System.getProperty("java.version") + ", "
            + System.getProperty("os.name") + ", processors "
            + Runtime.getRuntime().availableProcessors() + ", seed " + SEED);
        System.out.println("Warm-up trials " + WARMUP_TRIALS + ", recorded trials "
            + TRIALS + ", workflows per trial " + WORKFLOWS);

        List<String> raw = new ArrayList<>();
        raw.add("records,trial,links,priority_queue_size,validate_ms,"
            + "rebuild_index_tree_ms,rebuild_all_and_validate_ms,workflows_ms");
        List<String> summary = new ArrayList<>();
        summary.add("records,validate_median_ms,rebuild_index_tree_median_ms,"
            + "rebuild_all_and_validate_median_ms,workflows_median_ms,"
            + "validate_range_ms,rebuild_index_tree_range_ms,"
            + "rebuild_all_and_validate_range_ms,workflows_range_ms");

        for (int size : SIZES)
        {
            verify(size);
            System.out.println("Records " + size + ": verified; warming up");

            for (int i = 0; i < WARMUP_TRIALS; i++)
            {
                runTrial(size);
            }

            double[][] results = new double[4][TRIALS];

            for (int t = 0; t < TRIALS; t++)
            {
                double[] r = runTrial(size);
                Built info = lastBuilt;

                for (int m = 0; m < 4; m++)
                {
                    results[m][t] = r[m];
                }

                raw.add(size + "," + (t + 1) + "," + info.links + ","
                    + info.priorityQueued + "," + f(r[0]) + "," + f(r[1])
                    + "," + f(r[2]) + "," + f(r[3]));
            }

            summary.add(size + "," + f(median(results[0])) + ","
                + f(median(results[1])) + "," + f(median(results[2])) + ","
                + f(median(results[3])) + "," + f(range(results[0])) + ","
                + f(range(results[1])) + "," + f(range(results[2])) + ","
                + f(range(results[3])));
        }

        System.out.println();
        System.out.println("Raw results (milliseconds)");

        for (String line : raw)
        {
            System.out.println(line);
        }

        System.out.println();
        System.out.println("Summary: median and range over " + TRIALS + " trials (milliseconds)");

        for (String line : summary)
        {
            System.out.println(line);
        }

        System.out.println("Checksum: " + sink);
        write(RAW_FILE, raw);
        write(SUMMARY_FILE, summary);
        System.out.println("Saved " + RAW_FILE + " and " + SUMMARY_FILE);
    }

    private static Built lastBuilt;

    /**
     * Builds the system for a size. Not timed.
     */
    private static Built build(int size)
    {
        Random random = new Random(SEED + size);
        List<Integer> ids = new ArrayList<>();

        for (int i = 1; i <= size; i++)
        {
            ids.add(i);
        }

        Collections.shuffle(ids, random);

        Built built = new Built();
        built.collection = new DocumentationCollection();
        built.system = new DocumentationSystem(built.collection);
        ContentArea area = new ContentArea(1, "Mathematics", "Counting");

        for (int s = 0; s < STUDENTS; s++)
        {
            built.students[s] = new Student(s + 1, "Student " + (s + 1), 5,
                "Oak School", "Class A");
        }

        LocalDate start = LocalDate.of(2026, 1, 1);

        for (int k = 0; k < size; k++)
        {
            int student = k % STUDENTS;
            Documentation record = new Documentation(ids.get(k),
                built.students[student], area,
                start.plusDays(k / STUDENTS).toString(), "Counting",
                "Note " + k, 1 + random.nextInt(10), null);

            built.system.addRecord(record);

            if (k >= STUDENTS && (k / STUDENTS) % 5 != 0)
            {
                built.system.addFollowUp(ids.get(k - STUDENTS), ids.get(k));
                built.links++;
            }

            built.lastIdOfStudent[student] = ids.get(k);
        }

        for (int k = 0; k < size; k++)
        {
            if (k % 5 == 0)
            {
                built.system.submitForPriorityReview(ids.get(k));
                built.priorityQueued++;
            }
            else if (k % 10 == 1)
            {
                built.system.submitForReview(ids.get(k));
            }
        }

        return built;
    }

    /**
     * Runs WORKFLOWS workflows on a built system.
     */
    private static void runWorkflows(Built built, int size, Random random)
    {
        LocalDate day = LocalDate.of(2027, 1, 1);
        ContentArea area = new ContentArea(1, "Mathematics", "Counting");

        for (int w = 0; w < WORKFLOWS; w++)
        {
            int student = w % STUDENTS;
            int id = size + 1 + w;
            Documentation record = new Documentation(id,
                built.students[student], area, day.plusDays(w).toString(),
                "Counting", "Workflow " + w, 1 + random.nextInt(10), null);

            built.system.addRecord(record);
            built.system.addFollowUp(built.lastIdOfStudent[student], id);
            built.lastIdOfStudent[student] = id;
            built.system.submitForPriorityReview(id);
            built.system.updateRating(id, 1 + random.nextInt(10));
            sink += built.system.processNextPriorityReview().getDocumentationId();
        }
    }

    /**
     * Checks one size before any timing.
     */
    private static void verify(int size)
    {
        Built built = build(size);
        ValidationReport report = built.system.validate();

        if (!report.isValid() || built.system.recordCount() != size)
        {
            throw new IllegalStateException("Built system is not valid at "
                + size + ": " + report);
        }

        List<Integer> before = new ArrayList<>();

        for (Documentation record : built.system.recordsInIdOrder())
        {
            before.add(record.getDocumentationId());
        }

        ValidationReport rebuilt = built.system.rebuildDerivedStructures();
        List<Integer> after = new ArrayList<>();

        for (Documentation record : built.system.recordsInIdOrder())
        {
            after.add(record.getDocumentationId());
        }

        if (!rebuilt.isValid() || !before.equals(after)
            || before.size() != size)
        {
            throw new IllegalStateException("Rebuild changed the system at "
                + size + ": " + rebuilt);
        }

        runWorkflows(built, size, new Random(SEED));
        ValidationReport finalReport = built.system.validate();

        if (!finalReport.isValid() || built.system.recordCount() != size + WORKFLOWS)
        {
            throw new IllegalStateException("Workflows left an invalid system at "
                + size + ": " + finalReport);
        }
    }

    /**
     * One trial. Returns validate, rebuild index and tree, rebuild all and
     * validate, and 1,000 workflows, all in milliseconds.
     */
    private static double[] runTrial(int size)
    {
        Built built = build(size);
        lastBuilt = built;
        double[] r = new double[4];

        long start = System.nanoTime();
        ValidationReport report = built.system.validate();
        r[0] = ms(System.nanoTime() - start);
        sink += report.issues().size();

        start = System.nanoTime();
        built.collection.rebuildDerivedStructures();
        r[1] = ms(System.nanoTime() - start);

        start = System.nanoTime();
        report = built.system.rebuildDerivedStructures();
        r[2] = ms(System.nanoTime() - start);
        sink += report.issues().size();

        Random random = new Random(SEED);
        start = System.nanoTime();
        runWorkflows(built, size, random);
        r[3] = ms(System.nanoTime() - start);
        return r;
    }

    private static double ms(long nanos)
    {
        return nanos / 1_000_000.0;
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
