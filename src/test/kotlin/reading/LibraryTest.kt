package reading

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class LibraryTest {
    @Test fun `reject invalid records`() {
        val valid = Book(1, "Title", "Author", 100)
        val invalid = listOf<() -> Book>(
            { valid.copy(id = 0) }, { valid.copy(title = " ") },
            { valid.copy(author = "") }, { valid.copy(pages = 0) },
            { valid.copy(read = -1) }, { valid.copy(read = 101) },
            { valid.copy(priority = 0) }, { valid.copy(priority = 6) },
            { valid.copy(planned = "2026-02-30") }, { valid.copy(rating = 0) },
            { valid.copy(rating = 6) },
        )
        invalid.forEach { create -> assertThrows(IllegalArgumentException::class.java) { create() } }
    }
    @Test fun `collection guards identity and missing records`() {
        val book = Book(1, "Title", "Author", 100)
        val library = Library(listOf(book))
        assertEquals(2, library.nextId())
        assertEquals(book, library.get(1))
        assertThrows(IllegalArgumentException::class.java) { library.add(book) }
        assertThrows(IllegalArgumentException::class.java) { Library(listOf(book, book)) }
        assertThrows(IllegalArgumentException::class.java) { library.get(99) }
        assertThrows(IllegalArgumentException::class.java) { library.remove(99) }
        assertThrows(IllegalArgumentException::class.java) { library.replace(book.copy(id = 99)) }
        library.replace(book.copy(title = "Changed"))
        assertEquals("Changed", library.get(1).title)
        library.remove(1)
        assertTrue(library.all().isEmpty())
    }
}
