package com.ultron.ai.core.people

import com.ultron.ai.core.Contact
import com.ultron.ai.core.ContactMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NameHintsTest {

    @Test
    fun `first names, once each, in order`() {
        assertEquals(
            "Аброр, Абдулазиз, Фирдавс, Мама.",
            NameHints.prompt(listOf("Аброр", "Абдулазиз Каримов", "Фирдавс", "аброр", "Мама", "+998 90 123"))
        )
        assertNull(NameHints.prompt(emptyList()))
    }

    @Test
    fun `names saved in Latin are given as they are said`() {
        assertEquals("фирдавс", NameHints.cyrillic("Firdavs"))
        assertEquals("джамшид", NameHints.cyrillic("Jamshid"))
        assertEquals("шохрух", NameHints.cyrillic("Shoxrux"))
        assertEquals("уткир", NameHints.cyrillic("O'tkir"))
        assertEquals("Милана", NameHints.cyrillic("Милана"))
        assertEquals("Абдулазиз.", NameHints.prompt(listOf("Abdulaziz")))
    }

    @Test
    fun `the prompt stays short enough for Whisper`() {
        val letters = "abcdefghijklmnoprst"
        val n = letters.length
        val many = (0 until 300).map { "Nam" + letters[it % n] + letters[it / n % n] }
        assertTrue(NameHints.prompt(many)!!.length <= 460)
    }

    @Test
    fun `whisper repeating its prompt is not something said`() {
        val prompt = "Abror, Abdulaziz, Firdavs, Milana."
        assertTrue(NameHints.isEcho("Abror, Abdulaziz, Firdavs.", prompt))
        assertFalse(NameHints.isEcho("Call Abror", prompt))
        assertFalse(NameHints.isEcho("Firdavs", prompt))
        assertFalse(NameHints.isEcho("Abror Abdulaziz Firdavs", null))
    }
}

class TurkicNamesTest {

    private val book = listOf(
        Contact("Abror", "1"), Contact("Abdulaziz", "2"), Contact("Firdavs", "3"),
        Contact("Marina", "4"), Contact("Shokhrukh Karimov", "5")
    )

    private fun match(query: String) = ContactMatcher.findBest(query, book)?.name

    @Test
    fun `case endings on Turkic names`() {
        assertEquals("Abror", match("Abroru"))
        assertEquals("Abdulaziz", match("Abdulazizu"))
        assertEquals("Firdavs", match("Firdavsa"))
        assertEquals("Shokhrukh Karimov", match("Shohruhu"))
    }

    @Test
    fun `a name split in two by the recogniser`() {
        assertEquals("Abdulaziz", match("Abdul Aziz"))
        assertEquals("Abdulaziz", match("abdul-azizu"))
    }

    @Test
    fun `near spellings match, below any real match`() {
        assertEquals("Firdavs", match("Firdausu"))
        assertEquals("Abror", match("Avror"))
        assertEquals(ContactMatcher.FUZZY, ContactMatcher.ranked("Firdaus", book) { it.name }.first().second)
    }

    @Test
    fun `a near spelling alone is asked about, not called`() {
        val people = listOf(Person("Marina", emptyList()), Person("Ivan", emptyList()))
        val r = PeopleResolver.resolve("Madina", people)
        assertEquals(listOf("Marina"), (r as PeopleResolver.Result.Ambiguous).candidates.map { it.name })
        assertTrue(PeopleResolver.resolve("Marine", people) is PeopleResolver.Result.Found)
    }

    @Test
    fun `short names are not guessed`() {
        assertNull(ContactMatcher.findBest("Masha", listOf(Contact("Misha", "1"))))
    }
}
