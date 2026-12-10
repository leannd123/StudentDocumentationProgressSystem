
# Milestone 3 Design Rationale

**Project:** Student Documentation & Progress System  
**Author:** LeAnn Johnson  
**Version:** 3.0

This document explains the design choices behind the Milestone 3 domain model and sequential data storage.

## 1. Responsibilities of Each Class

| Class | Responsibility |
|---|---|
| Student | Stores student information, including ID, name, age, school, and class name. Validates student information. |
| ContentArea | Stores the ID, name, and description of a learning area, such as Mathematics or Social Emotional. |
| Documentation | Stores an observation record containing a documentation ID, student, content area, date, skill, notes, rating, and optional media reference. |
| DocumentationCollection | Stores documentation records and provides operations for adding, retrieving, searching, updating, removing, displaying, and calculating average ratings. |
| StudentSearch | Retains the search algorithm from Milestone 2, which finds a student by ID in an array of Student objects. |
| StudentDocumentationApp | Demonstrates how the classes and collection operations work together. |
| Test Classes | StudentSearchTest, DomainModelTest, and DocumentationCollectionTest verify the functionality of the application using JUnit 5. |

Each class has a specific responsibility. The domain classes represent the information, the collection manages storage, and the application demonstrates their functionality.

## 2. Separation of Student Information and Documentation

Student information and documentation are stored separately because one student can have multiple documentation records.

- Separating the information prevents unnecessary duplication. In the application demonstration, Emma has two documentation records without requiring her student information to be stored twice.
- Student information can be updated in one place. Documentation records referencing the same Student object will reflect those changes.
- Each class has different validation requirements. Students require valid identification and classroom information, while documentation records require observation information and a rating between 1 and 10.
- Documentation references Student and ContentArea objects rather than creating copies of their information.
- Keeping Student as a separate class allows the original student search algorithm to continue working.

This organization makes the application easier to maintain, test, and expand.

## 3. Encapsulation and Data Validation

All attributes in the domain classes are private. Constructors, getters, and controlled setters are used to manage access to the information.

Constructor validation prevents objects from being created with values that violate the established validation rules. For example, Documentation rejects:

- Documentation IDs of zero or less.
- Missing student or content area references.
- Null or blank dates, skills, or notes.
- Ratings outside the range of 1 to 10.

Invalid values result in an IllegalArgumentException with a message explaining the problem.

Setters also validate information before changing existing values. For example, attempting to change a rating to 11 results in an exception without replacing the previous valid rating.

Identification numbers are declared final and cannot be changed after an object is created.

Media references are optional because not every observation will include a picture or video.

DocumentationCollection also protects the stored information by:

- Rejecting null documentation records.
- Rejecting duplicate documentation IDs.
- Checking index values against the current collection size.
- Maintaining the order of records after removal.
- Clearing unused array positions after records are removed.

Automated tests verify valid construction, invalid values, controlled updates, and collection behavior.

## 4. Sequential Data Structure Selection

I selected a resizable array for DocumentationCollection. The array starts with a capacity of 10 and doubles when additional storage is needed.

### Reasons for Selecting a Resizable Array

- Records can be retrieved directly by index in O(1) time.
- An array and a size counter provide a straightforward way to manage stored records.
- Doubling the array capacity reduces how frequently resizing is required.
- Appending to the underlying array has an amortized cost of O(1), excluding duplicate ID validation.
- The implementation builds on the array resizing, shifting, and index validation concepts covered in Assignment 3.12.
- A linked list would still require a linear search to locate documentation by ID.

### Trade-Offs

| Operation | Time Complexity | Explanation |
|---|---|---|
| size and isEmpty | O(1) | Direct access to the size variable. |
| get | O(1) | Direct access to an array position. |
| add | O(n) | Existing records must be checked for duplicate IDs. Resizing may also be required. |
| findById | O(n) | Records are searched sequentially. |
| updateRating | O(n) | The record must be located before its rating can be updated. |
| remove | O(n) | The record must be located, and remaining records may need to be shifted. |
| displayRecords | O(n) | Each stored record is visited. |
| calculateAverageRating | O(n) | Each stored rating is included in the calculation. |

Removing records and resizing the array can require additional processing. However, for the expected size of data in this project, the simplicity and direct indexed access make a resizable array an appropriate choice.

Performance testing has not yet been completed.

## 5. Integration of the Original Search Algorithm

The StudentSearch class from Milestone 2 was retained without changing its original sequential search algorithm.

The findStudentById method checks Student objects in order until it finds a matching ID. If no matching student is found, it returns null.

The updated Student class continues to provide the getStudentId method required by the original search algorithm.

In the Milestone 3 application demonstration, an array containing two students is created. Searching for student ID 102 successfully returns Noah's information.

The eight original StudentSearchTest tests continue to pass alongside the 26 new domain model and collection tests.

The DocumentationCollection class also uses sequential searching to locate documentation records by ID. This maintains consistency with the searching concepts introduced in Milestone 2.

## 6. Potential Improvements for Future Milestones

Potential improvements to the application include:

- Expanding documentation output to include dates, skills, notes, and ratings.
- Creating a separate resizable collection for student records.
- Adding search options for student names, content areas, and skills.
- Implementing sorting operations.
- Exploring more efficient searching methods as the amount of stored information increases.
- Improving date validation and supporting progress tracking across date ranges.
- Adding permanent data storage so records are retained when the application closes.
- Developing an interactive menu for managing student documentation.
- Adding more automated tests for additional boundary cases.
- Exploring a shared collection interface to compare different sequential data structures.

The current implementation establishes the foundation needed to support these improvements in future milestones.
