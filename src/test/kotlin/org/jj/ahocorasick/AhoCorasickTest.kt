package org.jj.ahocorasick

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AhoCorasickTest {

    // --- Match data class ---

    @Test
    fun `Match holds keyword, start, and end`() {
        val match = Match(keyword = "he", start = 2, end = 4)
        assertEquals("he", match.keyword)
        assertEquals(2, match.start)
        assertEquals(4, match.end)
    }

    @Test
    fun `Match equality is structural`() {
        val a = Match("he", 2, 4)
        val b = Match("he", 2, 4)
        assertEquals(a, b)
    }

    // --- Classic "ushers" example ---

    @Test
    fun `classic ushers example finds all overlapping patterns`() {
        val ac = AhoCorasick.builder()
            .addKeyword("he")
            .addKeyword("she")
            .addKeyword("his")
            .addKeyword("hers")
            .build()

        val matches = ac.search("ushers")

        val expected = setOf(
            Match("she", 1, 4),
            Match("he", 2, 4),
            Match("hers", 2, 6),
        )
        assertEquals(expected, matches.toSet())
    }

    // --- Single pattern ---

    @Test
    fun `single pattern found multiple times`() {
        val ac = AhoCorasick.of(listOf("ab"))
        val matches = ac.search("ababab")

        assertEquals(
            listOf(
                Match("ab", 0, 2),
                Match("ab", 2, 4),
                Match("ab", 4, 6),
            ),
            matches
        )
    }

    // --- No match ---

    @Test
    fun `search returns empty list when no patterns match`() {
        val ac = AhoCorasick.of(listOf("xyz"))
        val matches = ac.search("hello world")
        assertTrue(matches.isEmpty())
    }

    // --- Empty text ---

    @Test
    fun `search on empty text returns empty list`() {
        val ac = AhoCorasick.of(listOf("a"))
        assertTrue(ac.search("").isEmpty())
    }

    // --- containsAny ---

    @Test
    fun `containsAny returns true when pattern exists`() {
        val ac = AhoCorasick.of(listOf("hello", "world"))
        assertTrue(ac.containsAny("say hello"))
    }

    @Test
    fun `containsAny returns false when no pattern exists`() {
        val ac = AhoCorasick.of(listOf("hello", "world"))
        assertFalse(ac.containsAny("nothing here"))
    }

    // --- Case-insensitive ---

    @Test
    fun `case-insensitive search matches regardless of case`() {
        val ac = AhoCorasick.of(listOf("Hello", "WORLD"), ignoreCase = true)
        val matches = ac.search("hello world")

        assertEquals(
            setOf(
                Match("Hello", 0, 5),
                Match("WORLD", 6, 11),
            ),
            matches.toSet()
        )
    }

    @Test
    fun `case-insensitive preserves original keyword in match`() {
        val ac = AhoCorasick.of(listOf("FoO"), ignoreCase = true)
        val matches = ac.search("foo")
        assertEquals("FoO", matches.first().keyword)
    }

    // --- Overlapping patterns of different lengths ---

    @Test
    fun `overlapping patterns with shared prefix`() {
        val ac = AhoCorasick.of(listOf("a", "ab", "abc"))
        val matches = ac.search("abc")

        assertEquals(
            setOf(
                Match("a", 0, 1),
                Match("ab", 0, 2),
                Match("abc", 0, 3),
            ),
            matches.toSet()
        )
    }

    // --- Unicode ---

    @Test
    fun `unicode patterns match correctly`() {
        val ac = AhoCorasick.of(listOf("cafe\u0301", "naif"))
        val matches = ac.search("A cafe\u0301 naif")
        assertEquals(2, matches.size)
    }

    // --- Empty keyword ---

    @Test
    fun `empty keyword throws IllegalArgumentException`() {
        assertFailsWith<IllegalArgumentException> {
            AhoCorasick.builder().addKeyword("").build()
        }
    }

    // --- Duplicate keywords ---

    @Test
    fun `duplicate keywords are deduplicated`() {
        val ac = AhoCorasick.of(listOf("he", "he"))
        val matches = ac.search("he")
        assertEquals(1, matches.size)
    }

    // --- searchSequence laziness ---

    @Test
    fun `searchSequence returns matches lazily`() {
        val ac = AhoCorasick.of(listOf("a"))
        val seq = ac.searchSequence("aaa")
        val first = seq.first()
        assertEquals(Match("a", 0, 1), first)
    }

    @Test
    fun `searchSequence finds all matches`() {
        val ac = AhoCorasick.of(listOf("he", "she", "his", "hers"))
        val matches = ac.searchSequence("ushers").toList()

        assertEquals(
            setOf(
                Match("she", 1, 4),
                Match("he", 2, 4),
                Match("hers", 2, 6),
            ),
            matches.toSet()
        )
    }

    // --- Long text with many matches ---

    @Test
    fun `handles long text with repeated patterns`() {
        val pattern = "needle"
        val text = "hay".repeat(1000) + pattern + "hay".repeat(1000) + pattern
        val ac = AhoCorasick.of(listOf(pattern))
        val matches = ac.search(text)

        assertEquals(2, matches.size)
        assertEquals(3000, matches[0].start)
        assertEquals(6006, matches[1].start)
    }

    // --- Patterns that are prefixes/suffixes of each other ---

    @Test
    fun `pattern that is suffix of another`() {
        val ac = AhoCorasick.of(listOf("cat", "at"))
        val matches = ac.search("cat")

        assertEquals(
            setOf(
                Match("cat", 0, 3),
                Match("at", 1, 3),
            ),
            matches.toSet()
        )
    }

    // --- Empty keywords collection ---

    @Test
    fun `search with no keywords returns empty list`() {
        val ac = AhoCorasick.of(emptyList())
        assertTrue(ac.search("hello world").isEmpty())
    }

    // --- Special characters ---

    @Test
    fun `patterns with whitespace and special characters`() {
        val ac = AhoCorasick.of(listOf("hello world", "foo@bar"))
        val matches = ac.search("say hello world to foo@bar")
        assertEquals(2, matches.size)
    }

    @Test
    fun `patterns with newlines`() {
        val ac = AhoCorasick.of(listOf("line1\nline2"))
        val matches = ac.search("text line1\nline2 text")
        assertEquals(1, matches.size)
    }

    // --- Builder reuse guard ---

    @Test
    fun `builder cannot be reused after build`() {
        val builder = AhoCorasick.builder().addKeyword("he")
        builder.build()
        assertFailsWith<IllegalStateException> { builder.build() }
    }

    @Test
    fun `builder cannot add keywords after build`() {
        val builder = AhoCorasick.builder().addKeyword("he")
        builder.build()
        assertFailsWith<IllegalStateException> { builder.addKeyword("she") }
    }

    // --- Builder fluent API ---

    @Test
    fun `builder methods are chainable`() {
        val builder = AhoCorasick.builder()
        val result = builder
            .addKeyword("a")
            .addKeyword("b")
            .addKeywords(listOf("c", "d"))
        assertSame(builder, result)
    }
}
