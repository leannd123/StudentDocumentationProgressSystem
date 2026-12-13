import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DocumentationTree: ordering, retrieval, duplicates, traversals,
 * tree shape, removal cases, and range retrieval.
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class DocumentationTreeTest
{
    private Student student;
    private ContentArea contentArea;
    private DocumentationTree tree;

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        contentArea = new ContentArea(1, "Mathematics", "Counting skills");
        tree = new DocumentationTree();
    }

    private Documentation record(int id)
    {
        return new Documentation(id, student, contentArea, "2026-12-01",
                                 "Counting", "Counted objects", 5, null);
    }

    private DocumentationTree build(int... ids)
    {
        DocumentationTree result = new DocumentationTree();

        for (int id : ids)
        {
            result.add(record(id));
        }

        return result;
    }

    private List<Integer> idsOf(List<Documentation> records)
    {
        List<Integer> ids = new ArrayList<>();

        for (Documentation record : records)
        {
            ids.add(record.getDocumentationId());
        }

        return ids;
    }

    private void assertValid(DocumentationTree t)
    {
        assertTrue(t.isValidBst());
        assertTrue(t.hasValidSize());
    }

    @Test
    public void newTreeIsEmpty()
    {
        assertTrue(tree.isEmpty());
        assertEquals(0, tree.size());
        assertEquals(-1, tree.height());
        assertNull(tree.find(1001));
        assertEquals(List.of(), tree.inorder());
        assertEquals(List.of(), tree.levelOrder());
        assertThrows(NoSuchElementException.class, () -> tree.minimum());
        assertThrows(NoSuchElementException.class, () -> tree.maximum());
        assertValid(tree);
    }

    @Test
    public void firstRecordBecomesRootAndIsRetrievedAsTheSameObject()
    {
        Documentation first = record(1040);

        assertTrue(tree.add(first));

        assertEquals(1, tree.size());
        assertEquals(0, tree.height());
        assertSame(first, tree.find(1040));
        assertEquals(List.of(1040), idsOf(tree.levelOrder()));
        assertValid(tree);
    }

    @Test
    public void recordsOnDifferentBranchesAreFoundAndMissingIdsAreNot()
    {
        tree = build(1040, 1020, 1070);

        assertEquals(3, tree.size());
        assertEquals(1, tree.height());
        assertEquals(List.of(1040, 1020, 1070), idsOf(tree.preorder()));
        assertTrue(tree.contains(1020));
        assertTrue(tree.contains(1070));

        assertNull(tree.find(1055));
        assertNull(tree.find(0));
        assertNull(tree.find(-5));
        assertFalse(tree.contains(1055));
        assertFalse(tree.remove(1055));
        assertEquals(3, tree.size());
        assertValid(tree);
    }

    @Test
    public void duplicateIdIsRejectedAndTheOriginalIsKept()
    {
        Documentation original = record(1040);
        tree.add(original);
        tree.add(record(1020));

        assertFalse(tree.add(record(1040)));

        assertEquals(2, tree.size());
        assertSame(original, tree.find(1040));
        assertThrows(IllegalArgumentException.class, () -> tree.add(null));
        assertValid(tree);
    }

    @Test
    public void sevenRecordTreeGivesTheExpectedTraversalOrders()
    {
        tree = build(40, 20, 60, 10, 30, 50, 70);

        assertEquals(List.of(40, 20, 10, 30, 60, 50, 70),
            idsOf(tree.preorder()));
        assertEquals(List.of(10, 20, 30, 40, 50, 60, 70),
            idsOf(tree.inorder()));
        assertEquals(List.of(10, 30, 20, 50, 70, 60, 40),
            idsOf(tree.postorder()));
        assertEquals(List.of(40, 20, 60, 10, 30, 50, 70),
            idsOf(tree.levelOrder()));
    }

    @Test
    public void ascendingInsertionMakesARightSkewedTree()
    {
        tree = build(10, 20, 30, 40, 50, 60, 70);

        assertEquals(7, tree.size());
        assertEquals(6, tree.height());
        assertEquals(List.of(10, 20, 30, 40, 50, 60, 70),
            idsOf(tree.preorder()));
        assertEquals(7, tree.nodesExamined(70));
        assertValid(tree);
    }

    @Test
    public void descendingInsertionMakesALeftSkewedTree()
    {
        tree = build(70, 60, 50, 40, 30, 20, 10);

        assertEquals(7, tree.size());
        assertEquals(6, tree.height());
        assertEquals(List.of(70, 60, 50, 40, 30, 20, 10),
            idsOf(tree.preorder()));
        assertEquals(7, tree.nodesExamined(10));
        assertValid(tree);
    }

    @Test
    public void balancedInsertionOrderKeepsTheTreeShort()
    {
        tree = build(40, 20, 60, 10, 30, 50, 70);

        assertEquals(2, tree.height());
        assertEquals(3, tree.nodesExamined(70));
        assertEquals(List.of(10, 20, 30, 40, 50, 60, 70),
            idsOf(tree.inorder()));
        assertValid(tree);
    }

    @Test
    public void removingALeafAndAOneChildNodeKeepsTheOtherRecords()
    {
        tree = build(40, 20, 60, 10, 30, 50, 70, 65);

        assertTrue(tree.remove(10));
        assertNull(tree.find(10));
        assertEquals(7, tree.size());
        assertValid(tree);

        assertTrue(tree.remove(70));
        assertNull(tree.find(70));
        assertEquals(6, tree.size());
        assertEquals(List.of(20, 30, 40, 50, 60, 65),
            idsOf(tree.inorder()));
        assertValid(tree);
    }

    @Test
    public void removingAParentWithTwoChildrenAndTheRootUsesTheSuccessor()
    {
        tree = build(40, 20, 60, 10, 30, 50, 70);

        assertTrue(tree.remove(20));
        assertEquals(List.of(10, 30, 40, 50, 60, 70),
            idsOf(tree.inorder()));
        assertEquals(List.of(40, 30, 10, 60, 50, 70),
            idsOf(tree.preorder()));
        assertValid(tree);

        assertTrue(tree.remove(40));
        assertEquals(5, tree.size());
        assertEquals(50, tree.levelOrder().get(0).getDocumentationId());
        assertEquals(List.of(10, 30, 50, 60, 70),
            idsOf(tree.inorder()));
        assertNull(tree.find(40));
        assertValid(tree);
    }

    @Test
    public void rangeMinimumAndMaximumUseTheIdOrder()
    {
        tree = build(40, 20, 60, 10, 30, 50, 70);

        assertEquals(10, tree.minimum().getDocumentationId());
        assertEquals(70, tree.maximum().getDocumentationId());
        assertEquals(List.of(30, 40, 50),
            idsOf(tree.recordsInRange(25, 55)));
        assertEquals(List.of(), idsOf(tree.recordsInRange(71, 99)));
        assertThrows(IllegalArgumentException.class,
            () -> tree.recordsInRange(50, 10));
    }
}
