# Reading List Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build the approved Kotlin reading-list CLI with durable storage and four reviewed feature PRs.

**Architecture:** A Book value type validates records. A Library owns a hash map; JsonStore validates and atomically replaces a versioned document. Cli parses commands and delegates to Library. Recommendations use a priority queue.

**Tech Stack:** JDK 17, Kotlin 2.2.21, Gradle 8.14, JUnit Jupiter, Jackson JSON, detekt and JaCoCo pinned in Gradle.

## Task 1: Domain and reproducible build
Files: build.gradle.kts, settings.gradle.kts, gradle/wrapper/*, src/main/kotlin/reading/Book.kt, Library.kt, src/test/kotlin/reading/LibraryTest.kt.
- [ ] Create branch feature/domain and Gradle build with wrapper.
- [ ] Test valid books, invalid blank title/author, page and priority bounds, duplicate IDs, edit/remove/missing IDs. Example assertion: `assertThrows<IllegalArgumentException> { Book(1, "", "Author", 100) }`.
- [ ] Run `./gradlew test` and retain expected missing-domain failure evidence.
- [ ] Implement immutable Book and hash-map Library with require-based validation and deterministic ID allocation.
- [ ] Run `./gradlew test`, commit, push, open PR, obtain parent review, merge.

## Task 2: Durable JSON storage
Files: src/main/kotlin/reading/JsonStore.kt, src/test/kotlin/reading/JsonStoreTest.kt.
- [ ] Create branch feature/storage.
- [ ] Test absent file, Unicode round trip, malformed JSON, unsupported schema and duplicate IDs with temporary directories. Example: `assertEquals(books, store.load())` after saving books.
- [ ] Run `./gradlew test` and retain missing-store failure evidence.
- [ ] Implement schemaVersion=1 document and temporary sibling file followed by atomic replacement, preserving corrupt input on failure.
- [ ] Run tests, commit, push, open PR, obtain parent review, merge.

## Task 3: CLI workflow
Files: src/main/kotlin/reading/Cli.kt, Main.kt, src/test/kotlin/reading/CliTest.kt.
- [ ] Create branch feature/cli.
- [ ] Test add, edit, remove, list, progress and rate; wrong arity, nonnumeric values, invalid dates, absent IDs and persistence across calls. Example: `assertEquals(2, cli.run(listOf("progress", "1", "oops")))`.
- [ ] Run tests to observe missing-command failures.
- [ ] Implement commands with explicit argument counts, clear diagnostics and exit code 2 for invalid input; data path configured by --data.
- [ ] Run tests, commit, push, open PR, obtain parent review, merge.

## Task 4: Recommendations and delivery
Files: Library.kt, Cli.kt, src/test/kotlin/reading/RecommendationTest.kt, README.md, docs/demo.md, docs/development-log.md, .github/workflows/ci.yml.
- [ ] Create branch feature/recommendations.
- [ ] Test priority descending, date ascending with undated last, ID tie-break, completed exclusion, empty queue, case-insensitive search and aggregate statistics.
- [ ] Run tests and retain expected feature failures.
- [ ] Implement PriorityQueue recommendation selection, search and statistics commands.
- [ ] Configure detekt and JaCoCo tasks; run `./gradlew clean build jacocoTestReport` and resolve findings.
- [ ] Document architecture, exact commands, limitations, actual dated development and AI assistance; add CI on JDK 17.
- [ ] Open final feature PR with test evidence and obtain parent review before merging. Parent owns release and report.
