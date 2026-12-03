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
    fun recommend(limit: Int): List<Book> {
        require(limit > 0) { "Recommendation count must be positive" }
        val order = compareByDescending<Book> { it.priority }
            .thenBy { it.planned == null }
            .thenBy { it.planned?.let(java.time.LocalDate::parse) }.thenBy { it.id }
        val queue = java.util.PriorityQueue(order)
        queue.addAll(books.values.filter { it.read < it.pages })
        return buildList {
            repeat(minOf(limit, queue.size)) { add(queue.remove()) }
        }
    }
    fun search(query: String): List<Book> = all().filter {
        it.title.contains(query, ignoreCase = true) || it.author.contains(query, ignoreCase = true)
    }
    fun statistics(): String = "Books: ${books.size} | Finished: ${books.values.count { it.read == it.pages }}" +
        " | Read pages: ${books.values.sumOf { it.read.toLong() }}/${books.values.sumOf { it.pages.toLong() }}"
}
