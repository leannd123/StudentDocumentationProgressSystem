
# Student Documentation & Progress System

## Project Description

This Java application helps educators organize student documentation and track student progress over time.

## Problem

Educators have to keep track of a lot of student documentation over time. This can make it difficult to keep observations organized and review a student's progress when it is time to rate their skills. This system keeps that information organized in one place.

## Intended Users

This project is intended for teachers and other educators who document and assess student learning and development.

## Current Development Status

**Milestone 3: Domain Model and Sequential Data Storage**

- Milestone 1 was completed with a grade of 30/30 and no required revisions.
- Milestone 2 added requirements, a sequential search algorithm for finding students by ID, eight JUnit 5 tests, a complexity analysis, and a performance measurement plan.
- Milestone 3 adds domain model classes, a resizable array collection for documentation records, a class diagram, a console demonstration, and additional automated tests.
- All 34 automated tests pass.

## Development Environment

- Java 21
- BlueJ 6.0.0
- JUnit 5
- GitHub

## Project Structure

- `src/`: Java source code for the application.
- `test/`: Automated JUnit 5 tests.
- `docs/`: Requirements, algorithm documentation, testing documentation, complexity analysis, performance plan, class diagram, and design rationale.
- `README.md`: Project overview and development progress.

## Current Java Classes

### Domain Model

- `Student.java`: Stores a student's ID, name, age, school, and class name. Validates required student information.
- `ContentArea.java`: Stores a learning area's ID, name, and description, such as Mathematics.
- `Documentation.java`: Stores an observation record containing an ID, student, content area, date, skill, notes, rating from 1 to 10, and an optional media reference.

### Data Storage

- `DocumentationCollection.java`: Stores documentation records in order using a resizable array.

### Algorithm and Application

- `StudentSearch.java`: Searches an array of students by ID using the sequential search algorithm from Milestone 2.
- `StudentDocumentationApp.java`: Console application that demonstrates the classes and collection operations working together.

### Tests

- `StudentSearchTest.java`: Eight tests for sequential search.
- `DomainModelTest.java`: Seventeen tests for Student, ContentArea, Documentation, and basic collection behavior.
- `DocumentationCollectionTest.java`: Nine tests for collection operations.

## Resizable Array Implementation

DocumentationCollection stores records in a Documentation array with a separate size counter.

- The array starts with a capacity of 10.
- When the array is full, ensureCapacity() creates an array twice as large and copies the existing records into it.
- Records remain in the order they were added.
- Removing a record shifts later records one position to the left and clears the unused array position.
- Index validation uses the current collection size rather than the array capacity.
- Duplicate documentation IDs and null records are rejected.

## Supported Documentation Operations

| Operation | Description |
|---|---|
| `add(documentation)` | Adds a record. Rejects null records and duplicate IDs. |
| `get(index)` | Returns the record at a specified position. Throws IndexOutOfBoundsException for an invalid index. |
| `findById(id)` | Returns the matching record or null if no matching record exists. |
| `updateRating(id, rating)` | Updates the rating of an existing record. Returns false if the ID is not found. Rejects ratings outside 1 to 10 when a matching record exists. |
| `remove(id)` | Removes a record by ID. Returns false if the ID is not found. |
| `displayRecords()` | Displays all stored records or a message if the collection is empty. |
| `calculateAverageRating()` | Returns the average rating as a double or 0.0 if the collection is empty. |
| `size()` | Returns the number of stored records. |
| `isEmpty()` | Returns whether the collection is empty. |

## Baseline Algorithm

The student search algorithm uses sequential search to find a student by ID. It checks each student in order and returns the first matching student or null if no match is found.

The method throws IllegalArgumentException if the supplied array is null or the target ID is zero or less.

For this algorithm, n represents the number of elements in the student array.

- Best case: O(1)
- Average case: O(n)
- Worst case: O(n)
- Auxiliary space: O(1)

The original algorithm from Milestone 2 was retained and integrated into the Milestone 3 application demonstration.

## Complexity Summary

