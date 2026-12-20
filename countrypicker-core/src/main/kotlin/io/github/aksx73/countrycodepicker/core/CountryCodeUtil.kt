package io.github.aksx73.countrycodepicker.core

import android.content.Context
import android.telephony.TelephonyManager
import androidx.compose.runtime.Immutable
import java.util.Locale

/**
 * Self-contained country code dataset, E.164 phone parsing/formatting, and customizable
 * per-country phone validation utility.
 *
 * Designed with zero Android XML resource (`R.*`) or UI framework dependencies so it can be used
 * in Compose apps, XML View apps, ViewModels, or headless validation layers.
 *
 * Maintenance notes:
 * - ITU-T calling codes and country names rarely change; update the dataset if a new country code
 *   is assigned or renamed.
 * - [CountryCodeOption.minLength] and [CountryCodeOption.maxLength] represent national subscriber
 *   number (NSN) digit bounds (excluding country calling code and domestic trunk `0`). If a
 *   country updates its numbering plan, pass a [PhoneValidationRule] override at call sites.
 */
public object CountryCodeUtil {

    /** Default ISO 3166-1 alpha-2 country code used when no hint or device locale matches. */
    public const val DEFAULT_COUNTRY_CODE: String = "IN"

    /** Default ITU-T numeric calling code (without `"+"`). */
    public const val DEFAULT_PHONE_CODE: String = "91"

    /** Fallback minimum national subscriber number length when a country is unknown. */
    public const val DEFAULT_MIN_PHONE_LENGTH: Int = 7

    /** Fallback maximum national subscriber number length according to ITU-T E.164. */
    public const val DEFAULT_MAX_PHONE_LENGTH: Int = 15

    /** Fallback globe emoji returned by [isoToFlagEmoji] for invalid ISO codes. */
    public const val DEFAULT_FLAG_FALLBACK_EMOJI: String = "\uD83C\uDF10"

    /** Popular countries surfaced at the top of the country picker when no search query is active. */
    public val DEFAULT_PREFERRED_COUNTRY_CODES: List<String> = listOf(
        "IN",
        "US",
        "GB",
        "AE",
        "AU",
        "CA",
        "SG",
    )

    /**
     * Default preferred ISO code when multiple countries or territories share a calling code and
     * an E.164 string is parsed without an explicit ISO country hint.
     */
    public val DEFAULT_PRIMARY_COUNTRY_BY_PHONE_CODE: Map<String, String> = mapOf(
        "1" to "US",
        "7" to "RU",
        "39" to "IT",
        "44" to "GB",
        "47" to "NO",
        "61" to "AU",
        "91" to "IN",
        "212" to "MA",
        "262" to "RE",
        "358" to "FI",
        "590" to "GP",
        "599" to "CW",
        "672" to "NF",
    )

    /**
     * Custom validation override rule for [isValidPhoneNumber].
     *
     * @property minLength Minimum allowed national digit length (inclusive).
     * @property maxLength Maximum allowed national digit length (inclusive).
     * @property allowedFirstDigits Optional allowed range for the first national digit.
     * @property customRegex Optional full-string regex matched against normalized national digits.
     */
    @Immutable
    public data class PhoneValidationRule(
        val minLength: Int = DEFAULT_MIN_PHONE_LENGTH,
        val maxLength: Int = DEFAULT_MAX_PHONE_LENGTH,
        val allowedFirstDigits: CharRange? = null,
        val customRegex: Regex? = null,
    )

    /**
     * Metadata entry representing a single country or territory in the dial code dataset.
     *
     * @property nameCode Uppercase ISO 3166-1 alpha-2 country code (e.g. `"US"`, `"IN"`).
     * @property phoneCode Numeric ITU-T calling code without `"+"` (e.g. `"1"`, `"91"`).
     * @property name Default English display name.
     * @property minLength Minimum national subscriber number length (inclusive).
     * @property maxLength Maximum national subscriber number length (inclusive).
     * @property allowedFirstDigits Optional allowed range for the first national digit.
     * @property customRegex Optional full-string regex matched against normalized national digits.
     */
    @Immutable
    public data class CountryCodeOption(
        val nameCode: String,
        val phoneCode: String,
        val name: String,
        val minLength: Int = DEFAULT_MIN_PHONE_LENGTH,
        val maxLength: Int = DEFAULT_MAX_PHONE_LENGTH,
        val allowedFirstDigits: CharRange? = null,
        val customRegex: Regex? = null,
    ) {
        /** Unicode regional indicator flag emoji derived from [nameCode]. */
        public val flagEmoji: String
            get() = isoToFlagEmoji(nameCode)

        /** Compact flag and dial code badge, e.g. `"🇮🇳 +91"`. */
        public val displayBadge: String
            get() = "$flagEmoji +$phoneCode"

        /** Formats [name], optionally appending `([nameCode])`. */
        public fun formattedName(showIsoCode: Boolean = true): String = if (showIsoCode) "$name ($nameCode)" else name

        /**
         * Returns the country's display name localized for [locale] using [Locale.getDisplayCountry],
         * falling back to [name] when the locale returns a blank string or echoes the ISO code.
         */
        public fun localizedName(locale: Locale = Locale.getDefault(), showIsoCode: Boolean = true): String {
            val localized = Locale.Builder()
                .setRegion(nameCode)
                .build()
                .getDisplayCountry(locale)
                .takeIf { it.isNotBlank() && !it.equals(nameCode, ignoreCase = true) }
                ?: name
            return if (showIsoCode) "$localized ($nameCode)" else localized
        }
    }

