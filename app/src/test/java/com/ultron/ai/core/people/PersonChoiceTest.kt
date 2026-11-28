package com.ultron.ai.core.people

import com.ultron.ai.core.ContactsReader
import com.ultron.ai.core.DeviceContext
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonChoiceTest {

    private fun person(name: String) = Person(name, listOf(PhoneNumber("+10000000000", "+10000000000", "US")))

    private val yakubov = person("Firdavs Yakubov")
    private val gettysburg = person("Firdavs Gettysburg")
    private val both = listOf(yakubov, gettysburg)

    @Test
    fun `name and surname spelled in cyrillic pick the one contact`() {
        // Phonetic spelling against Latin phone-book entry.
        val r = PeopleResolver.resolve("Firdavs Getisburg", both)
        assertEquals(PeopleResolver.Result.Found(gettysburg), r)
    }

    @Test
    fun `the first name alone still asks which one`() {
        assertTrue(PeopleResolver.resolve("Firdavsu", both) is PeopleResolver.Result.Ambiguous)
    }

    @Test
    fun `an answer to which one is matched against those named only`() {
        assertEquals(gettysburg, PeopleDirectory.pick("Firdavs, Gettysburg.", both))
        assertEquals(gettysburg, PeopleDirectory.pick("Gettysburg", both))
        assertEquals(yakubov, PeopleDirectory.pick("Yakubov", both))
        assertEquals(gettysburg, PeopleDirectory.pick("second", both))
        assertEquals(yakubov, PeopleDirectory.pick("first", both))
        assertNull("names neither", PeopleDirectory.pick("play music", both))
        assertNull("names both equally", PeopleDirectory.pick("Firdavs", both))
    }

    @Test
    fun `the answer is carried out once, and only soon after the question`() = runTest {
        var now = 0L
        val contacts = mockk<ContactsReader>(relaxed = true)
        val device = mockk<DeviceContext>(relaxed = true)
        val people = PeopleDirectory(contacts, device) { now }
        val sent = mutableListOf<String>()

        people.ask(both) { sent += it.name; "Done for ${it.name}" }
        assertEquals("Done for Firdavs Gettysburg", people.answerPending("Gettysburg"))
        assertNull("one answer only", people.answerPending("Gettysburg"))

        people.ask(both) { sent += it.name; "x" }
        assertNull("something else closes the question", people.answerPending("play music"))
        assertNull(people.answerPending("Yakubov"))

        people.ask(both) { sent += it.name; "x" }
        now += PeopleDirectory.CHOICE_TTL_MS + 1
        assertNull("too late", people.answerPending("Yakubov"))
        assertEquals(listOf("Firdavs Gettysburg"), sent)
    }
}
