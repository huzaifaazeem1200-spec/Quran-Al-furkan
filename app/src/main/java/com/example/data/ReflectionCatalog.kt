package com.example.data

data class AyahVerse(
  val surahNumber: Int,
  val ayahNumber: Int,
  val arabic: String,
  val translation: String,
)

enum class DuaCategory(val label: String) {
  MORNING_EVENING("Morning & Evening"),
  TRAVEL("Travel"),
  PROTECTION("Protection"),
  EASE_GRATITUDE("Ease & Gratitude"),
}

data class DuaItem(
  val id: String,
  val title: String,
  val category: DuaCategory,
  val arabic: String,
  val transliteration: String,
  val translation: String,
  val reference: String,
)

data class HadithItem(
  val id: String,
  val topic: String,
  val arabic: String,
  val translation: String,
  val source: String,
)

object ReflectionCatalog {

  val curatedAyahSurahNumbers: List<Int> = listOf(1, 2, 18, 36, 55, 67, 93, 94, 112, 113, 114)

  val ayahsBySurah: Map<Int, List<AyahVerse>> = mapOf(
    1 to listOf(
      AyahVerse(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful."),
      AyahVerse(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "All praise is due to Allah, Lord of the worlds."),
      AyahVerse(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful."),
      AyahVerse(1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense."),
      AyahVerse(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help."),
      AyahVerse(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path —"),
      AyahVerse(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked anger or of those who are astray."),
    ),
    2 to listOf(
      AyahVerse(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ", "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great."),
      AyahVerse(2, 286, "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا", "Allah does not charge a soul except with that within its capacity."),
    ),
    18 to listOf(
      AyahVerse(18, 10, "رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا", "Our Lord, grant us from Yourself mercy and prepare for us from our affair right guidance."),
      AyahVerse(18, 46, "الْمَالُ وَالْبَنُونَ زِينَةُ الْحَيَاةِ الدُّنْيَا ۖ وَالْبَاقِيَاتُ الصَّالِحَاتُ خَيْرٌ عِندَ رَبِّكَ ثَوَابًا وَخَيْرٌ أَمَلًا", "Wealth and children are adornment of the worldly life. But the enduring good deeds are better to your Lord for reward and better for one's hope."),
    ),
    36 to listOf(
      AyahVerse(36, 1, "يس", "Ya, Sin."),
      AyahVerse(36, 2, "وَالْقُرْآنِ الْحَكِيمِ", "By the wise Quran."),
      AyahVerse(36, 3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "Indeed you are from among the messengers."),
      AyahVerse(36, 58, "سَلَامٌ قَوْلًا مِّن رَّبٍّ رَّحِيمٍ", "Peace — a word from a Merciful Lord."),
    ),
    55 to listOf(
      AyahVerse(55, 1, "الرَّحْمَٰنُ", "The Most Merciful."),
      AyahVerse(55, 2, "عَلَّمَ الْقُرْآنَ", "Taught the Quran."),
      AyahVerse(55, 3, "خَلَقَ الْإِنسَانَ", "Created mankind."),
      AyahVerse(55, 4, "عَلَّمَهُ الْبَيَانَ", "And taught him eloquence."),
      AyahVerse(55, 13, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "So which of the favors of your Lord would you deny?"),
    ),
    67 to listOf(
      AyahVerse(67, 1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Blessed is He in whose hand is dominion, and He is over all things competent."),
      AyahVerse(67, 2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ", "Who created death and life to test you as to which of you is best in deed — and He is the Exalted in Might, the Forgiving."),
    ),
    93 to listOf(
      AyahVerse(93, 1, "وَالضُّحَىٰ", "By the morning brightness."),
      AyahVerse(93, 2, "وَاللَّيْلِ إِذَا سَجَىٰ", "And by the night when it covers with darkness."),
      AyahVerse(93, 3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Your Lord has not taken leave of you, nor has He detested you."),
      AyahVerse(93, 5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "And your Lord is going to give you, and you will be satisfied."),
    ),
    94 to listOf(
      AyahVerse(94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Did We not expand for you your breast?"),
      AyahVerse(94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "For indeed, with hardship will be ease."),
      AyahVerse(94, 6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Indeed, with hardship will be ease."),
      AyahVerse(94, 8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "And to your Lord direct your longing."),
    ),
    112 to listOf(
      AyahVerse(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, He is Allah, who is One."),
      AyahVerse(112, 2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge."),
      AyahVerse(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born."),
      AyahVerse(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent."),
    ),
    113 to listOf(
      AyahVerse(113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, I seek refuge in the Lord of daybreak."),
      AyahVerse(113, 2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created."),
      AyahVerse(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles."),
      AyahVerse(113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots."),
      AyahVerse(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies."),
    ),
    114 to listOf(
      AyahVerse(114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, I seek refuge in the Lord of mankind."),
      AyahVerse(114, 2, "مَلِكِ النَّاسِ", "The Sovereign of mankind."),
      AyahVerse(114, 3, "إِلَٰهِ النَّاسِ", "The God of mankind."),
      AyahVerse(114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer."),
      AyahVerse(114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers into the breasts of mankind."),
      AyahVerse(114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind."),
    ),
  )

  val duas: List<DuaItem> = listOf(
    DuaItem(
      id = "morning_contentment",
      title = "Morning Remembrance",
      category = DuaCategory.MORNING_EVENING,
      arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
      transliteration = "Asbahna wa asbahal-mulku lillah, wal-hamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
      translation = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone.",
      reference = "Sahih Muslim 2723",
    ),
    DuaItem(
      id = "evening_protection",
      title = "Evening Gratitude",
      category = DuaCategory.MORNING_EVENING,
      arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
      transliteration = "Amsayna wa amsal-mulku lillah, wal-hamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
      translation = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone.",
      reference = "Sahih Muslim 2723",
    ),
    DuaItem(
      id = "beneficial_knowledge",
      title = "After Fajr Prayer",
      category = DuaCategory.MORNING_EVENING,
      arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
      transliteration = "Allahumma inni as'aluka 'ilman nafi'an, wa rizqan tayyiban, wa 'amalan mutaqabbalan.",
      translation = "O Allah, I ask You for beneficial knowledge, wholesome provision, and accepted deeds.",
      reference = "Sunan Ibn Majah 925",
    ),
    DuaItem(
      id = "travel_dua",
      title = "When Starting a Journey",
      category = DuaCategory.TRAVEL,
      arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ",
      transliteration = "Subhanalladhi sakhkhara lana hadha wa ma kunna lahu muqrinin, wa inna ila rabbina lamunqalibun.",
      translation = "Glory to Him who has subjected this to us, for we could never have accomplished it ourselves, and surely to our Lord we will return.",
      reference = "Surah Az-Zukhruf 43:13–14",
    ),
    DuaItem(
      id = "protection_harm",
      title = "Protection from Harm",
      category = DuaCategory.PROTECTION,
      arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
      transliteration = "Bismillahilladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-Sami'ul-'Alim.",
      translation = "In the name of Allah, with whose name nothing on earth or in the heavens can cause harm, and He is the All-Hearing, the All-Knowing.",
      reference = "Sunan Abi Dawud 5088",
    ),
    DuaItem(
      id = "protection_refuge",
      title = "Refuge in Allah's Words",
      category = DuaCategory.PROTECTION,
      arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
      transliteration = "A'udhu bi-kalimatillahit-tammati min sharri ma khalaq.",
      translation = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
      reference = "Sahih Muslim 2708",
    ),
    DuaItem(
      id = "steadfast_heart",
      title = "Steadfastness & Guidance",
      category = DuaCategory.EASE_GRATITUDE,
      arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
      transliteration = "Ya muqallibal-qulub, thabbit qalbi 'ala dinik.",
      translation = "O Turner of the hearts, keep my heart firm upon Your religion.",
      reference = "Jami' at-Tirmidhi 2140",
    ),
    DuaItem(
      id = "goodness_both_worlds",
      title = "Goodness in Both Worlds",
      category = DuaCategory.EASE_GRATITUDE,
      arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
      transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
      translation = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
      reference = "Surah Al-Baqarah 2:201",
    ),
  )

  val hadiths: List<HadithItem> = listOf(
    HadithItem(
      id = "intentions",
      topic = "Intention",
      arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
      translation = "Actions are judged by intentions, and every person will have what they intended.",
      source = "Sahih al-Bukhari 1",
    ),
    HadithItem(
      id = "best_quran",
      topic = "Quran",
      arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
      translation = "The best among you are those who learn the Quran and teach it.",
      source = "Sahih al-Bukhari 5027",
    ),
    HadithItem(
      id = "gentle_words",
      topic = "Kindness",
      arabic = "وَالْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ",
      translation = "And a good word is charity.",
      source = "Sahih al-Bukhari 2989",
    ),
    HadithItem(
      id = "ease_path",
      topic = "Knowledge",
      arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
      translation = "Whoever takes a path in search of knowledge, Allah makes easy for him a path to Paradise.",
      source = "Sahih Muslim 2699",
    ),
    HadithItem(
      id = "smiling_charity",
      topic = "Character",
      arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
      translation = "Your smile for your brother is a charity.",
      source = "Jami' at-Tirmidhi 1956",
    ),
    HadithItem(
      id = "gratitude_people",
      topic = "Gratitude",
      arabic = "مَنْ لَا يَشْكُرُ النَّاسَ لَا يَشْكُرُ اللَّهَ",
      translation = "Whoever does not thank people has not thanked Allah.",
      source = "Jami' at-Tirmidhi 1954",
    ),
    HadithItem(
      id = "mercy_merciful",
      topic = "Mercy",
      arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَٰنُ، ارْحَمُوا مَنْ فِي الْأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
      translation = "The merciful are shown mercy by the Most Merciful. Show mercy to those on earth, and the One in the heavens will show mercy to you.",
      source = "Jami' at-Tirmidhi 1924",
    ),
  )
}
