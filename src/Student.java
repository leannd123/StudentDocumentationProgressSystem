
/**
 * Represents a student and stores their personal
 * and classroom information.
 *
 * @author LeAnn Johnson
 * @version 3.0
 */
public class Student
{
    private final int studentId;
    private String name;
    private int age;
    private String school;
    private String className;

    /**
     * Creates a student with validated information.
     *
     * @param studentId the student's identification number
     * @param name the student's name
     * @param age the student's age
     * @param school the student's school
     * @param className the student's classroom
     * @throws IllegalArgumentException if the ID or age is invalid,
     *         or required information is null or blank
     */
    public Student(int studentId, String name, int age,
                   String school, String className)
    {
        if (studentId <= 0)
        {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Student name is required");
        }

        if (age < 0)
        {
            throw new IllegalArgumentException("Invalid student age");
        }

        if (school == null || school.isBlank())
        {
            throw new IllegalArgumentException("School is required");
        }

        if (className == null || className.isBlank())
        {
            throw new IllegalArgumentException("Class name is required");
        }

        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.school = school;
        this.className = className;
    }

    /**
     * @return the student's identification number
     */
    public int getStudentId()
    {
        return studentId;
    }

    /**
     * @return the student's name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the student's age
     */
    public int getAge()
    {
        return age;
    }

    /**
     * @return the student's school
     */
    public String getSchool()
    {
        return school;
    }

    /**
     * @return the student's classroom name
     */
    public String getClassName()
    {
        return className;
    }

    /**
     * Updates the student's age.
     *
     * @param age the student's new age
     * @throws IllegalArgumentException if the age is negative
     */
    public void setAge(int age)
    {
        if (age < 0)
        {
            throw new IllegalArgumentException("Invalid student age");
        }

        this.age = age;
    }

    /**
     * Updates the student's name.
     *
     * @param name the student's new name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name)
    {
        if (name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Student name is required");
        }

        this.name = name;
    }

    /**
     * Updates the student's school.
     *
     * @param school the student's new school
     * @throws IllegalArgumentException if the school is null or blank
     */
    public void setSchool(String school)
    {
        if (school == null || school.isBlank())
        {
            throw new IllegalArgumentException("School is required");
        }

        this.school = school;
    }

    /**
     * Updates the student's classroom.
     *
     * @param className the student's new classroom name
     * @throws IllegalArgumentException if the class name is null or blank
     */
    public void setClassName(String className)
    {
        if (className == null || className.isBlank())
        {
            throw new IllegalArgumentException("Class name is required");
        }

        this.className = className;
    }

    /**
     * Returns a readable summary of the student's information.
     *
     * @return the student's ID, name, age, school, and classroom
     */
    @Override
    public String toString()
    {
        return "Student ID: " + studentId
            + ", Name: " + name
            + ", Age: " + age
            + ", School: " + school
            + ", Class: " + className;
    }
}
