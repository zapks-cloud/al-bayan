package com.zaid.albayan.data

object IslamicConstants {

    // Favicon icons from authoritative websites (per user instruction to use icons from favicon website)
    const val FAVICON_QURAN = "https://www.google.com/s2/favicons?domain=quran.com&sz=128"
    const val FAVICON_MP3QURAN = "https://www.google.com/s2/favicons?domain=mp3quran.net&sz=128"
    const val FAVICON_SUNNAH = "https://www.google.com/s2/favicons?domain=sunnah.com&sz=128"
    const val FAVICON_ALADHAN = "https://www.google.com/s2/favicons?domain=aladhan.com&sz=128"
    const val FAVICON_ISLAMWEB = "https://www.google.com/s2/favicons?domain=islamweb.net&sz=128"

    const val MAKKAH_LAT = 21.4225
    const val MAKKAH_LNG = 39.8262

    val CALCULATION_METHODS = listOf(
        CalcMethodOption(4, "جامعة أم القرى - مكة المكرمة", "الخليج والجزيرة العربية"),
        CalcMethodOption(3, "رابطة العالم الإسلامي", "أوروبا والشرق الأقصى"),
        CalcMethodOption(5, "الهيئة المصرية العامة للمساحة", "مصر وأفريقيا والشام"),
        CalcMethodOption(2, "الجمعية الإسلامية لأمريكا الشمالية (ISNA)", "أمريكا الشمالية"),
        CalcMethodOption(1, "جامعة العلوم الإسلامية بكراتشي", "باكستان وجنوب آسيا"),
        CalcMethodOption(21, "وزارة الأوقاف والشؤون الإسلامية - المغرب", "المغرب"),
        CalcMethodOption(19, "وزارة الشؤون الدينية والأوقاف - الجزائر", "الجزائر"),
        CalcMethodOption(18, "الشؤون الدينية - تونس", "تونس"),
        CalcMethodOption(12, "الاتحاد الإسلامي بفرنسا", "فرنسا"),
        CalcMethodOption(13, "رئاسة الشؤون الدينية - تركيا", "تركيا"),
        CalcMethodOption(16, "إدارة الشؤون الإسلامية - دبي", "دبي"),
        CalcMethodOption(9, "الكويت", "الكويت"),
        CalcMethodOption(10, "قطر", "قطر"),
        CalcMethodOption(15, "لجنة رؤية الهلال العالمية", "مناطق خطوط العرض العالية")
    )

