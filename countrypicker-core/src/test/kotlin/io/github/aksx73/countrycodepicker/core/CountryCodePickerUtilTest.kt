package io.github.aksx73.countrycodepicker.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CountryCodePickerUtilTest {

    @Test
    fun allCountries_containsFullMasterListWithValidMetadata() {
        val countries = CountryCodeUtil.allCountries
        assertTrue("Expected >= 240 countries", countries.size >= 240)

        val isoSet = countries.map { it.nameCode }.toSet()
        assertEquals("Country ISO codes must be unique", countries.size, isoSet.size)

        // Verify deterministic alphabetical ordering by name
        assertEquals(countries.sortedBy { it.name }, countries)

        countries.forEach { country ->
            assertEquals(2, country.nameCode.length)
            assertEquals(country.nameCode.uppercase(Locale.ROOT), country.nameCode)
            assertTrue(country.nameCode.all { it in 'A'..'Z' })
            assertTrue(country.name.isNotBlank())
            assertTrue(country.phoneCode.isNotEmpty() && country.phoneCode.all { it.isDigit() })
            assertTrue(country.minLength in 4..country.maxLength)
            assertTrue(country.maxLength <= 15)
        }

        val india = CountryCodeUtil.findCountryByIso("in")
        assertNotNull(india)
        assertEquals("IN", india?.nameCode)
        assertEquals("91", india?.phoneCode)
        assertEquals("India", india?.name)
        assertEquals("India (IN)", india?.formattedName(showIsoCode = true))
        assertEquals("India", india?.formattedName(showIsoCode = false))
        assertEquals("\uD83C\uDDEE\uD83C\uDDF3 +91", india?.displayBadge)
        assertEquals(10, india?.minLength)
        assertEquals(10, india?.maxLength)
    }

    @Test
    fun localizedName_returnsLocalizedDisplayNameAndRespectsIsoFlag() {
        val germany = CountryCodeUtil.findCountryByIso("DE")!!
        assertEquals("Deutschland (DE)", germany.localizedName(Locale.GERMAN, showIsoCode = true))
        assertEquals("Deutschland", germany.localizedName(Locale.GERMAN, showIsoCode = false))
        assertEquals("Germany (DE)", germany.localizedName(Locale.ENGLISH, showIsoCode = true))
    }

    @Test
    fun filterCountries_andPreferredCountries_respectAllowAndExcludeLists() {
        val onlyThree = CountryCodeUtil.filterCountries(
            allowedIsoCodes = listOf(" in ", "us", "ae"),
        )
        assertEquals(setOf("IN", "US", "AE"), onlyThree.map { it.nameCode }.toSet())

        val withoutUs = CountryCodeUtil.filterCountries(
            allowedIsoCodes = listOf("IN", "US", "AE"),
            excludedIsoCodes = listOf(" us "),
        )
        assertEquals(setOf("IN", "AE"), withoutUs.map { it.nameCode }.toSet())

        val excludeOnly = CountryCodeUtil.filterCountries(
            excludedIsoCodes = listOf("US", "CA"),
        )
        assertFalse(excludeOnly.any { it.nameCode == "US" || it.nameCode == "CA" })
        assertEquals(CountryCodeUtil.allCountries.size - 2, excludeOnly.size)

        val preferredFiltered = CountryCodeUtil.preferredCountries(
            isoCodes = listOf("AE", "ZZ", "US", "IN"),
            countries = withoutUs,
        )
        assertEquals(listOf("AE", "IN"), preferredFiltered.map { it.nameCode })
    }

    @Test
    fun searchCountries_supportsFieldToggles() {
        assertTrue(CountryCodeUtil.searchCountries("india").any { it.nameCode == "IN" })
        assertTrue(CountryCodeUtil.searchCountries("ae").any { it.nameCode == "AE" })
        assertTrue(CountryCodeUtil.searchCountries("+971").any { it.nameCode == "AE" })
        assertTrue(CountryCodeUtil.searchCountries("91").any { it.nameCode == "IN" })
        assertTrue(CountryCodeUtil.searchCountries("zzz_nonexistent").isEmpty())
        assertEquals(
            CountryCodeUtil.allCountries.size,
            CountryCodeUtil.searchCountries("   ").size,
        )

        // Toggle off name & ISO matching to match dial code only
        val dialOnly = CountryCodeUtil.searchCountries(
            query = "india",
            matchByName = false,
            matchByIsoCode = false,
            matchByDialCode = true,
        )
        assertTrue(dialOnly.isEmpty())

        val byDial = CountryCodeUtil.searchCountries(
            query = "+971",
            matchByName = false,
            matchByIsoCode = false,
            matchByDialCode = true,
        )
        assertEquals(listOf("AE"), byDial.map { it.nameCode })

        val byIsoOnly = CountryCodeUtil.searchCountries(
            query = "sg",
            matchByName = false,
            matchByIsoCode = true,
            matchByDialCode = false,
        )
        assertEquals(listOf("SG"), byIsoOnly.map { it.nameCode })
    }

    @Test
    fun parsePhoneComponents_parsesE164AndCustomDefaults() {
        val india = CountryCodeUtil.parsePhoneComponents("+919876543210")
        assertEquals("IN", india.nameCode)
        assertEquals("91", india.phoneCode)
        assertEquals("9876543210", india.nationalNumber)

        val us = CountryCodeUtil.parsePhoneComponents("+14155552671")
        assertEquals("US", us.nameCode)
        assertEquals("1", us.phoneCode)
        assertEquals("4155552671", us.nationalNumber)

        // Override primary country for +1 from US to CA
        val canada = CountryCodeUtil.parsePhoneComponents(
            raw = "+14165550199",
            primaryCountryOverrides = mapOf("1" to "CA"),
        )
        assertEquals("CA", canada.nameCode)
        assertEquals("1", canada.phoneCode)
        assertEquals("4165550199", canada.nationalNumber)

        val uk = CountryCodeUtil.parsePhoneComponents("+447911123456")
        assertEquals("GB", uk.nameCode)
        assertEquals("44", uk.phoneCode)
        assertEquals("7911123456", uk.nationalNumber)

        val uae = CountryCodeUtil.parsePhoneComponents("+971501234567")
        assertEquals("AE", uae.nameCode)
        assertEquals("971", uae.phoneCode)
        assertEquals("501234567", uae.nationalNumber)

        // Longest prefix disambiguation: +1242 vs +1 when a custom entry exists
        val customCountries = listOf(
            CountryCodeUtil.CountryCodeOption("US", "1", "United States", 10, 10),
            CountryCodeUtil.CountryCodeOption("BS", "1242", "Bahamas", 7, 7),
        )
        val bahamas = CountryCodeUtil.parsePhoneComponents(
            raw = "+12425551234",
            countries = customCountries,
        )
        assertEquals("BS", bahamas.nameCode)
        assertEquals("1242", bahamas.phoneCode)
        assertEquals("5551234", bahamas.nationalNumber)

        val localNoPlus = CountryCodeUtil.parsePhoneComponents("9876543210")
        assertEquals("IN", localNoPlus.nameCode)
        assertEquals("91", localNoPlus.phoneCode)
        assertEquals("9876543210", localNoPlus.nationalNumber)

        val localWith91NoPlus = CountryCodeUtil.parsePhoneComponents("919876543210")
        assertEquals("IN", localWith91NoPlus.nameCode)
        assertEquals("91", localWith91NoPlus.phoneCode)
        assertEquals("9876543210", localWith91NoPlus.nationalNumber)

        val customDefault = CountryCodeUtil.parsePhoneComponents("   ", defaultCountryIso = "AE")
        assertEquals("AE", customDefault.nameCode)
        assertEquals("971", customDefault.phoneCode)
        assertEquals("", customDefault.nationalNumber)
    }

    @Test
    fun formatFullPhoneWithPlus_andNormalizeDigits_respectStripLeadingZero() {
        assertEquals("+919876543210", CountryCodeUtil.formatFullPhoneWithPlus("+91", "98765-43210"))
        assertEquals("+14155552671", CountryCodeUtil.formatFullPhoneWithPlus("1", "(415) 555-2671"))
        assertEquals(
            "+447911123456",
            CountryCodeUtil.formatFullPhoneWithPlus("44", "07911 123456", stripLeadingZero = true),
        )
        assertEquals(
            "7911123456",
            CountryCodeUtil.normalizePhoneDigits("07911-123456", stripLeadingZero = true),
        )
        assertEquals(
            "07911123456",
            CountryCodeUtil.normalizePhoneDigits("07911-123456", stripLeadingZero = false),
        )
        assertEquals(
            "+491701234567",
            CountryCodeUtil.formatFullPhoneWithPlus("", "1701234567", defaultPhoneCode = "49"),
        )
        assertEquals("", CountryCodeUtil.formatFullPhoneWithPlus("91", "   "))
    }

    @Test
    fun isValidPhoneNumber_enforcesPerCountryLengthsAndCustomRuleOverrides() {
        // India: 10 digits starting with 5..9
        assertTrue(CountryCodeUtil.isValidPhoneNumber("91", "9876543210", "IN"))
        assertTrue(CountryCodeUtil.isValidPhoneNumber("91", "6123456789", "IN"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("91", "1234567890", "IN"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("91", "987654321", "IN"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("91", "98765432100", "IN"))

        // Trunk leading zero stripping option
        assertTrue(CountryCodeUtil.isValidPhoneNumber("91", "09876543210", "IN", stripLeadingZero = true))

        // US/Canada (+1): exactly 10 digits
        assertTrue(CountryCodeUtil.isValidPhoneNumber("1", "4155552671", "US"))
        assertTrue(CountryCodeUtil.isValidPhoneNumber("1", "4165550199", "CA"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("1", "415555267", "US"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("1", "41555526710", "US"))

        // UAE (+971): 8..9 digits
        assertTrue(CountryCodeUtil.isValidPhoneNumber("971", "501234567", "AE"))
        assertTrue(CountryCodeUtil.isValidPhoneNumber("971", "41234567", "AE"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("971", "5012345", "AE"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("971", "5012345678", "AE"))

        // Singapore (+65): 8 digits
        assertTrue(CountryCodeUtil.isValidPhoneNumber("65", "91234567", "SG"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("65", "9123456", "SG"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("65", "912345678", "SG"))

        // Ambiguous shared calling code (+44 GB 9..10 digits vs JE 10..10 digits)
        assertTrue(CountryCodeUtil.isValidPhoneNumber("44", "123456789", countryIso = "GB"))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("44", "123456789", countryIso = "JE"))
        assertEquals(9..10, CountryCodeUtil.getAllowedLengthRange("44", countryIso = "GB"))
        assertEquals(10..10, CountryCodeUtil.getAllowedLengthRange("44", countryIso = "JE"))

        // Custom rule override & regex
        val customRule = CountryCodeUtil.PhoneValidationRule(
            minLength = 8,
            maxLength = 10,
            allowedFirstDigits = '7'..'9',
            customRegex = Regex("^[7-9]\\d{7,9}$"),
        )
        assertTrue(CountryCodeUtil.isValidPhoneNumber("91", "98765432", "IN", ruleOverride = customRule))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("91", "68765432", "IN", ruleOverride = customRule))

        // Unknown phone code with custom fallback range
        val unknownRange = CountryCodeUtil.getAllowedLengthRange("999", fallbackMinLength = 6, fallbackMaxLength = 12)
        assertEquals(6, unknownRange.first)
        assertEquals(12, unknownRange.last)
        assertTrue(CountryCodeUtil.isValidPhoneNumber("999", "123456", fallbackMinLength = 6, fallbackMaxLength = 12))
        assertFalse(CountryCodeUtil.isValidPhoneNumber("999", "12345", fallbackMinLength = 6, fallbackMaxLength = 12))
    }

    @Test
    fun isoToFlagEmoji_convertsIsoAndHandlesCustomFallback() {
        assertEquals("\uD83C\uDDEE\uD83C\uDDF3", CountryCodeUtil.isoToFlagEmoji("in"))
        assertEquals("\uD83C\uDDFA\uD83C\uDDF8", CountryCodeUtil.isoToFlagEmoji(" US "))
        assertEquals("\uD83C\uDF10", CountryCodeUtil.isoToFlagEmoji(""))
        assertEquals("??", CountryCodeUtil.isoToFlagEmoji("123", fallbackEmoji = "??"))
        assertNull(CountryCodeUtil.findCountryByIso("ZZ"))
    }
}
