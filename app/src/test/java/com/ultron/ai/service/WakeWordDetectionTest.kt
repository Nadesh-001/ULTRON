package com.ultron.ai.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Exercises the real matcher on real Vosk output shapes. The previous version
 * of this test re-declared its own copy of the wake-phrase list, so it would
 * have stayed green even if the engine's list was emptied.
 */
class WakeWordDetectionTest {

    private val engine = WakeWordEngine()

    private fun finalResult(text: String) = """{"text":"$text"}"""
    private fun partialResult(text: String) = """{"partial":"$text"}"""

    @Test
    fun `detects the wake word in a final result`() {
        assertTrue(engine.containsWakePhrase(finalResult("ultron")))
        assertTrue(engine.containsWakePhrase(finalResult("hey ultron")))
    }

    @Test
    fun `detects the wake word in a partial result`() {
        // Partials are what make detection feel instant — they arrive before
        // the utterance is finished.
        assertTrue(engine.containsWakePhrase(partialResult("altron")))
        assertTrue(engine.containsWakePhrase(partialResult("ok ultron")))
    }

    @Test
    fun `matching is case insensitive`() {
        assertTrue(engine.containsWakePhrase(finalResult("ULTRON")))
        assertTrue(engine.containsWakePhrase(finalResult("Hey Ultron")))
    }

    @Test
    fun `bare russian name wakes the assistant`() {
        // First-class wake words: "ultron" and Tanglish/English attention prefixes.
        assertTrue(engine.containsWakePhrase(finalResult("ultron")))
        assertTrue(engine.containsWakePhrase(finalResult("ultron open the camera")))
    }

    @Test
    fun `the weekday used mid sentence still does not trigger`() {
        // Ordinary talk mentioning "ultron" mid-sentence must not trigger unless
        // it opens the utterance or follows an attention prefix.
        assertFalse(engine.containsWakePhrase(finalResult("we talked about ultron yesterday")))
        assertFalse(engine.containsWakePhrase(finalResult("today is ultron day")))
    }

    @Test
    fun `detects the wake word mid utterance`() {
        assertTrue(engine.containsWakePhrase(finalResult("dei ultron turn on the light")))
    }

    @Test
    fun `does not trigger on unrelated speech`() {
        assertFalse(engine.containsWakePhrase(finalResult("hello how are you")))
        assertFalse(engine.containsWakePhrase(finalResult("what is the weather today")))
        assertFalse(engine.containsWakePhrase(partialResult("open the camera")))
    }

    @Test
    fun `empty and silent results do not trigger`() {
        assertFalse(engine.containsWakePhrase(finalResult("")))
        assertFalse(engine.containsWakePhrase(partialResult("")))
        assertFalse(engine.containsWakePhrase("""{"text":""}"""))
    }

    @Test
    fun `malformed json is treated as no match rather than crashing`() {
        // Vosk output is parsed on the audio thread; a throw here would kill
        // wake-word listening entirely.
        assertFalse(engine.containsWakePhrase("not json at all"))
        assertFalse(engine.containsWakePhrase(""))
        assertFalse(engine.containsWakePhrase("{unterminated"))
    }
}
