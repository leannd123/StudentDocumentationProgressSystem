public class ContentArea
{
    private final int contentAreaId;
    private String name;
    private String description;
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
public int getContentAreaId()
{
    return contentAreaId;
}

public String getName()
{
    return name;
}

public String getDescription()
{
    return description;
}
public void setName(String name)
{
    if (name == null || name.isBlank())
    {
        throw new IllegalArgumentException("Content area name is required");
    }

    this.name = name;
}

public void setDescription(String description)
{
    this.description = description;
}
@Override
public String toString()
{
    return "Content Area ID: " + contentAreaId
        + ", Name: " + name
        + ", Description: " + description;
}
}