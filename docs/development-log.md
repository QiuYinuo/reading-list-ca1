# Development log

## 2026-12-02
- Recorded the approved scope and a four-PR implementation sequence before adding application code.
- Downloaded Gradle 8.14 from its official distribution endpoint and verified its published SHA-256. Generated the wrapper using JDK 17.
- PR 1: added domain tests and minimal API stubs; observed two assertion failures for absent validation and duplicate-ID guards. Implemented those rules and reran both tests successfully.
- Chose immutable records and a hash-map collection so edits validate before replacement. JSON persistence and command handling follow in separate reviewed features.

AI tools assisted with implementation, testing, and documentation preparation.
- PR 2: three storage assertions failed before implementation. Added explicit JSON node type checks, schema/counter validation, duplicate-ID rejection and sibling-file atomic replacement. Six tests then passed. Persisted nextId is a high-water mark that the CLI will advance; deleting a book will not reset it. Missing files start empty; malformed existing files raise errors and retain their contents.
- PR 2 review identified that Jackson readTree defaults ignore trailing documents. Added a regression that failed, then enabled FAIL_ON_TRAILING_TOKENS and strict duplicate-key detection. Seven tests passed after the fix (02-trailing-red/green evidence).
- PR 3: added CLI workflow and invalid-input tests before implementation; all four new tests failed against the initial stub. Implemented add/edit/remove/list with status filtering, progress and rating, isolated --data paths and help independent of storage. Eleven tests passed, including delete/restart/add identity preservation and failed edits retaining original bytes.

- A GitHub fetch stalled during PR 3 synchronization; enabling the available local HTTP proxy allowed a fast-forward to the merged main. No history was recreated.

## 2026-12-03

- PR 4: recommendation/search/statistics tests first failed on unknown commands. Implemented a PriorityQueue ordered by priority/date/ID, search and aggregate statistics; empty result sets show `No books found.` Clean build, default detekt and JaCoCo passed. Added actual-JVM subprocess checks for exit codes, missing --data values, help and invalid storage paths. Final local suite: 17 tests, zero failures, line coverage 161/172 and branch coverage 170/214; subprocess Main execution is outside in-process coverage. No detekt suppressions or baseline were needed.

- Final self-review caught a sentinel-date tie: an undated book could precede a book planned for 9999-12-31. A failing boundary regression led to explicit null-last ordering and LocalDate comparisons. Updated verification: 18 tests pass, 162/173 lines (93.64%), 170/214 branches (79.44%), zero detekt findings.

- Final delivery verification: cloned the merged public repository into a new directory, ran clean build/tests/analysis/coverage/installDist, and exercised the installed launcher in separate processes. Invalid progress and trailing JSON preserved file contents, and removed IDs were not reused. Prepared the English Markdown assessment report and its PDF export for version 1.0.0.
