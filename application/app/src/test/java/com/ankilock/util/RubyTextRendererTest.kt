package com.ankilock.util

import org.junit.Assert.assertEquals
import org.junit.Test

class RubyTextRendererTest {

    private fun parse(raw: String) =
        RubyTextRenderer.parseRubyTokens(raw).map { if (it.ruby == null) it.base else "${it.base}/${it.ruby}" }

    @Test
    fun readingOverMixedBaseIsSplitOnKana() {
        assertEquals(listOf("受/う", "け", "付/つ", "ける"), parse("受け付[うけつ]ける"))
    }

    @Test
    fun plainKanaFuriganaGoesThroughSplit() {
        val raw = RubyTextRenderer.buildRubyVocab("受け付ける", "うけつける")
        assertEquals(listOf("受/う", "け", "付/つ", "ける"), parse(raw))
    }

    @Test
    fun spaceSeparatedSentence() {
        assertEquals(
            listOf("水道/すいどう", "の", "水/みず", "を", "飲/の", "んでも"),
            parse("水道[すいどう]の 水[みず]を 飲[の]んでも")
        )
    }

    @Test
    fun noSpaceFallsBackToTrailingKanji() {
        assertEquals(listOf("彼/かれ", "は", "学校/がっこう"), parse("彼[かれ]は学校[がっこう]"))
    }

    @Test
    fun htmlRubyWithRbAndRp() {
        assertEquals(listOf("漢字/かんじ"), parse("<ruby><rb>漢字</rb><rp>(</rp><rt>かんじ</rt><rp>)</rp></ruby>"))
    }

    @Test
    fun htmlRubyWithAttributes() {
        assertEquals(listOf("食/た", "べる"), parse("<ruby class=\"x\">食<rt>た</rt></ruby>べる"))
    }

    @Test
    fun katakanaReadingKeepsKatakana() {
        assertEquals(listOf("受/ウ", "け", "付/ツ", "ける"), parse("受け付[ウケツ]ける"))
    }

    @Test
    fun mismatchedKanaFallsBack() {
        assertEquals(listOf("お", "茶/ちゃ"), parse("お茶[ちゃ]"))
    }
}