    /**
     * Structured result produced by [parsePhoneComponents].
     *
     * @property nameCode Resolved uppercase ISO 3166-1 alpha-2 country code.
     * @property phoneCode Resolved numeric calling code without `"+"`.
     * @property nationalNumber Extracted national subscriber digits.
     */
    public data class ParsedPhone(val nameCode: String, val phoneCode: String, val nationalNumber: String)

    private val rawCountries: List<CountryCodeOption> = listOf(
        CountryCodeOption("AD", "376", "Andorra", 6, 9),
        CountryCodeOption("AE", "971", "United Arab Emirates (UAE)", 8, 9),
        CountryCodeOption("AF", "93", "Afghanistan", 9, 9),
        CountryCodeOption("AG", "1", "Antigua and Barbuda", 10, 10),
        CountryCodeOption("AI", "1", "Anguilla", 10, 10),
        CountryCodeOption("AL", "355", "Albania", 8, 9),
        CountryCodeOption("AM", "374", "Armenia", 8, 8),
        CountryCodeOption("AO", "244", "Angola", 9, 9),
        CountryCodeOption("AQ", "672", "Antarctica", 6, 9),
        CountryCodeOption("AR", "54", "Argentina", 10, 11),
        CountryCodeOption("AS", "1", "American Samoa", 10, 10),
        CountryCodeOption("AT", "43", "Austria", 7, 13),
        CountryCodeOption("AU", "61", "Australia", 9, 9),
        CountryCodeOption("AW", "297", "Aruba", 7, 7),
        CountryCodeOption("AX", "358", "Åland Islands", 6, 12),
        CountryCodeOption("AZ", "994", "Azerbaijan", 9, 9),
        CountryCodeOption("BA", "387", "Bosnia And Herzegovina", 8, 9),
        CountryCodeOption("BB", "1", "Barbados", 10, 10),
        CountryCodeOption("BD", "880", "Bangladesh", 10, 10),
        CountryCodeOption("BE", "32", "Belgium", 8, 9),
        CountryCodeOption("BF", "226", "Burkina Faso", 8, 8),
        CountryCodeOption("BG", "359", "Bulgaria", 8, 9),
        CountryCodeOption("BH", "973", "Bahrain", 8, 8),
        CountryCodeOption("BI", "257", "Burundi", 8, 8),
        CountryCodeOption("BJ", "229", "Benin", 8, 10),
        CountryCodeOption("BL", "590", "Saint Barthélemy", 9, 9),
        CountryCodeOption("BM", "1", "Bermuda", 10, 10),
        CountryCodeOption("BN", "673", "Brunei Darussalam", 7, 7),
        CountryCodeOption("BO", "591", "Bolivia, Plurinational State Of", 8, 8),
        CountryCodeOption("BR", "55", "Brazil", 10, 11),
        CountryCodeOption("BS", "1", "Bahamas", 10, 10),
        CountryCodeOption("BT", "975", "Bhutan", 7, 8),
        CountryCodeOption("BW", "267", "Botswana", 7, 8),
        CountryCodeOption("BY", "375", "Belarus", 9, 9),
        CountryCodeOption("BZ", "501", "Belize", 7, 7),
        CountryCodeOption("CA", "1", "Canada", 10, 10),
        CountryCodeOption("CC", "61", "Cocos (keeling) Islands", 9, 9),
        CountryCodeOption("CD", "243", "Congo, The Democratic Republic Of The", 9, 9),
        CountryCodeOption("CF", "236", "Central African Republic", 8, 8),
        CountryCodeOption("CG", "242", "Congo", 9, 9),
        CountryCodeOption("CH", "41", "Switzerland", 9, 9),
        CountryCodeOption("CI", "225", "Côte D'ivoire", 8, 10),
        CountryCodeOption("CK", "682", "Cook Islands", 5, 5),
        CountryCodeOption("CL", "56", "Chile", 9, 9),
        CountryCodeOption("CM", "237", "Cameroon", 9, 9),
        CountryCodeOption("CN", "86", "China", 8, 11),
        CountryCodeOption("CO", "57", "Colombia", 10, 10),
        CountryCodeOption("CR", "506", "Costa Rica", 8, 8),
        CountryCodeOption("CU", "53", "Cuba", 8, 8),
        CountryCodeOption("CV", "238", "Cape Verde", 7, 7),
        CountryCodeOption("CW", "599", "Curaçao", 7, 8),
        CountryCodeOption("CX", "61", "Christmas Island", 9, 9),
        CountryCodeOption("CY", "357", "Cyprus", 8, 8),
        CountryCodeOption("CZ", "420", "Czech Republic", 9, 9),
        CountryCodeOption("DE", "49", "Germany", 7, 12),
        CountryCodeOption("DJ", "253", "Djibouti", 8, 8),
        CountryCodeOption("DK", "45", "Denmark", 8, 8),
        CountryCodeOption("DM", "1", "Dominica", 10, 10),
        CountryCodeOption("DO", "1", "Dominican Republic", 10, 10),
        CountryCodeOption("DZ", "213", "Algeria", 9, 9),
        CountryCodeOption("EC", "593", "Ecuador", 8, 9),
        CountryCodeOption("EE", "372", "Estonia", 7, 8),
        CountryCodeOption("EG", "20", "Egypt", 9, 10),
        CountryCodeOption("ER", "291", "Eritrea", 7, 7),
        CountryCodeOption("ES", "34", "Spain", 9, 9),
        CountryCodeOption("ET", "251", "Ethiopia", 9, 9),
        CountryCodeOption("FI", "358", "Finland", 6, 12),
        CountryCodeOption("FJ", "679", "Fiji", 7, 7),
        CountryCodeOption("FK", "500", "Falkland Islands (malvinas)", 5, 5),
        CountryCodeOption("FM", "691", "Micronesia, Federated States Of", 7, 7),
        CountryCodeOption("FO", "298", "Faroe Islands", 6, 6),
        CountryCodeOption("FR", "33", "France", 9, 9),
        CountryCodeOption("GA", "241", "Gabon", 7, 8),
        CountryCodeOption("GB", "44", "United Kingdom", 9, 10),
        CountryCodeOption("GD", "1", "Grenada", 10, 10),
        CountryCodeOption("GE", "995", "Georgia", 9, 9),
        CountryCodeOption("GF", "594", "French Guyana", 9, 9),
        CountryCodeOption("GG", "44", "Guernsey", 10, 10),
        CountryCodeOption("GH", "233", "Ghana", 9, 9),
        CountryCodeOption("GI", "350", "Gibraltar", 8, 8),
        CountryCodeOption("GL", "299", "Greenland", 6, 6),
        CountryCodeOption("GM", "220", "Gambia", 7, 7),
        CountryCodeOption("GN", "224", "Guinea", 8, 9),
        CountryCodeOption("GP", "590", "Guadeloupe", 9, 9),
        CountryCodeOption("GQ", "240", "Equatorial Guinea", 9, 9),
        CountryCodeOption("GR", "30", "Greece", 10, 10),
        CountryCodeOption("GT", "502", "Guatemala", 8, 8),
        CountryCodeOption("GU", "1", "Guam", 10, 10),
        CountryCodeOption("GW", "245", "Guinea-bissau", 7, 9),
        CountryCodeOption("GY", "592", "Guyana", 7, 7),
        CountryCodeOption("HK", "852", "Hong Kong", 8, 8),
        CountryCodeOption("HN", "504", "Honduras", 8, 8),
        CountryCodeOption("HR", "385", "Croatia", 8, 9),
        CountryCodeOption("HT", "509", "Haiti", 8, 8),
        CountryCodeOption("HU", "36", "Hungary", 8, 9),
        CountryCodeOption("ID", "62", "Indonesia", 9, 12),
        CountryCodeOption("IE", "353", "Ireland", 7, 9),
        CountryCodeOption("IL", "972", "Israel", 8, 9),
        CountryCodeOption("IM", "44", "Isle Of Man", 10, 10),
        CountryCodeOption("IN", "91", "India", 10, 10, '5'..'9'),
        CountryCodeOption("IO", "246", "British Indian Ocean Territory", 7, 7),
        CountryCodeOption("IQ", "964", "Iraq", 10, 10),
        CountryCodeOption("IR", "98", "Iran, Islamic Republic Of", 10, 10),
        CountryCodeOption("IS", "354", "Iceland", 7, 9),
        CountryCodeOption("IT", "39", "Italy", 8, 11),
        CountryCodeOption("JE", "44", "Jersey", 10, 10),
        CountryCodeOption("JM", "1", "Jamaica", 10, 10),
        CountryCodeOption("JO", "962", "Jordan", 8, 9),
        CountryCodeOption("JP", "81", "Japan", 9, 10),
        CountryCodeOption("KE", "254", "Kenya", 9, 9),
        CountryCodeOption("KG", "996", "Kyrgyzstan", 9, 9),
        CountryCodeOption("KH", "855", "Cambodia", 8, 9),
        CountryCodeOption("KI", "686", "Kiribati", 5, 8),
        CountryCodeOption("KM", "269", "Comoros", 7, 7),
        CountryCodeOption("KN", "1", "Saint Kitts and Nevis", 10, 10),
        CountryCodeOption("KP", "850", "North Korea", 7, 10),
        CountryCodeOption("KR", "82", "South Korea", 8, 11),
        CountryCodeOption("KW", "965", "Kuwait", 8, 8),
        CountryCodeOption("KY", "1", "Cayman Islands", 10, 10),
        CountryCodeOption("KZ", "7", "Kazakhstan", 10, 10),
        CountryCodeOption("LA", "856", "Lao People's Democratic Republic", 8, 10),
        CountryCodeOption("LB", "961", "Lebanon", 7, 8),
        CountryCodeOption("LC", "1", "Saint Lucia", 10, 10),
        CountryCodeOption("LI", "423", "Liechtenstein", 7, 9),
        CountryCodeOption("LK", "94", "Sri Lanka", 9, 9),
        CountryCodeOption("LR", "231", "Liberia", 7, 9),
        CountryCodeOption("LS", "266", "Lesotho", 8, 8),
        CountryCodeOption("LT", "370", "Lithuania", 8, 8),
        CountryCodeOption("LU", "352", "Luxembourg", 6, 11),
        CountryCodeOption("LV", "371", "Latvia", 8, 8),
        CountryCodeOption("LY", "218", "Libya", 8, 10),
        CountryCodeOption("MA", "212", "Morocco", 9, 9),
        CountryCodeOption("MC", "377", "Monaco", 8, 9),
        CountryCodeOption("MD", "373", "Moldova, Republic Of", 8, 8),
        CountryCodeOption("ME", "382", "Montenegro", 8, 9),
        CountryCodeOption("MF", "590", "Saint Martin", 9, 9),
        CountryCodeOption("MG", "261", "Madagascar", 9, 9),
        CountryCodeOption("MH", "692", "Marshall Islands", 7, 7),
        CountryCodeOption("MK", "389", "Macedonia (FYROM)", 8, 8),
        CountryCodeOption("ML", "223", "Mali", 8, 8),
        CountryCodeOption("MM", "95", "Myanmar", 7, 10),
        CountryCodeOption("MN", "976", "Mongolia", 8, 8),
        CountryCodeOption("MO", "853", "Macau", 8, 8),
        CountryCodeOption("MP", "1", "Northern Mariana Islands", 10, 10),
        CountryCodeOption("MQ", "596", "Martinique", 9, 9),
        CountryCodeOption("MR", "222", "Mauritania", 8, 8),
        CountryCodeOption("MS", "1", "Montserrat", 10, 10),
        CountryCodeOption("MT", "356", "Malta", 8, 8),
        CountryCodeOption("MU", "230", "Mauritius", 7, 8),
        CountryCodeOption("MV", "960", "Maldives", 7, 7),
        CountryCodeOption("MW", "265", "Malawi", 7, 9),
        CountryCodeOption("MX", "52", "Mexico", 10, 10),
        CountryCodeOption("MY", "60", "Malaysia", 9, 10),
        CountryCodeOption("MZ", "258", "Mozambique", 8, 9),
        CountryCodeOption("NA", "264", "Namibia", 8, 9),
        CountryCodeOption("NC", "687", "New Caledonia", 6, 6),
        CountryCodeOption("NE", "227", "Niger", 8, 8),
        CountryCodeOption("NF", "672", "Norfolk Islands", 6, 6),
        CountryCodeOption("NG", "234", "Nigeria", 8, 10),
        CountryCodeOption("NI", "505", "Nicaragua", 8, 8),
        CountryCodeOption("NL", "31", "Netherlands", 9, 9),
        CountryCodeOption("NO", "47", "Norway", 8, 8),
        CountryCodeOption("NP", "977", "Nepal", 8, 10),
        CountryCodeOption("NR", "674", "Nauru", 7, 7),
        CountryCodeOption("NU", "683", "Niue", 4, 7),
        CountryCodeOption("NZ", "64", "New Zealand", 8, 10),
        CountryCodeOption("OM", "968", "Oman", 8, 8),
        CountryCodeOption("PA", "507", "Panama", 7, 8),
        CountryCodeOption("PE", "51", "Peru", 8, 9),
        CountryCodeOption("PF", "689", "French Polynesia", 6, 8),
        CountryCodeOption("PG", "675", "Papua New Guinea", 7, 8),
        CountryCodeOption("PH", "63", "Philippines", 9, 10),
        CountryCodeOption("PK", "92", "Pakistan", 9, 10),
        CountryCodeOption("PL", "48", "Poland", 9, 9),
        CountryCodeOption("PM", "508", "Saint Pierre And Miquelon", 6, 6),
        CountryCodeOption("PN", "870", "Pitcairn Islands", 9, 9),
        CountryCodeOption("PR", "1", "Puerto Rico", 10, 10),
        CountryCodeOption("PS", "970", "Palestine", 8, 9),
        CountryCodeOption("PT", "351", "Portugal", 9, 9),
        CountryCodeOption("PW", "680", "Palau", 7, 7),
        CountryCodeOption("PY", "595", "Paraguay", 9, 9),
        CountryCodeOption("QA", "974", "Qatar", 8, 8),
        CountryCodeOption("RE", "262", "Réunion", 9, 9),
        CountryCodeOption("RO", "40", "Romania", 9, 9),
        CountryCodeOption("RS", "381", "Serbia", 8, 9),
        CountryCodeOption("RU", "7", "Russian Federation", 10, 10),
        CountryCodeOption("RW", "250", "Rwanda", 9, 9),
        CountryCodeOption("SA", "966", "Saudi Arabia", 9, 9),
        CountryCodeOption("SB", "677", "Solomon Islands", 5, 7),
        CountryCodeOption("SC", "248", "Seychelles", 7, 7),
        CountryCodeOption("SD", "249", "Sudan", 9, 9),
        CountryCodeOption("SE", "46", "Sweden", 7, 10),
        CountryCodeOption("SG", "65", "Singapore", 8, 8),
        CountryCodeOption("SH", "290", "Saint Helena, Ascension And Tristan Da Cunha", 4, 5),
        CountryCodeOption("SI", "386", "Slovenia", 8, 8),
        CountryCodeOption("SK", "421", "Slovakia", 9, 9),
        CountryCodeOption("SL", "232", "Sierra Leone", 8, 8),
        CountryCodeOption("SM", "378", "San Marino", 6, 10),
        CountryCodeOption("SN", "221", "Senegal", 9, 9),
        CountryCodeOption("SO", "252", "Somalia", 7, 9),
        CountryCodeOption("SR", "597", "Suriname", 6, 7),
        CountryCodeOption("SS", "211", "South Sudan", 9, 9),
        CountryCodeOption("ST", "239", "Sao Tome And Principe", 7, 7),
        CountryCodeOption("SV", "503", "El Salvador", 8, 8),
        CountryCodeOption("SX", "1", "Sint Maarten", 10, 10),
        CountryCodeOption("SY", "963", "Syrian Arab Republic", 8, 9),
        CountryCodeOption("SZ", "268", "Swaziland", 8, 8),
        CountryCodeOption("TC", "1", "Turks and Caicos Islands", 10, 10),
        CountryCodeOption("TD", "235", "Chad", 8, 8),
        CountryCodeOption("TG", "228", "Togo", 8, 8),
        CountryCodeOption("TH", "66", "Thailand", 8, 9),
        CountryCodeOption("TJ", "992", "Tajikistan", 9, 9),
        CountryCodeOption("TK", "690", "Tokelau", 4, 7),
        CountryCodeOption("TL", "670", "Timor-leste", 7, 8),
        CountryCodeOption("TM", "993", "Turkmenistan", 8, 8),
        CountryCodeOption("TN", "216", "Tunisia", 8, 8),
        CountryCodeOption("TO", "676", "Tonga", 5, 7),
        CountryCodeOption("TR", "90", "Turkey", 10, 10),
        CountryCodeOption("TT", "1", "Trinidad & Tobago", 10, 10),
        CountryCodeOption("TV", "688", "Tuvalu", 5, 7),
        CountryCodeOption("TW", "886", "Taiwan", 8, 9),
        CountryCodeOption("TZ", "255", "Tanzania, United Republic Of", 9, 9),
        CountryCodeOption("UA", "380", "Ukraine", 9, 9),
        CountryCodeOption("UG", "256", "Uganda", 9, 9),
        CountryCodeOption("US", "1", "United States", 10, 10),
        CountryCodeOption("UY", "598", "Uruguay", 8, 8),
        CountryCodeOption("UZ", "998", "Uzbekistan", 9, 9),
        CountryCodeOption("VA", "379", "Holy See (vatican City State)", 6, 10),
        CountryCodeOption("VC", "1", "Saint Vincent & The Grenadines", 10, 10),
        CountryCodeOption("VE", "58", "Venezuela, Bolivarian Republic Of", 10, 10),
        CountryCodeOption("VG", "1", "British Virgin Islands", 10, 10),
        CountryCodeOption("VI", "1", "US Virgin Islands", 10, 10),
        CountryCodeOption("VN", "84", "Vietnam", 9, 10),
        CountryCodeOption("VU", "678", "Vanuatu", 5, 7),
        CountryCodeOption("WF", "681", "Wallis And Futuna", 6, 6),
        CountryCodeOption("WS", "685", "Samoa", 5, 7),
        CountryCodeOption("XK", "383", "Kosovo", 8, 9),
        CountryCodeOption("YE", "967", "Yemen", 9, 9),
        CountryCodeOption("YT", "262", "Mayotte", 9, 9),
        CountryCodeOption("ZA", "27", "South Africa", 9, 9),
        CountryCodeOption("ZM", "260", "Zambia", 9, 9),
        CountryCodeOption("ZW", "263", "Zimbabwe", 9, 9),
    )

