import java.util.ArrayList;
import java.util.List;

/**
 * Helpers shared by the Milestone 10 system tests.
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class SystemTestSupport
{
    public static final Student EMMA =
        new Student(101, "Emma", 4, "Oak School", "Class A");
    public static final Student NOAH =
        new Student(102, "Noah", 5, "Oak School", "Class A");
    public static final ContentArea MATH =
        new ContentArea(1, "Mathematics", "Counting skills");

    /**
     * Creates a record for Emma or Noah.
     */
    public static Documentation record(int id, Student student,
                                       String date, int rating)
    {
        return new Documentation(id, student, MATH, date,
            "Counting", "Note " + id, rating, null);
    }

    /**
     * Creates a system with the six sample records used in the tests:
     * 1 Emma 2026-12-01 rating 7, 2 Emma 2026-12-02 rating 4,
     * 3 Noah 2026-12-02 rating 9, 4 Emma 2026-12-03 rating 4,
     * 5 Noah 2026-12-04 rating 2, 6 Emma 2026-12-03 rating 5.
     * Records are added in the order 3, 1, 5, 2, 4, 6.
     */
    public static DocumentationSystem sampleSystem()
    {
        DocumentationSystem system = new DocumentationSystem();
        fill(system);
        return system;
    }

    /**
     * Adds the six sample records to a system.
     */
    public static void fill(DocumentationSystem system)
    {
        system.addRecord(record(3, NOAH, "2026-12-02", 9));
        system.addRecord(record(1, EMMA, "2026-12-01", 7));
        system.addRecord(record(5, NOAH, "2026-12-04", 2));
        system.addRecord(record(2, EMMA, "2026-12-02", 4));
        system.addRecord(record(4, EMMA, "2026-12-03", 4));
        system.addRecord(record(6, EMMA, "2026-12-03", 5));
    }

    /**
     * Returns the documentation IDs of a list of records, in order.
     */
    public static List<Integer> ids(List<Documentation> records)
    {
        List<Integer> ids = new ArrayList<>();

        for (Documentation record : records)
        {
            ids.add(record.getDocumentationId());
        }

        return ids;
    }
}
