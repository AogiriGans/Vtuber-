package com.example

import com.example.data.local.SeedData
import com.example.ui.components.formatGameClock
import com.example.ui.components.formatNumberCompact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun career_rank_progression_matches_exp_thresholds() {
        assertEquals("Indie Garasi", SeedData.careerRankFor(0).title)
        assertEquals("Agensi Rintisan", SeedData.careerRankFor(300).title)
        assertEquals("Legenda VTuber Global", SeedData.careerRankFor(3500).title)
    }

    @Test
    fun seed_data_has_starters_and_gacha_talents() {
        val talents = SeedData.initialTalents()
        assertEquals(8, talents.size)
        assertEquals(2, talents.count { it.isUnlocked })
        assertTrue(talents.any { it.rarity == "UR" && !it.isUnlocked })
        assertEquals(6, SeedData.initialBrandCollabs().size)
    }

    @Test
    fun formatting_helpers_format_compact_numbers_and_clock() {
        assertEquals("12.4K", formatNumberCompact(12400L))
        assertEquals("1.5M", formatNumberCompact(1_500_000L))
        assertEquals("Hari 2 • 09:05", formatGameClock(2, 545))
    }
}
