package com.azkary.app.data

import java.util.Calendar

data class DailyVerse(
    val id: String,
    val textArabic: String,
    val surahNameArabic: String,
    val verseNumber: Int
) {
    val referenceText: String
        get() = "سورة $surahNameArabic - آية $verseNumber"
}

object DailyVerseRepository {

    val ALL_DAILY_VERSES: List<DailyVerse> = listOf(
        DailyVerse(
            id = "dv_rad_28",
            textArabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            surahNameArabic = "الرعد",
            verseNumber = 28
        ),
        DailyVerse(
            id = "dv_baqarah_152",
            textArabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            surahNameArabic = "البقرة",
            verseNumber = 152
        ),
        DailyVerse(
            id = "dv_baqarah_186",
            textArabic = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ",
            surahNameArabic = "البقرة",
            verseNumber = 186
        ),
        DailyVerse(
            id = "dv_sharh_6",
            textArabic = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            surahNameArabic = "الشرح",
            verseNumber = 6
        ),
        DailyVerse(
            id = "dv_talaq_3",
            textArabic = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ",
            surahNameArabic = "الطلاق",
            verseNumber = 3
        ),
        DailyVerse(
            id = "dv_talaq_2",
            textArabic = "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا",
            surahNameArabic = "الطلاق",
            verseNumber = 2
        ),
        DailyVerse(
            id = "dv_zumar_53",
            textArabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            surahNameArabic = "الزمر",
            verseNumber = 53
        ),
        DailyVerse(
            id = "dv_ghafir_60",
            textArabic = "وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ",
            surahNameArabic = "غافر",
            verseNumber = 60
        ),
        DailyVerse(
            id = "dv_imran_173",
            textArabic = "الَّذِينَ قَالَ لَهُمُ النَّاسُ إِنَّ النَّاسَ قَدْ جَمَعُوا لَكُمْ فَاخْشَوْهُمْ فَزَادَهُمْ إِيمَانًا وَقَالُوا حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            surahNameArabic = "آل عمران",
            verseNumber = 173
        ),
        DailyVerse(
            id = "dv_ahzab_41",
            textArabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا اذْكُرُوا اللَّهَ ذِكْرًا كَثِيرًا",
            surahNameArabic = "الأحزاب",
            verseNumber = 41
        ),
        DailyVerse(
            id = "dv_taha_130",
            textArabic = "وَسَبِّحْ بِحَمْدِ رَبِّكَ قَبْلَ طُلُوعِ الشَّمْسِ وَقَبْلَ غُرُوبِهَا",
            surahNameArabic = "طه",
            verseNumber = 130
        ),
        DailyVerse(
            id = "dv_isra_82",
            textArabic = "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ",
            surahNameArabic = "الإسراء",
            verseNumber = 82
        ),
        DailyVerse(
            id = "dv_yunus_62",
            textArabic = "أَلَا إِنَّ أَوْلِيَاءَ اللَّهِ لَا خَوْفٌ عَلَيْهِمْ وَلَا هُمْ يَحْزَنُونَ",
            surahNameArabic = "يونس",
            verseNumber = 62
        ),
        DailyVerse(
            id = "dv_baqarah_286",
            textArabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            surahNameArabic = "البقرة",
            verseNumber = 286
        ),
        DailyVerse(
            id = "dv_anbiya_87",
            textArabic = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            surahNameArabic = "الأنبياء",
            verseNumber = 87
        ),
        DailyVerse(
            id = "dv_hud_88",
            textArabic = "وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ ۚ عَلَيْهِ تَوَكَّلْتُ وَإِلَيْهِ أُنِيبُ",
            surahNameArabic = "هود",
            verseNumber = 88
        ),
        DailyVerse(
            id = "dv_nahl_128",
            textArabic = "إِنَّ اللَّهَ مَعَ الَّذِينَ اتَّقَوا وَّالَّذِينَ هُم مُّحْسِنُونَ",
            surahNameArabic = "النحل",
            verseNumber = 128
        ),
        DailyVerse(
            id = "dv_tawbah_129",
            textArabic = "فَإِن تَوَلَّوْا فَقُلْ حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            surahNameArabic = "التوبة",
            verseNumber = 129
        ),
        DailyVerse(
            id = "dv_ibrahim_7",
            textArabic = "وَإِذْ تَأَذَّنَ رَبُّكُمْ لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            surahNameArabic = "إبراهيم",
            verseNumber = 7
        ),
        DailyVerse(
            id = "dv_anfal_2",
            textArabic = "إِنَّمَا الْمُؤْمِنُونَ الَّذِينَ إِذَا ذُكِرَ اللَّهُ وَجِلَتْ قُلُوبُهُمْ وَإِذَا تُلِيَتْ عَلَيْهِمْ آيَاتُهُ زَادَتْهُمْ إِيمَانًا",
            surahNameArabic = "الأنفال",
            verseNumber = 2
        ),
        DailyVerse(
            id = "dv_baqarah_255",
            textArabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            surahNameArabic = "البقرة",
            verseNumber = 255
        ),
        DailyVerse(
            id = "dv_hadid_4",
            textArabic = "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنتُمْ ۚ وَاللَّهُ بِمَا تَعْمَلُونَ بَصِيرٌ",
            surahNameArabic = "الحديد",
            verseNumber = 4
        ),
        DailyVerse(
            id = "dv_qaf_16",
            textArabic = "وَلَقَدْ خَلَقْنَا الْإِنسَانَ وَنَعْلَمُ مَا تُوَسْوِسُ بِهِ نَفْسُهُ ۖ وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ الْوَرِيدِ",
            surahNameArabic = "ق",
            verseNumber = 16
        ),
        DailyVerse(
            id = "dv_fussilat_30",
            textArabic = "إِنَّ الَّذِينَ قَالُوا رَبُّنَا اللَّهُ ثُمَّ اسْتَقَامُوا تَتَنَزَّلُ عَلَيْهِمُ الْمَلَائِكَةُ أَلَّا تَخَافُوا وَلَا تَحْزَنُوا",
            surahNameArabic = "فصلت",
            verseNumber = 30
        ),
        DailyVerse(
            id = "dv_furqan_74",
            textArabic = "وَالَّذِينَ يَقُولُونَ رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            surahNameArabic = "الفرقان",
            verseNumber = 74
        ),
        DailyVerse(
            id = "dv_duha_5",
            textArabic = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            surahNameArabic = "الضحى",
            verseNumber = 5
        ),
        DailyVerse(
            id = "dv_ala_14",
            textArabic = "قَدْ أَفْلَحَ مَن تَزَكَّىٰ",
            surahNameArabic = "الأعلى",
            verseNumber = 14
        ),
        DailyVerse(
            id = "dv_ala_15",
            textArabic = "وَذَكَرَ اسْمَ رَبِّهِ فَصَلَّىٰ",
            surahNameArabic = "الأعلى",
            verseNumber = 15
        ),
        DailyVerse(
            id = "dv_jumuah_10",
            textArabic = "وَاذْكُرُوا اللَّهَ كَثِيرًا لَّعَلَّكُمْ تُفْلِحُونَ",
            surahNameArabic = "الجمعة",
            verseNumber = 10
        ),
        DailyVerse(
            id = "dv_nur_35",
            textArabic = "اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ",
            surahNameArabic = "النور",
            verseNumber = 35
        )
    )

    /**
     * Deterministically selects a Quranic verse based on the given local calendar date.
     * The verse remains consistent throughout the entire calendar day and progresses
     * automatically from day to day.
     */
    fun getDailyVerse(cal: Calendar = Calendar.getInstance()): DailyVerse {
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val absoluteDay = year * 366 + dayOfYear
        val index = Math.floorMod(absoluteDay, ALL_DAILY_VERSES.size)
        return ALL_DAILY_VERSES[index]
    }
}
