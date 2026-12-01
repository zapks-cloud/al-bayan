package com.zaid.albayan.data

/** Quran text helpers: basmala stripping and ayah end markers. Pure functions, unit-tested. */
object QuranText {

    private val DIACRITICS = ('\u064B'..'\u065F').toSet() + '\u0670' + ('\u06D6'..'\u06ED').toSet()

    private fun normalizeChar(c: Char): Char? = when {
        c.isWhitespace() -> null
        c in DIACRITICS || c == '\u0640' -> null
        c == 'ا' || c == 'إ' || c == 'أ' || c == 'آ' || c == 'ٱ' -> 'ا'
        c == 'ى' -> 'ي'
        c == 'ة' -> 'ه'
        else -> c
    }

    private fun normalize(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s) normalizeChar(c)?.let { sb.append(it) }
        return sb.toString()
    }

    private const val BASMALA = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    private val BASMALA_NORM = normalize(BASMALA) // "بسماللهالرحمنالرحيم"

    /**
     * Removes a leading basmala (with any diacritics/alef variants) from [text].
     * Compares on the normalized form and cuts the matching original characters, so no fixed length is assumed.
     * Returns the text unchanged when it does not start with the basmala.
     */
    fun stripLeadingBasmala(text: String): String {
        var j = 0
        var i = 0
        while (i < text.length && j < BASMALA_NORM.length) {
            val c = text[i]
            if (c.isWhitespace()) { i++; continue }
            val n = normalizeChar(c)
            if (n == null) { i++; continue }           // diacritic inside the basmala
            if (n == BASMALA_NORM[j]) { j++; i++; continue }
            return text                                 // mismatch: no basmala here
        }
        if (j < BASMALA_NORM.length) return text        // ran out of text before matching
        // consume trailing diacritics/space that belong to the basmala
        while (i < text.length && (text[i].isWhitespace() || normalizeChar(text[i]) == null)) i++
        return text.substring(i)
    }

    /** Ayah 1 cleanup: the API prepends the basmala for every surah except 1 (part of the ayah) and 9 (none). */
    fun cleanAyahText(surahNumber: Int, numberInSurah: Int, text: String): String =
        if (numberInSurah == 1 && surahNumber != 1 && surahNumber != 9) stripLeadingBasmala(text) else text

    private val ARABIC_INDIC = charArrayOf('٠','١','٢','٣','٤','٥','٦','٧','٨','٩')

    /** End-of-ayah ornament with Arabic-Indic digits: ﴿١﴾ */
    fun ayahMarker(n: Int): String {
        val digits = n.toString().map { ARABIC_INDIC[it - '0'] }.joinToString("")
        return "﴿$digits﴾"
    }
}
