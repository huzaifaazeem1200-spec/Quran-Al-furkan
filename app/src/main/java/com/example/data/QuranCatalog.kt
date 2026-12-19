package com.example.data

enum class RevelationType(val label: String) {
  MAKKI("Makki"),
  MADANI("Madani"),
}

data class Surah(
  val number: Int,
  val nameEnglish: String,
  val nameMeaning: String,
  val nameArabic: String,
  val ayahCount: Int,
  val revelationType: RevelationType,
  val juzRange: List<Int>,
) {
  val paddedNumber: String
    get() = number.toString().padStart(3, '0')

  val juzSummary: String
    get() = if (juzRange.size == 1) "Juz ${juzRange.first()}" else "Juz ${juzRange.first()}–${juzRange.last()}"
}

data class Reciter(
  val id: String,
  val name: String,
  val nameArabic: String,
  val style: String,
  val origin: String,
  val serverBaseUrl: String?,
  val isFeatured: Boolean = false,
  val isPlaceholder: Boolean = false,
  val accentTag: String = "",
) {
  fun audioUrlFor(surahNumber: Int): String? {
    val base = serverBaseUrl ?: return null
    val padded = surahNumber.toString().padStart(3, '0')
    return "$base$padded.mp3"
  }
}

object QuranCatalog {

  val reciters: List<Reciter> = listOf(
    Reciter(
      id = "yasir_al_dosari",
      name = "Yasir Al-Dosari",
      nameArabic = "ياسر الدوسري",
      style = "Hafs 'an Asim · Emotional",
      origin = "Riyadh · Masjid al-Haram",
      serverBaseUrl = "https://server11.mp3quran.net/yasser/",
      isFeatured = true,
      accentTag = "Featured",
    ),
    Reciter(
      id = "mishary_alafasy",
      name = "Mishary Alafasy",
      nameArabic = "مشاري العفاسي",
      style = "Hafs 'an Asim · Melodic",
      origin = "Kuwait City",
      serverBaseUrl = "https://server8.mp3quran.net/afs/",
      accentTag = "Clear",
    ),
    Reciter(
      id = "maher_al_muaiqly",
      name = "Maher Al-Muaiqly",
      nameArabic = "ماهر المعيقلي",
      style = "Hafs 'an Asim · Calm",
      origin = "Makkah",
      serverBaseUrl = "https://server12.mp3quran.net/maher/",
      accentTag = "Serene",
    ),
    Reciter(
      id = "slot_04",
      name = "Reciter Slot 04",
      nameArabic = "قارئ قريباً",
      style = "Placeholder · Adding soon",
      origin = "Future Library",
      serverBaseUrl = null,
      isPlaceholder = true,
      accentTag = "Soon",
    ),
    Reciter(
      id = "slot_05",
      name = "Reciter Slot 05",
      nameArabic = "قارئ قريباً",
      style = "Placeholder · Adding soon",
      origin = "Future Library",
      serverBaseUrl = null,
      isPlaceholder = true,
      accentTag = "Soon",
    ),
  )

  val defaultReciter: Reciter = reciters.first()

  fun reciterById(id: String): Reciter = reciters.find { it.id == id } ?: defaultReciter

  fun surahByNumber(number: Int): Surah = surahs.find { it.number == number } ?: surahs.first()

  private fun range(start: Int, end: Int): List<Int> = (start..end).toList()

