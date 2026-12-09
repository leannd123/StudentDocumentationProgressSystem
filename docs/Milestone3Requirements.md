
# Milestone 3 Requirements Update

## Student Documentation & Progress System

## Previous Milestone Feedback

Milestone 1 received a score of 30/30 with no requested revisions. Milestone 2 has not been graded at the time of this update. Development has continued using the requirements established in the previous milestones.

## Functional Requirements

| ID | Requirement | Status | Progress |
|---|---|---|---|
| FR-01 | Manage Student Records | Partially Implemented | Student information can be created, validated, updated, and searched by ID. A complete student management collection is still needed. |
| FR-02 | Add Student Documentation | Implemented | Documentation records include a student, date, content area, skill, notes, rating, and optional media reference. |
| FR-03 | Search Documentation | Partially Implemented | Documentation can be retrieved by ID. Searching by student name, content area, and skill is planned. |
| FR-04 | Sort Documentation | Planned | Sorting will be implemented in a future milestone. |
| FR-05 | Track Student Progress | Partially Implemented | Ratings can be updated and an overall average rating can be calculated. Individual progress tracking across date ranges is still planned. |
| FR-06 | Organize Content Areas and Skills | Partially Implemented | Content areas and skills are represented in documentation records. Additional organization features are planned. |

## Quality Requirements

| ID | Requirement | Status | Progress |
|---|---|---|---|
| QR-01 | Data Validation | Partially Implemented | Constructors and setters validate required information and ratings. Duplicate documentation IDs are rejected. Duplicate student ID prevention still needs to be implemented. |
| QR-02 | Performance | Planned | A resizable array supports collection growth. Performance testing with at least 1,000 student records has not been completed. |
| QR-03 | Privacy | Implemented | Fictional student information is used for testing and demonstrations. |
| QR-04 | Java Compatibility and Maintainability | In Progress | The project uses Java 21, BlueJ, separate classes, private attributes, and automated tests. |

## Domain Model and Requirement Connections

| Class | Related Requirements |
|---|---|
| Student | FR-01 |
| ContentArea | FR-06 |
| Documentation | FR-02, FR-05 |
| DocumentationCollection | FR-02, FR-03, FR-05 |
| StudentSearch | FR-01 |

## Current Limitations

The application currently stores documentation in memory. Sorting, advanced searching, individual progress reports, and permanent data storage are not yet implemented.

The original requirements established in Milestone 2 remain unchanged.
