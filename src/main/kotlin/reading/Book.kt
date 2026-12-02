package reading

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val pages: Int,
    val read: Int = 0,
    val priority: Int = 3,
    val planned: String? = null,
    val rating: Int? = null,
) {
    init {
        require(id > 0) { "ID must be positive" }
        require(title.isNotBlank()) { "Title must not be blank" }
        require(author.isNotBlank()) { "Author must not be blank" }
        require(pages > 0) { "Pages must be positive" }
        require(read in 0..pages) { "Read pages must be between 0 and total pages" }
        require(priority in 1..5) { "Priority must be between 1 and 5" }
        require(rating == null || rating in 1..5) { "Rating must be between 1 and 5" }
        if (planned != null) {
            require(runCatching { java.time.LocalDate.parse(planned) }.isSuccess) { "Invalid planned date" }
        }
    }
}
