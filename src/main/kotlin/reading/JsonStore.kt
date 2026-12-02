package reading

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

 data class Snapshot(val schemaVersion: Int = 1, val nextId: Int = 1, val books: List<Book> = emptyList())

class JsonStore(private val path: Path) {
    private val mapper = jacksonObjectMapper()
        .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
        .enable(com.fasterxml.jackson.core.JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
    fun load(): Snapshot {
        if (!Files.exists(path)) return Snapshot()
        val root = try {
            mapper.readTree(Files.readString(path))
        } catch (error: com.fasterxml.jackson.core.JsonProcessingException) {
            throw IllegalArgumentException("Invalid JSON: ${error.originalMessage}", error)
        }
        require(root != null && root.isObject) { "Expected a JSON object" }
        val version = integer(root, "schemaVersion")
        val nextId = integer(root, "nextId")
        val array = root.get("books")
        require(array != null && array.isArray) { "books must be an array" }
        val books = array.map { node ->
            require(node.isObject) { "Each book must be an object" }
            Book(integer(node, "id"), string(node, "title"), string(node, "author"),
                integer(node, "pages"), integer(node, "read"), integer(node, "priority"),
                optionalString(node, "planned"), optionalInteger(node, "rating"))
        }
        return Snapshot(version, nextId, books).also { validate(it) }
    }

    fun save(snapshot: Snapshot) {
        validate(snapshot)
        val destination = path.toAbsolutePath()
        Files.createDirectories(destination.parent)
        val temporary = Files.createTempFile(destination.parent, ".reading-", ".tmp")
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), snapshot)
            Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    private fun validate(snapshot: Snapshot) {
        require(snapshot.schemaVersion == 1) { "Unsupported schema version" }
        require(snapshot.nextId > (snapshot.books.maxOfOrNull { it.id } ?: 0)) { "Invalid next ID counter" }
        Library(snapshot.books)
    }

    private fun integer(node: JsonNode, key: String): Int {
        val value = node.get(key)
        require(value != null && value.isIntegralNumber && value.canConvertToInt()) { "$key must be an integer" }
        return value.intValue()
    }
    private fun string(node: JsonNode, key: String): String {
        val value = node.get(key)
        require(value != null && value.isTextual) { "$key must be a string" }
        return value.textValue()
    }
    private fun optionalString(node: JsonNode, key: String): String? =
        if (node.get(key) == null || node.get(key).isNull) null else string(node, key)
    private fun optionalInteger(node: JsonNode, key: String): Int? =
        if (node.get(key) == null || node.get(key).isNull) null else integer(node, key)
}