    val SURAHS: List<SurahMetadata> = listOf(
        SurahMetadata(1, "الفاتحة", "Al-Fatihah", 7, true),
        SurahMetadata(2, "البقرة", "Al-Baqarah", 286, false),
        SurahMetadata(3, "آل عمران", "Ali 'Imran", 200, false),
        SurahMetadata(4, "النساء", "An-Nisa", 176, false),
        SurahMetadata(5, "المائدة", "Al-Ma'idah", 120, false),
        SurahMetadata(6, "الأنعام", "Al-An'am", 165, true),
        SurahMetadata(7, "الأعراف", "Al-A'raf", 206, true),
        SurahMetadata(8, "الأنفال", "Al-Anfal", 75, false),
        SurahMetadata(9, "التوبة", "At-Tawbah", 129, false),
        SurahMetadata(10, "يونس", "Yunus", 109, true),
        SurahMetadata(11, "هود", "Hud", 123, true),
        SurahMetadata(12, "يوسف", "Yusuf", 111, true),
        SurahMetadata(13, "الرعد", "Ar-Ra'd", 43, false),
        SurahMetadata(14, "إبراهيم", "Ibrahim", 52, true),
        SurahMetadata(15, "الحجر", "Al-Hijr", 99, true),
        SurahMetadata(16, "النحل", "An-Nahl", 128, true),
        SurahMetadata(17, "الإسراء", "Al-Isra", 111, true),
        SurahMetadata(18, "الكهف", "Al-Kahf", 110, true),
        SurahMetadata(19, "مريم", "Maryam", 98, true),
        SurahMetadata(20, "طه", "Taha", 135, true),
        SurahMetadata(21, "الأنبياء", "Al-Anbiya", 112, true),
        SurahMetadata(22, "الحج", "Al-Hajj", 78, false),
        SurahMetadata(23, "المؤمنون", "Al-Mu'minun", 118, true),
        SurahMetadata(24, "النور", "An-Nur", 64, false),
        SurahMetadata(25, "الفرقان", "Al-Furqan", 77, true),
        SurahMetadata(26, "الشعراء", "Ash-Shu'ara", 227, true),
        SurahMetadata(27, "النمل", "An-Naml", 93, true),
        SurahMetadata(28, "القصص", "Al-Qasas", 88, true),
        SurahMetadata(29, "العنكبوت", "Al-'Ankabut", 69, true),
        SurahMetadata(30, "الروم", "Ar-Rum", 60, true),
        SurahMetadata(31, "لقمان", "Luqman", 34, true),
        SurahMetadata(32, "السجدة", "As-Sajdah", 30, true),
        SurahMetadata(33, "الأحزاب", "Al-Ahzab", 73, false),
        SurahMetadata(34, "سبأ", "Saba", 54, true),
        SurahMetadata(35, "فاطر", "Fatir", 45, true),
        SurahMetadata(36, "يس", "Ya-Sin", 83, true),
        SurahMetadata(37, "الصافات", "As-Saffat", 182, true),
        SurahMetadata(38, "ص", "Sad", 88, true),
        SurahMetadata(39, "الزمر", "Az-Zumar", 75, true),
        SurahMetadata(40, "غافر", "Ghafir", 85, true),
        SurahMetadata(41, "فصلت", "Fussilat", 54, true),
        SurahMetadata(42, "الشورى", "Ash-Shuraa", 53, true),
        SurahMetadata(43, "الزخرف", "Az-Zukhruf", 89, true),
        SurahMetadata(44, "الدخان", "Ad-Dukhan", 59, true),
        SurahMetadata(45, "الجاثية", "Al-Jathiyah", 37, true),
        SurahMetadata(46, "الأحقاف", "Al-Ahqaf", 35, true),
        SurahMetadata(47, "محمد", "Muhammad", 38, false),
        SurahMetadata(48, "الفتح", "Al-Fath", 29, false),
        SurahMetadata(49, "الحجرات", "Al-Hujurat", 18, false),
        SurahMetadata(50, "ق", "Qaf", 45, true),
        SurahMetadata(51, "الذاريات", "Adh-Dhariyat", 60, true),
        SurahMetadata(52, "الطور", "At-Tur", 49, true),
        SurahMetadata(53, "النجم", "An-Najm", 62, true),
        SurahMetadata(54, "القمر", "Al-Qamar", 55, true),
        SurahMetadata(55, "الرحمن", "Ar-Rahman", 78, false),
        SurahMetadata(56, "الواقعة", "Al-Waqi'ah", 96, true),
        SurahMetadata(57, "الحديد", "Al-Hadid", 29, false),
        SurahMetadata(58, "المجادلة", "Al-Mujadila", 22, false),
        SurahMetadata(59, "الحشر", "Al-Hashr", 24, false),
        SurahMetadata(60, "الممتحنة", "Al-Mumtahanah", 13, false),
        SurahMetadata(61, "الصف", "As-Saf", 14, false),
        SurahMetadata(62, "الجمعة", "Al-Jumu'ah", 11, false),
        SurahMetadata(63, "المنافقون", "Al-Munafiqun", 11, false),
        SurahMetadata(64, "التغابن", "At-Taghabun", 18, false),
        SurahMetadata(65, "الطلاق", "At-Talaq", 12, false),
        SurahMetadata(66, "التحريم", "At-Tahrim", 12, false),
        SurahMetadata(67, "الملك", "Al-Mulk", 30, true),
        SurahMetadata(68, "القلم", "Al-Qalam", 52, true),
        SurahMetadata(69, "الحاقة", "Al-Haqqah", 52, true),
        SurahMetadata(70, "المعارج", "Al-Ma'arij", 44, true),
        SurahMetadata(71, "نوح", "Nuh", 28, true),
        SurahMetadata(72, "الجن", "Al-Jinn", 28, true),
        SurahMetadata(73, "المزمل", "Al-Muzzammil", 20, true),
        SurahMetadata(74, "المدثر", "Al-Muddaththir", 56, true),
        SurahMetadata(75, "القيامة", "Al-Qiyamah", 40, true),
        SurahMetadata(76, "الإنسان", "Al-Insan", 31, false),
        SurahMetadata(77, "المرسلات", "Al-Mursalat", 50, true),
        SurahMetadata(78, "النبأ", "An-Naba", 40, true),
        SurahMetadata(79, "النازعات", "An-Nazi'at", 46, true),
        SurahMetadata(80, "عبس", "'Abasa", 42, true),
        SurahMetadata(81, "التكوير", "At-Takwir", 29, true),
        SurahMetadata(82, "الانفطار", "Al-Infitar", 19, true),
        SurahMetadata(83, "المطففين", "Al-Mutaffifin", 36, true),
        SurahMetadata(84, "الانشقاق", "Al-Inshiqaq", 25, true),
        SurahMetadata(85, "البروج", "Al-Buruj", 22, true),
        SurahMetadata(86, "الطارق", "At-Tariq", 17, true),
        SurahMetadata(87, "الأعلى", "Al-A'la", 19, true),
        SurahMetadata(88, "الغاشية", "Al-Ghashiyah", 26, true),
        SurahMetadata(89, "الفجر", "Al-Fajr", 30, true),
        SurahMetadata(90, "البلد", "Al-Balad", 20, true),
        SurahMetadata(91, "الشمس", "Ash-Shams", 15, true),
        SurahMetadata(92, "الليل", "Al-Layl", 21, true),
        SurahMetadata(93, "الضحى", "Ad-Duhaa", 11, true),
        SurahMetadata(94, "الشرح", "Ash-Sharh", 8, true),
        SurahMetadata(95, "التين", "At-Tin", 8, true),
        SurahMetadata(96, "العلق", "Al-'Alaq", 19, true),
        SurahMetadata(97, "القدر", "Al-Qadr", 5, true),
        SurahMetadata(98, "البينة", "Al-Bayyinah", 8, false),
        SurahMetadata(99, "الزلزلة", "Az-Zalzalah", 8, false),
        SurahMetadata(100, "العاديات", "Al-'Adiyat", 11, true),
        SurahMetadata(101, "القارعة", "Al-Qari'ah", 11, true),
        SurahMetadata(102, "التكاثر", "At-Takathur", 8, true),
        SurahMetadata(103, "العصر", "Al-'Asr", 3, true),
        SurahMetadata(104, "الهمزة", "Al-Humazah", 9, true),
        SurahMetadata(105, "الفيل", "Al-Fil", 5, true),
        SurahMetadata(106, "قريش", "Quraysh", 4, true),
        SurahMetadata(107, "الماعون", "Al-Ma'un", 7, true),
        SurahMetadata(108, "الكوثر", "Al-Kawthar", 3, true),
        SurahMetadata(109, "الكافرون", "Al-Kafirun", 6, true),
        SurahMetadata(110, "النصر", "An-Nasr", 3, false),
        SurahMetadata(111, "المسد", "Al-Masad", 5, true),
        SurahMetadata(112, "الإخلاص", "Al-Ikhlas", 4, true),
        SurahMetadata(113, "الفلق", "Al-Falaq", 5, true),
        SurahMetadata(114, "الناس", "An-Nas", 6, true)
    )

