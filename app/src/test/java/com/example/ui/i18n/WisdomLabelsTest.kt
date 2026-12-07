package com.example.ui.i18n

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The card's own labels are strings like every other string: present in all six
 * languages, and never the English words carried into another language.
 */
class WisdomLabelsTest {
    private val all = listOf(
        AppStringsEn, AppStringsAr, AppStringsDe, AppStringsEs, AppStringsFr, AppStringsJa
    )

    @Test
    fun `every language names the card, the house and the share sheet`() {
        for (strings in all) {
            assertTrue(strings.wisdomTodayLine().isNotBlank())
            assertTrue(strings.wisdomHouseLabel().isNotBlank())
            assertTrue(strings.wisdomHouseSubtitle().isNotBlank())
            assertTrue(strings.wisdomHouseEmpty().isNotBlank())
            assertTrue(strings.wisdomShareTitle().isNotBlank())
        }
    }

    @Test
    fun `no language borrows the english card labels`() {
        for (strings in all) {
            if (strings === AppStringsEn) continue
            assertNotEquals(AppStringsEn.wisdomTodayLine(), strings.wisdomTodayLine())
            assertNotEquals(AppStringsEn.wisdomHouseLabel(), strings.wisdomHouseLabel())
            assertNotEquals(AppStringsEn.wisdomShareTitle(), strings.wisdomShareTitle())
        }
    }
}
