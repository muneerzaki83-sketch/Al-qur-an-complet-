package com.example.data.model

object QuranCatalog {

    private data class RawSurah(
        val number: Int,
        val arabicName: String,
        val englishName: String,
        val englishMeaning: String,
        val revelationType: String,
        val ayahCount: Int,
        val startingJuz: Int
    )

    private val rawSurahs = listOf(
        RawSurah(1, "الفاتحة", "Al-Fatihah", "The Opener", "Makki", 7, 1),
        RawSurah(2, "البقرة", "Al-Baqarah", "The Cow", "Madani", 286, 1),
        RawSurah(3, "آل عمران", "Ali 'Imran", "Family of Imran", "Madani", 200, 3),
        RawSurah(4, "النساء", "An-Nisa", "The Women", "Madani", 176, 4),
        RawSurah(5, "المائدة", "Al-Ma'idah", "The Table Spread", "Madani", 120, 6),
        RawSurah(6, "الأنعام", "Al-An'am", "The Cattle", "Makki", 165, 7),
        RawSurah(7, "الأعراف", "Al-A'raf", "The Heights", "Makki", 206, 8),
        RawSurah(8, "الأنفال", "Al-Anfal", "The Spoils of War", "Madani", 75, 9),
        RawSurah(9, "التوبة", "At-Tawbah", "The Repentance", "Madani", 129, 10),
        RawSurah(10, "يونس", "Yunus", "Jonah", "Makki", 109, 11),
        RawSurah(11, "هود", "Hud", "Hud", "Makki", 123, 11),
        RawSurah(12, "يوسف", "Yusuf", "Joseph", "Makki", 111, 12),
        RawSurah(13, "الرعد", "Ar-Ra'd", "The Thunder", "Madani", 43, 13),
        RawSurah(14, "ابراهيم", "Ibrahim", "Abraham", "Makki", 52, 13),
        RawSurah(15, "الحجر", "Al-Hijr", "The Rocky Tract", "Makki", 99, 14),
        RawSurah(16, "النحل", "An-Nahl", "The Bee", "Makki", 128, 14),
        RawSurah(17, "الإسراء", "Al-Isra", "The Night Journey", "Makki", 111, 15),
        RawSurah(18, "الكهف", "Al-Kahf", "The Cave", "Makki", 110, 15),
        RawSurah(19, "مريم", "Maryam", "Mary", "Makki", 98, 16),
        RawSurah(20, "طه", "Taha", "Ta-Ha", "Makki", 135, 16),
        RawSurah(21, "الأنبياء", "Al-Anbya", "The Prophets", "Makki", 112, 17),
        RawSurah(22, "الحج", "Al-Hajj", "The Pilgrimage", "Madani", 78, 17),
        RawSurah(23, "المؤمنون", "Al-Mu'minun", "The Believers", "Makki", 118, 18),
        RawSurah(24, "النور", "An-Nur", "The Light", "Madani", 64, 18),
        RawSurah(25, "الفرقان", "Al-Furqan", "The Criterion", "Makki", 77, 18),
        RawSurah(26, "الشعراء", "Ash-Shu'ara", "The Poets", "Makki", 227, 19),
        RawSurah(27, "النمل", "An-Naml", "The Ant", "Makki", 93, 19),
        RawSurah(28, "القصص", "Al-Qasas", "The Stories", "Makki", 88, 20),
        RawSurah(29, "العنكبوت", "Al-'Ankabut", "The Spider", "Makki", 69, 20),
        RawSurah(30, "الروم", "Ar-Rum", "The Romans", "Makki", 60, 21),
        RawSurah(31, "لقمان", "Luqman", "Luqman", "Makki", 34, 21),
        RawSurah(32, "السجدة", "As-Sajdah", "The Prostration", "Makki", 30, 21),
        RawSurah(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", "Madani", 73, 21),
        RawSurah(34, "سبإ", "Saba", "Sheba", "Makki", 54, 22),
        RawSurah(35, "فاطر", "Fatir", "Originator", "Makki", 45, 22),
        RawSurah(36, "يس", "Ya-Sin", "Ya Sin", "Makki", 83, 22),
        RawSurah(37, "الصافات", "As-Saffat", "Those Who Set the Ranks", "Makki", 182, 23),
        RawSurah(38, "ص", "Sad", "The Letter Sad", "Makki", 88, 23),
        RawSurah(39, "الزمر", "Az-Zumar", "The Troops", "Makki", 75, 23),
        RawSurah(40, "غافر", "Ghafir", "The Forgiver", "Makki", 85, 24),
        RawSurah(41, "فصلت", "Fussilat", "Explained in Detail", "Makki", 54, 24),
        RawSurah(42, "الشورى", "Ash-Shuraa", "The Consultation", "Makki", 53, 25),
        RawSurah(43, "الزخرف", "Az-Zukhruf", "The Ornaments of Gold", "Makki", 89, 25),
        RawSurah(44, "الدخان", "Ad-Dukhan", "The Smoke", "Makki", 59, 25),
        RawSurah(45, "الجاثية", "Al-Jathiyah", "The Crouching", "Makki", 37, 25),
        RawSurah(46, "الأحقاف", "Al-Ahqaf", "The Wind-Curved Sandhills", "Makki", 35, 26),
        RawSurah(47, "محمد", "Muhammad", "Muhammad", "Madani", 38, 26),
        RawSurah(48, "الفتح", "Al-Fath", "The Victory", "Madani", 29, 26),
        RawSurah(49, "الحجرات", "Al-Hujurat", "The Rooms", "Madani", 18, 26),
        RawSurah(50, "ق", "Qaf", "The Letter Qaf", "Makki", 45, 26),
        RawSurah(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", "Makki", 60, 26),
        RawSurah(52, "الطور", "At-Tur", "The Mount", "Makki", 49, 27),
        RawSurah(53, "النجم", "An-Najm", "The Star", "Makki", 62, 27),
        RawSurah(54, "القمر", "Al-Qamar", "The Moon", "Makki", 55, 27),
        RawSurah(55, "الرحمن", "Ar-Rahman", "The Beneficent", "Madani", 78, 27),
        RawSurah(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", "Makki", 96, 27),
        RawSurah(57, "الحديد", "Al-Hadid", "The Iron", "Madani", 29, 27),
        RawSurah(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", "Madani", 22, 28),
        RawSurah(59, "الحشر", "Al-Hashr", "The Exile", "Madani", 24, 28),
        RawSurah(60, "الممتحنة", "Al-Mumtahanah", "She That Is to Be Examined", "Madani", 13, 28),
        RawSurah(61, "الصف", "As-Saf", "The Ranks", "Madani", 14, 28),
        RawSurah(62, "الجمعة", "Al-Jumu'ah", "The Congregation", "Madani", 11, 28),
        RawSurah(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", "Madani", 11, 28),
        RawSurah(64, "التغابن", "At-Taghabun", "The Mutual Disillusion", "Madani", 18, 28),
        RawSurah(65, "الطلاق", "At-Talaq", "The Divorce", "Madani", 12, 28),
        RawSurah(66, "التحريم", "At-Tahrim", "The Prohibition", "Madani", 12, 28),
        RawSurah(67, "الملك", "Al-Mulk", "The Sovereignty", "Makki", 30, 29),
        RawSurah(68, "القلم", "Al-Qalam", "The Pen", "Makki", 52, 29),
        RawSurah(69, "الحاقة", "Al-Haqqah", "The Reality", "Makki", 52, 29),
        RawSurah(70, "المعارج", "Al-Ma'arij", "The Ascending Stairways", "Makki", 44, 29),
        RawSurah(71, "نوح", "Nuh", "Noah", "Makki", 28, 29),
        RawSurah(72, "الجن", "Al-Jinn", "The Jinn", "Makki", 28, 29),
        RawSurah(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", "Makki", 20, 29),
        RawSurah(74, "المدثر", "Al-Muddaththir", "The Cloaked One", "Makki", 56, 29),
        RawSurah(75, "القيامة", "Al-Qiyamah", "The Resurrection", "Makki", 40, 29),
        RawSurah(76, "الانسان", "Al-Insan", "The Man", "Madani", 31, 29),
        RawSurah(77, "المرسلات", "Al-Mursalat", "The Emissaries", "Makki", 50, 29),
        RawSurah(78, "النبإ", "An-Naba", "The Tidings", "Makki", 40, 30),
        RawSurah(79, "النازعات", "An-Nazi'at", "Those Who Drag Forth", "Makki", 46, 30),
        RawSurah(80, "عبس", "'Abasa", "He Frowned", "Makki", 42, 30),
        RawSurah(81, "التكوير", "At-Takwir", "The Overthrowing", "Makki", 29, 30),
        RawSurah(82, "الإنفطار", "Al-Infitar", "The Cleaving", "Makki", 19, 30),
        RawSurah(83, "المطففين", "Al-Mutaffifin", "The Defrauding", "Makki", 36, 30),
        RawSurah(84, "الإنشقاق", "Al-Inshiqaq", "The Sundering", "Makki", 25, 30),
        RawSurah(85, "البروج", "Al-Buruj", "The Mansions of the Stars", "Makki", 22, 30),
        RawSurah(86, "الطارق", "At-Tariq", "The Nightcomer", "Makki", 17, 30),
        RawSurah(87, "الأعلى", "Al-A'la", "The Most High", "Makki", 19, 30),
        RawSurah(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", "Makki", 26, 30),
        RawSurah(89, "الفجر", "Al-Fajr", "The Dawn", "Makki", 30, 30),
        RawSurah(90, "البلد", "Al-Balad", "The City", "Makki", 20, 30),
        RawSurah(91, "الشمس", "Ash-Shams", "The Sun", "Makki", 15, 30),
        RawSurah(92, "الليل", "Al-Layl", "The Night", "Makki", 21, 30),
        RawSurah(93, "الضحى", "Ad-Duhaa", "The Morning Hours", "Makki", 11, 30),
        RawSurah(94, "الشرح", "Ash-Sharh", "The Relief", "Makki", 8, 30),
        RawSurah(95, "التين", "At-Tin", "The Fig", "Makki", 8, 30),
        RawSurah(96, "العلق", "Al-'Alaq", "The Clot", "Makki", 19, 30),
        RawSurah(97, "القدر", "Al-Qadr", "The Power", "Makki", 5, 30),
        RawSurah(98, "البينة", "Al-Bayyinah", "The Clear Proof", "Madani", 8, 30),
        RawSurah(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", "Madani", 8, 30),
        RawSurah(100, "العاديات", "Al-'Adiyat", "The Courser", "Makki", 11, 30),
        RawSurah(101, "القارعة", "Al-Qari'ah", "The Calamity", "Makki", 11, 30),
        RawSurah(102, "التكاثر", "At-Takathur", "The Rivalry in World Increase", "Makki", 8, 30),
        RawSurah(103, "العصر", "Al-'Asr", "The Declining Day", "Makki", 3, 30),
        RawSurah(104, "الهمزة", "Al-Humazah", "The Traducer", "Makki", 9, 30),
        RawSurah(105, "الفيل", "Al-Fil", "The Elephant", "Makki", 5, 30),
        RawSurah(106, "قريش", "Quraysh", "Quraysh", "Makki", 4, 30),
        RawSurah(107, "الماعون", "Al-Ma'un", "The Small Kindnesses", "Makki", 7, 30),
        RawSurah(108, "الكوثر", "Al-Kawthar", "The Abundance", "Makki", 3, 30),
        RawSurah(109, "الكافرون", "Al-Kafirun", "The Disbelievers", "Makki", 6, 30),
        RawSurah(110, "النصر", "An-Nasr", "The Divine Support", "Madani", 3, 30),
        RawSurah(111, "المسد", "Al-Masad", "The Palm Fiber", "Makki", 5, 30),
        RawSurah(112, "الإخلاص", "Al-Ikhlas", "The Sincerity", "Makki", 4, 30),
        RawSurah(113, "الفلق", "Al-Falaq", "The Daybreak", "Makki", 5, 30),
        RawSurah(114, "الناس", "An-Nas", "Mankind", "Makki", 6, 30)
    )

    val surahs: List<SurahMeta> = buildList {
        var globalCursor = 1
        for (raw in rawSurahs) {
            add(
                SurahMeta(
                    number = raw.number,
                    arabicName = raw.arabicName,
                    englishName = raw.englishName,
                    englishMeaning = raw.englishMeaning,
                    revelationType = raw.revelationType,
                    ayahCount = raw.ayahCount,
                    startingJuz = raw.startingJuz,
                    startingGlobalAyah = globalCursor
                )
            )
            globalCursor += raw.ayahCount
        }
    }

    fun getSurah(number: Int): SurahMeta =
        surahs.getOrElse((number - 1).coerceIn(0, 113)) { surahs.first() }

    val juzList: List<JuzMeta> = listOf(
        JuzMeta(1, "الم", "Alif Lam Mim", 1, 1, 2, 141),
        JuzMeta(2, "سيقول", "Sayaqul", 2, 142, 2, 252),
        JuzMeta(3, "تلك الرسل", "Tilkal Rusul", 2, 253, 3, 92),
        JuzMeta(4, "لن تنالوا", "Lan Tanalu", 3, 93, 4, 23),
        JuzMeta(5, "والمحصنات", "Wal Muhsanat", 4, 24, 4, 147),
        JuzMeta(6, "لا يحب الله", "La Yuhibbullah", 4, 148, 5, 81),
        JuzMeta(7, "وإذا سمعوا", "Wa Idha Sami'u", 5, 82, 6, 110),
        JuzMeta(8, "ولو أننا", "Wa Law Annana", 6, 111, 7, 87),
        JuzMeta(9, "قال الملأ", "Qalal Mala'u", 7, 88, 8, 40),
        JuzMeta(10, "واعلموا", "Wa'lamu", 8, 41, 9, 92),
        JuzMeta(11, "يعتذرون", "Ya'tadhirun", 9, 93, 11, 5),
        JuzMeta(12, "وما من دابة", "Wa Ma Min Dabbah", 11, 6, 12, 52),
        JuzMeta(13, "وما أبرئ", "Wa Ma Ubarri'u", 12, 53, 14, 52),
        JuzMeta(14, "ربما", "Rubama", 15, 1, 16, 128),
        JuzMeta(15, "سبحان الذي", "Subhanalladhi", 17, 1, 18, 74),
        JuzMeta(16, "قال ألم", "Qala Alam", 18, 75, 20, 135),
        JuzMeta(17, "اقترب للناس", "Iqtaraba", 21, 1, 22, 78),
        JuzMeta(18, "قد أفلح", "Qad Aflaha", 23, 1, 25, 20),
        JuzMeta(19, "وقال الذين", "Wa Qalalladhina", 25, 21, 27, 55),
        JuzMeta(20, "أمن خلق", "Amman Khalaqa", 27, 56, 29, 45),
        JuzMeta(21, "اتل ما أوحي", "Utlu Ma Uhiya", 29, 46, 33, 30),
        JuzMeta(22, "ومن يقنت", "Wa Man Yaqnut", 33, 31, 36, 27),
        JuzMeta(23, "ومالي", "Wa Mali", 36, 28, 39, 31),
        JuzMeta(24, "فمن أظلم", "Faman Azlamu", 39, 32, 41, 46),
        JuzMeta(25, "إليه يرد", "Ilayhi Yuraddu", 41, 47, 45, 37),
        JuzMeta(26, "حم", "Ha Mim", 46, 1, 51, 30),
        JuzMeta(27, "قال فما خطبكم", "Qala Fama Khatbukum", 51, 31, 57, 29),
        JuzMeta(28, "قد سمع الله", "Qad Sami'allahu", 58, 1, 66, 12),
        JuzMeta(29, "تبارك الذي", "Tabarakalladhi", 67, 1, 77, 50),
        JuzMeta(30, "عم", "'Amma", 78, 1, 114, 6)
    )

    val sajdahVerses: List<SajdahVerseMeta> = listOf(
        SajdahVerseMeta(1, 7, 206, 9, "Recommended"),
        SajdahVerseMeta(2, 13, 15, 13, "Recommended"),
        SajdahVerseMeta(3, 16, 50, 14, "Recommended"),
        SajdahVerseMeta(4, 17, 109, 15, "Recommended"),
        SajdahVerseMeta(5, 19, 58, 16, "Recommended"),
        SajdahVerseMeta(6, 22, 18, 17, "Recommended"),
        SajdahVerseMeta(7, 22, 77, 17, "Recommended"),
        SajdahVerseMeta(8, 25, 60, 19, "Recommended"),
        SajdahVerseMeta(9, 27, 26, 19, "Recommended"),
        SajdahVerseMeta(10, 32, 15, 21, "Obligatory"),
        SajdahVerseMeta(11, 38, 24, 23, "Recommended"),
        SajdahVerseMeta(12, 41, 38, 24, "Obligatory"),
        SajdahVerseMeta(13, 53, 62, 27, "Obligatory"),
        SajdahVerseMeta(14, 84, 21, 30, "Recommended"),
        SajdahVerseMeta(15, 96, 19, 30, "Obligatory")
    )

    val popularSurahNumbers = listOf(1, 18, 36, 55, 56, 67, 112, 113, 114)

    val translationEditions = listOf(
        TranslationEdition("ha.gumi", "Abubakar Mahmoud Gumi", "Hausa"),
        TranslationEdition("en.sahih", "Sahih International", "English"),
        TranslationEdition("en.yusufali", "Abdullah Yusuf Ali", "English"),
        TranslationEdition("en.pickthall", "Marmaduke Pickthall", "English"),
        TranslationEdition("en.asad", "Muhammad Asad", "English"),
        TranslationEdition("ar.muyassar", "Tafsir Al-Muyassar", "Arabic"),
        TranslationEdition("fr.hamidullah", "Muhammad Hamidullah", "French"),
        TranslationEdition("ur.jalandhry", "Fateh Muhammad Jalandhry", "Urdu"),
        TranslationEdition("sw.barwani", "Ali Muhsin Al-Barwani", "Swahili"),
        TranslationEdition("so.abduh", "Mahmud Muhammad Abduh", "Somali"),
        TranslationEdition("id.indonesian", "Ministry of Religious Affairs", "Indonesian"),
        TranslationEdition("tr.diyanet", "Diyanet İşleri", "Turkish"),
        TranslationEdition("bn.bengali", "Muhiuddin Khan", "Bengali"),
        TranslationEdition("de.aburida", "Abu Rida", "German"),
        TranslationEdition("es.cortes", "Julio Cortes", "Spanish")
    )

    val reciters = listOf(
        Reciter("ar.alafasy", "Mishary Rashid Alafasy", "Murattal • 128 kbps"),
        Reciter("ar.abdulbasitmurattal", "Abdul Basit 'Abdus Samad", "Murattal • Classic"),
        Reciter("ar.husary", "Mahmoud Khalil Al-Husary", "Mujawwad / Clear Tajweed"),
        Reciter("ar.minshawi", "Mohamed Siddiq El-Minshawi", "Murattal • Melodic"),
        Reciter("ar.mahermuaiqly", "Maher Al Muaiqly", "Haramain • 128 kbps")
    )

    val dailyVerses = listOf(
        DailyVerse(
            surahNumber = 94,
            ayahNumber = 5,
            surahName = "Ash-Sharh",
            arabicText = "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
            translationText = "For indeed, with hardship [will be] ease."
        ),
        DailyVerse(
            surahNumber = 2,
            ayahNumber = 286,
            surahName = "Al-Baqarah",
            arabicText = "لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            translationText = "Allah does not charge a soul except [with that within] its capacity."
        ),
        DailyVerse(
            surahNumber = 13,
            ayahNumber = 28,
            surahName = "Ar-Ra'd",
            arabicText = "أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            translationText = "Unquestionably, by the remembrance of Allah hearts are assured."
        ),
        DailyVerse(
            surahNumber = 2,
            ayahNumber = 152,
            surahName = "Al-Baqarah",
            arabicText = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
            translationText = "So remember Me; I will remember you. And be grateful to Me and do not deny Me."
        ),
        DailyVerse(
            surahNumber = 39,
            ayahNumber = 53,
            surahName = "Az-Zumar",
            arabicText = "لَا تَقْنَطُوا۟ مِن رَّحْمَةِ ٱللَّهِ ۚ إِنَّ ٱللَّهَ يَغْفِرُ ٱلذُّنُوبَ جَمِيعًا",
            translationText = "Do not despair of the mercy of Allah. Indeed, Allah forgives all sins."
        )
    )

    fun toArabicDigits(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch.isDigit()) arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }

    /**
     * Pre-bundled authentic verses for Al-Fatihah (Surah 1) and the 3 Quls (112, 113, 114)
     * so instant offline reading works immediately on first launch before network sync.
     */
    fun getBundledSurahFallback(surahNumber: Int): List<AyahItem>? {
        return when (surahNumber) {
            1 -> listOf(
                AyahItem(1, 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", "Bismillāhi r-raḥmāni r-raḥīm", 1, 1, 1, 1, false),
                AyahItem(1, 2, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds -", "Al-ḥamdu lillāhi rabbi l-ʿālamīn", 1, 1, 1, 1, false),
                AyahItem(1, 3, 3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", "Ar-raḥmāni r-raḥīm", 1, 1, 1, 1, false),
                AyahItem(1, 4, 4, "مَٰلِكِ يَوْمِ ٱلدِّينِ", "Sovereign of the Day of Recompense.", "Māliki yawmi d-dīn", 1, 1, 1, 1, false),
                AyahItem(1, 5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", "Iyyāka naʿbudu wa-iyyāka nastaʿīn", 1, 1, 1, 1, false),
                AyahItem(1, 6, 6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "Guide us to the straight path -", "Ihdinā ṣ-ṣirāṭa l-mustaqīm", 1, 1, 1, 1, false),
                AyahItem(1, 7, 7, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", "Ṣirāṭa lladhīna anʿamta ʿalayhim ghayri l-maghḍūbi ʿalayhim wa-lā ḍ-ḍāllīn", 1, 1, 1, 1, false)
            )
            112 -> listOf(
                AyahItem(112, 1, 6222, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", "Qul huwa llāhu aḥad", 30, 604, 554, 240, false),
                AyahItem(112, 2, 6223, "ٱللَّهُ ٱلصَّمَدُ", "Allah, the Eternal Refuge.", "Allāhu ṣ-ṣamad", 30, 604, 554, 240, false),
                AyahItem(112, 3, 6224, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "Lam yalid wa-lam yūlad", 30, 604, 554, 240, false),
                AyahItem(112, 4, 6225, "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", "Wa-lam yakun lahū kufuwan aḥad", 30, 604, 554, 240, false)
            )
            113 -> listOf(
                AyahItem(113, 1, 6226, "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", "Qul aʿūdhu bi-rabbi l-falaq", 30, 604, 555, 240, false),
                AyahItem(113, 2, 6227, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "Min sharri mā khalaq", 30, 604, 555, 240, false),
                AyahItem(113, 3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "Wa-min sharri ghāsiqin idhā waqab", 30, 604, 555, 240, false),
                AyahItem(113, 4, 6229, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ", "And from the evil of the blowers in knots", "Wa-min sharri n-naffāthāti fī l-ʿuqad", 30, 604, 555, 240, false),
                AyahItem(113, 5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", "Wa-min sharri ḥāsidin idhā ḥasad", 30, 604, 555, 240, false)
            )
            114 -> listOf(
                AyahItem(114, 1, 6231, "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", "Qul aʿūdhu bi-rabbi n-nās", 30, 604, 556, 240, false),
                AyahItem(114, 2, 6232, "مَلِكِ ٱلنَّاسِ", "The Sovereign of mankind.", "Maliki n-nās", 30, 604, 556, 240, false),
                AyahItem(114, 3, 6233, "إِلَٰهِ ٱلنَّاسِ", "The God of mankind,", "Ilāhi n-nās", 30, 604, 556, 240, false),
                AyahItem(114, 4, 6234, "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "From the evil of the retreating whisperer -", "Min sharri l-waswāsi l-khannās", 30, 604, 556, 240, false),
                AyahItem(114, 5, 6235, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "Who whispers [evil] into the breasts of mankind -", "Alladhī yuwaswisu fī ṣudūri n-nās", 30, 604, 556, 240, false),
                AyahItem(114, 6, 6236, "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "From among the jinn and mankind.\"", "Mina l-jinnati wa-n-nās", 30, 604, 556, 240, false)
            )
            else -> null
        }
    }
}
