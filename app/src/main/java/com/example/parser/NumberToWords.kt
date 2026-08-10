package com.example.parser

import kotlin.math.roundToLong

object NumberToWords {

    // English Arrays
    private val englishUnits = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val englishTens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    // Hindi 0-99
    private val hindiUnits0to99 = arrayOf(
        "शून्य", "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ",
        "दस", "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस",
        "बीस", "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस",
        "तीस", "इकत्तीस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस",
        "चालीस", "इकतालीस", "बयालीस", "तैंतालीस", "चौंतालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उंचास",
        "पचास", "इक्यावन", "बावन", "तिरपन", "चौवन", "पचपन", "छप्पन्न", "सत्तावन", "अट्ठावन", "उनसठ",
        "साठ", "इकसठ", "बासठ", "तिरसठ", "चौंसठ", "पैंसठ", "छियासठ", "सरसठ", "अड़सठ", "उनहत्तर",
        "सत्तर", "इकहत्तर", "बहत्तर", "तिहत्तर", "चौहत्तर", "पचहत्तर", "छहत्तर", "सतहत्तर", "अठहत्तर", "उनासी",
        "अस्सी", "इक्यासी", "बयासी", "तिरासी", "चौरासी", "पचासी", "छियासी", "सत्तासी", "अट्ठासी", "नवासी",
        "नब्बे", "इक्यान्वे", "बान्वे", "तिरान्वे", "चौरान्वे", "पञ्चान्वे", "छियान्वे", "सत्तानवे", "अट्ठानवे", "निन्यानवे"
    )

    // Marathi 0-99
    private val marathiUnits0to99 = arrayOf(
        "शून्य", "एक", "दोन", "तीन", "चार", "पाच", "सहा", "सात", "आठ", "नऊ",
        "दहा", "अकरा", "बारा", "तेरा", "चौदा", "पंधरा", "सोळा", "सतरा", "अठरा", "एकोणीस",
        "वीस", "एकवीस", "बावीस", "तेवीस", "चौवीस", "पंचवीस", "सव्वीस", "सत्तावीस", "अठ्ठावीस", "एकोणतीस",
        "तीस", "एकतीस", "बत्तीस", "तेत्तीस", "चौत्तीस", "पस्तीस", "छत्तीस", "सदतीस", "अडतीस", "एकोणचाळीस",
        "चाळीस", "एकचाळीस", "बेचाळीस", "त्रेचाळीस", "चौवेचाळीस", "पंचेचाळीस", "सहाचाळीस", "सत्ताचाळीस", "अठ्ठाचाळीस", "एकोणपन्नास",
        "पन्नास", "एक्यावन्न", "बावन्न", "त्रेपन्न", "चौपन्न", "पंचावन्न", "छप्पन्न", "सत्तावन्न", "अठ्ठावन्न", "एकोणसाठ",
        "साठ", "एकसष्ठ", "बासष्ठ", "त्रेसष्ठ", "चौसष्ठ", "पासष्ठ", "सहासष्ठ", "सदसष्ठ", "अडसष्ठ", "एकोणसत्तर",
        "सत्तर", "एकहत्तर", "बाहत्तर", "त्र्याहत्तर", "चौऱ्याहत्तर", "पंच्याहत्तर", "शहात्तर", "सत्ताहत्तर", "अठ्ठ्याहत्तर", "एकोणऐंशी",
        "ऐंशी", "एक्याऐंशी", "ब्याऐंशी", "त्र्याऐंशी", "चौऱ्याऐंशी", "पंच्याऐंशी", "शहाऐंशी", "सत्ताऐंशी", "अठ्ठ्याऐंशी", "एकोणनव्वद",
        "नव्वद", "एक्याण्वद", "ब्याण्वद", "त्र्याण्वद", "चौऱ्याण्वद", "पंच्याण्वद", "शहाण्वद", "सत्ताण्वद", "अठ्ठ्याण्वद", "नव्व्याण्वद"
    )

    private val marathiHundreds = arrayOf(
        "", "एकशे", "दोनशे", "तीनशे", "चारशे", "पाचशे", "सहाशे", "सातशे", "आठशे", "नऊशे"
    )

    /**
     * Converts an amount into full spoken announcement phrase based on language.
     * Supported language codes: "hi" (Hindi - default), "mr" (Marathi), "en" (English)
     */
    fun convertToSpeechText(amount: Double, languageCode: String = "hi"): String {
        val lang = languageCode.lowercase().trim()
        return when (lang) {
            "mr" -> convertToMarathiRupees(amount)
            "en" -> convertToEnglishRupees(amount)
            else -> convertToHindiRupees(amount) // Hindi default
        }
    }

    // --- HINDI (Default) ---
    fun convertToHindiRupees(amount: Double): String {
        val wholePart = amount.toLong()
        val decimalPart = ((amount - wholePart) * 100).roundToLong()

        val wholeWords = if (wholePart == 0L) "शून्य" else convertNumberHindi(wholePart)
        val mainPart = "$wholeWords रुपये"

        return if (decimalPart > 0) {
            val decimalWords = convertNumberHindi(decimalPart)
            "$mainPart $decimalWords पैसे प्राप्त हुए."
        } else {
            "$mainPart प्राप्त हुए."
        }
    }

