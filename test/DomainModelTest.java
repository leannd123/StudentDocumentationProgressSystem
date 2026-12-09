import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DomainModelTest
{
    private Student student;
    private ContentArea contentArea;
    private Documentation documentation;

    @BeforeEach
    public void setUp()
    {
        student = new Student(101, "Emma", 4, "Oak School", "Class A");
        contentArea = new ContentArea(1, "Mathematics", "Counting skills");
        documentation = new Documentation(1001, student, contentArea,
                "2026-11-29", "Counting", "Counted five objects", 7, null);
    }

    // ---------- Student ----------

    @Test
    public void validStudentConstruction()
    {
        assertEquals(101, student.getStudentId());
        assertEquals("Emma", student.getName());
        assertEquals(4, student.getAge());
        assertEquals("Oak School", student.getSchool());
        assertEquals("Class A", student.getClassName());
    }

    @Test
    public void invalidStudentId()
    {
        assertThrows(IllegalArgumentException.class, () -> {
            new Student(0, "Emma", 4, "Oak School", "Class A");
        });
    }

    @Test
    public void updateStudentName()
    {
        student.setName("Noah");
        assertEquals("Noah", student.getName());
    }

    @Test
    public void blankStudentNameRejectedAndOldNameKept()
    {
        assertThrows(IllegalArgumentException.class,
                () -> student.setName("   "));
        assertEquals("Emma", student.getName());
    }

    // ---------- ContentArea ----------

    @Test
    public void validContentAreaConstruction()
    {
        assertEquals(1, contentArea.getContentAreaId());
        assertEquals("Mathematics", contentArea.getName());
        assertEquals("Counting skills", contentArea.getDescription());
    }

    @Test
    public void invalidContentAreaId()
    {
        assertThrows(IllegalArgumentException.class, () -> {
            new ContentArea(0, "Mathematics", "Counting skills");
        });
    }

    @Test
    public void updateContentAreaDescription()
    {
        contentArea.setDescription("Number sense");
        assertEquals("Number sense", contentArea.getDescription());
    }

    // ---------- Documentation ----------

    @Test
    public void documentationStoresConstructorValues()
    {
        assertEquals(1001, documentation.getDocumentationId());
        assertSame(student, documentation.getStudent());
        assertSame(contentArea, documentation.getContentArea());
        assertEquals("2026-11-29", documentation.getDate());
        assertEquals("Counting", documentation.getSkill());
        assertEquals("Counted five objects", documentation.getNotes());
        assertEquals(7, documentation.getRating());
        assertNull(documentation.getMediaReference());
    }

    @Test
    public void invalidDocumentationIdThrows()
    {
        assertThrows(IllegalArgumentException.class, () -> {
            new Documentation(0, student, contentArea, "2026-11-29",
                    "Counting", "Notes", 7, null);
        });
    }

    @Test
    public void nullStudentThrows()
    {
        assertThrows(IllegalArgumentException.class, () -> {
            new Documentation(1001, null, contentArea, "2026-11-29",
                    "Counting", "Notes", 7, null);
        });
    }

    @Test
    public void ratingBoundariesAreEnforced()
    {
        documentation.setRating(1);
        assertEquals(1, documentation.getRating());
        documentation.setRating(10);
        assertEquals(10, documentation.getRating());

        assertThrows(IllegalArgumentException.class,
                () -> documentation.setRating(0));
        assertThrows(IllegalArgumentException.class,
                () -> documentation.setRating(11));
        assertEquals(10, documentation.getRating());
    }

    @Test
    public void blankSkillRejectedAndOldValueKept()
    {
        assertThrows(IllegalArgumentException.class,
                () -> documentation.setSkill(""));
        assertEquals("Counting", documentation.getSkill());
    }

    @Test
    public void mediaReferenceAcceptsNull()
    {
        documentation.setMediaReference("photo.jpg");
        assertEquals("photo.jpg", documentation.getMediaReference());
        documentation.setMediaReference(null);
        assertNull(documentation.getMediaReference());
    }

    @Test
    public void toStringShowsIdStudentAndContentArea()
    {
        assertEquals(
            "Documentation ID: 1001, Student: Emma, Content Area: Mathematics",
            documentation.toString());
    }

    // ---------- Collection ----------

    @Test
    public void collectionAddAndFind()
    {
        DocumentationCollection collection = new DocumentationCollection();
        collection.add(documentation);
        assertEquals(1, collection.size());
        assertSame(documentation, collection.findById(1001));
        assertNull(collection.findById(9999));
    }

    @Test
    public void collectionRejectsDuplicateId()
    {
        DocumentationCollection collection = new DocumentationCollection();
        collection.add(documentation);
        assertThrows(IllegalArgumentException.class,
                () -> collection.add(documentation));
        assertEquals(1, collection.size());
    }

    @Test
    public void collectionRemoveAndAverage()
    {
        DocumentationCollection collection = new DocumentationCollection();
        collection.add(documentation); // rating 7
        collection.add(new Documentation(1002, student, contentArea,
                "2026-11-29", "Sorting", "Sorted shapes", 8, null));
        assertEquals(7.5, collection.calculateAverageRating(), 0.001);

        assertTrue(collection.remove(1001));
        assertEquals(1, collection.size());
        assertEquals(8.0, collection.calculateAverageRating(), 0.001);
    }
}