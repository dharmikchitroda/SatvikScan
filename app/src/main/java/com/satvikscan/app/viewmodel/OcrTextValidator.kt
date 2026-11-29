package com.satvikscan.app.viewmodel

object OcrTextValidator {

    private const val MINIMUM_FOOD_SCORE = 6

    private val TIER_3_KEYWORDS = listOf(
        "ingredients" to 6,
        "ingredient list" to 6,
        "nutrition facts" to 5,
        "nutritional information" to 5,
        "allergen" to 5,
        "allergens" to 5,
        "allergen information" to 5,
        "fssai" to 5,
        "potato" to 5,
        "palmolein" to 5
    )
    private val TIER_2_KEYWORDS = setOf(
        "contains",
        "may contain",
        "serving",
        "serving size",
        "per 100g",
        "per serving",
        "total fat",
        "saturated fat",
        "trans fat",
        "net weight",
        "best before",
        "expiry",
        "batch no",
        "lic no"
    )
    private val TIER_1_KEYWORDS = setOf(
        "protein",
        "energy",
        "kcal",
        "fat",
        "carbohydrate",
        "carbohydrates",
        "sugar",
        "sugars",
        "fiber",
        "fibre",
        "vitamin",
        "calcium",
        "iron",
        "sodium",
        "salt"
    )

    fun validate(rawText: String): ValidationResult {

        val text = rawText
            .lowercase()
            .trim()

        var score = 0
// OCR failed or image doesn't contain useful text
        if (text.length < 20) {
            return ValidationResult.Invalid(
                "No food label detected. Please scan the ingredients or nutrition label of a packaged food product."
            )
        }

        score += calculateWeightedKeywordScore(text, TIER_3_KEYWORDS)
        score += calculateKeywordScore(text, TIER_2_KEYWORDS, 2)
        score += calculateKeywordScore(text, TIER_1_KEYWORDS, 1)
                  
        // OCR worked, but doesn't look like a food label
        if (score < MINIMUM_FOOD_SCORE) {
            return ValidationResult.Invalid(
                "Please scan the ingredients or nutrition section of a food packet"
            )
        }

        // Prevent Nutrition-only scans (no ingredients list) from returning false-positive SATVIK
        if (!   hasIngredientEvidence(text)) {
            return ValidationResult.Invalid(
                "Ingredients list not found. Please scan the 'Ingredients' section of the food packet."
            )
        }

        return ValidationResult.Valid(score)
    }

    private fun hasIngredientEvidence(text: String): Boolean {
        val headerRegex = Regex("\\b(ingredients?|ingredient\\s+list|contains|may\\s+contain|composition|made\\s+from)\\b")
        if (headerRegex.containsMatchIn(text)) return true

        // Fallback for cropped ingredient lists where the "Ingredients:" heading is cut off
        val hasMultipleCommas = text.count { it == ',' } >= 2
        val commonIngredientRegex = Regex(
            "\\b(sugar|salt|oil|flour|wheat|milk|water|starch|spices?|potato|palmolein|cocoa|emulsifier|ins|e\\d{3,4}[a-f]?|gelatine?|onion|garlic|egg)\\b"
        )
        return hasMultipleCommas && commonIngredientRegex.containsMatchIn(text)
    }

    private fun calculateWeightedKeywordScore(
        text: String,
        keywords: List<Pair<String, Int>>
    ): Int {
        var score = 0
        keywords.forEach { (keyword, points) ->
            val regex = Regex("\\b${Regex.escape(keyword)}\\b")
            if (regex.containsMatchIn(text)) {
                score += points
            }
        }
        return score
    }

    private fun calculateKeywordScore(
        text: String,
        keywords: Set<String>,
        points: Int
    ): Int {
        var score = 0

        keywords.forEach { keyword ->
            val regex = Regex("\\b${Regex.escape(keyword)}\\b")
            if (regex.containsMatchIn(text)) {
                score += points
            }
        }
        return score
    }

}

sealed interface ValidationResult {

    data class Valid(val score: Int) : ValidationResult

    data class Invalid(val message: String) : ValidationResult
}