# Ten-minute live demonstration guide

The student performs this demonstration and should explain the code in their own words. Use a fresh temporary data file, not personal data.

1. Minutes 0–1: introduce the book manager and separate domain, CLI and persistence responsibilities. Show the repository and four PRs.
2. Minutes 1–2: run `./gradlew clean build jacocoTestReport`; explain pinned toolchain and default detekt checks.
3. Minutes 2–4: run `./gradlew installDist`; set APP to `build/install/reading-list-ca1/bin/reading-list-ca1`. Choose an unused path such as `/tmp/ca1-live-unique.json`. Add two books using `"$APP" --data PATH add TITLE AUTHOR PAGES`; quote multiword names.
4. Minutes 4–5: edit one book's priority and planned date, update progress, rate it, and filter with `list reading`. Show a new process reading the same saved records.
5. Minutes 5–6: demonstrate `search QUERY`, `next 2` and `stats`. Explain the priority queue ordering and unfinished-book filter.
6. Minutes 6–7: submit invalid progress above total pages and an invalid date; show nonzero status using `echo $?`, then list to prove records were not changed.
7. Minutes 7–8: show JSON schemaVersion/nextId, remove one ID and add again to demonstrate no reuse. Explain atomic replacement and single-process limitation.
8. Minutes 8–9: open test and coverage reports; explain a domain boundary test and the trailing-JSON regression found during review.
9. Minutes 9–10: show the real development log and AI disclosure, discuss limitations and answer questions.

Keep the demo data outside the repository. The automated subprocess tests cover exit codes, but they do not replace the assessed live demonstration.
