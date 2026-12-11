package com.example.data.model

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.roundToLong

data class CountryCurrencyInfo(
    val currencyCode: String,
    val symbol: String,
    val unitsPerUsd: Double,
    val wholeUnitsOnly: Boolean = false
)

/**
 * Complete ISO 3166-1 alpha-2 global country catalog.
 *
 * Ordering policy:
 *  1. Priority regional hubs: Bangladesh (BD), India (IN), Pakistan (PK)
 *  2. All remaining internationally recognized ISO 3166-1 alpha-2 countries sorted alphabetically
 *
 * Flag emojis are derived deterministically from ISO 3166-1 alpha-2 codes using Unicode Regional
 * Indicator Symbols, so any current or future ISO country renders its flag automatically.
 */
object GlobalCountryCatalog {

    private val priorityIsoOrder = listOf("BD", "IN", "PK")

    private val displayNameOverrides = mapOf(
        "AE" to "United Arab Emirates",
        "BA" to "Bosnia & Herzegovina",
        "BN" to "Brunei",
        "BO" to "Bolivia",
        "CD" to "DR Congo",
        "CG" to "Republic of the Congo",
        "CI" to "Ivory Coast",
        "CZ" to "Czech Republic",
        "GB" to "United Kingdom",
        "HK" to "Hong Kong",
        "IR" to "Iran",
        "KP" to "North Korea",
        "KR" to "South Korea",
        "LA" to "Laos",
        "MD" to "Moldova",
        "MK" to "North Macedonia",
        "MM" to "Myanmar",
        "MO" to "Macau",
        "PS" to "Palestine",
        "RU" to "Russia",
        "SY" to "Syria",
        "TR" to "Turkey",
        "TW" to "Taiwan",
        "TZ" to "Tanzania",
        "US" to "United States",
        "VA" to "Vatican City",
        "VE" to "Venezuela",
        "VN" to "Vietnam"
    )

    private val searchAliasesByIso = mapOf(
        "AE" to listOf("uae", "emirates", "dubai"),
        "BD" to listOf("bangla", "dhaka"),
        "CN" to listOf("prc", "beijing"),
        "GB" to listOf("uk", "britain", "england", "great britain"),
        "IN" to listOf("bharat", "hindustan"),
        "KR" to listOf("korea", "republic of korea"),
        "PK" to listOf("pak"),
        "RU" to listOf("russian federation"),
        "SA" to listOf("ksa", "saudi"),
        "TR" to listOf("turkiye", "türkiye"),
        "US" to listOf("usa", "america", "united states of america")
    )

