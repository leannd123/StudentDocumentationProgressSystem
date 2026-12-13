
/**
 * Represents a student observation record containing
 * information about learning and development.
 *
 * @author LeAnn Johnson
 * @version 4.0
 */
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
    private ReviewStatus reviewStatus;

    /**
     * Creates a documentation record with validated information.
     * The record starts with the status NOT_SUBMITTED.
     *
     * @param documentationId the unique documentation ID
     * @param student the student being observed
     * @param contentArea the learning area being documented
     * @param date the date of the observation
     * @param skill the skill being observed
     * @param notes the observation notes
     * @param rating the rating between 1 and 10
     * @param mediaReference an optional picture or video reference
     * @throws IllegalArgumentException if required information
     *         is missing or the ID or rating is invalid
     */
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
        this.reviewStatus = ReviewStatus.NOT_SUBMITTED;
    }

    /**
     * @return the documentation ID
     */
    public int getDocumentationId()
    {
        return documentationId;
    }

    /**
     * @return the student associated with the record
     */
    public Student getStudent()
    {
        return student;
    }

    /**
     * @return the content area associated with the record
     */
    public ContentArea getContentArea()
    {
        return contentArea;
    }

    /**
     * @return the observation date
     */
    public String getDate()
    {
        return date;
    }

    /**
     * @return the skill being documented
     */
    public String getSkill()
    {
        return skill;
    }

    /**
     * @return the observation notes
     */
    public String getNotes()
    {
        return notes;
    }

    /**
     * @return the current rating between 1 and 10
     */
    public int getRating()
    {
        return rating;
    }

    /**
     * @return the optional media reference, which may be null
     */
    public String getMediaReference()
    {
        return mediaReference;
    }

    /**
     * Updates the observation date.
     *
     * @param date the new observation date
     * @throws IllegalArgumentException if the date is null or blank
     */
    public void setDate(String date)
    {
        if (date == null || date.isBlank())
        {
            throw new IllegalArgumentException("Date is required");
        }

        this.date = date;
    }

    /**
     * Updates the skill being documented.
     *
     * @param skill the new skill
     * @throws IllegalArgumentException if the skill is null or blank
     */
    public void setSkill(String skill)
    {
        if (skill == null || skill.isBlank())
        {
            throw new IllegalArgumentException("Skill is required");
        }

        this.skill = skill;
    }

    /**
     * Updates the observation notes.
     *
     * @param notes the new observation notes
     * @throws IllegalArgumentException if the notes are null or blank
     */
    public void setNotes(String notes)
    {
        if (notes == null || notes.isBlank())
        {
            throw new IllegalArgumentException("Notes are required");
        }

        this.notes = notes;
    }

    /**
     * Updates the documentation rating after validating its range.
     *
     * @param rating the new rating between 1 and 10
     * @throws IllegalArgumentException if the rating is outside
     *         the range of 1 to 10
     */
    public void setRating(int rating)
    {
        if (rating < 1 || rating > 10)
        {
            throw new IllegalArgumentException("Rating must be between 1 and 10");
        }

        this.rating = rating;
    }

    /**
     * Updates the optional media reference.
     *
     * @param mediaReference the new media reference, or null
     *        if no media is associated with the record
     */
    public void setMediaReference(String mediaReference)
    {
        this.mediaReference = mediaReference;
    }

    /**
     * @return the current review status of the record
     */
    public ReviewStatus getReviewStatus()
    {
        return reviewStatus;
    }

    /**
     * Moves the record from NOT_SUBMITTED to PENDING.
     *
     * @throws IllegalStateException if the record is not NOT_SUBMITTED
     */
    public void submitForReview()
    {
        if (reviewStatus != ReviewStatus.NOT_SUBMITTED)
        {
            throw new IllegalStateException(
                "Only a record that has not been submitted can be submitted");
        }

        reviewStatus = ReviewStatus.PENDING;
    }

    /**
     * Moves the record from PENDING to REVIEWED.
     *
     * @throws IllegalStateException if the record is not PENDING
     */
    public void completeReview()
    {
        if (reviewStatus != ReviewStatus.PENDING)
        {
            throw new IllegalStateException(
                "Only a pending record can be reviewed");
        }

        reviewStatus = ReviewStatus.REVIEWED;
    }

    /**
     * Returns a readable summary of the documentation record.
     *
     * @return the documentation ID, student name, and content area name
     */
    @Override
    public String toString()
    {
        return "Documentation ID: " + documentationId
            + ", Student: " + student.getName()
            + ", Content Area: " + contentArea.getName();
    }
}
