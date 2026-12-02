package com.zaid.albayan.data

/**
 * Per-ayah Quran images: one PNG per verse from the quran-verses-image project
 * (MIT license), pinned to a single commit and fetched on demand over the
 * jsDelivr CDN. 6236 images at images/verse/{surah}_{ayah}.png cover the whole
 * Quran; each image carries its ayah number in the end-of-ayah ornament.
 * Nothing is bundled in the app or this repository.
 */
object QuranAyahImages {

    const val REPO_URL = "https://github.com/thetruetruth/quran-verses-image"

    private const val BASE =
        "https://cdn.jsdelivr.net/gh/thetruetruth/quran-verses-image@1d5e514d32c6e823e2ca57ab727e6c481ae01d69/images/verse"

    fun ayahUrl(surah: Int, ayah: Int): String {
        val s = surah.coerceIn(1, 114)
        return "$BASE/${s}_${ayah}.png"
    }
}
