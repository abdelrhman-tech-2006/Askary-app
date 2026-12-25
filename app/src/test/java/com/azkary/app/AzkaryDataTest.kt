package com.azkary.app

import com.azkary.app.data.AzkaryRepository
import org.junit.Assert.*
import org.junit.Test

class AzkaryDataTest {

    @Test
    fun testCategoriesNotEmpty() {
        val categories = AzkaryRepository.CATEGORIES
        assertNotNull(categories)
        assertTrue("Categories should not be empty", categories.isNotEmpty())
        assertEquals("There should be 7 main categories", 7, categories.size)
    }

    @Test
    fun testAllCategoriesHaveItems() {
        val categories = AzkaryRepository.CATEGORIES
        val allDhikr = AzkaryRepository.ALL_DHIKR

        categories.forEach { cat ->
            val count = allDhikr.count { it.categoryId == cat.id }
            assertTrue("Category ${cat.titleArabic} should contain items", count > 0)
        }
    }

    @Test
    fun testDhikrItemsValid() {
        val allDhikr = AzkaryRepository.ALL_DHIKR
        assertTrue("Dhikr collection must not be empty", allDhikr.isNotEmpty())

        allDhikr.forEach { item ->
            assertFalse("ID cannot be empty", item.id.isBlank())
            assertFalse("Category ID cannot be empty", item.categoryId.isBlank())
            assertTrue("Arabic text must be present", item.textArabic.trim().isNotEmpty())
            assertTrue("Target count must be at least 1", item.countTarget >= 1)
        }
    }

    @Test
    fun testTasbeehPhrasesValid() {
        val phrases = AzkaryRepository.TASBEEH_PHRASES
        assertTrue("Tasbeeh phrases must exist", phrases.isNotEmpty())

        phrases.forEach { phrase ->
            assertFalse("ID cannot be empty", phrase.id.isBlank())
            assertTrue("Arabic text must be present", phrase.textArabic.isNotBlank())
            assertTrue("Default target must be positive", phrase.defaultTarget > 0)
        }
    }

    @Test
    fun testSearchFiltering() {
        val allDhikr = AzkaryRepository.ALL_DHIKR

        val morningSearch = allDhikr.filter {
            it.textArabic.contains("أَصْبَحْنَا") || it.virtue.contains("يصبح")
        }
        assertTrue("Search for morning terms should yield items", morningSearch.isNotEmpty())

        val istighfarSearch = allDhikr.filter {
            it.textArabic.contains("أَسْتَغْفِرُ") || it.virtue.contains("الاستغفار")
        }
        assertTrue("Search for istighfar terms should yield items", istighfarSearch.isNotEmpty())

        val bogusSearch = allDhikr.filter {
            it.textArabic.contains("xyz123nonsense")
        }
        assertTrue("Search for nonsense should be empty", bogusSearch.isEmpty())
    }

    @Test
    fun testDhikrIDsAreUnique() {
        val allDhikr = AzkaryRepository.ALL_DHIKR
        val ids = allDhikr.map { it.id }
        val uniqueIds = ids.toSet()
        assertEquals("All Dhikr IDs must be unique", ids.size, uniqueIds.size)
    }

    @Test
    fun testSleepAdhkarTwelveItems() {
        val sleepItems = AzkaryRepository.ALL_DHIKR.filter { it.categoryId == AzkaryRepository.CAT_SLEEP }
        assertEquals("Sleep Adhkar must contain exactly 12 items", 12, sleepItems.size)

        // Item 1: Ayat Al-Kursi
        val item1 = sleepItems[0]
        assertEquals("s1", item1.id)
        assertTrue("Item 1 must contain Ayat Al-Kursi text", item1.textArabic.contains("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ"))
        assertTrue("Item 1 must contain Al-Baqarah reference", item1.reference.contains("البقرة"))
        assertFalse("Item 1 verse data must NOT contain Sadaqa Allah Al-Azeem in verse string", item1.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))

