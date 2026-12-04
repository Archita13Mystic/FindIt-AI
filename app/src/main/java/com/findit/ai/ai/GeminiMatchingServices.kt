
package com.findit.ai.ai

import android.util.Log
import com.findit.ai.domain.model.Listing
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class GeminiItemMatch(
    val listing: Listing,
    val confidence: String,
    val reason: String
)

class GeminiMatchingService {

    private val model = Firebase.ai(
        backend = GenerativeBackend.googleAI()
    ).generativeModel("gemini-3.5-flash-lite")

    suspend fun findMatches(
        lostListing: Listing,
        foundListings: List<Listing>
    ): List<GeminiItemMatch> = withContext(Dispatchers.IO) {

        if (foundListings.isEmpty()) {
            return@withContext emptyList()
        }

        val foundItems = foundListings.mapIndexed { index, listing ->
            """
            Item Number: ${index + 1}
            Name: ${listing.itemName}
            Category: ${listing.category}
            Location: ${listing.location}
            Description: ${listing.description}
            """.trimIndent()
        }.joinToString("\n\n")

        val prompt = """
            You are an intelligent campus lost-and-found matching assistant.

            LOST ITEM:
            Name: ${lostListing.itemName}
            Category: ${lostListing.category}
            Location: ${lostListing.location}
            Description: ${lostListing.description}

            FOUND ITEMS:
            $foundItems

            Identify only genuinely plausible matches.

            Consider item type, colour, brand, material,
            distinctive features and location.

            Return ONLY valid JSON in this exact format:

            {
              "matches": [
                {
                  "foundItemNumber": 1,
                  "confidence": "High",
                  "reason": "Explain why this item is a likely match."
                }
              ]
            }

            Rules:
            - foundItemNumber must refer to the numbered found items.
            - confidence must be High, Medium, or Low.
            - Do not invent details.
            - Include only plausible matches.
            - Return an empty matches array if none are plausible.
            - Do not include Markdown or text outside the JSON.
        """.trimIndent()

        try {
            Log.d("GeminiMatchingService", "Starting structured matching")

            val response = withTimeout(45000L) {
                model.generateContent(prompt)
            }

            val responseText = response.text
                ?: throw Exception("Gemini returned an empty response.")

            Log.d("GeminiMatchingService", "Structured matching completed")

            val cleanedResponse = responseText
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val json = JSONObject(cleanedResponse)
            val matchesArray = json.optJSONArray("matches")
                ?: return@withContext emptyList()

            buildList {
                for (index in 0 until matchesArray.length()) {
                    val match = matchesArray.getJSONObject(index)

                    val itemNumber = match.optInt("foundItemNumber", -1)
                    val confidence = match.optString("confidence", "Medium")
                    val reason = match.optString("reason", "")

                    val listingIndex = itemNumber - 1

                    if (
                        listingIndex in foundListings.indices &&
                        reason.isNotBlank()
                    ) {
                        add(
                            GeminiItemMatch(
                                listing = foundListings[listingIndex],
                                confidence = confidence,
                                reason = reason
                            )
                        )
                    }
                }
            }

        } catch (e: Exception) {
            Log.e("GeminiMatchingService", "Matching failed", e)
            throw e
        }
    }
}
