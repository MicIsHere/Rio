package run.mic.rio

class Args private constructor(
    private val values: Map<String, String>,
    private val flags: Set<String>,
) {
    fun value(name: String): String? = values[name]

    fun hasFlag(name: String): Boolean = name in flags

    companion object {
        fun parse(args: Array<String>): Args {
            val values = mutableMapOf<String, String>()
            val flags = mutableSetOf<String>()
            var index = 0

            while (index < args.size) {
                val arg = args[index]
                require(arg.startsWith("--")) { "Unexpected argument '$arg'. Use --help for usage." }

                val option = arg.removePrefix("--")
                val splitAt = option.indexOf('=')
                if (splitAt >= 0) {
                    values[option.substring(0, splitAt)] = option.substring(splitAt + 1)
                    index++
                    continue
                }

                val next = args.getOrNull(index + 1)
                if (next == null || next.startsWith("--")) {
                    flags += option
                    index++
                } else {
                    values[option] = next
                    index += 2
                }
            }

            return Args(values, flags)
        }
    }
}
