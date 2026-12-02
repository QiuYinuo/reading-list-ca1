# Reading List Manager: approved design

Student: Qiu Yinuo (202583930015). Course: Software Development Tools.

## Scope
A Kotlin CLI on JDK 17 with a committed Gradle Wrapper and pinned dependencies. Commands add, edit, remove, list, search, progress, rate, next and stats manage books. Book fields include a stable ID, title, author, total/read pages, reading status, priority, optional planned date and rating. Validate blank names, numerical ranges, dates, missing IDs and command arguments; errors are clear with nonzero exit status.

## Architecture
Separate command parsing, domain service and JSON persistence. A hash map indexes books by ID; a priority queue orders unfinished books by priority then planned date and stable ID. Persist JSON with schema validation and safe replacement; corrupted data must never silently reset. Isolated data paths allow tests and demonstrations without changing real records.

## Verification
Tests cover domain rules, CLI parsing and persisted round trips, invalid/corrupted inputs and recommendation ordering. Gradle build runs tests and static analysis; coverage is a build task. README documents architecture, build/run, evidence and reflection. No unresolved analysis findings; justify any suppression.

## Delivery and development
Use QiuYinuo/reading-list-ca1, public, with at least four real feature branches and pull requests merged incrementally. Record actual development decisions as they occur, without inventing earlier weeks. Deliver English Markdown and PDF report, repository URL and final version tag/release links inside report. Clean-clone build must pass. Provide a ten-minute demonstration guide; student performs the live assessed demonstration.

## Disclosure
AI tools assisted with implementation, testing, and report preparation.

## Feature sequence
1. Reproducible toolchain and domain book validation, hash-map collection.
2. JSON storage and persistence tests.
3. CLI commands, progress, rating and parsing tests.
4. Recommendation queue, search/statistics, coverage/analysis and delivery documentation.