For DocumentationCollection, n represents the number of documentation records currently stored.

| Operation | Best Case | Worst Case |
|---|---|---|
| size() | O(1) | O(1) |
| isEmpty() | O(1) | O(1) |
| get() | O(1) | O(1) |
| add() successful | O(n) | O(n) |
| findById() | O(1) | O(n) |
| updateRating() | O(1) | O(n) |
| remove() successful | O(n) | O(n) |
| displayRecords() | O(1) if empty | O(n) |
| calculateAverageRating() | O(1) if empty | O(n) |

Successful additions require checking existing documentation IDs for duplicates. Although appending to the underlying resizable array has an amortized cost of O(1), the complete add operation has linear time complexity.

Most operations require O(1) auxiliary space. Resizing temporarily requires O(n) auxiliary space.

See the Milestone 3 Complexity Analysis for additional explanations.

## Testing

The application has 34 automated JUnit 5 tests. All 34 tests passed in BlueJ with zero errors and zero failures.

| Test Class | Number of Tests | Result |
|---|---|---|
| StudentSearchTest | 8 | Passed |
| DomainModelTest | 17 | Passed |
| DocumentationCollectionTest | 9 | Passed |
| **Total** | **34** | **All Passed** |

The tests cover:

- Valid and invalid object construction.
- Student and documentation updates.
- Rating validation.
- Sequential searching.
- Adding and retrieving records.
- Duplicate documentation IDs.
- Invalid collection indexes.
- Removing records while maintaining their order.
- Array resizing.
- Empty collections.
- Average rating calculations.

Fictional student information is used in the tests and application demonstration.

## Performance Measurement Plan

I plan to test the student search algorithm using datasets of 100, 500, 1,000, 5,000, and 10,000 students.

I will measure the number of comparisons and execution time for different search situations, repeating each test ten times.

Actual performance measurements have not been collected yet.

## How to Run

### Run the Application

1. Open the project in BlueJ. If starting from the GitHub source files, create a BlueJ project and import the Java files from the src folder.
2. Make sure all six application source files are included in the project.
3. Click Compile.
4. Right-click StudentDocumentationApp.
5. Select void main(String[] args).
6. Accept the default arguments and run the application.

The BlueJ terminal will display the application demonstration, including:

- Creating student and content area objects.
- Adding documentation records.
- Displaying stored documentation.
- Retrieving records by index and ID.
- Updating a documentation rating.
- Calculating the average rating.
- Removing a documentation record.
- Searching for a student by ID.

### Run the Tests

1. Make sure the three JUnit 5 test classes from the test folder are included in the BlueJ project.
2. Compile the project.
3. Right-click each test class and select Test All, or use the Run Tests option to run all test classes.
4. Verify that all 34 tests pass with zero errors and zero failures.

## Milestone 3 Documentation

- [Requirements Update](docs/Milestone3Requirements.md)
- [Design Rationale](docs/Milestone3DesignRationale.md)
- [Complexity Analysis](docs/Milestone3ComplexityAnalysis.md)
- [Class Diagram](docs/Milestone3ClassDiagram.drawio.png)
- [Editable Class Diagram](docs/Milestone3ClassDiagram.drawio)

## Current Limitations

- The application currently uses a console demonstration with sample data rather than an interactive menu.
- Records are stored in memory and are not retained when the application closes.
- Students are stored in a standard array rather than a resizable student collection.
- Duplicate student IDs are not yet checked by a student collection.
- Searching by ID requires a sequential search.
- The documentation array does not shrink after records are removed.
- Dates are stored as text and are not checked for a valid calendar date.
- Documentation.toString() currently displays only the documentation ID, student name, and content area.
- StudentSearch assumes that the supplied array does not contain null elements.
- Performance measurements have not been collected yet.

## Future Development

Future development may include:

- A separate collection for student records.
- Additional search options.
- Sorting documentation records.
- Tracking individual student progress across date ranges.
- Improved documentation output.
- Permanent data storage.
- An interactive user interface.

## Author

LeAnn Johnson

