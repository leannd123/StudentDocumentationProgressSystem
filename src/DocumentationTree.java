import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * An ordered index of documentation records, kept as a binary search tree.
 *
 * <p>The ordering key is the documentation ID. The ID is positive, unique and
 * final, so a stored record can never move to the wrong place because of an
 * edit. Records with smaller IDs go in the left subtree and records with
 * larger IDs go in the right subtree. Because of that rule, an inorder
 * traversal lists the records in ascending ID order without sorting.</p>
 *
 * <p>Duplicate IDs are rejected: add returns false and the original record is
 * kept. A missing ID is not an error: find returns null and remove returns
 * false. A null record is rejected with IllegalArgumentException. Asking an
 * empty tree for its minimum or maximum throws NoSuchElementException.</p>
 *
 * <p>The tree stores references to the same Documentation objects that the
 * collection holds, never copies. It performs no automatic balancing, so its
 * height depends on insertion order. Height uses edges: an empty tree has
 * height -1 and a single record has height 0.</p>
 *
 * <p>Only DocumentationCollection adds to and removes from the tree, so the
 * tree and the collection always hold the same records.</p>
 *
 * @author LeAnn Johnson
 * @version 1.0
 */
public class DocumentationTree
{
    /** One record and its two subtrees. Hidden from other classes. */
    private static class Node
    {
        private final Documentation record;
        private Node left;
        private Node right;

        private Node(Documentation record)
        {
            this.record = record;
        }
    }

    /** Carries the outcome of a recursive removal back to remove. */
    private static class RemoveResult
    {
        private boolean removed;
    }

    private Node root;
    private int size;

    /** Creates an empty tree. */
    public DocumentationTree()
    {
        root = null;
        size = 0;
    }

    /** @return the number of records stored */
    public int size()
    {
        return size;
    }

    /** @return true if no records are stored */
    public boolean isEmpty()
    {
        return size == 0;
    }

    /**
     * Adds a record at the position its ID determines. A new record is
     * always attached as a leaf.
     *
     * @param documentation the record to add; must not be null
     * @return true if added, false if a record with this ID already exists
     * @throws IllegalArgumentException if documentation is null
     */
    public boolean add(Documentation documentation)
    {
        if (documentation == null)
        {
            throw new IllegalArgumentException("Documentation is required");
        }

        int id = documentation.getDocumentationId();
        Node newNode = new Node(documentation);

        if (root == null)
        {
            root = newNode;
            size = 1;
            return true;
        }

        Node parent = null;
        Node current = root;

        while (current != null)
        {
            parent = current;
            int currentId = current.record.getDocumentationId();

            if (id == currentId)
            {
                return false;
            }

            if (id < currentId)
            {
                current = current.left;
            }
            else
            {
                current = current.right;
            }
        }

        if (id < parent.record.getDocumentationId())
        {
            parent.left = newNode;
        }
        else
        {
            parent.right = newNode;
        }

        size++;
        return true;
    }

    /**
     * Finds a record by ID by following one path from the root.
     *
     * @param documentationId the ID to find
     * @return the record, or null if no record has this ID
     */
    public Documentation find(int documentationId)
    {
        Node current = root;

        while (current != null)
        {
            int currentId = current.record.getDocumentationId();

            if (documentationId == currentId)
            {
                return current.record;
            }

            if (documentationId < currentId)
            {
                current = current.left;
            }
            else
            {
                current = current.right;
            }
        }

        return null;
    }

    /**
     * Tells whether a record with this ID is stored.
     *
     * @param documentationId the ID to test
     * @return true if present
     */
    public boolean contains(int documentationId)
    {
        return find(documentationId) != null;
    }

    /**
     * Counts the nodes examined while searching for an ID, ending at the
     * match or at the empty position where the search stops. Used by the
     * performance experiment. The tree is not changed.
     *
     * @param documentationId the ID to search for
     * @return the number of nodes examined (0 for an empty tree)
     */
    public int nodesExamined(int documentationId)
    {
        int examined = 0;
        Node current = root;

        while (current != null)
        {
            examined++;
            int currentId = current.record.getDocumentationId();

            if (documentationId == currentId)
            {
                return examined;
            }

            if (documentationId < currentId)
            {
                current = current.left;
            }
            else
            {
                current = current.right;
            }
        }

        return examined;
    }

    /**
     * Removes the record with this ID. A leaf is removed, a node with one
     * child is replaced by that child, and a node with two children takes
     * the record of its inorder successor (the smallest ID in its right
     * subtree), which is then removed from its old position.
     *
     * @param documentationId the ID to remove
     * @return true if a record was removed, false if the ID was absent
     */
    public boolean remove(int documentationId)
    {
        RemoveResult result = new RemoveResult();
        root = remove(root, documentationId, result);

        if (result.removed)
        {
            size--;
        }

        return result.removed;
    }

    private Node remove(Node node, int id, RemoveResult result)
    {
        if (node == null)
        {
            return null;
        }

        int nodeId = node.record.getDocumentationId();

        if (id < nodeId)
        {
            node.left = remove(node.left, id, result);
            return node;
        }

        if (id > nodeId)
        {
            node.right = remove(node.right, id, result);
            return node;
        }

        result.removed = true;

        if (node.left == null)
        {
            return node.right;
        }

        if (node.right == null)
        {
            return node.left;
        }

        Node successor = minimumNode(node.right);
        Node replacement = new Node(successor.record);
        replacement.left = node.left;
        replacement.right = removeMinimum(node.right);
        return replacement;
    }

