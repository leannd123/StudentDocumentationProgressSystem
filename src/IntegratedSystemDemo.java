import java.util.ArrayList;
import java.util.List;

/**
 * Demonstration of the final integrated system (Milestone 10). It runs the
 * main workflows through DocumentationSystem, shows a rejected operation,
 * validates the system, introduces one defect on purpose, shows the
 * validator's report and repairs the system.
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class IntegratedSystemDemo
{
    /**
     * Runs the demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args)
    {
        Student emma = new Student(101, "Emma", 4, "Oak School", "Class A");
        Student noah = new Student(102, "Noah", 5, "Oak School", "Class A");
        ContentArea math = new ContentArea(1, "Mathematics", "Counting skills");

        DocumentationCollection collection = new DocumentationCollection();
        DocumentationSystem system = new DocumentationSystem(collection);

        System.out.println("=== Student Documentation & Progress System: integrated demo ===");
        System.out.println();
        System.out.println("1. Add six records (IDs added out of order)");
        system.addRecord(new Documentation(3, noah, math, "2026-12-02", "Counting", "Note 3", 9, null));
        system.addRecord(new Documentation(1, emma, math, "2026-12-01", "Counting", "Note 1", 7, null));
        system.addRecord(new Documentation(5, noah, math, "2026-12-04", "Counting", "Note 5", 2, null));
        system.addRecord(new Documentation(2, emma, math, "2026-12-02", "Counting", "Note 2", 4, null));
        system.addRecord(new Documentation(4, emma, math, "2026-12-03", "Counting", "Note 4", 4, null));
        system.addRecord(new Documentation(6, emma, math, "2026-12-03", "Counting", "Note 6", 5, null));
        System.out.println("   IDs in order (from the tree): " + ids(system.recordsInIdOrder()));
        System.out.println("   Find ID 4 (hash index): rating " + system.findById(4).getRating());
        try
        {
            system.addRecord(new Documentation(4, emma, math, "2026-12-09", "Counting", "Duplicate", 3, null));
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("   Duplicate ID rejected: " + e.getMessage());
        }

        System.out.println();
        System.out.println("2. Follow-up links and graph operations");
        system.addFollowUp(1, 2);
        system.addFollowUp(2, 4);
        system.addFollowUp(4, 6);
        System.out.println("   Follow-up links: " + system.followUpCount());
        System.out.println("   Chain 1 to 6 exists: " + system.hasFollowUpChain(1, 6));
        System.out.println("   Chain 6 to 1 exists: " + system.hasFollowUpChain(6, 1));
        System.out.println("   Shortest chain 1 to 4: " + ids(system.shortestFollowUpChain(1, 4)));
        tryFollowUp(system, 6, 4);
        tryFollowUp(system, 1, 3);

        System.out.println();
        System.out.println("3. Priority review (lowest rating first)");
        system.submitForPriorityReview(1);
        system.submitForPriorityReview(2);
        system.submitForPriorityReview(3);
        system.submitForPriorityReview(4);
        System.out.println("   Next to review: " + system.peekNextPriorityReview().getDocumentationId());
        system.updateRating(3, 1);
        System.out.println("   After changing the rating of 3 to 1, next to review: "
            + system.peekNextPriorityReview().getDocumentationId());
        System.out.println("   Processed: " + system.processNextPriorityReview().getDocumentationId());

        System.out.println();
        System.out.println("4. First-in, first-out review");
        system.submitForReview(5);
        system.submitForReview(6);
        System.out.println("   Processed: " + system.processNextReview().getDocumentationId());

        System.out.println();
        System.out.println("5. Removal");
        try
        {
            system.removeRecord(4);
        }
        catch (IllegalStateException e)
        {
            System.out.println("   Remove 4 rejected: " + e.getMessage());
        }
        System.out.println("   Remove 3 (reviewed): " + system.removeRecord(3));

        System.out.println();
        System.out.println("6. Report and validation");
        System.out.println(system.summaryReport());
        System.out.println("   Validation: " + system.validate());

        System.out.println();
        System.out.println("7. Controlled defect: change a rating through the collection, bypassing the priority queue");
        collection.updateRating(1, 1);
        ValidationReport broken = system.validate();
        System.out.println("   Validation: " + broken);

        System.out.println();
        System.out.println("8. Repair: rebuild the derived structures");
        System.out.println("   Validation: " + system.rebuildDerivedStructures());
        System.out.println("   Next to review: " + system.peekNextPriorityReview().getDocumentationId());
    }

    private static void tryFollowUp(DocumentationSystem system, int from, int to)
    {
        try
        {
            system.addFollowUp(from, to);
            System.out.println("   ERROR: link " + from + " -> " + to + " was accepted");
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("   Link " + from + " -> " + to + " rejected: " + e.getMessage());
        }
    }

    private static List<Integer> ids(List<Documentation> records)
    {
        List<Integer> ids = new ArrayList<>();

        for (Documentation record : records)
        {
            ids.add(record.getDocumentationId());
        }

        return ids;
    }
}
