package com.ankilock.ui.cards

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.ankilock.data.CardInfo
import com.ankilock.util.RubyTextRenderer
import com.ankilock.util.RubyTextRenderer.RubyToken

private val TAGS = Regex("<[^>]*>")
// Keeps Latin words/numbers whole; Japanese wraps per character.
private val WRAP_PIECES = Regex("[A-Za-z0-9]+|.")

/**
 * Card text drawn as real, selectable text on top of the artwork background.
 * Sizes mirror MediaArtworkGenerator, in units of (card width / 360).
 */
@Composable
fun LiveCardFace(
    card: CardInfo,
    isRevealed: Boolean,
    image: Bitmap?,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val u: Dp = maxWidth / 360f
        val imageMaxHeight = minOf(maxHeight * 0.2f, u * 100f)
        val imageMaxWidth = maxWidth * 0.38f
        val density = LocalDensity.current
        fun size(v: Float): TextUnit = with(density) { (u * v).toSp() }
        val shadow = with(density) { Shadow(Color(0x99000000), Offset(0f, (u * 1.5f).toPx()), (u * 4f).toPx()) }
        val style = TextStyle(shadow = shadow, textAlign = TextAlign.Center)

        val kanji = card.kanji.ifEmpty { card.question }
        val meaning = card.kanjiMeaning.ifEmpty { card.answer }.replace(TAGS, "").trim()
        val sentence = card.sentence.replace(TAGS, "").trim()
        val sentenceMeaning = card.sentenceMeaning.replace(TAGS, "").trim()

        // New key = fresh SelectionContainer = selection dropped.
        key(CardSelectionReset.tick, isRevealed, card.fetchId) { SelectionContainer {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = u * 60f, bottom = u * 16f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Same tokens on both sides; front only hides the readings, so nothing moves on reveal.
                val hasWordFurigana = card.kanjiFurigana.isNotBlank()
                val vocabTokens = if (hasWordFurigana) {
                    RubyTextRenderer.parseRubyTokens(RubyTextRenderer.buildRubyVocab(kanji, card.kanjiFurigana))
                } else listOf(RubyToken(kanji))
                RubyFlow(
                    tokens = vocabTokens,
                    baseSize = size(if (kanji.length > 7) 26f else if (kanji.length > 4) 32f else 38f),
                    rubySize = if (hasWordFurigana) size(14f) else null,
                    showRuby = isRevealed,
                    rubyColor = Color(0xFF7EB6FF),
                    highlightColor = Color.White,
                    bold = true,
                    style = style,
                    modifier = Modifier.fillMaxWidth(0.88f)
                )

                if (isRevealed && meaning.isNotBlank()) {
                    Spacer(Modifier.height(u * 6f))
                    Text(
                        meaning,
                        color = Color(0xFFF1F5F9),
                        fontSize = size(if (meaning.length > 30) 14.5f else 17.5f),
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        style = style,
                        modifier = Modifier.fillMaxWidth(0.84f)
                    )
                }

                Spacer(Modifier.height(u * 8f))
                Box(
                    Modifier
                        .fillMaxWidth(0.7f)
                        .height(1.dp)
                        .background(Color(0x38FFFFFF))
                )
                Spacer(Modifier.height(u * 10f))

                if (card.sentenceFurigana.isNotBlank()) {
                    RubyFlow(
                        tokens = RubyTextRenderer.parseRubyTokens(card.sentenceFurigana, highlightWord = kanji),
                        baseSize = size(21f),
                        rubySize = size(11f),
                        showRuby = isRevealed,
                        rubyColor = Color(0xFF90CAF9),
                        highlightColor = Color(0xFF8AB4F8),
                        bold = false,
                        style = style,
                        modifier = Modifier.fillMaxWidth(0.86f)
                    )
                } else if (sentence.isNotBlank()) {
                    Text(
                        sentence,
                        color = Color.White,
                        fontSize = size(21f),
                        maxLines = 3,
                        style = style,
                        modifier = Modifier.fillMaxWidth(0.84f)
                    )
                }

                if (isRevealed && sentenceMeaning.isNotBlank()) {
                    Spacer(Modifier.height(u * 6f))
                    Text(
                        sentenceMeaning,
                        color = Color(0xFFCBD5E1),
                        fontSize = size(15.5f),
                        maxLines = 3,
                        style = style,
                        modifier = Modifier.fillMaxWidth(0.84f)
                    )
                }

                if (image != null) {
                    Spacer(Modifier.height(u * 8f))
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .heightIn(max = imageMaxHeight)
                            .widthIn(max = imageMaxWidth)
                            .clip(RoundedCornerShape(u * 10f))
                    )
                }
            }
        } }
    }
}

/** Bumped by MainActivity on every quick tap anywhere; LiveCardFace then drops its text selection. */
object CardSelectionReset {
    var tick by mutableIntStateOf(0)
}

/** Furigana above base text. Readings are excluded from selection so copied text is the plain sentence. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RubyFlow(
    tokens: List<RubyToken>,
    baseSize: TextUnit,
    rubySize: TextUnit?,
    showRuby: Boolean,
    rubyColor: Color,
    highlightColor: Color,
    bold: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    // Every row is a fixed-height box: text metrics differ between kana (CJK fallback font), Latin and an
    // empty reading, which pushed kanji with furigana below their neighbours.
    val density = LocalDensity.current
    val rubyRowHeight = rubySize?.let { with(density) { (it * 1.3f).toDp() } }
    val baseRowHeight = with(density) { (baseSize * 1.3f).toDp() }
    val textStyle = style.copy(platformStyle = PlatformTextStyle(includeFontPadding = false))
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        for (token in tokens) {
            val pieces = if (token.ruby == null) WRAP_PIECES.findAll(token.base).map { it.value }.toList() else listOf(token.base)
            for (piece in pieces) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (rubySize != null && rubyRowHeight != null) {
                        Box(Modifier.height(rubyRowHeight), contentAlignment = Alignment.BottomCenter) {
                            DisableSelection {
                                // Hidden readings stay measured (transparent) so the front is as big as the back.
                                Text(
                                    token.ruby ?: "",
                                    color = if (showRuby) rubyColor else Color.Transparent,
                                    fontSize = rubySize,
                                    maxLines = 1,
                                    style = if (showRuby) textStyle else textStyle.copy(shadow = null)
                                )
                            }
                        }
                    }
                    Box(Modifier.height(baseRowHeight), contentAlignment = Alignment.Center) {
                        Text(
                            piece,
                            color = if (token.isTarget) highlightColor else Color.White,
                            fontSize = baseSize,
                            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            style = textStyle
                        )
                    }
                }
            }
        }
    }
}