    private val dialCodesByIso = mapOf(
        "AD" to "+376", "AE" to "+971", "AF" to "+93", "AG" to "+1-268", "AI" to "+1-264",
        "AL" to "+355", "AM" to "+374", "AO" to "+244", "AR" to "+54", "AS" to "+1-684",
        "AT" to "+43", "AU" to "+61", "AW" to "+297", "AX" to "+358", "AZ" to "+994",
        "BA" to "+387", "BB" to "+1-246", "BD" to "+880", "BE" to "+32", "BF" to "+226",
        "BG" to "+359", "BH" to "+973", "BI" to "+257", "BJ" to "+229", "BL" to "+590",
        "BM" to "+1-441", "BN" to "+673", "BO" to "+591", "BQ" to "+599", "BR" to "+55",
        "BS" to "+1-242", "BT" to "+975", "BW" to "+267", "BY" to "+375", "BZ" to "+501",
        "CA" to "+1", "CC" to "+61", "CD" to "+243", "CF" to "+236", "CG" to "+242",
        "CH" to "+41", "CI" to "+225", "CK" to "+682", "CL" to "+56", "CM" to "+237",
        "CN" to "+86", "CO" to "+57", "CR" to "+506", "CU" to "+53", "CV" to "+238",
        "CW" to "+599", "CX" to "+61", "CY" to "+357", "CZ" to "+420",
        "DE" to "+49", "DJ" to "+253", "DK" to "+45", "DM" to "+1-767", "DO" to "+1-809",
        "DZ" to "+213",
        "EC" to "+593", "EE" to "+372", "EG" to "+20", "EH" to "+212", "ER" to "+291",
        "ES" to "+34", "ET" to "+251",
        "FI" to "+358", "FJ" to "+679", "FK" to "+500", "FM" to "+691", "FO" to "+298",
        "FR" to "+33",
        "GA" to "+241", "GB" to "+44", "GD" to "+1-473", "GE" to "+995", "GF" to "+594",
        "GG" to "+44", "GH" to "+233", "GI" to "+350", "GL" to "+299", "GM" to "+220",
        "GN" to "+224", "GP" to "+590", "GQ" to "+240", "GR" to "+30", "GT" to "+502",
        "GU" to "+1-671", "GW" to "+245", "GY" to "+592",
        "HK" to "+852", "HN" to "+504", "HR" to "+385", "HT" to "+509", "HU" to "+36",
        "ID" to "+62", "IE" to "+353", "IL" to "+972", "IM" to "+44", "IN" to "+91",
        "IO" to "+246", "IQ" to "+964", "IR" to "+98", "IS" to "+354", "IT" to "+39",
        "JE" to "+44", "JM" to "+1-876", "JO" to "+962", "JP" to "+81",
        "KE" to "+254", "KG" to "+996", "KH" to "+855", "KI" to "+686", "KM" to "+269",
        "KN" to "+1-869", "KP" to "+850", "KR" to "+82", "KW" to "+965", "KY" to "+1-345",
        "KZ" to "+7",
        "LA" to "+856", "LB" to "+961", "LC" to "+1-758", "LI" to "+423", "LK" to "+94",
        "LR" to "+231", "LS" to "+266", "LT" to "+370", "LU" to "+352", "LV" to "+371",
        "LY" to "+218",
        "MA" to "+212", "MC" to "+377", "MD" to "+373", "ME" to "+382", "MF" to "+590",
        "MG" to "+261", "MH" to "+692", "MK" to "+389", "ML" to "+223", "MM" to "+95",
        "MN" to "+976", "MO" to "+853", "MP" to "+1-670", "MQ" to "+596", "MR" to "+222",
        "MS" to "+1-664", "MT" to "+356", "MU" to "+230", "MV" to "+960", "MW" to "+265",
        "MX" to "+52", "MY" to "+60", "MZ" to "+258",
        "NA" to "+264", "NC" to "+687", "NE" to "+227", "NF" to "+672", "NG" to "+234",
        "NI" to "+505", "NL" to "+31", "NO" to "+47", "NP" to "+977", "NR" to "+674",
        "NU" to "+683", "NZ" to "+64",
        "OM" to "+968",
        "PA" to "+507", "PE" to "+51", "PF" to "+689", "PG" to "+675", "PH" to "+63",
        "PK" to "+92", "PL" to "+48", "PM" to "+508", "PN" to "+64", "PR" to "+1-787",
        "PS" to "+970", "PT" to "+351", "PW" to "+680", "PY" to "+595",
        "QA" to "+974",
        "RE" to "+262", "RO" to "+40", "RS" to "+381", "RU" to "+7", "RW" to "+250",
        "SA" to "+966", "SB" to "+677", "SC" to "+248", "SD" to "+249", "SE" to "+46",
        "SG" to "+65", "SH" to "+290", "SI" to "+386", "SJ" to "+47", "SK" to "+421",
        "SL" to "+232", "SM" to "+378", "SN" to "+221", "SO" to "+252", "SR" to "+597",
        "SS" to "+211", "ST" to "+239", "SV" to "+503", "SX" to "+1-721", "SY" to "+963",
        "SZ" to "+268",
        "TC" to "+1-649", "TD" to "+235", "TG" to "+228", "TH" to "+66", "TJ" to "+992",
        "TK" to "+690", "TL" to "+670", "TM" to "+993", "TN" to "+216", "TO" to "+676",
        "TR" to "+90", "TT" to "+1-868", "TV" to "+688", "TW" to "+886", "TZ" to "+255",
        "UA" to "+380", "UG" to "+256", "US" to "+1", "UY" to "+598", "UZ" to "+998",
        "VA" to "+379", "VC" to "+1-784", "VE" to "+58", "VG" to "+1-284", "VI" to "+1-340",
        "VN" to "+84", "VU" to "+678",
        "WF" to "+681", "WS" to "+685",
        "XK" to "+383",
        "YE" to "+967", "YT" to "+262",
        "ZA" to "+27", "ZM" to "+260", "ZW" to "+263"
    )

