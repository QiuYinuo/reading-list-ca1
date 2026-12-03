package reading

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class RecommendationTest {
    @TempDir lateinit var directory: Path
    @Test fun `recommendations order priority date id and exclude finished books`() {
        val books = listOf(
            Book(1, "Low", "A", 100, priority = 1),
            Book(2, "Undated", "A", 100, priority = 5),
            Book(3, "Later", "A", 100, priority = 5, planned = "2026-12-04"),
            Book(4, "Soon", "A", 100, priority = 5, planned = "2026-12-03"),
            Book(5, "Tie", "A", 100, priority = 5, planned = "2026-12-03"),
            Book(6, "Done", "A", 100, read = 100, priority = 5))
        val path = directory.resolve("books.json")
        JsonStore(path).save(Snapshot(nextId = 7, books = books))
        val output = mutableListOf<String>()
        assertEquals(0, Cli(path, output::add).run(listOf("next", "10")))
        assertEquals(listOf(4, 5, 3, 2, 1), output.last().lines().map { it.substringBefore(':').toInt() })
        assertEquals(0, Cli(path, output::add).run(listOf("search", "sOoN")))
        assertTrue(output.last().contains("Soon"))
        assertEquals(0, Cli(path, output::add).run(listOf("stats")))
        assertTrue(output.last().contains("Books: 6"))
        assertTrue(output.last().contains("Read pages: 100/600"))
    }
    @Test fun `undated book sorts after every valid date`() {
        val library = Library(listOf(
            Book(1, "Undated", "A", 1),
            Book(2, "Future", "A", 1, planned = "9999-12-31")))
        assertEquals(listOf(2, 1), library.recommend(2).map { it.id })
    }
    @Test fun `empty reads and invalid recommendation count`() {
        val output = mutableListOf<String>()
        val cli = Cli(directory.resolve("books.json"), output::add)
        listOf(listOf("next"), listOf("list"), listOf("search", "x")).forEach {
            assertEquals(0, cli.run(it)); assertEquals("No books found.", output.last())
        }
        assertEquals(2, cli.run(listOf("next", "0")))
        assertEquals(2, cli.run(listOf("search")))
        assertEquals(2, cli.run(listOf("stats", "extra")))
        assertEquals(0, cli.run(listOf("stats")))
        assertTrue(output.last().contains("Books: 0"))
    }
}
