package reading

class Library(initial: List<Book> = emptyList()) {
    private val books = HashMap<Int, Book>()
    init { initial.forEach { add(it) } }
    fun all(): List<Book> = books.values.sortedBy { it.id }
    fun get(id: Int): Book = requireNotNull(books[id]) { "Unknown book ID: $id" }
    fun add(book: Book) {
        require(book.id !in books) { "Duplicate book ID: ${book.id}" }
        books[book.id] = book
    }
    fun replace(book: Book) {
        get(book.id)
        books[book.id] = book
    }
    fun remove(id: Int) {
        get(id)
        books.remove(id)
    }
    fun nextId(): Int {
        val maximum = books.keys.maxOrNull() ?: 0
        require(maximum < Int.MAX_VALUE) { "No more IDs available" }
        return maximum + 1
    }
}