    fun isoToFlagEmoji(isoCode: String): String {
        val clean = isoCode.trim().uppercase(Locale.US)
        if (clean.length != 2 || clean.any { it !in 'A'..'Z' }) return "🌐"
        val first = Character.codePointAt(clean, 0) - 'A'.code + 0x1F1E6
        val second = Character.codePointAt(clean, 1) - 'A'.code + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    val allCountries: List<CountryOption> by lazy {
        val rawCountries = Locale.getISOCountries()
            .asSequence()
            .map { it.trim().uppercase(Locale.US) }
            .filter { it.length == 2 && it.all { ch -> ch in 'A'..'Z' } }
            .distinct()
            .mapNotNull { iso ->
                val localeName = Locale("", iso).getDisplayCountry(Locale.ENGLISH).trim()
                val name = displayNameOverrides[iso] ?: localeName
                if (name.isBlank()) {
                    null
                } else {
                    CountryOption(
                        name = name,
                        code = dialCodesByIso[iso] ?: "+$iso",
                        flag = isoToFlagEmoji(iso),
                        isoCode = iso
                    )
                }
            }
            .toList()

        val priority = priorityIsoOrder.mapNotNull { iso ->
            rawCountries.firstOrNull { it.isoCode == iso }
        }
        val priorityIsos = priority.map { it.isoCode }.toSet()
        val remainingAlphabetical = rawCountries
            .filterNot { it.isoCode in priorityIsos }
            .sortedBy { it.name.lowercase(Locale.ROOT) }

        priority + remainingAlphabetical
    }

    private val byIso: Map<String, CountryOption> by lazy {
        allCountries.associateBy { it.isoCode.uppercase(Locale.US) }
    }

    private val byNameLower: Map<String, CountryOption> by lazy {
        allCountries.associateBy { it.name.lowercase(Locale.ROOT) }
    }

    private val byFlag: Map<String, CountryOption> by lazy {
        allCountries.associateBy { it.flag }
    }

    fun detectCountry(
        countryName: String?,
        countryCode: String? = null,
        countryFlag: String? = null
    ): CountryOption {
        val cleanName = countryName?.trim().orEmpty()
        val cleanCode = countryCode?.trim().orEmpty()
        val cleanFlag = countryFlag?.trim().orEmpty()

        // 1. Direct ISO alpha-2 match on countryCode (e.g. "BD", "US", "JP")
        if (cleanCode.length == 2 && cleanCode.all { it.isLetter() }) {
            byIso[cleanCode.uppercase(Locale.US)]?.let { return it }
        }

        // 2. Direct country name match
        if (cleanName.isNotEmpty()) {
            byNameLower[cleanName.lowercase(Locale.ROOT)]?.let { return it }

            // Check ISO display name from Locale in case of alternate spelling (e.g. "Türkiye")
            allCountries.firstOrNull { country ->
                val localeOfficial = Locale("", country.isoCode).getDisplayCountry(Locale.ENGLISH)
                localeOfficial.equals(cleanName, ignoreCase = true) ||
                    searchAliasesByIso[country.isoCode].orEmpty().any { alias ->
                        alias.equals(cleanName, ignoreCase = true)
                    }
            }?.let { return it }

            // Partial prefix / contains fallback for names like "United States of America"
            allCountries.firstOrNull {
                cleanName.contains(it.name, ignoreCase = true) ||
                    it.name.contains(cleanName, ignoreCase = true)
            }?.let { return it }
        }

        // 3. Direct flag emoji match
        if (cleanFlag.isNotEmpty()) {
            byFlag[cleanFlag]?.let { return it }
        }

        // 4. Dialing code fallback (e.g. "+880", "+91")
        if (cleanCode.isNotEmpty()) {
            allCountries.firstOrNull { it.code.equals(cleanCode, ignoreCase = true) }?.let { return it }
        }

        // 5. Forward-compatible future ISO code synthesis if not yet in ICU
        if (cleanCode.length == 2 && cleanCode.all { it.isLetter() }) {
            val iso = cleanCode.uppercase(Locale.US)
            return CountryOption(
                name = cleanName.ifBlank { Locale("", iso).getDisplayCountry(Locale.ENGLISH).ifBlank { iso } },
                code = dialCodesByIso[iso] ?: "+$iso",
                flag = cleanFlag.ifBlank { isoToFlagEmoji(iso) },
                isoCode = iso
            )
        }

        return allCountries.first()
    }

    fun flagForCountry(
        countryName: String?,
        countryCode: String? = null,
        fallbackFlag: String? = null
    ): String {
        val cleanName = countryName?.trim().orEmpty()
        val cleanCode = countryCode?.trim().orEmpty()
        val cleanFlag = fallbackFlag?.trim().orEmpty()

        if (cleanName.isBlank() && cleanCode.isBlank()) {
            return cleanFlag.ifBlank { "🌐" }
        }
        val detected = detectCountry(
            countryName = cleanName,
            countryCode = cleanCode,
            countryFlag = cleanFlag
        )
        // Avoid falling back to Bangladesh for an unrecognized custom name if a valid flag was passed
        val matched = detected.name.equals(cleanName, ignoreCase = true) ||
            detected.isoCode.equals(cleanCode, ignoreCase = true) ||
            detected.code.equals(cleanCode, ignoreCase = true) ||
            (cleanFlag.isNotBlank() && detected.flag == cleanFlag) ||
            searchAliasesByIso[detected.isoCode].orEmpty().any { it.equals(cleanName, ignoreCase = true) }

        return if (matched) detected.flag else cleanFlag.ifBlank { detected.flag }
    }

    fun searchCountries(query: String): List<CountryOption> {
        val clean = query.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) return allCountries
        return allCountries.filter { country ->
            country.name.lowercase(Locale.ROOT).contains(clean) ||
                country.isoCode.lowercase(Locale.ROOT) == clean ||
                country.isoCode.lowercase(Locale.ROOT).startsWith(clean) ||
                country.code.lowercase(Locale.ROOT).contains(clean) ||
                country.flag == query.trim() ||
                searchAliasesByIso[country.isoCode].orEmpty().any { it.contains(clean) }
        }
    }

