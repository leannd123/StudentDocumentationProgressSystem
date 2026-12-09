public class Student
{
    private final int studentId;
    private String name;
    private int age;
    private String school;
    private String className;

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

    public int getStudentId()
    {
        return studentId;
    }

    public String getName()
    {
        return name;
    }

    public int getAge()
    {
        return age;
    }

    public String getSchool()
    {
        return school;
    }

    public String getClassName()
    {
        return className;
    }
    public void setAge(int age)
{
    if (age < 0)
    {
        throw new IllegalArgumentException("Invalid student age");
    }

    this.age = age;
}
public void setName(String name)
{
    if (name == null || name.isBlank())
    {
        throw new IllegalArgumentException("Student name is required");
    }

    this.name = name;
}
public void setSchool(String school)
{
    if (school == null || school.isBlank())
    {
        throw new IllegalArgumentException("School is required");
    }

    this.school = school;
}
public void setClassName(String className)
{
    if (className == null || className.isBlank())
    {
        throw new IllegalArgumentException("Class name is required");
    }

    this.className = className;
}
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