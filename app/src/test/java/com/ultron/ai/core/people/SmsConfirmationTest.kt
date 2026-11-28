package com.ultron.ai.core.people

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsConfirmationTest {

    private class FakeLine(var result: SmsLine.Result = SmsLine.Result.Sent, var granted: Boolean = true) : SmsLine {
        val sent = mutableListOf<Pair<String, String>>()
        override fun canSend() = granted
        override suspend fun send(number: String, text: String): SmsLine.Result {
            sent += number to text
            return result
        }
    }

    private var now = 0L
    private val line = FakeLine()
    private val sms = SmsConfirmation(line) { now }

    @Test
    fun `the message is read back and goes only after a yes`() = runTest {
        assertEquals(
            "Send an SMS to Firdavs Gettysburg: \"I am free\"? Yes or no.",
            sms.ask("Firdavs Gettysburg", "+998901234567", "I am free", russian = false)
        )
        assertTrue("nothing goes before the answer", line.sent.isEmpty())
        assertEquals("Opened Messages for Firdavs Gettysburg. Tap Send to dispatch.", sms.answer("Yes, send it", russian = false))
        assertEquals(listOf("+998901234567" to "I am free"), line.sent)
        assertNull("one yes sends once", sms.answer("yes", russian = false))
        assertEquals(1, line.sent.size)
    }

    @Test
    fun `a no cancels, and anything else drops the draft`() = runTest {
        sms.ask("Mom", "+7900", "be there at eight", russian = false)
        assertEquals("Not sending it.", sms.answer("no", russian = false))
        sms.ask("Mom", "+7900", "be there at eight", russian = false)
        assertNull("a new request is not an answer", sms.answer("what is the weather tomorrow", russian = false))
        assertNull("and a yes after it sends nothing", sms.answer("yes", russian = false))
        assertTrue(line.sent.isEmpty())
    }

    @Test
    fun `a late yes sends nothing`() = runTest {
        sms.ask("Mom", "+7900", "be there at eight", russian = false)
        now += SmsConfirmation.TTL_MS + 1
        assertNull(sms.answer("yes", russian = false))
        assertTrue(line.sent.isEmpty())
    }

    @Test
    fun `sent is said only when android reports it sent`() = runTest {
        line.result = SmsLine.Result.Failed("no network")
        sms.ask("Mom", "+7900", "x", russian = false)
        assertEquals("Couldn't open Messages: no network.", sms.answer("yes", russian = false))

        line.result = SmsLine.Result.Unconfirmed
        sms.ask("Mom", "+7900", "x", russian = false)
        assertTrue(sms.answer("yes", russian = false)!!.contains("Please check and send"))
    }

    @Test
    fun `without the permission it is not offered`() {
        line.granted = false
        assertFalse(sms.available)
    }
}