    /** Alphabetically sorted master list of all countries. */
    public val allCountries: List<CountryCodeOption> by lazy {
        rawCountries.sortedBy { it.name }
    }

    private val countriesByIso: Map<String, CountryCodeOption> by lazy {
        rawCountries.associateBy { it.nameCode.uppercase(Locale.ROOT) }
    }

    private val countriesSortedByLongestPhoneCode: List<CountryCodeOption> by lazy {
        allCountries.sortedByDescending { it.phoneCode.length }
    }

    /**
     * Filters [countries] using optional allow-list ([allowedIsoCodes]) and block-list
     * ([excludedIsoCodes]) ISO alpha-2 codes (case-insensitive).
     */
    public fun filterCountries(
        countries: List<CountryCodeOption> = allCountries,
        allowedIsoCodes: Collection<String>? = null,
        excludedIsoCodes: Collection<String> = emptySet(),
    ): List<CountryCodeOption> {
        val allowedSet = allowedIsoCodes
            ?.map { it.trim().uppercase(Locale.ROOT) }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
        val excludedSet = excludedIsoCodes
            .map { it.trim().uppercase(Locale.ROOT) }
            .filter { it.isNotEmpty() }
            .toSet()

        if (allowedSet == null && excludedSet.isEmpty()) return countries

        return countries.filter { option ->
            val iso = option.nameCode.uppercase(Locale.ROOT)
            val isAllowed = allowedSet == null || iso in allowedSet
            val isExcluded = iso in excludedSet
            isAllowed && !isExcluded
        }
    }