    private val currencyRatesPerUsd: Map<String, Double> = mapOf(
        "USD" to 1.0,
        "BDT" to 117.65,
        "INR" to 84.50,
        "PKR" to 278.50,
        "NPR" to 135.20,
        "LKR" to 295.0,
        "AED" to 3.67,
        "SAR" to 3.75,
        "QAR" to 3.64,
        "KWD" to 0.307,
        "OMR" to 0.385,
        "BHD" to 0.376,
        "GBP" to 0.79,
        "EUR" to 0.92,
        "CAD" to 1.38,
        "AUD" to 1.53,
        "NZD" to 1.67,
        "SGD" to 1.34,
        "MYR" to 4.45,
        "IDR" to 15800.0,
        "PHP" to 58.50,
        "THB" to 34.50,
        "VND" to 25350.0,
        "JPY" to 152.0,
        "KRW" to 1385.0,
        "CNY" to 7.25,
        "HKD" to 7.78,
        "TWD" to 32.40,
        "TRY" to 34.60,
        "BRL" to 5.80,
        "MXN" to 20.15,
        "ZAR" to 18.00,
        "EGP" to 49.50,
        "NGN" to 1620.0,
        "KES" to 129.0,
        "GHS" to 15.80,
        "MAD" to 9.95,
        "CHF" to 0.88,
        "SEK" to 10.75,
        "NOK" to 10.95,
        "DKK" to 6.88,
        "PLN" to 4.02,
        "RUB" to 97.0,
        "UAH" to 41.40,
        "ILS" to 3.72,
        "JOD" to 0.709,
        "IQD" to 1310.0,
        "AFN" to 68.50,
        "MMK" to 2100.0,
        "MVR" to 15.42,
        "BTN" to 84.50,
        "BND" to 1.34,
        "ARS" to 995.0,
        "CLP" to 960.0,
        "COP" to 4380.0,
        "PEN" to 3.76
    )

