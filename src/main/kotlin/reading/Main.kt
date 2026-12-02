package reading

import java.nio.file.Path
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val arguments = args.toList()
    if (arguments.firstOrNull() == "--data" && arguments.size < 2) {
        System.err.println("Error: --data requires a path")
        exitProcess(2)
    }
    val explicit = arguments.firstOrNull() == "--data"
    val path = Path.of(if (explicit) arguments[1] else "reading-list.json")
    exitProcess(Cli(path, ::println).run(if (explicit) arguments.drop(2) else arguments))
}
