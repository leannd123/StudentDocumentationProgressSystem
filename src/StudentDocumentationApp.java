/**
 * Student Documentation & Progress System
 *
 * @author LeAnn Johnson
 * @version 3.0
 */
public class StudentDocumentationApp
{
    public static void main(String[] args)
    {
        System.out.println("Project: Student Documentation & Progress System");
        System.out.println("Current Stage: Milestone 3");
        System.out.println("Domain Model and Sequential Data Storage");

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