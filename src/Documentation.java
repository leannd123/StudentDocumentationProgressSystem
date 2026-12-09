public class Documentation
{
    private final int documentationId;
    private Student student;
    private ContentArea contentArea;
    private String date;
    private String skill;
    private String notes;
    private int rating;
    private String mediaReference;

    public Documentation(int documentationId, Student student,
                         ContentArea contentArea, String date,
                         String skill, String notes, int rating,
                         String mediaReference)
    {
        if (documentationId <= 0)
        {
            throw new IllegalArgumentException("Invalid documentation ID");
        }

        if (student == null)
        {
            throw new IllegalArgumentException("Student is required");
        }

        if (contentArea == null)
        {
            throw new IllegalArgumentException("Content area is required");
        }

        if (date == null || date.isBlank())
        {
            throw new IllegalArgumentException("Date is required");
        }

        if (skill == null || skill.isBlank())
        {
            throw new IllegalArgumentException("Skill is required");
        }

        if (notes == null || notes.isBlank())
        {
            throw new IllegalArgumentException("Notes are required");
        }

        if (rating < 1 || rating > 10)
        {
            throw new IllegalArgumentException("Rating must be between 1 and 10");
        }

        this.documentationId = documentationId;
        this.student = student;
        this.contentArea = contentArea;
        this.date = date;
        this.skill = skill;
        this.notes = notes;
        this.rating = rating;
        this.mediaReference = mediaReference;
    }

    public int getDocumentationId()
    {
        return documentationId;
    }

    public Student getStudent()
    {
        return student;
    }

    public ContentArea getContentArea()
    {
        return contentArea;
    }

    public String getDate()
    {
        return date;
    }

    public String getSkill()
    {
        return skill;
    }

    public String getNotes()
    {
        return notes;
    }

    public int getRating()
    {
        return rating;
    }

    public String getMediaReference()
    {
        return mediaReference;
    }

    public void setDate(String date)
    {
        if (date == null || date.isBlank())
        {
            throw new IllegalArgumentException("Date is required");
        }

        this.date = date;
    }

    public void setSkill(String skill)
    {
        if (skill == null || skill.isBlank())
        {
            throw new IllegalArgumentException("Skill is required");
        }

        this.skill = skill;
    }

    public void setNotes(String notes)
    {
        if (notes == null || notes.isBlank())
        {
            throw new IllegalArgumentException("Notes are required");
        }

        this.notes = notes;
    }

    public void setRating(int rating)
    {
        if (rating < 1 || rating > 10)
        {
            throw new IllegalArgumentException("Rating must be between 1 and 10");
        }

        this.rating = rating;
    }
        public void setMediaReference(String mediaReference)
    {
        this.mediaReference = mediaReference;
    }
    @Override
public String toString()
{
    return "Documentation ID: " + documentationId
        + ", Student: " + student.getName()
        + ", Content Area: " + contentArea.getName();
}
}