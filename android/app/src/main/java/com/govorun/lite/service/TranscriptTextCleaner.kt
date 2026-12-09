package com.govorun.lite.service

import java.util.Locale

internal object TranscriptTextCleaner {

    private val punctuation = Regex("""[^\p{L}\p{N}\s]""")
    private val spaces = Regex("""\s+""")

    private fun normalize(input: String): String =
        input.lowercase(Locale.ROOT)
            .replace('ё', 'е')
            .replace(punctuation, " ")
            .replace(spaces, " ")
            .trim()

    private val fillers = listOf(
        Regex("""(?iuU)\bкак\s+бы\b"""),
        Regex("""(?iuU)\bкороче\b"""),
        Regex("""(?iuU)\bтипа\b"""),
        Regex("""(?iuU)\bну\b"""),
        Regex("""(?iuU)\bвот\b"""),
        Regex("""(?iuU)\bв\s+общем\b"""),
        Regex("""(?iuU)\bэто\s+самое\b"""),
        Regex("""(?iuU)\bтак\s+сказать\b"""),
        Regex("""(?iuU)\bэ+(?:\s*э+)*\b"""),
        Regex("""(?iuU)\bм+(?:\s*м+)*\b""")
    )

    fun clean(input: String): String {
        var text = normalize(input)

        fillers.forEach { filler ->
            text = filler.replace(text, " ")
        }

        return spaces.replace(text, " ").trim()
    }

    internal class Streaming {
        private var pendingWord: String? = null

        fun accept(input: String): String? {
            val normalized = normalize(input)

            val combined = listOfNotNull(pendingWord, normalized)
                .filter { it.isNotBlank() }
                .joinToString(" ")

            if (combined.isBlank()) return null

            val words = combined.split(Regex("""\s+""")).toMutableList()

            pendingWord = if (words.lastOrNull() in setOf("как", "в", "это", "так")) {
                words.removeAt(words.lastIndex)
            } else {
                null
            }

            return clean(words.joinToString(" "))
                .takeIf { it.isNotEmpty() }
        }

        fun finish(): String? {
            val remaining = pendingWord ?: return null
            pendingWord = null
            return clean(remaining).takeIf { it.isNotEmpty() }
        }
    }
}