    val DEFAULT_RECITERS: List<ReciterItem> = listOf(
        ReciterItem(
            id = 1,
            name = "مشاري راشد العفاسي",
            rewaya = "حفص عن عاصم",
            serverUrl = "https://server8.mp3quran.net/afs/",
            surahList = (1..114).toList()
        ),
        ReciterItem(
            id = 2,
            name = "عبد الباسط عبد الصمد",
            rewaya = "حفص عن عاصم - مرتل",
            serverUrl = "https://server7.mp3quran.net/basit/",
            surahList = (1..114).toList()
        ),
        ReciterItem(
            id = 3,
            name = "عبد الرحمن السديس",
            rewaya = "حفص عن عاصم",
            serverUrl = "https://server11.mp3quran.net/sds/",
            surahList = (1..114).toList()
        ),
        ReciterItem(
            id = 4,
            name = "ماهر المعيقلي",
            rewaya = "حفص عن عاصم",
            serverUrl = "https://server12.mp3quran.net/maher/",
            surahList = (1..114).toList()
        ),
        ReciterItem(
            id = 5,
            name = "سعد الغامدي",
            rewaya = "حفص عن عاصم",
            serverUrl = "https://server7.mp3quran.net/s_gmd/",
            surahList = (1..114).toList()
        ),
        ReciterItem(
            id = 6,
            name = "محمود خليل الحصري",
            rewaya = "حفص عن عاصم",
            serverUrl = "https://server13.mp3quran.net/husr/",
            surahList = (1..114).toList()
        ),
        ReciterItem(
            id = 7,
            name = "ياسر الدوسري",
            rewaya = "حفص عن عاصم",
            serverUrl = "https://server11.mp3quran.net/yasser/",
            surahList = (1..114).toList()
        )
    )

