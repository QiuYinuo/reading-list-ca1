package reading

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class JsonStoreTest {
    @TempDir lateinit var directory: Path
    @Test fun `missing file starts empty`() {
        assertEquals(Snapshot(), JsonStore(directory.resolve("books.json")).load())
    }
    @Test fun `unicode book round trip preserves high water mark`() {
        val store = JsonStore(directory.resolve("nested/books.json"))
        val snapshot = Snapshot(nextId = 7, books = listOf(Book(2, "书籍", "作者", 100, 20, 5, "2026-12-03", 4)))
        store.save(snapshot)
        assertEquals(snapshot, store.load())
    }
    @Test fun `reject malformed document without modifying it`() {
        val path = directory.resolve("books.json")
        val invalid = listOf("{", "{}", "null", "[]", "{\"schemaVersion\":2,\"nextId\":1,\"books\":[]}",
            "{\"schemaVersion\":1,\"nextId\":0,\"books\":[]}",
            "{\"schemaVersion\":\"1\",\"nextId\":1,\"books\":[]}")
        invalid.forEach { content ->
            Files.writeString(path, content)
            assertThrows(IllegalArgumentException::class.java) { JsonStore(path).load() }
            assertEquals(content, Files.readString(path))
        }
    }
    @Test fun `reject trailing content and duplicate keys`() {
        val path = directory.resolve("books.json")
        val valid = """{"schemaVersion":1,"nextId":1,"books":[]}"""
        listOf(
            valid + " {}", valid + " garbage",
            """{"schemaVersion":1,"schemaVersion":2,"nextId":1,"books":[]}""").forEach {
            Files.writeString(path, it)
            assertThrows(IllegalArgumentException::class.java) { JsonStore(path).load() }
        }
    }
    @Test fun `reject duplicate identities and stale counter`() {
        val store = JsonStore(directory.resolve("books.json"))
        val book = Book(1, "A", "B", 1)
        assertThrows(IllegalArgumentException::class.java) { store.save(Snapshot(1, 2, listOf(book, book))) }
        assertThrows(IllegalArgumentException::class.java) { store.save(Snapshot(1, 1, listOf(book))) }
    }
}