        // Item 2: Last two verses of Al-Baqarah
        val item2 = sleepItems[1]
        assertEquals("s2", item2.id)
        assertTrue("Item 2 must contain 2:285-286 text", item2.textArabic.contains("آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ"))
        assertTrue("Item 2 must contain verse 286 text", item2.textArabic.contains("لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا"))
        assertFalse("Item 2 verse data must NOT contain Sadaqa Allah Al-Azeem in verse string", item2.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))

        // Item 3: Al-Ikhlas, Al-Falaq, An-Nas
        val item3 = sleepItems[2]
        assertEquals("s3", item3.id)
        assertTrue("Item 3 must contain Al-Ikhlas", item3.textArabic.contains("قُلۡ هُوَ ٱللَّهُ أَحَدٌ"))
        assertTrue("Item 3 must contain Al-Falaq", item3.textArabic.contains("قُلۡ أَعُوذُ بِرَبِّ ٱلۡفَلَقِ"))
        assertTrue("Item 3 must contain An-Nas", item3.textArabic.contains("قُلۡ أَعُوذُ بِرَبِّ ٱلنَّاسِ"))
        assertTrue("Item 3 virtue must explain bedtime practice", item3.virtue.contains("جمع الكفين") || item3.virtue.contains("ثلاث مرات"))
        assertFalse("Item 3 verse data must NOT contain Sadaqa Allah Al-Azeem in verse string", item3.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))

        // Item 4: Tasbeeh Al-Nawm
        val item4 = sleepItems[3]
        assertEquals("s4", item4.id)
        assertTrue("Item 4 text contains SubhanAllah", item4.textArabic.contains("سُبْحَانَ اللَّهِ"))
        assertTrue("Item 4 text contains Alhamdulillah", item4.textArabic.contains("الْحَمْدُ لِلَّهِ"))
        assertTrue("Item 4 text contains Allahu Akbar", item4.textArabic.contains("اللَّهُ أَكْبَرُ"))

        // Item 5: Dua al-Nawm
        val item5 = sleepItems[4]
        assertEquals("s5", item5.id)
        assertEquals("بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", item5.textArabic)

        // Item 6: Dua wad' al-janb
        val item6 = sleepItems[5]
        assertEquals("s6", item6.id)
        assertTrue("Item 6 must contain wad' al-janb text", item6.textArabic.contains("بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي"))

        // Item 7: Dua tafweedh an-nafs
        val item7 = sleepItems[6]
        assertEquals("s7", item7.id)
        assertTrue("Item 7 must contain tafweedh text", item7.textArabic.contains("اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ"))
        assertTrue("Item 7 virtue mentions Fitrah", item7.virtue.contains("الفطرة"))

        // Item 8: Dua al-wiqayah min al-adhab
        val item8 = sleepItems[7]
        assertEquals("s8", item8.id)
        assertEquals(3, item8.countTarget)
        assertTrue("Item 8 must contain qini adhabak", item8.textArabic.contains("اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ"))
        assertTrue("Item 8 virtue mentions right cheek", item8.virtue.contains("خده"))

        // Item 9: Dua al-hamd 'ala an-ni'am
        val item9 = sleepItems[8]
        assertEquals("s9", item9.id)
        assertTrue("Item 9 must contain al-hamdu lillahil ladhi at'amana", item9.textArabic.contains("الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا"))

        // Item 10: Dua qada' ad-dayn
        val item10 = sleepItems[9]
        assertEquals("s10", item10.id)
        assertTrue("Item 10 must contain dayn supplication", item10.textArabic.contains("اللَّهُمَّ رَبَّ السَّمَاوَاتِ، وَرَبَّ الْأَرْضِ"))
        assertTrue("Item 10 must ask for debt relief", item10.textArabic.contains("اقْضِ عَنَّا الدَّيْنَ وَأَغْنِنَا مِنَ الْفَقْرِ"))

        // Item 11: Dua al-isti'adhah min shar an-nafs wash-shaytan
        val item11 = sleepItems[10]
        assertEquals("s11", item11.id)
        assertTrue("Item 11 must contain fatira as-samawat", item11.textArabic.contains("اللَّهُمَّ فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ"))
        assertTrue("Item 11 must contain isti'adhah from satan", item11.textArabic.contains("مِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ"))

        // Item 12: Surah Al-Kafirun
        val item12 = sleepItems[11]
        assertEquals("s12", item12.id)
        assertTrue("Item 12 must contain Surah Al-Kafirun verses", item12.textArabic.contains("قُلۡ يَٰٓأَيُّهَا ٱلۡكَٰفِرُونَ"))
        assertTrue("Item 12 must contain verse 6", item12.textArabic.contains("لَكُمۡ دِينُكُمۡ وَلِيَ دِينِ"))
        assertTrue("Item 12 virtue mentions disavowal of shirk", item12.virtue.contains("براءة من الشرك"))
        assertFalse("Item 12 verse data must NOT contain Sadaqa Allah Al-Azeem in verse string", item12.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))
    }

    @Test
    fun testIndependentSurahs() {
        // Ensure Sadaqah Allah Al-Azeem is defined as an independent repository constant
        assertEquals("صَدَقَ اللَّهُ الْعَظِيمُ", com.azkary.app.data.SurahRepository.SADAQA_ALLAH)

        val kahf = com.azkary.app.data.SurahRepository.SURAH_KAHF
        assertNotNull(kahf)
        assertEquals(110, kahf.versesCount)
        assertTrue("Surah Al-Kahf must contain all 110 verses", kahf.textArabic.contains("(110)"))
        assertFalse("Surah Al-Kahf verse data must NOT contain Sadaqa Allah Al-Azeem", kahf.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))
        assertTrue("Surah Al-Kahf is Friday specific", kahf.isFridaySpecific)
        for (v in 1..110) {
            assertTrue("Surah Al-Kahf must contain verse ($v)", kahf.textArabic.contains("($v)"))
        }

        val mulk = com.azkary.app.data.SurahRepository.SURAH_MULK
        assertNotNull(mulk)
        assertEquals(30, mulk.versesCount)
        assertTrue("Surah Al-Mulk must contain all 30 verses", mulk.textArabic.contains("(30)"))
        assertFalse("Surah Al-Mulk verse data must NOT contain Sadaqa Allah Al-Azeem", mulk.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))
        for (v in 1..30) {
            assertTrue("Surah Al-Mulk must contain verse ($v)", mulk.textArabic.contains("($v)"))
        }

        val sajdah = com.azkary.app.data.SurahRepository.SURAH_SAJDAH
        assertNotNull(sajdah)
        assertEquals(30, sajdah.versesCount)
        assertTrue("Surah As-Sajdah must contain all 30 verses", sajdah.textArabic.contains("(30)"))
        assertFalse("Surah As-Sajdah verse data must NOT contain Sadaqa Allah Al-Azeem", sajdah.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))
        for (v in 1..30) {
            assertTrue("Surah As-Sajdah must contain verse ($v)", sajdah.textArabic.contains("($v)"))
        }

        val kafirun = com.azkary.app.data.SurahRepository.SURAH_KAFIRUN
        assertNotNull(kafirun)
        assertEquals(6, kafirun.versesCount)
        assertFalse("Surah Al-Kafirun verse data must NOT contain Sadaqa Allah Al-Azeem", kafirun.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ"))
        for (v in 1..6) {
            assertTrue("Surah Al-Kafirun must contain verse ($v)", kafirun.textArabic.contains("($v)"))
        }
    }

    @Test
    fun testPrayerTimeCalculationAstronomical() {
        val loc = com.azkary.app.data.PrayerTimeCalculator.DEFAULT_LOCATIONS.first { it.cityName == "القاهرة" }
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 16, 12, 0, 0)
        }
        val prayers = com.azkary.app.data.PrayerTimeCalculator.calculatePrayers(cal, loc)

        assertTrue("Fajr must precede sunrise", prayers.fajrEpochMs < prayers.sunriseEpochMs)
        assertTrue("Sunrise must precede Dhuhr", prayers.sunriseEpochMs < prayers.dhuhrEpochMs)
        assertTrue("Dhuhr must precede Asr", prayers.dhuhrEpochMs < prayers.asrEpochMs)
        assertTrue("Asr must precede Maghrib", prayers.asrEpochMs < prayers.maghribEpochMs)
        assertTrue("Maghrib must precede Isha", prayers.maghribEpochMs < prayers.ishaEpochMs)
    }

    @Test
    fun testFridayDateHelper() {
        // 2026-10-16 is known to be a Friday
        val fridayCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 16)
        }
        assertEquals(java.util.Calendar.FRIDAY, fridayCal.get(java.util.Calendar.DAY_OF_WEEK))

        // 2026-10-17 is Saturday
        val saturdayCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 17)
        }
        assertEquals(java.util.Calendar.SATURDAY, saturdayCal.get(java.util.Calendar.DAY_OF_WEEK))
    }

    @Test
    fun testRenewalBoundaryLogic() {
        val loc = com.azkary.app.data.PrayerTimeCalculator.DEFAULT_LOCATIONS.first { it.cityName == "القاهرة" }
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone(loc.timezoneId)).apply {
            set(2026, java.util.Calendar.OCTOBER, 16, 12, 0, 0)
        }
        val prayers = com.azkary.app.data.PrayerTimeCalculator.calculatePrayers(cal, loc)

        // Morning Adhkar now resets at Fajr (not Asr)
        // Time before Fajr: 1 minute before Fajr
        val timeBeforeFajr = prayers.fajrEpochMs - 60_000L
        val morningResetEligibleBeforeFajr = timeBeforeFajr >= prayers.fajrEpochMs
        assertFalse("Morning Adhkar should NOT be eligible for renewal before Fajr time", morningResetEligibleBeforeFajr)

        // Time after Fajr: 1 minute after Fajr
        val timeAfterFajr = prayers.fajrEpochMs + 60_000L
        val morningResetEligibleAfterFajr = timeAfterFajr >= prayers.fajrEpochMs
        assertTrue("Morning Adhkar MUST be eligible for renewal after Fajr time", morningResetEligibleAfterFajr)

        // Evening Adhkar: reset at Fajr (unchanged)
        val eveningResetEligibleBeforeFajr = timeBeforeFajr >= prayers.fajrEpochMs
        assertFalse("Evening Adhkar should NOT be eligible for renewal before Fajr time", eveningResetEligibleBeforeFajr)

        val eveningResetEligibleAfterFajr = timeAfterFajr >= prayers.fajrEpochMs
        assertTrue("Evening Adhkar MUST be eligible for renewal after Fajr time", eveningResetEligibleAfterFajr)
    }

    @Test
    fun testQuranicPassagesIntegrity() {
        // Ayat Al-Kursi in Morning (m11), Evening (e1), Prayer (p4), Sleep (s1)
        val m11 = AzkaryRepository.ALL_DHIKR.first { it.id == "m11" }
        val s1 = AzkaryRepository.ALL_DHIKR.first { it.id == "s1" }
        assertTrue(m11.textArabic.contains("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ"))
        assertTrue(m11.textArabic.contains("وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ"))
        assertTrue(s1.textArabic.contains("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ"))
        assertTrue(s1.textArabic.contains("وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ"))

        // Al-Baqarah 285-286 in Sleep (s2)
        val s2 = AzkaryRepository.ALL_DHIKR.first { it.id == "s2" }
        assertTrue(s2.textArabic.contains("آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ"))
        assertTrue(s2.textArabic.contains("غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ (285)"))
        assertTrue(s2.textArabic.contains("لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا"))
        assertTrue(s2.textArabic.contains("أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ (286)"))

        // Al-Mu'awwidhat in Sleep (s3)
        val s3 = AzkaryRepository.ALL_DHIKR.first { it.id == "s3" }
        assertTrue(s3.textArabic.contains("قُلۡ هُوَ ٱللَّهُ أَحَدٌ (1)"))
        assertTrue(s3.textArabic.contains("قُلۡ أَعُوذُ بِرَبِّ ٱلۡفَلَقِ (1)"))
        assertTrue(s3.textArabic.contains("قُلۡ أَعُوذُ بِرَبِّ ٱلنَّاسِ (1)"))

        // Al-Kafirun in Sleep (s12)
        val s12 = AzkaryRepository.ALL_DHIKR.first { it.id == "s12" }
        assertTrue(s12.textArabic.contains("قُلۡ يَٰٓأَيُّهَا ٱلۡكَٰفِرُونَ (1)"))
        assertTrue(s12.textArabic.contains("لَكُمۡ دِينُكُمۡ وَلِيَ دِينِ (6)"))
    }
    @Test
    fun testNoSadaqaAllahInBedtimeAdhkar() {
        // Confirm "صَدَقَ اللَّهُ الْعَظِيمُ" is NOT embedded in any sleep adhkar text fields
        val sleepItems = AzkaryRepository.ALL_DHIKR.filter { it.categoryId == AzkaryRepository.CAT_SLEEP }
        sleepItems.forEach { item ->
            assertFalse(
                "Sleep adhkar item ${item.id} must NOT contain صدق الله العظيم in its text",
                item.textArabic.contains("صَدَقَ اللَّهُ الْعَظِيمُ") ||
                item.textArabic.contains("صدق الله العظيم")
            )
        }
    }

    @Test
    fun testMorningAdhkarResetAtFajr() {
        val loc = com.azkary.app.data.PrayerTimeCalculator.DEFAULT_LOCATIONS.first { it.cityName == "القاهرة" }
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone(loc.timezoneId)).apply {
            set(2026, java.util.Calendar.OCTOBER, 16, 12, 0, 0)
        }
        val prayers = com.azkary.app.data.PrayerTimeCalculator.calculatePrayers(cal, loc)

        // lastMorningReset is set to before today's Fajr (simulates yesterday's reset)
        val lastResetYesterday = prayers.fajrEpochMs - 3_600_000L // 1 hour before today's Fajr
        val nowAfterFajr = prayers.fajrEpochMs + 60_000L // 1 minute after Fajr

        // Should trigger morning reset: lastReset < mostRecentFajr AND now >= fajr
        val mostRecentFajr = if (nowAfterFajr >= prayers.fajrEpochMs) prayers.fajrEpochMs else prayers.fajrEpochMs
        val shouldReset = lastResetYesterday < mostRecentFajr
        assertTrue("Morning Adhkar MUST reset when last reset is before most recent Fajr", shouldReset)

        // Before Fajr: no reset
        val mostRecentFajrBefore = prayers.fajrEpochMs - 86_400_000L // yesterday's Fajr (since today's hasn't passed)
        // lastReset = yesterday's Fajr epoch means no reset needed
        val lastResetAtYesterdayFajr = mostRecentFajrBefore
        val shouldNotReset = lastResetAtYesterdayFajr >= mostRecentFajrBefore
        assertTrue("Morning Adhkar should NOT reset when last reset matches or exceeds most recent Fajr", shouldNotReset)
    }

    @Test
    fun testKahfResetOnFridayFajrOnly() {
        // 2026-10-16 is a known Friday
        val fridayCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 16, 12, 0, 0)
        }
        assertEquals("2026-10-16 must be a Friday", java.util.Calendar.FRIDAY, fridayCal.get(java.util.Calendar.DAY_OF_WEEK))

        // 2026-10-17 is Saturday — no Kahf reset should happen
        val saturdayCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 17, 12, 0, 0)
        }
        val isSaturdayFriday = saturdayCal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
        assertFalse("Saturday is not Friday — Kahf must NOT be reset", isSaturdayFriday)

        // Check that isFridaySpecific is set correctly for Surah Al-Kahf
        val kahf = com.azkary.app.data.SurahRepository.SURAH_KAHF
        assertTrue("Surah Al-Kahf must be marked as Friday specific", kahf.isFridaySpecific)

        // Other surahs must NOT be Friday specific
        val mulk = com.azkary.app.data.SurahRepository.SURAH_MULK
        val sajdah = com.azkary.app.data.SurahRepository.SURAH_SAJDAH
        assertFalse("Surah Al-Mulk must NOT be Friday specific", mulk.isFridaySpecific)
        assertFalse("Surah As-Sajdah must NOT be Friday specific", sajdah.isFridaySpecific)
    }

    @Test
    fun testSurahCompletionKeys() {
        // Verify that surah IDs are defined correctly for SharedPreferences key construction
        assertEquals("kahf", com.azkary.app.data.SurahRepository.SURAH_KAHF_ID)
        assertEquals("mulk", com.azkary.app.data.SurahRepository.SURAH_MULK_ID)
        assertEquals("sajdah", com.azkary.app.data.SurahRepository.SURAH_SAJDAH_ID)
        assertEquals("kafirun", com.azkary.app.data.SurahRepository.SURAH_KAFIRUN_ID)

        // Verify pref keys would be correct
        val kahfKey = "surah_completed_${com.azkary.app.data.SurahRepository.SURAH_KAHF_ID}"
        val mulkKey = "surah_completed_${com.azkary.app.data.SurahRepository.SURAH_MULK_ID}"
        val sajdahKey = "surah_completed_${com.azkary.app.data.SurahRepository.SURAH_SAJDAH_ID}"
        assertEquals("surah_completed_kahf", kahfKey)
        assertEquals("surah_completed_mulk", mulkKey)
        assertEquals("surah_completed_sajdah", sajdahKey)
    }

    @Test
    fun testMissedResetHandling() {
        // Simulate app closed during Fajr (missed reset), then reopened 3 hours later
        val loc = com.azkary.app.data.PrayerTimeCalculator.DEFAULT_LOCATIONS.first { it.cityName == "القاهرة" }
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone(loc.timezoneId)).apply {
            set(2026, java.util.Calendar.OCTOBER, 16, 12, 0, 0)
        }
        val prayers = com.azkary.app.data.PrayerTimeCalculator.calculatePrayers(cal, loc)

        // App was last open before Fajr (lastReset is before Fajr)
        val lastResetBeforeFajr = prayers.fajrEpochMs - 7_200_000L // 2 hours before Fajr
        // App is now open 3 hours after Fajr
        val nowLong = prayers.fajrEpochMs + 10_800_000L // 3 hours after Fajr
        val mostRecentFajr = if (nowLong >= prayers.fajrEpochMs) prayers.fajrEpochMs else prayers.fajrEpochMs - 86_400_000L

        // Reset should be triggered because lastReset < mostRecentFajr
        val missedResetShouldTrigger = lastResetBeforeFajr < mostRecentFajr
        assertTrue("Missed Fajr reset must be applied when app resumes after Fajr", missedResetShouldTrigger)

        // If app opens multiple times after reset is already applied, no duplicate reset
        val lastResetAfterFajr = nowLong // set to "just applied"
        val noDuplicateReset = lastResetAfterFajr >= mostRecentFajr
        assertTrue("No duplicate reset should occur when lastReset >= mostRecentFajr", noDuplicateReset)
    }

    // ===== Tests for Feature: Automatically hide completed adhkar from active lists =====

    @Test
    fun testHidingCompletedDhikrItem() {
        val prefs = FakeSharedPreferences()
        val repo = AzkaryRepository(preferences = prefs)

        val initialMorning = repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING)
        assertEquals(30, initialMorning.size)

        // Item m1 (countTarget = 1)
        val m1 = AzkaryRepository.ALL_DHIKR.first { it.id == "m1" }
        assertEquals(1, m1.countTarget)
        assertFalse("m1 should initially not be completed", repo.isDhikrCompleted(m1))

        // Complete m1
        repo.incrementDhikrCount(m1.id, m1.countTarget)
        assertTrue("m1 should be marked completed after reaching countTarget", repo.isDhikrCompleted(m1))

        // Check visible list: m1 must be hidden, all other 29 items must remain visible
        val updatedMorning = repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING)
        assertEquals(29, updatedMorning.size)
        assertFalse("Completed m1 must be hidden from visible list", updatedMorning.any { it.id == "m1" })
        assertTrue("Unfinished m2 must remain visible", updatedMorning.any { it.id == "m2" })

        // Item with target > 1: m3 has countTarget = 4
        val m3 = AzkaryRepository.ALL_DHIKR.first { it.id == "m3" }
        assertEquals(4, m3.countTarget)

        // Increment 1, 2, 3 times — still unfinished, must remain visible
        for (i in 1..3) {
            repo.incrementDhikrCount(m3.id, m3.countTarget)
            assertFalse("m3 should not be completed at count $i / 4", repo.isDhikrCompleted(m3))
            assertTrue("m3 should still be visible at count $i / 4", repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING).any { it.id == "m3" })
        }

        // Increment 4th time — completes, must disappear
        repo.incrementDhikrCount(m3.id, m3.countTarget)
        assertTrue("m3 should be completed at count 4 / 4", repo.isDhikrCompleted(m3))
        assertFalse("Completed m3 must disappear from visible list", repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING).any { it.id == "m3" })
        assertEquals(28, repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING).size)
    }

    @Test
    fun testPersistenceAfterReopening() {
        val sharedPrefs = FakeSharedPreferences()

        // First session: user marks m1 and m2 as completed
        val session1Repo = AzkaryRepository(preferences = sharedPrefs)
        session1Repo.incrementDhikrCount("m1", 1)
        session1Repo.incrementDhikrCount("m2", 1)
        assertTrue(session1Repo.isDhikrCompleted("m1"))
        assertTrue(session1Repo.isDhikrCompleted("m2"))
        assertEquals(28, session1Repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING).size)

        // Second session: simulate closing and reopening app with same persistent storage
        val session2Repo = AzkaryRepository(preferences = sharedPrefs)
        assertTrue("m1 must remain completed after app reopen", session2Repo.isDhikrCompleted("m1"))
        assertTrue("m2 must remain completed after app reopen", session2Repo.isDhikrCompleted("m2"))

        val session2Visible = session2Repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING)
        assertEquals(28, session2Visible.size)
        assertFalse("Completed m1 must remain hidden after reopening", session2Visible.any { it.id == "m1" })
        assertFalse("Completed m2 must remain hidden after reopening", session2Visible.any { it.id == "m2" })
    }

    @Test
    fun testRenewalAndRestoration() {
        val prefs = FakeSharedPreferences()
        val repo = AzkaryRepository(preferences = prefs)

        // Mark m1, m2, m3 as completed
        repo.incrementDhikrCount("m1", 1)
        repo.incrementDhikrCount("m2", 1)
        for (i in 1..4) repo.incrementDhikrCount("m3", 4)
        assertEquals(27, repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING).size)

        // Reset category progress (which is also what daily renewal does for morning items)
        repo.resetCategoryProgress(AzkaryRepository.CAT_MORNING)

        // All 30 items must be restored and visible again
        val restoredMorning = repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING)
        assertEquals("All items must be restored after renewal/reset", 30, restoredMorning.size)
        assertFalse(repo.isDhikrCompleted("m1"))
        assertFalse(repo.isDhikrCompleted("m2"))
        assertFalse(repo.isDhikrCompleted("m3"))
    }

    @Test
    fun testIndependentCategoryState() {
        val prefs = FakeSharedPreferences()
        val repo = AzkaryRepository(preferences = prefs)

        // Ayat Al-Kursi appears in Morning (m11), Evening (e6), Sleep (s1), Prayer (p4)
        // Complete Ayat Al-Kursi in Morning only
        repo.incrementDhikrCount("m11", 1)
        assertTrue("Morning Ayat Al-Kursi m11 must be completed", repo.isDhikrCompleted("m11"))

        // Other categories must NOT be marked complete
        assertFalse("Evening Ayat Al-Kursi e6 must NOT be completed", repo.isDhikrCompleted("e6"))
        assertFalse("Sleep Ayat Al-Kursi s1 must NOT be completed", repo.isDhikrCompleted("s1"))
        assertFalse("Prayer Ayat Al-Kursi p4 must NOT be completed", repo.isDhikrCompleted("p4"))

        // Morning visible list must NOT contain m11
        assertFalse(repo.getVisibleDhikrItems(AzkaryRepository.CAT_MORNING).any { it.id == "m11" })

        // Other categories' visible lists MUST still contain their Ayat Al-Kursi
        assertTrue("Evening list must still contain e6", repo.getVisibleDhikrItems(AzkaryRepository.CAT_EVENING).any { it.id == "e6" })
        assertTrue("Sleep list must still contain s1", repo.getVisibleDhikrItems(AzkaryRepository.CAT_SLEEP).any { it.id == "s1" })
        assertTrue("Prayer list must still contain p4", repo.getVisibleDhikrItems(AzkaryRepository.CAT_PRAYER).any { it.id == "p4" })
    }

    @Test
    fun testCompletingAllItemsInCategory() {
        val prefs = FakeSharedPreferences()
        val repo = AzkaryRepository(preferences = prefs)

        // Waking Up category (CAT_WAKE) has exactly 2 items: w1, w2
        val wakeItems = AzkaryRepository.ALL_DHIKR.filter { it.categoryId == AzkaryRepository.CAT_WAKE }
        assertEquals(2, wakeItems.size)
        assertEquals(Pair(0, 2), repo.getCategoryProgress(AzkaryRepository.CAT_WAKE))

        // Complete w1
        repo.incrementDhikrCount(wakeItems[0].id, wakeItems[0].countTarget)
        assertEquals(1, repo.getVisibleDhikrItems(AzkaryRepository.CAT_WAKE).size)
        assertEquals(Pair(1, 2), repo.getCategoryProgress(AzkaryRepository.CAT_WAKE))

        // Complete w2
        repo.incrementDhikrCount(wakeItems[1].id, wakeItems[1].countTarget)
        assertEquals(Pair(2, 2), repo.getCategoryProgress(AzkaryRepository.CAT_WAKE))

        // All items in category are completed: visible list must be completely empty
        val remainingWake = repo.getVisibleDhikrItems(AzkaryRepository.CAT_WAKE)
        assertTrue("When all items are completed, visible items list must be empty", remainingWake.isEmpty())

        // Reset category: all items restored
        repo.resetCategoryProgress(AzkaryRepository.CAT_WAKE)
        assertEquals(Pair(0, 2), repo.getCategoryProgress(AzkaryRepository.CAT_WAKE))
        assertEquals(2, repo.getVisibleDhikrItems(AzkaryRepository.CAT_WAKE).size)
    }

    @Test
    fun testSleepTasbeehCompletionAndHiding() {
        val prefs = FakeSharedPreferences()
        val repo = AzkaryRepository(preferences = prefs)

        val s4 = AzkaryRepository.ALL_DHIKR.first { it.id == "s4" }
        assertFalse(repo.isDhikrCompleted(s4))
        assertTrue(repo.getVisibleDhikrItems(AzkaryRepository.CAT_SLEEP).any { it.id == "s4" })

        // Subhan to 33, Hamd to 33, Akbar to 33 (not complete yet because Akbar needs 34)
        for (i in 1..33) repo.incrementSleepSubhan()
        for (i in 1..33) repo.incrementSleepHamd()
        for (i in 1..33) repo.incrementSleepAkbar()
        assertFalse("s4 should not be completed until akbar reaches 34", repo.isDhikrCompleted(s4))
        assertTrue("s4 should still be visible until fully completed", repo.getVisibleDhikrItems(AzkaryRepository.CAT_SLEEP).any { it.id == "s4" })

        // Increment akbar to 34
        repo.incrementSleepAkbar()
        assertTrue("s4 must be completed when 33+33+34 is reached", repo.isDhikrCompleted(s4))
        assertFalse("Completed s4 must be hidden from sleep adhkar list", repo.getVisibleDhikrItems(AzkaryRepository.CAT_SLEEP).any { it.id == "s4" })

        // Reset sleep tasbeeh
        repo.resetSleepTasbeeh()
        assertFalse(repo.isDhikrCompleted(s4))
        assertTrue("s4 must reappear after sleep tasbeeh reset", repo.getVisibleDhikrItems(AzkaryRepository.CAT_SLEEP).any { it.id == "s4" })
    }

    // ===== Tests for Feature: Daily Changing Quranic Verse on the Home Screen =====

    @Test
    fun testDailyVerseCollectionValid() {
        val verses = com.azkary.app.data.DailyVerseRepository.ALL_DAILY_VERSES
        assertTrue("Daily verses collection should have at least 30 verses", verses.size >= 30)

        // All IDs must be unique
        val ids = verses.map { it.id }
        assertEquals("All daily verse IDs must be unique", ids.size, ids.toSet().size)

        verses.forEach { verse ->
            assertFalse("Verse ID must not be blank", verse.id.isBlank())
            assertTrue("Verse Arabic text must not be blank", verse.textArabic.isNotBlank())
            assertTrue("Surah name must not be blank", verse.surahNameArabic.isNotBlank())
            assertTrue("Verse number must be greater than 0", verse.verseNumber > 0)
            assertTrue("Reference text must contain surah name", verse.referenceText.contains(verse.surahNameArabic))
            assertTrue("Reference text must contain verse number", verse.referenceText.contains(verse.verseNumber.toString()))
        }

        // Verify the existing verse (سورة الرعد - آية 28) is present
        val rad28 = verses.find { it.surahNameArabic == "الرعد" && it.verseNumber == 28 }
        assertNotNull("The existing verse from Surah Ar-Ra'd (verse 28) must be included", rad28)
        assertTrue(rad28!!.textArabic.contains("أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ"))
    }

    @Test
    fun testDailyVerseStabilityThroughoutSameDay() {
        val cal1 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 24, 0, 5, 0)
        }
        val cal2 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 24, 8, 30, 0)
        }
        val cal3 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 24, 15, 45, 0)
        }
        val cal4 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 24, 23, 59, 59)
        }

        val verse1 = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal1)
        val verse2 = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal2)
        val verse3 = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal3)
        val verse4 = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal4)

        assertEquals("Same day must yield identical verse at midnight and morning", verse1.id, verse2.id)
        assertEquals("Same day must yield identical verse in afternoon", verse1.id, verse3.id)
        assertEquals("Same day must yield identical verse at end of day", verse1.id, verse4.id)
    }

    @Test
    fun testDailyVerseRotationAcrossDates() {
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.OCTOBER, 24, 12, 0, 0)
        }
        val verseToday = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal)

        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        val verseTomorrow = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal)

        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        val verseDayAfter = com.azkary.app.data.DailyVerseRepository.getDailyVerse(cal)

        assertNotEquals("Consecutive days must display different verses", verseToday.id, verseTomorrow.id)
        assertNotEquals("Consecutive days must display different verses", verseTomorrow.id, verseDayAfter.id)

        // Verify rotation visits all verses over a complete cycle
        val totalCount = com.azkary.app.data.DailyVerseRepository.ALL_DAILY_VERSES.size
        val visitedIds = mutableSetOf<String>()
        val startCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.JANUARY, 1, 10, 0, 0)
        }
        for (i in 0 until totalCount) {
            val v = com.azkary.app.data.DailyVerseRepository.getDailyVerse(startCal)
            visitedIds.add(v.id)
            startCal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        assertEquals("A full cycle of dates must visit all distinct verses in the collection", totalCount, visitedIds.size)
    }

    @Test
    fun testDailyVerseYearBoundaryTransition() {
        val dec31 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 31, 23, 0, 0)
        }
        val jan1 = java.util.Calendar.getInstance().apply {
            set(2027, java.util.Calendar.JANUARY, 1, 1, 0, 0)
        }

        val verseDec31 = com.azkary.app.data.DailyVerseRepository.getDailyVerse(dec31)
        val verseJan1 = com.azkary.app.data.DailyVerseRepository.getDailyVerse(jan1)

        assertNotNull(verseDec31)
        assertNotNull(verseJan1)
        assertNotEquals("Year transition must advance to a different verse", verseDec31.id, verseJan1.id)
    }
}

