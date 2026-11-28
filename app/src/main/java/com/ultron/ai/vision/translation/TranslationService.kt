package com.ultron.ai.vision.translation

import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentifier
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

/**
 * On-device language identification and all-language catalog for ULTRON.
 */
class TranslationService {

    private val identifier: LanguageIdentifier = LanguageIdentification.getClient()

    suspend fun identifyLanguage(text: String): String = suspendCancellableCoroutine { continuation ->
        if (text.isBlank()) {
            continuation.resume("und")
            return@suspendCancellableCoroutine
        }
        identifier.identifyLanguage(text)
            .addOnSuccessListener { languageCode -> continuation.resume(languageCode) }
            .addOnFailureListener { continuation.resume("und") }
    }

    /**
     * Resolves display name for ANY ISO-639 language code via [Locale].
     */
    fun getLanguageDisplayName(code: String): String {
        val clean = code.trim().lowercase()
        if (clean.isBlank() || clean == "und") return "Undetermined"
        val resolved = Locale.forLanguageTag(clean).getDisplayLanguage(Locale.ENGLISH)
        return if (resolved.isNullOrBlank() || resolved.equals(clean, ignoreCase = true)) {
            clean.uppercase()
        } else {
            resolved.replaceFirstChar { it.uppercaseChar() }
        }
    }

    fun close() {
        identifier.close()
    }

    companion object {
        val ALL_LANGUAGES: List<String> = listOf(
            "English", "Spanish", "French", "German", "Italian", "Portuguese", "Dutch",
            "Russian", "Ukrainian", "Polish", "Czech", "Romanian", "Greek", "Swedish",
            "Norwegian", "Danish", "Finnish", "Hungarian", "Turkish", "Arabic", "Hebrew",
            "Persian", "Hindi", "Tamil", "Telugu", "Malayalam", "Kannada", "Bengali",
            "Marathi", "Gujarati", "Punjabi", "Urdu", "Nepali", "Sinhala", "Chinese",
            "Japanese", "Korean", "Vietnamese", "Thai", "Indonesian", "Malay", "Tagalog",
            "Swahili", "Afrikaans", "Latin"
        )
    }
}
