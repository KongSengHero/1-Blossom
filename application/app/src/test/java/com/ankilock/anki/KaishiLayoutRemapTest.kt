package com.ankilock.anki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KaishiLayoutRemapTest {

    @Test
    fun kaishiFieldsKeepTheirOrder() {
        val names = listOf(
            "Word", "Word Reading", "Word Meaning", "Word Furigana",
            "Word Audio", "Sentence", "Sentence Meaning", "Sentence Furigana",
            "Sentence Audio", "Notes", "Pitch Accent", "Pitch Accent Notes",
            "Frequency", "Picture"
        )
        val parts = names.indices.map { "v$it" }
        assertEquals(parts.take(9), JapaneseFieldParser.remapToKaishiLayout(names, parts))
    }

    @Test
    fun differentOrderIsMappedByName() {
        val names = listOf("Expression", "Meaning", "Reading", "Sentence-English", "Sentence", "Audio", "Sentence-Audio")
        val parts = listOf("食べる", "to eat", "たべる", "I eat.", "私は食べる。", "[sound:w.mp3]", "[sound:s.mp3]")
        assertEquals(
            listOf("食べる", "たべる", "to eat", "", "[sound:w.mp3]", "私は食べる。", "I eat.", "", "[sound:s.mp3]"),
            JapaneseFieldParser.remapToKaishiLayout(names, parts)
        )
    }

    @Test
    fun bracketFuriganaInWordFieldIsSplit() {
        val result = JapaneseFieldParser.remapToKaishiLayout(listOf("Front", "Back"), listOf("食[た]べる", "to eat"))!!
        assertEquals("食べる", result[0])
        assertEquals("食[た]べる", result[3])
        assertEquals("to eat", result[2])
    }

    @Test
    fun noFieldNamesFallsBack() {
        assertNull(JapaneseFieldParser.remapToKaishiLayout(emptyList(), listOf("a", "b")))
    }

    // Field layout of the "JLPT Tango N4" deck ("Custom Japanese" note type).
    private val tangoNames = listOf("Expression", "Reading", "Meaning", "Audio", "Audio on Front", "Vocab", "Vocab_Furigana", "Vocab_English")

    @Test
    fun tangoSentenceNoteSeparatesWordAndSentence() {
        val parts = listOf(
            "水道の水を飲んでもだいじょうぶです。",
            "水道[すいどう]の 水[みず]を 飲[の]んでもだいじょうぶです。",
            "You can drink the water from the tap.<br/><br/>水道[すいどう] - water supply, tap",
            "[sound:JLPT_Tango_N4_0078.mp3]",
            "",
            "水道",
            "水道[すいどう]",
            "water supply, tap"
        )
        assertEquals(
            listOf(
                "水道", "", "water supply, tap", "水道[すいどう]", "",
                "水道の水を飲んでもだいじょうぶです。",
                "You can drink the water from the tap.",
                "水道[すいどう]の 水[みず]を 飲[の]んでもだいじょうぶです。",
                "[sound:JLPT_Tango_N4_0078.mp3]"
            ),
            JapaneseFieldParser.remapToKaishiLayout(tangoNames, parts)
        )
    }

    @Test
    fun tangoWordOnlyNoteHasNoSentence() {
        val parts = listOf(
            "キッチン", "キッチン", "kitchen<br/><br/>キッチン - kitchen",
            "[sound:JLPT_Tango_N4_0077-005.mp3]", "", "キッチン", "キッチン", "kitchen"
        )
        assertEquals(
            listOf("キッチン", "", "kitchen", "キッチン", "[sound:JLPT_Tango_N4_0077-005.mp3]", "", "", "", ""),
            JapaneseFieldParser.remapToKaishiLayout(tangoNames, parts)
        )
    }
}
