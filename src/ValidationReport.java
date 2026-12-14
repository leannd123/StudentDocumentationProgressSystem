import java.util.List;

/**
 * The structured result of a full system validation: whether the system
 * is valid and a list of issues. A report is a fixed snapshot.
 *
 * @author LeAnn Johnson
 * @version 10.0
 */
public class ValidationReport
{
    private final List<ValidationIssue> issues;

    /**
     * Creates a report from a list of issues.
     *
     * @param issues the issues found (an empty list means valid)
     */
    public ValidationReport(List<ValidationIssue> issues)
    {
        this.issues = List.copyOf(issues);
    }

    /**
     * @return true if no issue was found
     */
    public boolean isValid()
    {
        return issues.isEmpty();
    }

    /**
     * @return the issues found (unmodifiable)
     */
    public List<ValidationIssue> issues()
    {
        return issues;
    }

    /**
     * @param code an issue code
     * @return true if at least one issue has this code
     */
    public boolean hasCode(String code)
    {
        for (ValidationIssue issue : issues)
        {
            if (issue.code().equals(code))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * @return "VALID" or "INVALID" followed by one line per issue
     */
    @Override
    public String toString()
    {
        if (issues.isEmpty())
        {
            return "VALID (0 issues)";
        }

        StringBuilder text =
            new StringBuilder("INVALID (" + issues.size() + " issues)");

        for (ValidationIssue issue : issues)
        {
            text.append(System.lineSeparator()).append("  ").append(issue);
        }

        return text.toString();
    }
}
