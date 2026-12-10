package com.govorun.lite.service

import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptTextCleanerStreamingTest {

    private fun cleanFragments(vararg fragments: String): String {
        val cleaner = TranscriptTextCleaner.Streaming()
        val result = fragments.mapNotNull { cleaner.accept(it) } +
            listOfNotNull(cleaner.finish())
        return result.joinToString(" ")
    }

    @Test
    fun removesSplitKakBy() {
        assertEquals("работает", cleanFragments("как", "бы", "работает"))
    }

    @Test
    fun removesSplitVObshchem() {
        assertEquals("я работаю", cleanFragments("в", "общем я", "работаю"))
    }

    @Test
    fun removesSplitEtoSamoe() {
        assertEquals("хорошо", cleanFragments("это", "самое", "хорошо"))
    }

    @Test
    fun removesSplitTakSkazat() {
        assertEquals("привет", cleanFragments("так", "сказать", "привет"))
    }

    @Test
    fun removesStretchedNuInOneFragment() {
        assertEquals("давай", cleanFragments("ну-у давай"))
    }

    @Test
    fun preservesWordAfterNuHyphen() {
        assertEquals("у давай", cleanFragments("ну-", "у давай"))
    }

    @Test
    fun preservesPrepositionAfterNuHyphen() {
        assertEquals("у дома", cleanFragments("ну-", "у дома"))
    }
    @Test
    fun removesDuplicateWordsAcrossFragments() {
        assertEquals("я хочу домой", cleanFragments("я", "я хочу", "домой"))
    }
}
