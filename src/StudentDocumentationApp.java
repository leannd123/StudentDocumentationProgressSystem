import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

/**
 * Student Documentation & Progress System
 *
 * <p>Console demonstration of the documentation collection, the review
 * queue (Milestone 4), searching and sorting (Milestone 5), and the hash
 * index by documentation ID (Milestone 6), the binary search tree
 * ordered by documentation ID (Milestone 7), and the priority review
 * queue built on a binary heap (Milestone 8). Sorting works on copies, so it
 * never changes the stored collection or the review queue. The hash index
 * and the tree are kept in step with the collection by the collection
 * itself.</p>
 *
 * @author LeAnn Johnson
 * @version 8.0
 */
public class StudentDocumentationApp
{
    public static void main(String[] args)
    {
        System.out.println("Project: Student Documentation & Progress System");
        System.out.println("Current Stage: Milestone 8");
        System.out.println("Linear Workflow Processing: Documentation Review Queue");
        System.out.println("Searching and Sorting: ID search, rating order");
        System.out.println("Key-Based Retrieval: hash index by documentation ID");
        System.out.println("Tree-Based Retrieval: BST by documentation ID");
        System.out.println("Priority Review: lowest rating first (heap)");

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

        // ---------- Milestone 5: Searching and Sorting ----------

        System.out.println("\n=== Milestone 5: Searching and Sorting ===");
        System.out.println("The review queue above still holds the four "
                + "PENDING records. Sequential search reads the stored");
        System.out.println("collection without changing it. Binary search "
                + "and both sorts work on copies. Neither the stored");
        System.out.println("collection nor the review queue is changed.");

        System.out.println("\n--- Search by documentation ID ---");
        demonstrateSearch(collection, 1003);
        demonstrateSearch(collection, 9999);

        System.out.println("\n--- Sort by rating (highest first, then ID) ---");
        demonstrateSort(collection, ByCriterion.RATING_THEN_ID);

        System.out.println("\nUpdate the rating of record 1004 to 10. "
                + "A rating change makes an earlier rating-sorted view "
                + "out of date, so the records are sorted again:");
        collection.updateRating(1004, 10);
        demonstrateSort(collection, ByCriterion.RATING_THEN_ID);

        System.out.println("\n--- Sort by documentation ID ---");
        demonstrateSort(collection, ByCriterion.ID);

        demonstrateKeyBasedRetrieval(collection, student2, math);
        demonstrateIdTree(student2, math);
        demonstratePriorityReview(student1, math);

        runInteractiveSection(collection);

        System.out.println("\nReview Queue after searching and sorting "
                + "(unchanged, oldest first):");
        reviewService.displayQueue();
        System.out.println("Pending records: " + reviewService.size());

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

        System.out.println("\nAfter removal, the hash index agrees:");
        System.out.println("Lookup of ID 1002: "
                + describeLookup(collection.lookupById(1002)));
        System.out.println("Lookup of ID 1003: "
                + describeLookup(collection.lookupById(1003)));
        System.out.println("Indexed records: "
                + collection.indexStatistics().size()
                + " (collection size " + collection.size() + ")");
        System.out.println("Remove ID 1002 again: " + collection.remove(1002));
        System.out.println("ID tree after removal: "
                + collection.idTreeSize() + " records, height "
                + collection.idTreeHeight() + ", consistent with the "
                + "collection: " + collection.idTreeIsConsistent());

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

    // ------------------------------------------------------------------
    // Milestone 5 helpers
    // ------------------------------------------------------------------

    /** The sort criteria the application supports. */
    private enum ByCriterion
    {
        RATING_THEN_ID("rating (highest first), then ID",
                DocumentationOrderings.BY_RATING_THEN_ID),
        ID("documentation ID (lowest first)",
                DocumentationOrderings.BY_ID);

        private final String description;
        private final Comparator<Documentation> comparator;

        ByCriterion(String description, Comparator<Documentation> comparator)
        {
            this.description = description;
            this.comparator = comparator;
        }
    }

    /**
     * Searches for a documentation ID with both search algorithms and shows
     * the results. Sequential search reads the stored collection directly.
     * Binary search runs on a copy sorted by ID, and the order of that copy
     * is confirmed before it is searched.
     *
     * <p>For this demonstration a new sorted copy is made for every search.
     * The performance experiment prepares the sorted array once and times
     * only the repeated searches.</p>
     */
    private static void demonstrateSearch(DocumentationCollection collection,
                                          int documentationId)
    {
        System.out.println("\nSearch for ID " + documentationId + ":");

        DocumentationSearchResult sequential =
                DocumentationSearch.sequentialSearch(collection, documentationId);

        Documentation[] sortedById = DocumentationSorter.mergeSort(
                DocumentationSearch.copyOf(collection),
                DocumentationOrderings.BY_ID).sorted();
        DocumentationSearch.requireSortedById(sortedById);

        DocumentationSearchResult binary =
                DocumentationSearch.binarySearch(sortedById, documentationId);

        showSearchResult("Sequential search (stored order)", sequential);
        showSearchResult("Binary search (copy sorted by ID)", binary);

        DocumentationSearchResult hashed = collection.lookupById(documentationId);
        showSearchResult("Hash index lookup (equals checks)", hashed);

        System.out.println("  All three lookups agree: "
                + (sequential.match() == binary.match()
                   && sequential.match() == hashed.match()));
    }

    /**
     * Shows key-based retrieval through the hash index: a successful lookup,
     * a missing key, a duplicate-ID attempt, and the table's structure.
     * The index lives inside the collection and is updated by it.
     */
    private static void demonstrateKeyBasedRetrieval(
            DocumentationCollection collection, Student student,
            ContentArea contentArea)
    {
        System.out.println("\n=== Milestone 6: Key-Based Retrieval ===");
        System.out.println("The collection keeps a hash index (separate "
                + "chaining) from documentation ID to the stored record.");
        System.out.println("It holds the same objects as the array, not "
                + "copies, and the collection updates it on add and remove.");

        System.out.println("\n--- Lookup by ID through the index ---");
        System.out.println("ID 1003: "
                + describeLookup(collection.lookupById(1003)));
        System.out.println("ID 9999: "
                + describeLookup(collection.lookupById(9999)));

        System.out.println("\n--- Duplicate ID is rejected ---");
        int sizeBefore = collection.size();
        Documentation original = collection.findById(1001);

        try
        {
            collection.add(new Documentation(1001, student, contentArea,
                    "2026-12-01", "Counting", "A second record with ID 1001",
                    5, null));
            System.out.println("Duplicate was added (unexpected).");
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Rejected: " + e.getMessage());
        }

        System.out.println("Size before: " + sizeBefore
                + ", after: " + collection.size());
        System.out.println("Original record 1001 kept: "
                + (collection.findById(1001) == original));

        System.out.println("\n--- Rating update is seen through the index ---");
        collection.updateRating(1003, 6);
        System.out.println("Rating of 1003 via index: "
                + collection.findById(1003).getRating());
        System.out.println("Rating of 1003 via array: "
                + collection.get(2).getRating());

        DocumentationIndexStatistics stats = collection.indexStatistics();
        System.out.println("\n--- Index structure ---");
        System.out.println("Records: " + stats.size()
                + ", capacity: " + stats.capacity()
                + ", load factor: " + String.format("%.2f", stats.loadFactor())
                + ", resizes: " + stats.resizeCount());
        System.out.println("Used buckets: " + stats.usedBuckets()
                + ", collisions: " + stats.collisionCount()
                + ", longest chain: " + stats.maximumChainLength());
    }

    private static void demonstrateIdTree(Student student,
            ContentArea contentArea)
    {
        System.out.println("\n=== Milestone 7: Documentation ID Tree ===");
        System.out.println("The collection keeps a binary search tree "
                + "ordered by documentation ID. It holds the same objects "
                + "as the array and is updated on add and remove.");

        DocumentationCollection tree = new DocumentationCollection();
        int[] ids = { 1040, 1020, 1070, 1010, 1030, 1050, 1090, 1060 };

        for (int id : ids)
        {
            tree.add(new Documentation(id, student, contentArea,
                    "2026-12-01", "Counting", "Tree demo record " + id,
                    5, null));
        }

        System.out.println("\n--- Insertion in this order: "
                + Arrays.toString(ids) + " ---");
        System.out.println("Records: " + tree.idTreeSize()
                + ", tree height: " + tree.idTreeHeight());
        System.out.println("Array order is unchanged: "
                + describeIds(tree.get(0), tree.get(1), tree.get(2)) + " ...");

        System.out.println("\n--- Traversals (IDs) ---");
        System.out.println("Preorder:    " + idList(tree.idTreePreorder()));
        System.out.println("Inorder:     " + idList(tree.recordsInIdOrder()));
        System.out.println("Postorder:   " + idList(tree.idTreePostorder()));
        System.out.println("Level order: " + idList(tree.idTreeLevelOrder()));

        System.out.println("\n--- Lowest, highest and range ---");
        System.out.println("Lowest ID: "
                + tree.lowestIdRecord().getDocumentationId());
        System.out.println("Highest ID: "
                + tree.highestIdRecord().getDocumentationId());
        System.out.println("IDs from 1025 to 1065: "
                + idList(tree.recordsInIdRange(1025, 1065)));

        System.out.println("\n--- Duplicate ID is rejected ---");
        try
        {
            tree.add(new Documentation(1050, student, contentArea,
                    "2026-12-01", "Counting", "A second record with ID 1050",
                    5, null));
            System.out.println("Duplicate was added (unexpected).");
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Rejected: " + e.getMessage());
        }
        System.out.println("Records: " + tree.idTreeSize());

        System.out.println("\n--- Removal keeps the tree in step ---");
        removeAndShow(tree, 1010, "leaf");
        removeAndShow(tree, 1050, "one child");
        removeAndShow(tree, 1070, "two children");
        System.out.println("Remove ID 1010 again: " + tree.remove(1010));
        System.out.println("Tree consistent with the collection: "
                + tree.idTreeIsConsistent());
    }

    private static void demonstratePriorityReview(Student student,
            ContentArea contentArea)
    {
        System.out.println("\n=== Milestone 8: Priority Review Queue ===");
        System.out.println("Records are reviewed lowest rating first. If the "
                + "ratings are equal, the record submitted earlier comes "
                + "first; then the lower documentation ID.");

        DocumentationCollection collection = new DocumentationCollection();
        PriorityReviewService priority =
                new PriorityReviewService(collection);

        int[][] data = {
            { 1203, 5 }, { 1201, 8 }, { 1206, 3 }, { 1202, 5 },
            { 1205, 9 }, { 1204, 3 }, { 1207, 7 }
        };

        for (int[] row : data)
        {
            collection.add(new Documentation(row[0], student, contentArea,
                    "2026-12-01", "Counting", "Priority demo record " + row[0],
                    row[1], null));
        }

        System.out.println("\n--- Empty queue ---");
        System.out.println("Records waiting: " + priority.size());

        try
        {
            priority.peekNext();
        }
        catch (java.util.NoSuchElementException e)
        {
            System.out.println("Peek: " + e.getMessage());
        }

        try
        {
            priority.processNext();
        }
        catch (java.util.NoSuchElementException e)
        {
            System.out.println("Process: " + e.getMessage());
        }

        System.out.println("\n--- Submit records for priority review ---");

        for (int[] row : data)
        {
            priority.submitForPriorityReview(row[0]);
            System.out.println("Submitted ID " + row[0] + " (rating " + row[1]
                    + "). Next to review: ID "
                    + priority.peekNext().getDocumentationId());
        }

        System.out.println("\nRecords waiting: " + priority.size());
        System.out.println("Next record (not removed): ID "
                + priority.peekNext().getDocumentationId());
        System.out.println("Records waiting: " + priority.size());

        System.out.println("\n--- Pending records in priority order ---");
        priority.displayPending();
        System.out.println("Queue unchanged, records waiting: "
                + priority.size());

        System.out.println("\n--- Equal ratings use submission order ---");
        System.out.println("IDs 1206 and 1204 both have rating 3. "
                + "1206 was submitted first, so it comes before 1204.");
        System.out.println("IDs 1203 and 1202 both have rating 5. "
                + "1203 was submitted first, so it comes before 1202.");

        System.out.println("\n--- Priority change ---");
        System.out.println("ID 1205 has rating 9. Update its rating to 2.");
        priority.updateRating(1205, 2);
        System.out.println("Next record: ID "
                + priority.peekNext().getDocumentationId());
        System.out.println("Queue consistent with the collection: "
                + priority.isConsistent());

        System.out.println("\n--- Synchronization with other structures ---");

        try
        {
            collection.remove(1205);
        }
        catch (IllegalStateException e)
        {
            System.out.println("Remove pending ID 1205: " + e.getMessage());
        }

        DocumentationReviewService fifo =
                new DocumentationReviewService(collection);

        try
        {
            fifo.submitForReview(1205);
        }
        catch (IllegalStateException e)
        {
            System.out.println("Submit ID 1205 to the FIFO queue: "
                    + e.getMessage());
        }

        System.out.println("\n--- Process in priority order ---");
        Documentation first = priority.processNext();
        System.out.println("1. ID " + first.getDocumentationId() + " (rating "
                + first.getRating() + ") is now " + first.getReviewStatus());

        int number = 2;

        while (!priority.isEmpty())
        {
            Documentation next = priority.processNext();
            System.out.println(number + ". ID " + next.getDocumentationId()
                    + " (rating " + next.getRating() + ") is now "
                    + next.getReviewStatus());
            number++;
        }

        System.out.println("\nRecords waiting: " + priority.size());
        priority.displayPending();
        System.out.println("Records still in the collection: "
                + collection.size());
        System.out.println("Queue consistent with the collection: "
                + priority.isConsistent());
    }

    private static void removeAndShow(DocumentationCollection tree,
            int id, String kind)
    {
        boolean removed = tree.remove(id);

        System.out.println("Removed " + kind + " ID " + id + ": " + removed
                + " -> inorder " + idList(tree.recordsInIdOrder())
                + ", height " + tree.idTreeHeight());
    }

    private static String describeIds(Documentation... records)
    {
        StringBuilder text = new StringBuilder();

        for (Documentation record : records)
        {
            if (text.length() > 0)
            {
                text.append(", ");
            }

            text.append(record.getDocumentationId());
        }

        return text.toString();
    }

    private static String idList(java.util.List<Documentation> records)
    {
        return "[" + describeIds(records.toArray(new Documentation[0])) + "]";
    }

    private static String describeLookup(DocumentationSearchResult result)
    {
        if (result.found())
        {
            return "found after " + result.comparisons()
                    + " equals check(s) | " + describe(result.match());
        }

        return "not found after " + result.comparisons()
                + " equals check(s)";
    }

    private static void showSearchResult(String label,
                                         DocumentationSearchResult result)
    {
        if (result.found())
        {
            System.out.println("  " + label + ": found after "
                    + result.comparisons() + " comparison(s)");
            System.out.println("    " + describe(result.match()));
        }
        else
        {
            System.out.println("  " + label + ": not found after "
                    + result.comparisons() + " comparison(s)");
        }
    }

    /**
     * Sorts a copy of the collection with both sorting algorithms, shows the
     * records before and after, and confirms that the algorithms agree and
     * that the stored collection is unchanged.
     */
    private static void demonstrateSort(DocumentationCollection collection,
                                        ByCriterion criterion)
    {
        System.out.println("\nSort by " + criterion.description + ":");

        Documentation[] storedBefore = DocumentationSearch.copyOf(collection);

        System.out.println("  Before (stored order):");
        showRecords(storedBefore);

        DocumentationSortResult insertion = DocumentationSorter.insertionSort(
                storedBefore, criterion.comparator);
        DocumentationSortResult merge = DocumentationSorter.mergeSort(
                storedBefore, criterion.comparator);

        System.out.println("  After insertion sort: "
                + insertion.comparisons() + " comparisons, "
                + insertion.moves() + " shifts");
        showRecords(insertion.sorted());

        System.out.println("  After merge sort: "
                + merge.comparisons() + " comparisons, "
                + merge.moves() + " copies");
        showRecords(merge.sorted());

        System.out.println("  Both algorithms give the same order: "
                + Arrays.equals(insertion.sorted(), merge.sorted()));

        Documentation[] storedAfter = DocumentationSearch.copyOf(collection);
        System.out.println("  Stored collection order unchanged: "
                + Arrays.equals(storedBefore, storedAfter));
    }

    private static void showRecords(Documentation[] records)
    {
        for (Documentation record : records)
        {
            System.out.println("    " + describe(record));
        }
    }

    private static String describe(Documentation record)
    {
        return "ID " + record.getDocumentationId()
                + " | Rating " + record.getRating()
                + " | " + record.getStudent().getName()
                + " | " + record.getContentArea().getName()
                + " | " + record.getReviewStatus();
    }

    /**
     * Lets the person running the program choose a search key and a sort
     * criterion. The program waits at each of the two questions. Pressing
     * Enter (or having no input available) skips a question.
     */
    private static void runInteractiveSection(DocumentationCollection collection)
    {
        Scanner input = new Scanner(System.in);

        System.out.println("\n--- Try it yourself (press Enter at each "
                + "question to skip it) ---");

        System.out.print("Documentation ID to search for: ");
        String idText = readLine(input);

        if (!idText.isEmpty())
        {
            try
            {
                demonstrateSearch(collection, Integer.parseInt(idText));
            }
            catch (NumberFormatException e)
            {
                System.out.println("That is not a whole number.");
            }
        }

        System.out.print("Sort criterion (1 = rating then ID, 2 = ID): ");
        String choice = readLine(input);

        if (choice.equals("1"))
        {
            demonstrateSort(collection, ByCriterion.RATING_THEN_ID);
        }
        else if (choice.equals("2"))
        {
            demonstrateSort(collection, ByCriterion.ID);
        }
        else if (!choice.isEmpty())
        {
            System.out.println("Please enter 1 or 2.");
        }
    }

    private static String readLine(Scanner input)
    {
        if (input.hasNextLine())
        {
            return input.nextLine().trim();
        }

        System.out.println();
        return "";
    }
}
