package com.ultron.ai.core.people

import com.ultron.ai.core.MessageRequest
import com.ultron.ai.domain.model.CommandResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageTextTest {

    @Test
    fun `the owner's case - a surname and 'что' are not part of the message`() {
        val parsed = MessageRequest.parse("Send message Firdavs, Gettysburg, that I am free.")
        assertEquals(CommandResult.SendMessage("Firdavs", "Gettysburg, that I am free.", null), parsed)
        assertEquals("I am free.", MessageText.tidy("Gettysburg, that I am free.", "Firdavs Gettysburg"))
    }

    @Test
    fun `the surname in the text says which of the namesakes is meant`() {
        val both = listOf(
            Person("Firdavs Yakubov", emptyList()),
            Person("Firdavs Gettysburg", emptyList()),
            Person("Firdavs Aka", emptyList())
        )
        assertEquals("Firdavs Gettysburg", PeopleDirectory.byName("Gettysburg,", both)?.name)
        assertNull("an ordinary first word picks nobody", PeopleDirectory.byName("coming", both))
        assertNull("a number is not 'the second one' here", PeopleDirectory.byName("2", both))
    }

    @Test
    fun `an ordinary message is left as it was said`() {
        assertEquals("be there at five", MessageText.tidy("be there at five", "Mom"))
        assertEquals("hey, how are you?", MessageText.tidy("hey, how are you?", "Firdavs Gettysburg"))
        assertEquals("I'll be 10 minutes late", MessageText.tidy("that I'll be 10 minutes late", "Mom"))
        assertEquals(
            "a comma after the name still separates the text",
            CommandResult.SendMessage("mom", "be there at five", Channel.SMS),
            MessageRequest.parse("text sms mom, be there at five")
        )
    }

    @Test
    fun `a message is never tidied away entirely`() {
        assertEquals("Gettysburg", MessageText.tidy("Gettysburg", "Firdavs Gettysburg"))
    }

    @Test
    fun `an unanswered question is dropped and a later yes sends nothing`() = runTest {
        val line = object : SmsLine {
            val sent = mutableListOf<String>()
            override fun canSend() = true
            override suspend fun send(number: String, text: String): SmsLine.Result {
                sent += text
                return SmsLine.Result.Sent
            }
        }
        val sms = SmsConfirmation(line)
        sms.ask("Mom", "+14155550100", "be there at five", russian = false)
        assertTrue("a draft was waiting", sms.drop())
        assertFalse("nothing is left to drop", sms.drop())
        assertNull(sms.answer("yes", russian = false))
        assertTrue(line.sent.isEmpty())
    }
}
