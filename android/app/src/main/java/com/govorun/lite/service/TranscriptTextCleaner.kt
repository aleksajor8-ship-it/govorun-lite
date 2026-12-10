package com.govorun.lite.service

import java.util.Locale

internal object TranscriptTextCleaner {

    private const val HYPHEN_MARKER = '\uE000'

    private val punctuation = Regex("""[^\p{L}\p{N}\s\uE000]""")
    private val stretchedNu = Regex("""(?iu)(?<![а-яё0-9])ну[-‐‑–—]+у+(?![а-яё0-9])""")
    private val hesitation = Regex("""(?iu)(?<![\p{L}\p{N}])([эм])[-‐‑–—]\1(?![\p{L}\p{N}])""")
    private val reduplicated = Regex("""(?iu)(?<![\p{L}\p{N}])([\p{L}\p{N}]+)[-‐‑–—]\1(?![\p{L}\p{N}])""")
    private val spaces = Regex("""\s+""")
    private val protectedRepeats = setOf("очень", "да", "нет")

    private fun normalize(input: String): String =
        input.lowercase(Locale.ROOT)
            .replace(stretchedNu, "ну")
            .replace('ё', 'е')
            .replace(hesitation, " ")
            .let { text ->
                reduplicated.replace(text) {
                    "${it.groupValues[1]}$HYPHEN_MARKER${it.groupValues[1]}"
                }
            }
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

        val words = spaces.replace(text, " ").trim()
            .split(Regex("""\s+"""))
            .filter { it.isNotEmpty() }

        val result = mutableListOf<String>()
        for (word in words) {
            if (result.lastOrNull() == word && word !in protectedRepeats) continue
            result.add(word)
        }

        return result.joinToString(" ").replace(HYPHEN_MARKER, '-')
    }

    internal class Streaming {
        private var pendingWord: String? = null

        fun accept(input: String): String? {
            val normalized = normalize(input)
            val combined = listOfNotNull(pendingWord, normalized)
                .filter { it.isNotBlank() }
                .joinToString(" ")

            if (combined.isBlank()) return null

            val cleaned = clean(combined)
            if (cleaned.isBlank()) {
                pendingWord = null
                return null
            }

            val words = cleaned.split(Regex("""\s+"""))
            pendingWord = words.last()

            return words.dropLast(1)
                .joinToString(" ")
                .takeIf { it.isNotEmpty() }
        }

        fun finish(): String? {
            val remaining = pendingWord ?: return null
            pendingWord = null
            return clean(remaining).takeIf { it.isNotEmpty() }
        }
    }
}
