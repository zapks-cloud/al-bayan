package com.zaid.albayan


import com.zaid.albayan.update.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Step2LogicTest {

    @Test fun updateCompareByVersionCode() {
        val info = com.zaid.albayan.update.UpdateInfo(2, "1.1.0", "n", UpdateChecker.RELEASES_URL)
        assertTrue(UpdateChecker.isNewer(info, 1))
        assertFalse(UpdateChecker.isNewer(info, 2))
        assertFalse(UpdateChecker.isNewer(info, 3))
    }
    // --- Prompt 01: basmala stripping and ayah markers ---
    @Test fun basmalaStrippedForNormalSurah() {
        val raw = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ الٓر ۚ تِلْكَ آيَاتُ الْكِتَابِ"
        assertEquals("الٓر ۚ تِلْكَ آيَاتُ الْكِتَابِ", com.zaid.albayan.data.QuranText.cleanAyahText(10, 1, raw))
    }
    @Test fun basmalaKeptForFatihah() {
        val raw = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        assertEquals(raw, com.zaid.albayan.data.QuranText.cleanAyahText(1, 1, raw))
    }
    @Test fun noBasmalaForTawbah() {
        val raw = "بَرَاءَةٌ مِنَ اللَّهِ وَرَسُولِهِ"
        assertEquals(raw, com.zaid.albayan.data.QuranText.cleanAyahText(9, 1, raw))
    }
    @Test fun basmalaVariantsStripped() {
        val raw = "بسم الله الرحمن الرحيم الٓمٓ"
        assertEquals("الٓمٓ", com.zaid.albayan.data.QuranText.cleanAyahText(2, 1, raw))
    }
    @Test fun nonFirstAyahUntouched() {
        val raw = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ نص"
        assertEquals(raw, com.zaid.albayan.data.QuranText.cleanAyahText(2, 5, raw))
    }
    @Test fun ayahMarkerArabicDigits() {
        assertEquals("﴿١﴾", com.zaid.albayan.data.QuranText.ayahMarker(1))
        assertEquals("﴿٢٨٦﴾", com.zaid.albayan.data.QuranText.ayahMarker(286))
    }

    @Test fun ayahUrlsPinnedAndShaped() {
        val u = com.zaid.albayan.data.QuranAyahImages.ayahUrl(2, 255)
        assertTrue(u.endsWith("/images/verse/2_255.png"))
        assertTrue(u.contains("thetruetruth/quran-verses-image@1d5e514"))
        assertTrue(com.zaid.albayan.data.QuranAyahImages.ayahUrl(999, 1).contains("/114_1.png"))
    }
}
