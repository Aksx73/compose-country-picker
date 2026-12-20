package io.github.aksx73.countrycodepicker.core

import android.content.Context
import android.telephony.TelephonyManager
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowTelephonyManager
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DetectDeviceCountryTest {

    private lateinit var context: Context
    private lateinit var shadowTelephony: ShadowTelephonyManager
    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        context = ApplicationProvider.getApplicationContext()
        val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        shadowTelephony = shadowOf(telephony)
        shadowTelephony.setNetworkCountryIso("")
        shadowTelephony.setSimCountryIso("")
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun detectDeviceCountry_prefersNetworkCountryIsoFirst() {
        shadowTelephony.setNetworkCountryIso("jp")
        shadowTelephony.setSimCountryIso("gb")
        Locale.setDefault(Locale.US)

        val detected = CountryCodeUtil.detectDeviceCountry(context)
        assertEquals("JP", detected.nameCode)
    }

    @Test
    fun detectDeviceCountry_fallsBackToSimCountryIsoWhenNetworkIsEmptyOrInvalid() {
        shadowTelephony.setNetworkCountryIso("zz")
        shadowTelephony.setSimCountryIso("de")
        Locale.setDefault(Locale.US)

        val detected = CountryCodeUtil.detectDeviceCountry(context)
        assertEquals("DE", detected.nameCode)
    }

    @Test
    fun detectDeviceCountry_fallsBackToDefaultLocaleWhenTelephonyIsUnavailable() {
        shadowTelephony.setNetworkCountryIso("")
        shadowTelephony.setSimCountryIso("")
        Locale.setDefault(Locale.CANADA)

        val detected = CountryCodeUtil.detectDeviceCountry(context)
        assertEquals("CA", detected.nameCode)
    }

    @Test
    fun detectDeviceCountry_fallsBackToFallbackIsoWhenLocaleNotInFilteredCountries() {
        shadowTelephony.setNetworkCountryIso("")
        shadowTelephony.setSimCountryIso("")
        Locale.setDefault(Locale.FRANCE)

        val subset = CountryCodeUtil.filterCountries(allowedIsoCodes = listOf("AE", "SG"))
        val detected = CountryCodeUtil.detectDeviceCountry(
            context = context,
            fallbackIsoCode = "SG",
            countries = subset,
        )
        assertEquals("SG", detected.nameCode)
    }
}
