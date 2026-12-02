# Development log

## 2026-12-02
- Recorded the approved scope and a four-PR implementation sequence before adding application code.
- Downloaded Gradle 8.14 from its official distribution endpoint and verified its published SHA-256. Generated the wrapper using JDK 17.
- PR 1: added domain tests and minimal API stubs; observed two assertion failures for absent validation and duplicate-ID guards. Implemented those rules and reran both tests successfully.
- Chose immutable records and a hash-map collection so edits validate before replacement. JSON persistence and command handling follow in separate reviewed features.

AI tools assisted with implementation, testing, and documentation preparation.
