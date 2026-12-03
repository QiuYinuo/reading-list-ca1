# Reading List Manager

Kotlin CLI coursework for Software Development Tools. Student: Qiu Yinuo (202583930015).

## Build and run

Install JDK 17 and set JAVA_HOME, then from this directory:

```sh
./gradlew clean build jacocoTestReport
./gradlew installDist
build/install/reading-list-ca1/bin/reading-list-ca1 help
```

Windows: use `gradlew.bat` and the generated `.bat` launcher. Gradle 8.14 is downloaded by the committed checksum-pinned wrapper. Kotlin 2.2.21, Jackson 2.20.1, JUnit 5.13.4, detekt 1.23.8 and JaCoCo 0.8.13 are pinned.

```sh
APP=build/install/reading-list-ca1/bin/reading-list-ca1
"$APP" --data /tmp/reading-demo.json add "Clean Code" "Robert Martin" 464
"$APP" --data /tmp/reading-demo.json edit 1 priority 5
"$APP" --data /tmp/reading-demo.json edit 1 planned 2026-12-10
"$APP" --data /tmp/reading-demo.json progress 1 120
"$APP" --data /tmp/reading-demo.json rate 1 4
"$APP" --data /tmp/reading-demo.json list reading
"$APP" --data /tmp/reading-demo.json search martin
"$APP" --data /tmp/reading-demo.json next 3
"$APP" --data /tmp/reading-demo.json stats
```

Default storage is `reading-list.json` in the current directory. Prefix any command with `--data PATH` for isolated storage. Quote names containing spaces. `edit ID FIELD VALUE` supports title, author, pages, priority and planned; use `planned none` to clear a date. `remove ID` deletes a book. Reading status is derived: zero pages is unread, all pages finished, otherwise reading. Progress must be 0..total, priority/rating 1..5, dates ISO YYYY-MM-DD. Invalid input exits 2 with a diagnostic; successful commands exit 0. Help works even if storage is corrupted.

## Architecture and algorithms

- `Book`: immutable validated record. Copies validate before replacing an existing record.
- `Library`: hash-map ID index (expected constant-time lookup), stable sorted listing, case-insensitive title/author search, aggregate statistics.
- Recommendations build a Java PriorityQueue of unfinished books: priority descending, planned date ascending (undated last), ID ascending. Building by insertion costs O(n log n); selecting k costs O(k log n).
- `JsonStore`: explicit scalar/schema checks, duplicate ID/key rejection, trailing-content rejection, persisted next-ID counter and atomic sibling-file replacement. Deleted IDs are not reused. Additional unknown JSON fields are ignored for forward compatibility.
- `Cli` parses commands and delegates; `Main` selects the storage path and translates results to process exit codes.

Storage is intended for one process at a time; simultaneous writers are unsupported. Atomic replacement must be supported by the filesystem; failure reports a storage error rather than silently falling back. No network account, database or background service is required.

## Verification and development

`build` includes JUnit tests and detekt. `jacocoTestReport` writes HTML to `build/reports/jacoco/test/html/index.html` and XML beside it. JUnit results are in `build/test-results/test`; detekt results are in `build/reports/detekt`. GitHub Actions runs the same clean verification and uploads reports. Generated build files are not committed.

The final local verification ran 18 tests with no failures. JaCoCo covered 162/173 lines (93.64%) and 170/214 branches (79.44%). Main is exercised in separate JVM subprocess tests, whose execution is not included in the in-process coverage report. Detekt reported zero findings with its default rule set and no suppressions.

Development used four sequential feature branches and reviewed pull requests: [domain #1](https://github.com/QiuYinuo/reading-list-ca1/pull/1), [storage #2](https://github.com/QiuYinuo/reading-list-ca1/pull/2), [CLI #3](https://github.com/QiuYinuo/reading-list-ca1/pull/3), and [recommendations/quality #4](https://github.com/QiuYinuo/reading-list-ca1/pull/4). Each feature was tested before merging; see [branch model](docs/branch-model.md), [actual development log](docs/development-log.md) and [demo guide](docs/demo.md).

A review caught Jackson's permissive trailing-content behavior; a failing regression led to strict parser settings. This shows why valid round-trip tests alone cannot establish corruption safety. Future improvements could add locking for concurrent writers and richer reading-history analysis.

AI tools assisted with implementation, testing, and documentation preparation.

## Submission and references

Final version: [v1.0.0 release](https://github.com/QiuYinuo/reading-list-ca1/releases/tag/v1.0.0). The release provides the application distribution and PDF report. The [Markdown report](docs/CA1_QiuYinuo_202583930015.md) includes the repository and final version links. A fresh GitHub clone passed the full build and independent installed-CLI acceptance checks on 3 December 2026.

Official references: [Kotlin Gradle configuration](https://kotlinlang.org/docs/gradle-configure-project.html), [detekt Gradle plugin](https://detekt.dev/docs/1.23.8/gettingstarted/gradle/), and [GitHub pull requests](https://docs.github.com/en/pull-requests/reference/pull-requests). Assessment scope follows the supplied Software Development Tools Continuous Assessment Brief, 2026-2027.