    private val currencySymbols: Map<String, String> = mapOf(
        "USD" to "$",
        "BDT" to "BDT ",
        "INR" to "₹",
        "PKR" to "PKR ",
        "NPR" to "NPR ",
        "LKR" to "LKR ",
        "AED" to "AED ",
        "SAR" to "SAR ",
        "QAR" to "QAR ",
        "KWD" to "KWD ",
        "OMR" to "OMR ",
        "BHD" to "BHD ",
        "GBP" to "£",
        "EUR" to "€",
        "CAD" to "CA$",
        "AUD" to "A$",
        "NZD" to "NZ$",
        "SGD" to "S$",
        "MYR" to "RM",
        "IDR" to "Rp",
        "PHP" to "₱",
        "THB" to "฿",
        "VND" to "₫",
        "JPY" to "¥",
        "KRW" to "₩",
        "CNY" to "¥",
        "HKD" to "HK$",
        "TWD" to "NT$",
        "TRY" to "₺",
        "BRL" to "R$",
        "MXN" to "MX$",
        "ZAR" to "R",
        "EGP" to "E£",
        "NGN" to "₦",
        "CHF" to "CHF "
    )

    private val wholeUnitCurrencies = setOf(
        "BDT", "PKR", "NPR", "LKR", "IDR", "VND", "JPY", "KRW", "NGN", "IQD", "MMK", "CLP", "COP"
    )

    fun currencyForCountry(
        country: CountryOption,
        bdtPerUsdCents: Long = 11765L
    ): CountryCurrencyInfo {
        val iso = country.isoCode.trim().uppercase(Locale.US)
        if (iso == "BD") {
            return CountryCurrencyInfo(
                currencyCode = "BDT",
                symbol = "BDT ",
                unitsPerUsd = (bdtPerUsdCents.coerceAtLeast(100L)) / 100.0,
                wholeUnitsOnly = true
            )
        }
        val isoCurrencyCode = runCatching {
            if (iso.length == 2) Currency.getInstance(Locale("", iso)).currencyCode else "USD"
        }.getOrDefault("USD").uppercase(Locale.US)

        val rate = currencyRatesPerUsd[isoCurrencyCode]
        if (rate == null) {
            return CountryCurrencyInfo(
                currencyCode = "USD",
                symbol = "$",
                unitsPerUsd = 1.0,
                wholeUnitsOnly = false
            )
        }
        return CountryCurrencyInfo(
            currencyCode = isoCurrencyCode,
            symbol = currencySymbols[isoCurrencyCode] ?: "$isoCurrencyCode ",
            unitsPerUsd = rate,
            wholeUnitsOnly = isoCurrencyCode in wholeUnitCurrencies
        )
    }

    fun formatLocalPrice(
        usdCents: Long,
        currency: CountryCurrencyInfo,
        bdtPriceOverride: Long? = null
    ): String {
        val intFmt = NumberFormat.getNumberInstance(Locale.US)
        if (currency.currencyCode == "BDT" && bdtPriceOverride != null && bdtPriceOverride > 0L) {
            return "BDT ${intFmt.format(bdtPriceOverride)}"
        }
        if (currency.currencyCode == "USDT") {
            return String.format(Locale.US, "%.2f USDT", usdCents / 100.0)
        }
        if (currency.currencyCode == "USD") {
            return String.format(Locale.US, "$%.2f USD", usdCents / 100.0)
        }
        val raw = (usdCents / 100.0) * currency.unitsPerUsd
        val formattedNumber = if (currency.wholeUnitsOnly || raw >= 50.0) {
            intFmt.format(raw.roundToLong())
        } else {
            String.format(Locale.US, "%.2f", raw)
        }
        val prefix = currency.symbol
        return if (prefix.trim().equals(currency.currencyCode, ignoreCase = true)) {
            "$prefix$formattedNumber"
        } else {
            "$prefix$formattedNumber ${currency.currencyCode}"
        }
    }
}
