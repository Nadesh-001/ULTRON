package com.ultron.ai.core.links

import com.ultron.ai.command.CommandExecutor
import com.ultron.ai.core.CommandRouter
import com.ultron.ai.domain.model.CommandResult
import com.ultron.ai.service.links.LinkOpener
import com.ultron.ai.service.links.QuickLinkStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private val films = QuickLink("1", "Films", listOf("watch movie", "play cinema"), "https://films.example")
private val cartoons = QuickLink("2", "Cartoons", listOf("watch movie for kids"), "https://kids.example")
private val quiet = QuickLink("3", "Quiet", listOf("open quiet site"), "https://quiet.example", silent = true)

class QuickLinksTest {

    private val links = listOf(films, cartoons, quiet)

    @Test
    fun `the phrase said alone or inside a sentence opens the link`() {
        assertEquals(films, QuickLinks.match("Watch movie!", links))
        assertEquals(films, QuickLinks.match("Please, let's just watch movie now!", links))
        assertEquals(films, QuickLinks.match("play cinema", links))
    }

    @Test
    fun `said the way people say it - other forms, other lead-ins, a word in between`() {
        listOf(
            "I want to watch movies.",
            "Please, watch some movie",
            "Let's watch a great movie",
            "I want to watch movies, please"
        ).forEach { assertEquals(it, films, QuickLinks.match(it, links)) }
    }

    @Test
    fun `order matters, and a one-word phrase needs a short request`() {
        val cinema = QuickLink("4", "Cinema", listOf("cinema"), "https://cinema.example")
        assertEquals(cinema, QuickLinks.match("cinema", listOf(cinema)))
        assertEquals(cinema, QuickLinks.match("play cinema", listOf(cinema)))
        assertNull(QuickLinks.match("tell me something interesting about eighties cinema", listOf(cinema)))
        assertNull(QuickLinks.match("movie I want to watch later", listOf(films)))
    }

    @Test
    fun `stems`() {
        assertEquals("movie", PhraseMatch.stem("movies"))
        assertEquals("film", PhraseMatch.stem("films"))
        assertEquals("watch", PhraseMatch.stem("watch"))
        assertEquals("cat", PhraseMatch.stem("cats"))
        assertEquals("bus", PhraseMatch.stem("bus"))
    }

    @Test
    fun `the longest phrase wins`() {
        assertEquals(cartoons, QuickLinks.match("let's watch movie for kids", links))
    }

    @Test
    fun `part of a word or a different phrase does not`() {
        assertNull(QuickLinks.match("play cinemahall", links))
        assertNull(QuickLinks.match("what movie to watch", links))
        assertNull(QuickLinks.match("", links))
    }

    @Test
    fun `phrases and addresses are taken as typed`() {
        assertEquals(
            listOf("watch movie", "play cinema"),
            QuickLinks.phrasesOf("watch movie, play cinema,")
        )
        assertEquals("https://example.com", QuickLinks.webAddress(" example.com "))
        assertEquals("http://example.com/x?y=1", QuickLinks.webAddress("http://example.com/x?y=1"))
        assertNull(QuickLinks.webAddress("not a site"))
        assertNull(QuickLinks.webAddress("localhost"))
        assertNull(QuickLinks.webAddress("javascript:alert(1)"))
        assertNull(QuickLinks.webAddress("file:///sdcard/x.html"))
    }

    @Test
    fun `stored and read back`() {
        assertEquals(links, QuickLinks.decode(QuickLinks.encode(links)))
        assertEquals(emptyList<QuickLink>(), QuickLinks.decode("not json"))
        assertEquals(emptyList<QuickLink>(), QuickLinks.decode(null))
    }
}

class QuickLinkCommandTest {

    private val store = mockk<QuickLinkStore>()
    private val opener = mockk<LinkOpener>()
    private val router = mockk<CommandRouter>(relaxed = true)
    private val executor = CommandExecutor(
        router, mockk(relaxed = true), mockk(relaxed = true), mockk(relaxed = true), mockk(relaxed = true),
        UnconfinedTestDispatcher(), links = store, opener = opener
    )

    @Test
    fun `the owner's phrase comes before every other reading`() {
        every { store.match("watch movie") } returns films
        val routed = executor.route("watch movie")
        assertEquals(CommandResult.OpenLink("Films", "https://films.example", false), routed)
        verify(exactly = 0) { router.route(any()) }
    }

    @Test
    fun `a silent link is opened without a word`() = runTest {
        every { opener.open(any()) } returns true
        val outcome = executor.execute(CommandResult.OpenLink("Q", quiet.url, true), false)
        assertEquals(CommandExecutor.Outcome.Silent, outcome)
        verify { opener.open("https://quiet.example") }
    }

    @Test
    fun `an ordinary one says what it opened, and a missing browser is said too`() = runTest {
        every { opener.open(any()) } returns true
        assertEquals(
            CommandExecutor.Outcome.Reply("Opening Films."),
            executor.execute(CommandResult.OpenLink("Films", films.url, false), false)
        )
        every { opener.open(any()) } returns false
        assertEquals(
            CommandExecutor.Outcome.Reply("No browser to open it."),
            executor.execute(CommandResult.OpenLink("Films", films.url, false), false)
        )
    }
}
