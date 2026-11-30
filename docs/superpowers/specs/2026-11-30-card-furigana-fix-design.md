# Card Furigana Fix — Design

Date: 2026-11-30
Status: Approved in chat, awaiting spec review

## Problem

1. **Furigana sits on the wrong characters.** `受け付[うけつ]ける` (JLPT Tango N4, `Vocab_Furigana`) shows うけつ over 付 alone. `RubyTextRenderer.parseRubyTokens` takes only the trailing kanji before `[` as the base, so a reading that covers mixed kanji+kana (受け付) lands on the last kanji.
2. **HTML ruby gets flattened.** `normalizeRubyString` only understands `<ruby>X<rt>Y</rt></ruby>`. Variants with `<rb>`, `<rp>` or attributes fall through to tag stripping, producing "食べるたべる".
3. **Card grows when revealed.** In `LiveCardFace` the furigana row only exists on the back, and the sentence switches from bold `Text` (front) to normal-weight `RubyFlow` (back). Height and width change on reveal.

Not a bug: word-only Tango notes (583 of 1500, e.g. 受け付ける) have no sentence in the deck. Anki shows none either.

## Scope

In: furigana parsing, same-size front/back for word and sentence, tests.
Out: card layout overhaul, Anki-template rendering, rendered-HTML fallback for unknown decks, deck-options button (skipped by user; AnkiDroid API cannot edit deck options anyway).

## Design

### 1. Parsing — `util/RubyTextRenderer.kt`

Shared by the in-app card, notification and widget, so all three get the fix.

- **Normalize HTML ruby first.** Convert any `<ruby …>…</ruby>` to bracket form: base = ruby content minus `<rt>`/`<rp>` parts (with `<rb>` tags removed), reading = `<rt>` text. Handles attributes, `<rb>`, `<rp>`. Then strip remaining tags and decode entities as today.
- **Base = text since the last space, previous bracket, or start (Anki's `{{furigana:}}` rule).**
- **Kana-anchor split.** Split the base into kanji runs and kana runs. Build a pattern where each kanji run is a non-empty lazy group and each kana run is a literal. Match it against the reading, comparing katakana and hiragana as equal. On a full match, emit one token per run: kanji runs get their matched reading, kana runs are plain. Example: 受け付 / うけつ → 受(う) け 付(つ).
- **Fallback when kana don't align.** Use today's rule: leading non-kanji text is plain, trailing kanji get the whole reading. Keeps `彼[かれ]は学校[がっこう]` (no spaces) correct, because base "は学校" fails to align with がっこう and falls back to 学校(がっこう).
- `buildRubyVocab` (plain-kana furigana to bracket form) is unchanged. Its output now goes through the split, so 受け付ける + うけつける → `受け付[うけつ]ける` → 受(う) け 付(つ) ける.
- Target highlighting stays as it is, applied per output token.

### 2. Same size front and back — `ui/cards/LiveCardFace.kt`

- Word: always rendered with `RubyFlow` from `buildRubyVocab(kanji, kanjiFurigana)` tokens, ruby row always present. Front draws readings fully transparent (still measured), back draws them visible.
- Sentence: when `sentenceFurigana` is non-blank, both sides use `RubyFlow` with the same tokens, size and weight, readings transparent on the front. When blank, plain `Text` on both sides with the same weight.
- Meaning and sentence translation still appear on reveal, as now. Overall card layout unchanged.
- Transparent readings stay inside `DisableSelection`, so copying still yields plain text.

### 3. Tests — `test/.../util/RubyTextRendererTest.kt` (JVM unit tests)

- `受け付[うけつ]ける` → 受/う, け, 付/つ, ける
- `水道[すいどう]の 水[みず]を 飲[の]んでも` → 水道/すいどう, の, 水/みず, を, 飲/の, んでも
- `彼[かれ]は学校[がっこう]` → 彼/かれ, は, 学校/がっこう
- `<ruby><rb>漢字</rb><rp>(</rp><rt>かんじ</rt><rp>)</rp></ruby>` and `<ruby class="x">食<rt>た</rt></ruby>べる` → correct tokens
- Katakana reading `受け付[ウケツ]ける` → 受/ウ, け, 付/ツ
- Mismatched kana `お茶[ちゃ]` → falls back without crashing

`RubyTextRenderer` imports android graphics classes only for bitmap rendering; the parse functions must stay callable from JVM tests (no Android calls at object init).

## Risks

- Kana-anchor split can mis-assign when a kana in the base also appears inside a kanji's reading (e.g. base 引き出し / ひきだし aligns fine; pathological cases fall back to whole-run assignment, never worse than Anki).
- Notification/widget bitmaps change slightly because they share the parser.
