
/**
 * Represents a learning area used to organize
 * student documentation records.
 *
 * @author LeAnn Johnson
 * @version 3.0
 */
public class ContentArea
{
    private final int contentAreaId;
    private String name;
    private String description;

    /**
     * Creates a content area with validated information.
     *
     * @param contentAreaId the identification number of the content area
     * @param name the name of the learning area
     * @param description an optional description of the learning area
     * @throws IllegalArgumentException if the ID is invalid
     *         or the name is null or blank
     */
    public ContentArea(int contentAreaId, String name,
                       String description)
    {
        if (contentAreaId <= 0)
        {
            throw new IllegalArgumentException("Invalid content area ID");
        }

        if (name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Content area name is required");
        }

        this.contentAreaId = contentAreaId;
        this.name = name;
        this.description = description;
    }

    /**
     * @return the identification number of the content area
     */
    public int getContentAreaId()
    {
        return contentAreaId;
    }

    /**
     * @return the name of the content area
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the description of the content area, which may be null
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * Updates the name of the content area.
     *
     * @param name the new content area name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name)
    {
        if (name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Content area name is required");
        }

        this.name = name;
    }

    /**
     * Updates the optional description of the content area.
     *
     * @param description the new description, which may be null
     */
    public void setDescription(String description)
    {
        this.description = description;
    }

    /**
     * Returns a readable summary of the content area.
     *
     * @return the content area ID, name, and description
     */
    @Override
    public String toString()
    {
        return "Content Area ID: " + contentAreaId
            + ", Name: " + name
            + ", Description: " + description;
    }
}
