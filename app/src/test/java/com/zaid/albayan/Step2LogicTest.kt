package com.zaid.albayan

import com.zaid.albayan.data.AyahItem
import com.zaid.albayan.data.PageBlock
import com.zaid.albayan.data.QuranPageImages
import com.zaid.albayan.data.QuranPageMap
import com.zaid.albayan.update.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Step2LogicTest {
    private val ayahs = listOf(
        AyahItem(1, 1, "a", page = 2), AyahItem(2, 2, "b", page = 2), AyahItem(3, 3, "c", page = 3)
    )
    // Surah 2: ayah 1 on page 2, ayah 2 starts on page 2 and runs over onto page 3 (blok 2), ayah 3 starts page 3.
    private val map = QuranPageMap(1080, 1745, mapOf(2 to listOf(
        PageBlock(2, 1, 1, 300, 100, 800, 100),
        PageBlock(2, 2, 1, 500, 100, 800, 100),
        PageBlock(2, 2, 2, 75, 100, 800, 100),
        PageBlock(2, 3, 1, 300, 100, 800, 100)
    )))

    @Test fun hitOnPage() = assertEquals(1, QuranPageImages.ayahAt(map, 2, ayahs, 2, 500f, 350f)?.numberInSurah)
    @Test fun spilloverOntoNextPage() = assertEquals(2, QuranPageImages.ayahAt(map, 2, ayahs, 3, 500f, 100f)?.numberInSurah)
    @Test fun ayahOnNextPageHit() = assertEquals(3, QuranPageImages.ayahAt(map, 2, ayahs, 3, 500f, 350f)?.numberInSurah)
    @Test fun missOnFrame() = assertNull(QuranPageImages.ayahAt(map, 2, ayahs, 2, 5f, 5f))
    @Test fun otherSurahIgnored() = assertNull(QuranPageImages.ayahAt(map, 3, ayahs, 2, 500f, 350f))
    @Test fun urlsPinnedAndPadded() {
        assertTrue(QuranPageImages.pageUrl(2).endsWith("/md/002.png"))
        assertTrue(QuranPageImages.pageUrl(2).contains("@df1ca931"))
        assertTrue(QuranPageImages.pageUrl(9999).endsWith("/604.png"))
    }

    @Test fun updateCompareByVersionCode() {
        val info = com.zaid.albayan.update.UpdateInfo(2, "1.1.0", "n", UpdateChecker.RELEASES_URL)
        assertTrue(UpdateChecker.isNewer(info, 1))
        assertFalse(UpdateChecker.isNewer(info, 2))
        assertFalse(UpdateChecker.isNewer(info, 3))
    }
}