    private fun convertNumberHindi(n: Long): String {
        if (n == 0L) return ""
        if (n < 100) return hindiUnits0to99[n.toInt()]
        if (n < 1000) {
            val hundredPart = hindiUnits0to99[(n / 100).toInt()] + " सौ"
            val rem = convertNumberHindi(n % 100)
            return if (rem.isEmpty()) hundredPart else "$hundredPart $rem"
        }
        if (n < 100000) {
            val thousandPart = convertNumberHindi(n / 1000) + " हजार"
            val rem = convertNumberHindi(n % 1000)
            return if (rem.isEmpty()) thousandPart else "$thousandPart $rem"
        }
        if (n < 10000000) {
            val lakhPart = convertNumberHindi(n / 100000) + " लाख"
            val rem = convertNumberHindi(n % 100000)
            return if (rem.isEmpty()) lakhPart else "$lakhPart $rem"
        }
        val crorePart = convertNumberHindi(n / 10000000) + " करोड़"
        val rem = convertNumberHindi(n % 10000000)
        return if (rem.isEmpty()) crorePart else "$crorePart $rem"
    }

    // --- MARATHI ---
    fun convertToMarathiRupees(amount: Double): String {
        val wholePart = amount.toLong()
        val decimalPart = ((amount - wholePart) * 100).roundToLong()

        val wholeWords = if (wholePart == 0L) "शून्य" else convertNumberMarathi(wholePart)
        val mainPart = "$wholeWords रुपये"

        return if (decimalPart > 0) {
            val decimalWords = convertNumberMarathi(decimalPart)
            "$mainPart आणि $decimalWords पैसे मिळाले."
        } else {
            "$mainPart मिळाले."
        }
    }

    private fun convertNumberMarathi(n: Long): String {
        if (n == 0L) return ""
        if (n < 100) return marathiUnits0to99[n.toInt()]
        if (n < 1000) {
            val hIndex = (n / 100).toInt()
            val hundredPart = if (n == 100L) "शंभर" else marathiHundreds[hIndex]
            val rem = convertNumberMarathi(n % 100)
            return if (rem.isEmpty()) hundredPart else "$hundredPart $rem"
        }
        if (n < 100000) {
            val thousandPart = convertNumberMarathi(n / 1000) + " हजार"
            val rem = convertNumberMarathi(n % 1000)
            return if (rem.isEmpty()) thousandPart else "$thousandPart $rem"
        }
        if (n < 10000000) {
            val lakhPart = convertNumberMarathi(n / 100000) + " लाख"
            val rem = convertNumberMarathi(n % 100000)
            return if (rem.isEmpty()) lakhPart else "$lakhPart $rem"
        }
        val crorePart = convertNumberMarathi(n / 10000000) + " कोटी"
        val rem = convertNumberMarathi(n % 10000000)
        return if (rem.isEmpty()) crorePart else "$crorePart $rem"
    }

    // --- ENGLISH ---
    fun convertToEnglishRupees(amount: Double): String {
        val wholePart = amount.toLong()
        val decimalPart = ((amount - wholePart) * 100).roundToLong()

        val wholeWords = if (wholePart == 0L) "Zero" else convertNumberEnglish(wholePart)
        val rupeesText = if (wholePart == 1L) "rupee" else "rupees"

        val mainPart = "$wholeWords $rupeesText"

        return if (decimalPart > 0) {
            val decimalWords = convertNumberEnglish(decimalPart)
            val paiseText = if (decimalPart == 1L) "paisa" else "paise"
            "Payment received of $mainPart and $decimalWords $paiseText."
        } else {
            "Payment received of $mainPart."
        }
    }

    // Retained for backward compatibility
    fun convertToIndianRupees(amount: Double): String = convertToEnglishRupees(amount)

    private fun convertNumberEnglish(n: Long): String {
        if (n == 0L) return ""
        if (n < 20) return englishUnits[n.toInt()]
        if (n < 100) {
            val tenPart = englishTens[(n / 10).toInt()]
            val unitPart = englishUnits[(n % 10).toInt()]
            return if (unitPart.isEmpty()) tenPart else "$tenPart $unitPart"
        }
        if (n < 1000) {
            val hundredPart = englishUnits[(n / 100).toInt()] + " Hundred"
            val rem = convertNumberEnglish(n % 100)
            return if (rem.isEmpty()) hundredPart else "$hundredPart $rem"
        }
        if (n < 100000) {
            val thousandPart = convertNumberEnglish(n / 1000) + " Thousand"
            val rem = convertNumberEnglish(n % 1000)
            return if (rem.isEmpty()) thousandPart else "$thousandPart $rem"
        }
        if (n < 10000000) {
            val lakhPart = convertNumberEnglish(n / 100000) + " Lakh"
            val rem = convertNumberEnglish(n % 100000)
            return if (rem.isEmpty()) lakhPart else "$lakhPart $rem"
        }
        val crorePart = convertNumberEnglish(n / 10000000) + " Crore"
        val rem = convertNumberEnglish(n % 10000000)
        return if (rem.isEmpty()) crorePart else "$crorePart $rem"
    }
}
