/**
 * One problem found by the system validator.
 *
 * @param code a stable issue code, such as INDEX_MISSING_RECORD
 * @param component the part of the system that has the problem
 * @param recordId the affected documentation ID or relationship, or
 *        "none" when the issue is not about one record
 * @param message a readable explanation
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public record ValidationIssue(String code, String component,
                              String recordId, String message)
{
    /**
     * @return one line describing the issue
     */
    @Override
    public String toString()
    {
        return code + " [" + component + "] " + recordId + ": " + message;
    }
}