  // Complete standard Mushaf order: all 114 surahs with accurate Juz mapping
  val surahs: List<Surah> = listOf(
    Surah(1, "Al-Fatihah", "The Opening", "الفاتحة", 7, RevelationType.MAKKI, listOf(1)),
    Surah(2, "Al-Baqarah", "The Cow", "البقرة", 286, RevelationType.MADANI, range(1, 3)),
    Surah(3, "Ali 'Imran", "Family of Imran", "آل عمران", 200, RevelationType.MADANI, range(3, 4)),
    Surah(4, "An-Nisa", "The Women", "النساء", 176, RevelationType.MADANI, range(4, 6)),
    Surah(5, "Al-Ma'idah", "The Table Spread", "المائدة", 120, RevelationType.MADANI, range(6, 7)),
    Surah(6, "Al-An'am", "The Cattle", "الأنعام", 165, RevelationType.MAKKI, range(7, 8)),
    Surah(7, "Al-A'raf", "The Heights", "الأعراف", 206, RevelationType.MAKKI, range(8, 9)),
    Surah(8, "Al-Anfal", "The Spoils of War", "الأنفال", 75, RevelationType.MADANI, range(9, 10)),
    Surah(9, "At-Tawbah", "The Repentance", "التوبة", 129, RevelationType.MADANI, range(10, 11)),
    Surah(10, "Yunus", "Jonah", "يونس", 109, RevelationType.MAKKI, listOf(11)),
    Surah(11, "Hud", "Hud", "هود", 123, RevelationType.MAKKI, range(11, 12)),
    Surah(12, "Yusuf", "Joseph", "يوسف", 111, RevelationType.MAKKI, range(12, 13)),
    Surah(13, "Ar-Ra'd", "The Thunder", "الرعد", 43, RevelationType.MADANI, listOf(13)),
    Surah(14, "Ibrahim", "Abraham", "إبراهيم", 52, RevelationType.MAKKI, listOf(13)),
    Surah(15, "Al-Hijr", "The Rocky Tract", "الحجر", 99, RevelationType.MAKKI, listOf(14)),
    Surah(16, "An-Nahl", "The Bee", "النحل", 128, RevelationType.MAKKI, listOf(14)),
    Surah(17, "Al-Isra", "The Night Journey", "الإسراء", 111, RevelationType.MAKKI, listOf(15)),
    Surah(18, "Al-Kahf", "The Cave", "الكهف", 110, RevelationType.MAKKI, range(15, 16)),
    Surah(19, "Maryam", "Mary", "مريم", 98, RevelationType.MAKKI, listOf(16)),
    Surah(20, "Ta-Ha", "Ta-Ha", "طه", 135, RevelationType.MAKKI, listOf(16)),
    Surah(21, "Al-Anbiya", "The Prophets", "الأنبياء", 112, RevelationType.MAKKI, listOf(17)),
    Surah(22, "Al-Hajj", "The Pilgrimage", "الحج", 78, RevelationType.MADANI, listOf(17)),
    Surah(23, "Al-Mu'minun", "The Believers", "المؤمنون", 118, RevelationType.MAKKI, listOf(18)),
    Surah(24, "An-Nur", "The Light", "النور", 64, RevelationType.MADANI, listOf(18)),
    Surah(25, "Al-Furqan", "The Criterion", "الفرقان", 77, RevelationType.MAKKI, range(18, 19)),
    Surah(26, "Ash-Shu'ara", "The Poets", "الشعراء", 227, RevelationType.MAKKI, listOf(19)),
    Surah(27, "An-Naml", "The Ant", "النمل", 93, RevelationType.MAKKI, range(19, 20)),
    Surah(28, "Al-Qasas", "The Stories", "القصص", 88, RevelationType.MAKKI, listOf(20)),
    Surah(29, "Al-'Ankabut", "The Spider", "العنكبوت", 69, RevelationType.MAKKI, range(20, 21)),
    Surah(30, "Ar-Rum", "The Romans", "الروم", 60, RevelationType.MAKKI, listOf(21)),
    Surah(31, "Luqman", "Luqman", "لقمان", 34, RevelationType.MAKKI, listOf(21)),
    Surah(32, "As-Sajdah", "The Prostration", "السجدة", 30, RevelationType.MAKKI, listOf(21)),
    Surah(33, "Al-Ahzab", "The Combined Forces", "الأحزاب", 73, RevelationType.MADANI, range(21, 22)),
    Surah(34, "Saba", "Sheba", "سبأ", 54, RevelationType.MAKKI, listOf(22)),
    Surah(35, "Fatir", "Originator", "فاطر", 45, RevelationType.MAKKI, listOf(22)),
    Surah(36, "Ya-Sin", "Ya Sin", "يس", 83, RevelationType.MAKKI, range(22, 23)),
    Surah(37, "As-Saffat", "Those in Ranks", "الصافات", 182, RevelationType.MAKKI, listOf(23)),
    Surah(38, "Sad", "The Letter Sad", "ص", 88, RevelationType.MAKKI, listOf(23)),
    Surah(39, "Az-Zumar", "The Troops", "الزمر", 75, RevelationType.MAKKI, range(23, 24)),
    Surah(40, "Ghafir", "The Forgiver", "غافر", 85, RevelationType.MAKKI, listOf(24)),
    Surah(41, "Fussilat", "Explained in Detail", "فصلت", 54, RevelationType.MAKKI, range(24, 25)),
    Surah(42, "Ash-Shura", "The Consultation", "الشورى", 53, RevelationType.MAKKI, listOf(25)),
    Surah(43, "Az-Zukhruf", "Ornaments of Gold", "الزخرف", 89, RevelationType.MAKKI, listOf(25)),
    Surah(44, "Ad-Dukhan", "The Smoke", "الدخان", 59, RevelationType.MAKKI, listOf(25)),
    Surah(45, "Al-Jathiyah", "The Crouching", "الجاثية", 37, RevelationType.MAKKI, listOf(25)),
    Surah(46, "Al-Ahqaf", "Wind-Curved Sandhills", "الأحقاف", 35, RevelationType.MAKKI, listOf(26)),
    Surah(47, "Muhammad", "Muhammad", "محمد", 38, RevelationType.MADANI, listOf(26)),
    Surah(48, "Al-Fath", "The Victory", "الفتح", 29, RevelationType.MADANI, listOf(26)),
    Surah(49, "Al-Hujurat", "The Rooms", "الحجرات", 18, RevelationType.MADANI, listOf(26)),
    Surah(50, "Qaf", "The Letter Qaf", "ق", 45, RevelationType.MAKKI, listOf(26)),
    Surah(51, "Adh-Dhariyat", "Winnowing Winds", "الذاريات", 60, RevelationType.MAKKI, range(26, 27)),
    Surah(52, "At-Tur", "The Mount", "الطور", 49, RevelationType.MAKKI, listOf(27)),
    Surah(53, "An-Najm", "The Star", "النجم", 62, RevelationType.MAKKI, listOf(27)),
    Surah(54, "Al-Qamar", "The Moon", "القمر", 55, RevelationType.MAKKI, listOf(27)),
    Surah(55, "Ar-Rahman", "The Beneficent", "الرحمن", 78, RevelationType.MADANI, listOf(27)),
    Surah(56, "Al-Waqi'ah", "The Inevitable", "الواقعة", 96, RevelationType.MAKKI, listOf(27)),
    Surah(57, "Al-Hadid", "The Iron", "الحديد", 29, RevelationType.MADANI, listOf(27)),
    Surah(58, "Al-Mujadila", "The Pleading Woman", "المجادلة", 22, RevelationType.MADANI, listOf(28)),
    Surah(59, "Al-Hashr", "The Exile", "الحشر", 24, RevelationType.MADANI, listOf(28)),
    Surah(60, "Al-Mumtahanah", "She to be Examined", "الممتحنة", 13, RevelationType.MADANI, listOf(28)),
    Surah(61, "As-Saf", "The Ranks", "الصف", 14, RevelationType.MADANI, listOf(28)),
    Surah(62, "Al-Jumu'ah", "The Congregation", "الجمعة", 11, RevelationType.MADANI, listOf(28)),
    Surah(63, "Al-Munafiqun", "The Hypocrites", "المنافقون", 11, RevelationType.MADANI, listOf(28)),
    Surah(64, "At-Taghabun", "Mutual Disillusion", "التغابن", 18, RevelationType.MADANI, listOf(28)),
    Surah(65, "At-Talaq", "The Divorce", "الطلاق", 12, RevelationType.MADANI, listOf(28)),
    Surah(66, "At-Tahrim", "The Prohibition", "التحريم", 12, RevelationType.MADANI, listOf(28)),
    Surah(67, "Al-Mulk", "The Sovereignty", "الملك", 30, RevelationType.MAKKI, listOf(29)),
    Surah(68, "Al-Qalam", "The Pen", "القلم", 52, RevelationType.MAKKI, listOf(29)),
    Surah(69, "Al-Haqqah", "The Reality", "الحاقة", 52, RevelationType.MAKKI, listOf(29)),
    Surah(70, "Al-Ma'arij", "Ascending Stairways", "المعارج", 44, RevelationType.MAKKI, listOf(29)),
    Surah(71, "Nuh", "Noah", "نوح", 28, RevelationType.MAKKI, listOf(29)),
    Surah(72, "Al-Jinn", "The Jinn", "الجن", 28, RevelationType.MAKKI, listOf(29)),
    Surah(73, "Al-Muzzammil", "The Enshrouded One", "المزمل", 20, RevelationType.MAKKI, listOf(29)),
    Surah(74, "Al-Muddaththir", "The Cloaked One", "المدثر", 56, RevelationType.MAKKI, listOf(29)),
    Surah(75, "Al-Qiyamah", "The Resurrection", "القيامة", 40, RevelationType.MAKKI, listOf(29)),
    Surah(76, "Al-Insan", "The Man", "الإنسان", 31, RevelationType.MADANI, listOf(29)),
    Surah(77, "Al-Mursalat", "The Emissaries", "المرسلات", 50, RevelationType.MAKKI, listOf(29)),
    Surah(78, "An-Naba", "The Tidings", "النبأ", 40, RevelationType.MAKKI, listOf(30)),
    Surah(79, "An-Nazi'at", "Those Who Drag Forth", "النازعات", 46, RevelationType.MAKKI, listOf(30)),
    Surah(80, "'Abasa", "He Frowned", "عبس", 42, RevelationType.MAKKI, listOf(30)),
    Surah(81, "At-Takwir", "The Overthrowing", "التكوير", 29, RevelationType.MAKKI, listOf(30)),
    Surah(82, "Al-Infitar", "The Cleaving", "الإنفطار", 19, RevelationType.MAKKI, listOf(30)),
    Surah(83, "Al-Mutaffifin", "The Defrauding", "المطففين", 36, RevelationType.MAKKI, listOf(30)),
    Surah(84, "Al-Inshiqaq", "The Sundering", "الإنشقاق", 25, RevelationType.MAKKI, listOf(30)),
    Surah(85, "Al-Buruj", "Mansions of the Stars", "البروج", 22, RevelationType.MAKKI, listOf(30)),
    Surah(86, "At-Tariq", "The Nightcomer", "الطارق", 17, RevelationType.MAKKI, listOf(30)),
    Surah(87, "Al-A'la", "The Most High", "الأعلى", 19, RevelationType.MAKKI, listOf(30)),
    Surah(88, "Al-Ghashiyah", "The Overwhelming", "الغاشية", 26, RevelationType.MAKKI, listOf(30)),
    Surah(89, "Al-Fajr", "The Dawn", "الفجر", 30, RevelationType.MAKKI, listOf(30)),
    Surah(90, "Al-Balad", "The City", "البلد", 20, RevelationType.MAKKI, listOf(30)),
    Surah(91, "Ash-Shams", "The Sun", "الشمس", 15, RevelationType.MAKKI, listOf(30)),
    Surah(92, "Al-Layl", "The Night", "الليل", 21, RevelationType.MAKKI, listOf(30)),
    Surah(93, "Ad-Duhaa", "Morning Hours", "الضحى", 11, RevelationType.MAKKI, listOf(30)),
    Surah(94, "Ash-Sharh", "The Relief", "الشرح", 8, RevelationType.MAKKI, listOf(30)),
    Surah(95, "At-Tin", "The Fig", "التين", 8, RevelationType.MAKKI, listOf(30)),
    Surah(96, "Al-'Alaq", "The Clot", "العلق", 19, RevelationType.MAKKI, listOf(30)),
    Surah(97, "Al-Qadr", "The Power", "القدر", 5, RevelationType.MAKKI, listOf(30)),
    Surah(98, "Al-Bayyinah", "The Clear Proof", "البينة", 8, RevelationType.MADANI, listOf(30)),
    Surah(99, "Az-Zalzalah", "The Earthquake", "الزلزلة", 8, RevelationType.MADANI, listOf(30)),
    Surah(100, "Al-'Adiyat", "The Courser", "العاديات", 11, RevelationType.MAKKI, listOf(30)),
    Surah(101, "Al-Qari'ah", "The Calamity", "القارعة", 11, RevelationType.MAKKI, listOf(30)),
    Surah(102, "At-Takathur", "Rivalry in Increase", "التكاثر", 8, RevelationType.MAKKI, listOf(30)),
    Surah(103, "Al-'Asr", "The Declining Day", "العصر", 3, RevelationType.MAKKI, listOf(30)),
    Surah(104, "Al-Humazah", "The Traducer", "الهمزة", 9, RevelationType.MAKKI, listOf(30)),
    Surah(105, "Al-Fil", "The Elephant", "الفيل", 5, RevelationType.MAKKI, listOf(30)),
    Surah(106, "Quraysh", "Quraysh", "قريش", 4, RevelationType.MAKKI, listOf(30)),
    Surah(107, "Al-Ma'un", "Small Kindnesses", "الماعون", 7, RevelationType.MAKKI, listOf(30)),
    Surah(108, "Al-Kawthar", "The Abundance", "الكوثر", 3, RevelationType.MAKKI, listOf(30)),
    Surah(109, "Al-Kafirun", "The Disbelievers", "الكافرون", 6, RevelationType.MAKKI, listOf(30)),
    Surah(110, "An-Nasr", "The Divine Support", "النصر", 3, RevelationType.MADANI, listOf(30)),
    Surah(111, "Al-Masad", "The Palm Fiber", "المسد", 5, RevelationType.MAKKI, listOf(30)),
    Surah(112, "Al-Ikhlas", "The Sincerity", "الإخلاص", 4, RevelationType.MAKKI, listOf(30)),
    Surah(113, "Al-Falaq", "The Daybreak", "الفلق", 5, RevelationType.MAKKI, listOf(30)),
    Surah(114, "An-Nas", "Mankind", "الناس", 6, RevelationType.MAKKI, listOf(30)),
  )
}
