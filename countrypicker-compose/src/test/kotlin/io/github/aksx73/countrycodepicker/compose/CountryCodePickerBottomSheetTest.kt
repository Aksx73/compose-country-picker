package io.github.aksx73.countrycodepicker.compose

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import io.github.aksx73.countrycodepicker.core.CountryCodeUtil
import io.github.aksx73.countrycodepicker.core.CountryCodeUtil.CountryCodeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CountryCodePickerBottomSheetTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun rendersTitleSearchPreferredSectionAndList() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    selectedCountryCode = "IN",
                    preferredCountryCodes = listOf("IN", "US"),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_TITLE).assertIsDisplayed()
        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_SEARCH_INPUT).assertIsDisplayed()
        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_COUNTRY_LIST).assertIsDisplayed()
        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_ALL_SECTION_TITLE).assertIsDisplayed()
        composeRule.onAllNodesWithText("India (IN)").onFirst().assertIsDisplayed()
    }

    @Test
    fun searchFiltersRowsHidesPreferredSectionAndClearRestoresIt() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = listOf("IN", "US"),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_SEARCH_INPUT)
            .performTextInput("+971")
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE).assertDoesNotExist()
        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_ALL_SECTION_TITLE).assertDoesNotExist()
        composeRule.onNodeWithText("United Arab Emirates (UAE) (AE)").assertIsDisplayed()

        composeRule.onNodeWithContentDescription(CountryPickerDefaults.DEFAULT_CLEAR_SEARCH_CONTENT_DESCRIPTION)
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_ALL_SECTION_TITLE).assertIsDisplayed()
    }

    @Test
    fun nonMatchingQueryRendersEmptyStateText() {
        val emptyText = "Nothing matched!"
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    emptyStateText = emptyText,
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_SEARCH_INPUT)
            .performTextInput("zzz_no_such_country")
        composeRule.waitForIdle()

        composeRule.onNodeWithText(emptyText).assertIsDisplayed()
    }

    @Test
    fun clickingCountryRowInvokesOnSelectWithExpectedOption() {
        var selected: CountryCodeOption? = null
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = { selected = it },
                    onDismiss = {},
                    preferredCountryCodes = emptyList(),
                    allowedCountryCodes = listOf("IN", "AE", "SG"),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Singapore (SG)").performClick()
        assertEquals("SG", selected?.nameCode)
        assertEquals("65", selected?.phoneCode)
    }

    @Test
    fun selectedCountrySetsSelectedSemantics() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    selectedCountryCode = "AE",
                    preferredCountryCodes = emptyList(),
                    allowedCountryCodes = listOf("IN", "AE"),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNode(
            hasText("United Arab Emirates (UAE) (AE)"),
        ).assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        composeRule.onNode(
            hasText("India (IN)"),
        ).assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, false))
    }

    @Test
    fun allowedAndExcludedCountryCodesRestrictDisplayedOptions() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = emptyList(),
                    allowedCountryCodes = listOf("IN", "US", "SG"),
                    excludedCountryCodes = listOf("US"),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("India (IN)").assertIsDisplayed()
        composeRule.onNodeWithText("Singapore (SG)").assertIsDisplayed()
        composeRule.onNodeWithText("United States (US)").assertDoesNotExist()
    }

    @Test
    fun visibilityTogglesUpdateRenderedOutput() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = listOf("IN"),
                    allowedCountryCodes = listOf("IN", "SG"),
                    showSearchBar = false,
                    showFlag = false,
                    showDialCode = false,
                    showIsoCode = false,
                    showPreferredDivider = false,
                    preferredSectionTitle = "",
                    allCountriesSectionTitle = "",
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_SEARCH_INPUT).assertDoesNotExist()
        composeRule.onAllNodesWithText("India").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("India (IN)").assertDoesNotExist()
        composeRule.onNodeWithText("+91").assertDoesNotExist()
        composeRule.onNodeWithText(CountryCodeUtil.isoToFlagEmoji("IN")).assertDoesNotExist()
    }

    @Test
    fun customItemContentAndTrailingContentRenderAsProvided() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = emptyList(),
                    allowedCountryCodes = listOf("IN"),
                    rowTrailingContent = { option, _ ->
                        Text(text = "TAG-${option.nameCode}")
                    },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("TAG-IN").assertIsDisplayed()
    }

    @Test
    fun customItemContentSlotOverridesDefaultRow() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = emptyList(),
                    allowedCountryCodes = listOf("SG"),
                    itemContent = { option, _, _ ->
                        Text(
                            text = "CUSTOM:${option.name}:${option.phoneCode}",
                            modifier = Modifier.padding(8.dp),
                        )
                    },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("CUSTOM:Singapore:65").assertIsDisplayed()
    }

    @Test
    fun backPressDoesNotDismissWhenDisabled() {
        var dismissed = false
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = { dismissed = true },
                    dismissOnBackPress = false,
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()

        assertFalse(dismissed)
        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_TITLE).assertIsDisplayed()
    }

    @Test
    fun searchByCountryNameMatchesCaseInsensitively() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = listOf("IN", "US"),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_SEARCH_INPUT)
            .performTextInput("india")
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE).assertDoesNotExist()
        composeRule.onNodeWithText("India (IN)").assertIsDisplayed()
        composeRule.onNodeWithText("United States (US)").assertDoesNotExist()
    }

    @Test
    fun showSectionTitlesFlagControlsPopularAndAllHeaders() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    preferredCountryCodes = listOf("IN", "US"),
                    showSectionTitles = false,
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_PREFERRED_SECTION_TITLE).assertDoesNotExist()
        composeRule.onNodeWithText(CountryPickerDefaults.DEFAULT_ALL_SECTION_TITLE).assertDoesNotExist()
        composeRule.onAllNodesWithText("India (IN)").onFirst().assertIsDisplayed()
    }

    @Test
    fun closeButtonVisibilityAndClickWorkAsExpected() {
        var dismissed = false
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = { dismissed = true },
                    showCloseButton = true,
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_CLOSE_BUTTON)
            .assertIsDisplayed()
            .performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { dismissed }
    }

    @Test
    fun closeButtonIsHiddenWhenFlagIsFalse() {
        composeRule.setContent {
            MaterialExpressiveTheme(motionScheme = MotionScheme.expressive()) {
                CountryCodePickerBottomSheet(
                    onSelect = {},
                    onDismiss = {},
                    showCloseButton = false,
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CountryPickerDefaults.TEST_TAG_CLOSE_BUTTON).assertDoesNotExist()
    }
}