    /**
     * Returns the list of preferred/popular countries in [isoCodes] order that exist in
     * [countries].
     */
    public fun preferredCountries(
        isoCodes: List<String> = DEFAULT_PREFERRED_COUNTRY_CODES,
        countries: List<CountryCodeOption> = allCountries,
    ): List<CountryCodeOption> {
        val lookup = if (countries === allCountries) {
            countriesByIso
        } else {
            countries.associateBy { it.nameCode.uppercase(Locale.ROOT) }
        }
        return isoCodes.mapNotNull { lookup[it.trim().uppercase(Locale.ROOT)] }
    }

    /** Finds a country matching [isoCode] (case-insensitive) within [countries], or `null`. */
    public fun findCountryByIso(
        isoCode: String?,
        countries: List<CountryCodeOption> = allCountries,
    ): CountryCodeOption? {
        val normalized = isoCode?.trim()?.uppercase(Locale.ROOT).orEmpty()
        if (normalized.isBlank()) return null
        return if (countries === allCountries) {
            countriesByIso[normalized]
        } else {
            countries.firstOrNull { it.nameCode.equals(normalized, ignoreCase = true) }
        }
    }

    /**
     * Finds a country matching [phoneCode] (ignoring non-digits), honoring
     * [primaryCountryOverrides] when multiple territories share the calling code.
     */
    public fun findCountryByPhoneCode(
        phoneCode: String?,
        countries: List<CountryCodeOption> = allCountries,
        primaryCountryOverrides: Map<String, String> = DEFAULT_PRIMARY_COUNTRY_BY_PHONE_CODE,
    ): CountryCodeOption? {
        val cleanCode = phoneCode?.filter { it.isDigit() }.orEmpty()
        if (cleanCode.isBlank()) return null
        val preferredIso = primaryCountryOverrides[cleanCode]
        if (preferredIso != null) {
            findCountryByIso(preferredIso, countries)
                ?.takeIf { it.phoneCode == cleanCode }
                ?.let { return it }
        }
        return countries.firstOrNull { it.phoneCode == cleanCode }
    }

