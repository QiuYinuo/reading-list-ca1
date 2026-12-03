package reading

import java.io.IOException
import java.nio.file.Path

private const val FOUR_ARGUMENTS = 4
private const val THREE_ARGUMENTS = 3
private const val VALUE_INDEX = 3

class Cli(private val path: Path, private val output: (String) -> Unit) {
    fun run(args: List<String>): Int = try {
        execute(args)
        0
    } catch (error: IllegalArgumentException) {
        output("Error: ${error.message}")
        2
    } catch (error: IOException) {
        output("Storage error: ${error.message}")
        2
    }

    private fun execute(args: List<String>) {
        val command = args.firstOrNull() ?: "help"
        if (command == "help") {
            require(args.size <= 1) { "help takes no arguments" }
            output(
                "Usage: reading-list-ca1 [--data PATH] COMMAND\n" +
                    "add TITLE AUTHOR PAGES | edit ID FIELD VALUE | remove ID\n" +
                    "list [unread|reading|finished] | progress ID PAGES | rate ID RATING\n" +
                    "next [COUNT] | search QUERY | stats | help\n" +
                    "Edit fields: title, author, pages, priority (1..5), planned (YYYY-MM-DD or none)"
            )
            return
        }
        val store = JsonStore(path)
        val snapshot = store.load()
        val library = Library(snapshot.books)
        if (readCommand(command, args, library)) return
        var nextId = snapshot.nextId
        when (command) {
            "add" -> {
                arity(args, FOUR_ARGUMENTS)
                require(nextId < Int.MAX_VALUE) { "No more IDs available" }
                library.add(Book(nextId, args[1], args[2], number(args[VALUE_INDEX])))
                nextId++
            }
            "remove" -> { arity(args, 2); library.remove(number(args[1])) }
            "progress", "rate" -> {
                arity(args, THREE_ARGUMENTS)
                val book = library.get(number(args[1]))
                val value = number(args[2])
                library.replace(if (command == "progress") book.copy(read = value) else book.copy(rating = value))
            }
            "edit" -> {
                arity(args, FOUR_ARGUMENTS)
                library.replace(edit(library.get(number(args[1])), args[2], args[VALUE_INDEX]))
            }
            else -> throw IllegalArgumentException("Unknown command: $command; use help")
        }
        store.save(Snapshot(nextId = nextId, books = library.all()))
        output("Saved.")
    }

    private fun readCommand(command: String, args: List<String>, library: Library): Boolean {
        when (command) {
            "list" -> {
                require(args.size in 1..2) { "list [unread|reading|finished]" }
                val filter = args.getOrNull(1)
                require(filter == null || filter in listOf("unread", "reading", "finished")) { "Invalid status" }
                show(library.all().filter { filter == null || status(it) == filter })
            }
            "search" -> { arity(args, 2); show(library.search(args[1])) }
            "next" -> {
                require(args.size in 1..2) { "next [COUNT]" }
                show(library.recommend(args.getOrNull(1)?.let(::number) ?: 1))
            }
            "stats" -> { arity(args, 1); output(library.statistics()) }
            else -> return false
        }
        return true
    }
    private fun show(books: List<Book>) {
        output(if (books.isEmpty()) "No books found." else books.joinToString("\n", transform = ::format))
    }

    private fun edit(book: Book, field: String, value: String): Book = when (field) {
        "title" -> book.copy(title = value)
        "author" -> book.copy(author = value)
        "pages" -> book.copy(pages = number(value))
        "priority" -> book.copy(priority = number(value))
        "planned" -> book.copy(planned = value.takeUnless { it == "none" })
        else -> throw IllegalArgumentException("Editable fields: title, author, pages, priority, planned")
    }
    private fun arity(args: List<String>, expected: Int) {
        require(args.size == expected) { "${args[0]} expects ${expected - 1} arguments" }
    }
    private fun number(value: String): Int = requireNotNull(value.toIntOrNull()) { "Expected integer: $value" }
    private fun status(book: Book): String = when (book.read) {
        0 -> "unread"
        book.pages -> "finished"
        else -> "reading"
    }
    private fun format(book: Book): String =
        "${book.id}: ${book.title} by ${book.author} | ${book.read}/${book.pages} | ${status(book)}" +
            " | priority ${book.priority} | planned ${book.planned ?: "none"} | rating ${book.rating ?: "none"}"
}