    val ADHKAR_LIST: List<DhikrItem> = listOf(
        // Morning
        DhikrItem(
            id = 101,
            category = AdhkarCategory.MORNING,
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            targetCount = 1,
            virtue = "حفظ وبركة في بداية اليوم"
        ),
        DhikrItem(
            id = 102,
            category = AdhkarCategory.MORNING,
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            targetCount = 1,
            virtue = "سيد الاستغفار — من قالها موقناً بها حين يصبح دخل الجنة"
        ),
        DhikrItem(
            id = 103,
            category = AdhkarCategory.MORNING,
            arabicText = "بِسْمِ اللهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            targetCount = 3,
            virtue = "من قالها ثلاثاً لم يضره شيء"
        ),
        DhikrItem(
            id = 104,
            category = AdhkarCategory.MORNING,
            arabicText = "سُبْحَانَ اللهِ وَبِحَمْدِهِ: عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            targetCount = 3,
            virtue = "أجر مضاعف يملأ الميزان"
        ),
        DhikrItem(
            id = 105,
            category = AdhkarCategory.MORNING,
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            targetCount = 7,
            virtue = "من قالها سبع مرات كفاه الله ما أهمه من أمر الدنيا والآخرة"
        ),
        // Evening
        DhikrItem(
            id = 201,
            category = AdhkarCategory.EVENING,
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            targetCount = 1,
            virtue = "شكر الله وحفظه في المساء"
        ),
        DhikrItem(
            id = 202,
            category = AdhkarCategory.EVENING,
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            targetCount = 3,
            virtue = "تحصين وحماية من كل سوء في الليل"
        ),
        DhikrItem(
            id = 203,
            category = AdhkarCategory.EVENING,
            arabicText = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            targetCount = 1,
            virtue = "تجديد التوكل على الله عند المساء"
        ),
        DhikrItem(
            id = 204,
            category = AdhkarCategory.EVENING,
            arabicText = "رَضِيتُ بِاللهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            targetCount = 3,
            virtue = "من قالها ثلاثاً حين يمسي كان حقاً على الله أن يرضيه يوم القيامة"
        ),
        // Sleep
        DhikrItem(
            id = 301,
            category = AdhkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            targetCount = 1,
            virtue = "حفظ الروح والنفس أثناء النوم"
        ),
        DhikrItem(
            id = 302,
            category = AdhkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            targetCount = 1,
            virtue = "سنة النبي ﷺ عند وضع الرأس على الوسادة"
        ),
        DhikrItem(
            id = 303,
            category = AdhkarCategory.SLEEP,
            arabicText = "سُبْحَانَ اللَّهِ (33)، وَالْحَمْدُ لِلَّهِ (33)، وَاللَّهُ أَكْبَرُ (34).",
            targetCount = 33,
            virtue = "وصية النبي ﷺ لفاطمة وعلي رضي الله عنهما قبل النوم"
        )
    )

