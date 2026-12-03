package reading

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.nio.file.Files

class CliTest {
    @TempDir lateinit var directory: Path
    private val messages = mutableListOf<String>()
    private fun run(vararg args: String): Int = Cli(directory.resolve("books.json"), messages::add).run(args.toList())
    @Test fun `workflow persists edits progress ratings and never reuses ids`() {
        assertEquals(0, run("add", "Title", "Author", "100"))
        assertEquals(0, run("edit", "1", "title", "Changed"))
        assertEquals(0, run("edit", "1", "priority", "5"))
        assertEquals(0, run("edit", "1", "planned", "2026-12-03"))
        assertEquals(0, run("progress", "1", "50"))
        assertEquals(0, run("rate", "1", "4"))
        val book = JsonStore(directory.resolve("books.json")).load().books.single()
        assertEquals(Book(1, "Changed", "Author", 100, 50, 5, "2026-12-03", 4), book)
        assertEquals(0, run("list", "reading"))
        assertTrue(messages.last().contains("Changed"))
        assertEquals(0, run("remove", "1"))
        assertEquals(0, run("add", "New", "Author", "20"))
        assertEquals(2, JsonStore(directory.resolve("books.json")).load().books.single().id)
    }
    @Test fun `invalid arguments return nonzero without writes`() {
        val invalid = listOf(listOf("wat"), listOf("add"), listOf("add", "A", "B", "x"),
            listOf("add", "", "B", "1"), listOf("remove", "99"), listOf("list", "bad"))
        invalid.forEach { assertEquals(2, Cli(directory.resolve("books.json"), messages::add).run(it)) }
        assertFalse(Files.exists(directory.resolve("books.json")))
    }
    @Test fun `help works with corrupt storage but mutation fails safely`() {
        val path = directory.resolve("books.json")
        Files.writeString(path, "broken")
        assertEquals(0, run("help"))
        assertTrue(messages.last().contains("add"))
        assertEquals(2, run("add", "A", "B", "1"))
        assertEquals("broken", Files.readString(path))
    }
    @Test fun `invalid edits preserve original record`() {
        run("add", "A", "B", "100")
        val path = directory.resolve("books.json")
        val original = Files.readString(path)
        listOf(listOf("progress", "1", "101"), listOf("rate", "1", "6"),
            listOf("edit", "1", "planned", "2026-02-30"), listOf("edit", "1", "unknown", "x")).forEach {
            assertEquals(2, Cli(path, messages::add).run(it))
            assertEquals(original, Files.readString(path))
        }
    }
}
