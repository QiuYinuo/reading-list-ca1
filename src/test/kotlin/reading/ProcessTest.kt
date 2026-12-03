package reading

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class ProcessTest {
    @TempDir lateinit var directory: Path
    private fun invoke(vararg args: String): Pair<Int, String> {
        val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val command = listOf(java, "-cp", System.getProperty("app.classpath"), "reading.MainKt") + args
        val process = ProcessBuilder(command).directory(directory.toFile()).redirectErrorStream(true).start()
        val text = process.inputStream.bufferedReader().readText()
        return process.waitFor() to text
    }
    @Test fun `missing data option value returns exit two`() {
        val (code, text) = invoke("--data")
        assertEquals(2, code)
        assertTrue(text.contains("requires a path"))
    }
    @Test fun `unknown command returns exit two`() {
        assertEquals(2, invoke("unknown").first)
    }
    @Test fun `directory storage returns clear error`() {
        val (code, text) = invoke("--data", directory.toString(), "list")
        assertEquals(2, code)
        assertTrue(text.contains("Storage error"))
    }
    @Test fun `help shows data option and commands`() {
        val (code, text) = invoke("help")
        assertEquals(0, code)
        assertTrue(text.contains("--data PATH"))
        assertTrue(text.contains("next [COUNT]"))
    }
}
