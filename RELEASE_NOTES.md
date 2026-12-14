# v1.0-rc1 — Student Documentation & Progress System

December 14, 2026 | CSC 223 | LeAnn Johnson

## Changes
- Integrated coordinator and system validator; recovery of derived indexes and priority entries.
- Added 18 integration, validation and recovery tests; 134 total tests passed in BlueJ.
- Compared earlier linear lookup with the existing hash index at five input sizes; preserved raw results and charts.

## Run and verify
Use Java 21, BlueJ 6.0.0 and JUnit 5. Import source and test files into a BlueJ project, compile, run all tests, then run IntegratedSystemDemo.main. Follow README for detailed instructions and experiments. Local fresh-copy evidence is in docs. Repository-based checkout has not been independently verified.

## Limitations
Legacy console menu does not use the coordinator. Direct inner-structure changes can create inconsistency. Tree is unbalanced; no persistent storage or production privacy controls. See docs/Milestone10_ReleaseReview.md and docs/Milestone10Report.docx.

Implementation/evidence snapshot: f622174. This document is the version marker; a matching GitHub tag may be created after committing the final documentation.