    /**
     * Filters [countries] by country name, ISO code, and/or dial code (with or without `"+"`).
     */
    public fun searchCountries(
        query: String,
        countries: List<CountryCodeOption> = allCountries,
        matchByName: Boolean = true,
        matchByIsoCode: Boolean = true,
        matchByDialCode: Boolean = true,
    ): List<CountryCodeOption> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return countries
        val dialQuery = trimmed.removePrefix("+")
        return countries.filter { country ->
            (matchByName && country.name.contains(trimmed, ignoreCase = true)) ||
                (matchByIsoCode && country.nameCode.contains(trimmed, ignoreCase = true)) ||
                (matchByDialCode && dialQuery.isNotBlank() && country.phoneCode.contains(dialQuery))
        }
    }

    /**
     * Best-effort device country detection via [TelephonyManager] network/SIM ISO, falling back to
     * system [Locale] and finally [fallbackIsoCode].
     */
    public fun detectDeviceCountry(
        context: Context,
        fallbackIsoCode: String = DEFAULT_COUNTRY_CODE,
        countries: List<CountryCodeOption> = allCountries,
    ): CountryCodeOption {
        val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val candidateIsos = listOfNotNull(
            telephony?.networkCountryIso,
            telephony?.simCountryIso,
            Locale.getDefault().country,
            fallbackIsoCode,
            DEFAULT_COUNTRY_CODE,
        )
        for (iso in candidateIsos) {
            findCountryByIso(iso, countries)?.let { return it }
        }
        return findCountryByIso(fallbackIsoCode, countries)
            ?: findCountryByIso(DEFAULT_COUNTRY_CODE, countries)
            ?: countries.firstOrNull()
            ?: allCountries.first()
    }

    /**
     * Parses a stored phone string (E.164 `+...` or plain national digits) into ISO country code,
     * numeric calling code, and national digits.
     */
    public fun parsePhoneComponents(
        raw: String?,
        defaultCountryIso: String = DEFAULT_COUNTRY_CODE,
        countries: List<CountryCodeOption> = allCountries,
        primaryCountryOverrides: Map<String, String> = DEFAULT_PRIMARY_COUNTRY_BY_PHONE_CODE,
    ): ParsedPhone {
        val defaultCountry = findCountryByIso(defaultCountryIso, countries)
            ?: findCountryByIso(DEFAULT_COUNTRY_CODE, countries)
            ?: CountryCodeOption(DEFAULT_COUNTRY_CODE, DEFAULT_PHONE_CODE, "India", 10, 10, '5'..'9')

        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) {
            return ParsedPhone(defaultCountry.nameCode, defaultCountry.phoneCode, "")
        }

        val sortedByLongestCode = if (countries === allCountries) {
            countriesSortedByLongestPhoneCode
        } else {
            countries.sortedByDescending { it.phoneCode.length }
        }

        if (trimmed.startsWith("+")) {
            val digitsOnly = trimmed.drop(1).filter { it.isDigit() }
            val matched = sortedByLongestCode.firstOrNull { option ->
                digitsOnly.startsWith(option.phoneCode) &&
                    digitsOnly.length > option.phoneCode.length
            }
            if (matched != null) {
                val primary = findCountryByPhoneCode(
                    phoneCode = matched.phoneCode,
                    countries = countries,
                    primaryCountryOverrides = primaryCountryOverrides,
                ) ?: matched
                return ParsedPhone(
                    nameCode = primary.nameCode,
                    phoneCode = primary.phoneCode,
                    nationalNumber = digitsOnly.removePrefix(primary.phoneCode),
                )
            }
        }

        val digits = trimmed.filter { it.isDigit() }
        return if (digits.length > defaultCountry.maxLength && digits.startsWith(defaultCountry.phoneCode)) {
            ParsedPhone(
                nameCode = defaultCountry.nameCode,
                phoneCode = defaultCountry.phoneCode,
                nationalNumber = digits.removePrefix(defaultCountry.phoneCode),
            )
        } else {
            ParsedPhone(defaultCountry.nameCode, defaultCountry.phoneCode, digits)
        }
    }

    /**
     * Strips non-digit characters and optionally removes domestic trunk leading `'0'`s.
     */
    public fun normalizePhoneDigits(rawNumber: String, stripLeadingZero: Boolean = false): String {
        val digits = rawNumber.filter { it.isDigit() }
        return if (stripLeadingZero) digits.trimStart('0') else digits
    }

    /**
     * Combines [phoneCode] and [nationalNumber] into an E.164 string (`+<code<digits>`), or
     * returns an empty string if [nationalNumber] contains no digits after normalization.
     */
    public fun formatFullPhoneWithPlus(
        phoneCode: String,
        nationalNumber: String,
        defaultPhoneCode: String = DEFAULT_PHONE_CODE,
        stripLeadingZero: Boolean = false,
    ): String {
        val cleanNumber = normalizePhoneDigits(nationalNumber, stripLeadingZero = stripLeadingZero)
        if (cleanNumber.isBlank()) return ""
        val cleanCode = phoneCode.filter { it.isDigit() }.ifBlank { defaultPhoneCode }
        return "+$cleanCode$cleanNumber"
    }

    /**
     * Validates [nationalNumber] using per-country national length bounds, optional first-digit
     * constraint, and optional regex. Passing [countryIso] avoids ambiguity when multiple
     * territories share the same calling code. Use [ruleOverride] to apply custom project rules.
     */
    public fun isValidPhoneNumber(
        phoneCode: String,
        nationalNumber: String,
        countryIso: String? = null,
        countries: List<CountryCodeOption> = allCountries,
        stripLeadingZero: Boolean = false,
        ruleOverride: PhoneValidationRule? = null,
        fallbackMinLength: Int = DEFAULT_MIN_PHONE_LENGTH,
        fallbackMaxLength: Int = DEFAULT_MAX_PHONE_LENGTH,
    ): Boolean {
        val digits = normalizePhoneDigits(nationalNumber, stripLeadingZero = stripLeadingZero)
        if (digits.isBlank()) return false

        val cleanCode = phoneCode.filter { it.isDigit() }
        val country = resolveCountry(countryIso = countryIso, phoneCode = cleanCode, countries = countries)

        val minLen = ruleOverride?.minLength ?: country?.minLength ?: fallbackMinLength
        val maxLen = ruleOverride?.maxLength ?: country?.maxLength ?: fallbackMaxLength
        if (digits.length !in minLen..maxLen) return false

        val firstDigitRange = ruleOverride?.allowedFirstDigits ?: country?.allowedFirstDigits
        if (firstDigitRange != null && digits.first() !in firstDigitRange) return false

        val regex = ruleOverride?.customRegex ?: country?.customRegex
        return regex == null || regex.matches(digits)
    }

    /**
     * Returns the inclusive national subscriber number length range allowed for the resolved
     * country, falling back to `fallbackMinLength..fallbackMaxLength`.
     */
    public fun getAllowedLengthRange(
        phoneCode: String,
        countryIso: String? = null,
        countries: List<CountryCodeOption> = allCountries,
        fallbackMinLength: Int = DEFAULT_MIN_PHONE_LENGTH,
        fallbackMaxLength: Int = DEFAULT_MAX_PHONE_LENGTH,
    ): IntRange {
        val cleanCode = phoneCode.filter { it.isDigit() }
        val country = resolveCountry(countryIso = countryIso, phoneCode = cleanCode, countries = countries)
        val minLen = country?.minLength ?: fallbackMinLength
        val maxLen = country?.maxLength ?: fallbackMaxLength
        return minLen..maxLen
    }

    private fun resolveCountry(
        countryIso: String?,
        phoneCode: String,
        countries: List<CountryCodeOption>,
    ): CountryCodeOption? {
        val byIso = findCountryByIso(countryIso, countries)
        if (byIso != null && (phoneCode.isBlank() || byIso.phoneCode == phoneCode)) {
            return byIso
        }
        return findCountryByPhoneCode(phoneCode, countries) ?: byIso
    }

    /**
     * Converts a 2-letter ISO 3166-1 alpha-2 code into its corresponding regional indicator flag
     * emoji, returning [fallbackEmoji] when [isoCode] is invalid.
     */
    public fun isoToFlagEmoji(isoCode: String, fallbackEmoji: String = DEFAULT_FLAG_FALLBACK_EMOJI): String {
        val clean = isoCode.trim().uppercase(Locale.ROOT)
        if (clean.length != 2 || !clean.all { it in 'A'..'Z' }) return fallbackEmoji
        val first = Character.codePointAt(clean, 0) - 'A'.code + 0x1F1E6
        val second = Character.codePointAt(clean, 1) - 'A'.code + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}
