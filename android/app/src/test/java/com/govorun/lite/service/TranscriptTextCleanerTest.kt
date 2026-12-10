package com.govorun.lite.service

import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptTextCleanerTest {

    @Test
    fun convertsToLowercaseAndReplacesYo() {
        assertEquals(
            "все хорошо",
            TranscriptTextCleaner.clean("ВСЁ ХОРОШО")
        )
    }

    @Test
    fun removesPunctuation() {
        assertEquals(
            "привет как дела",
            TranscriptTextCleaner.clean("Привет, как дела?!")
        )
    }

    @Test
    fun removesFillerWords() {
        assertEquals(
            "я сегодня работаю",
            TranscriptTextCleaner.clean("Ну, я, типа, сегодня, короче, работаю.")
        )
    }

    @Test
    fun preservesNormalWords() {
        assertEquals(
            "я хочу проверить приложение",
            TranscriptTextCleaner.clean("Я хочу проверить приложение")
        )
    }

    @Test
    fun removesCompoundFillers() {
        assertEquals(
            "это хороший результат",
            TranscriptTextCleaner.clean("Это, как бы, хороший результат.")
        )
    }

    @Test
    fun removesSymbolsAndNormalizesSpaces() {
        assertEquals(
            "привет мир",
            TranscriptTextCleaner.clean("Привет —   мир!!!")
        )
    }

    @Test
    fun removesStretchedNu() {
        assertEquals(
            "давай начнем",
            TranscriptTextCleaner.clean("Ну-у, давай начнём")
        )
    }

    @Test
    fun preservesHyphenatedRepeatedWords() {
        assertEquals("еле-еле тихо-тихо", TranscriptTextCleaner.clean("Еле-еле, тихо-тихо"))
    }

    @Test
    fun removesOrdinaryAdjacentDuplicates() {
        assertEquals("я хочу домой", TranscriptTextCleaner.clean("Я я хочу хочу домой"))
    }

    @Test
    fun removesHesitationSounds() {
        assertEquals("привет понятно", TranscriptTextCleaner.clean("Э-э, привет. М-м, понятно."))
    }
}