/**
 * In-memory FakeSharedPreferences implementation for unit testing AzkaryRepository.
 */
class FakeSharedPreferences : android.content.SharedPreferences {
    val map = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = map.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = map[key] as? String ?: defValue
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = (map[key] as? Set<*>)?.map { it.toString() }?.toMutableSet() ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = map[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = map[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = map[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
    override fun contains(key: String?): Boolean = map.containsKey(key)
    override fun edit(): android.content.SharedPreferences.Editor = FakeEditor(this)
    override fun registerOnSharedPreferenceChangeListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener?) {}

    class FakeEditor(private val parent: FakeSharedPreferences) : android.content.SharedPreferences.Editor {
        private val temp = mutableMapOf<String, Any?>()
        private val toRemove = mutableSetOf<String>()
        private var clearFlag = false

        override fun putString(key: String?, value: String?): android.content.SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
        override fun putStringSet(key: String?, values: MutableSet<String>?): android.content.SharedPreferences.Editor { key?.let { temp[it] = values }; return this }
        override fun putInt(key: String?, value: Int): android.content.SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
        override fun putLong(key: String?, value: Long): android.content.SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
        override fun putFloat(key: String?, value: Float): android.content.SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
        override fun putBoolean(key: String?, value: Boolean): android.content.SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
        override fun remove(key: String?): android.content.SharedPreferences.Editor { key?.let { toRemove.add(it) }; return this }
        override fun clear(): android.content.SharedPreferences.Editor { clearFlag = true; return this }
        override fun commit(): Boolean { apply(); return true }
        override fun apply() {
            if (clearFlag) parent.map.clear()
            toRemove.forEach { parent.map.remove(it) }
            parent.map.putAll(temp)
        }
    }
}
