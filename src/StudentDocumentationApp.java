/**
 * Student Documentation & Progress System
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
public class StudentDocumentationApp
{
    public static void main(String[] args)
    {
        System.out.println("Project: Student Documentation & Progress System");
        System.out.println("Current Stage: Milestone 4");
        System.out.println("Linear Workflow Processing: Documentation Review Queue");

        Student student1 = new Student(101, "Emma", 4, "Oak School", "Class A");
        Student student2 = new Student(102, "Noah", 5, "Oak School", "Class A");

        ContentArea math = new ContentArea(1, "Mathematics", "Counting skills");
        ContentArea social = new ContentArea(2, "Social Emotional", "Social skills");

        DocumentationCollection collection = new DocumentationCollection();

        Documentation record1 = new Documentation(1001, student1, math,
                "2026-11-29", "Counting", "Counted five objects", 7, null);
        Documentation record2 = new Documentation(1002, student1, social,
                "2026-11-29", "Sharing", "Shared classroom toys", 8, null);
        Documentation record3 = new Documentation(1003, student2, math,
                "2026-11-29", "Sorting", "Sorted shapes", 9, null);

        collection.add(record1);
        collection.add(record2);
        collection.add(record3);

        System.out.println("\nAll Documentation Records:");
        collection.displayRecords();

        System.out.println("\nRetrieve Record by Index:");
        System.out.println(collection.get(0));

        System.out.println("\nFind Record by ID:");
        System.out.println(collection.findById(1002));

        System.out.println("\nUpdate Documentation Rating:");
        collection.updateRating(1001, 10);
        System.out.println(collection.findById(1001));
        System.out.println("Updated rating: " + collection.findById(1001).getRating());

        System.out.println("\nAverage Rating:");
        System.out.println(collection.calculateAverageRating());

        // ---------- Milestone 4: Documentation Review Queue ----------

        Documentation record4 = new Documentation(1004, student2, social,
                "2026-11-29", "Cooperation", "Worked with a partner", 8, null);
        collection.add(record4);

        DocumentationReviewService reviewService =
                new DocumentationReviewService(collection);

        System.out.println("\n=== Documentation Review Workflow ===");

        System.out.println("\nSubmit Records 1001, 1002, 1003, 1004:");
        reviewService.submitForReview(1001);
        reviewService.submitForReview(1002);
        reviewService.submitForReview(1003);
        reviewService.submitForReview(1004);
        System.out.println("Pending records: " + reviewService.size());

        System.out.println("\nReview Queue (oldest first):");
        reviewService.displayQueue();

        System.out.println("\nNext Record to Review (not removed):");
        System.out.println(reviewService.peekNext());
        System.out.println("Pending records: " + reviewService.size());

        System.out.println("\nProcess First Record:");
        Documentation reviewed = reviewService.processNext();
        System.out.println("Reviewed: " + reviewed);
        System.out.println("Status: " + reviewed.getReviewStatus());
        System.out.println("Pending records: " + reviewService.size());

        System.out.println("\nProcess Remaining Records:");
        while (!reviewService.isEmpty())
        {
            Documentation next = reviewService.processNext();
            System.out.println("Reviewed: " + next
                    + " (" + next.getReviewStatus() + ")");
        }

        System.out.println("\nOriginal Collection After Review:");
        System.out.println("Records still stored: " + collection.size());
        for (int i = 0; i < collection.size(); i++)
        {
            Documentation stored = collection.get(i);
            System.out.println(stored.getDocumentationId()
                    + " - " + stored.getReviewStatus());
        }

        System.out.println("\nProcess Empty Queue:");
        try
        {
            reviewService.processNext();
        }
        catch (java.util.NoSuchElementException e)
        {
            System.out.println("Cannot process: " + e.getMessage());
        }

        // ---------- Milestone 3 removal demonstration ----------

        System.out.println("\nRemove Documentation Record:");
        collection.remove(1002);
        collection.displayRecords();
        System.out.println("Remaining records: " + collection.size());

        Student[] students = { student1, student2 };

        System.out.println("\nStudent Search:");
        Student found = StudentSearch.findStudentById(students, 102);

        if (found != null)
        {
            System.out.println("Found: " + found.getName()
                    + ", Age " + found.getAge()
                    + ", " + found.getSchool()
                    + ", " + found.getClassName());
        }
        else
        {
            System.out.println("Student not found.");
        }
    }
}