    val HADITHS: List<HadithItem> = listOf(
        HadithItem(
            id = 1,
            arabicText = "«خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ»",
            narrator = "رواه عثمان بن عفان رضي الله عنه",
            source = "صحيح البخاري"
        ),
        HadithItem(
            id = 2,
            arabicText = "«كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ»",
            narrator = "رواه أبو هريرة رضي الله عنه",
            source = "متفق عليه"
        ),
        HadithItem(
            id = 3,
            arabicText = "«مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ، مَثَلُ الْحَيِّ وَالْمَيِّتِ»",
            narrator = "رواه أبو موسى الأشعري رضي الله عنه",
            source = "صحيح البخاري"
        ),
        HadithItem(
            id = 4,
            arabicText = "«أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ»",
            narrator = "روت عائشة أم المؤمنين رضي الله عنها",
            source = "صحيح مسلم"
        ),
        HadithItem(
            id = 5,
            arabicText = "«اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ»",
            narrator = "رواه أبو أمامة الباهلي رضي الله عنه",
            source = "صحيح مسلم"
        ),
        HadithItem(
            id = 6,
            arabicText = "«مَنْ صَلَّى الْبَرْدَيْنِ دَخَلَ الْجَنَّةَ»",
            narrator = "رواه أبو موسى الأشعري رضي الله عنه",
            source = "متفق عليه"
        ),
        HadithItem(
            id = 7,
            arabicText = "«الطُّهُورُ شَطْرُ الْإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ»",
            narrator = "رواه أبو مالك الأشعري رضي الله عنه",
            source = "صحيح مسلم"
        )
    )

    fun getFallbackSurahAyahs(surahId: Int): List<AyahItem> {
        return when (surahId) {
            1 -> listOf(
                AyahItem(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
                AyahItem(2, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"),
                AyahItem(3, 3, "الرَّحْمَٰنِ الرَّحِيمِ"),
                AyahItem(4, 4, "مَالِكِ يَوْمِ الدِّينِ"),
                AyahItem(5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"),
                AyahItem(6, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ"),
                AyahItem(7, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ")
            )
            112 -> listOf(
                AyahItem(1, 6222, "قُلْ هُوَ اللَّهُ أَحَدٌ"),
                AyahItem(2, 6223, "اللَّهُ الصَّمَدُ"),
                AyahItem(3, 6224, "لَمْ يَلِدْ وَلَمْ يُولَدْ"),
                AyahItem(4, 6225, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ")
            )
            113 -> listOf(
                AyahItem(1, 6226, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ"),
                AyahItem(2, 6227, "مِن شَرِّ مَا خَلَقَ"),
                AyahItem(3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ"),
                AyahItem(4, 6229, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ"),
                AyahItem(5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ")
            )
            114 -> listOf(
                AyahItem(1, 6231, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ"),
                AyahItem(2, 6232, "مَلِكِ النَّاسِ"),
                AyahItem(3, 6233, "إِلَٰهِ النَّاسِ"),
                AyahItem(4, 6234, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ"),
                AyahItem(5, 6235, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ"),
                AyahItem(6, 6236, "مِنَ الْجِنَّةِ وَالنَّاسِ")
            )
            else -> listOf(
                AyahItem(1, surahId * 100 + 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
                AyahItem(2, surahId * 100 + 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ")
            )
        }
    }
}
