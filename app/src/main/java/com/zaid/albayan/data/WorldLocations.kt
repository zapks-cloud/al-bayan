package com.zaid.albayan.data

/**
 * Bundled country -> city directory for the location picker (works fully offline).
 * Coordinates are approximate city centers; [tzId] is the IANA zone used to align
 * prayer wall times, the countdown and the Hijri date on one timezone basis.
 */
data class CityEntry(
    val nameAr: String,
    val lat: Double,
    val lng: Double,
    val tzId: String
)

data class CountryEntry(
    val nameAr: String,
    val cities: List<CityEntry>
)

object WorldLocations {

    val COUNTRIES: List<CountryEntry> = listOf(
        CountryEntry("السعودية", listOf(
            CityEntry("مكة المكرمة", 21.4225, 39.8262, "Asia/Riyadh"),
            CityEntry("المدينة المنورة", 24.4672, 39.6112, "Asia/Riyadh"),
            CityEntry("الرياض", 24.7136, 46.6753, "Asia/Riyadh"),
            CityEntry("جدة", 21.4858, 39.1925, "Asia/Riyadh"),
            CityEntry("الدمام", 26.4207, 50.0888, "Asia/Riyadh")
        )),
        CountryEntry("المغرب", listOf(
            CityEntry("الرباط", 34.0209, -6.8416, "Africa/Casablanca"),
            CityEntry("الدار البيضاء", 33.5731, -7.5898, "Africa/Casablanca"),
            CityEntry("فاس", 34.0181, -5.0078, "Africa/Casablanca"),
            CityEntry("مراكش", 31.6295, -7.9811, "Africa/Casablanca"),
            CityEntry("طنجة", 35.7595, -5.8340, "Africa/Casablanca"),
            CityEntry("أكادير", 30.4278, -9.5981, "Africa/Casablanca")
        )),
        CountryEntry("الجزائر", listOf(
            CityEntry("الجزائر العاصمة", 36.7538, 3.0588, "Africa/Algiers"),
            CityEntry("وهران", 35.6987, -0.6349, "Africa/Algiers"),
            CityEntry("قسنطينة", 36.3650, 6.6147, "Africa/Algiers")
        )),
        CountryEntry("تونس", listOf(
            CityEntry("تونس العاصمة", 36.8065, 10.1815, "Africa/Tunis"),
            CityEntry("صفاقس", 34.7406, 10.7603, "Africa/Tunis")
        )),
        CountryEntry("ليبيا", listOf(
            CityEntry("طرابلس", 32.8752, 13.1875, "Africa/Tripoli"),
            CityEntry("بنغازي", 32.1167, 20.0667, "Africa/Tripoli")
        )),
        CountryEntry("مصر", listOf(
            CityEntry("القاهرة", 30.0444, 31.2357, "Africa/Cairo"),
            CityEntry("الإسكندرية", 31.2001, 29.9187, "Africa/Cairo"),
            CityEntry("الجيزة", 30.0131, 31.2089, "Africa/Cairo"),
            CityEntry("أسوان", 24.0889, 32.8998, "Africa/Cairo")
        )),
        CountryEntry("السودان", listOf(
            CityEntry("الخرطوم", 15.5007, 32.5599, "Africa/Khartoum")
        )),
        CountryEntry("موريتانيا", listOf(
            CityEntry("نواكشوط", 18.0735, -15.9582, "Africa/Nouakchott")
        )),
        CountryEntry("الأردن", listOf(
            CityEntry("عمّان", 31.9454, 35.9284, "Asia/Amman"),
            CityEntry("إربد", 32.5556, 35.8500, "Asia/Amman")
        )),
        CountryEntry("فلسطين", listOf(
            CityEntry("القدس", 31.7683, 35.2137, "Asia/Jerusalem"),
            CityEntry("غزة", 31.5017, 34.4668, "Asia/Gaza"),
            CityEntry("رام الله", 31.9038, 35.2034, "Asia/Jerusalem")
        )),
        CountryEntry("لبنان", listOf(
            CityEntry("بيروت", 33.8938, 35.5018, "Asia/Beirut"),
            CityEntry("طرابلس", 34.4333, 35.8333, "Asia/Beirut")
        )),
        CountryEntry("سوريا", listOf(
            CityEntry("دمشق", 33.5138, 36.2765, "Asia/Damascus"),
            CityEntry("حلب", 36.2021, 37.1343, "Asia/Damascus")
        )),
        CountryEntry("العراق", listOf(
            CityEntry("بغداد", 33.3152, 44.3661, "Asia/Baghdad"),
            CityEntry("البصرة", 30.5085, 47.7804, "Asia/Baghdad"),
            CityEntry("الموصل", 36.3350, 43.1189, "Asia/Baghdad"),
            CityEntry("أربيل", 36.1911, 44.0092, "Asia/Baghdad")
        )),
        CountryEntry("الكويت", listOf(
            CityEntry("مدينة الكويت", 29.3759, 47.9774, "Asia/Kuwait")
        )),
        CountryEntry("البحرين", listOf(
            CityEntry("المنامة", 26.2285, 50.5860, "Asia/Bahrain")
        )),
        CountryEntry("قطر", listOf(
            CityEntry("الدوحة", 25.2854, 51.5310, "Asia/Qatar")
        )),
        CountryEntry("الإمارات", listOf(
            CityEntry("دبي", 25.2048, 55.2708, "Asia/Dubai"),
            CityEntry("أبوظبي", 24.4539, 54.3773, "Asia/Dubai"),
            CityEntry("الشارقة", 25.3463, 55.4209, "Asia/Dubai")
        )),
        CountryEntry("عُمان", listOf(
            CityEntry("مسقط", 23.5880, 58.3829, "Asia/Muscat"),
            CityEntry("صلالة", 17.0151, 54.0924, "Asia/Muscat")
        )),
        CountryEntry("اليمن", listOf(
            CityEntry("صنعاء", 15.3694, 44.1910, "Asia/Aden"),
            CityEntry("عدن", 12.7855, 45.0187, "Asia/Aden")
        )),
        CountryEntry("تركيا", listOf(
            CityEntry("إسطنبول", 41.0082, 28.9784, "Europe/Istanbul"),
            CityEntry("أنقرة", 39.9334, 32.8597, "Europe/Istanbul"),
            CityEntry("إزمير", 38.4237, 27.1428, "Europe/Istanbul"),
            CityEntry("بورصة", 40.1885, 29.0610, "Europe/Istanbul")
        )),
        CountryEntry("باكستان", listOf(
            CityEntry("كراتشي", 24.8607, 67.0011, "Asia/Karachi"),
            CityEntry("لاهور", 31.5204, 74.3587, "Asia/Karachi"),
            CityEntry("إسلام آباد", 33.6844, 73.0479, "Asia/Karachi")
        )),
        CountryEntry("الهند", listOf(
            CityEntry("نيودلهي", 28.6139, 77.2090, "Asia/Kolkata"),
            CityEntry("مومباي", 19.0760, 72.8777, "Asia/Kolkata"),
            CityEntry("حيدر آباد", 17.3850, 78.4867, "Asia/Kolkata"),
            CityEntry("لكناو", 26.8467, 80.9462, "Asia/Kolkata")
        )),
        CountryEntry("بنغلاديش", listOf(
            CityEntry("دكا", 23.8103, 90.4125, "Asia/Dhaka"),
            CityEntry("شيتاغونغ", 22.3569, 91.7832, "Asia/Dhaka")
        )),
        CountryEntry("إندونيسيا", listOf(
            CityEntry("جاكرتا", -6.2088, 106.8456, "Asia/Jakarta"),
            CityEntry("سورابايا", -7.2575, 112.7521, "Asia/Jakarta"),
            CityEntry("باندونغ", -6.9175, 107.6191, "Asia/Jakarta")
        )),
        CountryEntry("ماليزيا", listOf(
            CityEntry("كوالالمبور", 3.1390, 101.6869, "Asia/Kuala_Lumpur")
        )),
        CountryEntry("نيجيريا", listOf(
            CityEntry("لاغوس", 6.5244, 3.3792, "Africa/Lagos"),
            CityEntry("كانو", 12.0022, 8.5920, "Africa/Lagos")
        )),
        CountryEntry("السنغال", listOf(
            CityEntry("داكار", 14.7167, -17.4677, "Africa/Dakar")
        )),
        CountryEntry("مالي", listOf(
            CityEntry("باماكو", 12.6392, -8.0029, "Africa/Bamako")
        )),
        CountryEntry("النيجر", listOf(
            CityEntry("نيامي", 13.5116, 2.1254, "Africa/Niamey")
        )),
        CountryEntry("تشاد", listOf(
            CityEntry("نجامينا", 12.1348, 15.0557, "Africa/Ndjamena")
        )),
        CountryEntry("الصومال", listOf(
            CityEntry("مقديشو", 2.0469, 45.3182, "Africa/Mogadishu")
        )),
        CountryEntry("إثيوبيا", listOf(
            CityEntry("أديس أبابا", 8.9806, 38.7578, "Africa/Addis_Ababa")
        )),
        CountryEntry("كينيا", listOf(
            CityEntry("نيروبي", -1.2921, 36.8219, "Africa/Nairobi")
        )),
        CountryEntry("جنوب أفريقيا", listOf(
            CityEntry("جوهانسبرغ", -26.2041, 28.0473, "Africa/Johannesburg"),
            CityEntry("كيب تاون", -33.9249, 18.4241, "Africa/Johannesburg")
        )),
        CountryEntry("بريطانيا", listOf(
            CityEntry("لندن", 51.5074, -0.1278, "Europe/London"),
            CityEntry("برمنغهام", 52.4862, -1.8904, "Europe/London"),
            CityEntry("مانشستر", 53.4808, -2.2426, "Europe/London")
        )),
        CountryEntry("فرنسا", listOf(
            CityEntry("باريس", 48.8566, 2.3522, "Europe/Paris"),
            CityEntry("مرسيليا", 43.2965, 5.3698, "Europe/Paris"),
            CityEntry("ليون", 45.7640, 4.8357, "Europe/Paris")
        )),
        CountryEntry("ألمانيا", listOf(
            CityEntry("برلين", 52.5200, 13.4050, "Europe/Berlin"),
            CityEntry("ميونخ", 48.1351, 11.5820, "Europe/Berlin"),
            CityEntry("فرانكفورت", 50.1109, 8.6821, "Europe/Berlin")
        )),
        CountryEntry("إسبانيا", listOf(
            CityEntry("مدريد", 40.4168, -3.7038, "Europe/Madrid"),
            CityEntry("برشلونة", 41.3874, 2.1686, "Europe/Madrid"),
            CityEntry("قرطبة", 37.8882, -4.7794, "Europe/Madrid")
        )),
        CountryEntry("إيطاليا", listOf(
            CityEntry("روما", 41.9028, 12.4964, "Europe/Rome"),
            CityEntry("ميلانو", 45.4642, 9.1900, "Europe/Rome")
        )),
        CountryEntry("هولندا", listOf(
            CityEntry("أمستردام", 52.3676, 4.9041, "Europe/Amsterdam"),
            CityEntry("روتردام", 51.9244, 4.4777, "Europe/Amsterdam")
        )),
        CountryEntry("بلجيكا", listOf(
            CityEntry("بروكسل", 50.8503, 4.3517, "Europe/Brussels")
        )),
        CountryEntry("السويد", listOf(
            CityEntry("ستوكهولم", 59.3293, 18.0686, "Europe/Stockholm"),
            CityEntry("مالمو", 55.6050, 13.0038, "Europe/Stockholm")
        )),
        CountryEntry("النرويج", listOf(
            CityEntry("أوسلو", 59.9139, 10.7522, "Europe/Oslo")
        )),
        CountryEntry("أمريكا", listOf(
            CityEntry("نيويورك", 40.7128, -74.0060, "America/New_York"),
            CityEntry("شيكاغو", 41.8781, -87.6298, "America/Chicago"),
            CityEntry("هيوستن", 29.7604, -95.3698, "America/Chicago"),
            CityEntry("لوس أنجلوس", 34.0522, -118.2437, "America/Los_Angeles"),
            CityEntry("ديربورن", 42.3223, -83.1763, "America/Detroit")
        )),
        CountryEntry("كندا", listOf(
            CityEntry("تورونتو", 43.6532, -79.3832, "America/Toronto"),
            CityEntry("مونتريال", 45.5017, -73.5673, "America/Toronto"),
            CityEntry("فانكوفر", 49.2827, -123.1207, "America/Vancouver")
        )),
        CountryEntry("أستراليا", listOf(
            CityEntry("سيدني", -33.8688, 151.2093, "Australia/Sydney"),
            CityEntry("ملبورن", -37.8136, 144.9631, "Australia/Melbourne")
        ))
    )

    fun searchCountries(query: String): List<CountryEntry> {
        val q = query.trim()
        if (q.isEmpty()) return COUNTRIES
        return COUNTRIES.filter { it.nameAr.contains(q) }
    }

    fun searchCities(country: CountryEntry, query: String): List<CityEntry> {
        val q = query.trim()
        if (q.isEmpty()) return country.cities
        return country.cities.filter { it.nameAr.contains(q) }
    }
}