    private Node removeMinimum(Node node)
    {
        if (node.left == null)
        {
            return node.right;
        }

        node.left = removeMinimum(node.left);
        return node;
    }

    private Node minimumNode(Node node)
    {
        Node current = node;

        while (current.left != null)
        {
            current = current.left;
        }

        return current;
    }

    /**
     * @return the record with the smallest ID
     * @throws NoSuchElementException if the tree is empty
     */
    public Documentation minimum()
    {
        if (root == null)
        {
            throw new NoSuchElementException("The tree is empty.");
        }

        return minimumNode(root).record;
    }

    /**
     * @return the record with the largest ID
     * @throws NoSuchElementException if the tree is empty
     */
    public Documentation maximum()
    {
        if (root == null)
        {
            throw new NoSuchElementException("The tree is empty.");
        }

        Node current = root;

        while (current.right != null)
        {
            current = current.right;
        }

        return current.record;
    }

    /**
     * @return the height in edges: -1 when empty, 0 for one record
     */
    public int height()
    {
        return height(root);
    }

    private int height(Node node)
    {
        if (node == null)
        {
            return -1;
        }

        return 1 + Math.max(height(node.left), height(node.right));
    }

    /**
     * Returns the records whose IDs are between low and high, inclusive, in
     * ascending ID order. Subtrees that cannot hold an ID in the range are
     * skipped.
     *
     * @param low the smallest ID wanted
     * @param high the largest ID wanted
     * @return the matching records, empty if none
     * @throws IllegalArgumentException if low is greater than high
     */
    public List<Documentation> recordsInRange(int low, int high)
    {
        if (low > high)
        {
            throw new IllegalArgumentException(
                "Low ID cannot be greater than high ID");
        }

        List<Documentation> result = new ArrayList<>();
        collectRange(root, low, high, result);
        return result;
    }

    private void collectRange(Node node, int low, int high,
        List<Documentation> result)
    {
        if (node == null)
        {
            return;
        }

        int id = node.record.getDocumentationId();

        if (low < id)
        {
            collectRange(node.left, low, high, result);
        }

        if (low <= id && id <= high)
        {
            result.add(node.record);
        }

        if (id < high)
        {
            collectRange(node.right, low, high, result);
        }
    }

    /**
     * Visits each record before its subtrees (node, left, right).
     *
     * @return a new list of the records in preorder
     */
    public List<Documentation> preorder()
    {
        List<Documentation> result = new ArrayList<>();
        preorder(root, result);
        return result;
    }

    private void preorder(Node node, List<Documentation> result)
    {
        if (node == null)
        {
            return;
        }

        result.add(node.record);
        preorder(node.left, result);
        preorder(node.right, result);
    }

    /**
     * Visits the left subtree, the record, then the right subtree. The
     * result is in ascending ID order.
     *
     * @return a new list of the records in ascending ID order
     */
    public List<Documentation> inorder()
    {
        List<Documentation> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }

    private void inorder(Node node, List<Documentation> result)
    {
        if (node == null)
        {
            return;
        }

        inorder(node.left, result);
        result.add(node.record);
        inorder(node.right, result);
    }

    /**
     * Visits both subtrees before the record (left, right, node).
     *
     * @return a new list of the records in postorder
     */
    public List<Documentation> postorder()
    {
        List<Documentation> result = new ArrayList<>();
        postorder(root, result);
        return result;
    }

    private void postorder(Node node, List<Documentation> result)
    {
        if (node == null)
        {
            return;
        }

        postorder(node.left, result);
        postorder(node.right, result);
        result.add(node.record);
    }

    /**
     * Visits records one level at a time, left to right, using a queue.
     *
     * @return a new list of the records in level order
     */
    public List<Documentation> levelOrder()
    {
        List<Documentation> result = new ArrayList<>();

        if (root == null)
        {
            return result;
        }

        Deque<Node> queue = new ArrayDeque<>();
        queue.addLast(root);

        while (!queue.isEmpty())
        {
            Node node = queue.removeFirst();
            result.add(node.record);

            if (node.left != null)
            {
                queue.addLast(node.left);
            }

            if (node.right != null)
            {
                queue.addLast(node.right);
            }
        }

        return result;
    }

    /** Removes every record. */
    public void clear()
    {
        root = null;
        size = 0;
    }

    /**
     * Checks the ordering rule with inherited lower and upper bounds.
     * Intended for tests.
     *
     * @return true if every node lies strictly between its bounds
     */
    public boolean isValidBst()
    {
        return isValidBst(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private boolean isValidBst(Node node, long lower, long upper)
    {
        if (node == null)
        {
            return true;
        }

        long id = node.record.getDocumentationId();

        if (id <= lower || id >= upper)
        {
            return false;
        }

        return isValidBst(node.left, lower, id)
            && isValidBst(node.right, id, upper);
    }

    /**
     * Checks that the stored size equals the number of reachable nodes.
     * Intended for tests.
     *
     * @return true if the size matches the structure
     */
    public boolean hasValidSize()
    {
        return size == countNodes(root) && (root == null) == (size == 0);
    }

    private int countNodes(Node node)
    {
        if (node == null)
        {
            return 0;
        }

        return 1 + countNodes(node.left) + countNodes(node.right);
    }
}
